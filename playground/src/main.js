// tinyexpression playground (issue #201): CodeMirror 6 editor, tinyexpression.wasm
// (parse / check / eval with a CalculationContext, FormulaInfo), the language catalog
// (catalog/tinyexpression-catalog.json) for completion, hover and diagnostic texts (stage 2),
// the evaluation trace and step mode (stage 3), catalog editing / export / PR (stage 4), and
// the VS Code webview host (stage 5, src/host.js).
import { EditorView, basicSetup } from 'codemirror';
import { autocompletion } from '@codemirror/autocomplete';
import { linter, lintGutter, forceLinting } from '@codemirror/lint';
import catalogJson from '../../catalog/tinyexpression-catalog.json';
import { ja } from '../../catalog/scripts/catalog-lib.mjs';
import { createRuntime } from './te-runtime.js';
import {
  emptyState, toRequest, referencedVariables, declaredVariables,
  VARIABLE_TYPES, RESULT_TYPES, NUMBER_TYPES, DAYS, RETURN_TYPES,
} from './context.js';
import { diagnose, describeFailure } from './diagnostics.js';
import { completionSource, hoverExtension, openHelp } from './editor-support.js';
import { EXAMPLES, FORMULA_INFO_SAMPLE } from './examples.js';
import { highlightExtension } from './highlight.js';
import { analyzeFormula, lexiconOf } from './te-lexer.js';
import { syntaxView, refreshSyntax } from './syntax-view.js';
import { analyzeFormulaInfo, setEndMarkTrailingSpace, parseFormulaInfo, valuesOf } from './formula-info-syntax.js';
import { diagnoseFormulaInfo, formulaInfoKeys, isKnownKey } from './formula-info-diagnostics.js';
import { formulaInfoCompletionSource, formulaInfoHover } from './formula-info-editor.js';
import { createTracePanel } from './trace-panel.js';
import { createCatalogPanel } from './catalog-panel.js';
import { mergeOverride, overrideOf, formatOverride } from '../../catalog/scripts/catalog-edit.mjs';
import { inVsCode, connectHost, openExternal, hostState, saveHostState, evaluateOnHost } from './host.js';
import { codeBlocksOf } from './code-block.js';
import { externalCandidates, addExternalCandidates, stubsUsedBy, stubLabel, isMissingStubFailure } from './externals.js';
import { createTour } from './tour.js';
import { createHelp } from './help.js';
import { configuredServerUrl, probeServer, createServerRuntime, createHostRuntime, needsExplicitRun, compareWithWasm, withWasmDiagnostic, realClassesOf, targetLabel } from './eval-target.js';
import './style.css';

const STORAGE_KEY = 'tinyexpression-playground-v1';
const CATALOG_KEY = 'tinyexpression-playground-catalog-override-v1';
/** The repository catalog: the base of every diff, export and PR. */
const bundledCatalog = catalogJson;
/** The catalog the editor uses: the repository catalog plus the edits (Catalog panel). */
let catalog = mergeOverride(bundledCatalog, loadCatalogOverride());
let te = null;
/**
 * The Java runtime: the server (issue #221) when the host answers as the Java service, or the
 * extension in VS Code (issue #217) while the user allows it. Else null.
 */
let server = null;
let state = loadState();

// ── persistence (per-viewer convenience only) ──

function loadState() {
  try {
    // The VS Code webview keeps the state with the extension (vscode.setState, #216): its
    // localStorage does not survive reopening the panel.
    const saved = hostState() ?? JSON.parse(localStorage.getItem(STORAGE_KEY) ?? 'null');
    if (saved?.context && typeof saved.formula === 'string') {
      return { ...saved, context: { ...emptyState(), ...saved.context } };
    }
  } catch { /* storage unavailable */ }
  const example = EXAMPLES.find((e) => e.id === 'fraud-alert');
  return { formula: example.formula, formulaInfo: FORMULA_INFO_SAMPLE, context: contextOf(example) };
}

function loadCatalogOverride() {
  if (inVsCode) return {}; // the extension sends the active override
  try {
    return JSON.parse(localStorage.getItem(CATALOG_KEY) ?? '{}') ?? {};
  } catch {
    return {};
  }
}

