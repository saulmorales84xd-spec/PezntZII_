package net.saullmc.pezntz.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class Mesa extends Block {

    public static final BooleanProperty NORTE = BlockStateProperties.NORTH;
    public static final BooleanProperty SUR = BlockStateProperties.SOUTH;
    public static final BooleanProperty ESTE = BlockStateProperties.EAST;
    public static final BooleanProperty OESTE = BlockStateProperties.WEST;

    public static final VoxelShape TABLERO = Block.box(0, 14, 0, 16, 16, 16);
    public static final VoxelShape PATA_NOROESTE = Block.box(1, 0, 1, 3, 14, 3);
    public static final VoxelShape PATA_NORESTE = Block.box(13, 0, 1, 15, 14, 3);
    public static final VoxelShape PATA_SURESTE = Block.box(13, 0, 13, 15, 14, 15);
    public static final VoxelShape PATA_SUROESTE = Block.box(1, 0, 13, 3, 14, 15);

    private final VoxelShape[] formas = new VoxelShape[16];

    public Mesa(Properties propiedades) {
        super(propiedades);
        for (int i = 0; i < 16; i++) {
            this.formas[i] = crearForma((i & 1) != 0, (i & 2) != 0, (i & 4) != 0, (i & 8) != 0);
        }
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(NORTE, false).setValue(SUR, false).setValue(ESTE, false).setValue(OESTE, false));
    }

    private static VoxelShape crearForma(boolean norte, boolean sur, boolean este, boolean oeste) {
        VoxelShape forma = TABLERO;
        if (!norte && !oeste) forma = Shapes.or(forma, PATA_NOROESTE);
        if (!norte && !este) forma = Shapes.or(forma, PATA_NORESTE);
        if (!sur && !este) forma = Shapes.or(forma, PATA_SURESTE);
        if (!sur && !oeste) forma = Shapes.or(forma, PATA_SUROESTE);
        return forma.optimize();
    }

    private static int indice(BlockState estado) {
        return (estado.getValue(NORTE) ? 1 : 0) | (estado.getValue(SUR) ? 2 : 0)
                | (estado.getValue(ESTE) ? 4 : 0) | (estado.getValue(OESTE) ? 8 : 0);
    }

    private boolean conecta(BlockState vecino) {
        return vecino.is(this);
    }

    private static BooleanProperty propiedad(Direction direccion) {
        return switch (direccion) {
            case NORTH -> NORTE;
            case SOUTH -> SUR;
            case EAST -> ESTE;
            case WEST -> OESTE;
            default -> null;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTE, SUR, ESTE, OESTE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext contexto) {
        BlockGetter nivel = contexto.getLevel();
        BlockPos pos = contexto.getClickedPos();
        return this.defaultBlockState()
                .setValue(NORTE, conecta(nivel.getBlockState(pos.north())))
                .setValue(SUR, conecta(nivel.getBlockState(pos.south())))
                .setValue(ESTE, conecta(nivel.getBlockState(pos.east())))
                .setValue(OESTE, conecta(nivel.getBlockState(pos.west())));
    }

    @Override
    public BlockState updateShape(BlockState estado, Direction direccion, BlockState vecino,
                                  LevelAccessor nivel, BlockPos pos, BlockPos posVecino) {
        BooleanProperty lado = propiedad(direccion);
        if (lado == null) return estado;
        return estado.setValue(lado, conecta(vecino));
    }

    @Override
    public VoxelShape getShape(BlockState estado, BlockGetter nivel, BlockPos pos, CollisionContext contexto) {
        return this.formas[indice(estado)];
    }

    @Override
    public BlockState rotate(BlockState estado, Rotation rotacion) {
        return switch (rotacion) {
            case CLOCKWISE_180 -> estado.setValue(NORTE, estado.getValue(SUR)).setValue(ESTE, estado.getValue(OESTE))
                    .setValue(SUR, estado.getValue(NORTE)).setValue(OESTE, estado.getValue(ESTE));
            case COUNTERCLOCKWISE_90 -> estado.setValue(NORTE, estado.getValue(ESTE)).setValue(ESTE, estado.getValue(SUR))
                    .setValue(SUR, estado.getValue(OESTE)).setValue(OESTE, estado.getValue(NORTE));
            case CLOCKWISE_90 -> estado.setValue(NORTE, estado.getValue(OESTE)).setValue(ESTE, estado.getValue(NORTE))
                    .setValue(SUR, estado.getValue(ESTE)).setValue(OESTE, estado.getValue(SUR));
            default -> estado;
        };
    }

    @Override
    public BlockState mirror(BlockState estado, Mirror espejo) {
        return switch (espejo) {
            case LEFT_RIGHT -> estado.setValue(NORTE, estado.getValue(SUR)).setValue(SUR, estado.getValue(NORTE));
            case FRONT_BACK -> estado.setValue(ESTE, estado.getValue(OESTE)).setValue(OESTE, estado.getValue(ESTE));
            default -> super.mirror(estado, espejo);
        };
    }
}