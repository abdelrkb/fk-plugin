package fr.fk.commande;

import fr.fk.Equipe;
import fr.fk.FallenKingdoms;
import fr.fk.Spawn;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class CommandeSetSpawn extends CommandeEquipe {

    public CommandeSetSpawn(FallenKingdoms plugin) {
        super(plugin);
    }

    @Override
    public String usage() {
        return "/fk setspawn <equipe>";
    }

    @Override
    public String description() {
        return "place le spawn de l'équipe à ta position";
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
        plugin.getPartie().setSpawn(equipe.getId(), new Spawn(joueur.getLocation()));
        plugin.sauvegarderPartie();
        plugin.getMessages().envoyer(sender, "spawn-defini", "equipe", equipe.getNomColore());
        if (!equipe.getId().equals(plugin.baseEn(joueur.getLocation().getBlock()))) {
            plugin.getMessages().envoyer(sender, "spawn-hors-base", "equipe", equipe.getNomColore());
        }
    }

    @Override
    public List<String> completer(CommandSender sender, String[] args) {
        return args.length == 1 ? nomsEquipes() : Collections.<String>emptyList();
    }
}
