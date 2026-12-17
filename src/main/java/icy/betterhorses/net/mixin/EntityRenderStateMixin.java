package icy.betterhorses.net.mixin;

import icy.betterhorses.net.client.render.BhRenderEntity;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** 1.21.4 port: see {@link BhRenderEntity}. */
@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements BhRenderEntity {

    @Unique private @Nullable Entity bh$entity;
    @Unique private float bh$partialTick;

    @Override
    public @Nullable Entity bh$entity() {
        return this.bh$entity;
    }

    @Override
    public float bh$partialTick() {
        return this.bh$partialTick;
    }

    @Override
    public void bh$set(@Nullable Entity entity, float partialTick) {
        this.bh$entity = entity;
        this.bh$partialTick = partialTick;
    }
}
