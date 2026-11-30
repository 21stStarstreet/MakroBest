package gui;

import javax.swing.*;

/**
 * Uygulamanın ana penceresi ve başlangıç noktası.
 */
public class AnaPencere extends JFrame {

    public AnaPencere() {
        setTitle("Kafe Demo");
        setSize(1000, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        SiparisPanel siparisPanel = new SiparisPanel();
        MenuPanel menuPanel = new MenuPanel(siparisPanel);

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Sipariş Paneli", siparisPanel);
        sekmeler.addTab("Menü", menuPanel);

        add(sekmeler);
    }

    public static void main(String[] args) {
        AnaPencere pencere = new AnaPencere();
        pencere.setVisible(true);
    }
}
