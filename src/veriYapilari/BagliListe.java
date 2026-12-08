package veriYapilari;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

/**
 * Sıfırdan yazılmış tek yönlü generic Bağlı Liste (Singly Linked List) implementasyonu.
 * Menü ürünlerini dinamik düğümler halinde tutmak için kullanılır.
 */
public class BagliListe<T> implements Iterable<T> {

    private static class Dugum<T> {
        T veri;
        Dugum<T> sonraki;

        Dugum(T veri) {
            this.veri = veri;
        }
    }

    private Dugum<T> bas;
    private Dugum<T> son;
    private int boyut;

    public void sonaEkle(T veri) {
        Dugum<T> yeni = new Dugum<>(veri);
        if (bas == null) {
            bas = yeni;
            son = yeni;
        } else {
            son.sonraki = yeni;
            son = yeni;
        }
        boyut++;
    }

    public boolean kosulaGoreSil(Predicate<T> kosul) {
        Dugum<T> onceki = null;
        Dugum<T> mevcut = bas;
        while (mevcut != null) {
            if (kosul.test(mevcut.veri)) {
                if (onceki == null) {
                    bas = mevcut.sonraki;
                    if (bas == null) {
                        son = null;
                    }
                } else {
                    onceki.sonraki = mevcut.sonraki;
                    if (mevcut == son) {
                        son = onceki;
                    }
                }
                boyut--;
                return true;
            }
            onceki = mevcut;
            mevcut = mevcut.sonraki;
        }
        return false;
    }

    public T kosulaGoreBul(Predicate<T> kosul) {
        Dugum<T> mevcut = bas;
        while (mevcut != null) {
            if (kosul.test(mevcut.veri)) {
                return mevcut.veri;
            }
            mevcut = mevcut.sonraki;
        }
        return null;
    }

    public int boyut() {
        return boyut;
    }

    public boolean bosMu() {
        return boyut == 0;
    }

    public List<T> listeOlarakGetir() {
        List<T> liste = new ArrayList<>();
        Dugum<T> mevcut = bas;
        while (mevcut != null) {
            liste.add(mevcut.veri);
            mevcut = mevcut.sonraki;
        }
        return liste;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Dugum<T> mevcut = bas;

            @Override
            public boolean hasNext() {
                return mevcut != null;
            }

            @Override
            public T next() {
                if (mevcut == null) {
                    throw new NoSuchElementException();
                }
                T veri = mevcut.veri;
                mevcut = mevcut.sonraki;
                return veri;
            }
        };
    }
}
