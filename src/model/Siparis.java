package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Masa numarası, oluşturulma zamanı, durumu ve sipariş kalemlerini tutan ana sipariş modeli.
 */
public class Siparis {

    private static final DateTimeFormatter SAAT_FORMATI = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final int siparisNo;
    private final int masaNo;
    private SiparisDurumu durum;
    private final LocalDateTime olusturmaZamani;
    private final List<SiparisDetay> detaylar;

    public Siparis(int siparisNo, int masaNo, SiparisDurumu durum, LocalDateTime olusturmaZamani) {
        this.siparisNo = siparisNo;
        this.masaNo = masaNo;
        this.durum = durum;
        this.olusturmaZamani = olusturmaZamani;
        this.detaylar = new ArrayList<>();
    }

    public int getSiparisNo() {
        return siparisNo;
    }

    public int getMasaNo() {
        return masaNo;
    }

    public SiparisDurumu getDurum() {
        return durum;
    }

    public void setDurum(SiparisDurumu durum) {
        this.durum = durum;
    }

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public String getSaatMetni() {
        return olusturmaZamani.format(SAAT_FORMATI);
    }

    public List<SiparisDetay> getDetaylar() {
        return detaylar;
    }

    public void detayEkle(SiparisDetay detay) {
        detaylar.add(detay);
    }

    public double getToplamTutar() {
        double toplam = 0;
        for (SiparisDetay d : detaylar) {
            toplam += d.getAraToplam();
        }
        return toplam;
    }

    public String getTutarMetni() {
        return String.format("%.2f TL", getToplamTutar()).replace(",", ".");
    }

    public String getIcerikMetni() {
        if (detaylar.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < detaylar.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(detaylar.get(i).toString());
        }
        return sb.toString();
    }

    public boolean urunIceriyorMu(String urunAdi) {
        for (SiparisDetay d : detaylar) {
            if (d.getUrunAdi().equalsIgnoreCase(urunAdi)) {
                return true;
            }
        }
        return false;
    }
}
