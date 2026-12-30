// Compares the old (ubnfc) and new (type-neutral) check results: TE codes, offsets and the
// playground completion candidates.
import { readFileSync } from 'node:fs';
const repo = process.argv[2];
const { parseDiagnostic } = await import(`${repo}/playground/src/diagnostics.js`);
const { codePointToIndex } = await import(`${repo}/playground/src/context.js`);
const catalog = JSON.parse(readFileSync(`${repo}/catalog/tinyexpression-catalog.json`, 'utf8'));
const read = (f) => readFileSync(f, 'utf8').trim().split('\n').map((l) => JSON.parse(l));

const errors = read('res-errors.jsonl');
const tally = {};
const bump = (k) => { tally[k] = (tally[k] ?? 0) + 1; };
const changed = [];
for (const r of errors) {
  const o = r.old, n = r.new;
  if (o.ok && n.ok) { bump('both-ok'); continue; }
  if (o.ok && !n.ok) { bump('NEW-REJECTS'); changed.push({ text: r.text, why: 'new rejects', n }); continue; }
  if (!o.ok && n.ok) { bump('new-accepts'); continue; }
  // both reject
  const key = `old:${o.stage}/new:${n.stage}`;
  bump(key);
  if (o.stage === 'parse' && n.stage === 'parse') {
    const od = parseDiagnostic(catalog, r.text, { offset: o.offset, expected: o.expected });
    const nd = parseDiagnostic(catalog, r.text, { offset: n.offset, expected: n.expected });
    const sameOffset = o.offset === n.offset;
    bump(sameOffset ? 'parse/same-offset' : (n.offset > o.offset ? 'parse/offset-later' : 'parse/offset-earlier'));
    bump(od.code === nd.code ? 'parse/same-TE' : `parse/TE ${od.code}->${nd.code}`);
    const lost = (o.expected ?? []).filter((e) => !(n.expected ?? []).includes(e));
    if (sameOffset) bump(lost.length ? 'parse/same-offset/expected-lost' : 'parse/same-offset/expected-superset');
    if (!sameOffset || od.code !== nd.code || lost.length)
      changed.push({ text: r.text, o: [o.offset, od.code], n: [n.offset, nd.code], lost });
  } else if (o.stage === 'parse' && n.stage === 'type') {
    const sameAt = n.span && n.span[0] === o.offset;
    bump(sameAt ? 'parse->type/same-offset' : (n.span && n.span[0] > o.offset ? 'parse->type/later' : 'parse->type/earlier'));
    changed.push({ text: r.text, o: [o.offset, o.stage], n: [n.span, n.message] });
  }
}
console.log('== errors', JSON.stringify(tally, null, 1));
const show = (process.argv[3] ?? '') === 'v';
if (show) for (const c of changed) console.log(JSON.stringify(c));

// completion: the playground's expectedAt + allowed()
const prefixes = read('res-prefix.jsonl');
const names = [
  ...catalog.functions.filter((f) => f.kind === 'function').map((f) => f.name),
  ...catalog.keywords.map((k) => k.name),
  ...catalog.values.map((v) => v.name),
];
function allowed(text, r) {
  if (r.ok || r.stage !== 'parse') return null;
  const at = codePointToIndex(text, r.offset);
  if (at !== text.length && text.slice(at).trim() !== '') return null;
  const e = new Set(r.expected);
  return { names: names.filter((x) => e.has(x)), variable: e.has('$') };
}
const ct = {};
const cb = (k) => { ct[k] = (ct[k] ?? 0) + 1; };
const lostAll = {};
for (const r of prefixes) {
  const a = allowed(r.text, r.old), b = allowed(r.text, r.new);
  if (a === null && b === null) { cb('both-unfiltered'); continue; }
  if (a !== null && b === null) { cb('new-unfiltered(all names)'); continue; }
  if (a === null && b !== null) { cb('NEW-FILTERS'); if (show) console.log('filters', JSON.stringify(r.text)); continue; }
  const lost = a.names.filter((x) => !b.names.includes(x));
  const gained = b.names.filter((x) => !a.names.includes(x));
  if (a.variable && !b.variable) cb('LOST-$');
  cb(lost.length ? 'LOST-names' : (gained.length ? 'superset' : 'same'));
  for (const x of lost) lostAll[x] = (lostAll[x] ?? 0) + 1;
  if (lost.length && show) console.log('lost', JSON.stringify(r.text), lost.join(' '));
}
console.log('== completion', JSON.stringify(ct, null, 1), 'lost names', JSON.stringify(lostAll));
