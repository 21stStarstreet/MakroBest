package servis;

import model.MenuUrun;
import model.Siparis;
import model.SiparisDetay;
import model.SiparisDurumu;
import veriYapilari.Kuyruk;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Sipariş yaşam döngüsünü yöneten servis sınıfı (Kişi 2).
 * - Bekleyen siparişler FIFO {@link Kuyruk} yapısında tutulur.
 * - Sipariş numarasına ve masa numarasına göre O(1) hızlı erişim için {@link HashMap} kullanılır.
 * - Her değişiklik sonrası {@code .kafe} dosyasına toplu yazma tetiklenir.
 */
public class SiparisServisi {

    private final Kuyruk<Siparis> bekleyenKuyrugu = new Kuyruk<>();
    private final List<Siparis> hazirlaniyorListesi = new ArrayList<>();
    private final List<Siparis> tamamlandiListesi = new ArrayList<>();

    private final HashMap<Integer, Siparis> siparisNoHaritasi = new HashMap<>();
    private final HashMap<Integer, List<Siparis>> masaHaritasi = new HashMap<>();

    private final Runnable kaydetTetikleyici;
    private int siradakiSiparisNo = 1000;

    public SiparisServisi(List<Siparis> baslangicSiparisleri, Runnable kaydetTetikleyici) {
        this.kaydetTetikleyici = kaydetTetikleyici;
        int enBuyukNo = 999;
        for (Siparis s : baslangicSiparisleri) {
            if (s.getSiparisNo() > enBuyukNo) {
                enBuyukNo = s.getSiparisNo();
            }
            if (s.getDurum() == SiparisDurumu.BEKLEYEN) {
                bekleyenKuyrugu.ekle(s);
            } else if (s.getDurum() == SiparisDurumu.HAZIRLANIYOR) {
                hazirlaniyorListesi.add(s);
            } else {
                tamamlandiListesi.add(s);
            }
            haritayaEkle(s);
        }
        this.siradakiSiparisNo = enBuyukNo + 1;
    }

    private void haritayaEkle(Siparis s) {
        siparisNoHaritasi.put(s.getSiparisNo(), s);
        masaHaritasi.computeIfAbsent(s.getMasaNo(), k -> new ArrayList<>()).add(s);
    }

    private void haritadanCikar(Siparis s) {
        siparisNoHaritasi.remove(s.getSiparisNo());
        List<Siparis> masaSiparisleri = masaHaritasi.get(s.getMasaNo());
        if (masaSiparisleri != null) {
            masaSiparisleri.remove(s);
            if (masaSiparisleri.isEmpty()) {
                masaHaritasi.remove(s.getMasaNo());
            }
        }
    }

    public Siparis siparisOlustur(int masaNo, MenuUrun urun, int adet) {
        if (urun == null) {
            throw new IllegalArgumentException("Geçerli bir ürün seçilmelidir.");
        }
        if (adet <= 0) {
            throw new IllegalArgumentException("Adet sıfırdan büyük olmalıdır.");
        }
        List<SiparisDetay> kalemler = new ArrayList<>();
        kalemler.add(new SiparisDetay(urun.getAd(), adet, urun.getFiyat()));
        return siparisOlustur(masaNo, kalemler);
    }

    /** Birden fazla ürün kalemi içeren yeni bir sipariş oluşturur. */
    public Siparis siparisOlustur(int masaNo, List<SiparisDetay> kalemler) {
        if (masaNo <= 0) {
            throw new IllegalArgumentException("Masa numarası pozitif olmalıdır.");
        }
        if (kalemler == null || kalemler.isEmpty()) {
            throw new IllegalArgumentException("Sipariş en az bir ürün içermelidir.");
        }

        Siparis yeni = new Siparis(siradakiSiparisNo++, masaNo, SiparisDurumu.BEKLEYEN, LocalDateTime.now());
        for (SiparisDetay kalem : kalemler) {
            if (kalem.getAdet() <= 0) {
                throw new IllegalArgumentException("Adet sıfırdan büyük olmalıdır.");
            }
            yeni.detayEkle(new SiparisDetay(kalem.getUrunAdi(), kalem.getAdet(), kalem.getBirimFiyatAninda()));
        }

        bekleyenKuyrugu.ekle(yeni);
        haritayaEkle(yeni);
        kaydet();
        return yeni;
    }

