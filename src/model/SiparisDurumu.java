package model;

/**
 * Siparişin mutfak yaşam döngüsündeki üç durumunu temsil eder.
 */
public enum SiparisDurumu {
    BEKLEYEN("Bekleyen"),
    HAZIRLANIYOR("Hazırlanıyor"),
    TAMAMLANDI("Tamamlandı");

    private final String gorunenAd;

    SiparisDurumu(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    public String getGorunenAd() {
        return gorunenAd;
    }

    public static SiparisDurumu metinden(String metin) {
        for (SiparisDurumu d : values()) {
            if (d.name().equalsIgnoreCase(metin) || d.gorunenAd.equalsIgnoreCase(metin)) {
                return d;
            }
        }
        throw new IllegalArgumentException("Geçersiz sipariş durumu: " + metin);
    }

    @Override
    public String toString() {
        return gorunenAd;
    }
}
