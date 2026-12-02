# Lab 12 - B222270044 - Г. Оргилсайхан

**Сэдэв:** Загварт суурилсан тест ба мини bounded model checker — бохь зарагч машины FSM (F.CSA313, 2026)

```
$ java -version
openjdk version "25.0.5.1" 2026-11-17
OpenJDK Runtime Environment (build 25.0.5.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 25.0.5.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 25.0.5.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-25-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-44-generic", arch: "amd64", family: "unix"
```

Орчин: Ubuntu 26.04.1 LTS · OpenJDK 25 (`maven.compiler.release` = 17) · Maven 3.9.12 · JUnit 5.10.2 · Mermaid (GitHub README-д шууд рендерлэгдэнэ)

Starter commit: `8b730fc` — `src/main/.../GumballMachine.java`-г зөвхөн Хэсэг D2-ын засварын commit-д өөрчилнө.

## Товч үр дүн

| Үзүүлэлт | Утга |
|---|---|
| FSM (Хэсэг A) | 3 төлөв, **13 шилжилт + эхлэлийн 2**, `refill(n ≤ 0)` тэмдэглэл — Mermaid |
| Шилжилтийн тест (Хэсэг B) | **17 тест, бүгд ногоон** (шилжилтийн хамралт 15/15) — `results/mvn-test-B.txt` |
| Checker, засварын өмнө (Хэсэг C) | **4095** дараалал (хоосныг хасвал 4092), **196** зөрчилтэй (I1: 0, I2: 0, I3: 196) — `results/checker-bug.txt` |
| Хамгийн богино сөрөг жишээ | эхний бохь = 1, **`[insertCoin, turnCrank]`** → `SOLD_OUT`, `hasCoin=true` → I3 |
| Алдаа | `turnCrank()`-ийн SOLD_OUT салбарт `hasCoin = false` мартагдсан |
| Регресс тест (D1) | засварын өмнө **улаан**: 18-аас 1 унасан — `results/mvn-test-regression-red.txt` |
| Checker, засварын дараа (D2) | 4095 дараалал, **0** зөрчил — `results/checker-clean.txt` |
| Эцсийн `mvn clean test` | **19 / 19 ногоон** — `results/mvn-test-final.txt` |

## Явц

- [x] Алхам 1 — Starter commit
- [x] Хэсэг A — Mermaid FSM (13 шилжилт + эхлэлийн 2)
- [x] Хэсэг B — шилжилтийн 100% хамралттай тестүүд (17 тест, бүгд ногоон)
- [x] Хэсэг C — мини bounded model checker (4095 дараалал, 196 зөрчилтэй, хамгийн богино сөрөг жишээ гүн 2)
- [x] Хэсэг D — D1 регресс тест улаан (18 тест, 1 унасан) → D2 засвар → checker 4095 / 0 зөрчил, 19/19 ногоон
- [x] Дүгнэлт

## Хэсэг A: FSM (Mermaid)

Спецификацийг `GumballMachine.java`-ийн толгойн тайлбараас уншиж зурсан. Шошго нь лекцийн `event [guard] / activity (буцаах утга)` хэлбэртэй; шилжилт бүрийг `T1`…`T13` дугаартай болгосон (Хэсэг B-гийн хүснэгт ба тестийн нэртэй тулгахад). Өөр рүүгээ буцах (үл тоомсорлогдох) шилжилтүүдийг ч бүгдийг нь зурсан.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : T1 insertCoin / hasCoin=true (true)
    IDLE --> IDLE : T2 ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : T3 turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : T4 refill(n) [n > 0] / gumballs += n (true)

    READY --> READY : T5 insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : T6 ejectCoin / hasCoin=false, зоос буцаана (true)
    READY --> IDLE : T7 turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : T8 turnCrank [gumballs == 1] / бохь гаргана (true)
    READY --> READY : T9 refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : T10 insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : T11 ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : T12 turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : T13 refill(n) [n > 0] / gumballs += n (true)

    note right of SOLD_OUT
        Дурын төлөв + refill(n ≤ 0)
        өөрчлөлтгүй (false)
    end note
