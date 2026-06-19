import java.io.*;
import java.net.*;
import java.rmi.registry.*;
import java.util.*;

public class ServeurAgriTIC {
    private Map<String, Parcelle> parcelles = Collections.synchronizedMap(new HashMap<>());
    private PrintWriter pompeOut; 
    private String etatPompe = "OFF";

    public static void main(String[] args) {
        ServeurAgriTIC serveur = new ServeurAgriTIC();
        serveur.demarrer();
    }

    public void demarrer() {
        // 1. Initialisation de Java RMI
        try {
            AgriTICRemote service = new AgriTICRemoteImpl(this);
            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("AgriTICService", service);
            System.out.println("[SERVEUR] Serveur RMI prêt sur le port 1099.");
        } catch (Exception e) {
            System.out.println("[ERREUR RMI] " + e.getMessage());
        }

        // 2. Initialisation des Sockets TCP
        try (ServerSocket serverSocket = new ServerSocket(5000)) {
            System.out.println("[SERVEUR] Serveur TCP démarré sur le port 5000. Attente des clients...");

            while (true) {
                Socket socket = serverSocket.accept();
                // On utilise un thread par connexion client
                new Thread(new ClientHandler(socket)).start();
            }
        } catch (IOException e) {
            System.out.println("[ERREUR TCP] " + e.getMessage());
        }
    }

    // Permet d'envoyer une commande TCP au client Pompe
    public synchronized void envoyerOrdrePompe(String commande) {
        if (pompeOut != null) {
            pompeOut.println(commande);
            if (commande.startsWith("IRRIGUER")) {
                this.etatPompe = "ON (Arrosage " + commande.split(";")[1] + ")";
            } else if (commande.startsWith("STOP")) {
                this.etatPompe = "OFF";
            }
        } else {
            System.out.println("[SERVEUR] Impossible d'envoyer l'ordre : la pompe n'est pas connectée.");
        }
    }

    public Map<String, Parcelle> getParcelles() { return parcelles; }
    public String getEtatPompe() { return etatPompe; }

    // Classe interne pour gérer les flux de chaque client (Parcelle ou Pompe)
    private class ClientHandler implements Runnable {
        private Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                String ligne;
                while ((ligne = in.readLine()) != null) {
                    String[] tokens = ligne.split(";");
                    
                    // Gestion de l'enregistrement de la Pompe
                    if (tokens[0].equals("POMPE")) {
                        synchronized (ServeurAgriTIC.this) {
                            pompeOut = new PrintWriter(socket.getOutputStream(), true);
                            System.out.println("[SERVEUR] Client Pompe connecté avec succès.");
                        }
                    } 
                    // Gestion de la réception des données d'une parcelle
                    else if (tokens[0].equals("PARCELLE")) {
                        // Format : PARCELLE;P01;Tomate;25;32
                        String id = tokens[1];
                        String culture = tokens[2];
                        int hum = Integer.parseInt(tokens[3]);
                        int temp = Integer.parseInt(tokens[4]);

                        // Stockage / Mise à jour dans la collection partagée
                        Parcelle p = parcelles.get(id);
                        if (p == null) {
                            p = new Parcelle(id, culture, hum, temp);
                            parcelles.put(id, p);
                        } else {
                            p.setHumidite(hum);
                            p.setTemperature(temp);
                        }

                        System.out.println("[SERVEUR] Reçu de " + id + " -> Humidité: " + hum + "%, Temp: " + temp + "°C");

                        // Application des règles métier automatiques
                        if (hum < 20) {
                            System.out.println("[RÈGLE] Humidité < 20% sur " + id + ". Lancement automatique.");
                            envoyerOrdrePompe("IRRIGUER;" + id);
                        } else if (hum >= 70) {
                            System.out.println("[RÈGLE] Humidité >= 70% sur " + id + ". Arrêt automatique.");
                            envoyerOrdrePompe("STOP;" + id);
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("[SERVEUR] Connexion fermée avec un client.");
            }
        }
    }
}
