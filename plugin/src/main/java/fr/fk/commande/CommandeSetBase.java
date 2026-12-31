package fr.fk.commande;

import fr.fk.Contour;
import fr.fk.Equipe;
import fr.fk.FallenKingdoms;
import fr.fk.Zone;
import fr.fk.ecoute.Selection;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class CommandeSetBase extends CommandeEquipe {

    private final Selection selection;

    public CommandeSetBase(FallenKingdoms plugin, Selection selection) {
        super(plugin);
        this.selection = selection;
    }

    @Override
    public String usage() {
        return "/fk setbase <equipe>";
    }

    @Override
    public String description() {
        return "définit la base avec la sélection (hache en bois)";
    }

    @Override
    public void executer(CommandSender sender, String[] args) {
        if (args.length != 1) {
            envoyerUsage(sender);
            return;
        }
        Player joueur = joueur(sender);
        Equipe equipe = joueur == null ? null : equipe(sender, args[0]);
        if (equipe == null) {
            return;
        }
        Zone zone = selection.zone(joueur);
        if (zone == null) {
            plugin.getMessages().envoyer(sender, "selection-incomplete");
            return;
        }
        String voisine = plugin.getPartie().baseChevauchee(equipe.getId(), zone);
        if (voisine != null) {
            plugin.getMessages().envoyer(sender, "base-chevauche", "equipe", plugin.nomDeBase(voisine));
            return;
        }
        plugin.getPartie().setZone(equipe.getId(), zone);
        plugin.sauvegarderPartie();
        plugin.getMessages().envoyer(sender, "base-definie", "equipe", equipe.getNomColore(), "zone", zone);
        Contour.montrer(plugin, joueur, zone);
    }

    @Override
    public List<String> completer(CommandSender sender, String[] args) {
        return args.length == 1 ? nomsEquipes() : Collections.<String>emptyList();
    }
}
