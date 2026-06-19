import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.Socket;

public class ParcelleClient extends JFrame {
    private JTextField txtId, txtCulture, txtHumidite, txtTemperature;
    private JTextArea txtLog;
    private PrintWriter out;
    private JButton btnEnvoyer;

    public ParcelleClient() {
        setTitle("Simulateur de Parcelle (TCP)");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel de saisie
        JPanel panelForm = new JPanel(new GridLayout(5, 2, 5, 5));
        panelForm.add(new JLabel(" ID Parcelle:"));
        txtId = new JTextField("P01");
        panelForm.add(txtId);

        panelForm.add(new JLabel(" Culture:"));
        txtCulture = new JTextField("Tomate");
        panelForm.add(txtCulture);

        panelForm.add(new JLabel(" Humidité (%):"));
        txtHumidite = new JTextField("25");
        panelForm.add(txtHumidite);

        panelForm.add(new JLabel(" Température (°C):"));
        txtTemperature = new JTextField("32");
        panelForm.add(txtTemperature);

        btnEnvoyer = new JButton("Se connecter et Envoyer");
        panelForm.add(btnEnvoyer);
        add(panelForm, BorderLayout.NORTH);

        // Zone de logs
        txtLog = new JTextArea();
        txtLog.setEditable(false);
        add(new JScrollPane(txtLog), BorderLayout.CENTER);

        btnEnvoyer.addActionListener(e -> connecterEtEnvoyer());
    }

    private void connecterEtEnvoyer() {
        new Thread(() -> {
            try {
                Socket socket = new Socket("localhost", 5000);
                out = new PrintWriter(socket.getOutputStream(), true);
                txtLog.append("[TCP] Connecté au serveur.\n");
                btnEnvoyer.setEnabled(false);

                // Simulation d'un envoi périodique toutes les 4 secondes
                while (true) {
                    String id = txtId.getText();
                    String culture = txtCulture.getText();
                    String hum = txtHumidite.getText();
                    String temp = txtTemperature.getText();

                    String message = "PARCELLE;" + id + ";" + culture + ";" + hum + ";" + temp;
                    out.println(message);
                    txtLog.append("[ENVOI] " + message + "\n");

                    Thread.sleep(4000); 
                }
            } catch (Exception ex) {
                txtLog.append("[ERREUR] " + ex.getMessage() + "\n");
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ParcelleClient().setVisible(true));
    }
}
