package fr.fk;

import org.bukkit.ChatColor;

import java.util.Arrays;
import java.util.List;

public final class Tableau {

    private Tableau() {
    }

    public static List<String> lignes(Reglages reglages, Partie.Etat etat, int jour, Equipe equipe) {
        Phase prochaine = reglages.prochainePhase(jour);
        return Arrays.asList(
                ChatColor.BLACK + "",
                ChatColor.GRAY + "Jour : " + ChatColor.WHITE + jour,
                ChatColor.GRAY + "Équipe : " + (equipe == null ? ChatColor.WHITE + "aucune" : equipe.getNomColore()),
                ChatColor.GRAY + "Phase : " + ChatColor.WHITE + nomPhase(reglages, etat, jour),
                ChatColor.DARK_BLUE + "",
                ChatColor.GRAY + "Prochain : " + ChatColor.GOLD + (prochaine == null
                        ? "aucun" : prochaine.getNom() + " (jour " + reglages.getJour(prochaine) + ")"));
    }

    public static String nomPhase(Reglages reglages, Partie.Etat etat, int jour) {
        if (etat == Partie.Etat.ATTENTE) {
            return "En attente";
        }
        if (etat == Partie.Etat.PAUSE) {
            return "Pause";
        }
        Phase phase = reglages.phaseCourante(jour);
        return phase == null ? "Préparation" : phase.getNom();
    }
}
