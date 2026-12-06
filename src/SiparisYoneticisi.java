import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;


public class SiparisYoneticisi {
// Hızlı arama yapabilmek için Anahtar(siparişNo) - Değer(SiparişNesnesi) tutan HashMap
    private HashMap<Integer, Siparis> siparisler;
    private  Queue<Siparis> mutfakSirasi;
    private int siraNo = 1; //Her yeni siparişe otomatik artan sıra numarası veremek için
    

    public SiparisYoneticisi() {
        siparisler= new HashMap<>();
        mutfakSirasi = new LinkedList<>();
    }


    // Yeni sipariş ekleme ve fiyatı o an sabitleme metodu
    public void siparisEkle(int masaNo, String urunAdi, double fiyat, int adet){
        //ürünün o anki fiyatı nesneye aktarılıyor (Fiyat sabitleme kuralı)
        Siparis yeni = new Siparis(siraNo, masaNo, urunAdi, fiyat, adet);

        //HashMap içine anahtar-değer mantığıyla kaydediliyor
        siparisler.put(siraNo, yeni);
        mutfakSirasi.add(yeni);
        System.out.println(siraNo + " nolu sipariş başariyla eklendi. Toplam: " + yeni.toplamTutarGetir());
        siraNo++;
    }

    //HashMap kullanarak siparişi anında bulan metot
    public Siparis siparisGetir(int siparisNo){
        return siparisler.get(siparisNo);
    }


    public void miktarGuncelle(int siparisNo, int yeniMiktar){
        Siparis s = siparisler.get(siparisNo);

        if(s == null){
            System.out.println("Siparis bulunamadi.");
            return;
        }

        if(!s.durum.equals("Bekliyor")){
            System.out.println("Hata: Sadece 'Bekliyor' durumundaki siparisin miktari güncellenebilir.");
            return;
        }
        
        if(yeniMiktar<= 0){
            System.out.println("Hata: Miktar 0 veya daha kucuk olamaz!");
            return;
        }

        s.miktar = yeniMiktar;
        System.out.println(siparisNo + " nolu siparisin yeni miktari: " + s.miktar + " | Yeni Toplam: " + s.toplamTutarGetir() );
    }

    public Siparis siradakiSiparisAl() {
        Siparis siradaki = mutfakSirasi.poll();

        if (siradaki != null){
            siradaki.durum = "Hazirlaniyor";
            System.out.println("FIFO ->" + siradaki.siparisNo + "nolu siparis mutfaga alindi(Hazirlaniyor).");
        }else{
            System.out.println("Mutfak sirasi bos.");
        }
        return siradaki;

    }

    public void siparisiTamamla(int siparisNo){
        Siparis s = siparisler.get(siparisNo);

        if( s == null){
            System.out.println("Siparis bulunamadi");
            return;
        }

        if (s.durum.equals("Hazirlaniyor")){
            s.durum = "Tamamlandi";
            System.out.println(siparisNo +" nolu siparis tamamlandi.");
        }else{
            System.out.println("Hata:Sadece 'Hazirlaniyor' durumundaki siparis tamamlanabilir!(Mevcut: " +s.durum + ")");
        }
    }

    // Güvenlik Kısıtı: Sadece "Bekliyor" durumundaki siparişlerin silinmesini sağlayan metot
    public void siparisSil(int siparisNo){
        Siparis s = siparisler.get(siparisNo);

        if(s != null){
            //sadece beklenenler silinebilir kuralı kontrol ediliyor
            if(s.durum.equals("Bekliyor")){
                siparisler.remove(siparisNo);
                mutfakSirasi.remove(s);
                System.out.println(siparisNo + " nolu bekleyen siparis silindi.");

            }
            else{
                System.out.println("Hata: Mutfağa giren veya tamamlanan sipariş silinemez!");

            }
        }
        else{
                System.out.println("Aradiğiniz numaraya ait sipariş bulunamadi.");
            }
        }

        //kodun çalışıp çalışmadığını test ettiğimiz ana metot
        public static void main(String[] args){
            SiparisYoneticisi yonetim = new SiparisYoneticisi();

            //test1:sipariş oluşturma
            yonetim.siparisEkle(2, "Türk Kahvesi",40.0,1);
            yonetim.siparisEkle(5,"Latte",65.0,2);


            yonetim.miktarGuncelle(1,3);
            yonetim.siradakiSiparisAl();
            yonetim.miktarGuncelle(1,4);
            yonetim.siparisiTamamla(1);

            yonetim.siparisSil(1);
            yonetim.siparisSil(2);
        }
}  
    //Siparisin verilerini tutan yardımcı veri sınıfı
class Siparis{
    int siparisNo;
    int masaNo;
    String urunAdi;
    double birimFiyatAninda;//Menü fiyatı değişse bile sipariş anındaki fiyatı korur
    int miktar;
    String durum;//Bekliyor,Hazırlıyor,Tamamlandı

    public Siparis(int siparisNo, int masaNo, String urunAdi, double birimFiyatAninda, int miktar){
        this.siparisNo = siparisNo;
        this.masaNo = masaNo;
        this.urunAdi = urunAdi;
        this.birimFiyatAninda = birimFiyatAninda;
        this.miktar = miktar;
        this.durum = "Bekliyor"; // Yeni açılan her sipariş ilk başta beklemek zorundadır    
        }

        public double toplamTutarGetir(){
            return birimFiyatAninda * miktar;
        }

    }

