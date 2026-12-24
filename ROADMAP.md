# CENG 241 MiniDil — Proje Yol Haritası

> Kaynaklar: `project_guidance/project-description.pdf`, `project_guidance/MiniDil-Guide.pdf`,
> `project_guidance/CENG241-MiniDil-student-package.zip` (içindeki Java kodu ve testler).

## 1. Proje özeti

| Konu | Bilgi |
|---|---|
| Ne yapılacak | Türkçe anahtar kelimeli **MiniDil** dilinin Java ile yazılmış yorumlayıcısındaki eksik `// TODO` kısımlarını tamamlamak |
| Teslim | **27 Aralık 2026 Pazar, 23:59** (Teams ödevi) |
| Geç teslim | Her gün −%10, son kabul **30 Aralık 2026, 23:59** |
| Ağırlık | Ders notunun %20'si |
| Teslim dosyası | `CENG241-<öğrenci no>.zip` (içinde `MiniDil` klasörü, `target` klasörü silinmiş olmalı) |
| Değerlendirme | Gizli test seti (verilen testler + aynı türden ek testler), her katmanda geçen test oranında puan |
| Kritik kural | **Derlenmeyen kod = 0 puan.** Sadece `TODO` olan yerler değişir; dosya/sınıf/metot/alan adı değişmez; `DO NOT MODIFY` kısımlarına dokunulmaz. Özel (private) yardımcı metot eklenebilir. |
| Dürüstlük | Bireysel çalışma; kod paylaşmak/kopyalamak yasak; açıklayamadığınız kod teslim edilemez; **final sınavında MiniDil'le ilgili bireysel bir soru var.** |

## 2. Mimari (veri akışı)

```
kaynak metin ──► Lexer ──► List<Token> ──► Parser ──► List<Stmt> (AST) ──► Interpreter ──► çıktı
                 (L1–L5, F1, F2)          (P1–P13, F3, F4)                  (F5: execFor)
```

Tamamlanmış ve **değiştirilmeyecek** dosyalar: `Main`, `Token`, `TokenType`, `Expr`, `Stmt`, `Environment`.
Değişecek dosyalar: `Lexer.java`, `Parser.java`, `Interpreter.java` (yalnızca TODO yerleri).

## 3. Puan tablosu ve öncelik

| Katman | Dosya | TODO'lar | Testler | Puan |
|---|---|---|---|---|
| 1. Lexer | Lexer.java | L1–L5 | LexerTest | 40 |
| 2. Parser | Parser.java | P1–P13 | ParserTest, InterpreterTest | 40 |
| 3. `dön` döngüsü | Lexer, Parser, Interpreter | F1–F5 | ForLoopTest | 20 |

Katmanlar birbirine bağlı: Parser testleri Lexer'ın çalışmasını, Interpreter testleri ikisinin de çalışmasını gerektirir. **Sırayla ilerleyin.**

## 4. Zaman çizelgesi (bugün 24 Aralık → teslim 27 Aralık)

### Aşama 0 — Kurulum (24 Ara, ~30 dk)
- [ ] `java -version` ile JDK ≥ 17 olduğunu doğrula.
- [ ] Zip'i aç, `MiniDil` klasörünü IDE'de **Maven projesi** olarak aç.
- [ ] (Önerilir) `MiniDil` klasörünü bu repoya ekle ve her adımdan sonra commit at — geri dönüş noktası olur.
- [ ] `mvn test` çalıştır: tüm testler kırmızı, her hata hangi TODO'yu beklediğini söyler (`TODO L4 is not implemented yet`).
- [ ] `MiniDil-Guide.pdf` §1.4'teki gramerin (EBNF) çıktısını yanına al.

