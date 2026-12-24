package net.saullmc.pezntz.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class BidonGasolina extends Item {

    public static final int CAPACIDAD = 1000;

    public static final boolean MOSTRAR_BARRA = true;
    public static final int COLOR_BARRA = 0xF0B030;

    public static final boolean MOSTRAR_EN_TOOLTIP = true;

    private static final String ETIQUETA = "Gasolina";

    public BidonGasolina(Properties properties) {
        super(properties);
    }

    public static int getGasolina(ItemStack bidon) {
        if (!bidon.hasTag()) return 0;
        return Mth.clamp(bidon.getTag().getInt(ETIQUETA), 0, CAPACIDAD);
    }

    public static void setGasolina(ItemStack bidon, int cantidad) {
        bidon.getOrCreateTag().putInt(ETIQUETA, Mth.clamp(cantidad, 0, CAPACIDAD));
    }

    public static boolean estaLleno(ItemStack bidon) {
        return getGasolina(bidon) >= CAPACIDAD;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return MOSTRAR_BARRA;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getGasolina(stack) / CAPACIDAD);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return COLOR_BARRA;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack anterior, ItemStack nuevo, boolean cambioDeSlot) {
        return cambioDeSlot || !ItemStack.isSameItem(anterior, nuevo);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lineas, TooltipFlag flag) {
        if (MOSTRAR_EN_TOOLTIP) {
            lineas.add(Component.literal("Gasolina: " + getGasolina(stack) + "/" + CAPACIDAD)
                    .withStyle(ChatFormatting.GRAY));
        }
        super.appendHoverText(stack, level, lineas, flag);
    }
}