```

**Тоолол:** 3 төлөв × 4 event = 12; READY + turnCrank нь guard-аараа хоёр өөр шилжилт (`[gumballs > 1]` → IDLE, `[gumballs == 1]` → SOLD_OUT) болж нийт **13** (IDLE 4, READY 5, SOLD_OUT 4) + эхлэлийн **2**. `refill(n ≤ 0)` нь аль ч төлөвт өөрчлөлтгүй `false` буцаадаг тул диаграмд тэмдэглэл (note) болгож, хүснэгтэд нэг мөрөөр оруулна.

**Ажиглалт.** Спецификаци `hasCoin` талбарыг зөвхөн insertCoin («зоос хүлээж авна») ба ejectCoin («зоос буцааж») дээр нэрлэдэг; turnCrank-ийн activity нь зөвхөн «бохь гаргана». Тиймээс диаграмын turnCrank шошгонд (T7, T8) `hasCoin`-ийн өөрчлөлт бичигдээгүй — `hasCoin` ба төлөвийн уялдааг зөвхөн инвариант I3 (`hasCoin ⇔ state == READY`) л тодорхойлж байна.

## Хэсэг B: Шилжилтийн 100% хамралттай тестүүд

`src/test/java/mn/edu/must/sqat/GumballMachineTest.java` — шилжилт бүрд нэг тест. Тест бүр: төлөвт хүргэх хамгийн богино бэлтгэл (`idle(n)` = байгуулагч, `ready(n)` = байгуулагч + insertCoin, `soldOut()` = `new GumballMachine(0)`) → event-ийн нэг дуудалт → assert. **Oracle = диаграмын шошго:** очих төлөв, буцаах утга (`true`/`false`), үлдэгдэл (`gumballs`), `dispensed`; activity-д `hasCoin` нэрлэгдсэн T1, T6-д `hasCoin`.

| № | Эх төлөв | Event | Guard | Очих төлөв | Буцаах | Тестийн нэр |
|---|---|---|---|---|---|---|
| S1 | `[*]` | `new GumballMachine(n)` | `n > 0` | IDLE | — | `s1_init_positive_toIdle` |
| S2 | `[*]` | `new GumballMachine(n)` | `n == 0` | SOLD_OUT | — | `s2_init_zero_toSoldOut` |
| T1 | IDLE | insertCoin | — | READY | true | `t01_idle_insertCoin_toReady` |
| T2 | IDLE | ejectCoin | — | IDLE | false | `t02_idle_ejectCoin_ignored` |
| T3 | IDLE | turnCrank | — | IDLE | false | `t03_idle_turnCrank_ignored` |
| T4 | IDLE | refill(n) | `n > 0` | IDLE | true | `t04_idle_refill_staysIdle` |
| T5 | READY | insertCoin | — | READY | false | `t05_ready_insertCoin_ignored` |
| T6 | READY | ejectCoin | — | IDLE | true | `t06_ready_ejectCoin_toIdle` |
| T7 | READY | turnCrank | `gumballs > 1` | IDLE | true | `t07_ready_turnCrank_moreThanOne_toIdle` |
| T8 | READY | turnCrank | `gumballs == 1` | SOLD_OUT | true | `t08_ready_turnCrank_lastGumball_toSoldOut` |
| T9 | READY | refill(n) | `n > 0` | READY | true | `t09_ready_refill_staysReady` |
| T10 | SOLD_OUT | insertCoin | — | SOLD_OUT | false | `t10_soldOut_insertCoin_rejected` |
| T11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | false | `t11_soldOut_ejectCoin_ignored` |
| T12 | SOLD_OUT | turnCrank | — | SOLD_OUT | false | `t12_soldOut_turnCrank_ignored` |
| T13 | SOLD_OUT | refill(n) | `n > 0` | IDLE | true | `t13_soldOut_refill_toIdle` |
| R | дурын (3 төлөв) | refill(n) | `n <= 0` (0, −1) | өөрчлөлтгүй | false | `r_refill_nonPositive_noChange_inEveryState` |

Нэмэлт: `ctor_negative_throws` — байгуулагчийн урьдчилсан нөхцөл (`n < 0` → `IllegalArgumentException`), FSM-ийн шилжилт биш. Нийт **13 + 2 + 1 + 1 = 17 тест**.

```bash
mkdir -p results
mvn clean test 2>&1 | tee results/mvn-test-B.txt
```

> Тэмдэглэл: энэ ажиллуулалтад Maven гаралтдаа ANSI өнгөний код оруулсан тул C-гийн commit-д `mvn-test-B.txt`-ээс зөвхөн өнгөний кодыг `sed`-ээр арилгасан (агуулга хэвээр). Дараагийн бүх ажиллуулалтад `-Dstyle.color=never` нэмсэн.

`results/mvn-test-B.txt`: `Tests run: 17, Failures: 0, Errors: 0, Skipped: 0` — **BUILD SUCCESS**, бүгд ногоон.

**Юу батлав / юу баталж чадахгүй.** Ногоон 17 тест нь диаграмын 13 шилжилт + эхлэлийн 2 бүрийг дор хаяж нэг удаа гүйцэтгэж (шилжилтийн хамралт 15/15 = 100%), тус бүрийн очих төлөв, буцаах утга, үлдэгдэл/dispensed шошгынхтой таарч байгааг сонгосон НЭГ бэлтгэлийн зам дээр баталж байна. Харин тест зөвхөн шошгонд бичигдсэн утгыг шалгадаг тул шошгонд нэрлэгдээгүй талбарын (жишээ нь turnCrank-ийн дараах `hasCoin`) зөв эсэх, мөн шилжилтүүдийн ДАРААЛАЛ (өөр замаар тухайн төлөвт хүрэх, хэд хэдэн event-ийн дараа) инвариант I1–I3 хадгалагдах эсэхийг баталж чадахгүй — 100% шилжилтийн хамралт нь «алдаагүй» гэсэн үг биш.

## Хэсэг C: Мини bounded model checker

`src/test/java/mn/edu/must/sqat/ExplorerTest.java` — JUnit тест (`mvn test`-ээр ажиллана). Гол давталт:

```java
for (int depth = 0; depth <= MAX_DEPTH; depth++)          // гүнийг ӨСГӨЖ хайна (iterative deepening)
    for (int start : STARTS)                               // эхний бохь: 0, 1, 3
        for (int code = 0; code < (int) Math.pow(4, depth); code++) {
            int[] seq = sequence(code, depth);             // code → 4-тын тооллоор depth урттай дараалал
            GumballMachine m = new GumballMachine(start);
            for (int e : seq) apply(m, e);                 // insertCoin, ejectCoin, turnCrank, refill(2)
            checked++;
            List<String> v = violations(m);                // I1, I2, I3-ыг тус тусад нь шалгана
            if (!v.isEmpty()) { violating++; if (shortest == null) shortest = seq; ... }
        }
