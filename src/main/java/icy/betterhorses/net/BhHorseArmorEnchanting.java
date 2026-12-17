package icy.betterhorses.net;

import java.util.Map;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantable;

/**
 * 1.21.4 port: replaces AnimalArmorItemMixin (isEnchantable -> true for horse armor). Enchantability is now the
 * ENCHANTABLE component; the values are the 1.21.1 armor material enchantment values the old check relied on.
 */
public final class BhHorseArmorEnchanting {

    private static final Map<Item, Integer> VALUES = Map.of(
            Items.LEATHER_HORSE_ARMOR, 15,
            Items.IRON_HORSE_ARMOR, 9,
            Items.GOLDEN_HORSE_ARMOR, 25,
            Items.DIAMOND_HORSE_ARMOR, 10);

    private BhHorseArmorEnchanting() {}

    public static void init() {
        DefaultItemComponentEvents.MODIFY.register(context -> VALUES.forEach((item, value) ->
                context.modify(item, builder -> builder.set(DataComponents.ENCHANTABLE, new Enchantable(value)))));
    }
}
