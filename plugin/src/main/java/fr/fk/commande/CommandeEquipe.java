package fr.fk.commande;

import fr.fk.Equipe;
import fr.fk.FallenKingdoms;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

abstract class CommandeEquipe implements SousCommande {

    protected final FallenKingdoms plugin;

    protected CommandeEquipe(FallenKingdoms plugin) {
        this.plugin = plugin;
    }

    protected Equipe equipe(CommandSender sender, String id) {
        Equipe equipe = plugin.getReglages().getEquipe(id);
        if (equipe == null) {
            plugin.getMessages().envoyer(sender, "equipe-inconnue",
                    "equipe", id, "equipes", String.join(", ", nomsEquipes()));
        }
        return equipe;
    }

    protected Player joueur(CommandSender sender) {
        if (sender instanceof Player) {
            return (Player) sender;
        }
        plugin.getMessages().envoyer(sender, "joueur-requis");
        return null;
    }

    protected void envoyerUsage(CommandSender sender) {
        plugin.getMessages().envoyer(sender, "usage", "usage", usage());
    }

    protected List<String> nomsEquipes() {
        return new ArrayList<>(plugin.getReglages().getEquipes().keySet());
    }
}
