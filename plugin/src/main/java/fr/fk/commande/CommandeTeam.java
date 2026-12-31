package fr.fk.commande;

import fr.fk.Equipe;
import fr.fk.FallenKingdoms;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class CommandeTeam extends CommandeEquipe {

    public CommandeTeam(FallenKingdoms plugin) {
        super(plugin);
    }

    @Override
    public String usage() {
        return "/fk team <list | set <joueur> <equipe> | retirer <joueur>>";
    }

    @Override
    public String description() {
        return "gère les équipes";
    }

    @Override
    public void executer(CommandSender sender, String[] args) {
        String action = args.length == 0 ? "" : args[0].toLowerCase();
        if (action.equals("list")) {
            lister(sender);
        } else if (action.equals("set") && args.length == 3) {
            affecter(sender, args[1], args[2]);
        } else if (action.equals("retirer") && args.length == 2) {
            retirer(sender, args[1]);
        } else {
            envoyerUsage(sender);
        }
    }

    private void lister(CommandSender sender) {
        for (Equipe equipe : plugin.getReglages().getEquipes().values()) {
            List<String> noms = new ArrayList<>();
            for (UUID uuid : plugin.getPartie().membres(equipe.getId())) {
                String nom = Bukkit.getOfflinePlayer(uuid).getName();
                noms.add(nom == null ? uuid.toString() : nom);
            }
            plugin.getMessages().envoyer(sender, "equipe-ligne", "equipe", equipe.getNomColore(),
                    "nombre", noms.size(), "joueurs", String.join(", ", noms));
        }
    }

    private void affecter(CommandSender sender, String nom, String idEquipe) {
        OfflinePlayer joueur = trouver(sender, nom);
        Equipe equipe = joueur == null ? null : equipe(sender, idEquipe);
        if (equipe == null) {
            return;
        }
        plugin.getPartie().affecter(joueur.getUniqueId(), equipe.getId());
        appliquer();
        plugin.getMessages().envoyer(sender, "equipe-attribuee", "joueur", joueur.getName(), "equipe", equipe.getNomColore());
        if (joueur.isOnline()) {
            plugin.getMessages().envoyer(joueur.getPlayer(), "equipe-recue", "equipe", equipe.getNomColore());
        }
    }

    private void retirer(CommandSender sender, String nom) {
        OfflinePlayer joueur = trouver(sender, nom);
        if (joueur != null) {
            plugin.getPartie().retirer(joueur.getUniqueId());
            appliquer();
            plugin.getMessages().envoyer(sender, "equipe-retiree", "joueur", joueur.getName());
        }
    }

    private void appliquer() {
        plugin.sauvegarderPartie();
        plugin.getAffichage().rafraichir();
    }

    private OfflinePlayer trouver(CommandSender sender, String nom) {
        Player connecte = Bukkit.getPlayerExact(nom);
        if (connecte != null) {
            return connecte;
        }
        for (OfflinePlayer joueur : Bukkit.getOfflinePlayers()) {
            if (nom.equalsIgnoreCase(joueur.getName())) {
                return joueur;
            }
        }
        plugin.getMessages().envoyer(sender, "joueur-inconnu", "joueur", nom);
        return null;
    }

    @Override
    public List<String> completer(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("list", "set", "retirer");
        }
        if (args.length == 2 && !args[0].equalsIgnoreCase("list")) {
            List<String> noms = new ArrayList<>();
            for (Player joueur : Bukkit.getOnlinePlayers()) {
                noms.add(joueur.getName());
            }
            return noms;
        }
        return args.length == 3 && args[0].equalsIgnoreCase("set") ? nomsEquipes() : Collections.<String>emptyList();
    }
}
