package net.saullmc.pezntz.entity.client.vanilla;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;
import net.saullmc.pezntz.entity.client.OjosBrillantesLayer;

public class ZombieAnimadoRenderer extends AbstractZombieRenderer<Zombie, ZombieAnimadoModel<Zombie>> {

    public static final ResourceLocation OJOS = OjosBrillantesLayer.textura("zombievanilla/zombie_ojos.png");

    public ZombieAnimadoRenderer(EntityRendererProvider.Context contexto) {
        this(contexto, ModelLayers.ZOMBIE, ModelLayers.ZOMBIE_INNER_ARMOR, ModelLayers.ZOMBIE_OUTER_ARMOR, OJOS);
    }

    protected ZombieAnimadoRenderer(EntityRendererProvider.Context contexto, ModelLayerLocation capa,
                                    ModelLayerLocation armaduraInterior, ModelLayerLocation armaduraExterior,
                                    ResourceLocation ojos) {
        super(contexto,
                new ZombieAnimadoModel<>(contexto.bakeLayer(capa)),
                new ZombieAnimadoModel<>(contexto.bakeLayer(armaduraInterior)),
                new ZombieAnimadoModel<>(contexto.bakeLayer(armaduraExterior)));

        this.addLayer(new OjosBrillantesLayer<>(this, ojos));
    }
}