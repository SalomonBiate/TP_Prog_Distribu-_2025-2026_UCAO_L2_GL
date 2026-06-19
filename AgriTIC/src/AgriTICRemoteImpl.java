import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class AgriTICRemoteImpl extends UnicastRemoteObject implements AgriTICRemote {
    private ServeurAgriTIC serveur;

    public AgriTICRemoteImpl(ServeurAgriTIC serveur) throws RemoteException {
        super();
        this.serveur = serveur;
    }

    @Override
    public List<String> getListeParcelles() throws RemoteException {
        List<String> liste = new ArrayList<>();
        synchronized (serveur.getParcelles()) {
            for (Parcelle p : serveur.getParcelles().values()) {
                liste.add(p.getId() + " - " + p.getCulture() + " (" + p.getHumidite() + "%)");
            }
        }
        return liste;
    }

    @Override
    public String getEtatParcelle(String idParcelle) throws RemoteException {
        Parcelle p = serveur.getParcelles().get(idParcelle);
        if (p != null) {
            return "ID: " + p.getId() + " | Culture: " + p.getCulture() + " | Humidité: " + p.getHumidite() + "% | Temp: " + p.getTemperature() + "°C | État: " + p.getEtat();
        }
        return "Parcelle introuvable";
    }

    @Override
    public List<String> getParcellesSeches() throws RemoteException {
        List<String> seches = new ArrayList<>();
        synchronized (serveur.getParcelles()) {
            for (Parcelle p : serveur.getParcelles().values()) {
                if (p.getHumidite() < 30) {
                    seches.add(p.getId());
                }
            }
        }
        return seches;
    }

    @Override
    public String getEtatPompe() throws RemoteException {
        return serveur.getEtatPompe();
    }

    @Override
    public void irriguerManuellement(String idParcelle) throws RemoteException {
        System.out.println("[RMI] Ordre d'irrigation manuelle pour : " + idParcelle);
        serveur.envoyerOrdrePompe("IRRIGUER;" + idParcelle);
    }
}
