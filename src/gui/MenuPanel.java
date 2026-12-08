package gui;

import model.MenuUrun;
import model.Siparis;
import servis.MenuYonetimi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.util.List;
import java.util.function.Supplier;

/**
 * Kafe menü ürünlerini listeleme, ekleme, kategori/fiyat güncelleme ve silme ekranı.
 */
public class MenuPanel extends JPanel {

    private final MenuYonetimi menuYonetimi;
    private final Supplier<List<Siparis>> siparisSaglayici;

    private JTextField txtUrunAdi;
    private JComboBox<String> cmbKategori;
    private JTextField txtFiyat;
    private JLabel lblTabloBaslik;
    private JLabel lblBilgi;

    private DefaultTableModel modelMenu;
    private JTable tabloMenu;
    private Runnable menuDegistiDinleyici;

    public MenuPanel(MenuYonetimi menuYonetimi, Supplier<List<Siparis>> siparisSaglayici) {
        this.menuYonetimi = menuYonetimi;
        this.siparisSaglayici = siparisSaglayici;

        setLayout(new BorderLayout(0, 12));
        setBackground(Tema.ARKA_PLAN);
        setBorder(BorderFactory.createEmptyBorder(Tema.BOSLUK_24, Tema.BOSLUK_24, Tema.BOSLUK_24, Tema.BOSLUK_24));

        add(Tema.sayfaBasligi("Menü Yönetimi"), BorderLayout.NORTH);

        JPanel icerik = new JPanel(new BorderLayout(0, 12));
        icerik.setBackground(Tema.ARKA_PLAN);
        icerik.add(formKartiOlustur(), BorderLayout.NORTH);
        icerik.add(tabloKartiOlustur(), BorderLayout.CENTER);

        add(icerik, BorderLayout.CENTER);
        tabloyuYenile();
    }

    private JPanel formKartiOlustur() {
        JPanel kart = Tema.kartOlustur(12);
        kart.setLayout(new BorderLayout(0, 8));

        JLabel baslik = new JLabel("Ürün Ekle / Düzenle");
        baslik.setFont(Tema.BASLIK_ORTA);
        baslik.setForeground(Tema.METIN_BIRINCIL);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        form.setBackground(Tema.YUZEY);

        txtUrunAdi = Tema.metinKutusuOlustur(14);
        txtUrunAdi.addActionListener(e -> urunEkle());

        cmbKategori = new JComboBox<>(MenuUrun.KATEGORILER);
        Tema.comboHazirla(cmbKategori);
        cmbKategori.setPreferredSize(new Dimension(112, 34));

        txtFiyat = Tema.metinKutusuOlustur(6);
        txtFiyat.addActionListener(e -> urunEkle());

        JButton btnEkle = Tema.butonBirincil("Ürün Ekle");
        btnEkle.addActionListener(e -> urunEkle());

        JButton btnGuncelle = Tema.butonIkincil("Güncelle", Tema.METIN_BIRINCIL);
        btnGuncelle.addActionListener(e -> urunGuncelle());

        JButton btnSil = Tema.butonIkincil("Ürünü Sil", Tema.HATA_KIRMIZI);
        btnSil.addActionListener(e -> urunSil());

        form.add(Tema.etiket("Ürün adı"));
        form.add(txtUrunAdi);
        form.add(Tema.etiket("Kategori"));
        form.add(cmbKategori);
        form.add(Tema.etiket("Fiyat (TL)"));
        form.add(txtFiyat);
        form.add(btnEkle);
        form.add(btnGuncelle);
        form.add(btnSil);

        lblBilgi = new JLabel("Düzenlemek veya silmek için tablodan bir ürün seçin.");
        lblBilgi.setFont(Tema.METIN_KUCUK);
        lblBilgi.setForeground(Tema.METIN_SOLUK);

        kart.add(baslik, BorderLayout.NORTH);
        kart.add(form, BorderLayout.CENTER);
        kart.add(lblBilgi, BorderLayout.SOUTH);
        return kart;
    }

    private JPanel tabloKartiOlustur() {
        JPanel kart = Tema.kartOlustur(14);
        kart.setLayout(new BorderLayout(0, 10));

        lblTabloBaslik = new JLabel("Menüdeki Ürünler");
        lblTabloBaslik.setFont(Tema.BASLIK_ORTA);
        lblTabloBaslik.setForeground(Tema.METIN_BIRINCIL);

        String[] sutunlar = {"ID", "Ürün Adı", "Kategori", "Fiyat"};
        modelMenu = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabloMenu = new JTable(modelMenu);
        Tema.tabloHazirla(tabloMenu, 3);
        TableColumnModel cm = tabloMenu.getColumnModel();
        cm.getColumn(0).setPreferredWidth(56);
        cm.getColumn(0).setMaxWidth(72);
        cm.getColumn(2).setPreferredWidth(120);
        cm.getColumn(2).setMaxWidth(150);
        cm.getColumn(3).setPreferredWidth(115);
        cm.getColumn(3).setMaxWidth(145);

        tabloMenu.getSelectionModel().addListSelectionListener(e -> {
            int secili = tabloMenu.getSelectedRow();
            if (!e.getValueIsAdjusting() && secili != -1) {
                txtUrunAdi.setText(String.valueOf(modelMenu.getValueAt(secili, 1)));
                cmbKategori.setSelectedItem(String.valueOf(modelMenu.getValueAt(secili, 2)));
                String fiyatStr = String.valueOf(modelMenu.getValueAt(secili, 3)).replace(" TL", "");
                txtFiyat.setText(fiyatStr);
            }
        });

        JScrollPane kaydirma = new JScrollPane(tabloMenu);
        kaydirma.setBorder(BorderFactory.createLineBorder(Tema.KENARLIK, 1));
        kaydirma.getViewport().setBackground(Tema.YUZEY);

        kart.add(lblTabloBaslik, BorderLayout.NORTH);
        kart.add(kaydirma, BorderLayout.CENTER);
        return kart;
    }

