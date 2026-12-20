package net.saullmc.pezntz.client.item;

import net.minecraft.resources.ResourceLocation;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.item.custom.EstacionGasolinaBlockItem;
import software.bernie.geckolib.model.GeoModel;

public class EstacionGasolinaItemModel extends GeoModel<EstacionGasolinaBlockItem> {

    private static final ResourceLocation MODELO =
            new ResourceLocation(PezntZMod.MOD_ID, "geo/gas_station.geo.json");

    private static final ResourceLocation TEXTURA =
            new ResourceLocation(PezntZMod.MOD_ID, "textures/block/gas_station.png");

    private static final ResourceLocation ANIMACION =
            new ResourceLocation(PezntZMod.MOD_ID, "animations/gas_station.animation.json");

    @Override
    public ResourceLocation getModelResource(EstacionGasolinaBlockItem animatable) {
        return MODELO;
    }

    @Override
    public ResourceLocation getTextureResource(EstacionGasolinaBlockItem animatable) {
        return TEXTURA;
    }

    @Override
    public ResourceLocation getAnimationResource(EstacionGasolinaBlockItem animatable) {
        return ANIMACION;
    }
}