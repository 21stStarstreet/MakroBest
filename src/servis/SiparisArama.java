package servis;

import model.Siparis;
import model.SiparisDurumu;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Sipariş no, masa no, ürün adı ve duruma göre arama yapan servis sınıfı (Kişi 3).
 * Sonuçları GUI tablosuna aktarılmak üzere dinamik {@link ArrayList} olarak döndürür.
 */
public class SiparisArama {

    public ArrayList<Siparis> siparisNoIleAra(List<Siparis> siparisler, int siparisNo) {
        ArrayList<Siparis> sonuc = new ArrayList<>();
        for (Siparis s : siparisler) {
            if (s.getSiparisNo() == siparisNo) {
                sonuc.add(s);
            }
        }
        return sonuc;
    }

    public ArrayList<Siparis> masaNoIleAra(List<Siparis> siparisler, int masaNo) {
        ArrayList<Siparis> sonuc = new ArrayList<>();
        for (Siparis s : siparisler) {
            if (s.getMasaNo() == masaNo) {
                sonuc.add(s);
            }
        }
        return sonuc;
    }

    public ArrayList<Siparis> urunAdiIleAra(List<Siparis> siparisler, String urunAdi) {
        ArrayList<Siparis> sonuc = new ArrayList<>();
        String aranan = urunAdi.trim().toLowerCase(Locale.forLanguageTag("tr"));
        for (Siparis s : siparisler) {
            if (s.getIcerikMetni().toLowerCase(Locale.forLanguageTag("tr")).contains(aranan)) {
                sonuc.add(s);
            }
        }
        return sonuc;
    }

    public ArrayList<Siparis> durumIleAra(List<Siparis> siparisler, SiparisDurumu durum) {
        ArrayList<Siparis> sonuc = new ArrayList<>();
        for (Siparis s : siparisler) {
            if (s.getDurum() == durum) {
                sonuc.add(s);
            }
        }
        return sonuc;
    }
}
