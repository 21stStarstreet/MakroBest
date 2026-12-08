package model;

/**
 * Kafede satılan tek bir menü ürününü temsil eder.
 */
public class MenuUrun {

    public static final String[] KATEGORILER = {"İçecek", "Yiyecek", "Tatlı", "Diğer"};

    private final int id;
    private String ad;
    private String kategori;
    private double fiyat;

    public MenuUrun(int id, String ad, double fiyat) {
        this(id, ad, "Diğer", fiyat);
    }

    public MenuUrun(int id, String ad, String kategori, double fiyat) {
        this.id = id;
        this.ad = ad;
        this.kategori = (kategori == null || kategori.trim().isEmpty()) ? "Diğer" : kategori.trim();
        this.fiyat = fiyat;
    }

    public int getId() {
        return id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = (kategori == null || kategori.trim().isEmpty()) ? "Diğer" : kategori.trim();
    }

    public double getFiyat() {
        return fiyat;
    }

    public void setFiyat(double fiyat) {
        this.fiyat = fiyat;
    }

    @Override
    public String toString() {
        return ad + " - " + String.format("%.2f TL", fiyat).replace(",", ".");
    }
}
