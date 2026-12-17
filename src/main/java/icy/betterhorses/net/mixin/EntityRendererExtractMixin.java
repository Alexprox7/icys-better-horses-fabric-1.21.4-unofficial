package icy.betterhorses.net.mixin;

import icy.betterhorses.net.client.render.BhRenderEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.21.4 port: remembers which entity each render state was extracted from (see {@link BhRenderEntity}). */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererExtractMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("HEAD"))
    private void bh_rememberEntity(Entity entity, EntityRenderState state, float partialTick, CallbackInfo ci) {
        ((BhRenderEntity) state).bh$set(entity, partialTick);
    }
}
