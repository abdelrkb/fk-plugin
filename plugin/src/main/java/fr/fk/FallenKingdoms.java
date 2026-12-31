package fr.fk;

import fr.fk.commande.CommandeAide;
import fr.fk.commande.CommandeBase;
import fr.fk.commande.CommandeFK;
import fr.fk.commande.CommandeInfos;
import fr.fk.commande.CommandeReload;
import fr.fk.commande.CommandeSetBase;
import fr.fk.commande.CommandeSetDay;
import fr.fk.commande.CommandeSetSpawn;
import fr.fk.commande.CommandeSimple;
import fr.fk.commande.CommandeTeam;
import fr.fk.ecoute.Combat;
import fr.fk.ecoute.Mort;
import fr.fk.ecoute.Nerfs;
import fr.fk.ecoute.Pause;
import fr.fk.ecoute.Portails;
import fr.fk.ecoute.Protections;
import fr.fk.ecoute.Selection;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

public class FallenKingdoms extends JavaPlugin {

    private Messages messages;
    private Reglages reglages;
    private Partie partie;
    private Deroulement deroulement;
    private Affichage affichage;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        messages = new Messages(this);
        Partie sauvegarde = new Partie(new File(getDataFolder(), "partie.yml"));

        try {
            reglages = new Reglages(getConfig());
            sauvegarde.charger();
        } catch (IOException | InvalidConfigurationException | IllegalArgumentException e) {
            getLogger().log(Level.SEVERE, "config.yml ou partie.yml illisible, plugin désactivé", e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        partie = sauvegarde;
        getLogger().info("Partie chargée : " + partie.getEtat() + ", jour " + partie.getJour());

        affichage = new Affichage(this);
        deroulement = new Deroulement(this);
        Selection selection = new Selection(this);
        Portails portails = new Portails(this);
        enregistrerCommandes(selection);
        Listener[] ecouteurs = {affichage, selection, portails, new Protections(this), new Combat(this),
                new Nerfs(this), new Mort(this), new Pause(this)};
        for (Listener ecouteur : ecouteurs) {
            getServer().getPluginManager().registerEvents(ecouteur, this);
        }
        getServer().getScheduler().runTaskTimer(this, () -> {
            deroulement.suivreLeTemps();
            portails.expulser();
            affichage.rafraichir();
        }, 20, 20);
    }

    private void enregistrerCommandes(Selection selection) {
        CommandeFK commande = new CommandeFK(messages);
        commande.ajouter("aide", new CommandeAide(commande, messages));
        commande.ajouter("infos", new CommandeInfos(this));
        commande.ajouter("team", new CommandeTeam(this));
        commande.ajouter("setbase", new CommandeSetBase(this, selection));
        commande.ajouter("setspawn", new CommandeSetSpawn(this));
        commande.ajouter("base", new CommandeBase(this));
        commande.ajouter("start", new CommandeSimple("/fk start", "lance la partie", deroulement::demarrer));
        commande.ajouter("pause", new CommandeSimple("/fk pause", "fige la partie", deroulement::mettreEnPause));
        commande.ajouter("resume", new CommandeSimple("/fk resume", "reprend la partie", deroulement::reprendre));
        commande.ajouter("stop", new CommandeSimple("/fk stop", "arrête la partie", deroulement::arreter));
        commande.ajouter("setday", new CommandeSetDay(this));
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
            YamlConfiguration nouvelle = new YamlConfiguration();
            nouvelle.load(new File(getDataFolder(), "config.yml"));
            nouvelle.setDefaults(getConfig().getDefaults());
            new Reglages(nouvelle);
        } catch (IOException | InvalidConfigurationException | IllegalArgumentException e) {
            getLogger().warning("config.yml invalide : " + e.getMessage());
            return false;
        }
        reloadConfig();
        reglages = new Reglages(getConfig());
        affichage.rafraichir();
        return true;
    }

    public Equipe equipeDe(Player joueur) {
        return reglages.getEquipe(partie.equipeDe(joueur.getUniqueId()));
    }

    public String baseEn(Block bloc) {
        return partie.baseEn(bloc.getWorld().getName(), bloc.getX(), bloc.getY(), bloc.getZ());
    }

    public boolean estActive(Phase phase) {
        return reglages.estActive(phase, partie.getJour());
    }

    public boolean ignoreLesRegles(Player joueur) {
        return joueur.getGameMode() == GameMode.CREATIVE && joueur.hasPermission("fk.admin");
    }

    public String nomDeBase(String id) {
        Equipe equipe = reglages.getEquipe(id);
        return equipe == null ? id : equipe.getNomColore();
    }

    public Messages getMessages() {
        return messages;
    }

    public Reglages getReglages() {
        return reglages;
    }

    public Partie getPartie() {
        return partie;
    }

    public Deroulement getDeroulement() {
        return deroulement;
    }

    public Affichage getAffichage() {
        return affichage;
    }
}
