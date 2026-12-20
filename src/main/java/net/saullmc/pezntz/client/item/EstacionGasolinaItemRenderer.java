package net.saullmc.pezntz.client.item;

import net.saullmc.pezntz.item.custom.EstacionGasolinaBlockItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class EstacionGasolinaItemRenderer extends GeoItemRenderer<EstacionGasolinaBlockItem> {

    public EstacionGasolinaItemRenderer() {
        super(new EstacionGasolinaItemModel());
    }
}