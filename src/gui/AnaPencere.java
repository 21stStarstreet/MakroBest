package gui;

import model.MenuUrun;
import model.Siparis;
import servis.DosyaYonetimi;
import servis.MenuYonetimi;
import servis.SiparisArama;
import servis.SiparisServisi;
import servis.SiparisSiralama;
import veriYapilari.BagliListe;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Uygulamanın ana penceresi, başlangıç noktası ve tüm modüllerin entegrasyon merkezi.
 * Açılışta {@code .kafe} dosyasını okur; koyu espresso yan menü üzerinden ekranlar arası geçiş sağlar.
 */
public class AnaPencere extends JFrame {

    public static final String KART_SIPARIS = "SIPARIS";
    public static final String KART_MENU = "MENU";
    public static final String KART_ARAMA = "ARAMA";

    private static final DateTimeFormatter SAAT_FORMATI = DateTimeFormatter.ofPattern("HH:mm");

    private final CardLayout kartDuzeni = new CardLayout();
    private final JPanel icerikAlani = new JPanel(kartDuzeni);

    private KenarButonu btnSiparis;
    private KenarButonu btnMenu;
    private KenarButonu btnArama;

    private final SiparisServisi siparisServisi;
    private final MenuYonetimi menuYonetimi;
    private final String veriDosyasiAdi;
    private Timer saatZamanlayici;

    public AnaPencere() {
        this("veriler.kafe");
    }

