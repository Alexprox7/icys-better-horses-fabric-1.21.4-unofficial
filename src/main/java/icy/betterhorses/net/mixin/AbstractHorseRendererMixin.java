package icy.betterhorses.net.mixin;

import icy.betterhorses.net.client.render.HorseChestLayer;
import icy.betterhorses.net.client.render.HorseStabilizerLayer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 1.21.4 port: AbstractHorseRenderer<T, S, M> is an AgeableMobRenderer built from (context, adult, baby)
@Mixin(AbstractHorseRenderer.class)
public abstract class AbstractHorseRendererMixin<T extends AbstractHorse, S extends EquineRenderState, M extends EntityModel<? super S>>
        extends AgeableMobRenderer<T, S, M> {

    protected AbstractHorseRendererMixin(EntityRendererProvider.Context context, M adult, M baby, float shadowRadius) {
        super(context, adult, baby, shadowRadius);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void bh_addStabilizerLayer(EntityRendererProvider.Context context, EntityModel<?> adult, EntityModel<?> baby,
                                       CallbackInfo ci) {
        this.addLayer(new HorseStabilizerLayer<>(this));
        this.addLayer(new HorseChestLayer<>(this));
    }
}
