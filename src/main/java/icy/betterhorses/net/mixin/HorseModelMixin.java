package icy.betterhorses.net.mixin;

import icy.betterhorses.net.IHorseData;
import icy.betterhorses.net.client.render.BhMountedHorseVisibility;
import icy.betterhorses.net.client.render.BhRenderEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.AbstractEquineModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractEquineModel.class)
public abstract class HorseModelMixin {

    @Shadow @Final protected ModelPart headParts;

    // 1.21.4 port: setupAnim(entity, ...) -> setupAnim(EquineRenderState); the entity comes from BhRenderEntity
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/EquineRenderState;)V", at = @At("RETURN"))
    private void bh_lowerHeadWhenRidden(EquineRenderState state, CallbackInfo ci) {
        if (!(BhRenderEntity.of(state) instanceof AbstractHorse entity)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null
                && mc.options.getCameraType().isFirstPerson()
                && entity.hasPassenger(mc.player)) {
            this.headParts.xRot = Math.min(this.headParts.xRot + BhMountedHorseVisibility.HEAD_PITCH_OFFSET, 1.5F);
            this.headParts.y += BhMountedHorseVisibility.HEAD_Y_OFFSET;
        }
        this.headParts.zRot = 0.25F * IHorseData.of(entity).bh_getBegTilt(BhRenderEntity.partialTick(state));
    }
}