    public AnaPencere(String veriDosyasiYolu) {
        Tema.gorunumAyarla();
        this.veriDosyasiAdi = Paths.get(veriDosyasiYolu).getFileName().toString();

        DosyaYonetimi dosyaYonetimi = new DosyaYonetimi(veriDosyasiYolu);
        BagliListe<MenuUrun> menuBagliListe = new BagliListe<>();
        List<Siparis> baslangicSiparisleri = new ArrayList<>();

        try {
            dosyaYonetimi.yukle(menuBagliListe, baslangicSiparisleri);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Veri dosyası okunurken hata oluştu: " + ex.getMessage(),
                    "Dosya Hatası",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        // Her değişiklik sonrası bellekteki tüm veriyi .kafe dosyasına yeniden yazar
        final SiparisServisi[] servisTutucu = new SiparisServisi[1];
        Runnable kaydetTetikleyici = () -> {
            try {
                List<Siparis> guncelSiparisler = servisTutucu[0] != null
                        ? servisTutucu[0].getTumSiparisler()
                        : baslangicSiparisleri;
                dosyaYonetimi.kaydet(menuBagliListe, guncelSiparisler);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Veri dosyasına kaydedilirken hata oluştu: " + ex.getMessage(),
                        "Kayıt Hatası",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        };

        this.menuYonetimi = new MenuYonetimi(menuBagliListe, kaydetTetikleyici);
        this.siparisServisi = new SiparisServisi(baslangicSiparisleri, kaydetTetikleyici);
        servisTutucu[0] = this.siparisServisi;

        SiparisArama siparisArama = new SiparisArama();
        SiparisSiralama siparisSiralama = new SiparisSiralama();

        setTitle("Makro Kafe - The Best");
        setIconImage(KafeIkonlari.uygulamaIkonu());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 760);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(kenarCubuguOlustur(), BorderLayout.WEST);

        SiparisPanel siparisPanel = new SiparisPanel(siparisServisi, menuYonetimi);
        MenuPanel menuPanel = new MenuPanel(menuYonetimi, siparisServisi::getTumSiparisler);
        AramaPanel aramaPanel = new AramaPanel(siparisServisi, siparisArama, siparisSiralama);

        menuPanel.setMenuDegistiDinleyici(siparisPanel::urunListesiniGuncelle);
        siparisPanel.setSiparisDegistiDinleyici(aramaPanel::tabloyuYenile);

        icerikAlani.setBackground(Tema.ARKA_PLAN);
        icerikAlani.add(siparisPanel, KART_SIPARIS);
        icerikAlani.add(menuPanel, KART_MENU);
        icerikAlani.add(aramaPanel, KART_ARAMA);
        add(icerikAlani, BorderLayout.CENTER);

        ekranDegistir(KART_SIPARIS, btnSiparis);
    }

    public SiparisServisi getSiparisServisi() {
        return siparisServisi;
    }

    public MenuYonetimi getMenuYonetimi() {
        return menuYonetimi;
    }

    public void ekranaGit(String kartAdi) {
        if (KART_MENU.equals(kartAdi)) {
            ekranDegistir(KART_MENU, btnMenu);
        } else if (KART_ARAMA.equals(kartAdi)) {
            ekranDegistir(KART_ARAMA, btnArama);
        } else {
            ekranDegistir(KART_SIPARIS, btnSiparis);
        }
    }

    @Override
    public void dispose() {
        if (saatZamanlayici != null) {
            saatZamanlayici.stop();
        }
        super.dispose();
    }

    private JPanel kenarCubuguOlustur() {
        JPanel kenar = new JPanel(new BorderLayout());
        kenar.setPreferredSize(new Dimension(236, 0));
        kenar.setBackground(Tema.KENAR_CUBUGU);
        Border sagCizgi = BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.KENAR_AYIRICI);
        Border icBosluk = BorderFactory.createEmptyBorder(24, 16, 18, 16);
        kenar.setBorder(BorderFactory.createCompoundBorder(sagCizgi, icBosluk));

        // Üst Marka Alanı
        JPanel markaKutusu = new JPanel(new BorderLayout(0, 14));
        markaKutusu.setBackground(Tema.KENAR_CUBUGU);

        JPanel markaSatir = new JPanel(new BorderLayout(10, 0));
        markaSatir.setBackground(Tema.KENAR_CUBUGU);

        JLabel lblLogo = new JLabel(KafeIkonlari.makroKafeLogosu(46));
        lblLogo.setVerticalAlignment(SwingConstants.CENTER);

        JPanel markaMetin = new JPanel(new GridBagLayout());
        markaMetin.setBackground(Tema.KENAR_CUBUGU);

        JPanel metinIc = new JPanel();
        metinIc.setLayout(new BoxLayout(metinIc, BoxLayout.Y_AXIS));
        metinIc.setBackground(Tema.KENAR_CUBUGU);

        JLabel lblAd = new JLabel("Makro Kafe");
        lblAd.setFont(Tema.BASLIK_MARKA);
        lblAd.setForeground(Tema.KENAR_METIN);
        lblAd.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblAlt = new JLabel("The Best");
        lblAlt.setFont(Tema.METIN_KUCUK_KALIN);
        lblAlt.setForeground(Tema.CREMA_VURGU);
        lblAlt.setAlignmentX(Component.LEFT_ALIGNMENT);

        metinIc.add(lblAd);
        metinIc.add(Box.createVerticalStrut(2));
        metinIc.add(lblAlt);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.weightx = 1.0;
        markaMetin.add(metinIc, gbc);

        markaSatir.add(lblLogo, BorderLayout.WEST);
        markaSatir.add(markaMetin, BorderLayout.CENTER);

        JSeparator ayirici = new JSeparator();
        ayirici.setForeground(Tema.KENAR_AYIRICI);
        ayirici.setBackground(Tema.KENAR_AYIRICI);

        markaKutusu.add(markaSatir, BorderLayout.CENTER);
        markaKutusu.add(ayirici, BorderLayout.SOUTH);
        markaKutusu.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));

        // Orta Menü Öğeleri
        JPanel menuListesi = new JPanel();
        menuListesi.setLayout(new BoxLayout(menuListesi, BoxLayout.Y_AXIS));
        menuListesi.setBackground(Tema.KENAR_CUBUGU);

        btnSiparis = new KenarButonu(
                "Sipariş Paneli",
                KafeIkonlari.siparisIkonu(16, Tema.KENAR_IKINCIL),
                KafeIkonlari.siparisIkonu(16, Tema.CREMA_VURGU),
                KART_SIPARIS
        );
        btnMenu = new KenarButonu(
                "Menü Yönetimi",
                KafeIkonlari.menuIkonu(16, Tema.KENAR_IKINCIL),
                KafeIkonlari.menuIkonu(16, Tema.CREMA_VURGU),
                KART_MENU
        );
        btnArama = new KenarButonu(
                "Arama ve Sıralama",
                KafeIkonlari.aramaIkonu(16, Tema.KENAR_IKINCIL),
                KafeIkonlari.aramaIkonu(16, Tema.CREMA_VURGU),
                KART_ARAMA
        );

        menuListesi.add(btnSiparis);
        menuListesi.add(Box.createVerticalStrut(6));
        menuListesi.add(btnMenu);
        menuListesi.add(Box.createVerticalStrut(6));
        menuListesi.add(btnArama);

        // Alt Durum & Saat Çubuğu
        JPanel altBilgi = altBilgiOlustur();

        kenar.add(markaKutusu, BorderLayout.NORTH);
        kenar.add(menuListesi, BorderLayout.CENTER);
        kenar.add(altBilgi, BorderLayout.SOUTH);
        return kenar;
    }

    private JPanel altBilgiOlustur() {
        JPanel alt = new JPanel(new BorderLayout(0, 10));
        alt.setBackground(Tema.KENAR_CUBUGU);

        JSeparator ayirici = new JSeparator();
        ayirici.setForeground(Tema.KENAR_AYIRICI);
        ayirici.setBackground(Tema.KENAR_AYIRICI);

        JPanel satir = new JPanel(new BorderLayout(8, 4));
        satir.setBackground(Tema.KENAR_CUBUGU);
        satir.setBorder(BorderFactory.createEmptyBorder(4, 6, 0, 6));

        JPanel dosyaDurum = new JPanel(new BorderLayout(6, 0));
        dosyaDurum.setBackground(Tema.KENAR_CUBUGU);

        JPanel yesilNokta = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x4A, 0xDE, 0x80));
                g2.fillOval(0, 4, 8, 8);
                g2.dispose();
            }
        };
        yesilNokta.setBackground(Tema.KENAR_CUBUGU);
        yesilNokta.setPreferredSize(new Dimension(8, 16));

        JLabel lblDosya = new JLabel(veriDosyasiAdi);
        lblDosya.setFont(Tema.METIN_KUCUK);
        lblDosya.setForeground(Tema.KENAR_IKINCIL);

        dosyaDurum.add(yesilNokta, BorderLayout.WEST);
        dosyaDurum.add(lblDosya, BorderLayout.CENTER);

        JLabel lblSaat = new JLabel(LocalTime.now().format(SAAT_FORMATI));
        lblSaat.setFont(Tema.METIN_KUCUK_KALIN);
        lblSaat.setForeground(Tema.CREMA_VURGU);

        saatZamanlayici = new Timer(15000, e -> lblSaat.setText(LocalTime.now().format(SAAT_FORMATI)));
        saatZamanlayici.start();

        satir.add(dosyaDurum, BorderLayout.CENTER);
        satir.add(lblSaat, BorderLayout.EAST);

        alt.add(ayirici, BorderLayout.NORTH);
        alt.add(satir, BorderLayout.CENTER);
        return alt;
    }

    private void ekranDegistir(String kartAdi, KenarButonu aktifButon) {
        kartDuzeni.show(icerikAlani, kartAdi);

        KenarButonu[] butonlar = {btnSiparis, btnMenu, btnArama};
        for (KenarButonu b : butonlar) {
            b.setSecili(b == aktifButon);
        }
    }

    /** Koyu espresso kenar çubuğu için özel boyanmış ikonlu navigasyon butonu. */
    private final class KenarButonu extends JButton {
        private final Icon pasifIkon;
        private final Icon aktifIkon;
        private boolean secili = false;
        private boolean uzerinde = false;

        private KenarButonu(String yazi, Icon pasifIkon, Icon aktifIkon, String kartAdi) {
            super(yazi);
            this.pasifIkon = pasifIkon;
            this.aktifIkon = aktifIkon;

            setFont(Tema.METIN_NORMAL);
            setIcon(pasifIkon);
            setIconTextGap(12);
            setHorizontalAlignment(SwingConstants.LEFT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(204, 42));
            setContentAreaFilled(false);
            setOpaque(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 12));

            addActionListener(e -> ekranDegistir(kartAdi, this));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    uzerinde = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    uzerinde = false;
                    repaint();
                }
            });
        }

        private void setSecili(boolean secili) {
            this.secili = secili;
            setIcon(secili ? aktifIkon : pasifIkon);
            setForeground(secili ? Tema.KENAR_METIN : Tema.KENAR_IKINCIL);
            setFont(secili ? Tema.METIN_KALIN : Tema.METIN_NORMAL);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (secili) {
                g2.setColor(Tema.KENAR_AKTIF);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Tema.CREMA_VURGU);
                g2.fillRoundRect(0, 8, 3, getHeight() - 16, 2, 2);
            } else if (uzerinde) {
                g2.setColor(Tema.KENAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        Tema.gorunumAyarla();
        SwingUtilities.invokeLater(() -> {
            AnaPencere pencere = new AnaPencere();
            pencere.setVisible(true);
        });
    }
}