function saveCatalogOverride() {
  if (inVsCode) return;
  try {
    const override = overrideOf(bundledCatalog, catalog);
    if (Object.keys(override).length) localStorage.setItem(CATALOG_KEY, formatOverride(override));
    else localStorage.removeItem(CATALOG_KEY);
  } catch { /* storage unavailable */ }
}

function saveState() {
  const saved = { ...state, formula: view.state.doc.toString() };
  saveHostState(saved);
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(saved));
  } catch { /* storage unavailable */ }
}

function contextOf(example) {
  return { ...emptyState(), ...example.context, variables: example.context.variables.map((v) => ({ ...v })), externals: (example.context.externals ?? []).map((e) => ({ ...e })) };
}

// ── small DOM helpers ──

const $ = (id) => document.getElementById(id);

function el(tag, props = {}, ...children) {
  const node = document.createElement(tag);
  for (const [key, value] of Object.entries(props)) {
    if (key === 'class') node.className = value;
    else if (key.startsWith('on')) node.addEventListener(key.slice(2), value);
    else if (key in node && key !== 'list') node[key] = value;
    else node.setAttribute(key, value);
  }
  for (const child of children.flat()) {
    if (child != null) node.append(child instanceof Node ? child : document.createTextNode(String(child)));
  }
  return node;
}

function select(options, value, onChange, title) {
  return el('select', { title, onchange: (e) => onChange(e.target.value) },
    options.map((o) => {
      const [val, label] = Array.isArray(o) ? o : [o, o];
      return el('option', { value: val, selected: val === value }, label);
    }));
}

// ── editor ──

const contextVariables = () => state.context.variables;
const contextExternals = () => state.context.externals;
const currentCatalog = () => catalog;
const toLint = (d) => ({
  from: d.from,
  to: d.to,
  severity: d.severity,
  source: d.code,
  message: [d.message, d.fix && !d.message.includes(d.fix) ? `修正のヒント: ${d.fix}` : '', d.detail].filter(Boolean).join('\n'),
});

const view = new EditorView({
  doc: state.formula,
  parent: $('editor'),
  extensions: [
    basicSetup,
    EditorView.lineWrapping,
    autocompletion({ override: [completionSource(() => te, currentCatalog, contextVariables)], activateOnTyping: true }),
    hoverExtension(currentCatalog, contextVariables, contextExternals),
    lintGutter(),
    highlightExtension,
    syntaxView((text) => analyzeFormula(text, lexiconOf(catalog))),
    linter((v) => {
      if (!te) return [];
      return diagnose(te, catalog, v.state.doc.toString(), state.context.variables.map((x) => x.name)).map(toLint);
    }, { delay: 250 }),
    EditorView.updateListener.of((update) => {
      if (update.docChanged) scheduleEvaluate();
    }),
    EditorView.contentAttributes.of({ 'aria-label': 'tinyexpression formula' }),
  ],
});

// ── evaluation ──

let timer = null;
function scheduleEvaluate() {
  clearTimeout(timer);
  timer = setTimeout(() => evaluate(), 300);
}

function contextChanged() {
  renderContext();
  forceLinting(view);
  forceLinting(infoView);
  scheduleEvaluate();
}

function kindLabel(value) {
  return ({ number: 'float', double: 'double', int: 'int', long: 'long', short: 'short', byte: 'byte', boolean: 'boolean', string: 'string', object: 'object', null: 'null' })[value.kind] ?? value.kind;
}

/** The evaluation target in effect: the server only while the host answers (#221). */
const target = () => (server && state.target === 'server' ? 'server' : 'wasm');

