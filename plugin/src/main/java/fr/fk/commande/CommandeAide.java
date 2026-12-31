package fr.fk.commande;

import fr.fk.Messages;
import org.bukkit.command.CommandSender;

public class CommandeAide implements SousCommande {

    private final CommandeFK commande;
    private final Messages messages;

    public CommandeAide(CommandeFK commande, Messages messages) {
        this.commande = commande;
        this.messages = messages;
    }

    @Override
    public String usage() {
        return "/fk aide";
    }

    @Override
    public String description() {
        return "affiche cette aide";
    }

    @Override
    public boolean reserveeAdmin() {
        return false;
    }

    @Override
    public void executer(CommandSender sender, String[] args) {
        messages.envoyer(sender, "aide-titre");
        for (SousCommande sousCommande : commande.accessibles(sender)) {
            messages.envoyer(sender, "aide-ligne",
                    "usage", sousCommande.usage(),
                    "description", sousCommande.description());
        }
    }
}
