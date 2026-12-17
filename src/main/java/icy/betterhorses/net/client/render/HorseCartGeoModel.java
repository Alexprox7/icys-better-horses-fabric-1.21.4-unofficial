package icy.betterhorses.net.client.render;

import icy.betterhorses.net.entity.HorseCartEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class HorseCartGeoModel extends GeoModel<HorseCartEntity> {

    @Override
    public ResourceLocation getModelResource(HorseCartEntity cart, software.bernie.geckolib.renderer.GeoRenderer<HorseCartEntity> bhRenderer) { // 1.21.4 port: + renderer
        return cart.type().model();
    }

    @Override
    public ResourceLocation getTextureResource(HorseCartEntity cart, software.bernie.geckolib.renderer.GeoRenderer<HorseCartEntity> bhRenderer) { // 1.21.4 port: + renderer
        return cart.type().texture();
    }

    @Override
    public ResourceLocation getAnimationResource(HorseCartEntity cart) {
        return cart.type().animation();
    }
}
