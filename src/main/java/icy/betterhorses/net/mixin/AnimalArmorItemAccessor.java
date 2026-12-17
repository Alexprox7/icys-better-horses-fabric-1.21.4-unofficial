package icy.betterhorses.net.mixin;

import net.minecraft.world.item.AnimalArmorItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 1.21.4 port: AnimalArmorItem.getBodyType() was removed, the field is still there. */
@Mixin(AnimalArmorItem.class)
public interface AnimalArmorItemAccessor {
    @Accessor("bodyType")
    AnimalArmorItem.BodyType bh_getBodyType();
}
