package icy.betterhorses.net.client.render;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import icy.betterhorses.net.entity.BhBreedHorse;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;
import java.util.function.ToIntFunction;

public class BhTackLayer<T extends BhBreedHorse> extends RenderLayer<LivingEntityRenderState, BhHorseModel<T>> {

    private final BhHorseModel<T> adultModel;
    private final BhHorseModel<T> babyModel;
    private final Function<T, ResourceLocation> textureGetter;
    private final ToIntFunction<T> tint;

    public BhTackLayer(RenderLayerParent<LivingEntityRenderState, BhHorseModel<T>> parent,
                       BhHorseModel<T> adultModel,
                       BhHorseModel<T> babyModel,
                       Function<T, ResourceLocation> textureGetter) {
        this(parent, adultModel, babyModel, textureGetter, entity -> -1);
    }

    public BhTackLayer(RenderLayerParent<LivingEntityRenderState, BhHorseModel<T>> parent,
                       BhHorseModel<T> adultModel,
                       BhHorseModel<T> babyModel,
                       Function<T, ResourceLocation> textureGetter,
                       ToIntFunction<T> tint) {
        super(parent);
        adultModel.matchFrame(parent.getModel());
        this.adultModel = adultModel;
        this.babyModel = babyModel;
        this.textureGetter = textureGetter;
        this.tint = tint;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, LivingEntityRenderState bhState, float bhYRot, float bhXRot) {
        // 1.21.4 port: the entity and partial tick come from the render state (BhRenderEntity)
        T entity = BhRenderEntity.of(bhState);
        if (entity == null) return;
        float partialTick = BhRenderEntity.partialTick(bhState);
        float ageInTicks = bhState.ageInTicks;
        ResourceLocation texture = textureGetter.apply(entity);
        if (texture == null || entity.isInvisible()) return;

        BhHorseModel<T> model = entity.isBaby() ? babyModel : adultModel;
        model.setupAnim(bhState); // 1.21.4 port: copyPropertiesTo/prepareMobModel are gone, the state carries all

        float opacity = BhMountedHorseVisibility.currentOpacity();
        if (opacity <= 0.01F) return;
        RenderType renderType = opacity < 1.0F
                ? RenderType.entityTranslucent(texture)
                : RenderType.entityCutoutNoCull(texture);
        VertexConsumer consumer = buffer.getBuffer(renderType);
        int color = BhMountedHorseVisibility.applyOpacity(tint.applyAsInt(entity), opacity);
        model.renderToBuffer(poseStack, consumer, packedLight,
                LivingEntityRenderer.getOverlayCoords(bhState, 0.0F), color);
    }
}
