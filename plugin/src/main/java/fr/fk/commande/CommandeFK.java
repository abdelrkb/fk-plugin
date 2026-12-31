package fr.fk.commande;

import fr.fk.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CommandeFK implements TabExecutor {

    private final Messages messages;
    private final Map<String, SousCommande> sousCommandes = new LinkedHashMap<>();

    public CommandeFK(Messages messages) {
        this.messages = messages;
    }

    public void ajouter(String nom, SousCommande sousCommande) {
        sousCommandes.put(nom, sousCommande);
    }

    public List<SousCommande> accessibles(CommandSender sender) {
        List<SousCommande> resultat = new ArrayList<>();
        for (SousCommande sousCommande : sousCommandes.values()) {
            if (peutUtiliser(sender, sousCommande)) {
                resultat.add(sousCommande);
            }
        }
        return resultat;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String nom = args.length == 0 ? "aide" : args[0].toLowerCase(Locale.ROOT);
        SousCommande sousCommande = sousCommandes.get(nom);
        if (sousCommande == null) {
            messages.envoyer(sender, "commande-inconnue", "commande", args[0]);
        } else if (!peutUtiliser(sender, sousCommande)) {
            messages.envoyer(sender, "pas-la-permission");
        } else {
            sousCommande.executer(sender, sansPremier(args));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> propositions = new ArrayList<>();
        if (args.length == 1) {
            for (Map.Entry<String, SousCommande> entree : sousCommandes.entrySet()) {
                if (peutUtiliser(sender, entree.getValue())) {
                    propositions.add(entree.getKey());
                }
            }
        } else {
            SousCommande sousCommande = sousCommandes.get(args[0].toLowerCase(Locale.ROOT));
            if (sousCommande != null && peutUtiliser(sender, sousCommande)) {
                propositions.addAll(sousCommande.completer(sender, sansPremier(args)));
            }
        }
        return StringUtil.copyPartialMatches(args[args.length - 1], propositions, new ArrayList<String>());
    }

    private boolean peutUtiliser(CommandSender sender, SousCommande sousCommande) {
        return !sousCommande.reserveeAdmin() || sender.hasPermission("fk.admin");
    }

    private String[] sansPremier(String[] args) {
        return args.length == 0 ? args : Arrays.copyOfRange(args, 1, args.length);
    }
}
