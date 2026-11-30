package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Sipariş oluşturma ve 3 durumlu (Bekleyen, Hazırlanıyor, Tamamlandı) takip ekranı.
 */
public class SiparisPanel extends JPanel {

    private JTextField txtMasa = new JTextField("4", 4);
    private JComboBox<String> cmbUrun = new JComboBox<>(new String[]{"Simit - 25.0 TL", "Çay - 15.0 TL"});
    private JSpinner spnAdet = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));

    private String[] sutunlar = {"No", "Masa", "Ürün", "Tutar"};
    private DefaultTableModel modelBekleyen = new DefaultTableModel(sutunlar, 0);
    private DefaultTableModel modelHazirlaniyor = new DefaultTableModel(sutunlar, 0);
    private DefaultTableModel modelTamamlandi = new DefaultTableModel(sutunlar, 0);

    private JTable tabloBekleyen = new JTable(modelBekleyen);
    private JTable tabloHazirlaniyor = new JTable(modelHazirlaniyor);
    private JTable tabloTamamlandi = new JTable(modelTamamlandi);

    private int siparisNo = 1005;

    public SiparisPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Tema.ARKA_PLAN);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(formOlustur(), BorderLayout.NORTH);
        add(panolarOlustur(), BorderLayout.CENTER);

        // Örnek başlangıç verileri
        modelBekleyen.addRow(new Object[]{"1002", "Masa 3", "2x Simit", "50.0 TL"});
        modelBekleyen.addRow(new Object[]{"1003", "Masa 5", "2x Çay", "30.0 TL"});
        modelHazirlaniyor.addRow(new Object[]{"1001", "Masa 1", "1x Simit", "25.0 TL"});
        modelTamamlandi.addRow(new Object[]{"1000", "Masa 2", "3x Çay", "45.0 TL"});
    }

    private JPanel formOlustur() {
        JPanel kart = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        kart.setBackground(Color.WHITE);

        JButton btnEkle = new JButton("Sipariş oluştur");
        btnEkle.setBackground(Tema.TURUNCU);
        btnEkle.setForeground(Color.WHITE);
        btnEkle.addActionListener(e -> siparisEkle());

        kart.add(new JLabel("Masa:"));
        kart.add(txtMasa);
        kart.add(new JLabel("Ürün:"));
        kart.add(cmbUrun);
        kart.add(new JLabel("Adet:"));
        kart.add(spnAdet);
        kart.add(btnEkle);
        return kart;
    }

    private JPanel panolarOlustur() {
        JPanel pano = new JPanel(new GridLayout(1, 3, 12, 0));
        pano.setBackground(Tema.ARKA_PLAN);

        // 1. Bekleyen paneli
        JPanel bekleyenKart = kartHazirla("Bekleyen", Tema.KIRMIZI, tabloBekleyen);
        JPanel bekleyenButonlar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bekleyenButonlar.setBackground(Color.WHITE);
        JButton btnMutfak = new JButton("Sıradakini mutfağa al");
        btnMutfak.addActionListener(e -> mutfagaAl());
        JButton btnSil = new JButton("Seçiliyi sil");
        btnSil.addActionListener(e -> bekleyenSil());
        bekleyenButonlar.add(btnMutfak);
        bekleyenButonlar.add(btnSil);
        bekleyenKart.add(bekleyenButonlar, BorderLayout.SOUTH);

        // 2. Hazırlanıyor paneli
        JPanel hazirKart = kartHazirla("Hazırlanıyor", Tema.SARI, tabloHazirlaniyor);
        JPanel hazirButonlar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        hazirButonlar.setBackground(Color.WHITE);
        JButton btnTamamla = new JButton("Tamamlandı işaretle");
        btnTamamla.addActionListener(e -> siparisTamamla());
        hazirButonlar.add(btnTamamla);
        hazirKart.add(hazirButonlar, BorderLayout.SOUTH);

        // 3. Tamamlandı paneli
        JPanel tamamKart = kartHazirla("Tamamlandı", Tema.YESIL, tabloTamamlandi);

        pano.add(bekleyenKart);
        pano.add(hazirKart);
        pano.add(tamamKart);
        return pano;
    }

    private JPanel kartHazirla(String baslik, Color renk, JTable tablo) {
        JPanel kart = new JPanel(new BorderLayout(5, 8));
        kart.setBackground(Color.WHITE);
        kart.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lbl = new JLabel("● " + baslik);
        lbl.setForeground(renk);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tablo.setRowHeight(25);
        kart.add(lbl, BorderLayout.NORTH);
        kart.add(new JScrollPane(tablo), BorderLayout.CENTER);
        return kart;
    }

    public void urunleriYenile(String[] yeniUrunler) {
        cmbUrun.removeAllItems();
        for (int i = 0; i < yeniUrunler.length; i++) {
            cmbUrun.addItem(yeniUrunler[i]);
        }
    }

    private void siparisEkle() {
        String secilen = (String) cmbUrun.getSelectedItem();
        if (secilen == null || txtMasa.getText().trim().isEmpty()) return;

        String[] parca = secilen.split(" - ");
        double fiyat = Double.parseDouble(parca[1].replace(" TL", ""));
        int adet = (Integer) spnAdet.getValue();
        double toplam = fiyat * adet;

        modelBekleyen.addRow(new Object[]{siparisNo++, "Masa " + txtMasa.getText().trim(), adet + "x " + parca[0], toplam + " TL"});
    }

    private void mutfagaAl() {
        if (modelBekleyen.getRowCount() == 0) return;
        satirTasi(modelBekleyen, modelHazirlaniyor, 0);
    }

    private void bekleyenSil() {
        int secili = tabloBekleyen.getSelectedRow();
        if (secili != -1) {
            modelBekleyen.removeRow(secili);
        }
    }

    private void siparisTamamla() {
        int secili = tabloHazirlaniyor.getSelectedRow();
        if (secili != -1) {
            satirTasi(modelHazirlaniyor, modelTamamlandi, secili);
        }
    }

    private void satirTasi(DefaultTableModel kaynak, DefaultTableModel hedef, int satir) {
        Object[] veri = {
            kaynak.getValueAt(satir, 0),
            kaynak.getValueAt(satir, 1),
            kaynak.getValueAt(satir, 2),
            kaynak.getValueAt(satir, 3)
        };
        kaynak.removeRow(satir);
        hedef.addRow(veri);
    }
}
