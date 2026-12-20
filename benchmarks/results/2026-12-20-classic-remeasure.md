# Classic（Java / Rust）の再計測と本番の上限（2026-12-20）

unlaxer-parser [#1147](https://github.com/opaopa6969/unlaxer-parser/issues/1147) の記録。TinyExpression 3.0.0 の文法を、
unlaxer-parser 4.0.0 と、その後の性能 PR（#1199・#1201・#1202）を入れた master `66db03e4` で測った。

## 結論

1. **本番の 2 つの上限を、Java と Rust の両方で満たす。** Safe memo の全標本（初回・JVM の温め中・診断 3 設定を含む）の最大値。

   | 式 | 上限 | Java | Rust |
   |---|---:|---:|---:|
   | fraud 5 式 | 1 秒 | 0.56 秒 | 0.008 秒 |
   | 深い `if` 3 式（最大 24 段） | 10 秒 | 0.96 秒 | 0.042 秒 |

   4.0.0 でも満たしていた（Java 0.64 秒・1.41 秒、Rust 0.022 秒・0.100 秒）。2026-09-20 の記録は 3.323 秒と期限切れだった。
2. **Rust は 4.0.0 から大きく速くなった。** 既定の診断設定で、解析の時間が 72〜95% 減った。
3. **Java も既定の診断設定では速くなった。** 300 回温めた比較で -17〜-57%。`DETAILED` は差が揺れの範囲だった。
4. **memo は必要。** memo なしでは、fraud の長い 3 式と深い `if` の 3 式が 30 秒で終わらない。

## 「legacy」の memo について

#1147 は Safe と legacy の両方の計測を求めている。当時の公開版の legacy memo は、今の版にはない。
`ParseContext.enableMemoize()` は残っているが、Safe（`SAFE_FAILURES`）を使うだけの互換の入口になった（unlaxer-parser #194）。
製品の入口 `ClassicP4PreferredAstMapper` も既定で Safe を使う。このため、別に測る対象はない。代わりに memo なしを測った。

## 条件

- TinyExpression `f1fec3bd`（v3.0.0、root の認識は 1 回だけ）。unlaxer-parser `28be8f79`（v4.0.0）と `66db03e4`。
- unlaxer-parser の `scripts/run-tiny-classic-benchmark.py --mode verify`。Rust は Java が生成したものと Rust が生成したものの 2 つを測り、
  受理・AST・位置・診断が Java と一致することも標本ごとに確かめている（違いは 0 件）。
- 1 つの条件で初回 1 + 温め 5 + 計測 10。4.0.0 と master を交互に 3 回。表の値は各回の中央値の、3 回の中央値。
- AMD Ryzen 9 7950X（32 論理 CPU）、WSL2、Oracle JDK 21.0.9、rustc 1.85.0（opt-level 3）。
- **専用のホストではない。** ほかの仕事が常に動いていて、load average は Safe の計測の開始時に 6〜9、温めた Java の比較では
  一時 20 前後だった。時間の数 % から 2 割の差は読まない。Rust の比較の根拠には、負荷に左右されない命令数を使う。

## Safe memo、既定の診断（`DETAILED_ON_FAILURE`）、計測 10 回の中央値（ms）

| 式 | Rust 4.0.0 | Rust master | 差 | Java 4.0.0 | Java master | Java 初回（master） |
|---|---:|---:|---:|---:|---:|---:|
| fraud-1 | 8.73 | 1.89 | -78% | 26.4 | 18.3 | 338 |
| fraud-2 | 2.06 | 0.48 | -76% | 9.8 | 6.9 | 272 |
| fraud-3 | 0.98 | 0.27 | -72% | 4.8 | 4.0 | 272 |
| fraud-4 | 8.96 | 2.01 | -78% | 25.2 | 17.3 | 353 |
| fraud-5 | 9.57 | 2.18 | -77% | 32.5 | 20.3 | 344 |
| nested-if-8 | 11.37 | 2.15 | -81% | 31.1 | 22.3 | 356 |
| nested-if-16-reject | 12.08 | 1.89 | -84% | 20.6 | 9.1 | 292 |
| nested-if-24 | 66.71 | 13.87 | -79% | 81.9 | 67.8 | 558 |
| complex | 5.35 | 1.11 | -79% | 15.3 | 9.1 | 302 |
| comparison-heavy | 5.78 | 0.43 | -93% | 9.1 | 7.8 | 252 |
| flat-arithmetic | 16.77 | 0.76 | -95% | 24.3 | 14.4 | 344 |
| large-match | 30.75 | 5.67 | -82% | 70.3 | 73.5 | 503 |

Rust の `DETAILED` は -51〜-76%。Java の値は温めが 5 回だけなので JIT の途中であり、版の比較には次の表を使う。

## Java を 300 回温めたときの比較（100 回の中央値、3 回の中央値、ms）

| 式 | 診断 | 4.0.0 | master | 差 | 3 回の範囲（4.0.0 / master） |
|---|---|---:|---:|---:|---|
| large-match | 既定 | 41.2 | 34.0 | -17% | 31.9〜66.5 / 18.8〜44.3 |
| flat-arithmetic | 既定 | 13.8 | 6.0 | -57% | 12.8〜19.0 / 4.8〜6.0 |
| complex | 既定 | 5.7 | 4.1 | -28% | 5.6〜6.1 / 3.3〜7.0 |
| large-match | `DETAILED` | 50.3 | 47.5 | 揺れの中 | 49.5〜63.6 / 45.2〜66.3 |
| flat-arithmetic | `DETAILED` | 22.0 | 20.8 | 揺れの中 | 20.5〜37.3 / 17.7〜21.4 |
| complex | `DETAILED` | 9.2 | 9.2 | 揺れの中 | 8.7〜13.6 / 8.1〜14.8 |
| nested-if-16-reject | `DETAILED` | 20.3 | 25.0 | 揺れの中 | 19.8〜27.3 / 21.3〜29.9 |
| nested-if-24 | `DETAILED` | 286 | 250 | 揺れの中 | 189〜334 / 176〜284 |
| fraud-2 | `DETAILED` | 5.6 | 4.8 | 揺れの中 | 5.0〜6.8 / 4.2〜6.5 |

`DETAILED` を測り直したのは、温め 5 回の計測で master が遅く見える式があったため。`nested-if-16-reject` は中央値では 3 回とも
master が大きいが、各回の最小値は 15.8 / 15.1 / 17.0 対 15.9 / 16.5 / 18.9 で、負荷の揺れと区別できない。
`nested-if-24` が 5 回の温めより遅いのは、ほかの仕事と重なった時間帯に測ったためで、版の違いではない（両方とも遅い）。

## memo なし、既定の診断（温め 1 + 計測 2、30 秒で打ち切り、ms）

| 式 | Rust 4.0.0 | Rust master | Java 4.0.0 | Java master |
|---|---:|---:|---:|---:|
| complex | 358 | 64.1 | 339 | 355 |
| comparison-heavy | 40.7 | 1.3 | 54.2 | 22.4 |
| flat-arithmetic | 15.6 | 1.4 | 46.9 | 48.5 |
| large-match | 221 | 77.4 | 1,038 | 561 |
| fraud-2 | 1,270 | 110 | 794 | 215 |
| fraud-3 | 23.4 | 1.9 | 76.4 | 25.9 |
| fraud-1・4・5、nested-if-8・16・24 | 30 秒超 | 30 秒超 | 30 秒超 | 30 秒超 |

標本が 2 つだけなので、桁を見るためのもの。

## Rust の命令数（100 万命令 / 回、Safe memo）

時間と違い、負荷に左右されない。`2435ca43` は、名前付き空白のあいだ memo が止まる不具合（unlaxer-parser #1188）を直す前の開発版。

| 式 | 診断 | `2435ca43`（#1188 の修正の前） | 4.0.0 | 性能 PR の後（`99140a7c`、内容は `66db03e4` と同じ） |
|---|---|---:|---:|---:|
| complex | 既定 | 2,778.6 | 26.9 | 10.1 |
| complex | `Detailed` | 2,839.1 | 32.2 | 21.5 |
| fraud-1 | 既定 | 時間切れ | 47.7 | 18.4 |
| fraud-2 | 既定 | 7,436.4 | 10.8 | 4.6 |
| fraud-4 | 既定 | 時間切れ | 48.4 | 20.1 |
| nested-if-24 | 既定 | 時間切れ | 399.7 | 169.6 |
| large-match | 既定 | 1,882.7 | 143.1 | 47.0 |
| flat-arithmetic | 既定 | 101.4 | 61.8 | 9.9 |

4.0.0 までに大きく減ったのは、主に #1188 の修正で memo が名前付き空白の中でも働くようになったため。
字下げの文法を足した #1163 の前後（生データの `2435ca43` と `a81a22b0` の列）の差は、既定の診断で ±0.1% 以内だった。全条件は `rust-instructions.tsv` にある。

## 2026-09-20 の complex.tiny との比較

[前回](2026-09-20-final-java-rust-complex.md) の parse+map は、Java Safe 347.9 ms・Off 7,742 ms、Rust Safe 89.5 ms・Off 960 ms。
今回は Java Safe 4.1 ms（300 回温めた値）・Off 355 ms、Rust Safe 1.1 ms・Off 64 ms。前回は JMH と Criterion、今回は別の harness で、
文法も 3.0.0 に変わっているので、比率は目安として読む。

## 採否

- 性能 PR（#1199・#1201・#1202）は採用のまま。Rust の利得は命令数でも裏付けがあり、Java に後退は見つからなかった。
- TinyExpression の既定（Safe memo）は変えない。上限に対する余裕は、Java の初回で fraud が 1.8 倍、深い `if` が 10 倍。
- Java の初回の 0.25〜0.56 秒は、ほとんどがクラスの読み込みと JIT の前の実行である（同じ式の 2 回目以降は数 ms〜数十 ms）。
  ここを縮める作業は、必要になったときに別の issue にする。

## 生データ

`raw/2026-12-20-classic-remeasure/`

- `harness-samples.tsv.gz`: Safe 3 回 × 2 版と memo なしの全標本
- `java-steady-samples.tsv.gz`・`java-steady-cpu.tsv`: 300 回温めた Java の全標本と process の CPU 時間
- `memo-off-timeouts.tsv`: memo なしで打ち切った条件
- `rust-instructions.tsv`: 命令数（`timeout` は 60 秒か 15 秒で打ち切り）
- `environment.json`: 実行ごとの版・道具・load average
