package net.saullmc.pezntz.mundo;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.data.TormentaData;

import java.util.List;
import java.util.Optional;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID)
public class Tormentas {

    /** true = toda lluvia del juego viene con truenos y rayos. */
    public static final boolean SIEMPRE_CON_TRUENOS = true;

    /** Probabilidad de que una lluvia nueva sea tormenta electrica (0.30 = 30%). */
    public static final float PROBABILIDAD_ELECTRICA = 0.30F;

    /** Cuantas veces mas rayos tiene la tormenta electrica que una normal (5.0 = cinco veces). */
    public static final float MULTIPLICADOR_RAYOS = 5.0F;

    /** Radio alrededor de cada jugador (en chunks) donde caen los rayos extra. */
    public static final int RADIO_RAYOS_CHUNKS = 8;

    /** Duracion de la tormenta electrica que se pone con /pezntz tormenta electrica (segundos). */
    public static final int SEGUNDOS_TORMENTA_COMANDO = 600;

    private static final int PROBABILIDAD_VANILLA = 100000;

    @SubscribeEvent
    public static void alTickNivel(TickEvent.LevelTickEvent evento) {
        if (evento.phase != TickEvent.Phase.END || evento.side != LogicalSide.SERVER) return;
        if (!(evento.level instanceof ServerLevel nivel) || nivel.dimension() != Level.OVERWORLD) return;

        ServerLevelData datos = nivel.getServer().getWorldData().overworldData();
        TormentaData tormenta = TormentaData.get(nivel);

        if (!datos.isRaining()) {
            tormenta.terminar();
            return;
        }

        if (!tormenta.llovia()) {
            tormenta.empezar(nivel.random.nextFloat() < PROBABILIDAD_ELECTRICA);
        }

        if (SIEMPRE_CON_TRUENOS) {
            if (!datos.isThundering()) datos.setThundering(true);
            if (datos.getThunderTime() < datos.getRainTime()) datos.setThunderTime(datos.getRainTime());
        }

        if (tormenta.electrica() && nivel.isThundering()) rayosExtra(nivel);
    }

    /** Empieza una tormenta electrica ya (la usa /pezntz tormenta electrica). */
    public static void empezarTormentaElectrica(ServerLevel nivel, int segundos) {
        nivel.setWeatherParameters(0, Math.max(1, segundos) * 20, true, true);
        TormentaData.get(nivel).empezar(true);
    }

    private static void rayosExtra(ServerLevel nivel) {
        float extra = MULTIPLICADOR_RAYOS - 1.0F;
        if (extra <= 0.0F) return;

        int lado = RADIO_RAYOS_CHUNKS * 2 + 1;
        float probabilidad = extra * lado * lado / PROBABILIDAD_VANILLA;

        for (ServerPlayer jugador : nivel.players()) {
            if (jugador.isSpectator()) continue;
            if (nivel.random.nextFloat() >= probabilidad) continue;

            ChunkPos centro = jugador.chunkPosition();
            int chunkX = centro.x + nivel.random.nextInt(lado) - RADIO_RAYOS_CHUNKS;
            int chunkZ = centro.z + nivel.random.nextInt(lado) - RADIO_RAYOS_CHUNKS;
            if (!nivel.getChunkSource().hasChunk(chunkX, chunkZ)) continue;

            BlockPos objetivo = buscarObjetivo(nivel,
                    nivel.getBlockRandomPos(chunkX * 16, 0, chunkZ * 16, 15));

            Player cercano = nivel.getNearestPlayer(objetivo.getX() + 0.5D, objetivo.getY(), objetivo.getZ() + 0.5D,
                    -1.0D, false);
            if (cercano != jugador) continue;

            if (!nivel.isRainingAt(objetivo)) continue;

            LightningBolt rayo = EntityType.LIGHTNING_BOLT.create(nivel);
            if (rayo == null) continue;

            rayo.moveTo(Vec3.atBottomCenterOf(objetivo));
            nivel.addFreshEntity(rayo);
        }
    }

    /** Igual que el juego: primero un pararrayos cercano, luego algun ser vivo bajo el cielo, si no el suelo. */
    private static BlockPos buscarObjetivo(ServerLevel nivel, BlockPos pos) {
        BlockPos arriba = nivel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos);

        Optional<BlockPos> pararrayos = nivel.getPoiManager().findClosest(
                tipo -> tipo.is(PoiTypes.LIGHTNING_ROD),
                p -> p.getY() == nivel.getHeight(Heightmap.Types.WORLD_SURFACE, p.getX(), p.getZ()) - 1,
                arriba, 128, PoiManager.Occupancy.ANY);
        if (pararrayos.isPresent()) return pararrayos.get().above();

        AABB zona = new AABB(arriba, new BlockPos(arriba.getX(), nivel.getMaxBuildHeight(), arriba.getZ()))
                .inflate(3.0D);
        List<LivingEntity> vivos = nivel.getEntitiesOfClass(LivingEntity.class, zona,
                e -> e.isAlive() && nivel.canSeeSky(e.blockPosition()));
        if (!vivos.isEmpty()) return vivos.get(nivel.random.nextInt(vivos.size())).blockPosition();

        if (arriba.getY() == nivel.getMinBuildHeight() - 1) arriba = arriba.above(2);
        return arriba;
    }
}
