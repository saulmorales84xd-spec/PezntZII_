package net.saullmc.pezntz.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class QuitarDropsHojas extends LootModifier {

    public static final boolean QUITAR_BROTES = true;

    public static final boolean QUITAR_MANZANAS = true;

    public static final boolean QUITAR_PALOS = false;

    public static final Supplier<Codec<QuitarDropsHojas>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.create(instancia -> codecStart(instancia).apply(instancia, QuitarDropsHojas::new)));

    public QuitarDropsHojas(LootItemCondition[] condiciones) {
        super(condiciones);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> drops, LootContext contexto) {
        BlockState estado = contexto.getParamOrNull(LootContextParams.BLOCK_STATE);
        if (estado == null || !estado.is(BlockTags.LEAVES)) return drops;

        drops.removeIf(stack ->
                (QUITAR_BROTES && stack.is(ItemTags.SAPLINGS))
                        || (QUITAR_MANZANAS && stack.is(Items.APPLE))
                        || (QUITAR_PALOS && stack.is(Items.STICK)));

        return drops;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}