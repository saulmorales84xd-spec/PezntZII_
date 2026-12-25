package net.saullmc.pezntz.block;

import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.block.custom.*;
import net.saullmc.pezntz.item.ModItems;
import net.saullmc.pezntz.item.custom.EstacionGasolinaBlockItem;
import net.saullmc.pezntz.item.custom.PrensaBlockItem;

import java.util.function.Function;
import java.util.function.Supplier;

public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, PezntZMod.MOD_ID);

    public static final RegistryObject<Block> BLOQUE_AZUFRE_1 = registerBlock("bloque_azufre_1",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BLOQUE_AZUFRE_2 = registerBlock("bloque_azufre_2",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BLOQUE_AZUFRE_3 = registerBlock("bloque_azufre_3",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> MINERAL_AZUFRE = registerBlock("mineral_azufre",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> STONE_QUARTZ = registerBlock("stone_quartz",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> DEEPSLATE_QUARTZ = registerBlock("deepslate_quartz",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> STONE_TITANIUM = registerBlock("stone_titanium",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> DEEPSLATE_TITANIUM = registerBlock("deepslate_titanium",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> METEORITO = registerBlock("meteorito",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> METEORITO_PEZNSINITA = registerBlock("meteorito_peznsinita",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> PEZNSINITA_BLOCK = registerBlock("peznsinita_block",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_1 = registerBlock("bricks_1",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_2 = registerBlock("bricks_2",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_3 = registerBlock("bricks_3",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_4 = registerBlock("bricks_4",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_5 = registerBlock("bricks_5",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_6 = registerBlock("bricks_6",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_7 = registerBlock("bricks_7",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_8 = registerBlock("bricks_8",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_9 = registerBlock("bricks_9",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_10 = registerBlock("bricks_10",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_11 = registerBlock("bricks_11",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_12 = registerBlock("bricks_12",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_13 = registerBlock("bricks_13",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_14 = registerBlock("bricks_14",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_15 = registerBlock("bricks_15",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_16 = registerBlock("bricks_16",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_17 = registerBlock("bricks_17",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_18 = registerBlock("bricks_18",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_19 = registerBlock("bricks_19",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_20 = registerBlock("bricks_20",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_21 = registerBlock("bricks_21",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> BRICKS_22 = registerBlock("bricks_22",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> PLANKS_1 = registerBlock("planks_1",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.OAK_WOOD)));

    public static final RegistryObject<Block> WALL_1 = registerBlock("wall_1",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> WALL_2 = registerBlock("wall_2",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> WALL_3 = registerBlock("wall_3",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> WALL_4 = registerBlock("wall_4",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> WALL_5 = registerBlock("wall_5",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> WALL_6 = registerBlock("wall_6",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> WALL_7 = registerBlock("wall_7",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> WALL_8 = registerBlock("wall_8",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> WALL_9 = registerBlock("wall_9",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> WALL_10 = registerBlock("wall_10",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> WALL_11 = registerBlock("wall_11",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE)));

    public static final RegistryObject<Block> PRENSA = registerBlockConItemPropio("prensa",
            () -> new Prensa(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).noOcclusion()),
            bloque -> () -> new PrensaBlockItem(bloque.get(), new Item.Properties()));

    public static final RegistryObject<Block> GAS_STATION = registerBlockConItemPropio("gas_station",
            () -> new EstacionGasolina(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).noOcclusion()
                    .pushReaction(PushReaction.BLOCK)),
            bloque -> () -> new EstacionGasolinaBlockItem(bloque.get(), new Item.Properties()));

    public static final RegistryObject<Block> BARRIL_1 = registerBlock("barril_1",
            () -> new Cajon(BlockBehaviour.Properties.of().strength(0.6F, 6.0F).sound(SoundType.METAL).noOcclusion()));

    public static final RegistryObject<Block> BARRIL_2 = registerBlock("barril_2",
            () -> new Cajon(BlockBehaviour.Properties.of().strength(0.6F, 6.0F).sound(SoundType.METAL).noOcclusion()));

    public static final RegistryObject<Block> CAJA_1 = registerBlock("caja_1",
            () -> new Caja1(BlockBehaviour.Properties.copy(Blocks.WHITE_WOOL).strength(0.2f).noOcclusion()));

    public static final RegistryObject<Block> CAJA_2 = registerBlock("caja_2",
            () -> new Caja2(BlockBehaviour.Properties.copy(Blocks.WHITE_WOOL).strength(0.2f).noOcclusion()));

    public static final RegistryObject<Block> CAJA_3 = registerBlock("caja_3",
            () -> new Caja2(BlockBehaviour.Properties.copy(Blocks.WHITE_WOOL).strength(0.2f).noOcclusion()));

    public static final RegistryObject<Block> CAJA_4 = registerBlock("caja_4",
            () -> new Caja2(BlockBehaviour.Properties.copy(Blocks.WHITE_WOOL).strength(0.2f).noOcclusion()));

    public static final RegistryObject<Block> CAJA_5 = registerBlock("caja_5",
            () -> new Caja2(BlockBehaviour.Properties.copy(Blocks.WHITE_WOOL).strength(0.2f).noOcclusion()));

    public static final RegistryObject<Block> ARMARIO_IZQ = registerBlock("armario_izq",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.OAK_WOOD).noOcclusion().strength(-1f), BloqueContenedor.ALTO));

    public static final RegistryObject<Block> ARMARIO_DER = registerBlock("armario_der",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.OAK_WOOD).noOcclusion().strength(-1f), BloqueContenedor.ALTO));

    public static final RegistryObject<Block> CAJON_COCINA_IZQ = registerBlock("cajon_cocina_izq",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).noOcclusion().strength(-1f), BloqueContenedor.COMPLETO));

    public static final RegistryObject<Block> CAJON_COCINA_DER = registerBlock("cajon_cocina_der",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).noOcclusion().strength(-1f), BloqueContenedor.COMPLETO));

    public static final RegistryObject<Block> ENCIMERA = registerBlock("encimera",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).noOcclusion().strength(-1f), BloqueContenedor.COMPLETO));

    public static final RegistryObject<Block> CAJON_DOBLE = registerBlock("cajon_doble",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).noOcclusion().strength(-1f), BloqueContenedor.COMPLETO));

    public static final RegistryObject<Block> CAJON_TRIPLE = registerBlock("cajon_triple",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).noOcclusion().strength(-1f), BloqueContenedor.COMPLETO));

    public static final RegistryObject<Block> ESPEJO = registerBlock("espejo",
            () -> new Espejo(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1f).noOcclusion()));

    public static final RegistryObject<Block> LOCKER = registerBlock("locker",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1f).noOcclusion(), BloqueContenedor.ALTO));

    public static final RegistryObject<Block> LOCKER_ABIERTO = registerBlock("locker_abierto",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1f).noOcclusion(), BloqueContenedor.ALTO));

    public static final RegistryObject<Block> LOCKER_BAJO = registerBlock("locker_bajo",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1f), BloqueContenedor.COMPLETO));

    public static final RegistryObject<Block> LOCKER_BAJO_ABIERTO = registerBlock("locker_bajo_abierto",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1f).noOcclusion(), BloqueContenedor.COMPLETO));

    public static final RegistryObject<Block> CAJAS_MILITARES = registerBlock("cajas_militares",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1f).noOcclusion(), BloqueContenedor.COMPLETO));

    public static final RegistryObject<Block> CAJA_MILITAR = registerBlock("caja_militar",
            () -> new CajaMilitar(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1f).noOcclusion()));

    public static final RegistryObject<Block> DROP = registerBlock("drop",
            () -> new Drop(BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F).sound(SoundType.METAL).noOcclusion()));

    public static final RegistryObject<Block> CUERPO_1 = registerBlock("cuerpo_1",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1f).noOcclusion(), BloqueContenedor.PEQUENO));

    public static final RegistryObject<Block> CUERPO_2 = registerBlock("cuerpo_2",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1f).noOcclusion(), BloqueContenedor.PEQUENO));

    public static final RegistryObject<Block> CUERPO_3 = registerBlock("cuerpo_3",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1f).noOcclusion(), BloqueContenedor.PEQUENO));

    public static final RegistryObject<Block> CUERPO_4 = registerBlock("cuerpo_4",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1f).noOcclusion(), BloqueContenedor.BAJO));

    public static final RegistryObject<Block> CUERPO_5 = registerBlock("cuerpo_5",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1f).noOcclusion(), BloqueContenedor.BAJO));

    public static final RegistryObject<Block> CUERPO_6 = registerBlock("cuerpo_6",
            () -> new BloqueContenedor(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1f).noOcclusion(), BloqueContenedor.BAJO));

    public static final RegistryObject<Block> ARBUSTO_ESTIMULANTE = BLOCKS.register("arbusto_estimulante",
            () -> new ArbustoEstimulante(BlockBehaviour.Properties.copy(Blocks.SWEET_BERRY_BUSH)));

    public static final RegistryObject<Block> CADAVER = BLOCKS.register("cadaver",
            () -> new Cadaver(BlockBehaviour.Properties.copy(Blocks.WHITE_WOOL).strength(-1.0F).explosionResistance(1000F).noOcclusion().explosionResistance(3600000.0F)));

    public static final RegistryObject<Block> COFRE_CANDADO = registerBlock("cofre_candado",
            () -> new CofreCandado(BlockBehaviour.Properties.copy(Blocks.CHEST).strength(-1.0F, 3600000.0F).noOcclusion()));

    public static final RegistryObject<Block> MESA = registerBlock("mesa",
            () -> new Mesa(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).strength(-1f).noOcclusion()));

    public static final RegistryObject<Block> SILLA = registerBlock("silla",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).strength(-1f).noOcclusion(),
                    Direction.SOUTH, Mueble.SILLA));

    public static final RegistryObject<Block> HIDRANTE = registerBlock("hidrante",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(-1f).noOcclusion(),
                    Direction.SOUTH, Mueble.HIDRANTE));

    public static final RegistryObject<Block> BOTE_RECICLAJE = registerBlock("bote_reciclaje",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.STONE).strength(-1f).noOcclusion(),
                    Direction.SOUTH, Mueble.BOTE_RECICLAJE));

    public static final RegistryObject<Block> MACETA_ARBUSTO = registerBlock("maceta_arbusto",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.FLOWER_POT).strength(-1f).noOcclusion(),
                    Direction.SOUTH, Mueble.MACETA_ARBUSTO));

    public static final RegistryObject<Block> MACETA_TROPICAL = registerBlock("maceta_tropical",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.FLOWER_POT).strength(-1f).noOcclusion(),
                    Direction.SOUTH, Mueble.MACETA_TROPICAL));

    public static final RegistryObject<Block> CARRITO_COMPRAS = registerBlock("carrito_compras",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.IRON_BARS).strength(-1f).noOcclusion(),
                    Direction.EAST, Mueble.CARRITO));

    public static final RegistryObject<Block> TABLONES_VENTANA = registerBlock("tablones_ventana",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).strength(-1f).noOcclusion(),
                    Direction.SOUTH, Mueble.TABLONES_VENTANA));

    public static final RegistryObject<Block> TARIMA = registerBlock("tarima",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).strength(-1f).noOcclusion(),
                    Direction.SOUTH, Mueble.TARIMA));

    public static final RegistryObject<Block> LLANTAS = registerBlock("llantas",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.BLACK_WOOL).strength(-1f).noOcclusion(),
                    Direction.SOUTH, Mueble.LLANTAS));

    public static final RegistryObject<Block> MACETA_CACTUS = registerBlock("maceta_cactus",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.FLOWER_POT).strength(-1f).noOcclusion(),
                    Direction.SOUTH, Mueble.MACETA_CACTUS));

    public static final RegistryObject<Block> MACETA_SECA = registerBlock("maceta_seca",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.FLOWER_POT).strength(-1f).noOcclusion(),
                    Direction.SOUTH, Mueble.MACETA_SECA));

    public static final RegistryObject<Block> BASURA_LATAS = registerBlock("basura_latas",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.CHAIN).strength(-1f).noOcclusion().noCollission(),
                    Direction.SOUTH, Mueble.BASURA));

    public static final RegistryObject<Block> BASURA_PAPELES = registerBlock("basura_papeles",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.WHITE_CARPET).strength(-1f).noOcclusion().noCollission(),
                    Direction.SOUTH, Mueble.BASURA));

    public static final RegistryObject<Block> BASURA_BOLSA = registerBlock("basura_bolsa",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.BLACK_WOOL).strength(-1f).noOcclusion().noCollission(),
                    Direction.SOUTH, Mueble.BOLSA_BASURA));

    public static final RegistryObject<Block> BASURA_VIDRIOS = registerBlock("basura_vidrios",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.GLASS).strength(-1f).noOcclusion().noCollission(),
                    Direction.SOUTH, Mueble.BASURA));

    public static final RegistryObject<Block> BASURA_ESCOMBRO = registerBlock("basura_escombro",
            () -> new Mueble(BlockBehaviour.Properties.copy(Blocks.GRAVEL).strength(-1f).noOcclusion().noCollission(),
                    Direction.SOUTH, Mueble.BASURA));

    private static <T extends Block> RegistryObject<T> registerBlockConItemPropio(
            String name, Supplier<T> block, Function<RegistryObject<T>, Supplier<Item>> item) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, item.apply(toReturn));
        return toReturn;
    }

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> RegistryObject<Item> registerBlockItem(String name, RegistryObject<T> block) {
        return ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}