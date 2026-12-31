package fr.fk.commande;

import fr.fk.FallenKingdoms;
import fr.fk.Partie;
import fr.fk.Phase;
import fr.fk.Tableau;
import org.bukkit.command.CommandSender;

public class CommandeInfos implements SousCommande {

    private final FallenKingdoms plugin;

    public CommandeInfos(FallenKingdoms plugin) {
        this.plugin = plugin;
    }

    @Override
    public String usage() {
        return "/fk infos";
    }

    @Override
    public String description() {
        return "affiche le planning des jours";
    }

    @Override
    public boolean reserveeAdmin() {
        return false;
    }

    @Override
    public void executer(CommandSender sender, String[] args) {
        Partie partie = plugin.getPartie();
        plugin.getMessages().envoyer(sender, "infos-titre", "jour", partie.getJour(),
                "phase", Tableau.nomPhase(plugin.getReglages(), partie.getEtat(), partie.getJour()));
        for (Phase phase : Phase.values()) {
            plugin.getMessages().envoyer(sender, "infos-ligne",
                    "jour", plugin.getReglages().getJour(phase), "phase", phase.getNom());
        }
    }
}