assertEquals(4095, checked);                               // бүх дарааллыг шалгасан эсэх
assertEquals(0, violating, "... сөрөг жишээ: " + counterexample);
```

Инвариант шалгагч: I1 `m.getGumballs() >= 0` · I2 `(m.getState() == SOLD_OUT) == (m.getGumballs() == 0)` · I3 `m.hasCoin() == (m.getState() == READY)`. Зөрчил олдсон ч хайлтыг зогсоохгүй — бүх тоог гаргаад төгсгөлд нь assert хийнэ. Дараалал бүрийн угтвар (prefix) нь богино гүнд өөрөө тусдаа дараалал болж шалгагддаг тул төгсгөлийн төлөвийг шалгах нь гүн 5 хүртэлх зам дээрх БҮХ завсрын төлөвийг шалгасантай адил.

```bash
mvn test -Dtest=ExplorerTest -Dstyle.color=never 2>&1 | tee results/checker-bug.txt
```

`results/checker-bug.txt` (**BUILD FAILURE**, `Tests run: 1, Failures: 1`):

```
гүн 0: шалгасан    3 дараалал, зөрчилтэй    0
гүн 1: шалгасан   12 дараалал, зөрчилтэй    0
гүн 2: шалгасан   48 дараалал, зөрчилтэй    1
гүн 3: шалгасан  192 дараалал, зөрчилтэй    7
гүн 4: шалгасан  768 дараалал, зөрчилтэй   35
гүн 5: шалгасан 3072 дараалал, зөрчилтэй  153
------------------------------------------------------------
НИЙТ шалгасан дараалал: 4095 (хоосон дарааллыг хасвал 4092)
Зөрчилтэй дараалал: 196  (I1: 0, I2: 0, I3: 196)
ХАМГИЙН БОГИНО сөрөг жишээ (гүн 2): эхний бохь=1, дараалал=[insertCoin, turnCrank], зөрчсөн инвариант=[I3]
  new GumballMachine(1)  -> IDLE gumballs=1 hasCoin=false dispensed=0
  insertCoin = true  -> READY gumballs=1 hasCoin=true dispensed=0
  turnCrank = true  -> SOLD_OUT gumballs=0 hasCoin=true dispensed=1   <-- [I3] ЗӨРЧИГДСӨН