let evaluationSequence = 0;
async function evaluate({ explicit = false } = {}) {
  saveState();
  if (!te) return;
  await te.ready();
  const run = ++evaluationSequence;
  const formula = view.state.doc.toString();
  const out = $('result');
  if (formula.trim() === '') {
    out.replaceChildren(el('p', { class: 'muted' }, '式を入力してください。'));
    tracePanel.clear();
    return;
  }
  const onServer = target() === 'server';
  if (onServer && !explicit && needsExplicitRun(server, codeBlocksOf(formula).length)) {
    tracePanel.clear();
    out.replaceChildren(el('p', { class: 'muted' }, 'この式は Java コードブロックを含みます。押したときだけ、この PC で実行します。 ',
      el('button', { title: 'compile and run the Java code blocks of this formula on this machine', onclick: () => evaluate({ explicit: true }) }, 'Java で実行')));
    return;
  }
  const started = performance.now();
  const tracing = state.trace === true && !onServer;
  const request = toRequest(state.context, { formula });
  let response;
  if (onServer) {
    response = await server.evalContext(request);
    if (run !== evaluationSequence) return; // a newer evaluation has started
    response = { ...response, result: withWasmDiagnostic(response.result, te, formula) };
  } else {
    response = tracing ? te.evalTrace(request) : te.evalContext(request);
  }
  const { result } = response;
  const ms = performance.now() - started;
  out.replaceChildren();
  if (tracing) tracePanel.show(response, formula);
  else tracePanel.clear();
  if (onServer && state.trace === true) {
    $('trace-summary').textContent = 'サーバ評価（Java）では trace を記録しません。評価先を wasm にすると取れます。';
  }
  if (result.ok) {
    const value = result.value;
    const real = realClassesOf(result);
    const used = stubsUsedBy([formula], state.context.externals);
    const compared = onServer ? compareWithWasm(result, te, request, used.length > 0 || codeBlocksOf(formula).length > 0) : null;
    out.append(
      el('div', { class: 'result-ok' },
        el('div', { class: 'result-value', title: 'String.valueOf(result)' }, result.text,
          onServer ? [' ', el('span', { class: 'target-tag', title: 'evaluated by the real Java evaluator on the server' }, targetLabel('server'))] : null),
        el('dl', {},
          el('dt', { title: 'result kind' }, '型'), el('dd', {}, kindLabel(value)),
          value.f32Bits ? [el('dt', { title: 'IEEE 754 bits' }, 'ビット'), el('dd', {}, value.f32Bits)] : null,
          value.f64Bits ? [el('dt', { title: 'IEEE 754 bits' }, 'ビット'), el('dd', {}, value.f64Bits)] : null,
          el('dt', { title: `evaluation time (${onServer ? 'Java round trip' : 'wasm'})` }, '時間'),
          el('dd', {}, `${ms.toFixed(2)} ms${tracing ? '（trace 込み）' : ''}${onServer ? '（Java との往復）' : ''}`)),
        stubNote(used.filter((stub) => !real.includes(stub.class)), onServer),
        compared ? el('p', { class: 'muted small' }, compared.same ? 'wasm（Rust）の結果と一致。' : `wasm（Rust）の結果と違います: ${compared.text}`) : null,
        onServer && result.codeBlocks && !result.codeBlocks.executed
          ? el('p', { class: 'muted small' }, 'サーバはコードブロックを実行しない設定です（ホストのポリシー、ADR-003）。')
          : null));
    return;
  }
  const failure = describeFailure(catalog, formula, result);
  const stageLabel = { create: '生成（parse）', apply: '評価', request: 'リクエスト', internal: '内部', timeout: 'タイムアウト', server: inVsCode ? 'Java の実行' : 'サーバ接続' }[result.stage] ?? result.stage;
  out.append(el('div', { class: 'result-error' },
    el('div', { class: 'error-head' }, el('span', { class: 'badge' }, failure.code), ` ${stageLabel}で失敗`,
      onServer ? [' ', el('span', { class: 'target-tag' }, targetLabel('server'))] : null),
    el('p', {}, failure.title),
    failure.fix ? el('p', { class: 'fix' }, `修正のヒント: ${failure.fix}`) : null,
    result.error?.message ? el('p', { class: 'muted small', title: 'Java exception message' }, `${result.error.kind}: ${result.error.message}`) : null,
    isMissingStubFailure(result.error) ? missingStubHelp() : null,
    onServer ? el('button', { class: 'link', title: 'evaluate in the browser (wasm, stub values) instead', onclick: () => setTarget('wasm') }, 'wasm（仮の値）で評価し直す') : null,
    failure.from != null ? el('button', { class: 'link', onclick: () => {
      view.dispatch({ selection: { anchor: failure.from, head: Math.max(failure.from, Math.min(failure.to, failure.from + 1)) }, scrollIntoView: true });
      view.focus();
    } }, 'エラー位置へ移動') : null));
}

// ── external stubs: "external（仮の値）" (#216) ──

