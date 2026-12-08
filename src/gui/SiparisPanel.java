package gui;

import model.MenuUrun;
import model.Siparis;
import model.SiparisDetay;
import model.SiparisDurumu;
import servis.MenuYonetimi;
import servis.SiparisServisi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Sipariş oluşturma (sepet ve kategori filtreli) ve 3 aşamalı takip ekranı
 * (Bekleyen / Hazırlanıyor / Tamamlandı).
 */
public class SiparisPanel extends JPanel {

    private final SiparisServisi siparisServisi;
    private final MenuYonetimi menuYonetimi;
    private final List<SiparisDetay> sepet = new ArrayList<>();

    private JLabel lblKpiBekleyen;
    private JLabel lblKpiHazirlaniyor;
    private JLabel lblKpiTamamlandi;

    private JTextField txtMasaNo;
    private JComboBox<String> cmbKategori;
    private JComboBox<MenuUrun> cmbUrunler;
    private JSpinner spnMiktar;
    private JLabel lblCanliTutar;
    private JPanel sepetAlani;
    private JLabel lblSepetOzeti;
    private JLabel lblBilgi;

    private DefaultTableModel modelBekleyen;
    private DefaultTableModel modelHazirlaniyor;
    private DefaultTableModel modelTamamlandi;

    private JTable tabloBekleyen;
    private JTable tabloHazirlaniyor;

    private JLabel rozetBekleyen;
    private JLabel rozetHazirlaniyor;
    private JLabel rozetTamamlandi;

    private Runnable siparisDegistiDinleyici;

    public SiparisPanel(SiparisServisi siparisServisi, MenuYonetimi menuYonetimi) {
        this.siparisServisi = siparisServisi;
        this.menuYonetimi = menuYonetimi;

        setLayout(new BorderLayout(0, 12));
        setBackground(Tema.ARKA_PLAN);
        setBorder(BorderFactory.createEmptyBorder(Tema.BOSLUK_24, Tema.BOSLUK_24, Tema.BOSLUK_24, Tema.BOSLUK_24));

        JPanel ustAlan = new JPanel(new BorderLayout(0, 10));
        ustAlan.setBackground(Tema.ARKA_PLAN);
        ustAlan.add(Tema.sayfaBasligi("Sipariş Paneli"), BorderLayout.NORTH);
        ustAlan.add(durumOzetSeridiOlustur(), BorderLayout.CENTER);
        ustAlan.add(yeniSiparisFormuOlustur(), BorderLayout.SOUTH);

        add(ustAlan, BorderLayout.NORTH);
        add(ucDurumPanosuOlustur(), BorderLayout.CENTER);

        urunListesiniGuncelle();
        panoyuYenile();
    }

    private JPanel durumOzetSeridiOlustur() {
        JPanel serit = new JPanel(new GridLayout(1, 3, 14, 0));
        serit.setBackground(Tema.ARKA_PLAN);

        lblKpiBekleyen = ozetSayiEtiketi();
        lblKpiHazirlaniyor = ozetSayiEtiketi();
        lblKpiTamamlandi = ozetSayiEtiketi();

        serit.add(durumOzetKarti("Bekleyen", lblKpiBekleyen, Tema.DURUM_BEKLEYEN));
        serit.add(durumOzetKarti("Hazırlanıyor", lblKpiHazirlaniyor, Tema.DURUM_HAZIRLANIYOR));
        serit.add(durumOzetKarti("Tamamlandı", lblKpiTamamlandi, Tema.DURUM_TAMAMLANDI));
        return serit;
    }

    private JLabel ozetSayiEtiketi() {
        JLabel lbl = new JLabel("0");
        lbl.setFont(Tema.KPI_RAKAM);
        lbl.setForeground(Tema.METIN_BIRINCIL);
        return lbl;
    }

    private JPanel durumOzetKarti(String baslik, JLabel lblDeger, Color vurguRengi) {
        JPanel kart = Tema.vurguKartOlustur(10, vurguRengi);
        kart.setLayout(new BorderLayout(8, 0));

        JLabel lblBaslik = new JLabel(baslik);
        lblBaslik.setFont(Tema.METIN_KALIN);
        lblBaslik.setForeground(Tema.METIN_IKINCIL);

        kart.add(lblBaslik, BorderLayout.WEST);
        kart.add(lblDeger, BorderLayout.EAST);
        return kart;
    }

