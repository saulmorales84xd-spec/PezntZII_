package net.saullmc.pezntz.mundo;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.BiomeSpecialEffectsBuilder;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.saullmc.pezntz.PezntZMod;

public record ColoresMundo(HolderSet<Biome> biomas) implements BiomeModifier {

    public static final boolean CAMBIAR_CIELO = true;
    public static final int COLOR_CIELO = 0xB9B9B9;

    public static final boolean CAMBIAR_NIEBLA = true;
    public static final int COLOR_NIEBLA = 0x817770;

    public static final boolean CAMBIAR_PASTO = true;
    public static final int COLOR_PASTO = 0x878254;

    public static final boolean FOLLAJE_DE_PANTANO = false;
    public static final int COLOR_FOLLAJE = 0x6A7039;

    public static final boolean AGUA_DE_PANTANO = true;
    public static final int COLOR_AGUA = 0x617B64;
    public static final int COLOR_AGUA_NIEBLA = 0x232317;

    public static final Codec<ColoresMundo> CODEC = RecordCodecBuilder.create(instancia -> instancia.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(ColoresMundo::biomas)
    ).apply(instancia, ColoresMundo::new));

    @Override
    public void modify(Holder<Biome> bioma, Phase fase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (fase != Phase.AFTER_EVERYTHING || !this.biomas.contains(bioma)) return;

        BiomeSpecialEffectsBuilder efectos = builder.getSpecialEffects();

        if (CAMBIAR_CIELO) efectos.skyColor(COLOR_CIELO);
        if (CAMBIAR_NIEBLA) efectos.fogColor(COLOR_NIEBLA);

        if (CAMBIAR_PASTO) {
            efectos.grassColorOverride(COLOR_PASTO);
            efectos.grassColorModifier(BiomeSpecialEffects.GrassColorModifier.NONE);
        }
        if (FOLLAJE_DE_PANTANO) efectos.foliageColorOverride(COLOR_FOLLAJE);

        if (AGUA_DE_PANTANO) {
            efectos.waterColor(COLOR_AGUA);
            efectos.waterFogColor(COLOR_AGUA_NIEBLA);
        }
    }

    @Override
    public Codec<? extends BiomeModifier> codec() {
        return CODEC;
    }

    @Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class Registro {

        @SubscribeEvent
        public static void alRegistrar(RegisterEvent evento) {
            evento.register(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, ayudante ->
                    ayudante.register(new ResourceLocation(PezntZMod.MOD_ID, "colores_mundo"), CODEC));
        }
    }
}