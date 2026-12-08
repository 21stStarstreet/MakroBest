<div align="center">

# ☕ Kafe Sipariş Yönetim Sistemi

**VY-021 | Veri Yapıları Dersi — Dönem Sonu Projesi**

**Geliştirici:** Göktuğ Ezhan Karademir (Kişi 4)  
**Branch:** `goktug_ezhan_karademir`

</div>

---

## 📌 Proje ve Görev Tanımı

Bu depo, Veri Yapıları dersi kapsamında geliştirilen **Kafe Sipariş Yönetim Sistemi (VY-021)** projesinin **Göktuğ Ezhan Karademir** çalışma alanıdır.

### 👤 Kişi 4 Sorumluluk Alanı
* **Kullanıcı Arayüzü (GUI):** Java Swing kullanılarak **Sipariş Paneli** (Masa + Ürün + Adet seçimi, Bekleyen / Hazırlanıyor / Tamamlandı görünümleri, bekleyen sipariş miktar güncelleme), **Menü Yönetimi** ve **Arama & Sıralama** ekranlarının tasarlanması.
* **Dinamik Liste (ArrayList) Kullanımı:** Arama sonuçlarının `ArrayList` içinde yönetilmesi (her yeni aramada temizlenip yeniden doldurulması) ve menü ürünlerinin `SiparisPanel` açılır kutusuna dinamik olarak aktarılması.
* **Modül Entegrasyonu:** Kişi 1 (Veri modelleri, `.kafe` dosya işlemleri, FIFO Kuyruk, Bağlı Liste), Kişi 2 (Sipariş yaşam döngüsü, Harita) ve Kişi 3'ün (Menü yönetimi, sıfırdan sıralama ve arama algoritmaları) yazdığı modüllerin arayüzle birleştirilmesi.
* **Dokümantasyon:** Kurulum, kullanım kılavuzu, yapay zekâ kullanım beyanı ve kaynakların hazırlanması.

---

## 🛠️ Kurulum ve Çalıştırma

### Gereksinimler
* **JDK 17+** (Örn. OpenJDK 27)
* IntelliJ IDEA veya komut satırı (`javac` / `java`)

### Komut Satırından Derleme ve Çalıştırma
```powershell
javac -encoding UTF-8 -d out/production/MakroBest-goktug_ezhan_karademir src/model/*.java src/veriYapilari/*.java src/servis/*.java src/gui/*.java
java -cp out/production/MakroBest-goktug_ezhan_karademir gui.AnaPencere
```

### IntelliJ IDEA Üzerinden Çalıştırma
1. Proje klasörünü IntelliJ IDEA ile açın.
2. `src/gui/AnaPencere.java` dosyasını açıp `main` metodunu çalıştırın.

---

## 📖 Kullanım Kılavuzu

1. **Sipariş Paneli:**
   * Üstteki formdan **Masa no**, **Ürün** ve **Adet** seçip **Sipariş oluştur** butonuna basın; sipariş `Bekleyen` sütununa eklenir.
   * **Sıradakini mutfağa al** butonu, FIFO kuralı gereği `Bekleyen` listesindeki en eski (ilk) siparişi `Hazırlanıyor` sütununa alır.
   * `Bekleyen` listesinden bir satır seçip **Miktar güncelle** ile adedi değiştirebilir (sipariş anındaki birim fiyat korunur) veya **Seçiliyi sil** ile siparişi silebilirsiniz.
   * `Hazırlanıyor` listesinden bir satır seçip **Tamamlandı işaretle** ile siparişi tamamlayabilirsiniz.

2. **Menü:**
   * Yeni ürün adı ve fiyat girip **Ürün ekle** ile menüye ekleyebilirsiniz.
   * Tablodan bir ürün seçip yeni fiyat yazarak **Fiyat güncelle** diyebilirsiniz (eski siparişlerin anlık fiyatı değişmez).
   * Aktif (`Bekleyen` veya `Hazırlanıyor`) bir siparişte kullanılmayan ürünleri **Ürünü sil** ile kaldırabilirsiniz.

3. **Arama ve Sıralama:**
   * **Sipariş No**, **Masa No**, **Ürün Adı**, **Tümü** ve **Durum** filtreleriyle arama yapabilirsiniz.
   * **Sıralama** açılır kutusundan veya tablodaki **Tutar** / **Saat** sütun başlıklarına tıklayarak sıralamayı değiştirebilirsiniz (hazır sıralama metodu kullanılmadan manuel Bubble Sort uygulanır).

---

## 📅 Çalışma Takvimi & İlerleme

### 🔹 Hafta 1 — Hazırlık
- [x] Proje gereksinimlerinin ve kural analiz raporunun (VY-021) incelenmesi.
- [x] Geçmiş Java OOP ve temel programlama çalışma notlarının derlenip `calismalarim/` klasörüne aktarılması.
- [x] Projede yer alan veri yapılarının teorik mantığının kavranması:
  - **Kuyruk (Queue - FIFO):** Siparişlerin geliş sırasıyla mutfağa alınması mantığı.
  - **Bağlı Liste (LinkedList):** Menü ürünlerinin dinamik eklenip çıkarılması.
  - **Harita (HashMap):** Sipariş ve masa numaralarıyla hızlı arama mekanizması.
  - **Dinamik Liste (ArrayList):** Arama sonuçlarının dinamik boyutta saklanıp tabloya yansıtılması (Kişi 4 mülakat savunması).
