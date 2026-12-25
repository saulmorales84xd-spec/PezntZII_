package net.saullmc.pezntz.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public class Mueble extends HorizontalDirectionalBlock {

    public static final VoxelShape SILLA = Shapes.or(
            Block.box(2, 0, 2, 14, 11, 15),
            Block.box(1, 11, 1, 15, 16, 4));

    public static final VoxelShape HIDRANTE = Shapes.or(
            Block.box(4, 0, 3, 12, 16, 11),
            Block.box(1, 9, 5, 15, 12, 8));

    public static final VoxelShape BOTE_RECICLAJE = Block.box(1.5, 0, 0.5, 14.5, 15, 13.5);

    public static final VoxelShape MACETA_ARBUSTO = Block.box(2, 0, 2, 14, 14, 14);

    public static final VoxelShape MACETA_TROPICAL = Block.box(4, 0, 4, 12, 16, 12);

    public static final VoxelShape CARRITO = Block.box(0, 0, 0, 16, 16, 15.5);

    public static final VoxelShape TABLONES_VENTANA = Block.box(0, 0, 0, 16, 16, 2);

    public static final VoxelShape TARIMA = Block.box(0, 0, 0, 16, 3.5, 16);

    public static final VoxelShape LLANTAS = Block.box(1, 0, 1, 15, 9, 15);

    public static final VoxelShape MACETA_CACTUS = Block.box(4.5, 0, 4.5, 11.5, 16, 11.5);

    public static final VoxelShape MACETA_SECA = Block.box(4, 0, 4, 12, 16, 12);

    public static final VoxelShape BASURA = Block.box(1, 0, 1, 15, 2, 15);

    public static final VoxelShape BOLSA_BASURA = Block.box(3, 0, 3.5, 13, 11, 12.5);

    private final Map<Direction, VoxelShape> formas = new EnumMap<>(Direction.class);

    public Mueble(Properties propiedades, Direction frenteModelo, VoxelShape forma) {
        super(propiedades);
        for (Direction direccion : Direction.Plane.HORIZONTAL) {
            this.formas.put(direccion, rotar(forma, frenteModelo, direccion));
        }
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public static VoxelShape rotar(VoxelShape forma, Direction desde, Direction hacia) {
        int pasos = (hacia.get2DDataValue() - desde.get2DDataValue() + 4) % 4;
        VoxelShape resultado = Shapes.empty();
        for (AABB caja : forma.toAabbs()) {
            double x0 = caja.minX, x1 = caja.maxX, z0 = caja.minZ, z1 = caja.maxZ;
            for (int i = 0; i < pasos; i++) {
                double nx0 = 1 - z1, nx1 = 1 - z0;
                z0 = x0;
                z1 = x1;
                x0 = nx0;
                x1 = nx1;
            }
            resultado = Shapes.or(resultado, Shapes.box(x0, caja.minY, z0, x1, caja.maxY, z1));
        }
        return resultado.optimize();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext contexto) {
        return this.defaultBlockState().setValue(FACING, contexto.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState estado, BlockGetter nivel, BlockPos pos, CollisionContext contexto) {
        return this.formas.get(estado.getValue(FACING));
    }
}