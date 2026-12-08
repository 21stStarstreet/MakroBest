package veriYapilari;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

/**
 * Sıfırdan yazılmış bağlı düğüm tabanlı FIFO Kuyruk (Queue) implementasyonu.
 * Bekleyen siparişlerin geliş sırasıyla mutfağa alınmasını sağlar (enqueue / dequeue O(1)).
 */
public class Kuyruk<T> {

    private static class Dugum<T> {
        T veri;
        Dugum<T> sonraki;

        Dugum(T veri) {
            this.veri = veri;
        }
    }

    private Dugum<T> on;
    private Dugum<T> arka;
    private int boyut;

    /** Kuyruğun sonuna eleman ekler (enqueue - O(1)). */
    public void ekle(T veri) {
        Dugum<T> yeni = new Dugum<>(veri);
        if (arka == null) {
            on = yeni;
            arka = yeni;
        } else {
            arka.sonraki = yeni;
            arka = yeni;
        }
        boyut++;
    }

    /** Kuyruğun önündeki ilk elemanı çıkarır ve döndürür (dequeue - O(1)). */
    public T cikar() {
        if (on == null) {
            throw new NoSuchElementException("Kuyruk boş.");
        }
        T veri = on.veri;
        on = on.sonraki;
        if (on == null) {
            arka = null;
        }
        boyut--;
        return veri;
    }

    /** Kuyruğun önündeki elemanı çıkarmadan döndürür (peek - O(1)). */
    public T ondeki() {
        if (on == null) {
            return null;
        }
        return on.veri;
    }

    /** Bekleyen bir siparişi iptal etmek gerektiğinde koşula göre kuyruktan çıkarır. */
    public T kosulaGoreSil(Predicate<T> kosul) {
        Dugum<T> onceki = null;
        Dugum<T> mevcut = on;
        while (mevcut != null) {
            if (kosul.test(mevcut.veri)) {
                T silinen = mevcut.veri;
                if (onceki == null) {
                    on = mevcut.sonraki;
                    if (on == null) {
                        arka = null;
                    }
                } else {
                    onceki.sonraki = mevcut.sonraki;
                    if (mevcut == arka) {
                        arka = onceki;
                    }
                }
                boyut--;
                return silinen;
            }
            onceki = mevcut;
            mevcut = mevcut.sonraki;
        }
        return null;
    }

    public boolean bosMu() {
        return boyut == 0;
    }

    public int boyut() {
        return boyut;
    }

    public List<T> tumunuGetir() {
        List<T> liste = new ArrayList<>();
        Dugum<T> mevcut = on;
        while (mevcut != null) {
            liste.add(mevcut.veri);
            mevcut = mevcut.sonraki;
        }
        return liste;
    }
}
