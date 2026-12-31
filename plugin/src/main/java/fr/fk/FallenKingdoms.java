package fr.fk;

import fr.fk.commande.CommandeAide;
import fr.fk.commande.CommandeFK;
import fr.fk.commande.CommandeReload;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

public class FallenKingdoms extends JavaPlugin {

    private Messages messages;
    private Partie partie;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        messages = new Messages(this);
        partie = new Partie(new File(getDataFolder(), "partie.yml"));

        try {
            partie.charger();
        } catch (IOException | InvalidConfigurationException e) {
            getLogger().log(Level.SEVERE, "partie.yml illisible, plugin désactivé", e);
            partie = null;
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        getLogger().info("Partie chargée : " + partie.getEtat() + ", jour " + partie.getJour());

        CommandeFK commande = new CommandeFK(messages);
        commande.ajouter("aide", new CommandeAide(commande, messages));
        commande.ajouter("reload", new CommandeReload(this));
        getCommand("fk").setExecutor(commande);
        getCommand("fk").setTabCompleter(commande);
    }

    @Override
    public void onDisable() {
        if (partie != null) {
            sauvegarderPartie();
        }
    }

    public void sauvegarderPartie() {
        try {
            partie.sauvegarder();
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Impossible de sauvegarder partie.yml", e);
        }
    }

    public boolean rechargerConfig() {
        saveDefaultConfig();
        try {
            new YamlConfiguration().load(new File(getDataFolder(), "config.yml"));
        } catch (IOException | InvalidConfigurationException e) {
            getLogger().warning("config.yml invalide : " + e.getMessage());
            return false;
        }
        reloadConfig();
        return true;
    }

    public Messages getMessages() {
        return messages;
    }

    public Partie getPartie() {
        return partie;
    }
}
