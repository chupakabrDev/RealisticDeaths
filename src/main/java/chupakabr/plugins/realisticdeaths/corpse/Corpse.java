package chupakabr.plugins.realisticdeaths.corpse;

import chupakabr.plugins.realisticdeaths.configuration.GeneralConfig;
import chupakabr.plugins.util.ChupakabrPlugin;
import chupakabr.plugins.util.configuration.ConfigHelper;
import lombok.SneakyThrows;
import lombok.val;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.entity.Pose;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@SuppressWarnings("UnstableApiUsage")
public class Corpse extends BukkitRunnable implements Listener {
    private static final List<EntityRemoveEvent.Cause> removeReason = List.of(EntityRemoveEvent.Cause.OUT_OF_WORLD, EntityRemoveEvent.Cause.DEATH);
    public static final NamespacedKey INVENTORY_KEY = new NamespacedKey(ChupakabrPlugin.getInstance(), "corpse_inventory");
    public static final NamespacedKey TIMER_KEY = new NamespacedKey(ChupakabrPlugin.getInstance(), "corpse_timer");
    public static final NamespacedKey HEALTH_KEY = new NamespacedKey(ChupakabrPlugin.getInstance(), "corpse_health");

    @NotNull
    private final Mannequin corpse;
    private final List<InventoryView> views = new ArrayList<>();
    private final GeneralConfig cfg = ConfigHelper.getConfig(GeneralConfig.class);

    public Corpse(@NotNull Mannequin corpse) {
        this.corpse = corpse;
        register();
    }

    public Corpse(@NotNull Player pl) {
        val location = pl.getLocation();

        corpse = location.getWorld().spawn(location, Mannequin.class, mannequin -> {
            mannequin.setDescription(null);
            mannequin.setCustomNameVisible(true);
            mannequin.setProfile(CorpseUtils.getSkinProfile(pl));
            mannequin.customName(Component.text(pl.getName()));

            mannequin.setInvulnerable(true);
            mannequin.setPose(Pose.SWIMMING);
            mannequin.setVelocity(pl.getVelocity());

            val mannequinEquipment = mannequin.getEquipment();
            val plEquipment = pl.getEquipment();

            mannequinEquipment.setItemInOffHand(CorpseUtils.check(plEquipment.getItemInOffHand()));
            mannequinEquipment.setItemInMainHand(CorpseUtils.check(plEquipment.getItemInMainHand()));
            mannequinEquipment.setArmorContents(CorpseUtils.check(plEquipment.getArmorContents()));
        });

        saveInventory(pl.getInventory());
        register();
    }

    private void register() {
        Bukkit.getPluginManager().registerEvents(this, ChupakabrPlugin.getInstance());
        runTaskTimer(ChupakabrPlugin.getInstance(), 0, 1);
    }

    public void openCorpseInventory(Player pl) {
        val inventory = retrieveInventory();
        val invName = Component.text("Труп ").children(List.of(Objects.requireNonNull(corpse.customName())));

        val inv = Bukkit.createInventory(null, 9 * 4, invName);
        inv.setContents(inventory);

        views.add(pl.openInventory(inv));
    }

    public void update() {
        val inventory = retrieveInventory();
        val equipment = corpse.getEquipment();

        val isEquipEmpty = Stream.of(
                        Arrays.stream(inventory),
                        Arrays.stream(equipment.getArmorContents()),
                        Stream.of(equipment.getItemInMainHand(), equipment.getItemInOffHand())
                )
                .flatMap(s -> s)
                .allMatch(ItemStack::isEmpty);

        if (isEquipEmpty)
            cancel();
    }