/** The formula texts the stubs are for: the formula editor and every FormulaInfo `formula:`. */
function formulaTexts() {
  const info = infoText();
  const texts = [view.state.doc.toString()];
  for (const { value } of valuesOf(info, parseFormulaInfo(info), 'formula')) if (value?.text) texts.push(value.text);
  return texts;
}

/** "式から external を追加": a stub row for every external call / code-block class without one. */
function pickExternals() {
  const added = addExternalCandidates(state.context.externals, externalCandidates(formulaTexts()));
  contextChanged();
  return added;
}

/** The "仮の値" mark of a result that used stubs. */
function stubNote(used, onServer = false) {
  if (!used.length) return null;
  return el('p', { class: 'stub-note', title: onServer ? 'external calls answered by the CalculationContext stubs (the server reaches no host class)' : 'external calls answered by the CalculationContext stubs (code blocks are not run in the playground)' },
    el('span', { class: 'stub-tag' }, '仮の値'),
    onServer
      ? ` コードブロック以外の external は Java でも仮の値で代用: ${used.map(stubLabel).join('、')}`
      : ` external（コードブロック含む）は実行されず、仮の値で代用: ${used.map(stubLabel).join('、')}`);
}

// ── evaluation target: wasm（仮の値） / サーバ（本物の Java） (#221) ──

function setTarget(value) {
  state.target = value === 'server' ? 'server' : 'wasm';
  $('eval-target-select').value = target();
  renderTargetNote();
  saveState();
  evaluate();
}

function renderTargetNote() {
  if (inVsCode) {
    $('eval-target-note').textContent = target() === 'server'
      ? '本物の Java（この PC）で評価中。コードブロックは「Java で実行」を押すと実行。ほかの external は仮の値。'
      : 'VS Code 内の wasm で評価（external・コードブロックは仮の値）。';
    return;
  }
  $('eval-target-note').textContent = target() === 'server'
    ? '本物の Java（サーバ）で評価中。external は仮の値、コードブロックはサーバの設定で実行。'
    : 'ブラウザ内の wasm で評価（external・コードブロックは仮の値）。';
}

$('eval-target-select').addEventListener('change', (e) => setTarget(e.target.value));

async function connectServer() {
  if (inVsCode) return; // connectHost: the extension says whether it evaluates (#217)
  const setting = configuredServerUrl(import.meta.env?.VITE_TE_SERVER_EVAL_URL);
  if (!setting) return;
  const url = new URL(setting, document.baseURI).href;
  if (!(await probeServer(url))) return; // GitHub Pages / vite dev: no host answers
  server = createServerRuntime(url);
  $('eval-target').hidden = false;
  $('eval-target-select').value = target();
  renderTargetNote();
  if (target() === 'server') evaluate();
}

/**
 * VS Code (#217): offers the Java target while the user setting allows it. Every document starts
 * on wasm: choosing Java is a decision about the formula on screen, not a saved preference.
 */
function connectHostJava(enabled) {
  server = enabled ? createHostRuntime(evaluateOnHost) : null;
  state.target = 'wasm';
  for (const option of $('eval-target-select').options) {
    if (option.value === 'server') option.textContent = 'Java（本物・この PC）';
  }
  $('eval-target').hidden = !enabled;
  $('eval-target-select').value = target();
  renderTargetNote();
}

/** Help for the missing-stub error of a code-block class. */
function missingStubHelp() {
  return el('p', { class: 'fix' },
    'wasm の評価では、コードブロックの Java は実行されません。CalculationContext の「external（仮の値）」に戻り値を入れてください。 ',
    el('button', { class: 'link', onclick: () => pickExternals() }, '式から external を追加'));
}

// ── CalculationContext panel ──

