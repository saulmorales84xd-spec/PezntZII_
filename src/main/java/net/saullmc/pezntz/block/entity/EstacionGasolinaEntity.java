package net.saullmc.pezntz.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.saullmc.pezntz.block.custom.EstacionGasolina;
import net.saullmc.pezntz.item.custom.BidonGasolina;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;

public class EstacionGasolinaEntity extends BlockEntity implements GeoBlockEntity {

    public static final boolean SONIDO_AL_LLENAR = true;

    public static final boolean SONIDO_AL_RECARGARSE = true;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int gasolina = EstacionGasolina.CAPACIDAD;

    private long recargaEn = -1L;

    public EstacionGasolinaEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ESTACION_GASOLINA.get(), pos, state);
    }

    public int getGasolina() {
        return this.gasolina;
    }

    public boolean estaRecargando() {
        return this.recargaEn >= 0L;
    }

    public int getTicksRestantes() {
        if (!estaRecargando() || this.level == null) return 0;
        return (int) Math.max(0L, this.recargaEn - this.level.getGameTime());
    }

    public void llenarBidon(ServerPlayer jugador, ItemStack bidon) {
        if (this.level == null) return;

        if (estaRecargando() || this.gasolina <= 0) {
            EstacionGasolina.aviso(jugador, EstacionGasolina.TEXTO_ESTACION_VACIA, EstacionGasolina.COLOR_ESTACION_VACIA);
            return;
        }

        int enBidon = BidonGasolina.getGasolina(bidon);
        if (enBidon >= BidonGasolina.CAPACIDAD) {
            EstacionGasolina.aviso(jugador, EstacionGasolina.TEXTO_BIDON_LLENO, EstacionGasolina.COLOR_BIDON_LLENO);
            return;
        }

        int pasa = Math.min(EstacionGasolina.GASOLINA_POR_TOQUE,
                Math.min(BidonGasolina.CAPACIDAD - enBidon, this.gasolina));

        BidonGasolina.setGasolina(bidon, enBidon + pasa);
        this.gasolina -= pasa;

        if (SONIDO_AL_LLENAR) {
            float lleno = (enBidon + pasa) / (float) BidonGasolina.CAPACIDAD;
            this.level.playSound(null, this.worldPosition, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS,
                    0.35F, 0.8F + lleno * 0.6F);
        }

        if (this.gasolina <= 0) {
            this.gasolina = 0;
            this.recargaEn = this.level.getGameTime() + EstacionGasolina.ticksRecarga();
            EstacionGasolina.aviso(jugador, EstacionGasolina.TEXTO_ESTACION_VACIA, EstacionGasolina.COLOR_ESTACION_VACIA);
        } else if (BidonGasolina.estaLleno(bidon)) {
            EstacionGasolina.aviso(jugador, EstacionGasolina.TEXTO_BIDON_LLENO, EstacionGasolina.COLOR_BIDON_LLENO);
        }

        sincronizar();
    }

    public void tick() {
        if (this.level == null || this.level.isClientSide()) return;
        if (!estaRecargando()) return;
        if (this.level.getGameTime() < this.recargaEn) return;

        this.gasolina = EstacionGasolina.CAPACIDAD;
        this.recargaEn = -1L;

        if (SONIDO_AL_RECARGARSE) {
            this.level.playSound(null, this.worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F);
        }

        sincronizar();
    }

    private void sincronizar() {
        setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(this.worldPosition.offset(-2, 0, -2), this.worldPosition.offset(3, 4, 3));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Gasolina", this.gasolina);
        tag.putLong("RecargaEn", this.recargaEn);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.gasolina = tag.contains("Gasolina") ? tag.getInt("Gasolina") : EstacionGasolina.CAPACIDAD;
        this.recargaEn = tag.contains("RecargaEn") ? tag.getLong("RecargaEn") : -1L;
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}