```

| Үзүүлэлт | Утга |
|---|---|
| Шалгасан нийт дараалал | **4095** (3 × (4⁰ + 4¹ + … + 4⁵) = 3 × 1365; хоосныг хасвал 4092) |
| Зөрчилтэй дараалал | **196** — бүгд I3 (I1: 0, I2: 0) |
| Хамгийн богино сөрөг жишээ | **эхний бохь = 1, `[insertCoin, turnCrank]`** (гүн 2) → `SOLD_OUT`, `gumballs=0`, `hasCoin=true` → **I3 зөрчигдсөн** |

**Яагаад Хэсэг B үүнийг алдсан бэ.** `t08_ready_turnCrank_lastGumball_toSoldOut` тест яг ЭНЭ дарааллыг гүйцэтгэдэг (`ready(1)` = `new GumballMachine(1)` + `insertCoin`, дараа нь `turnCrank`) бөгөөд `true`, `SOLD_OUT`, `gumballs=0`, `dispensed=1` — бүгд зөв гарсан. Тестийн oracle-ыг T8-ын шошгоос («бохь гаргана») авсан тул `hasCoin`-ийг шалгаагүй; спецификацийн шилжилтийн жагсаалт turnCrank-ийн үед `hasCoin`-ийг дурддаггүй, түүнийг зөвхөн инвариант I3 холбодог. Өөрөөр хэлбэл шилжилтийн хамралт алдаатай мөрийг АЖИЛЛУУЛСАН ч зөв зүйлийг ШАЛГААГҮЙ; checker харин I3-ыг дараалал бүрийн төгсгөлд шалгадаг тул шууд барьсан. Зөрчлийн тоо гүнээр 1 → 7 → 35 → 153 болж өсдөг нь «хуурмаг зоос» нэг удаа үүссэн бол дараагийн event-үүдээр арилахгүй үргэлжилдгийг харуулна (жишээ нь дараа нь `refill(2)` хийвэл `IDLE` + `hasCoin=true`).

**Iterative deepening-ийн ач холбогдол.** Гүнийг 0, 1, 2, … гэж өсгөж хайсан тул эхний олдсон зөрчил (гүн 2) нь хамгийн богино. Харин шууд 5 урттай дарааллуудыг ижил дарааллаар (эхний бохь 0-ээс) DFS-ээр шалгаж эхний зөрчил дээр зогссон бол эхний бохь 0, `[refill(2), insertCoin, turnCrank, insertCoin, turnCrank]` гэсэн 5 алхамтай жишээ гарах байсан (Python-оор ижил логикоор дуурайж шалгасан) — алдааны жинхэнэ шалтгаан болох «сүүлийн бохийг гаргах» алхам дотор нь нуугдаж, ойлгоход хэцүү болно.

## Хэсэг D: Алдааг засах ба дахин баталгаажуулах

### Шинжилгээ

Сөрөг жишээний сүүлийн алхам `turnCrank` нь `READY → SOLD_OUT` (T8) шилжилт. Кодыг харахад `turnCrank()`-ийн хоёр салбарын зөвхөн `gumballs > 0` (→ IDLE) салбарт `hasCoin = false` бичигдсэн, `else` (→ SOLD_OUT) салбарт **`hasCoin` талбар «мартагдсан»** — зоос бохь гаргахад зарцуулагдсан ч машин SOLD_OUT төлөвт «зоостой» хэвээр үлддэг (I3 зөрчил).

### D1: Регресс тест (засварын ӨМНӨ улаан)

Засахаасаа өмнө сөрөг жишээг `GumballMachineTest`-д энгийн JUnit тест болгон нэмсэн:

```java
@Test
void regression_oneGumball_insertCoin_turnCrank_soldOutWithoutCoin() {
    GumballMachine m = new GumballMachine(1);
    assertTrue(m.insertCoin());
    assertTrue(m.turnCrank());
    assertMachine(m, SOLD_OUT, 0, 1);
    assertFalse(m.hasCoin(), "I3: hasCoin <=> state == READY — SOLD_OUT-д зоос үлдэх ёсгүй");
}
```

```bash
mvn test -Dtest=GumballMachineTest -Dstyle.color=never 2>&1 | tee results/mvn-test-regression-red.txt
```

`results/mvn-test-regression-red.txt` — **BUILD FAILURE**, `Tests run: 18, Failures: 1, Errors: 0, Skipped: 0`:

```
GumballMachineTest.regression_oneGumball_insertCoin_turnCrank_soldOutWithoutCoin:195 I3: hasCoin <=> state == READY — SOLD_OUT-д зоос үлдэх ёсгүй ==> expected: <false> but was: <true>
```

Үлдсэн 17 тест (Хэсэг B) ногоон хэвээр — зөвхөн регресс тест унасан, өөрөөр хэлбэл алдаа бодитой бөгөөд сөрөг жишээгээр давтагдахуйц.

### D2: Засвар (`src/main` зөвхөн энэ commit-д өөрчлөгдсөн)

`hasCoin = false`-г `if`-ээс өмнө гаргаж, хоёр салбарт (IDLE ба SOLD_OUT) хоёуланд нь хамаатай болгосон:

```diff
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;   // зоос зарцуулагдсан — аль ч салбарт (IDLE/SOLD_OUT) READY-гээс гарна
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