    public void setMenuDegistiDinleyici(Runnable dinleyici) {
        this.menuDegistiDinleyici = dinleyici;
    }

    private void degisikligiBildir() {
        if (menuDegistiDinleyici != null) {
            menuDegistiDinleyici.run();
        }
    }

    public final void tabloyuYenile() {
        modelMenu.setRowCount(0);
        List<MenuUrun> urunler = menuYonetimi.tumUrunler();
        for (MenuUrun u : urunler) {
            modelMenu.addRow(new Object[]{
                String.valueOf(u.getId()),
                u.getAd(),
                u.getKategori(),
                String.format("%.2f TL", u.getFiyat()).replace(",", ".")
            });
        }
        lblTabloBaslik.setText("Menüdeki Ürünler (" + urunler.size() + ")");
    }

    private void urunEkle() {
        String ad = txtUrunAdi.getText().trim();
        String kategori = (String) cmbKategori.getSelectedItem();
        String fiyatStr = txtFiyat.getText().trim().replace(",", ".");
        if (ad.isEmpty() || fiyatStr.isEmpty()) {
            lblBilgi.setForeground(Tema.HATA_KIRMIZI);
            lblBilgi.setText("Ürün adı ve fiyat boş bırakılamaz.");
            return;
        }
        try {
            double fiyat = Double.parseDouble(fiyatStr);
            MenuUrun eklenen = menuYonetimi.urunEkle(ad, kategori, fiyat);
            tabloyuYenile();
            txtUrunAdi.setText("");
            txtFiyat.setText("");
            lblBilgi.setForeground(Tema.DURUM_TAMAMLANDI);
            lblBilgi.setText(eklenen.getAd() + " menüye eklendi.");
            degisikligiBildir();
        } catch (NumberFormatException ex) {
            lblBilgi.setForeground(Tema.HATA_KIRMIZI);
            lblBilgi.setText("Geçerli bir fiyat girin.");
        } catch (IllegalArgumentException ex) {
            lblBilgi.setForeground(Tema.HATA_KIRMIZI);
            lblBilgi.setText(ex.getMessage());
        }
    }

    private void urunGuncelle() {
        int secili = tabloMenu.getSelectedRow();
        if (secili == -1) {
            lblBilgi.setForeground(Tema.METIN_SOLUK);
            lblBilgi.setText("Güncellemek için bir ürün seçin.");
            return;
        }
        try {
            int urunId = Integer.parseInt(String.valueOf(modelMenu.getValueAt(secili, 0)));
            String kategori = (String) cmbKategori.getSelectedItem();
            double yeniFiyat = Double.parseDouble(txtFiyat.getText().trim().replace(",", "."));
            menuYonetimi.urunGuncelle(urunId, kategori, yeniFiyat);
            tabloyuYenile();
            lblBilgi.setForeground(Tema.DURUM_TAMAMLANDI);
            lblBilgi.setText("Ürün güncellendi.");
            degisikligiBildir();
        } catch (NumberFormatException ex) {
            lblBilgi.setForeground(Tema.HATA_KIRMIZI);
            lblBilgi.setText("Geçerli bir fiyat girin.");
        } catch (IllegalArgumentException ex) {
            lblBilgi.setForeground(Tema.HATA_KIRMIZI);
            lblBilgi.setText(ex.getMessage());
        }
    }

    private void urunSil() {
        int secili = tabloMenu.getSelectedRow();
        if (secili == -1) {
            lblBilgi.setForeground(Tema.METIN_SOLUK);
            lblBilgi.setText("Silmek için bir ürün seçin.");
            return;
        }
        int urunId = Integer.parseInt(String.valueOf(modelMenu.getValueAt(secili, 0)));
        String ad = String.valueOf(modelMenu.getValueAt(secili, 1));
        try {
            menuYonetimi.urunSil(urunId, siparisSaglayici.get());
            tabloyuYenile();
            lblBilgi.setForeground(Tema.HATA_KIRMIZI);
            lblBilgi.setText(ad + " menüden silindi.");
            degisikligiBildir();
        } catch (IllegalStateException ex) {
            lblBilgi.setForeground(Tema.HATA_KIRMIZI);
            lblBilgi.setText(ex.getMessage());
        }
    }
}