function renderContext() {
  const c = state.context;
  const settings = $('settings');
  settings.replaceChildren(
    el('label', { title: 'resultType: the calculator result type' }, '結果型',
      select(RESULT_TYPES, c.resultType, (v) => { c.resultType = v; contextChanged(); }, 'resultType')),
    el('label', { title: 'numberType: the representation of arithmetic' }, '数値型',
      select(NUMBER_TYPES, c.numberType, (v) => { c.numberType = v; contextChanged(); }, 'numberType')),
    el('label', { title: 'angle unit of sin/cos/tan' }, '角度',
      select([['degree', '度'], ['radian', 'ラジアン']], c.angle, (v) => { c.angle = v; contextChanged(); }, 'angle')),
    el('label', { title: 'nowHour: read by inTimeRange / inDayTimeRange (empty = unset)' }, 'nowHour',
      el('input', { type: 'number', min: 0, max: 23, step: 1, value: c.nowHour, placeholder: '未設定',
        oninput: (e) => { c.nowHour = e.target.value; scheduleEvaluate(); } })),
    el('label', { title: 'nowDayOfWeek: read by inDayTimeRange (1 = MONDAY)' }, 'nowDayOfWeek',
      select([['', '未設定'], ...DAYS.map((d, i) => [d, `${d} (${i + 1})`])], c.nowDayOfWeek, (v) => { c.nowDayOfWeek = v; contextChanged(); }, 'nowDayOfWeek')),
  );

  const rows = $('variables');
  rows.replaceChildren(...c.variables.map((v, index) => {
    const known = catalogVariableHint(v.name);
    return el('tr', {},
      el('td', {}, el('input', { value: v.name, placeholder: 'name', title: 'variable name (without $)', 'aria-label': '変数名',
        onchange: (e) => { v.name = e.target.value.trim().replace(/^\$/, ''); contextChanged(); } }),
        known ? el('div', { class: 'hint', title: known }, known) : null),
      el('td', {}, select(VARIABLE_TYPES, v.type, (t) => { v.type = t; if (t === 'boolean' && !['true', 'false'].includes(v.value)) v.value = 'true'; contextChanged(); }, 'type')),
      el('td', {}, v.type === 'boolean'
        ? select(['true', 'false'], v.value, (x) => { v.value = x; scheduleEvaluate(); }, 'value')
        : el('input', { value: v.value, placeholder: 'value', 'aria-label': '値', oninput: (e) => { v.value = e.target.value; scheduleEvaluate(); } })),
      el('td', {}, el('button', { class: 'icon', title: 'remove', 'aria-label': '削除', onclick: () => { c.variables.splice(index, 1); contextChanged(); } }, '×')));
  }));

  const externals = $('externals');
  externals.replaceChildren(...c.externals.map((x, index) => el('tr', {},
    el('td', {}, el('input', { value: x.class, placeholder: 'sample.Fee', title: 'fully qualified class name (after import)', onchange: (e) => { x.class = e.target.value.trim(); contextChanged(); } })),
    el('td', {}, el('input', { value: x.method, placeholder: 'method', onchange: (e) => { x.method = e.target.value.trim(); contextChanged(); } })),
    el('td', {}, el('input', { class: 'narrow', value: x.arity ?? '', placeholder: '任意', title: 'argument count (empty = any)', onchange: (e) => { x.arity = e.target.value.trim(); contextChanged(); } })),
    el('td', {}, el('input', { type: 'checkbox', checked: x.registered !== false, title: 'registered: an instance is set in the context (unchecked = CalculationException)', onchange: (e) => { x.registered = e.target.checked; contextChanged(); } })),
    el('td', {}, select(RETURN_TYPES, x.returnType ?? 'float', (t) => { x.returnType = t; contextChanged(); }, 'return type')),
    el('td', {}, el('input', { value: x.value ?? '', placeholder: '戻り値', disabled: x.returnType === 'null', oninput: (e) => { x.value = e.target.value; scheduleEvaluate(); } })),
    el('td', {}, el('button', { class: 'icon', title: 'remove', 'aria-label': '削除', onclick: () => { c.externals.splice(index, 1); contextChanged(); } }, '×')))));
}

function catalogVariableHint(name) {
  if (!name) return '';
  const v = catalog.variables.find((x) => x.name === name);
  return v ? ja(v.description) : '';
}

function typeFromCatalog(name) {
  const v = catalog.variables.find((x) => x.name === name);
  const t = v?.type;
  if (t === 'boolean' || t === 'string') return t;
  return 'float';
}

