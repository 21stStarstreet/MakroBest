package gui;

import model.SiparisDurumu;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Kafe Sipariş Yönetim Sistemi'nin renk paleti, tipografisi ve özel boyanmış Swing
 * bileşen yardımcılarını barındırır.
 *
 * Estetik yön: Koyu espresso sol menü + sıcak yulaf sütü çalışma yüzeyi + karamel/crema vurgular.
 */
public final class Tema {

    // --- Koyu Espresso Kenar Çubuğu Renkleri ---
    public static final Color KENAR_CUBUGU = new Color(0x23, 0x1A, 0x15);
    public static final Color KENAR_HOVER = new Color(0x32, 0x26, 0x1F);
    public static final Color KENAR_AKTIF = new Color(0x3F, 0x2F, 0x26);
    public static final Color KENAR_METIN = new Color(0xEF, 0xE7, 0xDF);
    public static final Color KENAR_IKINCIL = new Color(0xB8, 0xA9, 0x9A);
    public static final Color KENAR_AYIRICI = new Color(0x36, 0x29, 0x22);
    public static final Color CREMA_VURGU = new Color(0xE0, 0x91, 0x45);

    // --- İçerik Yüzeyi (Yulaf Sütü & Parşömen) ---
    public static final Color ARKA_PLAN = new Color(0xF6, 0xF1, 0xEA);
    public static final Color YUZEY = new Color(0xFF, 0xFF, 0xFF);
    public static final Color YUZEY_ZEBRA = new Color(0xFB, 0xF8, 0xF4);
    public static final Color TABLO_BASLIK = new Color(0xF0, 0xE8, 0xDE);
    public static final Color AKTIF_SATIR = new Color(0xEF, 0xE4, 0xD6);
    public static final Color KENARLIK = new Color(0xE4, 0xD9, 0xCC);
    public static final Color GOLGE_ALT = new Color(0xD8, 0xCB, 0xBC);

    // --- Metin & Etkileşim ---
    public static final Color METIN_BIRINCIL = new Color(0x23, 0x1A, 0x15);
    public static final Color METIN_IKINCIL = new Color(0x64, 0x56, 0x4B);
    public static final Color METIN_SOLUK = new Color(0x8F, 0x80, 0x73);

    public static final Color VURGU = new Color(0xA8, 0x53, 0x1A);
    public static final Color VURGU_HOVER = new Color(0x8C, 0x43, 0x13);
    public static final Color VURGU_BASILI = new Color(0x73, 0x35, 0x0E);

    // --- Durum Renkleri & Rozet Dolguları ---
    public static final Color DURUM_BEKLEYEN = new Color(0xB9, 0x1C, 0x1C);
    public static final Color DURUM_BEKLEYEN_DOLGU = new Color(0xFE, 0xE2, 0xE2);

    public static final Color DURUM_HAZIRLANIYOR = new Color(0xB4, 0x53, 0x09);
    public static final Color DURUM_HAZIRLANIYOR_DOLGU = new Color(0xFE, 0xF3, 0xC7);

    public static final Color DURUM_TAMAMLANDI = new Color(0x15, 0x80, 0x3D);
    public static final Color DURUM_TAMAMLANDI_DOLGU = new Color(0xDC, 0xFC, 0xE7);

    public static final Color HATA_KIRMIZI = new Color(0xB9, 0x1C, 0x1C);

    // --- Yazı Tipleri (Varsayılan sistem/Swing fontu) ---
    public static final Font BASLIK_MARKA = new Font(null, Font.BOLD, 18);
    public static final Font BASLIK_BUYUK = new Font(null, Font.BOLD, 21);
    public static final Font KPI_RAKAM = new Font(null, Font.BOLD, 20);
    public static final Font BASLIK_ORTA = new Font(null, Font.BOLD, 15);
    public static final Font METIN_NORMAL = new Font(null, Font.PLAIN, 13);
    public static final Font METIN_KALIN = new Font(null, Font.BOLD, 13);
    public static final Font METIN_KUCUK = new Font(null, Font.PLAIN, 12);
    public static final Font METIN_KUCUK_KALIN = new Font(null, Font.BOLD, 12);

    // --- Boşluklar ---
    public static final int BOSLUK_8 = 8;
    public static final int BOSLUK_12 = 12;
    public static final int BOSLUK_16 = 14;
    public static final int BOSLUK_24 = 18;

