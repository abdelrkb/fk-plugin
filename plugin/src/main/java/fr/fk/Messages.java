package fr.fk;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public class Messages {

    private final FallenKingdoms plugin;

    public Messages(FallenKingdoms plugin) {
        this.plugin = plugin;
    }

    public void envoyer(CommandSender cible, String cle, String... variables) {
        String prefixe = plugin.getConfig().getString("prefixe");
        String texte = plugin.getConfig().getString("messages." + cle);
        texte = ChatColor.translateAlternateColorCodes('&', prefixe + texte);
        for (int i = 0; i < variables.length; i += 2) {
            texte = texte.replace("{" + variables[i] + "}", variables[i + 1]);
        }
        cible.sendMessage(texte);
    }
}
