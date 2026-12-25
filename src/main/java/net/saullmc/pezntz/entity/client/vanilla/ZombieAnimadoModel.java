package net.saullmc.pezntz.entity.client.vanilla;

import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.monster.Zombie;

public class ZombieAnimadoModel<T extends Zombie> extends ZombieModel<T> {

    public ZombieAnimadoModel(ModelPart raiz) {
        super(raiz);
    }

    @Override
    public void setupAnim(T zombie, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                          float headPitch) {
        super.setupAnim(zombie, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        AnimacionZombie.animar(this, zombie, limbSwing, limbSwingAmount, ageInTicks);
    }
}