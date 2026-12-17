package icy.betterhorses.net.mixin;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import icy.betterhorses.net.client.render.BhRenderEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import icy.betterhorses.net.BhSiegeTow;
import icy.betterhorses.net.client.render.BhMountedHorseVisibility;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "render(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"))
    private void bh_pushHorseOpacity(LivingEntityRenderState state, // 1.21.4 port: render state
                                     PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                                     CallbackInfo ci) {
        if (BhRenderEntity.of(state) instanceof AbstractHorse horse) {
            BhMountedHorseVisibility.pushOpacity(BhMountedHorseVisibility.getOpacity(horse));
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void bh_popHorseOpacity(LivingEntityRenderState state, // 1.21.4 port: render state
                                    PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                                    CallbackInfo ci) {
        if (BhRenderEntity.of(state) instanceof AbstractHorse) {
            BhMountedHorseVisibility.popOpacity();
        }
    }

    // 1.21.4 port: the passenger check moved to extractRenderState
    @ModifyExpressionValue(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
                           at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isPassenger()Z", ordinal = 0))
    private boolean bh_towedHorseWalks(boolean riding, @Local(argsOnly = true) LivingEntity entity) {
        return riding && !BhSiegeTow.towing(entity.getVehicle());
    }

    @ModifyArg(method = "render(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
               at = @At(value = "INVOKE",
                        target = "Lnet/minecraft/client/model/EntityModel;renderToBuffer(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V"),
               index = 4)
    private int bh_applyOpacityToColor(int color) {
        float opacity = BhMountedHorseVisibility.currentOpacity();
        if (opacity >= 1.0F || opacity <= 0.0F) {
            return color;
        }
        int origAlpha = (color >>> 24) & 0xFF;
        int newAlpha = Math.round(origAlpha * opacity) & 0xFF;
        return (color & 0x00FFFFFF) | (newAlpha << 24);
    }

    @Inject(method = "getRenderType(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;ZZZ)Lnet/minecraft/client/renderer/RenderType;",
            at = @At("RETURN"),
            cancellable = true)
    private void bh_translucentForFadedHorse(LivingEntityRenderState state, boolean bodyVisible, boolean translucent, boolean glowing,
                                             CallbackInfoReturnable<RenderType> cir) {
        if (!(BhRenderEntity.of(state) instanceof AbstractHorse horse)) { // 1.21.4 port: render state
            return;
        }
        float opacity = BhMountedHorseVisibility.getOpacity(horse);
        if (opacity >= 1.0F || opacity <= 0.0F) {
            return;
        }
        @SuppressWarnings("unchecked")
        LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?> self = (LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>) (Object) this;
        cir.setReturnValue(RenderType.entityTranslucent(self.getTextureLocation(state)));
    }
}
