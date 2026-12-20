package net.saullmc.pezntz.client.block;

import net.minecraft.resources.ResourceLocation;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.block.entity.EstacionGasolinaEntity;
import software.bernie.geckolib.model.GeoModel;

public class EstacionGasolinaModel extends GeoModel<EstacionGasolinaEntity> {

    private static final ResourceLocation MODELO =
            new ResourceLocation(PezntZMod.MOD_ID, "geo/gas_station.geo.json");

    private static final ResourceLocation TEXTURA =
            new ResourceLocation(PezntZMod.MOD_ID, "textures/block/gas_station.png");

    private static final ResourceLocation ANIMACION =
            new ResourceLocation(PezntZMod.MOD_ID, "animations/gas_station.animation.json");

    @Override
    public ResourceLocation getModelResource(EstacionGasolinaEntity animatable) {
        return MODELO;
    }

    @Override
    public ResourceLocation getTextureResource(EstacionGasolinaEntity animatable) {
        return TEXTURA;
    }

    @Override
    public ResourceLocation getAnimationResource(EstacionGasolinaEntity animatable) {
        return ANIMACION;
    }
}