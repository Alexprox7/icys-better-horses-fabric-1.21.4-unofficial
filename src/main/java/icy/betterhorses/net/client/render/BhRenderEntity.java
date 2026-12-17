package icy.betterhorses.net.client.render;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * 1.21.4 port: renderers and models now receive an EntityRenderState instead of the entity. Every render state
 * carries the entity and partial tick it was extracted from (filled by EntityRendererExtractMixin), so the
 * original entity-based animation code keeps working unchanged. Valid only during the frame it was extracted in.
 */
public interface BhRenderEntity {

    @Nullable Entity bh$entity();

    float bh$partialTick();

    void bh$set(@Nullable Entity entity, float partialTick);

    @SuppressWarnings("unchecked")
    static <E extends Entity> E of(EntityRenderState state) {
        return (E) ((BhRenderEntity) state).bh$entity();
    }

    static float partialTick(EntityRenderState state) {
        return ((BhRenderEntity) state).bh$partialTick();
    }
}
