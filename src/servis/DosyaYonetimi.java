package servis;

import model.MenuUrun;
import model.Siparis;
import model.SiparisDetay;
import model.SiparisDurumu;
import veriYapilari.BagliListe;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Veritabanı yerine kullanılan {@code .kafe} düz metin dosyası okuma/yazma yöneticisi.
 *
 * Zorunlu mimari gereği:
 * 1. Açılışta tüm dosya belleğe toplu yüklenir.
 * 2. Her değişiklik sonrası bellekteki tüm menü ve sipariş verileri dosyaya baştan sona yeniden yazılır.
 */
public class DosyaYonetimi {

    private static final String AYRAC = "|";
    private final Path dosyaYolu;

    public DosyaYonetimi(String dosyaAdi) {
        this.dosyaYolu = Paths.get(dosyaAdi);
    }

    public Path getDosyaYolu() {
        return dosyaYolu;
    }

    /**
     * Program açılışında {@code .kafe} dosyasını okur.
     * Dosya yoksa başlangıç örnek verileriyle oluşturup yükler.
     */
    public void yukle(BagliListe<MenuUrun> menuListesi, List<Siparis> siparisListesi) throws IOException {
        if (!Files.exists(dosyaYolu)) {
            ornekDosyaOlustur(menuListesi, siparisListesi);
            kaydet(menuListesi, siparisListesi);
            return;
        }

        try (BufferedReader okuyucu = Files.newBufferedReader(dosyaYolu, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty() || satir.startsWith("#")) {
                    continue;
                }
                String[] parca = satir.split("\\|", -1);
                if ("MENU".equals(parca[0]) && parca.length >= 5) {
                    int id = Integer.parseInt(parca[1]);
                    String ad = coz(parca[2]);
                    String kategori = coz(parca[3]);
                    double fiyat = Double.parseDouble(parca[4].replace(",", "."));
                    menuListesi.sonaEkle(new MenuUrun(id, ad, kategori, fiyat));
                } else if ("MENU".equals(parca[0]) && parca.length == 4) {
                    int id = Integer.parseInt(parca[1]);
                    String ad = coz(parca[2]);
                    double fiyat = Double.parseDouble(parca[3].replace(",", "."));
                    menuListesi.sonaEkle(new MenuUrun(id, ad, fiyat));
                } else if ("SIPARIS".equals(parca[0]) && parca.length >= 8) {
                    int siparisNo = Integer.parseInt(parca[1]);
                    int masaNo = Integer.parseInt(parca[2]);
                    SiparisDurumu durum = SiparisDurumu.metinden(parca[3]);
                    LocalDateTime zaman = LocalDateTime.parse(parca[4]);
                    Siparis siparis = new Siparis(siparisNo, masaNo, durum, zaman);

                    // Birden fazla kalem varsa her 3'lü (urunAdi, adet, birimFiyatAninda) okunur
                    for (int i = 5; i + 2 < parca.length; i += 3) {
                        String urunAdi = coz(parca[i]);
                        int adet = Integer.parseInt(parca[i + 1]);
                        double birimFiyat = Double.parseDouble(parca[i + 2].replace(",", "."));
                        siparis.detayEkle(new SiparisDetay(urunAdi, adet, birimFiyat));
                    }
                    siparisListesi.add(siparis);
                }
            }
        }
    }

    /**
     * Her değişiklik sonrası bellekteki tüm menü ve sipariş verilerini
     * {@code .kafe} dosyasına baştan sona yeniden yazar.
     */
    public void kaydet(BagliListe<MenuUrun> menuListesi, List<Siparis> siparisListesi) throws IOException {
        Path ustKlasor = dosyaYolu.getParent();
        if (ustKlasor != null && !Files.exists(ustKlasor)) {
            Files.createDirectories(ustKlasor);
        }

        try (BufferedWriter yazici = Files.newBufferedWriter(dosyaYolu, StandardCharsets.UTF_8)) {
            yazici.write("# VY-021 Kafe Siparis Yonetim Sistemi Veri Dosyasi");
            yazici.newLine();

            for (MenuUrun urun : menuListesi) {
                yazici.write("MENU" + AYRAC
                        + urun.getId() + AYRAC
                        + temizle(urun.getAd()) + AYRAC
                        + temizle(urun.getKategori()) + AYRAC
                        + String.format("%.2f", urun.getFiyat()).replace(",", "."));
                yazici.newLine();
            }

            for (Siparis siparis : siparisListesi) {
                StringBuilder sb = new StringBuilder();
                sb.append("SIPARIS").append(AYRAC)
                        .append(siparis.getSiparisNo()).append(AYRAC)
                        .append(siparis.getMasaNo()).append(AYRAC)
                        .append(siparis.getDurum().name()).append(AYRAC)
                        .append(siparis.getOlusturmaZamani().toString());
                for (SiparisDetay d : siparis.getDetaylar()) {
                    sb.append(AYRAC).append(temizle(d.getUrunAdi()))
                            .append(AYRAC).append(d.getAdet())
                            .append(AYRAC).append(String.format("%.2f", d.getBirimFiyatAninda()).replace(",", "."));
                }
                yazici.write(sb.toString());
                yazici.newLine();
            }
        }
    }

    private void ornekDosyaOlustur(BagliListe<MenuUrun> menuListesi, List<Siparis> siparisListesi) {
        menuListesi.sonaEkle(new MenuUrun(1, "Simit", "Yiyecek", 25.00));
        menuListesi.sonaEkle(new MenuUrun(2, "Çay", "İçecek", 15.00));
        menuListesi.sonaEkle(new MenuUrun(3, "Filtre Kahve", "İçecek", 45.00));

        LocalDateTime temel = LocalDateTime.now().withHour(9).withMinute(10).withSecond(0).withNano(0);

        Siparis s1 = new Siparis(1000, 2, SiparisDurumu.TAMAMLANDI, temel);
        s1.detayEkle(new SiparisDetay("Çay", 3, 15.00));

        Siparis s2 = new Siparis(1001, 1, SiparisDurumu.HAZIRLANIYOR, temel.plusMinutes(4));
        s2.detayEkle(new SiparisDetay("Simit", 1, 25.00));

        Siparis s3 = new Siparis(1002, 3, SiparisDurumu.BEKLEYEN, temel.plusMinutes(8));
        s3.detayEkle(new SiparisDetay("Simit", 2, 25.00));

        Siparis s4 = new Siparis(1003, 5, SiparisDurumu.BEKLEYEN, temel.plusMinutes(10));
        s4.detayEkle(new SiparisDetay("Çay", 2, 15.00));

        siparisListesi.addAll(new ArrayList<>(List.of(s1, s2, s3, s4)));
    }

    private String temizle(String metin) {
        return metin.replace("|", "/").replace("\r", " ").replace("\n", " ");
    }

    private String coz(String metin) {
        return metin;
    }
}
