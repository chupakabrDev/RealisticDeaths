package chupakabr.plugins.realisticdeaths.corpse;

import io.papermc.paper.datacomponent.item.ResolvableProfile;
import lombok.experimental.UtilityClass;
import lombok.val;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.io.*;
import java.util.*;

@SuppressWarnings("UnstableApiUsage")
@UtilityClass
public class CorpseUtils {

    @NotNull
    public String serialize(ItemStack... items) {
        return Base64.getEncoder().encodeToString(ItemStack.serializeItemsAsBytes(items));
    }

    @NotNull
    public ItemStack[] deserialize(String str) {
        val data = Base64.getDecoder().decode(str);

        return ItemStack.deserializeItemsFromBytes(data);
    }

    public ResolvableProfile getSkinProfile(Player p) {
        return ResolvableProfile.resolvableProfile(p.getPlayerProfile());
    }

    public ItemStack check(@Nullable ItemStack item) {
        return item == null || item.getEnchantments().containsKey(Enchantment.VANISHING_CURSE) ? null : item;
    }

    public ItemStack[] check(ItemStack @NotNull [] items) {
        for (int i = 0; i < items.length; i++) {
            items[i] = check(items[i]);
        }

        return items;
    }
}
