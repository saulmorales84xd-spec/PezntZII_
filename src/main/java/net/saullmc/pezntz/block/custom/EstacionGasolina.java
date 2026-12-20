package net.saullmc.pezntz.block.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.saullmc.pezntz.block.entity.EstacionGasolinaEntity;
import net.saullmc.pezntz.block.entity.ModBlockEntities;
import net.saullmc.pezntz.item.custom.BidonGasolina;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

public class EstacionGasolina extends BaseEntityBlock {

    public static final int CAPACIDAD = 1500;

    public static final int GASOLINA_POR_TOQUE = 25;

    public static final int MINUTOS_RECARGA = 60;

    public static final String TEXTO_BIDON_LLENO = "Contenedor lleno";
    public static final ChatFormatting COLOR_BIDON_LLENO = ChatFormatting.GREEN;

    public static final String TEXTO_ESTACION_VACIA = "Estación vacía";
    public static final ChatFormatting COLOR_ESTACION_VACIA = ChatFormatting.RED;

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public static final EnumProperty<DoubleBlockHalf> MITAD = BlockStateProperties.DOUBLE_BLOCK_HALF;

    public static final double[][] HITBOX = {
            {-8.0D, 0.0D, -1.0D, 24.0D, 35.0D, 16.0D},
            {-8.0D, 35.0D, 5.0D, 24.0D, 50.0D, 11.0D},
            {-16.0D, 1.0D, 5.0D, -8.0D, 29.0D, 10.0D}
    };

    private static final Map<Direction, VoxelShape> FORMAS_ABAJO = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> FORMAS_ARRIBA = new EnumMap<>(Direction.class);

    static {
        for (Direction cara : Direction.Plane.HORIZONTAL) {
            VoxelShape forma = construirForma(cara);
            FORMAS_ABAJO.put(cara, forma);
            FORMAS_ARRIBA.put(cara, forma.move(0.0D, -1.0D, 0.0D));
        }
    }

    public EstacionGasolina(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(MITAD, DoubleBlockHalf.LOWER));
    }

    public static int ticksRecarga() {
        return Math.max(1, MINUTOS_RECARGA * 60 * 20);
    }

    public static void aviso(ServerPlayer jugador, String texto, ChatFormatting color) {
        jugador.displayClientMessage(Component.literal(texto).withStyle(color), true);
    }

    private static VoxelShape construirForma(Direction cara) {
        VoxelShape forma = Shapes.empty();

        for (double[] caja : HITBOX) {
            double[] a = girar(caja[0], caja[2], cara);
            double[] b = girar(caja[3], caja[5], cara);

            forma = Shapes.or(forma, Block.box(
                    Math.min(a[0], b[0]), caja[1], Math.min(a[1], b[1]),
                    Math.max(a[0], b[0]), caja[4], Math.max(a[1], b[1])));
        }

        return forma.optimize();
    }

    private static double[] girar(double x, double z, Direction cara) {
        double dx = x - 8.0D;
        double dz = z - 8.0D;

        return switch (cara) {
            case SOUTH -> new double[]{8.0D - dx, 8.0D - dz};
            case WEST -> new double[]{8.0D + dz, 8.0D - dx};
            case EAST -> new double[]{8.0D - dz, 8.0D + dx};
            default -> new double[]{x, z};
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MITAD);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();

        if (pos.getY() >= level.getMaxBuildHeight() - 1) return null;
        if (!level.getBlockState(pos.above()).canBeReplaced(context)) return null;

        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(MITAD, DoubleBlockHalf.LOWER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(MITAD, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direccion, BlockState vecino, LevelAccessor level,
                                  BlockPos pos, BlockPos posVecino) {
        DoubleBlockHalf mitad = state.getValue(MITAD);

        if (direccion.getAxis() == Direction.Axis.Y && (mitad == DoubleBlockHalf.LOWER) == (direccion == Direction.UP)) {
            return vecino.is(this) && vecino.getValue(MITAD) != mitad ? state : Blocks.AIR.defaultBlockState();
        }

        return super.updateShape(state, direccion, vecino, level, pos, posVecino);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(MITAD) == DoubleBlockHalf.LOWER
                ? FORMAS_ABAJO.get(state.getValue(FACING))
                : FORMAS_ARRIBA.get(state.getValue(FACING));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(MITAD) == DoubleBlockHalf.LOWER ? new EstacionGasolinaEntity(pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;

        return createTickerHelper(type, ModBlockEntities.ESTACION_GASOLINA.get(),
                (nivel, posicion, estado, be) -> be.tick());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;

        ItemStack enMano = player.getItemInHand(hand);
        if (!(enMano.getItem() instanceof BidonGasolina)) return InteractionResult.PASS;

        BlockPos abajo = state.getValue(MITAD) == DoubleBlockHalf.LOWER ? pos : pos.below();
        if (!(level.getBlockEntity(abajo) instanceof EstacionGasolinaEntity estacion)) return InteractionResult.PASS;

        if (!level.isClientSide() && player instanceof ServerPlayer jugador) {
            estacion.llenarBidon(jugador, enMano);
        }

        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}