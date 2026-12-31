package fr.fk;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public class Messages {

    private final FallenKingdoms plugin;

    public Messages(FallenKingdoms plugin) {
        this.plugin = plugin;
    }

    public String texte(String cle, Object... variables) {
        String texte = ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("messages." + cle));
        for (int i = 0; i < variables.length; i += 2) {
            texte = texte.replace("{" + variables[i] + "}", String.valueOf(variables[i + 1]));
        }
        return texte;
    }

    public void envoyer(CommandSender cible, String cle, Object... variables) {
        cible.sendMessage(prefixe() + texte(cle, variables));
    }

    public void diffuser(String cle, Object... variables) {
        Bukkit.broadcastMessage(prefixe() + texte(cle, variables));
    }

    private String prefixe() {
        return ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("prefixe"));
    }
}
