package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Menü ürünlerini ekleme, fiyat güncelleme ve silme ekranı.
 */
public class MenuPanel extends JPanel {

    private JTextField txtAd = new JTextField(14);
    private JTextField txtFiyat = new JTextField(6);
    private DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Ürün Adı", "Fiyat"}, 0);
    private JTable tablo = new JTable(model);

    private int urunId = 3;
    private SiparisPanel siparisPanel;

    public MenuPanel(SiparisPanel siparisPanel) {
        this.siparisPanel = siparisPanel;

        setLayout(new BorderLayout(10, 10));
        setBackground(Tema.ARKA_PLAN);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(formOlustur(), BorderLayout.NORTH);
        add(new JScrollPane(tablo), BorderLayout.CENTER);

        tablo.setRowHeight(25);
        model.addRow(new Object[]{"1", "Simit", "25.0 TL"});
        model.addRow(new Object[]{"2", "Çay", "15.0 TL"});
    }

    private JPanel formOlustur() {
        JPanel kart = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        kart.setBackground(Color.WHITE);

        JButton btnEkle = new JButton("Ürün ekle");
        btnEkle.setBackground(Tema.TURUNCU);
        btnEkle.setForeground(Color.WHITE);
        btnEkle.addActionListener(e -> urunEkle());

        JButton btnGuncelle = new JButton("Fiyat güncelle");
        btnGuncelle.addActionListener(e -> fiyatGuncelle());

        JButton btnSil = new JButton("Ürünü sil");
        btnSil.addActionListener(e -> urunSil());

        kart.add(new JLabel("Ürün:"));
        kart.add(txtAd);
        kart.add(new JLabel("Fiyat:"));
        kart.add(txtFiyat);
        kart.add(btnEkle);
        kart.add(btnGuncelle);
        kart.add(btnSil);
        return kart;
    }

    private void siparisListesiniGuncelle() {
        String[] urunler = new String[model.getRowCount()];
        for (int i = 0; i < model.getRowCount(); i++) {
            urunler[i] = model.getValueAt(i, 1) + " - " + model.getValueAt(i, 2);
        }
        siparisPanel.urunleriYenile(urunler);
    }

    private void urunEkle() {
        String ad = txtAd.getText().trim();
        String fiyat = txtFiyat.getText().trim();
        if (ad.isEmpty() || fiyat.isEmpty()) return;

        model.addRow(new Object[]{urunId++, ad, Double.parseDouble(fiyat) + " TL"});
        txtAd.setText("");
        txtFiyat.setText("");
        siparisListesiniGuncelle();
    }

    private void fiyatGuncelle() {
        int secili = tablo.getSelectedRow();
        String fiyat = txtFiyat.getText().trim();
        if (secili == -1 || fiyat.isEmpty()) return;

        model.setValueAt(Double.parseDouble(fiyat) + " TL", secili, 2);
        siparisListesiniGuncelle();
    }

    private void urunSil() {
        int secili = tablo.getSelectedRow();
        if (secili == -1) return;

        model.removeRow(secili);
        siparisListesiniGuncelle();
    }
}
