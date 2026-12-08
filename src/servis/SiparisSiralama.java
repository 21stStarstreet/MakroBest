package servis;

import model.Siparis;

import java.util.ArrayList;
import java.util.List;

/**
 * Siparişleri tutara ve oluşturulma zamanına göre sıralayan servis sınıfı (Kişi 3).
 * Proje kuralı gereği {@code Collections.sort()} ve {@code Arrays.sort()} kullanılmaz;
 * kopya {@link ArrayList} üzerinde sıfırdan Bubble Sort algoritması uygulanır.
 */
public class SiparisSiralama {

    public ArrayList<Siparis> tutaraGoreSirala(List<Siparis> siparisler, boolean artan) {
        ArrayList<Siparis> liste = new ArrayList<>(siparisler);
        int n = liste.size();
        for (int i = 0; i < n - 1; i++) {
            boolean yerDegisti = false;
            for (int j = 0; j < n - 1 - i; j++) {
                double sol = liste.get(j).getToplamTutar();
                double sag = liste.get(j + 1).getToplamTutar();
                boolean degistir = artan ? sol > sag : sol < sag;
                if (degistir) {
                    Siparis gecici = liste.get(j);
                    liste.set(j, liste.get(j + 1));
                    liste.set(j + 1, gecici);
                    yerDegisti = true;
                }
            }
            if (!yerDegisti) {
                break;
            }
        }
        return liste;
    }

    public ArrayList<Siparis> zamanaGoreSirala(List<Siparis> siparisler, boolean eskidenYeniye) {
        ArrayList<Siparis> liste = new ArrayList<>(siparisler);
        int n = liste.size();
        for (int i = 0; i < n - 1; i++) {
            boolean yerDegisti = false;
            for (int j = 0; j < n - 1 - i; j++) {
                int karsilastirma = liste.get(j).getOlusturmaZamani()
                        .compareTo(liste.get(j + 1).getOlusturmaZamani());
                boolean degistir = eskidenYeniye ? karsilastirma > 0 : karsilastirma < 0;
                if (degistir) {
                    Siparis gecici = liste.get(j);
                    liste.set(j, liste.get(j + 1));
                    liste.set(j + 1, gecici);
                    yerDegisti = true;
                }
            }
            if (!yerDegisti) {
                break;
            }
        }
        return liste;
    }
}
