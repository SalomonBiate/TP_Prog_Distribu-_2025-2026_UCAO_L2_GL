import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.Socket;

public class PompeClient extends JFrame {
    private JLabel lblEtat;
    private JTextArea txtLog;

    public PompeClient() {
        setTitle("Simulateur Pompe d'Irrigation (TCP)");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        lblEtat = new JLabel("État : Pompe Arrêtée (OFF)", SwingConstants.CENTER);
        lblEtat.setFont(new Font("Arial", Font.BOLD, 16));
        lblEtat.setOpaque(true);
        lblEtat.setBackground(Color.RED);
        lblEtat.setForeground(Color.WHITE);
        add(lblEtat, BorderLayout.NORTH);

        txtLog = new JTextArea();
        txtLog.setEditable(false);
        add(new JScrollPane(txtLog), BorderLayout.CENTER);

        connecterAuServeur();
    }

    private void connecterAuServeur() {
        new Thread(() -> {
            try {
                txtLog.append("[TCP] Connexion au serveur...\n");
                Socket socket = new Socket("localhost", 5000);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // S'enregistrer auprès du serveur en tant que POMPE
                out.println("POMPE;");
                txtLog.append("[TCP] Enregistré comme POMPE sur le serveur.\n");

                String ordre;
                while ((ordre = in.readLine()) != null) {
                    txtLog.append("[ORDRE REÇU] " + ordre + "\n");
                    String[] tokens = ordre.split(";");

                    if (tokens[0].equals("IRRIGUER")) {
                        lblEtat.setText("Pompe ACTIVÉE pour " + tokens[1]);
                        lblEtat.setBackground(Color.GREEN);
                    } else if (tokens[0].equals("STOP")) {
                        lblEtat.setText("État : Pompe Arrêtée (OFF)");
                        lblEtat.setBackground(Color.RED);
                    }
                }
            } catch (Exception e) {
                txtLog.append("[ERREUR] Déconnecté du serveur : " + e.getMessage() + "\n");
            }
        }).start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PompeClient().setVisible(true));
    }
}
