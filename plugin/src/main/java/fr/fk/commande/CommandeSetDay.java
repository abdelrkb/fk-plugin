package fr.fk.commande;

import fr.fk.FallenKingdoms;
import org.bukkit.command.CommandSender;

public class CommandeSetDay implements SousCommande {

    private final FallenKingdoms plugin;

    public CommandeSetDay(FallenKingdoms plugin) {
        this.plugin = plugin;
    }

    @Override
    public String usage() {
        return "/fk setday <jour>";
    }

    @Override
    public String description() {
        return "force le jour de la partie";
    }

    @Override
    public void executer(CommandSender sender, String[] args) {
        if (args.length != 1 || !args[0].matches("[1-9]\\d{0,2}|1000")) {
            plugin.getMessages().envoyer(sender, "jour-invalide");
            return;
        }
        plugin.getDeroulement().forcerJour(Integer.parseInt(args[0]));
    }
}