### Aşama 1 — Lexer, 40 puan (24 Ara)
- [ ] **L1** Anahtar kelimeler: `tanım`→LET, `yaz`→PRINT, `eğer`→IF, `ise`→THEN, `değilse`→ELSE, `doğruyken`→WHILE.
- [ ] **L2** Tek karakterli semboller: `) { } ; + - * / %`.
- [ ] **L3** `= == < <= > >=` (`addOneOrTwo` ile, `!` örneğindeki gibi) ve `&& ||`; tek `&` veya `|` → `error(...)`.
- [ ] **L4** `ident()`: kelimenin geri kalanını oku, sonra anahtar kelime mi IDENT mi karar ver.
- [ ] **L5** `number()`: kalan rakamları oku, `Integer` literal'li NUMBER token üret.
- [ ] ✅ `LexerTest` yeşil → commit.

### Aşama 2 — Parser, 40 puan (25 Ara)
- [ ] **P1** `statement()` dağıtımı: `yaz`, `eğer`, `(` ile başlayan while, `{` ile başlayan blok, `IDENT =` ile başlayan atama.
- [ ] **P2–P5** `varDecl`, `assign`, `ifStmt` (opsiyonel `değilse` → yoksa `elseBlk = null`), `whileStmt`.
- [ ] **P6–P10** `logicOr` → `term` ikili operatör seviyeleri (`factor()` örnek alınacak).
- [ ] **P11** `unary()` (özyinelemeli).
- [ ] **P12–P13** `primary()`: `doğru`, NUMBER, IDENT (VarExpr), parantezli ifade (Grouping).
- [ ] ✅ `ParserTest` + `InterpreterTest` yeşil → commit. **Bu noktada 80/100.**
- [ ] `Main` ile `input-tr.min` dosyasını çalıştırmayı dene (dön kısmı hariç çalışmalı).

### Aşama 3 — `dön` döngüsü, 20 puan (26 Ara)
- [ ] **F1** `dön`→FOR, `adım`→STEP anahtar kelimeleri.
- [ ] **F2** `,` → COMMA.
- [ ] **F3** `statement()` içinde `dön` → `forStmt()`.
- [ ] **F4** `forStmt()`: gramerdeki sırayla tam olarak ayrıştır, `For` düğümü döndür.
- [ ] **F5** `execFor()`: Guide §1.2'deki anlamı uygula.
- [ ] ✅ `ForLoopTest` yeşil, `input-tr.min` çıktısı `15 / 24 / doğru` → commit.

### Aşama 4 — Gizli testlere hazırlık (26 Ara)
Gizli testler "aynı türden ama daha fazla" olacak. Kendi ek testlerinizi yazıp şu durumları deneyin
(test dosyalarına ekleme yapmak teslimi etkilemez ama derlenmeyi bozmayın):
- [ ] Türkçe harfli tanımlayıcılar: `öğrenciSayısı`, `İ`, `ğ_1`.
- [ ] Anahtar kelimeyle başlayan tanımlayıcılar: `tanımlı`, `yazı`, `dönüş`, `adımSayısı`.
- [ ] Alt çizgi ve rakam içeren isimler: `x_1`, `a2b`.
- [ ] Çok basamaklı sayılar, yorum satırları (satır sonunda ve dosya sonunda).
- [ ] Öncelik ve birleşme: `2 + 3 * 4`, `10 - 3 - 2` (=5, sola birleşmeli), `-2 * 3`, `!doğru || doğru`, `1 < 2 == doğru`.
- [ ] Tam sayı bölmesi ve mod: `7 / 2` = 3, `7 % 3` = 1.
- [ ] `değilse` olmayan `eğer`; iç içe `eğer`/döngüler; boş blok `{}`.
- [ ] Kapsam: blok içinde `tanım` edilen değişken blok sonunda kaybolur; dıştaki değişkene atama kalıcıdır.
- [ ] `dön` kenar durumları: negatif adım `dön (i = 10, i > 0, adım = -2)`, hiç dönmeyen döngü,
      döngüden sonra `yaz i` (son değeri korumalı), önceden tanımlı `i` ile döngü, adım ifadesinin her turda yeniden hesaplanması.
