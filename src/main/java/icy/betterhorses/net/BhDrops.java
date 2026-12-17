package icy.betterhorses.net;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/** 1.21.4 port: Entity.spawnAtLocation needs a ServerLevel; on the client it never spawned anything anyway. */
public final class BhDrops {

    private BhDrops() {}

    public static void drop(Entity entity, ItemStack stack) {
        if (entity.level() instanceof ServerLevel level) entity.spawnAtLocation(level, stack);
    }
}