```bash
mvn test -Dtest=ExplorerTest -Dstyle.color=never 2>&1 | tee results/checker-clean.txt
mvn clean test -Dstyle.color=never 2>&1 | tee results/mvn-test-final.txt
```

`results/checker-clean.txt` — **BUILD SUCCESS**, `Tests run: 1, Failures: 0`:

```
гүн 0: шалгасан    3 дараалал, зөрчилтэй    0
гүн 1: шалгасан   12 дараалал, зөрчилтэй    0
гүн 2: шалгасан   48 дараалал, зөрчилтэй    0
гүн 3: шалгасан  192 дараалал, зөрчилтэй    0
гүн 4: шалгасан  768 дараалал, зөрчилтэй    0
гүн 5: шалгасан 3072 дараалал, зөрчилтэй    0
------------------------------------------------------------
НИЙТ шалгасан дараалал: 4095 (хоосон дарааллыг хасвал 4092)
Зөрчилтэй дараалал: 0  (I1: 0, I2: 0, I3: 0)
Сөрөг жишээ олдсонгүй: гүн 5 хүртэл зөрчилгүй
```

`results/mvn-test-final.txt` — **BUILD SUCCESS**: `GumballMachineTest` 18 тест (регресс орно) + `ExplorerTest` 1 тест → `Tests run: 19, Failures: 0, Errors: 0, Skipped: 0`.

| | Засварын өмнө | Засварын дараа |
|---|---|---|
| Регресс тест `regression_oneGumball_...` | **улаан** — `expected: <false> but was: <true>` (`results/mvn-test-regression-red.txt`) | **ногоон** (`results/mvn-test-final.txt`) |
| Checker: шалгасан / зөрчилтэй | 4095 / **196** (`results/checker-bug.txt`) | 4095 / **0** (`results/checker-clean.txt`) |
| Бүх тест | 18-аас 1 унасан | 19 / 19 ногоон |

**«Гүн 5-д зөрчилгүй» = баталгаа мөн үү?** Үгүй — энэ нь зөвхөн шалгасан хязгаарлагдмал орон зайн (эхний бохь 0/1/3, `refill`-ийн ганц утга 2, 5 хүртэлх урттай дараалал, зөвхөн I1–I3) дотор зөрчил байхгүй гэсэн баталгаа; урт дараалал, өөр эхлэл, өөр аргумент, бичээгүй шинж чанарын тухай юу ч хэлэхгүй. Жишээ нь засварласан кодонд ч `new GumballMachine(1).refill(Integer.MAX_VALUE)` нь int overflow-оор `gumballs = -2147483648` болж I1-ийг зөрчдөг (jshell-ээр шалгасан) — checker `refill(2)`-оос өөр аргумент оролдохгүй тул үүнийг хэзээ ч олохгүй. Энэ машины зан төлөв зөвхөн (төлөв, hasCoin, gumballs ∈ {0, 1, ≥2})-оос хамаардаг тул «жижиг хүрээний таамаглал» (small scope hypothesis) итгэл нэмдэг ч энэ нь checker-ийн гаргасан нотолгоо биш, миний гараар хийсэн дүгнэлт.

## Дүгнэлт

