package fr.fk.ecoute;

import fr.fk.FallenKingdoms;
import fr.fk.Partie;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class Pause implements Listener {

    private final FallenKingdoms plugin;

    public Pause(FallenKingdoms plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!estFige(event.getPlayer())) {
            return;
        }
        Location de = event.getFrom();
        Location vers = event.getTo();
        if (de.getX() != vers.getX() || de.getZ() != vers.getZ() || vers.getY() > de.getY()) {
            Location bloque = vers.clone();
            bloque.setX(de.getX());
            bloque.setY(Math.min(de.getY(), vers.getY()));
            bloque.setZ(de.getZ());
            event.setTo(bloque);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        annulerSiFige(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        annulerSiFige(event.getPlayer(), event);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDamage(EntityDamageEvent event) {
        boolean parUnJoueur = event instanceof EntityDamageByEntityEvent
                && ((EntityDamageByEntityEvent) event).getDamager() instanceof Player;
        if (enPause() && (event.getEntity() instanceof Player || parUnJoueur)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onExplode(EntityExplodeEvent event) {
        if (enPause()) {
            event.blockList().clear();
        }
    }

    @EventHandler
    public void onHunger(FoodLevelChangeEvent event) {
        if (enPause()) {
            event.setCancelled(true);
        }
    }

    private void annulerSiFige(Player joueur, Cancellable event) {
        if (estFige(joueur)) {
            event.setCancelled(true);
        }
    }

    private boolean estFige(Player joueur) {
        return enPause() && !joueur.hasPermission("fk.admin");
    }

    private boolean enPause() {
        return plugin.getPartie().getEtat() == Partie.Etat.PAUSE;
    }
}
