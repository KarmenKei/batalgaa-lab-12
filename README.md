# Лаборатори №12 — Загварт суурилсан тест

**Овог нэр:** Ц.Бэлгүтэй  
**Оюутны код:** B232270053

## Ажиллуулсан орчин

```text
$ java -version
openjdk version "23.0.2" 2025-01-21
OpenJDK Runtime Environment Homebrew (build 23.0.2)
OpenJDK 64-Bit Server VM Homebrew (build 23.0.2, mixed mode, sharing)
$ mvn -version
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: /opt/homebrew/Cellar/maven/3.9.9/libexec
Java version: 23.0.2, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk/23.0.2/libexec/openjdk.jdk/Contents/Home
Default locale: en_US, platform encoding: UTF-8
OS name: "mac os x", version: "14.5", arch: "aarch64", family: "mac"
```

## A. Бохь зарагч машины төлөвийн загвар

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / зоос хүлээн авна (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / үлдэгдэл нэмнэ (true)

    READY --> READY : insertCoin / илүү зоос буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / сүүлийн бохь гаргана (true)
    READY --> READY : refill(n) [n > 0] / үлдэгдэл нэмнэ (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоос буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / үлдэгдэл нэмнэ (true)
```

`refill(n)` нь `n <= 0` үед бүх төлөвт `false` буцааж, төлөв болон үлдэгдлийг хэвээр үлдээнэ.

## B. Шилжилтийн тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тест |
|---|---|---|---|---|---|
| 1 | — | `new GumballMachine(3)` | `n > 0` | IDLE | `startsIdleWithStock` |
| 2 | — | `new GumballMachine(0)` | `n = 0` | SOLD_OUT | `startsSoldOutWithoutStock` |
| 3 | IDLE | `insertCoin()` | `—` | READY | `idleAcceptsCoin` |
| 4 | IDLE | `ejectCoin()` | `—` | IDLE | `idleIgnoresEject` |
| 5 | IDLE | `turnCrank()` | `—` | IDLE | `idleIgnoresCrank` |
| 6 | IDLE | `refill(2)` | `n > 0` | IDLE | `idleRefills` |
| 7 | READY | `insertCoin()` | `—` | READY | `readyRejectsExtraCoin` |
| 8 | READY | `ejectCoin()` | `—` | IDLE | `readyEjectsCoin` |
| 9 | READY | `turnCrank()` | `gumballs > 1` | IDLE | `readyDispensesWithStockLeft` |
| 10 | READY | `turnCrank()` | `gumballs = 1` | SOLD_OUT | `readyDispensesLastGumball` |
| 11 | READY | `refill(2)` | `n > 0` | READY | `readyRefills` |
| 12 | SOLD_OUT | `insertCoin()` | `—` | SOLD_OUT | `soldOutRejectsCoin` |
| 13 | SOLD_OUT | `ejectCoin()` | `—` | SOLD_OUT | `soldOutIgnoresEject` |
| 14 | SOLD_OUT | `turnCrank()` | `—` | SOLD_OUT | `soldOutIgnoresCrank` |
| 15 | SOLD_OUT | `refill(2)` | `n > 0` | IDLE | `soldOutRefillsToIdle` |

`mvn clean test` командаар 15 тест ажиллуулж, бүгд амжилттай болсон. Тестүүд сонгосон нөхцөл бүрд шилжилтийн очих төлөв, үйлдлийн буцаах утга, үлдэгдэл, гаргасан бохины тоог шалгасан. Олон алхамтай бүх дараалалд `hasCoin` зэрэг дотоод инвариантууд хадгалагдах эсэхийг энэ хамралтаар тогтоох боломжгүй.

## C. Хязгаарлагдмал гүнтэй шалгалт

```text
Checked: 4095
Violations: 196
Counterexample: initial=1, events=[insertCoin, turnCrank], broken=[I3]
```

Хамгийн богино сөрөг жишээнд нэг бохьтой машинаас эхэлж `insertCoin()` дараа нь `turnCrank()` дуудсан. Машин `SOLD_OUT` төлөвт орсон боловч `hasCoin` үнэн хэвээр үлдэж, I3 зөрчигдсөн. B хэсгийн `readyDispensesLastGumball` тест очих төлөв, үлдэгдэл болон гаргасан бохины тоог шалгасан ч `hasCoin`-ийг шалгаагүй.

## D. Засвар ба дахин баталгаажуулалт

```diff
diff --git a/src/main/java/mn/edu/must/sqat/GumballMachine.java b/src/main/java/mn/edu/must/sqat/GumballMachine.java
index f43ac6d..4372a2e 100644
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

```text
Checked: 4095
Violations: 0
Counterexample: none
```

`lastSaleClearsCoin` регрессийн тест засварын өмнө `hasCoin()` үнэн байсан тул унасан. Засварын дараа `mvn clean test` командаар регрессийн тестийг оруулаад 17 тест амжилттай болсон.

Тэг зөрчил гэдэг нь сонгосон эхлэл, үйлдлүүд болон 0–5 алхамтай дарааллуудад I1–I3 биелснийг харуулна. Илүү урт дараалал, өөр эхний үлдэгдэл, `refill(2)`-оос өөр оролт болон тодорхойлоогүй шинж чанарууд энэ шалгалтын хүрээнээс гадуур байна.

## Дүгнэлт

FSM загвараас шилжилт бүрийн эх төлөв, үйлдэл, нөхцөл, хүлээгдэж буй очих төлөвийг тодорхойлж, 13 шилжилт болон 2 эхлэлийн тохиолдлыг тусдаа JUnit тестээр шалгасан. Эдгээр тестээр сонгосон оролт бүрийн буцаах утга, үлдэгдэл, гаргасан бохины тоог шалгаж, хэрэгжүүлэлтийг загварын шилжилтийн хүснэгттэй тулгасан. Хязгаарлагдмал гүнтэй шалгагч гурван эхний үлдэгдэл дээр дөрвөн үйлдлээр үүсэх 0–5 алхамтай 4095 дарааллыг ажиллуулж, үр дүн бүрд I1–I3 инвариантыг шалгасан. Гүнийг багаас их рүү өсгөснөөр нэг бохьтой машинаас эхлэн зоос хийж, бариул эргүүлэх хоёр алхамтай дарааллыг I3-ын хамгийн богино сөрөг жишээ болгон олсон. Шилжилтийн тест сүүлийн бохь гарсны дараах төлөв, үлдэгдлийг шалгасан бөгөөд сөрөг жишээнээс гаргасан регрессийн тест зоосны төлөвийг нэмж шалгаж, засварын үр дүнг баталгаажуулсан. Засварын дараах 0 зөрчил нь шалгасан гүн, эхний үлдэгдэл, үйлдлийн хүрээнд хүчинтэй бөгөөд урт дараалал болон өөр хэмжээтэй дүүргэлтийг тусад нь шалгах шаардлагатай. TLA+ ашиглавал машины төлөв, үйлдэл бүрийн нөхцөл, төлөвийн өөрчлөлт болон инвариантуудыг формаль тодорхойлолтоор илэрхийлж болно. TLC нь төгсгөлөг загварын хүрч болох төлөвүүдийг системтэй шалгаж, инвариант зөрчигдвөл эх төлөвөөс зөрчил хүртэлх үйлдлийн мөрийг гаргаснаар энэ лабораторийн гараар бичсэн шалгагчийн санааг илүү том загварт хэрэглэх боломж олгоно.

### Шинэ clone дээрх давтан шалгалт

GitHub-оос `103e74b` хувилбарыг шинэ хавтсанд clone хийж, `mvn clean test` ажиллуулахад 17 тест бүгд амжилттай болсон. Checker 4095 дараалал шалгаж, 0 зөрчил илрүүлсэн.
