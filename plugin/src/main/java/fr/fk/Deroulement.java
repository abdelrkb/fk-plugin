package fr.fk;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Deroulement {

    private static final int TICKS_PAR_JOUR = 24000;

    private final FallenKingdoms plugin;
    private final Messages messages;
    private final Partie partie;

    public Deroulement(FallenKingdoms plugin) {
        this.plugin = plugin;
        messages = plugin.getMessages();
        partie = plugin.getPartie();
    }

    public World monde() {
        for (String id : plugin.getReglages().getEquipes().keySet()) {
            Location spawn = spawnDe(id);
            if (spawn != null) {
                return spawn.getWorld();
            }
        }
        return Bukkit.getWorlds().get(0);
    }

    public Location spawnDe(String equipe) {
        Spawn spawn = partie.getSpawn(equipe);
        return spawn == null ? null : spawn.toLocation();
    }

    public void demarrer(CommandSender sender) {
        if (partie.getEtat() != Partie.Etat.ATTENTE) {
            messages.envoyer(sender, "deja-lancee");
            return;
        }
        List<Player> participants = new ArrayList<>();
        List<String> sansEquipe = new ArrayList<>();
        Set<String> incompletes = new LinkedHashSet<>();
        for (Equipe equipe : plugin.getReglages().getEquipes().values()) {
            boolean prete = partie.getZone(equipe.getId()) != null && spawnDe(equipe.getId()) != null;
            if (!prete && !partie.membres(equipe.getId()).isEmpty()) {
                incompletes.add(equipe.getNom());
            }
        }
        for (Player joueur : Bukkit.getOnlinePlayers()) {
            if (plugin.equipeDe(joueur) == null) {
                sansEquipe.add(joueur.getName());
            } else {
                participants.add(joueur);
            }
        }
        if (participants.isEmpty()) {
            messages.envoyer(sender, "aucun-joueur");
            return;
        }
        if (!incompletes.isEmpty()) {
            messages.envoyer(sender, "equipes-incompletes", "equipes", String.join(", ", incompletes));
            return;
        }

        World monde = monde();
        monde.setGameRuleValue("doDaylightCycle", "true");
        monde.setFullTime(0);
        partie.setEtat(Partie.Etat.EN_COURS);
        partie.setJour(1);
        plugin.sauvegarderPartie();
        for (Player joueur : participants) {
            joueur.leaveVehicle();
            joueur.teleport(spawnDe(plugin.equipeDe(joueur).getId()));
        }
        messages.diffuser("partie-lancee");
        if (!sansEquipe.isEmpty()) {
            messages.envoyer(sender, "joueurs-sans-equipe", "joueurs", String.join(", ", sansEquipe));
        }
        annoncerJour(0);
    }

    public void mettreEnPause(CommandSender sender) {
        if (partie.getEtat() != Partie.Etat.EN_COURS) {
            messages.envoyer(sender, "pas-lancee");
            return;
        }
        changerEtat(Partie.Etat.PAUSE);
        messages.diffuser("partie-pause");
    }

    public void reprendre(CommandSender sender) {
        if (partie.getEtat() != Partie.Etat.PAUSE) {
            messages.envoyer(sender, "pas-en-pause");
            return;
        }
        changerEtat(Partie.Etat.EN_COURS);
        messages.diffuser("partie-reprise");
    }

    public void arreter(CommandSender sender) {
        if (partie.getEtat() == Partie.Etat.ATTENTE) {
            messages.envoyer(sender, "pas-lancee");
            return;
        }
        partie.setJour(1);
        changerEtat(Partie.Etat.ATTENTE);
        messages.diffuser("partie-arretee");
    }

    private void changerEtat(Partie.Etat etat) {
        partie.setEtat(etat);
        monde().setGameRuleValue("doDaylightCycle", String.valueOf(etat != Partie.Etat.PAUSE));
        plugin.sauvegarderPartie();
        plugin.getAffichage().rafraichir();
    }

    public void forcerJour(int jour) {
        monde().setFullTime((jour - 1L) * TICKS_PAR_JOUR);
        passerAuJour(jour);
    }

    public void suivreLeTemps() {
        if (partie.getEtat() != Partie.Etat.EN_COURS) {
            return;
        }
        World monde = monde();
        int jour = (int) (monde.getFullTime() / TICKS_PAR_JOUR) + 1;
        if (jour > partie.getJour()) {
            passerAuJour(jour);
        } else if (jour < partie.getJour()) {
            monde.setFullTime((partie.getJour() - 1L) * TICKS_PAR_JOUR + monde.getTime());
        }
    }

    private void passerAuJour(int jour) {
        int ancien = partie.getJour();
        partie.setJour(jour);
        plugin.sauvegarderPartie();
        annoncerJour(ancien);
    }

    private void annoncerJour(int ancien) {
        int jour = partie.getJour();
        List<String> phases = new ArrayList<>();
        messages.diffuser("nouveau-jour", "jour", jour);
        for (Phase phase : plugin.getReglages().phasesDebloquees(ancien, jour)) {
            phases.add(phase.getNom());
            messages.diffuser("phase-" + phase.getCle());
        }
        Sound son = phases.isEmpty() ? Sound.LEVEL_UP : Sound.ENDERDRAGON_GROWL;
        for (Player joueur : Bukkit.getOnlinePlayers()) {
            joueur.sendTitle(messages.texte("nouveau-jour", "jour", jour), String.join(" + ", phases));
            joueur.playSound(joueur.getLocation(), son, 1, 1);
        }
        plugin.getAffichage().rafraichir();
    }
}
