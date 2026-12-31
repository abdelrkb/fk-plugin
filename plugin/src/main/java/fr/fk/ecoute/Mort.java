package fr.fk.ecoute;

import fr.fk.Equipe;
import fr.fk.FallenKingdoms;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class Mort implements Listener {

    private final FallenKingdoms plugin;

    public Mort(FallenKingdoms plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player victime = event.getEntity();
        Player tueur = victime.getKiller();
        event.setDeathMessage(tueur == null || tueur.equals(victime)
                ? plugin.getMessages().texte("mort-seul", "victime", nomColore(victime))
                : plugin.getMessages().texte("mort-tue", "victime", nomColore(victime), "tueur", nomColore(tueur)));
    }

    private String nomColore(Player joueur) {
        Equipe equipe = plugin.equipeDe(joueur);
        return (equipe == null ? ChatColor.WHITE : equipe.getCouleur()) + joueur.getName();
    }
}
