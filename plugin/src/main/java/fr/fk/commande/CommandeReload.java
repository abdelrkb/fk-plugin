package fr.fk.commande;

import fr.fk.FallenKingdoms;
import org.bukkit.command.CommandSender;

public class CommandeReload implements SousCommande {

    private final FallenKingdoms plugin;

    public CommandeReload(FallenKingdoms plugin) {
        this.plugin = plugin;
    }

    @Override
    public String usage() {
        return "/fk reload";
    }

    @Override
    public String description() {
        return "recharge config.yml";
    }

    @Override
    public void executer(CommandSender sender, String[] args) {
        boolean ok = plugin.rechargerConfig();
        plugin.getMessages().envoyer(sender, ok ? "reload-ok" : "reload-erreur");
    }
}