Загвараас тест гаргах (Хэсэг A–B) нь спецификацийг guard-тай нь 13 шилжилт болгон бүрэн задлахад хүргэж, нэрээрээ юуг шалгаж буйгаа хэлдэг, шилжилт бүрт тусдаа 17 тест өгсөн — энэ нь хүлээгдэж буй зан төлөвийн баримт бичиг ба регрессийн хамгаалалт болдог. Гэвч тестийн oracle нь зөвхөн шошгонд бичигдсэн утга, шилжилт бүрт ганц бэлтгэлийн зам байсан тул `t08` алдаатай дарааллыг ЯГ гүйцэтгэсэн ч `hasCoin`-ийг шалгаагүйгээс алдааг алдсан: шилжилтийн хамралт 100% нь зөв ажиллагааны баталгаа биш. Инвариант шалгалт (Хэсэг C) харин тохиолдол бүрт хүлээгдэх утга бичихийг шаарддаггүй — гурван ерөнхий шинж чанарыг 4095 дараалал дээр автоматаар шалгаж, 0.1 секунд хүрэхгүй хугацаанд хамгийн богино сөрөг жишээг (гүн 2) олсон нь бидний урьдчилан бодоогүй хослолын алдааг олох хүчтэй арга. Сул тал нь зөвхөн бичсэн инвариант, зөвхөн тогтоосон хязгаар (гүн 5, эхлэл 0/1/3, `refill(2)`) дотор шалгадаг — жишээ нь `refill`-ийн overflow-ийг олоогүй — бөгөөд гаралт нь уншигдах тест биш тул сөрөг жишээг регресс тест болгож хадгалах шаардлагатай болсон (D1). Тиймээс хоёр арга нэгнийгээ нөхдөг: тест хүлээгдэж буй зан төлөвийг тодорхойлж регрессийг хамгаалдаг, checker мэдэхгүй байсан алдааг хослолын орон зайгаас олдог, «сөрөг жишээ → регресс тест» нь тэдгээрийг холбох гүүр. TLA+ (TLC model checker) нь энэ лабын Хэсэг C-г «том» болгодог: бидний гараар бичсэн ~110 мөр хайлтын оронд спецификаци бичихэд TLC дарааллыг биш төлөвийг хэшлэн давхардлыг хасаж, хязгаарлагдмал бол хүрч болох БҮХ төлөвийн графыг гүнгүйгээр бүрэн шалгаж, BFS-ээр хамгийн богино trace өгдөг. Мөн инвариантаас гадна temporal/liveness шинж чанар («зоос оруулсан бол эцэст нь бохь гарах эсвэл зоос буцах»), nondeterminism ба зэрэгцээ ажиллагааг (хоёр худалдан авагч + цэнэглэгч нэгэн зэрэг) шалгаж, Хэсэг A-гийн Mermaid зургийг шалгагдах загвар болгодог. Гэхдээ TLA+ нь Java кодыг биш загварыг шалгадаг тул энэ лабын алдаа шиг загвар ↔ кодын зөрүүг олоход Хэсэг B шиг тест эсвэл ExplorerTest шиг бодит код дээрх хайлт хэрэгтэй хэвээр.

## Репо бүтэц

```
.
├── .gitignore                      # target/, .idea/, .vscode/ ...
├── pom.xml                         # JUnit 5.10.2, surefire 3.2.5
├── README.md
├── results/
│   ├── mvn-test-B.txt              # B: 17 тест ногоон
│   ├── checker-bug.txt             # C: 4095 / 196 зөрчил, сөрөг жишээ
│   ├── mvn-test-regression-red.txt # D1: регресс тест улаан
│   ├── checker-clean.txt           # D2: 4095 / 0 зөрчил
│   └── mvn-test-final.txt          # D2: 19/19 ногоон
└── src/
    ├── main/java/mn/edu/must/sqat/GumballMachine.java   # зөвхөн D2-т өөрчлөгдсөн
    └── test/java/mn/edu/must/sqat/
        ├── GumballMachineTest.java # T1–T13, S1–S2, refill(n<=0), регресс
        └── ExplorerTest.java       # bounded model checker
```

Commit-ууд (ажлын явцаар): `Starter` → `part A` → `part B` → `part C` → `part D1` → `part D2` → `readme: dugnelt`. `git diff 8b730fc HEAD -- src/main` нь зөвхөн D2-ын нэг мөрийн шилжүүлэлтийг харуулна.

Илгээхийн өмнөх шалгалт: репог шинэ хавтсанд `git clone` хийж `mvn clean test` ажиллуулсан → `Tests run: 19, Failures: 0, Errors: 0, Skipped: 0`, **BUILD SUCCESS**.
