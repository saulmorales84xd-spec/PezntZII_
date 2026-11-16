package net.saullmc.pezntz.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.data.ContadorDrops;
import net.saullmc.pezntz.mundo.LunaRoja;
import net.saullmc.pezntz.mundo.Tormentas;

/**
 * Comandos nuevos dentro de /pezntz (se juntan con los de ModCommands):
 * /pezntz drops reiniciar
 * /pezntz tormenta electrica [segundos]
 * /pezntz lunaroja            (la siguiente noche es luna roja, sin mensajes)
 * /pezntz lunaroja cancelar
 */
@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID)
public class ComandosMundo {

    private static final int NIVEL_PERMISO = 2;

    @SubscribeEvent
    public static void alRegistrar(RegisterCommandsEvent evento) {
        LiteralArgumentBuilder<CommandSourceStack> raiz = Commands.literal("pezntz")
                .requires(source -> source.hasPermission(NIVEL_PERMISO));

        raiz.then(Commands.literal("drops")
                .then(Commands.literal("reiniciar")
                        .executes(ctx -> reiniciarDrops(ctx.getSource()))));

        raiz.then(Commands.literal("tormenta")
                .then(Commands.literal("electrica")
                        .executes(ctx -> ponerTormenta(ctx.getSource(), Tormentas.SEGUNDOS_TORMENTA_COMANDO))
                        .then(Commands.argument("segundos", IntegerArgumentType.integer(1, 1000000))
                                .executes(ctx -> ponerTormenta(ctx.getSource(),
                                        IntegerArgumentType.getInteger(ctx, "segundos"))))));

        raiz.then(Commands.literal("lunaroja")
                .executes(ctx -> {
                    LunaRoja.programar(ctx.getSource().getServer());
                    return 1;
                })
                .then(Commands.literal("cancelar")
                        .executes(ctx -> {
                            LunaRoja.cancelar(ctx.getSource().getServer());
                            return 1;
                        })));

        evento.getDispatcher().register(raiz);
    }

    private static int reiniciarDrops(CommandSourceStack source) {
        int antes = ContadorDrops.ultimo(source.getLevel());
        ContadorDrops.reiniciar(source.getLevel());

        source.sendSuccess(() -> Component.literal("Contador de drops reiniciado (iba en " + antes
                + "). El siguiente sera el 1."), true);
        return 1;
    }

    private static int ponerTormenta(CommandSourceStack source, int segundos) {
        Tormentas.empezarTormentaElectrica(source.getServer().overworld(), segundos);

        source.sendSuccess(() -> Component.literal("Tormenta electrica por " + segundos + " segundos."), true);
        return 1;
    }
}
