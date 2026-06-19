import javax.swing.*;
import java.awt.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

public class ConsoleAgriculteurRMI extends JFrame {
    private JTextArea txtAffichage;
    private JTextField txtIdParcelle;
    private JLabel lblEtatPompe;
    private AgriTICRemote serviceRMI;

    public ConsoleAgriculteurRMI() {
        setTitle("Console Agriculteur (Java RMI)");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Connexion RMI au démarrage
        connecterRMI();

        // Panel Supérieur : État global de la pompe
        lblEtatPompe = new JLabel("État Pompe : Inconnu", SwingConstants.CENTER);
        lblEtatPompe.setFont(new Font("Arial", Font.BOLD, 14));
        add(lblEtatPompe, BorderLayout.NORTH);

        // Panel Central : logs / affichages
        txtAffichage = new JTextArea();
        txtAffichage.setEditable(false);
        add(new JScrollPane(txtAffichage), BorderLayout.CENTER);

        // Panel inférieur : Commandes et Actions
        JPanel panelActions = new JPanel(new GridLayout(2, 3, 5, 5));

        JButton btnToutes = new JButton("Toutes les Parcelles");
        JButton btnSeches = new JButton("Parcelles Sèches");
        JButton btnRafraichirPompe = new JButton("Vérifier Pompe");

        txtIdParcelle = new JTextField("P01");
        JButton btnDetail = new JButton("Voir Détails ID");
        JButton btnIrriguer = new JButton("Irriguer Manuel");

        panelActions.add(btnToutes);
        panelActions.add(btnSeches);
        panelActions.add(btnRafraichirPompe);
        panelActions.add(txtIdParcelle);
        panelActions.add(btnDetail);
        panelActions.add(btnIrriguer);

        add(panelActions, BorderLayout.SOUTH);

        // Assignation des actions RMI aux boutons
        btnToutes.addActionListener(e -> actionToutesParcelles());
        btnSeches.addActionListener(e -> actionParcellesSeches());
        btnRafraichirPompe.addActionListener(e -> actionEtatPompe());
        btnDetail.addActionListener(e -> actionDetailParcelle());
        btnIrriguer.addActionListener(e -> actionIrriguerManuellement());
    }

    private void connecterRMI() {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            serviceRMI = (AgriTICRemote) registry.lookup("AgriTICService");
            System.out.println("[RMI] Connecté au serveur RMI avec succès.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Impossible de se connecter au serveur RMI.\nLancez d'abord le Serveur !");
        }
    }

    private void actionToutesParcelles() {
        try {
            List<String> list = serviceRMI.getListeParcelles();
            txtAffichage.setText("--- LISTE DES PARCELLES ---\n");
            for (String s : list) txtAffichage.append(s + "\n");
        } catch (Exception e) { txtAffichage.append("Erreur: " + e.getMessage()); }
    }

    private void actionParcellesSeches() {
        try {
            List<String> list = serviceRMI.getParcellesSeches();
            txtAffichage.setText("--- PARCELLES SÈCHES (<30%) ---\n");
            for (String s : list) txtAffichage.append("ID sèche : " + s + "\n");
        } catch (Exception e) { txtAffichage.append("Erreur: " + e.getMessage()); }
    }

    private void actionEtatPompe() {
        try {
            String etat = serviceRMI.getEtatPompe();
            lblEtatPompe.setText("État Pompe : " + etat);
        } catch (Exception e) { lblEtatPompe.setText("Erreur pompe"); }
    }

    private void actionDetailParcelle() {
        try {
            String res = serviceRMI.getEtatParcelle(txtIdParcelle.getText().trim());
            txtAffichage.setText("--- DÉTAILS PARCELLE ---\n" + res + "\n");
        } catch (Exception e) { txtAffichage.append("Erreur: " + e.getMessage()); }
    }

    private void actionIrriguerManuellement() {
        try {
            serviceRMI.irriguerManuellement(txtIdParcelle.getText().trim());
            txtAffichage.setText("Commande d'irrigation manuelle envoyée pour " + txtIdParcelle.getText() + "\n");
            actionEtatPompe();
        } catch (Exception e) { txtAffichage.append("Erreur: " + e.getMessage()); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ConsoleAgriculteurRMI().setVisible(true));
    }
}
