package fr.fk.ecoute;

import fr.fk.FallenKingdoms;
import fr.fk.Phase;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class Combat implements Listener {

    private final FallenKingdoms plugin;

    public Combat(FallenKingdoms plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        Player attaquant = attaquant(event.getDamager());
        if (estInterdit(attaquant, event.getEntity())) {
            event.setCancelled(true);
            plugin.getMessages().envoyer(attaquant, "pvp-interdit", "jour", plugin.getReglages().getJour(Phase.PVP));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCombust(EntityCombustByEntityEvent event) {
        if (estInterdit(attaquant(event.getCombuster()), event.getEntity())) {
            event.setCancelled(true);
        }
    }

    private boolean estInterdit(Player attaquant, Entity victime) {
        return attaquant != null && victime instanceof Player && !attaquant.equals(victime)
                && !plugin.estActive(Phase.PVP);
    }

    private Player attaquant(Entity source) {
        Object auteur = source;
        if (source instanceof Projectile) {
            auteur = ((Projectile) source).getShooter();
        } else if (source instanceof TNTPrimed) {
            auteur = ((TNTPrimed) source).getSource();
        } else if (source instanceof Tameable) {
            auteur = ((Tameable) source).getOwner();
        }
        return auteur instanceof Player ? (Player) auteur : null;
    }
}