$('add-variable').addEventListener('click', () => {
  state.context.variables.push({ name: '', type: 'float', value: '0' });
  contextChanged();
});
$('add-external').addEventListener('click', () => {
  state.context.externals.push({ class: '', method: '', arity: '', registered: true, returnType: 'float', value: '0' });
  contextChanged();
});
$('pick-externals').addEventListener('click', () => {
  const added = pickExternals();
  $('externals-status').textContent = added.length ? `${added.length} 件追加しました。` : '追加する候補はありません（全部の external に仮の値があります）。';
});
$('pick-variables').addEventListener('click', () => {
  const formula = view.state.doc.toString();
  const declared = declaredVariables(formula);
  const have = new Set(state.context.variables.map((v) => v.name));
  for (const name of referencedVariables(formula)) {
    if (have.has(name) || declared.has(name) || name === 'nowHour' || name === 'nowDayOfWeek') continue;
    const type = typeFromCatalog(name);
    state.context.variables.push({ name, type, value: type === 'boolean' ? 'false' : type === 'string' ? '' : '0' });
  }
  contextChanged();
});

// ── examples ──

const exampleSelect = $('examples');
exampleSelect.append(...EXAMPLES.map((e) => el('option', { value: e.id }, e.title)));
exampleSelect.addEventListener('change', () => {
  const example = EXAMPLES.find((e) => e.id === exampleSelect.value);
  if (!example) return;
  state.context = contextOf(example);
  view.dispatch({ changes: { from: 0, to: view.state.doc.length, insert: example.formula } });
  exampleSelect.value = '';
  contextChanged();
});

// ── FormulaInfo panel ──

const analyzeInfo = (text) => {
  const keys = formulaInfoKeys(catalog);
  return analyzeFormulaInfo(text, { lexicon: lexiconOf(catalog), isKnownKey: (key) => isKnownKey(keys, key) });
};
const infoView = new EditorView({
  doc: state.formulaInfo ?? FORMULA_INFO_SAMPLE,
  parent: $('formula-info'),
  extensions: [
    basicSetup,
    EditorView.lineWrapping,
    autocompletion({ override: [formulaInfoCompletionSource(() => te, currentCatalog, contextVariables)], activateOnTyping: true }),
    formulaInfoHover(currentCatalog, contextVariables, contextExternals),
    lintGutter(),
    syntaxView(analyzeInfo),
    linter((v) => {
      if (!te) return [];
      const text = v.state.doc.toString();
      return diagnoseFormulaInfo(te, catalog, text, state.context.variables.map((x) => x.name), analyzeInfo(text)).map(toLint);
    }, { delay: 300 }),
    EditorView.updateListener.of((update) => {
      if (!update.docChanged) return;
      state.formulaInfo = update.state.doc.toString();
      saveState();
    }),
    EditorView.contentAttributes.of({ 'aria-label': 'FormulaInfo' }),
  ],
});
const infoText = () => infoView.state.doc.toString();
function setInfoText(text) {
  infoView.dispatch({ changes: { from: 0, to: infoView.state.doc.length, insert: text } });
}

function simpleType(javaName) {
  if (!javaName) return null;
  const simple = javaName.split('.').pop().toLowerCase();
  return ({ integer: 'int' })[simple] ?? simple;
}

function renderFormulaInfo(result, evaluated) {
  const out = $('formula-info-result');
  out.replaceChildren();
  if (!result.ok && !result.formulas) {
    const error = result.error ?? {};
    out.append(el('div', { class: 'result-error' },
      el('div', { class: 'error-head' }, el('span', { class: 'badge' }, error.kind ?? result.stage), ' 読み込みに失敗'),
      el('p', {}, error.message ?? result.message ?? JSON.stringify(result))));
    return;
  }
  const table = el('table', { class: 'grid' },
    el('thead', {}, el('tr', {}, el('th', {}, 'calculatorName'), el('th', {}, 'resultType'), el('th', {}, 'backend'),
      el('th', {}, '式'), evaluated ? el('th', {}, '結果') : null, el('th', {}, ''))),
    el('tbody', {}, result.formulas.map((f) => {
      const info = f.info;
      let cell = null;
      if (evaluated) {
        const real = realClassesOf(result);
        const used = f.value
          ? stubsUsedBy([info.formulaText], state.context.externals).filter((stub) => !real.includes(stub.class)) : [];
        cell = f.value
          ? el('td', { class: 'ok' }, f.value.value === undefined ? kindLabel(f.value) : String(f.value.value),
            used.length ? [' ', el('span', { class: 'stub-tag', title: `仮の値で代用: ${used.map(stubLabel).join('、')}` }, '仮の値')] : null)
          : el('td', { class: 'ng', title: f.error?.message ?? '' }, `${f.error?.kind ?? 'error'}`,
            isMissingStubFailure(f.error) ? [' ', el('button', { class: 'link', title: f.error.message, onclick: () => pickExternals() }, '仮の値を追加')] : null);
      }
      return el('tr', {},
        el('td', {}, info.calculatorName ?? info.name ?? ''),
        el('td', {}, simpleType(info.resultType) ?? ''),
        el('td', {}, info.executionBackend ?? ''),
        el('td', {}, el('code', {}, info.formulaText.length > 80 ? `${info.formulaText.slice(0, 80)}…` : info.formulaText)),
        cell,
        el('td', {}, el('button', { class: 'link', title: 'open this formula in the editor with its result / number type', onclick: () => {
          const rt = simpleType(info.resultType);
          const nt = simpleType(info.numberType);
          if (RESULT_TYPES.includes(rt)) state.context.resultType = rt;
          if (NUMBER_TYPES.includes(nt)) state.context.numberType = nt;
          view.dispatch({ changes: { from: 0, to: view.state.doc.length, insert: info.formulaText } });
          contextChanged();
        } }, 'エディタで開く')));
    })));
  out.append(table);
}

