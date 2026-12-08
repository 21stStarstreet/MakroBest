package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Uygulama arayüzünde kullanılan anti-aliased vektör ikonlar ve pencere rozeti.
 * Harici görsel/ikon dosyası veya font emojisi gerektirmeden keskin çizim sağlar.
 */
public final class KafeIkonlari {

    private KafeIkonlari() {
    }

    /**
     * Makro Kafe'nin fötr/silindir şapkalı, kıvrık bıyıklı ve monokllu kahve fincanı logosunu çizer.
     */
    public static Icon makroKafeLogosu(int boyut) {
        return new VektorIkon(boyut, boyut, (g2, x, y, w, h) -> {
            float s = boyut;
            float ox = x;
            float oy = y;

            // 1. Alt tabak (#E09145)
            g2.setColor(Tema.CREMA_VURGU);
            g2.fill(new RoundRectangle2D.Float(ox + s * 0.14f, oy + s * 0.84f, s * 0.58f, Math.max(2f, s * 0.055f), s * 0.04f, s * 0.04f));

            // 2. Sağ D-şekilli kulp (#F6F1EA)
            float kulpKalinlik = Math.max(2f, s * 0.075f);
            g2.setColor(Tema.ARKA_PLAN);
            g2.setStroke(new BasicStroke(kulpKalinlik, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D kulp = new Path2D.Float();
            kulp.moveTo(ox + s * 0.66f, oy + s * 0.45f);
            kulp.curveTo(ox + s * 0.88f, oy + s * 0.43f, ox + s * 0.88f, oy + s * 0.72f, ox + s * 0.64f, oy + s * 0.70f);
            g2.draw(kulp);

            // 3. Fincan gövdesi (#F6F1EA dolgu + #E09145 ince kontur)
            Path2D fincan = new Path2D.Float();
            fincan.moveTo(ox + s * 0.18f, oy + s * 0.38f);
            fincan.lineTo(ox + s * 0.68f, oy + s * 0.38f);
            fincan.lineTo(ox + s * 0.64f, oy + s * 0.68f);
            fincan.quadTo(ox + s * 0.62f, oy + s * 0.82f, ox + s * 0.43f, oy + s * 0.82f);
            fincan.quadTo(ox + s * 0.24f, oy + s * 0.82f, ox + s * 0.22f, oy + s * 0.68f);
            fincan.closePath();

            g2.setColor(Tema.ARKA_PLAN);
            g2.fill(fincan);
            g2.setColor(Tema.CREMA_VURGU);
            g2.setStroke(new BasicStroke(Math.max(1.2f, s * 0.025f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(fincan);

            // 4. Sol üst kenara -22 derece eğik fötr/silindir şapka
            Graphics2D hg = (Graphics2D) g2.create();
            float pivotX = ox + s * 0.32f;
            float pivotY = oy + s * 0.30f;
            hg.rotate(Math.toRadians(-22), pivotX, pivotY);

            Path2D sapkaGovde = new Path2D.Float();
            sapkaGovde.moveTo(pivotX - s * 0.16f, pivotY);
            sapkaGovde.lineTo(pivotX - s * 0.13f, pivotY - s * 0.24f);
            sapkaGovde.quadTo(pivotX, pivotY - s * 0.27f, pivotX + s * 0.13f, pivotY - s * 0.24f);
            sapkaGovde.lineTo(pivotX + s * 0.16f, pivotY);
            sapkaGovde.closePath();

            hg.setColor(Tema.KENAR_AKTIF);
            hg.fill(sapkaGovde);
            hg.setColor(Tema.CREMA_VURGU);
            hg.setStroke(new BasicStroke(Math.max(1.1f, s * 0.024f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            hg.draw(sapkaGovde);

            // Altın kurdele şeridi
            hg.setColor(Tema.CREMA_VURGU);
            hg.fill(new RoundRectangle2D.Float(pivotX - s * 0.155f, pivotY - s * 0.065f, s * 0.31f, Math.max(1.8f, s * 0.045f), s * 0.01f, s * 0.01f));

            // Şapka siperliği (brim)
            RoundRectangle2D brim = new RoundRectangle2D.Float(pivotX - s * 0.24f, pivotY - s * 0.018f, s * 0.48f, Math.max(2.2f, s * 0.055f), s * 0.04f, s * 0.04f);
            hg.setColor(Tema.KENAR_CUBUGU);
            hg.fill(brim);
            hg.setColor(Tema.CREMA_VURGU);
            hg.setStroke(new BasicStroke(Math.max(1.0f, s * 0.022f)));
            hg.draw(brim);
            hg.dispose();

            // 5. Sağ göz hizasında monokl ve sarkan ince zincir
            float mx = ox + s * 0.55f;
            float my = oy + s * 0.52f;
            float mr = s * 0.072f;
            g2.setColor(new Color(0xFF, 0xFD, 0xF9));
            g2.fillOval(Math.round(mx - mr), Math.round(my - mr), Math.round(mr * 2), Math.round(mr * 2));
            g2.setColor(Tema.KENAR_CUBUGU);
            g2.setStroke(new BasicStroke(Math.max(1.3f, s * 0.026f)));
            g2.drawOval(Math.round(mx - mr), Math.round(my - mr), Math.round(mr * 2), Math.round(mr * 2));

            Path2D zincir = new Path2D.Float();
            zincir.moveTo(mx + mr * 0.85f, my + mr * 0.45f);
            zincir.curveTo(ox + s * 0.65f, oy + s * 0.62f, ox + s * 0.57f, oy + s * 0.68f, ox + s * 0.60f, oy + s * 0.77f);
            g2.setColor(Tema.VURGU);
            g2.setStroke(new BasicStroke(Math.max(1.0f, s * 0.020f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(zincir);

            // 6. Klasik kıvrık bıyık (#231A15)
            float bx = ox + s * 0.42f;
            float by = oy + s * 0.66f;
            Path2D biyik = new Path2D.Float();
            biyik.moveTo(bx, by);
            biyik.curveTo(bx - s * 0.02f, by - s * 0.055f, bx - s * 0.09f, by - s * 0.055f, bx - s * 0.13f, by - s * 0.015f);
            biyik.curveTo(bx - s * 0.15f, by + s * 0.010f, bx - s * 0.175f, by - s * 0.005f, bx - s * 0.18f, by - s * 0.028f);
            biyik.curveTo(bx - s * 0.17f, by + s * 0.045f, bx - s * 0.10f, by + s * 0.060f, bx - s * 0.045f, by + s * 0.035f);
            biyik.quadTo(bx - s * 0.015f, by + s * 0.020f, bx, by + s * 0.010f);
            biyik.quadTo(bx + s * 0.015f, by + s * 0.020f, bx + s * 0.045f, by + s * 0.035f);
            biyik.curveTo(bx + s * 0.10f, by + s * 0.060f, bx + s * 0.17f, by + s * 0.045f, bx + s * 0.18f, by - s * 0.028f);
            biyik.curveTo(bx + s * 0.175f, by - s * 0.005f, bx + s * 0.15f, by + s * 0.010f, bx + s * 0.13f, by - s * 0.015f);
            biyik.curveTo(bx + s * 0.09f, by - s * 0.055f, bx + s * 0.02f, by - s * 0.055f, bx, by);
            biyik.closePath();

            g2.setColor(Tema.KENAR_CUBUGU);
            g2.fill(biyik);
        });
    }

    /** Marka başlığı için buharlı kahve fincanı ikonu. */
    public static Icon kahveFincani(int boyut, Color renk) {
        return new VektorIkon(boyut, boyut, (g2, x, y, w, h) -> {
            g2.setColor(renk);
            float kalinlik = Math.max(1.5f, boyut / 11f);
            g2.setStroke(new BasicStroke(kalinlik, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float pad = boyut * 0.14f;
            float govdeX = x + pad;
            float govdeY = y + boyut * 0.36f;
            float govdeW = boyut * 0.56f;
            float govdeH = boyut * 0.44f;

            // Fincan gövdesi (alt köşeleri yumuşak)
            Path2D fincan = new Path2D.Float();
            fincan.moveTo(govdeX, govdeY);
            fincan.lineTo(govdeX + govdeW, govdeY);
            fincan.lineTo(govdeX + govdeW * 0.88f, govdeY + govdeH * 0.78f);
            fincan.quadTo(govdeX + govdeW * 0.50f, govdeY + govdeH * 1.06f,
                    govdeX + govdeW * 0.12f, govdeY + govdeH * 0.78f);
            fincan.closePath();
            g2.draw(fincan);

            // Fincan kulpu
            float kulpX = govdeX + govdeW - kalinlik * 0.3f;
            float kulpY = govdeY + govdeH * 0.14f;
            g2.draw(new Arc2D.Float(kulpX, kulpY, boyut * 0.22f, govdeH * 0.56f, -90, 180, Arc2D.OPEN));

            // Alt tabak çizgisi
            float tabakY = y + boyut * 0.88f;
            g2.drawLine(Math.round(x + pad * 0.8f), Math.round(tabakY),
                    Math.round(govdeX + govdeW + pad * 0.4f), Math.round(tabakY));

            // Buhar kıvrımları
            for (int i = 0; i < 2; i++) {
                float bx = govdeX + govdeW * (0.30f + i * 0.36f);
                Path2D buhar = new Path2D.Float();
                buhar.moveTo(bx, y + boyut * 0.26f);
                buhar.curveTo(bx - boyut * 0.06f, y + boyut * 0.18f,
                        bx + boyut * 0.06f, y + boyut * 0.13f,
                        bx, y + boyut * 0.06f);
                g2.draw(buhar);
            }
        });
    }

    /** Sipariş Paneli için fiş / pano ikonu. */
    public static Icon siparisIkonu(int boyut, Color renk) {
        return new VektorIkon(boyut, boyut, (g2, x, y, w, h) -> {
            g2.setColor(renk);
            float kalinlik = Math.max(1.5f, boyut / 11f);
            g2.setStroke(new BasicStroke(kalinlik, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float sol = x + boyut * 0.20f;
            float ust = y + boyut * 0.14f;
            float gen = boyut * 0.60f;
            float yuk = boyut * 0.72f;
            g2.draw(new RoundRectangle2D.Float(sol, ust, gen, yuk, 4, 4));

            float satirX1 = sol + gen * 0.22f;
            float satirX2 = sol + gen * 0.78f;
            g2.drawLine(Math.round(satirX1), Math.round(ust + yuk * 0.30f),
                    Math.round(satirX2), Math.round(ust + yuk * 0.30f));
            g2.drawLine(Math.round(satirX1), Math.round(ust + yuk * 0.52f),
                    Math.round(satirX2), Math.round(ust + yuk * 0.52f));
            g2.drawLine(Math.round(satirX1), Math.round(ust + yuk * 0.74f),
                    Math.round(sol + gen * 0.58f), Math.round(ust + yuk * 0.74f));
        });
    }

    /** Menü Yönetimi için kahve çekirdeği / menü kartı ikonu. */
    public static Icon menuIkonu(int boyut, Color renk) {
        return new VektorIkon(boyut, boyut, (g2, x, y, w, h) -> {
            g2.setColor(renk);
            float kalinlik = Math.max(1.5f, boyut / 11f);
            g2.setStroke(new BasicStroke(kalinlik, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float pad = boyut * 0.16f;
            float gen = boyut - pad * 2;
            float yuk = boyut - pad * 2;
            g2.draw(new RoundRectangle2D.Float(x + pad, y + pad, gen, yuk, 4, 4));

            float cx = x + boyut * 0.5f;
            float cy = y + boyut * 0.5f;
            float r = boyut * 0.18f;
            g2.drawOval(Math.round(cx - r), Math.round(cy - r * 1.1f), Math.round(r * 2), Math.round(r * 2.2f));

            Path2D yarik = new Path2D.Float();
            yarik.moveTo(cx, cy - r * 0.95f);
            yarik.curveTo(cx - r * 0.35f, cy - r * 0.2f, cx + r * 0.35f, cy + r * 0.2f, cx, cy + r * 0.95f);
            g2.draw(yarik);
        });
    }

    /** Arama ve Sıralama için büyüteç ikonu. */
    public static Icon aramaIkonu(int boyut, Color renk) {
        return new VektorIkon(boyut, boyut, (g2, x, y, w, h) -> {
            g2.setColor(renk);
            float kalinlik = Math.max(1.6f, boyut / 10f);
            g2.setStroke(new BasicStroke(kalinlik, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            float cap = boyut * 0.50f;
            float ox = x + boyut * 0.16f;
            float oy = y + boyut * 0.16f;
            g2.drawOval(Math.round(ox), Math.round(oy), Math.round(cap), Math.round(cap));

            float basX = ox + cap * 0.84f;
            float basY = oy + cap * 0.84f;
            g2.drawLine(Math.round(basX), Math.round(basY),
                    Math.round(x + boyut * 0.84f), Math.round(y + boyut * 0.84f));
        });
    }

    /** JFrame pencere başlık çubuğu için 32x32 koyu espresso rozet ikonu. */
    public static Image uygulamaIkonu() {
        int boyut = 32;
        BufferedImage img = new BufferedImage(boyut, boyut, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Tema.KENAR_CUBUGU);
        g2.fillRoundRect(1, 1, boyut - 2, boyut - 2, 10, 10);

        g2.setColor(Tema.CREMA_VURGU);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(1, 1, boyut - 3, boyut - 3, 10, 10);

        Icon logo = makroKafeLogosu(26);
        logo.paintIcon(null, g2, 3, 3);
        g2.dispose();
        return img;
    }

    @FunctionalInterface
    private interface Cizim {
        void ciz(Graphics2D g2, int x, int y, int w, int h);
    }

    private static final class VektorIkon implements Icon {
        private final int genislik;
        private final int yukseklik;
        private final Cizim cizim;

        private VektorIkon(int genislik, int yukseklik, Cizim cizim) {
            this.genislik = genislik;
            this.yukseklik = yukseklik;
            this.cizim = cizim;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            cizim.ciz(g2, x, y, genislik, yukseklik);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return genislik;
        }

        @Override
        public int getIconHeight() {
            return yukseklik;
        }
    }
}
