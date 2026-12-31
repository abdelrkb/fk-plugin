package fr.fk.ecoute;

import fr.fk.FallenKingdoms;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.Potion;
import org.bukkit.potion.PotionEffect;
import org.bukkit.projectiles.ProjectileSource;

import java.util.Collection;
import java.util.Map;

public class Nerfs implements Listener {

    private static final int BIT_JETABLE = 0x4000;
    private static final int RESULTAT_ENCLUME = 2;

    private final FallenKingdoms plugin;

    public Nerfs(FallenKingdoms plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onEnchant(EnchantItemEvent event) {
        Map<Enchantment, Integer> prevus = event.getEnchantsToAdd();
        Map<Enchantment, Integer> permis = plugin.getReglages().plafonner(prevus, event.getItem().getType());
        if (permis.equals(prevus)) {
            return;
        }
        if (permis.isEmpty()) {
            permis.put(Enchantment.DURABILITY, 1);
        }
        prevus.clear();
        prevus.putAll(permis);
        plugin.getMessages().envoyer(event.getEnchanter(), "enchantement-plafonne");
    }

    @EventHandler(ignoreCancelled = true)
    public void onAnvil(InventoryClickEvent event) {
        ItemStack resultat = event.getCurrentItem();
        if (event.getInventory().getType() != InventoryType.ANVIL || event.getRawSlot() != RESULTAT_ENCLUME
                || resultat == null || resultat.getType() == Material.AIR) {
            return;
        }
        Map<Enchantment, Integer> enchantements = resultat.getItemMeta() instanceof EnchantmentStorageMeta
                ? ((EnchantmentStorageMeta) resultat.getItemMeta()).getStoredEnchants()
                : resultat.getEnchantments();
        if (!plugin.getReglages().plafonner(enchantements, resultat.getType()).equals(enchantements)) {
            event.setCancelled(true);
            plugin.getMessages().envoyer(event.getWhoClicked(), "enchantement-interdit");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBrew(BrewEvent event) {
        ItemStack ingredient = event.getContents().getIngredient();
        if (ingredient != null && !plugin.getReglages().ingredientAutorise(ingredient.getType())) {
            event.setCancelled(true);
            for (HumanEntity joueur : event.getContents().getViewers()) {
                plugin.getMessages().envoyer(joueur, "brassage-interdit");
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        if (estPotionInterdite(event.getItem())) {
            event.setCancelled(true);
            plugin.getMessages().envoyer(event.getPlayer(), "potion-interdite");
        } else if (estNotchInterdite(event.getItem())) {
            event.setCancelled(true);
            plugin.getMessages().envoyer(event.getPlayer(), "notch-interdite");
        }
    }

    @EventHandler
    public void onThrow(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        boolean clicDroit = event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK;
        if (clicDroit && item != null && (item.getDurability() & BIT_JETABLE) != 0 && estPotionInterdite(item)) {
            event.setUseItemInHand(Event.Result.DENY);
            event.getPlayer().updateInventory();
            plugin.getMessages().envoyer(event.getPlayer(), "potion-interdite");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onSplash(PotionSplashEvent event) {
        ProjectileSource lanceur = event.getPotion().getShooter();
        boolean lanceeParUnMob = lanceur instanceof LivingEntity && !(lanceur instanceof Player);
        if (!lanceeParUnMob && estPotionInterdite(event.getPotion().getItem())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onCraft(PrepareItemCraftEvent event) {
        if (estNotchInterdite(event.getInventory().getResult())) {
            event.getInventory().setResult(null);
        }
    }

    private boolean estNotchInterdite(ItemStack item) {
        return item != null && item.getType() == Material.GOLDEN_APPLE && item.getDurability() == 1
                && !plugin.getReglages().pommeDeNotchAutorisee();
    }

    private boolean estPotionInterdite(ItemStack item) {
        if (item.getType() != Material.POTION) {
            return false;
        }
        PotionMeta meta = (PotionMeta) item.getItemMeta();
        Collection<PotionEffect> effets = meta.hasCustomEffects()
                ? meta.getCustomEffects()
                : Potion.getBrewer().getEffectsFromDamage(item.getDurability());
        for (PotionEffect effet : effets) {
            if (!plugin.getReglages().potionAutorisee(effet.getType().getName(), effet.getAmplifier() + 1)) {
                return true;
            }
        }
        return false;
    }
}