    private JPanel yeniSiparisFormuOlustur() {
        JPanel kart = Tema.kartOlustur(12);
        kart.setLayout(new BorderLayout(0, 8));

        JLabel formBaslik = new JLabel("Yeni Sipariş");
        formBaslik.setFont(Tema.BASLIK_ORTA);
        formBaslik.setForeground(Tema.METIN_BIRINCIL);

        JPanel formGovde = new JPanel();
        formGovde.setLayout(new BoxLayout(formGovde, BoxLayout.Y_AXIS));
        formGovde.setBackground(Tema.YUZEY);

        JPanel alanlar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        alanlar.setBackground(Tema.YUZEY);
        alanlar.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtMasaNo = Tema.metinKutusuOlustur(4);
        txtMasaNo.setText("4");
        txtMasaNo.addActionListener(e -> siparisOlustur());

        String[] kategoriSecenekleri = new String[MenuUrun.KATEGORILER.length + 1];
        kategoriSecenekleri[0] = "Tümü";
        System.arraycopy(MenuUrun.KATEGORILER, 0, kategoriSecenekleri, 1, MenuUrun.KATEGORILER.length);
        cmbKategori = new JComboBox<>(kategoriSecenekleri);
        Tema.comboHazirla(cmbKategori);
        cmbKategori.setPreferredSize(new Dimension(110, 34));
        cmbKategori.addActionListener(e -> urunListesiniGuncelle());

        cmbUrunler = new JComboBox<>();
        Tema.comboHazirla(cmbUrunler);
        cmbUrunler.setPreferredSize(new Dimension(210, 34));
        cmbUrunler.addActionListener(e -> canliTutariGuncelle());

        spnMiktar = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        Tema.spinnerHazirla(spnMiktar);
        spnMiktar.addChangeListener(e -> canliTutariGuncelle());

        alanlar.add(Tema.etiket("Masa"));
        alanlar.add(txtMasaNo);
        alanlar.add(Tema.etiket("Kategori"));
        alanlar.add(cmbKategori);
        alanlar.add(Tema.etiket("Ürün"));
        alanlar.add(cmbUrunler);
        alanlar.add(Tema.etiket("Adet"));
        alanlar.add(spnMiktar);

        JPanel aksiyonSatiri = new JPanel(new BorderLayout(10, 0));
        aksiyonSatiri.setBackground(Tema.YUZEY);
        aksiyonSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

        sepetAlani = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        sepetAlani.setBackground(Tema.YUZEY_ZEBRA);
        sepetAlani.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.KENARLIK, 1),
                BorderFactory.createEmptyBorder(2, 8, 2, 6)
        ));
        sepetAlani.setVisible(false);

        lblSepetOzeti = new JLabel();
        lblSepetOzeti.setFont(Tema.METIN_KUCUK_KALIN);
        lblSepetOzeti.setForeground(Tema.METIN_BIRINCIL);

        JButton btnSepetTemizle = Tema.butonIkincil("Temizle", Tema.HATA_KIRMIZI);
        btnSepetTemizle.addActionListener(e -> sepetiTemizle());

        sepetAlani.add(lblSepetOzeti);
        sepetAlani.add(btnSepetTemizle);

        JPanel sagButonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sagButonlar.setBackground(Tema.YUZEY);

        lblCanliTutar = new JLabel("25.00 TL");
        lblCanliTutar.setFont(Tema.METIN_KALIN);
        lblCanliTutar.setForeground(Tema.VURGU);
        lblCanliTutar.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));

        JButton btnSepeteEkle = Tema.butonIkincil("Sepete Ekle", Tema.METIN_BIRINCIL);
        btnSepeteEkle.addActionListener(e -> sepeteEkle());

        JButton btnOlustur = Tema.butonBirincil("Sipariş Oluştur");
        btnOlustur.addActionListener(e -> siparisOlustur());

        sagButonlar.add(lblCanliTutar);
        sagButonlar.add(btnSepeteEkle);
        sagButonlar.add(btnOlustur);

        aksiyonSatiri.add(sepetAlani, BorderLayout.WEST);
        aksiyonSatiri.add(sagButonlar, BorderLayout.EAST);

        formGovde.add(alanlar);
        formGovde.add(Box.createVerticalStrut(8));
        formGovde.add(aksiyonSatiri);

        lblBilgi = new JLabel();
        lblBilgi.setFont(Tema.METIN_KUCUK);
        lblBilgi.setVisible(false);

        kart.add(formBaslik, BorderLayout.NORTH);
        kart.add(formGovde, BorderLayout.CENTER);
        kart.add(lblBilgi, BorderLayout.SOUTH);
        return kart;
    }

    private JPanel ucDurumPanosuOlustur() {
        JPanel pano = new JPanel(new GridLayout(1, 3, 14, 0));
        pano.setBackground(Tema.ARKA_PLAN);

        String[] sutunlar = {"No", "Masa", "İçerik", "Tutar"};

        modelBekleyen = saltOkunurModel(sutunlar);
        tabloBekleyen = tabloOlustur(modelBekleyen);

        modelHazirlaniyor = saltOkunurModel(sutunlar);
        tabloHazirlaniyor = tabloOlustur(modelHazirlaniyor);

        modelTamamlandi = saltOkunurModel(sutunlar);
        JTable tabloTamamlandi = tabloOlustur(modelTamamlandi);

        rozetBekleyen = Tema.sayacRozeti(Tema.DURUM_BEKLEYEN, Tema.DURUM_BEKLEYEN_DOLGU);
        rozetHazirlaniyor = Tema.sayacRozeti(Tema.DURUM_HAZIRLANIYOR, Tema.DURUM_HAZIRLANIYOR_DOLGU);
        rozetTamamlandi = Tema.sayacRozeti(Tema.DURUM_TAMAMLANDI, Tema.DURUM_TAMAMLANDI_DOLGU);

        JButton btnMutfaAl = Tema.butonBirincil("Mutfağa Al");
        btnMutfaAl.addActionListener(e -> siradakiSiparisiMutfagaAl());

        JButton btnMiktar = Tema.butonIkincil("Miktar Güncelle", Tema.METIN_BIRINCIL);
        btnMiktar.addActionListener(e -> bekleyenMiktarGuncelle());

        JButton btnSil = Tema.butonIkincil("Seçiliyi Sil", Tema.HATA_KIRMIZI);
        btnSil.addActionListener(e -> bekleyenSiparisiSil());

        JPanel bekleyenAlt = new JPanel(new BorderLayout(0, 8));
        bekleyenAlt.setBackground(Tema.YUZEY);
        bekleyenAlt.add(btnMutfaAl, BorderLayout.NORTH);

        JPanel bekleyenIkincil = new JPanel(new GridLayout(1, 2, 8, 0));
        bekleyenIkincil.setBackground(Tema.YUZEY);
        bekleyenIkincil.add(btnMiktar);
        bekleyenIkincil.add(btnSil);
        bekleyenAlt.add(bekleyenIkincil, BorderLayout.CENTER);

        JButton btnTamamla = Tema.butonBirincil("Tamamlandı");
        btnTamamla.addActionListener(e -> siparisiTamamla());

        JPanel hazirAlt = new JPanel(new BorderLayout());
        hazirAlt.setBackground(Tema.YUZEY);
        hazirAlt.add(btnTamamla, BorderLayout.CENTER);

        pano.add(durumKartiOlustur(
                SiparisDurumu.BEKLEYEN.getGorunenAd(),
                Tema.DURUM_BEKLEYEN,
                rozetBekleyen,
                tabloBekleyen,
                bekleyenAlt
        ));
        pano.add(durumKartiOlustur(
                SiparisDurumu.HAZIRLANIYOR.getGorunenAd(),
                Tema.DURUM_HAZIRLANIYOR,
                rozetHazirlaniyor,
                tabloHazirlaniyor,
                hazirAlt
        ));
        pano.add(durumKartiOlustur(
                SiparisDurumu.TAMAMLANDI.getGorunenAd(),
                Tema.DURUM_TAMAMLANDI,
                rozetTamamlandi,
                tabloTamamlandi,
                null
        ));

        return pano;
    }

    private JTable tabloOlustur(DefaultTableModel model) {
        JTable tablo = new JTable(model) {
            @Override
            public String getToolTipText(MouseEvent e) {
                int satir = rowAtPoint(e.getPoint());
                int sutun = columnAtPoint(e.getPoint());
                if (satir >= 0 && sutun == 2) {
                    return String.valueOf(getValueAt(satir, sutun));
                }
                return super.getToolTipText(e);
            }
        };
        Tema.tabloHazirla(tablo, 3);
        sutunGenislikleriniAyarla(tablo);
        return tablo;
    }

    private void sutunGenislikleriniAyarla(JTable tablo) {
        TableColumnModel cm = tablo.getColumnModel();
        cm.getColumn(0).setPreferredWidth(52);
        cm.getColumn(0).setMinWidth(48);
        cm.getColumn(0).setMaxWidth(56);
        cm.getColumn(1).setPreferredWidth(64);
        cm.getColumn(1).setMinWidth(58);
        cm.getColumn(1).setMaxWidth(68);
        cm.getColumn(3).setPreferredWidth(76);
        cm.getColumn(3).setMinWidth(70);
        cm.getColumn(3).setMaxWidth(84);
    }

    private JPanel durumKartiOlustur(String baslik, Color durumRengi, JLabel sayacRozeti,
                                     JTable tablo, JPanel altAlan) {
        JPanel kart = Tema.vurguKartOlustur(12, durumRengi);
        kart.setLayout(new BorderLayout(0, 10));

        JPanel ust = new JPanel(new BorderLayout());
        ust.setBackground(Tema.YUZEY);

        JPanel solBaslik = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        solBaslik.setBackground(Tema.YUZEY);

        JPanel nokta = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(durumRengi);
                g2.fillOval(0, 0, 10, 10);
                g2.dispose();
            }
        };
        nokta.setBackground(Tema.YUZEY);
        nokta.setPreferredSize(new Dimension(10, 10));

        JLabel lblBaslik = new JLabel(baslik);
        lblBaslik.setFont(Tema.BASLIK_ORTA);
        lblBaslik.setForeground(Tema.METIN_BIRINCIL);

        solBaslik.add(nokta);
        solBaslik.add(lblBaslik);

        ust.add(solBaslik, BorderLayout.WEST);
        ust.add(sayacRozeti, BorderLayout.EAST);

        JScrollPane kaydirma = new JScrollPane(tablo);
        kaydirma.setBorder(BorderFactory.createLineBorder(Tema.KENARLIK, 1));
        kaydirma.getViewport().setBackground(Tema.YUZEY);

        kart.add(ust, BorderLayout.NORTH);
        kart.add(kaydirma, BorderLayout.CENTER);

        if (altAlan != null) {
            kart.add(altAlan, BorderLayout.SOUTH);
        }
        return kart;
    }

    private DefaultTableModel saltOkunurModel(String[] sutunlar) {
        return new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public void setSiparisDegistiDinleyici(Runnable dinleyici) {
        this.siparisDegistiDinleyici = dinleyici;
    }

    private void siparisDegisiminiBildir() {
        panoyuYenile();
        if (siparisDegistiDinleyici != null) {
            siparisDegistiDinleyici.run();
        }
    }

    private void bilgiGoster(Color renk, String mesaj) {
        lblBilgi.setForeground(renk);
        lblBilgi.setText(mesaj);
        lblBilgi.setVisible(true);
    }

    public final void urunListesiniGuncelle() {
        String seciliKategori = cmbKategori != null ? (String) cmbKategori.getSelectedItem() : "Tümü";
        cmbUrunler.removeAllItems();
        for (MenuUrun urun : menuYonetimi.kategoriyeGoreGetir(seciliKategori)) {
            cmbUrunler.addItem(urun);
        }
        canliTutariGuncelle();
    }

    private void canliTutariGuncelle() {
        double tutar = 0.0;
        if (!sepet.isEmpty()) {
            for (SiparisDetay d : sepet) {
                tutar += d.getAraToplam();
            }
        } else {
            MenuUrun secilen = (MenuUrun) cmbUrunler.getSelectedItem();
            int miktar = (Integer) spnMiktar.getValue();
            if (secilen != null) {
                tutar = secilen.getFiyat() * miktar;
            }
        }
        lblCanliTutar.setText(String.format("%.2f TL", tutar).replace(",", "."));
    }

    private void sepetGorunumunuGuncelle() {
        if (sepet.isEmpty()) {
            sepetAlani.setVisible(false);
        } else {
            StringBuilder sb = new StringBuilder("Sepet (" + sepet.size() + "): ");
            for (int i = 0; i < sepet.size(); i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(sepet.get(i).toString());
            }
            lblSepetOzeti.setText(sb.toString());
            sepetAlani.setVisible(true);
        }
        canliTutariGuncelle();
        revalidate();
        repaint();
    }

    private void sepeteEkle() {
        MenuUrun secilen = (MenuUrun) cmbUrunler.getSelectedItem();
        if (secilen == null) {
            bilgiGoster(Tema.HATA_KIRMIZI, "Seçili kategoride ürün bulunamadı.");
            return;
        }
        int miktar = (Integer) spnMiktar.getValue();

        // Aynı ürün ve fiyat zaten sepetteyse miktarını artır
        boolean birlestirildi = false;
        for (SiparisDetay d : sepet) {
            if (d.getUrunAdi().equalsIgnoreCase(secilen.getAd())
                    && Math.abs(d.getBirimFiyatAninda() - secilen.getFiyat()) < 0.001) {
                d.setAdet(d.getAdet() + miktar);
                birlestirildi = true;
                break;
            }
        }
        if (!birlestirildi) {
            sepet.add(new SiparisDetay(secilen.getAd(), miktar, secilen.getFiyat()));
        }

        spnMiktar.setValue(1);
        bilgiGoster(Tema.DURUM_TAMAMLANDI, secilen.getAd() + " sepete eklendi.");
        sepetGorunumunuGuncelle();
    }

    private void sepetiTemizle() {
        sepet.clear();
        lblBilgi.setVisible(false);
        sepetGorunumunuGuncelle();
    }

    public final void panoyuYenile() {
        List<Siparis> bekleyen = siparisServisi.getBekleyenler();
        List<Siparis> hazirlaniyor = siparisServisi.getHazirlaniyorlar();
        List<Siparis> tamamlandi = siparisServisi.getTamamlananlar();

        modelDoldur(modelBekleyen, bekleyen);
        modelDoldur(modelHazirlaniyor, hazirlaniyor);
        modelDoldur(modelTamamlandi, tamamlandi);

        rozetBekleyen.setText(String.valueOf(bekleyen.size()));
        rozetHazirlaniyor.setText(String.valueOf(hazirlaniyor.size()));
        rozetTamamlandi.setText(String.valueOf(tamamlandi.size()));

        lblKpiBekleyen.setText(String.valueOf(bekleyen.size()));
        lblKpiHazirlaniyor.setText(String.valueOf(hazirlaniyor.size()));
        lblKpiTamamlandi.setText(String.valueOf(tamamlandi.size()));
    }

    private void modelDoldur(DefaultTableModel model, List<Siparis> siparisler) {
        model.setRowCount(0);
        for (Siparis s : siparisler) {
            model.addRow(new Object[]{
                String.valueOf(s.getSiparisNo()),
                "Masa " + s.getMasaNo(),
                s.getIcerikMetni(),
                s.getTutarMetni()
            });
        }
    }

    private void siparisOlustur() {
        String masaStr = txtMasaNo.getText().trim();
        if (masaStr.isEmpty()) {
            bilgiGoster(Tema.HATA_KIRMIZI, "Masa numarası boş bırakılamaz.");
            return;
        }
        int masaNo;
        try {
            masaNo = Integer.parseInt(masaStr);
            if (masaNo <= 0) {
                bilgiGoster(Tema.HATA_KIRMIZI, "Masa numarası pozitif bir sayı olmalıdır.");
                return;
            }
        } catch (NumberFormatException ex) {
            bilgiGoster(Tema.HATA_KIRMIZI, "Geçerli bir masa numarası girin.");
            return;
        }

        Siparis yeni;
        if (!sepet.isEmpty()) {
            yeni = siparisServisi.siparisOlustur(masaNo, sepet);
            sepet.clear();
            sepetGorunumunuGuncelle();
        } else {
            MenuUrun secilen = (MenuUrun) cmbUrunler.getSelectedItem();
            if (secilen == null) {
                bilgiGoster(Tema.HATA_KIRMIZI, "Sipariş için ürün seçin.");
                return;
            }
            int miktar = (Integer) spnMiktar.getValue();
            yeni = siparisServisi.siparisOlustur(masaNo, secilen, miktar);
        }

        bilgiGoster(Tema.DURUM_TAMAMLANDI, "Sipariş #" + yeni.getSiparisNo() + " oluşturuldu.");
        siparisDegisiminiBildir();
    }

    private void siradakiSiparisiMutfagaAl() {
        Siparis ilk = siparisServisi.siradakiSiparisiMutfagaAl();
        if (ilk == null) {
            bilgiGoster(Tema.METIN_SOLUK, "Bekleyen sipariş yok.");
            return;
        }
        bilgiGoster(Tema.DURUM_HAZIRLANIYOR, "Sipariş #" + ilk.getSiparisNo() + " mutfağa alındı.");
        siparisDegisiminiBildir();
    }

    private void bekleyenMiktarGuncelle() {
        int secili = tabloBekleyen.getSelectedRow();
        if (secili == -1) {
            bilgiGoster(Tema.METIN_SOLUK, "Miktarı değiştirmek için Bekleyen listesinden sipariş seçin.");
            return;
        }
        int siparisNo = Integer.parseInt(String.valueOf(modelBekleyen.getValueAt(secili, 0)));
        Siparis siparis = siparisServisi.siparisNoIleBul(siparisNo);
        if (siparis == null || siparis.getDetaylar().isEmpty()) {
            return;
        }

        List<SiparisDetay> detaylar = siparis.getDetaylar();
        JComboBox<String> cmbKalem = null;
        if (detaylar.size() > 1) {
            String[] kalemAdlari = new String[detaylar.size()];
            for (int i = 0; i < detaylar.size(); i++) {
                kalemAdlari[i] = detaylar.get(i).getUrunAdi() + " (" + detaylar.get(i).getAdet() + "x)";
            }
            cmbKalem = new JComboBox<>(kalemAdlari);
            Tema.comboHazirla(cmbKalem);
        }

        JSpinner spnYeni = new JSpinner(new SpinnerNumberModel(detaylar.get(0).getAdet(), 1, 50, 1));
        Tema.spinnerHazirla(spnYeni);

        JPanel icerik = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        if (cmbKalem != null) {
            final JComboBox<String> secici = cmbKalem;
            secici.addActionListener(e -> spnYeni.setValue(detaylar.get(secici.getSelectedIndex()).getAdet()));
            icerik.add(new JLabel("#" + siparisNo + " ürün:"));
            icerik.add(cmbKalem);
        } else {
            icerik.add(new JLabel("#" + siparisNo + " (" + detaylar.get(0).getUrunAdi() + ") yeni adet:"));
        }
        icerik.add(spnYeni);

        int sonuc = JOptionPane.showConfirmDialog(
                this,
                icerik,
                "Miktar Güncelle",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (sonuc != JOptionPane.OK_OPTION) {
            return;
        }

        int kalemIndex = cmbKalem != null ? cmbKalem.getSelectedIndex() : 0;
        int yeniAdet = (Integer) spnYeni.getValue();
        siparisServisi.bekleyenMiktarGuncelle(siparisNo, kalemIndex, yeniAdet);

        bilgiGoster(Tema.DURUM_TAMAMLANDI, "Sipariş #" + siparisNo + " güncellendi.");
        siparisDegisiminiBildir();
    }

    private void bekleyenSiparisiSil() {
        int secili = tabloBekleyen.getSelectedRow();
        if (secili == -1) {
            bilgiGoster(Tema.METIN_SOLUK, "Silmek için Bekleyen listesinden sipariş seçin.");
            return;
        }
        int siparisNo = Integer.parseInt(String.valueOf(modelBekleyen.getValueAt(secili, 0)));
        siparisServisi.bekleyenSiparisiSil(siparisNo);

        bilgiGoster(Tema.HATA_KIRMIZI, "Sipariş #" + siparisNo + " silindi.");
        siparisDegisiminiBildir();
    }

    private void siparisiTamamla() {
        int secili = tabloHazirlaniyor.getSelectedRow();
        if (secili == -1) {
            bilgiGoster(Tema.METIN_SOLUK, "Tamamlamak için Hazırlanıyor listesinden sipariş seçin.");
            return;
        }
        int siparisNo = Integer.parseInt(String.valueOf(modelHazirlaniyor.getValueAt(secili, 0)));
        siparisServisi.siparisiTamamla(siparisNo);

        bilgiGoster(Tema.DURUM_TAMAMLANDI, "Sipariş #" + siparisNo + " tamamlandı.");
        siparisDegisiminiBildir();
    }
}
