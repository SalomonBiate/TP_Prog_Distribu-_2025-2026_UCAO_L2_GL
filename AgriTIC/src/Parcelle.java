import java.io.Serializable;

// Serializable est obligatoire pour pouvoir transférer l'objet ou ses chaînes via RMI
public class Parcelle implements Serializable {
    private String id;
    private String culture;
    private int humidite;
    private int temperature;
    private String etat; // "Sec", "Très Sec", "Normal"

    public Parcelle(String id, String culture, int humidite, int temperature) {
        this.id = id;
        this.culture = culture;
        this.humidite = humidite;
        this.temperature = temperature;
        this.updateEtat();
    }

    public void updateEtat() {
        if (this.humidite < 20) {
            this.etat = "Très Sec";
        } else if (this.humidite < 30) {
            this.etat = "Sec";
        } else {
            this.etat = "Normal";
        }
    }

    // Getters et Setters
    public String getId() { return id; }
    public String getCulture() { return culture; }
    public int getHumidite() { return humidite; }
    public void setHumidite(int humidite) { this.humidite = humidite; this.updateEtat(); }
    public int getTemperature() { return temperature; }
    public void setTemperature(int temperature) { this.temperature = temperature; }
    public String getEtat() { return etat; }
}
