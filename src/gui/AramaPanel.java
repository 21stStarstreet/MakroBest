package gui;

import model.Siparis;
import model.SiparisDurumu;
import servis.SiparisArama;
import servis.SiparisServisi;
import servis.SiparisSiralama;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Sipariş arama ve sıralama ekranı.
 */
public class AramaPanel extends JPanel {

    private static final String KRITER_TUMU = "Tümü";
    private static final String KRITER_SIPARIS_NO = "Sipariş No";
    private static final String KRITER_MASA_NO = "Masa No";
    private static final String KRITER_URUN_ADI = "Ürün Adı";

    private static final String DURUM_TUMU = "Tüm Durumlar";

    private static final String SIRA_VARSAYILAN = "Oluşturma sırası";
    private static final String SIRA_ZAMAN_ARTAN = "Zamana göre (Eskiden yeniye)";
    private static final String SIRA_ZAMAN_AZALAN = "Zamana göre (Yeniden eskiye)";
    private static final String SIRA_TUTAR_ARTAN = "Tutara göre (Artan)";
    private static final String SIRA_TUTAR_AZALAN = "Tutara göre (Azalan)";

    private final SiparisServisi siparisServisi;
    private final SiparisArama siparisArama;
    private final SiparisSiralama siparisSiralama;

    private final ArrayList<Siparis> aramaSonuclari = new ArrayList<>();

    private JComboBox<String> cmbKriter;
    private JTextField txtArama;
    private JComboBox<String> cmbDurum;
    private JComboBox<String> cmbSiralama;
    private JLabel lblSonucBaslik;
    private JLabel lblBilgi;

    private DefaultTableModel modelSonuclar;
    private JTable tabloSonuclar;

    public AramaPanel(SiparisServisi siparisServisi, SiparisArama siparisArama, SiparisSiralama siparisSiralama) {
        this.siparisServisi = siparisServisi;
        this.siparisArama = siparisArama;
        this.siparisSiralama = siparisSiralama;

        setLayout(new BorderLayout(0, 12));
        setBackground(Tema.ARKA_PLAN);
        setBorder(BorderFactory.createEmptyBorder(Tema.BOSLUK_24, Tema.BOSLUK_24, Tema.BOSLUK_24, Tema.BOSLUK_24));

        add(Tema.sayfaBasligi("Arama ve Sıralama"), BorderLayout.NORTH);

        JPanel icerik = new JPanel(new BorderLayout(0, 12));
        icerik.setBackground(Tema.ARKA_PLAN);
        icerik.add(filtreKartiOlustur(), BorderLayout.NORTH);
        icerik.add(sonucTabloKartiOlustur(), BorderLayout.CENTER);

        add(icerik, BorderLayout.CENTER);
        tabloyuYenile();
    }

