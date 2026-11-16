package net.saullmc.pezntz.loot;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Loot de los airdrops: llena TODOS los huecos con estas cosas, repartidas al azar.
 * Cada cantidad sale al azar entre CANTIDAD_MINIMA (del maximo) y el maximo, asi que cada drop es distinto.
 */
public class LootDrop {

    /** false = los drops vuelven a usar la tabla "caja_militar" de TablasLoot. */
    public static final boolean ACTIVO = true;

    /** Lo maximo que puede haber en un solo hueco. */
    public static final int MAXIMO_POR_HUECO = 24;

    /** Cada cosa sale entre esta parte de su maximo y su maximo (0.5 = entre la mitad y el maximo). */
    public static final float CANTIDAD_MINIMA = 0.5F;

    public static final int BOTIQUINES = 4;
    public static final int ARMAS = 3;
    public static final int ACCESORIOS = 4;
    public static final int VENDAS = 16;
    public static final int LINGOTES_HIERRO = 16;
    public static final int LINGOTES_COBRE = 16;
    public static final int LINGOTES_ORO = 10;
    public static final int DIAMANTES = 7;
    public static final int CHATARRA_ELECTRONICA = 3;
    public static final int TUERCAS = 3;
    public static final int RESORTES = 3;
    public static final int CABLES = 5;

    /** Cuantos tipos de bala distintos (sin la del RPG) y cuantas balas de cada tipo como maximo. */
    public static final int TIPOS_MUNICION = 4;
    public static final int MUNICION_POR_TIPO = 60;

    public static final int MUNICION_RPG = 1;

    private record Monton(ItemStack molde, int cantidad) {
    }

    public static void rellenar(Container contenedor, RandomSource azar) {
        contenedor.clearContent();

        List<Monton> montones = new ArrayList<>();

        poner(montones, "pezntz:botiquin", null, cantidad(BOTIQUINES, azar));
        poner(montones, "pezntz:vendas", null, cantidad(VENDAS, azar));
        poner(montones, "minecraft:iron_ingot", null, cantidad(LINGOTES_HIERRO, azar));
        poner(montones, "minecraft:copper_ingot", null, cantidad(LINGOTES_COBRE, azar));
        poner(montones, "minecraft:gold_ingot", null, cantidad(LINGOTES_ORO, azar));
        poner(montones, "minecraft:diamond", null, cantidad(DIAMANTES, azar));
        poner(montones, "pezntz:chatarra_electronica", null, cantidad(CHATARRA_ELECTRONICA, azar));
        poner(montones, "pezntz:tuerca", null, cantidad(TUERCAS, azar));
        poner(montones, "pezntz:resorte", null, cantidad(RESORTES, azar));
        poner(montones, "pezntz:cables", null, cantidad(CABLES, azar));

        for (String calibre : elegir(TablasLoot.CALIBRES, TIPOS_MUNICION, azar)) {
            poner(montones, TablasLoot.ITEM_MUNICION, "{AmmoId:\"tacz:" + calibre + "\"}",
                    cantidad(MUNICION_POR_TIPO, azar));
        }

        poner(montones, TablasLoot.ITEM_MUNICION, "{AmmoId:\"tacz:" + TablasLoot.COHETE_RPG + "\"}", MUNICION_RPG);

        for (String arma : elegir(TablasLoot.ARMAS, ARMAS, azar)) {
            poner(montones, TablasLoot.ITEM_ARMA,
                    "{GunId:\"tacz:" + arma + "\",GunFireMode:\"" + TablasLoot.MODO_DISPARO + "\"}", 1);
        }

        for (String accesorio : elegir(todosLosAccesorios(), ACCESORIOS, azar)) {
            poner(montones, TablasLoot.ITEM_ACCESORIO, "{AttachmentId:\"tacz:" + accesorio + "\"}", 1);
        }

        List<ItemStack> stacks = repartir(montones, contenedor.getContainerSize(), azar);

        Collections.shuffle(stacks, new java.util.Random(azar.nextLong()));

        for (int i = 0; i < stacks.size() && i < contenedor.getContainerSize(); i++) {
            contenedor.setItem(i, stacks.get(i));
        }
    }

    /** Parte cada monton en stacks (maximo MAXIMO_POR_HUECO) y los sigue partiendo hasta llenar todos los huecos. */
    private static List<ItemStack> repartir(List<Monton> montones, int huecos, RandomSource azar) {
        List<ItemStack> stacks = new ArrayList<>();

        for (Monton monton : montones) {
            int limite = Math.max(1, Math.min(MAXIMO_POR_HUECO, monton.molde().getMaxStackSize()));
            int quedan = monton.cantidad();

            while (quedan > 0) {
                int esta = Math.min(limite, quedan);
                stacks.add(monton.molde().copyWithCount(esta));
                quedan -= esta;
            }
        }

        while (stacks.size() < huecos) {
            int total = 0;
            for (ItemStack stack : stacks) total += Math.max(0, stack.getCount() - 1);
            if (total <= 0) break;

            int elegido = azar.nextInt(total);
            for (ItemStack stack : stacks) {
                int peso = stack.getCount() - 1;
                if (peso <= 0) continue;

                if (elegido < peso) {
                    int parte = partir(stack.getCount(), azar);
                    stack.shrink(parte);
                    stacks.add(stack.copyWithCount(parte));
                    break;
                }
                elegido -= peso;
            }
        }

        while (stacks.size() > huecos) stacks.remove(stacks.size() - 1);

        return stacks;
    }

    /** Cuanto se le quita a un stack al partirlo (entre 30% y 70%, nunca 0 ni todo). */
    private static int partir(int cuenta, RandomSource azar) {
        int minimo = Math.max(1, Math.round(cuenta * 0.3F));
        int maximo = Math.max(minimo, Math.min(cuenta - 1, Math.round(cuenta * 0.7F)));
        return minimo + azar.nextInt(maximo - minimo + 1);
    }

    private static int cantidad(int maximo, RandomSource azar) {
        if (maximo <= 1) return Math.max(0, maximo);

        int minimo = Mth.clamp(Math.round(maximo * CANTIDAD_MINIMA), 1, maximo);
        return minimo + azar.nextInt(maximo - minimo + 1);
    }

    private static void poner(List<Monton> montones, String id, String nbt, int cantidad) {
        if (cantidad <= 0) return;

        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        if (item == null || item == Items.AIR) return;

        ItemStack molde = new ItemStack(item);
        if (nbt != null) {
            try {
                molde.setTag(TagParser.parseTag(nbt));
            } catch (CommandSyntaxException e) {
                return;
            }
        }

        montones.add(new Monton(molde, cantidad));
    }

    private static List<String> elegir(String[] opciones, int cuantos, RandomSource azar) {
        List<String> lista = new ArrayList<>(List.of(opciones));
        Collections.shuffle(lista, new java.util.Random(azar.nextLong()));
        return lista.subList(0, Math.min(Math.max(0, cuantos), lista.size()));
    }

    private static String[] todosLosAccesorios() {
        List<String> todos = new ArrayList<>();
        Collections.addAll(todos, TablasLoot.EMPUNADURAS);
        Collections.addAll(todos, TablasLoot.CULATAS);
        Collections.addAll(todos, TablasLoot.CANIONES);
        Collections.addAll(todos, TablasLoot.MIRAS);
        Collections.addAll(todos, TablasLoot.LASERES);
        Collections.addAll(todos, TablasLoot.CARGADORES);
        return todos.toArray(new String[0]);
    }
}
