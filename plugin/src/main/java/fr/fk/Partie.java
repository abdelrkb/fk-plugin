package fr.fk;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

public class Partie {

    public enum Etat { ATTENTE, EN_COURS, PAUSE }

    private final File fichier;
    private Etat etat = Etat.ATTENTE;
    private int jour = 1;

    public Partie(File fichier) {
        this.fichier = fichier;
    }

    public void charger() throws IOException, InvalidConfigurationException {
        if (!fichier.exists()) {
            return;
        }
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.load(fichier);
        try {
            etat = Etat.valueOf(yaml.getString("etat", Etat.ATTENTE.name()));
        } catch (IllegalArgumentException e) {
            throw new InvalidConfigurationException("etat inconnu : " + yaml.getString("etat"), e);
        }
        jour = yaml.getInt("jour", 1);
    }

    public void sauvegarder() throws IOException {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("etat", etat.name());
        yaml.set("jour", jour);
        yaml.save(fichier);
    }

    public Etat getEtat() {
        return etat;
    }

    public int getJour() {
        return jour;
    }
}