    private JPanel filtreKartiOlustur() {
        JPanel kart = Tema.kartOlustur(12);
        kart.setLayout(new BorderLayout(0, 8));

        JLabel baslik = new JLabel("Sipariş Ara");
        baslik.setFont(Tema.BASLIK_ORTA);
        baslik.setForeground(Tema.METIN_BIRINCIL);

        JPanel satirlar = new JPanel();
        satirlar.setLayout(new BoxLayout(satirlar, BoxLayout.Y_AXIS));
        satirlar.setBackground(Tema.YUZEY);

        JPanel aramaSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 3));
        aramaSatiri.setBackground(Tema.YUZEY);

        cmbKriter = new JComboBox<>(new String[]{
            KRITER_TUMU, KRITER_SIPARIS_NO, KRITER_MASA_NO, KRITER_URUN_ADI
        });
        Tema.comboHazirla(cmbKriter);
        cmbKriter.setPreferredSize(new Dimension(116, 34));

        txtArama = Tema.metinKutusuOlustur(15);
        txtArama.addActionListener(e -> tabloyuYenile());

        cmbDurum = new JComboBox<>(new String[]{
            DURUM_TUMU,
            SiparisDurumu.BEKLEYEN.getGorunenAd(),
            SiparisDurumu.HAZIRLANIYOR.getGorunenAd(),
            SiparisDurumu.TAMAMLANDI.getGorunenAd()
        });
        Tema.comboHazirla(cmbDurum);
        cmbDurum.setPreferredSize(new Dimension(134, 34));
        cmbDurum.addActionListener(e -> tabloyuYenile());

        JButton btnAra = Tema.butonBirincil("Ara");
        btnAra.addActionListener(e -> tabloyuYenile());

        JButton btnTemizle = Tema.butonIkincil("Temizle", Tema.METIN_BIRINCIL);
        btnTemizle.addActionListener(e -> filtreleriSifirla());

        aramaSatiri.add(Tema.etiket("Kriter"));
        aramaSatiri.add(cmbKriter);
        aramaSatiri.add(Tema.etiket("Aranan"));
        aramaSatiri.add(txtArama);
        aramaSatiri.add(Tema.etiket("Durum"));
        aramaSatiri.add(cmbDurum);
        aramaSatiri.add(btnAra);
        aramaSatiri.add(btnTemizle);

        JPanel siralamaSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 3));
        siralamaSatiri.setBackground(Tema.YUZEY);

        cmbSiralama = new JComboBox<>(new String[]{
            SIRA_VARSAYILAN,
            SIRA_ZAMAN_ARTAN,
            SIRA_ZAMAN_AZALAN,
            SIRA_TUTAR_ARTAN,
            SIRA_TUTAR_AZALAN
        });
        Tema.comboHazirla(cmbSiralama);
        cmbSiralama.setPreferredSize(new Dimension(225, 34));
        cmbSiralama.addActionListener(e -> tabloyuYenile());

        siralamaSatiri.add(Tema.etiket("Sıralama"));
        siralamaSatiri.add(cmbSiralama);

        satirlar.add(aramaSatiri);
        satirlar.add(siralamaSatiri);

        lblBilgi = new JLabel();
        lblBilgi.setFont(Tema.METIN_KUCUK);
        lblBilgi.setForeground(Tema.HATA_KIRMIZI);
        lblBilgi.setVisible(false);

        kart.add(baslik, BorderLayout.NORTH);
        kart.add(satirlar, BorderLayout.CENTER);
        kart.add(lblBilgi, BorderLayout.SOUTH);
        return kart;
    }

    private JPanel sonucTabloKartiOlustur() {
        JPanel kart = Tema.kartOlustur(14);
        kart.setLayout(new BorderLayout(0, 10));

        lblSonucBaslik = new JLabel("Siparişler");
        lblSonucBaslik.setFont(Tema.BASLIK_ORTA);
        lblSonucBaslik.setForeground(Tema.METIN_BIRINCIL);

        String[] sutunlar = {"No", "Masa", "İçerik", "Tutar", "Durum", "Saat"};
        modelSonuclar = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabloSonuclar = new JTable(modelSonuclar);
        Tema.tabloHazirla(tabloSonuclar, 3);
        TableColumnModel cm = tabloSonuclar.getColumnModel();
        cm.getColumn(0).setPreferredWidth(64);
        cm.getColumn(0).setMaxWidth(80);
        cm.getColumn(1).setPreferredWidth(86);
        cm.getColumn(1).setMaxWidth(100);
        cm.getColumn(3).setPreferredWidth(104);
        cm.getColumn(3).setMaxWidth(130);
        cm.getColumn(4).setPreferredWidth(130);
        cm.getColumn(4).setMaxWidth(150);
        cm.getColumn(4).setCellRenderer(Tema.durumRozetiRenderer());
        cm.getColumn(5).setPreferredWidth(90);
        cm.getColumn(5).setMaxWidth(110);

        tabloSonuclar.getTableHeader().setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tabloSonuclar.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int sutun = tabloSonuclar.columnAtPoint(e.getPoint());
                if (sutun == 3) {
                    String mevcut = (String) cmbSiralama.getSelectedItem();
                    cmbSiralama.setSelectedItem(SIRA_TUTAR_ARTAN.equals(mevcut) ? SIRA_TUTAR_AZALAN : SIRA_TUTAR_ARTAN);
                } else if (sutun == 5) {
                    String mevcut = (String) cmbSiralama.getSelectedItem();
                    cmbSiralama.setSelectedItem(SIRA_ZAMAN_ARTAN.equals(mevcut) ? SIRA_ZAMAN_AZALAN : SIRA_ZAMAN_ARTAN);
                }
            }
        });

        JScrollPane kaydirma = new JScrollPane(tabloSonuclar);
        kaydirma.setBorder(BorderFactory.createLineBorder(Tema.KENARLIK, 1));
        kaydirma.getViewport().setBackground(Tema.YUZEY);

        kart.add(lblSonucBaslik, BorderLayout.NORTH);
        kart.add(kaydirma, BorderLayout.CENTER);
        return kart;
    }

    private void filtreleriSifirla() {
        cmbKriter.setSelectedIndex(0);
        txtArama.setText("");
        cmbDurum.setSelectedIndex(0);
        cmbSiralama.setSelectedIndex(0);
        tabloyuYenile();
    }

    public final void tabloyuYenile() {
        lblBilgi.setVisible(false);

        List<Siparis> kaynak = siparisServisi.getTumSiparisler();
        String seciliDurum = (String) cmbDurum.getSelectedItem();
        if (seciliDurum != null && !DURUM_TUMU.equals(seciliDurum)) {
            kaynak = siparisArama.durumIleAra(kaynak, SiparisDurumu.metinden(seciliDurum));
        }

        String kriter = (String) cmbKriter.getSelectedItem();
        String aranan = txtArama.getText().trim();

        aramaSonuclari.clear();

        if (aranan.isEmpty()) {
            aramaSonuclari.addAll(kaynak);
        } else if (KRITER_SIPARIS_NO.equals(kriter)) {
            try {
                int no = Integer.parseInt(aranan);
                aramaSonuclari.addAll(siparisArama.siparisNoIleAra(kaynak, no));
            } catch (NumberFormatException ex) {
                modelSonuclar.setRowCount(0);
                lblSonucBaslik.setText("Siparişler (0)");
                lblBilgi.setText("Sipariş numarası sayı olmalıdır.");
                lblBilgi.setVisible(true);
                return;
            }
        } else if (KRITER_MASA_NO.equals(kriter)) {
            try {
                int masa = Integer.parseInt(aranan);
                aramaSonuclari.addAll(siparisArama.masaNoIleAra(kaynak, masa));
            } catch (NumberFormatException ex) {
                modelSonuclar.setRowCount(0);
                lblSonucBaslik.setText("Siparişler (0)");
                lblBilgi.setText("Masa numarası sayı olmalıdır.");
                lblBilgi.setVisible(true);
                return;
            }
        } else if (KRITER_URUN_ADI.equals(kriter)) {
            aramaSonuclari.addAll(siparisArama.urunAdiIleAra(kaynak, aranan));
        } else {
            String kucuk = aranan.toLowerCase(Locale.forLanguageTag("tr"));
            for (Siparis s : kaynak) {
                if (String.valueOf(s.getSiparisNo()).contains(kucuk)
                        || ("masa " + s.getMasaNo()).contains(kucuk)
                        || String.valueOf(s.getMasaNo()).equals(kucuk)
                        || s.getIcerikMetni().toLowerCase(Locale.forLanguageTag("tr")).contains(kucuk)
                        || s.getDurum().getGorunenAd().toLowerCase(Locale.forLanguageTag("tr")).contains(kucuk)) {
                    aramaSonuclari.add(s);
                }
            }
        }

        String siralamaSecimi = (String) cmbSiralama.getSelectedItem();
        ArrayList<Siparis> siraliListe = sirala(aramaSonuclari, siralamaSecimi);
        aramaSonuclari.clear();
        aramaSonuclari.addAll(siraliListe);

        sutunBasliklariniGuncelle(siralamaSecimi);

        modelSonuclar.setRowCount(0);
        for (Siparis s : aramaSonuclari) {
            modelSonuclar.addRow(new Object[]{
                String.valueOf(s.getSiparisNo()),
                "Masa " + s.getMasaNo(),
                s.getIcerikMetni(),
                s.getTutarMetni(),
                s.getDurum().getGorunenAd(),
                s.getSaatMetni()
            });
        }

        lblSonucBaslik.setText("Siparişler (" + aramaSonuclari.size() + ")");
    }

    private void sutunBasliklariniGuncelle(String siralamaSecimi) {
        TableColumnModel cm = tabloSonuclar.getColumnModel();
        String tutarBaslik = "Tutar";
        String saatBaslik = "Saat";

        if (SIRA_TUTAR_ARTAN.equals(siralamaSecimi)) {
            tutarBaslik = "Tutar \u2191";
        } else if (SIRA_TUTAR_AZALAN.equals(siralamaSecimi)) {
            tutarBaslik = "Tutar \u2193";
        } else if (SIRA_ZAMAN_ARTAN.equals(siralamaSecimi)) {
            saatBaslik = "Saat \u2191";
        } else if (SIRA_ZAMAN_AZALAN.equals(siralamaSecimi)) {
            saatBaslik = "Saat \u2193";
        }

        cm.getColumn(3).setHeaderValue(tutarBaslik);
        cm.getColumn(5).setHeaderValue(saatBaslik);
        tabloSonuclar.getTableHeader().repaint();
    }

    private ArrayList<Siparis> sirala(ArrayList<Siparis> liste, String secim) {
        if (SIRA_ZAMAN_ARTAN.equals(secim)) {
            return siparisSiralama.zamanaGoreSirala(liste, true);
        }
        if (SIRA_ZAMAN_AZALAN.equals(secim)) {
            return siparisSiralama.zamanaGoreSirala(liste, false);
        }
        if (SIRA_TUTAR_ARTAN.equals(secim)) {
            return siparisSiralama.tutaraGoreSirala(liste, true);
        }
        if (SIRA_TUTAR_AZALAN.equals(secim)) {
            return siparisSiralama.tutaraGoreSirala(liste, false);
        }
        return new ArrayList<>(liste);
    }
}
