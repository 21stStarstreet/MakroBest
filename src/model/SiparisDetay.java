package model;

/**
 * Bir siparişin içindeki tek bir ürün kalemini temsil eder.
 * {@code birimFiyatAninda} sipariş verildiği anda sabitlenir; sonraki menü fiyat
 * değişiklikleri bu kalemi etkilemez.
 */
public class SiparisDetay {

    private final String urunAdi;
    private int adet;
    private final double birimFiyatAninda;

    public SiparisDetay(String urunAdi, int adet, double birimFiyatAninda) {
        this.urunAdi = urunAdi;
        this.adet = adet;
        this.birimFiyatAninda = birimFiyatAninda;
    }

    public String getUrunAdi() {
        return urunAdi;
    }

    public int getAdet() {
        return adet;
    }

    public void setAdet(int adet) {
        this.adet = adet;
    }

    public double getBirimFiyatAninda() {
        return birimFiyatAninda;
    }

    public double getAraToplam() {
        return birimFiyatAninda * adet;
    }

    @Override
    public String toString() {
        return adet + "x " + urunAdi;
    }
}