- [ ] Hatalı girdiler: tek `&`/`|`, beklenmeyen karakter, eksik `;`, eksik `ise`, eksik `}` → hata fırlatmalı.

### Aşama 5 — Teslim (en geç 27 Ara, akşamdan önce)
- [ ] Temiz derleme: `mvn clean test` → hepsi yeşil.
- [ ] Sadece 3 dosyanın, sadece TODO yerlerinde değiştiğini kontrol et (orijinal zip ile karşılaştır).
- [ ] Kalan `throw todo(...)` satırı olmadığını kontrol et.
- [ ] `target/` klasörünü sil, `MiniDil` klasörünü zip'le, adı `CENG241-<öğrenci no>.zip`.
- [ ] Zip'i yeni bir klasöre açıp derlenip derlenmediğini bir kez daha dene, sonra Teams'e yükle.
- [ ] Final sınavı için: her TODO'da ne yaptığınızı kendi cümlelerinizle açıklayabildiğinizden emin olun.

## 5. Kodu okurken dikkat edilecek tuzaklar (ipuçları, çözüm değil)

**Lexer**
- `/` için ayrı bir durum gerekir mi? Yorum (`//`) kontrolü `switch`'ten *önce* yapılıyor; bu yüzden `switch`'e gelen `/` her zaman bölmedir.
- `isAlphaNum()` yardımcısı `_` karakterini **kapsamıyor**; gramer ise `_`'ye izin veriyor.
- Okumaya devam edip etmeyeceğinize `peek()` ile bakın; `advance()` karakteri tüketir ve sütunu ilerletir.
- Anahtar kelime kontrolü kelime **tamamen** okunduktan sonra yapılmalı (`tanımlı` bir IDENT'tir).
- `-5` lexer'da MINUS + NUMBER olarak çıkar; negatiflik parser'daki `unary()` ile çözülür.
- `&&`/`||` için `addOneOrTwo` uygun değil (tek karakterli hali geçerli bir token değil, hata olmalı).

**Parser**
- `printStmt()` ve `ifStmt()` anahtar kelimeyi kendileri tüketmiyor (`varDecl` gibi): `statement()` önce `match` etmeli.
- `whileStmt()` ve `block()` ise `(` / `{` karakterini **kendileri** tüketiyor: `statement()` burada `match` değil `check` kullanmalı.
- Atama tanıma: mevcut token IDENT **ve** sonraki `=` (`check` + `checkNext`).
- NUMBER için değer token'ın `literal` alanında; IDENT için `lexeme` alanı. `match` başarılı olduktan sonra token'a `previous()` ile ulaşılır.
- AST düğümlerinin kurucu parametrelerini `Expr.java` / `Stmt.java` dosyalarından kontrol edin.

**Interpreter (F5)**
- Döngü değişkeni yeni bir kapsamda değil, **mevcut** kapsamda tanımlanır/atanır (`env.isDefined` → `assign`, değilse `define`).
- Koşul her turda değerlendirilip `requireBoolean` ile kontrol edilmeli; gövde `execBlock` ile çalışır (gövdeye kendi kapsamını verir).
- Adım ifadesi her turda **yeniden** değerlendirilir; güncelleme `i = i + adım` şeklindedir (`num(...)` ile tam sayıya çevirerek).

## 6. Risk ve önlemler

| Risk | Önlem |
|---|---|
| Kod derlenmez → 0 puan | Her TODO'dan sonra derle/test et, commit at; teslim öncesi temiz bir klasörde yeniden derle |
| Gizli testlerde kenar durumlar | Aşama 4'teki listeyi kendi testlerinle dene |
| Son güne kalmak | Hedef: 26 Ara akşamı tüm testler yeşil, 27 Ara yalnızca kontrol + teslim |
| Kural ihlali (isim/korumalı bölge değişikliği) | Orijinal zip ile `diff` al |
| Açıklayamadığın kod | Kodu kendin yaz; final sınavında soru var |
