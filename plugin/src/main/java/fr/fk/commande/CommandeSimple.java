package fr.fk.commande;

import org.bukkit.command.CommandSender;

import java.util.function.Consumer;

public class CommandeSimple implements SousCommande {

    private final String usage;
    private final String description;
    private final Consumer<CommandSender> action;

    public CommandeSimple(String usage, String description, Consumer<CommandSender> action) {
        this.usage = usage;
        this.description = description;
        this.action = action;
    }

    @Override
    public String usage() {
        return usage;
    }

    @Override
    public String description() {
        return description;
    }

    @Override
    public void executer(CommandSender sender, String[] args) {
        action.accept(sender);
    }
}