$('load-info').addEventListener('click', () => {
  if (!te) return;
  renderFormulaInfo(te.load(infoText()).result, false);
});
$('run-info').addEventListener('click', async () => {
  if (!te) return;
  const request = toRequest(state.context, { document: infoText() });
  if (target() === 'server') {
    renderFormulaInfo((await server.runContext(request)).result, true);
    return;
  }
  renderFormulaInfo(te.runContext(request).result, true);
});
$('sample-info').addEventListener('click', () => {
  setInfoText(FORMULA_INFO_SAMPLE);
});

// ── Trace panel (stage 3) ──

function describeStep(node) {
  const runtime = (catalog.runtimeErrors ?? []).find((r) => r.kind === node.error.kind);
  return {
    code: node.error.kind,
    title: runtime ? ja(runtime.description) : node.error.message,
    fix: runtime?.fix ? ja(runtime.fix) : '',
  };
}

const tracePanel = createTracePanel({
  tree: $('trace-tree'), step: $('trace-step'), summary: $('trace-summary'), failure: $('trace-failure'),
}, view, describeStep);

const traceToggle = $('trace-enabled');
traceToggle.checked = state.trace === true;
traceToggle.addEventListener('change', () => {
  state.trace = traceToggle.checked;
  $('trace-hint').hidden = state.trace;
  evaluate();
});
$('trace-hint').hidden = state.trace === true;
$('trace-once').addEventListener('click', () => {
  traceToggle.checked = true;
  state.trace = true;
  $('trace-hint').hidden = true;
  evaluate();
});
$('trace-collapse').addEventListener('change', (e) => tracePanel.setCollapse(e.target.checked));

// ── Catalog panel (stage 4) ──

function renderCatalogCounts() {
  $('catalog-counts').textContent = `カタログ: 変数 ${catalog.variables.length} / 関数 ${catalog.functions.length} / エラーコード ${catalog.errorCodes.length}`
    + `${hostCatalogLabel ? ` · ${hostCatalogLabel}` : ''}`;
}

let hostCatalogLabel = '';
const catalogPanel = createCatalogPanel($('catalog'), {
  bundled: bundledCatalog,
  edited: catalog,
  onChange(edited) {
    catalog = edited;
    saveCatalogOverride();
    renderCatalogCounts();
    renderContext();
    forceLinting(view);
    forceLinting(infoView);
    refreshSyntax(view);
    refreshSyntax(infoView);
    scheduleEvaluate();
  },
});

// ── VS Code webview host (stage 5) ──