- [x] Java Swing arayüz bileşenlerinin (`JFrame`, `JPanel`, `JTable`, `JButton`, `JTextField`) ve ekran düzenlerinin planlanması.
- [x] Kişi 1, 2 ve 3'ün servis iskeletleri tamamlanana kadar arayüzün test edilebilmesi için sahte (mock) veri yapısının kurgulanması.

### 🔹 Hafta 2+ — Tam Entegrasyon ve Teslim (MVP Tamamlandı)
- [x] `model` (`MenuUrun`, `SiparisDetay`, `Siparis`, `SiparisDurumu`) ve `veriYapilari` (sıfırdan `BagliListe` ve FIFO `Kuyruk`).
- [x] `.kafe` düz metin kalıcılığı (`DosyaYonetimi`: açılışta toplu yükleme, her değişiklikte baştan sona yeniden yazma).
- [x] `SiparisServisi` (`Kuyruk` + `HashMap` ile sipariş/masa eşlemesi), `MenuYonetimi`, `SiparisArama` (`ArrayList`) ve `SiparisSiralama` (sıfırdan Bubble Sort).
- [x] Menü yönetimi ekranı (`MenuPanel`) ve aktif sipariş silme koruması.
- [x] Sipariş oluşturma, miktar güncelleme ve 3 ayrı görünüm (`SiparisPanel` — canlı sayaçlı).
- [x] Arama ve sıralama ekranı (`AramaPanel` — `ArrayList` sonuç yönetimi, manuel Bubble Sort, başlığa tıklayınca sıralama).
- [x] Uçtan uca test: tüm 10 MVP kriteri ve `.kafe` kalıcılığı doğrulandı.

---

## 📂 Dizin Yapısı

```
MakroBest-goktug_ezhan_karademir/
│
├── calismalarim/                                  # Java temel çalışma notları ve pratikler
├── src/
│   ├── model/
│   │   ├── MenuUrun.java                          # Menü ürün modeli
│   │   ├── SiparisDetay.java                      # Sipariş kalemi (birimFiyatAninda)
│   │   ├── Siparis.java                           # Ana sipariş modeli
│   │   └── SiparisDurumu.java                     # BEKLEYEN, HAZIRLANIYOR, TAMAMLANDI
│   ├── veriYapilari/
│   │   ├── BagliListe.java                        # Sıfırdan tek yönlü bağlı liste
│   │   └── Kuyruk.java                            # Sıfırdan FIFO kuyruk
│   ├── servis/
│   │   ├── DosyaYonetimi.java                     # .kafe toplu okuma/yazma
│   │   ├── MenuYonetimi.java                      # Menü iş kuralları
│   │   ├── SiparisServisi.java                    # Kuyruk + HashMap sipariş yönetimi
│   │   ├── SiparisArama.java                      # ArrayList tabanlı arama
│   │   └── SiparisSiralama.java                   # Sıfırdan Bubble Sort sıralama
│   └── gui/
│       ├── AnaPencere.java                        # Ana pencere ve modül entegrasyonu
│       ├── SiparisPanel.java                      # Sipariş oluşturma ve 3 durum panosu
│       ├── MenuPanel.java                         # Menü CRUD ekranı
│       ├── AramaPanel.java                        # Arama ve sıralama ekranı
│       └── Tema.java                              # Renk, font ve ortak bileşen yardımcıları
│
├── veriler.kafe                                   # İlk çalıştırmada otomatik oluşan veri dosyası
├── README.md                                      # Kurulum, kullanım, plan ve AI beyanı
├── VY-021 — MVP Planı.pdf                         # Proje MVP yol haritası
└── VY-021 Kafe Sipariş — Proje ve Kural Analiz Raporu-3.pdf
```

---

## ⚠️ Proje Kuralları, AI Kullanım Beyanı ve Kaynaklar

* **Veritabanı Yasağı:** SQLite, MySQL vb. herhangi bir veritabanı kesinlikle kullanılmayacaktır. Tüm kalıcılık `.kafe` uzantılı düz metin dosyası üzerinden sağlanacaktır.
* **Hazır Sıralama Kütüphanesi Yasağı:** Java'nın `Collections.sort()` veya `Arrays.sort()` metotları kullanılmayacak, sıralama algoritması sıfırdan yazılacaktır.
* **Kullanılan Yapay Zekâ Araçları:** Kavram öğrenme, Java Swing bileşen düzeni danışmanlığı, hata ayıklama ve mimari planlama amacıyla **Gemini** ve **Claude** araçlarından rehberlik alınmıştır.
* **Kaynaklar:**
  * Oracle Java Swing Dokümantasyonu (`javax.swing`)
  * VY-021 Kafe Sipariş — Proje ve Kural Analiz Raporu
  * VY-021 — MVP Planı
