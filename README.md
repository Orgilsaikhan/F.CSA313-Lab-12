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

## Явц

- [x] Алхам 1 — Starter commit
- [x] Хэсэг A — Mermaid FSM (13 шилжилт + эхлэлийн 2)
- [ ] Хэсэг B — шилжилтийн 100% хамралттай тестүүд
- [ ] Хэсэг C — мини bounded model checker
- [ ] Хэсэг D — регресс тест (улаан) → засвар → дахин баталгаажуулалт
- [ ] Дүгнэлт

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
