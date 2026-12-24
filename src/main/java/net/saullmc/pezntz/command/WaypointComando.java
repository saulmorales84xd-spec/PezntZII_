package net.saullmc.pezntz.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.saullmc.pezntz.PezntZMod;
import net.saullmc.pezntz.waypoint.TipoWaypoint;
import net.saullmc.pezntz.waypoint.TiposWaypoint;
import net.saullmc.pezntz.waypoint.WaypointMundo;
import net.saullmc.pezntz.waypoint.WaypointsServidor;

import java.util.List;

@Mod.EventBusSubscriber(modid = PezntZMod.MOD_ID)
public class WaypointComando {

    private static final int NIVEL_PERMISO = 2;

    private static final SuggestionProvider<CommandSourceStack> TIPOS = (ctx, sugerencias) ->
            SharedSuggestionProvider.suggest(TiposWaypoint.TIPOS.keySet(), sugerencias);

    private static final SuggestionProvider<CommandSourceStack> NOMBRES = (ctx, sugerencias) ->
            SharedSuggestionProvider.suggest(WaypointsServidor.de(ctx.getSource().getServer()).lista().stream()
                    .map(w -> w.nombre), sugerencias);

    @SubscribeEvent
    public static void registrar(RegisterCommandsEvent evento) {
        LiteralArgumentBuilder<CommandSourceStack> raiz = Commands.literal("pezntz")
                .requires(source -> source.hasPermission(NIVEL_PERMISO));

        raiz.then(Commands.literal("waypoint")
                .requires(source -> source.hasPermission(NIVEL_PERMISO))
                .then(Commands.literal("agregar")
                        .then(Commands.argument("tipo", StringArgumentType.word()).suggests(TIPOS)
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .executes(ctx -> agregar(ctx, null))
                                        .then(Commands.argument("nombre", StringArgumentType.greedyString())
                                                .executes(ctx -> agregar(ctx,
                                                        StringArgumentType.getString(ctx, "nombre")))))))
                .then(Commands.literal("quitar")
                        .then(Commands.argument("nombre", StringArgumentType.greedyString()).suggests(NOMBRES)
                                .executes(ctx -> quitar(ctx.getSource(), StringArgumentType.getString(ctx, "nombre")))))
                .then(Commands.literal("reiniciar")
                        .then(Commands.argument("nombre", StringArgumentType.greedyString()).suggests(NOMBRES)
                                .executes(ctx -> reiniciar(ctx.getSource(),
                                        StringArgumentType.getString(ctx, "nombre")))))
                .then(Commands.literal("lista").executes(ctx -> lista(ctx.getSource()))));

        evento.getDispatcher().register(raiz);
    }

    private static int agregar(CommandContext<CommandSourceStack> ctx, String nombre) {
        CommandSourceStack source = ctx.getSource();

        String id = StringArgumentType.getString(ctx, "tipo");
        TipoWaypoint tipo = TiposWaypoint.get(id);
        if (tipo == null) {
            source.sendFailure(Component.literal("No existe el tipo \"" + id + "\". Tipos: "
                    + String.join(", ", TiposWaypoint.TIPOS.keySet())));
            return 0;
        }

        BlockPos pos = BlockPosArgument.getBlockPos(ctx, "pos");
        MinecraftServer server = source.getServer();
        WaypointsServidor datos = WaypointsServidor.de(server);

        String elegido = nombre == null || nombre.trim().isEmpty() ? datos.nombreLibre(tipo.nombre()) : nombre.trim();
        boolean reemplaza = datos.buscar(elegido) != null;

        WaypointMundo w = datos.agregar(server, tipo, elegido, source.getLevel(), pos);

        source.sendSuccess(() -> Component.literal((reemplaza ? "Waypoint reemplazado: \"" : "Waypoint agregado: \"")
                + w.nombre + "\" en " + pos.getX() + " " + pos.getY() + " " + pos.getZ()), true);
        return 1;
    }

    private static int quitar(CommandSourceStack source, String nombre) {
        if (!WaypointsServidor.de(source.getServer()).quitar(source.getServer(), nombre.trim())) {
            source.sendFailure(Component.literal("No hay ningún waypoint con ese nombre"));
            return 0;
        }

        source.sendSuccess(() -> Component.literal("Waypoint \"" + nombre.trim() + "\" quitado"), true);
        return 1;
    }

    private static int reiniciar(CommandSourceStack source, String nombre) {
        WaypointsServidor datos = WaypointsServidor.de(source.getServer());
        WaypointMundo w = datos.buscar(nombre);
        if (w == null) {
            source.sendFailure(Component.literal("No hay ningún waypoint con ese nombre"));
            return 0;
        }

        datos.reiniciar(source.getServer(), w);
        source.sendSuccess(() -> Component.literal("Contador de \"" + w.nombre + "\" reiniciado"), true);
        return 1;
    }

    private static int lista(CommandSourceStack source) {
        List<WaypointMundo> lista = WaypointsServidor.de(source.getServer()).lista();

        if (lista.isEmpty()) {
            source.sendSuccess(() -> Component.literal("No hay waypoints"), false);
            return 0;
        }

        long ahora = WaypointsServidor.ahora(source.getServer());

        for (WaypointMundo w : lista) {
            String contador = w.fin > 0L
                    ? " | contador " + TiposWaypoint.formatear((int) Math.max(0L, w.fin - ahora))
                    : "";

            source.sendSuccess(() -> Component.literal(w.nombre + " (" + w.tipo + "): "
                    + w.pos.getX() + " " + w.pos.getY() + " " + w.pos.getZ() + " " + w.dimension + contador), false);
        }
        return lista.size();
    }
}