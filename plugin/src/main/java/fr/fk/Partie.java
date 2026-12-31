package fr.fk;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Partie {

    public enum Etat { ATTENTE, EN_COURS, PAUSE }

    private final File fichier;
    private final Map<UUID, String> joueurs = new LinkedHashMap<>();
    private final Map<String, Zone> zones = new HashMap<>();
    private final Map<String, Spawn> spawns = new HashMap<>();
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
            jour = yaml.getInt("jour", 1);
            for (String uuid : cles(yaml, "joueurs")) {
                joueurs.put(UUID.fromString(uuid), yaml.getString("joueurs." + uuid));
            }
        } catch (IllegalArgumentException e) {
            throw new InvalidConfigurationException("partie.yml : " + e.getMessage(), e);
        }
        for (String equipe : cles(yaml, "zones")) {
            zones.put(equipe, Zone.lire(yaml.getConfigurationSection("zones." + equipe)));
        }
        for (String equipe : cles(yaml, "spawns")) {
            spawns.put(equipe, Spawn.lire(yaml.getConfigurationSection("spawns." + equipe)));
        }
    }

    private Iterable<String> cles(ConfigurationSection yaml, String chemin) {
        ConfigurationSection section = yaml.getConfigurationSection(chemin);
        return section == null ? new ArrayList<String>() : section.getKeys(false);
    }

    public void sauvegarder() throws IOException {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("etat", etat.name());
        yaml.set("jour", jour);
        for (Map.Entry<UUID, String> entree : joueurs.entrySet()) {
            yaml.set("joueurs." + entree.getKey(), entree.getValue());
        }
        for (Map.Entry<String, Zone> entree : zones.entrySet()) {
            entree.getValue().ecrire(yaml.createSection("zones." + entree.getKey()));
        }
        for (Map.Entry<String, Spawn> entree : spawns.entrySet()) {
            entree.getValue().ecrire(yaml.createSection("spawns." + entree.getKey()));
        }
        yaml.save(fichier);
    }

    public Etat getEtat() {
        return etat;
    }

    public void setEtat(Etat etat) {
        this.etat = etat;
    }

    public int getJour() {
        return jour;
    }

    public void setJour(int jour) {
        this.jour = jour;
    }

    public void affecter(UUID joueur, String equipe) {
        joueurs.put(joueur, equipe);
    }

    public void retirer(UUID joueur) {
        joueurs.remove(joueur);
    }

    public String equipeDe(UUID joueur) {
        return joueurs.get(joueur);
    }

    public List<UUID> membres(String equipe) {
        List<UUID> membres = new ArrayList<>();
        for (Map.Entry<UUID, String> entree : joueurs.entrySet()) {
            if (entree.getValue().equals(equipe)) {
                membres.add(entree.getKey());
            }
        }
        return membres;
    }

    public Zone getZone(String equipe) {
        return zones.get(equipe);
    }

    public void setZone(String equipe, Zone zone) {
        zones.put(equipe, zone);
    }

    public Spawn getSpawn(String equipe) {
        return spawns.get(equipe);
    }

    public void setSpawn(String equipe, Spawn spawn) {
        spawns.put(equipe, spawn);
    }

    public String baseEn(String monde, int x, int y, int z) {
        for (Map.Entry<String, Zone> entree : zones.entrySet()) {
            if (entree.getValue().contient(monde, x, y, z)) {
                return entree.getKey();
            }
        }
        return null;
    }

    public String baseChevauchee(String equipe, Zone zone) {
        for (Map.Entry<String, Zone> entree : zones.entrySet()) {
            if (!entree.getKey().equals(equipe) && entree.getValue().chevauche(zone)) {
                return entree.getKey();
            }
        }
        return null;
    }
}
