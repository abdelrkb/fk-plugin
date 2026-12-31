package fr.fk.commande;

import fr.fk.Contour;
import fr.fk.Equipe;
import fr.fk.FallenKingdoms;
import fr.fk.Spawn;
import fr.fk.Zone;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CommandeBase extends CommandeEquipe {

    public CommandeBase(FallenKingdoms plugin) {
        super(plugin);
    }

    @Override
    public String usage() {
        return "/fk base <list | tp <equipe> | voir <equipe>>";
    }

    @Override
    public String description() {
        return "liste, visite ou montre les bases";
    }

    @Override
    public void executer(CommandSender sender, String[] args) {
        String action = args.length == 0 ? "" : args[0].toLowerCase();
        if (action.equals("list")) {
            lister(sender);
            return;
        }
        if (args.length != 2 || !action.equals("tp") && !action.equals("voir")) {
            envoyerUsage(sender);
            return;
        }
        Player joueur = joueur(sender);
        Equipe equipe = joueur == null ? null : equipe(sender, args[1]);
        if (equipe == null) {
            return;
        }
        if (action.equals("tp")) {
            Location spawn = plugin.getDeroulement().spawnDe(equipe.getId());
            if (spawn == null) {
                manque(sender, equipe, "spawn");
            } else {
                joueur.teleport(spawn);
            }
            return;
        }
        Zone zone = plugin.getPartie().getZone(equipe.getId());
        if (zone == null) {
            manque(sender, equipe, "base");
        } else {
            Contour.montrer(plugin, joueur, zone);
        }
    }

    private void lister(CommandSender sender) {
        for (Equipe equipe : plugin.getReglages().getEquipes().values()) {
            Zone zone = plugin.getPartie().getZone(equipe.getId());
            Spawn spawn = plugin.getPartie().getSpawn(equipe.getId());
            plugin.getMessages().envoyer(sender, "base-ligne", "equipe", equipe.getNomColore(),
                    "zone", zone == null ? "non définie" : zone,
                    "spawn", spawn == null ? "non défini" : (int) spawn.x + " " + (int) spawn.y + " " + (int) spawn.z);
        }
    }

    private void manque(CommandSender sender, Equipe equipe, String element) {
        plugin.getMessages().envoyer(sender, "base-non-definie", "equipe", equipe.getNomColore(), "element", element);
    }

    @Override
    public List<String> completer(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("list", "tp", "voir");
        }
        return args.length == 2 && !args[0].equalsIgnoreCase("list") ? nomsEquipes() : Collections.<String>emptyList();
    }
}
