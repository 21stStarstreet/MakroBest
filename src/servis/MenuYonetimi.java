package servis;

import model.MenuUrun;
import model.Siparis;
import model.SiparisDurumu;
import veriYapilari.BagliListe;

import java.util.ArrayList;
import java.util.List;

/**
 * Menü ürünlerini {@link BagliListe} üzerinde yöneten servis sınıfı (Kişi 3).
 * Her değişiklik sonrası {@code .kafe} dosyasının toplu güncellenmesini tetikler.
 */
public class MenuYonetimi {

    private final BagliListe<MenuUrun> menu;
    private final Runnable kaydetTetikleyici;
    private int siradakiUrunId;

    public MenuYonetimi(BagliListe<MenuUrun> menu, Runnable kaydetTetikleyici) {
        this.menu = menu;
        this.kaydetTetikleyici = kaydetTetikleyici;
        this.siradakiUrunId = enBuyukIdBul() + 1;
    }

    private int enBuyukIdBul() {
        int max = 0;
        for (MenuUrun u : menu) {
            if (u.getId() > max) {
                max = u.getId();
            }
        }
        return max;
    }

    public List<MenuUrun> tumUrunler() {
        return menu.listeOlarakGetir();
    }

    public List<MenuUrun> kategoriyeGoreGetir(String kategori) {
        if (kategori == null || kategori.trim().isEmpty() || "Tümü".equalsIgnoreCase(kategori.trim())) {
            return tumUrunler();
        }
        List<MenuUrun> sonuc = new ArrayList<>();
        for (MenuUrun u : menu) {
            if (u.getKategori().equalsIgnoreCase(kategori.trim())) {
                sonuc.add(u);
            }
        }
        return sonuc;
    }

    public MenuUrun urunBul(String ad) {
        return menu.kosulaGoreBul(u -> u.getAd().equalsIgnoreCase(ad.trim()));
    }

    public MenuUrun urunEkle(String ad, double fiyat) {
        return urunEkle(ad, "Diğer", fiyat);
    }

    public MenuUrun urunEkle(String ad, String kategori, double fiyat) {
        String temizAd = ad == null ? "" : ad.trim();
        if (temizAd.isEmpty()) {
            throw new IllegalArgumentException("Ürün adı boş bırakılamaz.");
        }
        if (fiyat <= 0) {
            throw new IllegalArgumentException("Fiyat sıfırdan büyük olmalıdır.");
        }
        if (urunBul(temizAd) != null) {
            throw new IllegalArgumentException(temizAd + " zaten menüde mevcut.");
        }
        MenuUrun yeni = new MenuUrun(siradakiUrunId++, temizAd, kategori, fiyat);
        menu.sonaEkle(yeni);
        kaydet();
        return yeni;
    }

    /**
     * Menüdeki ürünün fiyatını günceller.
     * Eski siparişler kendi {@code birimFiyatAninda} değerini koruduğu için etkilenmez.
     */
    public boolean fiyatGuncelle(int urunId, double yeniFiyat) {
        return urunGuncelle(urunId, null, yeniFiyat);
    }

    public boolean urunGuncelle(int urunId, String yeniKategori, double yeniFiyat) {
        if (yeniFiyat <= 0) {
            throw new IllegalArgumentException("Fiyat sıfırdan büyük olmalıdır.");
        }
        MenuUrun bulunan = menu.kosulaGoreBul(u -> u.getId() == urunId);
        if (bulunan == null) {
            return false;
        }
        if (yeniKategori != null && !yeniKategori.trim().isEmpty()) {
            bulunan.setKategori(yeniKategori);
        }
        bulunan.setFiyat(yeniFiyat);
        kaydet();
        return true;
    }

    /**
     * Aktif (Bekleyen veya Hazırlanıyor) siparişte kullanılmıyorsa ürünü menüden siler.
     */
    public boolean urunSil(int urunId, List<Siparis> tumSiparisler) {
        MenuUrun bulunan = menu.kosulaGoreBul(u -> u.getId() == urunId);
        if (bulunan == null) {
            return false;
        }
        if (aktifSiparisteVarMi(bulunan.getAd(), tumSiparisler)) {
            throw new IllegalStateException(bulunan.getAd() + " aktif bir siparişte kullanıldığı için silinemez.");
        }
        boolean silindi = menu.kosulaGoreSil(u -> u.getId() == urunId);
        if (silindi) {
            kaydet();
        }
        return silindi;
    }

    private boolean aktifSiparisteVarMi(String urunAdi, List<Siparis> tumSiparisler) {
        for (Siparis s : tumSiparisler) {
            if ((s.getDurum() == SiparisDurumu.BEKLEYEN || s.getDurum() == SiparisDurumu.HAZIRLANIYOR)
                    && s.urunIceriyorMu(urunAdi)) {
                return true;
            }
        }
        return false;
    }

    private void kaydet() {
        if (kaydetTetikleyici != null) {
            kaydetTetikleyici.run();
        }
    }
}