    /** FIFO kuralı gereği bekleyen kuyruğun en önündeki siparişi mutfağa alır. */
    public Siparis siradakiSiparisiMutfagaAl() {
        if (bekleyenKuyrugu.bosMu()) {
            return null;
        }
        Siparis ilk = bekleyenKuyrugu.cikar();
        ilk.setDurum(SiparisDurumu.HAZIRLANIYOR);
        hazirlaniyorListesi.add(ilk);
        kaydet();
        return ilk;
    }

    /** Hazırlanıyor durumundaki siparişi tamamlandı olarak işaretler. */
    public Siparis siparisiTamamla(int siparisNo) {
        Siparis bulunan = siparisNoHaritasi.get(siparisNo);
        if (bulunan == null || bulunan.getDurum() != SiparisDurumu.HAZIRLANIYOR) {
            return null;
        }
        hazirlaniyorListesi.remove(bulunan);
        bulunan.setDurum(SiparisDurumu.TAMAMLANDI);
        tamamlandiListesi.add(bulunan);
        kaydet();
        return bulunan;
    }

    /** Yalnızca Bekleyen durumundaki siparişi siler. */
    public boolean bekleyenSiparisiSil(int siparisNo) {
        Siparis bulunan = siparisNoHaritasi.get(siparisNo);
        if (bulunan == null || bulunan.getDurum() != SiparisDurumu.BEKLEYEN) {
            return false;
        }
        Siparis silinen = bekleyenKuyrugu.kosulaGoreSil(s -> s.getSiparisNo() == siparisNo);
        if (silinen == null) {
            return false;
        }
        haritadanCikar(silinen);
        kaydet();
        return true;
    }

    /**
     * Yalnızca Bekleyen durumundaki siparişin miktarını günceller.
     * Toplam tutar sipariş anındaki birim fiyat üzerinden yeniden hesaplanır.
     */
    public boolean bekleyenMiktarGuncelle(int siparisNo, int yeniAdet) {
        return bekleyenMiktarGuncelle(siparisNo, 0, yeniAdet);
    }

    public boolean bekleyenMiktarGuncelle(int siparisNo, int kalemIndex, int yeniAdet) {
        if (yeniAdet <= 0) {
            throw new IllegalArgumentException("Adet sıfırdan büyük olmalıdır.");
        }
        Siparis bulunan = siparisNoHaritasi.get(siparisNo);
        if (bulunan == null || bulunan.getDurum() != SiparisDurumu.BEKLEYEN
                || kalemIndex < 0 || kalemIndex >= bulunan.getDetaylar().size()) {
            return false;
        }
        bulunan.getDetaylar().get(kalemIndex).setAdet(yeniAdet);
        kaydet();
        return true;
    }

    public Siparis siparisNoIleBul(int siparisNo) {
        return siparisNoHaritasi.get(siparisNo);
    }

    public List<Siparis> masaNoIleBul(int masaNo) {
        List<Siparis> liste = masaHaritasi.get(masaNo);
        return liste == null ? new ArrayList<>() : new ArrayList<>(liste);
    }

    public List<Siparis> getBekleyenler() {
        return bekleyenKuyrugu.tumunuGetir();
    }

    public List<Siparis> getHazirlaniyorlar() {
        return new ArrayList<>(hazirlaniyorListesi);
    }

    public List<Siparis> getTamamlananlar() {
        return new ArrayList<>(tamamlandiListesi);
    }

    public List<Siparis> getTumSiparisler() {
        List<Siparis> tumu = new ArrayList<>();
        tumu.addAll(bekleyenKuyrugu.tumunuGetir());
        tumu.addAll(hazirlaniyorListesi);
        tumu.addAll(tamamlandiListesi);
        return tumu;
    }

    private void kaydet() {
        if (kaydetTetikleyici != null) {
            kaydetTetikleyici.run();
        }
    }
}
