package fr.fk.ecoute;

import fr.fk.FallenKingdoms;
import fr.fk.Zone;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Selection implements Listener {

    private final FallenKingdoms plugin;
    private final Map<UUID, Location[]> coins = new HashMap<>();

    public Selection(FallenKingdoms plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        Player joueur = event.getPlayer();
        boolean gauche = event.getAction() == Action.LEFT_CLICK_BLOCK;
        if (!gauche && event.getAction() != Action.RIGHT_CLICK_BLOCK
                || event.getMaterial() != Material.WOOD_AXE || !plugin.ignoreLesRegles(joueur)) {
            return;
        }
        event.setCancelled(true);
        Block bloc = event.getClickedBlock();
        int numero = gauche ? 1 : 2;
        coins.computeIfAbsent(joueur.getUniqueId(), id -> new Location[2])[numero - 1] = bloc.getLocation();
        plugin.getMessages().envoyer(joueur, "coin", "numero", numero,
                "position", bloc.getX() + " " + bloc.getY() + " " + bloc.getZ());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        coins.remove(event.getPlayer().getUniqueId());
    }

    public Zone zone(Player joueur) {
        Location[] choix = coins.get(joueur.getUniqueId());
        if (choix == null || choix[0] == null || choix[1] == null || !choix[0].getWorld().equals(choix[1].getWorld())) {
            return null;
        }
        return new Zone(choix[0].getWorld().getName(),
                choix[0].getBlockX(), choix[0].getBlockY(), choix[0].getBlockZ(),
                choix[1].getBlockX(), choix[1].getBlockY(), choix[1].getBlockZ());
    }
}
