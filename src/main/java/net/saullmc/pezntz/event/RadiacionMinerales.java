package net.saullmc.pezntz.event;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.block.ModBlocks;
import net.saullmc.pezntz.effect.ModEffects;

import java.util.Set;
import java.util.function.Predicate;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID)
public class RadiacionMinerales {

    public static final boolean ACTIVO = true;

    public static final int RADIO = 20;

    public static final int TICKS_ENTRE_REVISIONES = 20;

    public static final int NIVEL = 0;

    public static final boolean DURACION_INFINITA = true;

    public static final int SEGUNDOS_SI_NO_ES_INFINITA = 600;

    private static Set<Block> bloques;

    private static Set<Block> bloques() {
        if (bloques == null) {
            bloques = Set.of(
                    ModBlocks.MINERAL_AZUFRE.get(),
                    ModBlocks.STONE_TITANIUM.get(),
                    ModBlocks.DEEPSLATE_TITANIUM.get());
        }
        return bloques;
    }

    @SubscribeEvent
    public static void alTickDelJugador(TickEvent.PlayerTickEvent evento) {
        if (!ACTIVO) return;
        if (evento.phase != TickEvent.Phase.END) return;
        if (!(evento.player instanceof ServerPlayer jugador)) return;
        if (jugador.isSpectator() || !jugador.isAlive()) return;

        int intervalo = Math.max(1, TICKS_ENTRE_REVISIONES);
        if ((jugador.tickCount + jugador.getId()) % intervalo != 0) return;

        if (jugador.hasEffect(ModEffects.RADIACION.get())) return;
        if (ArmaduraBonus.BIOSEGURIDAD_BLOQUEA_RADIACION && ArmaduraBonus.protegeDeRadiacion(jugador)) return;

        if (!hayMineralCerca(jugador.serverLevel(), jugador.blockPosition(), RADIO)) return;

        int duracion = DURACION_INFINITA ? MobEffectInstance.INFINITE_DURATION : SEGUNDOS_SI_NO_ES_INFINITA * 20;
        jugador.addEffect(new MobEffectInstance(ModEffects.RADIACION.get(), duracion, NIVEL, false, true, true));
    }

    public static boolean hayMineralCerca(ServerLevel nivel, BlockPos centro, int radio) {
        Set<Block> buscados = bloques();
        Predicate<BlockState> esMineral = estado -> buscados.contains(estado.getBlock());

        int radioCuadrado = radio * radio;

        int minY = Math.max(nivel.getMinBuildHeight(), centro.getY() - radio);
        int maxY = Math.min(nivel.getMaxBuildHeight() - 1, centro.getY() + radio);
        if (minY > maxY) return false;

        int chunkMinX = (centro.getX() - radio) >> 4;
        int chunkMaxX = (centro.getX() + radio) >> 4;
        int chunkMinZ = (centro.getZ() - radio) >> 4;
        int chunkMaxZ = (centro.getZ() + radio) >> 4;

        for (int cx = chunkMinX; cx <= chunkMaxX; cx++) {
            for (int cz = chunkMinZ; cz <= chunkMaxZ; cz++) {
                LevelChunk chunk = nivel.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;

                LevelChunkSection[] secciones = chunk.getSections();

                for (int sy = minY >> 4; sy <= maxY >> 4; sy++) {
                    int indice = chunk.getSectionIndexFromSectionY(sy);
                    if (indice < 0 || indice >= secciones.length) continue;

                    LevelChunkSection seccion = secciones[indice];
                    if (seccion == null || seccion.hasOnlyAir()) continue;
                    if (!seccion.maybeHas(esMineral)) continue;

                    if (buscarEnSeccion(seccion, cx, sy, cz, centro, radioCuadrado, minY, maxY, esMineral)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private static boolean buscarEnSeccion(LevelChunkSection seccion, int cx, int sy, int cz, BlockPos centro,
                                           int radioCuadrado, int minY, int maxY, Predicate<BlockState> esMineral) {

        int baseX = cx << 4;
        int baseY = sy << 4;
        int baseZ = cz << 4;

        for (int ly = 0; ly < 16; ly++) {
            int y = baseY + ly;
            if (y < minY || y > maxY) continue;
            int dy = y - centro.getY();

            for (int lz = 0; lz < 16; lz++) {
                int dz = baseZ + lz - centro.getZ();
                if (dy * dy + dz * dz > radioCuadrado) continue;

                for (int lx = 0; lx < 16; lx++) {
                    int dx = baseX + lx - centro.getX();
                    if (dx * dx + dy * dy + dz * dz > radioCuadrado) continue;

                    if (esMineral.test(seccion.getBlockState(lx, ly, lz))) return true;
                }
            }
        }

        return false;
    }
}