    @EventHandler
    public void onCorpseClick(PlayerInteractAtEntityEvent event) {
        val pl = event.getPlayer();

        if (event.getRightClicked() != corpse || event.getHand() == EquipmentSlot.HAND || pl.getGameMode() == GameMode.SPECTATOR)
            return;


        if (pl.isSneaking()) {
            val plEquipment = pl.getEquipment();
            val corpseEquipment = corpse.getEquipment();

            for (val slot : EquipmentSlot.values()) {
                if (corpseEquipment.getItem(slot).isEmpty()) continue;
                val item = corpseEquipment.getItem(slot);

                if (slot == EquipmentSlot.HAND || !plEquipment.getItem(slot).isEmpty()) {
                    pl.give(item);
                } else {
                    plEquipment.setItem(slot, item);
                }

                corpseEquipment.setItem(slot, null);
                update();
                break;
            }

            return;
        }

        openCorpseInventory(pl);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onCloseInventory(InventoryCloseEvent event) {
        onCloseView(event.getView());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        onCloseView(event.getPlayer().getOpenInventory());
    }

    @EventHandler
    public void onLeave(PlayerQuitEvent event) {
        onCloseView(event.getPlayer().getOpenInventory());
    }

    @EventHandler
    public void onRemove(EntityRemoveEvent event) {
        if (event.getEntity() != corpse)
            return;

        if (removeReason.contains(event.getCause()) || (event.getCause() == EntityRemoveEvent.Cause.PLUGIN && !isCancelled()))
            cancel();
    }

    @Override
    public void run() {
        if (!corpse.isValid()) {
            cancel();
            return;
        }

        if (corpse.isInLava() && cfg.isCorpseLavaDamage()) {
            decrementHealth();
        }

        if (getTimer() <= 0 || getHealth() < 1) {
            cancel();

            val inventory = retrieveInventory();
            val equipment = corpse.getEquipment();

            Stream.of(
                            Arrays.stream(inventory),
                            Arrays.stream(equipment.getArmorContents()),
                            Stream.of(equipment.getItemInMainHand(), equipment.getItemInOffHand())
                    )
                    .flatMap(s -> s)
                    .forEach(item -> corpse.getWorld().dropItemNaturally(corpse.getLocation(), item));
        } else {
            decrementTimer();
        }
    }

    @Override
    public synchronized void cancel() throws IllegalStateException {
        super.cancel();
        HandlerList.unregisterAll(this);

        for (val next : views) {
            next.close();
            saveInventory(next.getTopInventory().getContents());
        }

        views.clear();
        corpse.remove();
    }

    private int getTimer() {
        val data = corpse.getPersistentDataContainer().get(TIMER_KEY, PersistentDataType.INTEGER);
        if (data == null) {
            corpse.getPersistentDataContainer().set(TIMER_KEY, PersistentDataType.INTEGER, cfg.getCorpseLifetime());
            return getTimer();
        }

        return data;
    }

    private int getHealth() {
        val data = corpse.getPersistentDataContainer().get(HEALTH_KEY, PersistentDataType.INTEGER);
        if (data == null) {
            corpse.getPersistentDataContainer().set(HEALTH_KEY, PersistentDataType.INTEGER, cfg.getCorpseLifetime());
            return getHealth();
        }

        return data;
    }

    private void decrementTimer() {
        corpse.getPersistentDataContainer().set(TIMER_KEY, PersistentDataType.INTEGER, getTimer() - 1);
    }

    private void decrementHealth() {
        corpse.getPersistentDataContainer().set(HEALTH_KEY, PersistentDataType.INTEGER, getHealth() - 1);
    }

    private void onCloseView(InventoryView view) {
        if (!views.contains(view))
            return;

        val contents = view.getTopInventory().getContents();
        saveInventory(contents);
        views.remove(view);
        update();
    }

    @SneakyThrows
    @NotNull
    private ItemStack[] retrieveInventory() {
        val data = corpse.getPersistentDataContainer().get(INVENTORY_KEY, PersistentDataType.STRING);
        if (data == null)
            return new ItemStack[0];

        return CorpseUtils.deserialize(data);
    }

    @SneakyThrows
    private void saveInventory(ItemStack @NotNull [] items) {
        corpse.getPersistentDataContainer().set(INVENTORY_KEY, PersistentDataType.STRING, CorpseUtils.serialize(items));
    }

    private void saveInventory(@NotNull PlayerInventory inv) {
        val contents = Arrays.copyOf(inv.getContents(), 36);
        contents[inv.getHeldItemSlot()] = null;

        saveInventory(contents);
    }

}