connectHost({
  init(message) {
    connectHostJava(message.javaEval === true);
    if (typeof message.formula === 'string' && message.formula.trim() !== '') {
      view.dispatch({ changes: { from: 0, to: view.state.doc.length, insert: message.formula } });
    }
    if (typeof message.formulaInfo === 'string' && message.formulaInfo.trim() !== '') {
      setInfoText(message.formulaInfo);
    }
    // #216: the external stubs stay (saved state); calls / code-block classes of the opened
    // document that have none get a row to fill in.
    addExternalCandidates(state.context.externals, externalCandidates(formulaTexts()));
    saveState();
    $('host-status').textContent = message.documentName ? `VS Code: ${message.documentName} から読み込みました。` : '';
    hostCatalogLabel = message.catalogLabel ?? '';
    catalog = mergeOverride(bundledCatalog, message.catalogOverride ?? {});
    catalogPanel.load(catalog);
    renderCatalogCounts();
    renderContext();
    refreshSyntax(view);
    refreshSyntax(infoView);
    if (te) {
      forceLinting(view);
      forceLinting(infoView);
    }
    scheduleEvaluate();
  },
  javaEval(message) {
    connectHostJava(message.enabled === true);
    scheduleEvaluate();
  },
  saved(message) {
    hostCatalogLabel = message.catalogLabel ?? hostCatalogLabel;
    renderCatalogCounts();
    $('host-status').textContent = message.message ?? '';
  },
});
if (inVsCode) document.documentElement.classList.add('in-vscode');
// Grammar links (UBNF, railroad diagrams): a new tab on the web; the webview blocks plain
// navigation, so the extension opens them (vscode.env.openExternal).
document.addEventListener('click', (event) => {
  // #216: help links (#help-java-code-block) open #214's help, or the README before it exists.
  const help = event.target.closest?.('a[data-help]');
  if (help) {
    event.preventDefault();
    openHelp(help.dataset.help);
    return;
  }
  const link = event.target.closest?.('a[data-external]');
  if (!link || !inVsCode) return;
  event.preventDefault();
  openExternal(link.href);
});

// ── guided tour and help (issue #214) ──

const tour = createTour({
  hooks: {
    snapshotState: () => ({
      formula: view.state.doc.toString(),
      formulaInfo: infoText(),
      trace: state.trace === true,
      context: JSON.parse(JSON.stringify(state.context)),
    }),
    restoreState: (snapshot) => {
      view.dispatch({ changes: { from: 0, to: view.state.doc.length, insert: snapshot.formula } });
      setInfoText(snapshot.formulaInfo);
      state.context = snapshot.context;
      traceToggle.checked = snapshot.trace;
      state.trace = snapshot.trace;
      $('trace-hint').hidden = state.trace;
      contextChanged();
    },
    loadSampleForTour: () => {
      const example = EXAMPLES.find((e) => e.id === 'fraud-alert');
      state.context = contextOf(example);
      view.dispatch({ changes: { from: 0, to: view.state.doc.length, insert: example.formula } });
      setInfoText(FORMULA_INFO_SAMPLE);
      contextChanged();
    },
    actions: {
      'trace-once': () => $('trace-once').click(),
      // #216: the Java code-block sample (colouring in the editor, its stub in external（仮の値）).
      'java-code-block-sample': () => {
        const example = EXAMPLES.find((e) => e.id === 'java-code-block');
        state.context = contextOf(example);
        view.dispatch({ changes: { from: 0, to: view.state.doc.length, insert: example.formula } });
        contextChanged();
      },
    },
  },
});
$('tour-button').addEventListener('click', () => tour.start());

const help = createHelp({ onReplayTour: () => tour.start() });
$('help-button').addEventListener('click', () => help.open());
// #216: code-block hovers / the external section link to #help-java-code-block (editor-support.js openHelp).
window.addEventListener('te:open-help', () => help.open());

tour.maybeAutoPrompt();

// ── start ──

renderContext();
renderCatalogCounts();
createRuntime(new URL('tinyexpression.wasm', document.baseURI).href).then((runtime) => {
  te = runtime;
  const version = te.version();
  $('version').textContent = `tinyexpression ${version.version} (wasm ${(te.size / 1024 / 1024).toFixed(1)} MB, ubnfc ${version.ubnfc.slice(0, 7)})`;
  // Issue #211: whether this loader closes a block at `---END_OF_PART---` + trailing spaces.
  const probe = te.load('calculatorName:a\nformula:\n1\n---END_OF_PART--- \n').result;
  setEndMarkTrailingSpace(probe.ok === true && probe.formulas?.[0]?.info?.formulaText === '1');
  refreshSyntax(infoView);
  forceLinting(view);
  forceLinting(infoView);
  evaluate();
  connectServer();
}).catch((error) => {
  $('result').replaceChildren(el('div', { class: 'result-error' }, `tinyexpression.wasm を読み込めませんでした: ${error.message}`));
});
