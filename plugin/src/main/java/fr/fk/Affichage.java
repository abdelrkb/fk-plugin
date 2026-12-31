package fr.fk;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Affichage implements Listener {

    private final FallenKingdoms plugin;
    private final Map<UUID, List<String>> lignesAffichees = new HashMap<>();
    private final Map<UUID, String> piedsAffiches = new HashMap<>();

    public Affichage(FallenKingdoms plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        rafraichir();
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lignesAffichees.remove(event.getPlayer().getUniqueId());
        piedsAffiches.remove(event.getPlayer().getUniqueId());
    }

    public void rafraichir() {
        for (Player joueur : Bukkit.getOnlinePlayers()) {
            if (!lignesAffichees.containsKey(joueur.getUniqueId())) {
                joueur.setScoreboard(Bukkit.getScoreboardManager().getNewScoreboard());
            }
            colorerPseudos(joueur.getScoreboard());
            ecrireTableau(joueur);
            ecrireTab(joueur);
        }
    }

    private void colorerPseudos(Scoreboard tableau) {
        Map<String, Team> teams = new HashMap<>();
        for (Equipe equipe : plugin.getReglages().getEquipes().values()) {
            String nom = "fk" + teams.size();
            Team team = tableau.getTeam(nom);
            if (team == null) {
                team = tableau.registerNewTeam(nom);
                team.setAllowFriendlyFire(true);
                team.setCanSeeFriendlyInvisibles(false);
            }
            if (!team.getPrefix().equals(equipe.getCouleur().toString())) {
                team.setPrefix(equipe.getCouleur().toString());
            }
            teams.put(equipe.getId(), team);
        }
        for (Player joueur : Bukkit.getOnlinePlayers()) {
            Equipe equipe = plugin.equipeDe(joueur);
            Team voulue = equipe == null ? null : teams.get(equipe.getId());
            Team actuelle = tableau.getEntryTeam(joueur.getName());
            if (voulue == null && actuelle != null) {
                actuelle.removeEntry(joueur.getName());
            } else if (voulue != null && !voulue.equals(actuelle)) {
                voulue.addEntry(joueur.getName());
            }
        }
    }

    private void ecrireTableau(Player joueur) {
        Scoreboard tableau = joueur.getScoreboard();
        Objective objectif = tableau.getObjective("fk");
        if (objectif == null) {
            objectif = tableau.registerNewObjective("fk", "dummy");
            objectif.setDisplayName(ChatColor.GOLD + "" + ChatColor.BOLD + "Fallen Kingdoms");
            objectif.setDisplaySlot(DisplaySlot.SIDEBAR);
        }
        Partie partie = plugin.getPartie();
        List<String> lignes = Tableau.lignes(plugin.getReglages(), partie.getEtat(), partie.getJour(), plugin.equipeDe(joueur));
        List<String> anciennes = lignesAffichees.getOrDefault(joueur.getUniqueId(), Collections.<String>emptyList());
        for (String ligne : anciennes) {
            if (!lignes.contains(ligne)) {
                tableau.resetScores(ligne);
            }
        }
        for (int i = 0; i < lignes.size(); i++) {
            if (!anciennes.contains(lignes.get(i))) {
                objectif.getScore(lignes.get(i)).setScore(lignes.size() - i);
            }
        }
        lignesAffichees.put(joueur.getUniqueId(), lignes);
    }

    private void ecrireTab(Player joueur) {
        Partie partie = plugin.getPartie();
        String pied = ChatColor.GRAY + "Jour " + partie.getJour() + " - "
                + Tableau.nomPhase(plugin.getReglages(), partie.getEtat(), partie.getJour());
        if (!pied.equals(piedsAffiches.put(joueur.getUniqueId(), pied))) {
            EnteteTab.envoyer(joueur, ChatColor.GOLD + "Fallen Kingdoms", pied);
        }
    }
}
