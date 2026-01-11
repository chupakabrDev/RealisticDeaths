package chupakabr.plugins.realisticdeaths.corpse;

import lombok.Getter;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.trait.trait.Equipment;
import net.citizensnpcs.api.trait.trait.Inventory;
import net.citizensnpcs.trait.EntityPoseTrait;
import net.citizensnpcs.trait.GameModeTrait;
import net.citizensnpcs.trait.Gravity;
import org.bukkit.GameMode;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

@Getter
public class CorpseManager {
    private final List<NPC> corpses = new ArrayList<>();
    private static CorpseManager instance;

    public static CorpseManager get() {
        if (instance == null) instance = new CorpseManager();

        return instance;
    }

    private CorpseManager() {
        // util
    }

    public void spawnCorpse(Player player) {
        var npc = CitizensAPI.getNPCRegistry().createNPC(EntityType.PLAYER, player.getName());

        Equipment equipmentTrait = npc.getOrAddTrait(Equipment.class);
        equipmentTrait.set(Equipment.EquipmentSlot.BOOTS, check(player.getInventory().getBoots()));
        equipmentTrait.set(Equipment.EquipmentSlot.LEGGINGS, check(player.getInventory().getLeggings()));
        equipmentTrait.set(Equipment.EquipmentSlot.CHESTPLATE, check(player.getInventory().getChestplate()));
        equipmentTrait.set(Equipment.EquipmentSlot.HELMET, check(player.getInventory().getHelmet()));
        equipmentTrait.set(Equipment.EquipmentSlot.OFF_HAND, check(player.getInventory().getItemInOffHand()));

        npc.getOrAddTrait(Inventory.class).setContents(check(player.getInventory().getContents()));
        npc.getOrAddTrait(EntityPoseTrait.class).setPose(EntityPoseTrait.EntityPose.SWIMMING);
        npc.getOrAddTrait(GameModeTrait.class).setGameMode(GameMode.CREATIVE); // чтобы на npc не аргились монстры
        npc.getOrAddTrait(Gravity.class).setHasGravity(true);
        npc.getOrAddTrait(CorpseTrait.class);

        npc.spawn(player.getLocation());
    }

    private ItemStack check(@Nullable ItemStack item) {
        return item == null || item.getEnchantments().containsKey(Enchantment.VANISHING_CURSE) ? null : item;
    }

    private ItemStack[] check(ItemStack @NotNull [] items) {
        for (int i = 0; i < items.length; i++) {
            items[i] = check(items[i]);
        }

        return items;
    }
}