    private static final int KART_YARICAP = 12;
    private static final int KONTROL_YARICAP = 8;

    private Tema() {
    }

    /** Sistem Look & Feel ve temel Swing font ayarlarını uygular. */
    public static void gorunumAyarla() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Sistem L&F kullanılamazsa varsayılan L&F ile devam edilir
        }
        UIManager.put("OptionPane.messageFont", METIN_NORMAL);
        UIManager.put("OptionPane.buttonFont", METIN_KALIN);
        UIManager.put("ComboBox.font", METIN_NORMAL);
        UIManager.put("Spinner.font", METIN_NORMAL);
        UIManager.put("ToolTip.font", METIN_KUCUK);
    }

    public static JPanel kartOlustur(int icBosluk) {
        return vurguKartOlustur(icBosluk, null);
    }

    /** Üst kenarında ince durum/kategori şeridi bulunan yuvarlak köşeli kafe kartı oluşturur. */
    public static JPanel vurguKartOlustur(int icBosluk, Color ustSeritRengi) {
        int ustBosluk = ustSeritRengi != null ? icBosluk + 3 : icBosluk;
        JPanel kart = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Alt kenarda çok hafif 1px sıcak gölge çizgisi
                g2.setColor(GOLGE_ALT);
                g2.fillRoundRect(0, 1, w - 1, h - 2, KART_YARICAP, KART_YARICAP);

                // Kart gövdesi
                Shape govde = new RoundRectangle2D.Float(0, 0, w - 1, h - 2, KART_YARICAP, KART_YARICAP);
                g2.setColor(YUZEY);
                g2.fill(govde);

                if (ustSeritRengi != null) {
                    Shape eskiKlip = g2.getClip();
                    g2.setClip(govde);
                    g2.setColor(ustSeritRengi);
                    g2.fillRect(0, 0, w, 4);
                    g2.setClip(eskiKlip);
                }

                // İnce kenarlık
                g2.setColor(KENARLIK);
                g2.draw(govde);
                g2.dispose();
            }
        };
        kart.setOpaque(false);
        kart.setBorder(BorderFactory.createEmptyBorder(ustBosluk, icBosluk, icBosluk + 1, icBosluk));
        return kart;
    }

    public static JButton butonBirincil(String yazi) {
        return new KafeButon(yazi, VURGU, VURGU_HOVER, VURGU_BASILI, Color.WHITE, null, METIN_KALIN, 9, 18);
    }

    public static JButton butonIkincil(String yazi, Color yaziRengi) {
        return new KafeButon(yazi, YUZEY, YUZEY_ZEBRA, AKTIF_SATIR, yaziRengi, KENARLIK, METIN_NORMAL, 8, 14);
    }

    public static JTextField metinKutusuOlustur(int sutun) {
        JTextField alan = new JTextField(sutun) {
            private boolean odakli = false;

            {
                addFocusListener(new FocusAdapter() {
                    @Override
                    public void focusGained(FocusEvent e) {
                        odakli = true;
                        repaint();
                    }

                    @Override
                    public void focusLost(FocusEvent e) {
                        odakli = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(YUZEY);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, KONTROL_YARICAP, KONTROL_YARICAP);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(odakli ? VURGU : KENARLIK);
                g2.setStroke(new BasicStroke(odakli ? 1.5f : 1.0f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, KONTROL_YARICAP, KONTROL_YARICAP);
                g2.dispose();
            }
        };
        alan.setOpaque(false);
        alan.setFont(METIN_NORMAL);
        alan.setForeground(METIN_BIRINCIL);
        alan.setCaretColor(VURGU);
        alan.setBorder(BorderFactory.createEmptyBorder(7, 11, 7, 11));
        return alan;
    }

    public static void comboHazirla(JComboBox<?> cmb) {
        cmb.setFont(METIN_NORMAL);
        cmb.setForeground(METIN_BIRINCIL);
        cmb.setBackground(YUZEY);
        cmb.setPreferredSize(new Dimension(Math.max(cmb.getPreferredSize().width, 130), 34));
    }

    public static void spinnerHazirla(JSpinner spn) {
        spn.setFont(METIN_NORMAL);
        spn.setPreferredSize(new Dimension(68, 34));
        JComponent editor = spn.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setFont(METIN_NORMAL);
            tf.setForeground(METIN_BIRINCIL);
        }
    }

    public static void tabloHazirla(JTable tablo, int... sagaHizaliSutunlar) {
        tablo.setFont(METIN_NORMAL);
        tablo.setForeground(METIN_BIRINCIL);
        tablo.setBackground(YUZEY);
        tablo.setRowHeight(34);
        tablo.setShowVerticalLines(false);
        tablo.setShowHorizontalLines(true);
        tablo.setGridColor(KENARLIK);
        tablo.setIntercellSpacing(new Dimension(0, 1));
        tablo.setSelectionBackground(AKTIF_SATIR);
        tablo.setSelectionForeground(METIN_BIRINCIL);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablo.setFillsViewportHeight(true);

        JTableHeader baslik = tablo.getTableHeader();
        baslik.setFont(METIN_KUCUK_KALIN);
        baslik.setForeground(METIN_IKINCIL);
        baslik.setBackground(TABLO_BASLIK);
        baslik.setReorderingAllowed(false);
        baslik.setPreferredSize(new Dimension(0, 34));
        baslik.setDefaultRenderer(new KafeBaslikRenderer(baslik.getDefaultRenderer(), sagaHizaliSutunlar));

        DefaultTableCellRenderer solRenderer = new ZebraHucreRenderer(SwingConstants.LEFT);
        DefaultTableCellRenderer sagRenderer = new ZebraHucreRenderer(SwingConstants.RIGHT);

        for (int i = 0; i < tablo.getColumnCount(); i++) {
            boolean saga = false;
            for (int idx : sagaHizaliSutunlar) {
                if (idx == i) {
                    saga = true;
                    break;
                }
            }
            tablo.getColumnModel().getColumn(i).setCellRenderer(saga ? sagRenderer : solRenderer);
        }
    }

    /** Sipariş durumlarını yumuşak dolgulu yuvarlak rozet (pill) olarak çizer. */
    public static DefaultTableCellRenderer durumRozetiRenderer() {
        return new DefaultTableCellRenderer() {
            private Color rozetDolgu = TABLO_BASLIK;
            private Color rozetYazi = METIN_BIRINCIL;
            private boolean secili = false;
            private boolean ciftSatir = false;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String durum = String.valueOf(value);
                this.secili = isSelected;
                this.ciftSatir = (row % 2 == 1);

                if (SiparisDurumu.BEKLEYEN.getGorunenAd().equals(durum)) {
                    rozetYazi = DURUM_BEKLEYEN;
                    rozetDolgu = DURUM_BEKLEYEN_DOLGU;
                } else if (SiparisDurumu.HAZIRLANIYOR.getGorunenAd().equals(durum)) {
                    rozetYazi = DURUM_HAZIRLANIYOR;
                    rozetDolgu = DURUM_HAZIRLANIYOR_DOLGU;
                } else if (SiparisDurumu.TAMAMLANDI.getGorunenAd().equals(durum)) {
                    rozetYazi = DURUM_TAMAMLANDI;
                    rozetDolgu = DURUM_TAMAMLANDI_DOLGU;
                } else {
                    rozetYazi = METIN_IKINCIL;
                    rozetDolgu = TABLO_BASLIK;
                }
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(METIN_KUCUK_KALIN);
                setForeground(rozetYazi);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return this;
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(secili ? AKTIF_SATIR : (ciftSatir ? YUZEY_ZEBRA : YUZEY));
                g2.fillRect(0, 0, getWidth(), getHeight());

                int rw = Math.min(getWidth() - 14, 108);
                int rh = 24;
                int rx = (getWidth() - rw) / 2;
                int ry = (getHeight() - rh) / 2;
                g2.setColor(rozetDolgu);
                g2.fillRoundRect(rx, ry, rw, rh, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
    }

    /** KDS sütun başlıklarının sağında gösterilen yuvarlak sayaç rozeti. */
    public static JLabel sayacRozeti(Color yaziRengi, Color arkaPlan) {
        JLabel rozet = new JLabel("0", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(arkaPlan);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        rozet.setOpaque(false);
        rozet.setFont(METIN_KUCUK_KALIN);
        rozet.setForeground(yaziRengi);
        rozet.setPreferredSize(new Dimension(30, 22));
        return rozet;
    }

    public static JPanel sayfaBasligi(String baslikMetni) {
        return sayfaBasligi(baslikMetni, null);
    }

    public static JPanel sayfaBasligi(String baslikMetni, String altBaslik) {
        JPanel panel = new JPanel(new BorderLayout(0, 3));
        panel.setBackground(ARKA_PLAN);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        JLabel baslik = new JLabel(baslikMetni);
        baslik.setFont(BASLIK_BUYUK);
        baslik.setForeground(METIN_BIRINCIL);
        panel.add(baslik, BorderLayout.NORTH);

        if (altBaslik != null && !altBaslik.isEmpty()) {
            JLabel alt = new JLabel(altBaslik);
            alt.setFont(METIN_KUCUK);
            alt.setForeground(METIN_SOLUK);
            panel.add(alt, BorderLayout.SOUTH);
        }
        return panel;
    }

    public static JLabel etiket(String metin) {
        JLabel lbl = new JLabel(metin);
        lbl.setFont(METIN_KUCUK_KALIN);
        lbl.setForeground(METIN_IKINCIL);
        return lbl;
    }

    /** Hover ve basılma efektli yuvarlak köşeli özel buton. */
    private static final class KafeButon extends JButton {
        private final Color normalArka;
        private final Color hoverArka;
        private final Color basiliArka;
        private final Color kenarlikRengi;
        private boolean uzerinde = false;
        private boolean basili = false;

        private KafeButon(String yazi, Color normalArka, Color hoverArka, Color basiliArka,
                          Color yaziRengi, Color kenarlikRengi, Font font, int dikeyDolgu, int yatayDolgu) {
            super(yazi);
            this.normalArka = normalArka;
            this.hoverArka = hoverArka;
            this.basiliArka = basiliArka;
            this.kenarlikRengi = kenarlikRengi;

            setFont(font);
            setForeground(yaziRengi);
            setContentAreaFilled(false);
            setOpaque(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(dikeyDolgu, yatayDolgu, dikeyDolgu, yatayDolgu));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    uzerinde = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    uzerinde = false;
                    basili = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        basili = true;
                        repaint();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    basili = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color dolgu = normalArka;
            if (!isEnabled()) {
                dolgu = TABLO_BASLIK;
            } else if (basili) {
                dolgu = basiliArka;
            } else if (uzerinde) {
                dolgu = hoverArka;
            }

            g2.setColor(dolgu);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, KONTROL_YARICAP, KONTROL_YARICAP);

            if (kenarlikRengi != null) {
                g2.setColor(uzerinde ? METIN_SOLUK : kenarlikRengi);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, KONTROL_YARICAP, KONTROL_YARICAP);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class ZebraHucreRenderer extends DefaultTableCellRenderer {
        private final int hizalama;

        private ZebraHucreRenderer(int hizalama) {
            this.hizalama = hizalama;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(hizalama);
            setFont(hizalama == SwingConstants.RIGHT ? METIN_KALIN : METIN_NORMAL);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            if (isSelected) {
                setBackground(AKTIF_SATIR);
                setForeground(METIN_BIRINCIL);
            } else {
                setBackground(row % 2 == 1 ? YUZEY_ZEBRA : YUZEY);
                setForeground(METIN_BIRINCIL);
            }
            return this;
        }
    }

    private static final class KafeBaslikRenderer implements javax.swing.table.TableCellRenderer {
        private final javax.swing.table.TableCellRenderer temel;
        private final int[] sagaHizaliSutunlar;

        private KafeBaslikRenderer(javax.swing.table.TableCellRenderer temel, int[] sagaHizaliSutunlar) {
            this.temel = temel;
            this.sagaHizaliSutunlar = sagaHizaliSutunlar;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = temel.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (c instanceof JLabel) {
                JLabel lbl = (JLabel) c;
                lbl.setOpaque(true);
                lbl.setBackground(TABLO_BASLIK);
                lbl.setForeground(METIN_IKINCIL);
                lbl.setFont(METIN_KUCUK_KALIN);
                boolean saga = false;
                for (int idx : sagaHizaliSutunlar) {
                    if (idx == column) {
                        saga = true;
                        break;
                    }
                }
                lbl.setHorizontalAlignment(saga ? SwingConstants.RIGHT : SwingConstants.LEFT);
                Border altCizgi = BorderFactory.createMatteBorder(0, 0, 1, 0, KENARLIK);
                Border dolgu = BorderFactory.createEmptyBorder(0, 8, 0, 8);
                lbl.setBorder(BorderFactory.createCompoundBorder(altCizgi, dolgu));
            }
            return c;
        }
    }
}
