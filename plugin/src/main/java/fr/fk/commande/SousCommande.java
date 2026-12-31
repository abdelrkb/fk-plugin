package fr.fk.commande;

import org.bukkit.command.CommandSender;

import java.util.Collections;
import java.util.List;

public interface SousCommande {

    String usage();

    String description();

    void executer(CommandSender sender, String[] args);

    default boolean reserveeAdmin() {
        return true;
    }

    default List<String> completer(CommandSender sender, String[] args) {
        return Collections.emptyList();
    }
}
