package net.saullmc.pezntz.recipe;

import com.mojang.logging.LogUtils;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID)
public class BloqueoCrafteos {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static final boolean ACTIVO = true;

    public static final boolean SOLO_MESA_DE_CRAFTEO = true;

    public static final String[] ITEMS_BLOQUEADOS = {
            "minecraft:iron_sword", "minecraft:golden_sword", "minecraft:diamond_sword", "minecraft:stone_sword", "minecraft:wooden_sword", "minecraft:shield",
            "minecraft:fishing_rod", "minecraft:shears", "minecraft:brewing_stand", "minecraft:end_crystal", "minecraft:ender_chest", "minecraft:tripwire_hook",
            "minecraft:dispenser", "minecraft:hopper", "minecraft:minecart", "minecraft:tnt", "minecraft:brush", "minecraft:lead", "minecraft:clock",
            "minecraft:firework_rocket", "minecraft:leather_helmet", "minecraft:leather_chestplate", "minecraft:leather_leggings", "minecraft:leather_boots",
            "minecraft:iron_helmet", "minecraft:iron_chestplate", "minecraft:iron_leggings", "minecraft:iron_boots", "minecraft:golden_helmet",
            "minecraft:golden_chestplate", "minecraft:golden_leggings", "minecraft:golden_boots", "minecraft:diamond_helmet", "minecraft:diamond_chestplate",
            "minecraft:diamond_leggings", "minecraft:diamond_boots", "minecraft:bow", "minecraft:crossbow", "minecraft:arrow", "minecraft:turtle_helmet",
            "minecraft:glass_bottle",

    };

    public static final String[] ARMAS_TACZ_BLOQUEADAS = {
    };

    public static final String[] RECETAS_BLOQUEADAS = {

            "tacz:gun_smith_table","tacz:attachment_workbench", "tacz:ammo_workbench", "tacz:target", "tacz:target_minecart", "tacz:statue",
            "tacz:iron_ammo_box", "tacz:gold_ammo_box", "tacz:diamond_ammo_box"

    };

    private static final ResourceLocation MESA_DE_ARMAS = new ResourceLocation("tacz", "gun_smith_table_crafting");

    private static final String[] ETIQUETAS_TACZ = {"GunId", "AmmoId", "AttachmentId"};

    private static RecipeManager recetas;

    @SubscribeEvent
    public static void alRecargar(AddReloadListenerEvent evento) {
        recetas = evento.getServerResources().getRecipeManager();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void alCargarDatos(TagsUpdatedEvent evento) {
        if (evento.getUpdateCause() != TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) return;
        if (recetas != null) bloquear(recetas, evento.getRegistryAccess());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void alSincronizar(OnDatapackSyncEvent evento) {
        MinecraftServer server = evento.getPlayerList().getServer();
        bloquear(server.getRecipeManager(), server.registryAccess());
    }

    private static void bloquear(RecipeManager manager, RegistryAccess registros) {
        if (!ACTIVO) return;

        Set<ResourceLocation> items = ids(ITEMS_BLOQUEADOS, "minecraft");
        Set<ResourceLocation> armas = ids(ARMAS_TACZ_BLOQUEADAS, "tacz");
        Set<ResourceLocation> ids = ids(RECETAS_BLOQUEADAS, "minecraft");
        if (items.isEmpty() && armas.isEmpty() && ids.isEmpty()) return;

        List<Recipe<?>> quedan = new ArrayList<>();
        int quitadas = 0;

        for (Recipe<?> receta : manager.getRecipes()) {
            if (bloqueada(receta, registros, items, armas, ids)) {
                quitadas++;
            } else {
                quedan.add(receta);
            }
        }

        if (quitadas == 0) return;

        manager.replaceRecipes(quedan);
        LOGGER.info("PezntZ: {} recetas bloqueadas", quitadas);
    }

    private static boolean bloqueada(Recipe<?> receta, RegistryAccess registros, Set<ResourceLocation> items,
                                     Set<ResourceLocation> armas, Set<ResourceLocation> ids) {

        if (ids.contains(receta.getId())) return true;

        ItemStack resultado;
        try {
            resultado = receta.getResultItem(registros);
        } catch (Exception e) {
            return false;
        }
        if (resultado == null || resultado.isEmpty()) return false;

        if (!items.isEmpty()) {
            ResourceLocation tipo = BuiltInRegistries.RECIPE_TYPE.getKey(receta.getType());
            boolean deMesa = receta.getType() == RecipeType.CRAFTING || MESA_DE_ARMAS.equals(tipo);

            if ((deMesa || !SOLO_MESA_DE_CRAFTEO) && items.contains(BuiltInRegistries.ITEM.getKey(resultado.getItem()))) {
                return true;
            }
        }

        if (!armas.isEmpty() && resultado.hasTag()) {
            CompoundTag tag = resultado.getTag();
            for (String clave : ETIQUETAS_TACZ) {
                if (!tag.contains(clave)) continue;

                ResourceLocation id = ResourceLocation.tryParse(tag.getString(clave));
                if (id != null && armas.contains(id)) return true;
            }
        }

        return false;
    }

    private static Set<ResourceLocation> ids(String[] lista, String espacioPorDefecto) {
        Set<ResourceLocation> salida = new HashSet<>();

        for (String texto : lista) {
            if (texto == null || texto.isBlank()) continue;

            String limpio = texto.trim().toLowerCase();
            if (!limpio.contains(":")) limpio = espacioPorDefecto + ":" + limpio;

            ResourceLocation id = ResourceLocation.tryParse(limpio);
            if (id == null) {
                LOGGER.warn("PezntZ: \"{}\" no es un id valido para bloquear", texto);
                continue;
            }
            salida.add(id);
        }

        return salida;
    }
}