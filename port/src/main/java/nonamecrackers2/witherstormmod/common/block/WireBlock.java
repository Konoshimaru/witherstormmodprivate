package nonamecrackers2.witherstormmod.common.block;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

/** Decorative, non-powered wire used by tainted dust. */
public class WireBlock extends Block {
    public static final EnumProperty<RedstoneSide> NORTH = BlockStateProperties.NORTH_REDSTONE;
    public static final EnumProperty<RedstoneSide> EAST = BlockStateProperties.EAST_REDSTONE;
    public static final EnumProperty<RedstoneSide> SOUTH = BlockStateProperties.SOUTH_REDSTONE;
    public static final EnumProperty<RedstoneSide> WEST = BlockStateProperties.WEST_REDSTONE;
    private static final Map<Direction, EnumProperty<RedstoneSide>> PROPERTY_BY_DIRECTION = Map.of(
        Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST
    );
    private static final VoxelShape DOT = Block.box(3, 0, 3, 13, 1, 13);
    private static final VoxelShape NORTH_FLOOR = Block.box(3, 0, 0, 13, 1, 13);
    private static final VoxelShape SOUTH_FLOOR = Block.box(3, 0, 3, 13, 1, 16);
    private static final VoxelShape EAST_FLOOR = Block.box(3, 0, 3, 16, 1, 13);
    private static final VoxelShape WEST_FLOOR = Block.box(0, 0, 3, 13, 1, 13);
    private static final VoxelShape NORTH_UP = Shapes.or(NORTH_FLOOR, Block.box(3, 0, 0, 13, 16, 1));
    private static final VoxelShape SOUTH_UP = Shapes.or(SOUTH_FLOOR, Block.box(3, 0, 15, 13, 16, 16));
    private static final VoxelShape EAST_UP = Shapes.or(EAST_FLOOR, Block.box(15, 0, 3, 16, 16, 13));
    private static final VoxelShape WEST_UP = Shapes.or(WEST_FLOOR, Block.box(0, 0, 3, 1, 16, 13));
    protected final Vector3f color;

    public WireBlock(float red, float green, float blue, BlockBehaviour.Properties properties) {
        super(properties);
        color = new Vector3f(red, green, blue);
        registerDefaultState(defaultBlockState().setValue(NORTH, RedstoneSide.NONE)
            .setValue(EAST, RedstoneSide.NONE).setValue(SOUTH, RedstoneSide.NONE)
            .setValue(WEST, RedstoneSide.NONE));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST);
    }

    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = DOT;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            RedstoneSide side = state.getValue(PROPERTY_BY_DIRECTION.get(direction));
            if (side == RedstoneSide.SIDE) shape = Shapes.or(shape, floorShape(direction));
            else if (side == RedstoneSide.UP) shape = Shapes.or(shape, raisedShape(direction));
        }
        return shape;
    }

    private static VoxelShape floorShape(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH_FLOOR; case SOUTH -> SOUTH_FLOOR;
            case EAST -> EAST_FLOOR; case WEST -> WEST_FLOOR; default -> DOT;
        };
    }

    private static VoxelShape raisedShape(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH_UP; case SOUTH -> SOUTH_UP;
            case EAST -> EAST_UP; case WEST -> WEST_UP; default -> DOT;
        };
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return getConnectionState(context.getLevel(), defaultBlockState(), context.getClickedPos());
    }

    @Override public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN) return state;
        if (direction == Direction.UP) return getConnectionState(level, state, pos);
        var property = PROPERTY_BY_DIRECTION.get(direction);
        RedstoneSide side = getConnectingSide(level, pos, direction);
        if (side.isConnected() == state.getValue(property).isConnected() && !isCross(state))
            return state.setValue(property, side);
        return getConnectionState(level, defaultBlockState().setValue(property, side), pos);
    }

    private BlockState getConnectionState(BlockGetter level, BlockState state, BlockPos pos) {
        boolean wasDot = isDot(state);
        state = getMissingConnections(level, defaultBlockState(), pos);
        if (!wasDot || !isDot(state)) return state;
        boolean noNorthSouth = !state.getValue(NORTH).isConnected() && !state.getValue(SOUTH).isConnected();
        boolean noEastWest = !state.getValue(EAST).isConnected() && !state.getValue(WEST).isConnected();
        if (noNorthSouth) {
            if (!state.getValue(WEST).isConnected()) state = state.setValue(WEST, RedstoneSide.SIDE);
            if (!state.getValue(EAST).isConnected()) state = state.setValue(EAST, RedstoneSide.SIDE);
        }
        if (noEastWest) {
            if (!state.getValue(NORTH).isConnected()) state = state.setValue(NORTH, RedstoneSide.SIDE);
            if (!state.getValue(SOUTH).isConnected()) state = state.setValue(SOUTH, RedstoneSide.SIDE);
        }
        return state;
    }

    private BlockState getMissingConnections(BlockGetter level, BlockState state, BlockPos pos) {
        BlockPos above = pos.above();
        boolean checkUp = !level.getBlockState(above).isRedstoneConductor(level, above);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            var property = PROPERTY_BY_DIRECTION.get(direction);
            if (!state.getValue(property).isConnected())
                state = state.setValue(property, getConnectingSide(level, pos, direction, checkUp));
        }
        return state;
    }

    private RedstoneSide getConnectingSide(BlockGetter level, BlockPos pos, Direction direction) {
        BlockPos above = pos.above();
        return getConnectingSide(level, pos, direction,
            !level.getBlockState(above).isRedstoneConductor(level, above));
    }

    private RedstoneSide getConnectingSide(BlockGetter level, BlockPos pos, Direction direction, boolean checkUp) {
        BlockPos neighborPos = pos.relative(direction);
        BlockState neighbor = level.getBlockState(neighborPos);
        if (checkUp && canSurviveOn(level, neighborPos, neighbor)
                && canConnectTo(level.getBlockState(neighborPos.above()))) {
            return neighbor.isFaceSturdy(level, neighborPos, direction.getOpposite())
                ? RedstoneSide.UP : RedstoneSide.SIDE;
        }
        if (!canConnectTo(neighbor) && (neighbor.isRedstoneConductor(level, neighborPos)
                || !canConnectTo(level.getBlockState(neighborPos.below())))) return RedstoneSide.NONE;
        return RedstoneSide.SIDE;
    }

    private static boolean canConnectTo(BlockState state) { return state.getBlock() instanceof WireBlock; }
    private static boolean canSurviveOn(BlockGetter level, BlockPos pos, BlockState state) {
        return state.isFaceSturdy(level, pos, Direction.UP) || state.is(Blocks.BEDROCK);
    }

    @Override public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return canSurviveOn(level, below, level.getBlockState(below));
    }

    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (!oldState.is(state.getBlock()) && !level.isClientSide) {
            for (Direction direction : Direction.Plane.VERTICAL)
                level.updateNeighborsAt(pos.relative(direction), this);
            updateNeighborsOfNeighboringWires(level, pos);
        }
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!moving && !state.is(newState.getBlock())) {
            super.onRemove(state, level, pos, newState, false);
            if (!level.isClientSide) {
                for (Direction direction : Direction.values())
                    level.updateNeighborsAt(pos.relative(direction), this);
                updateNeighborsOfNeighboringWires(level, pos);
            }
        }
    }

    private void checkCornerChangeAt(Level level, BlockPos pos) {
        if (level.getBlockState(pos).is(this)) {
            level.updateNeighborsAt(pos, this);
            for (Direction direction : Direction.values())
                level.updateNeighborsAt(pos.relative(direction), this);
        }
    }

    private void updateNeighborsOfNeighboringWires(Level level, BlockPos pos) {
        for (Direction direction : Direction.Plane.HORIZONTAL)
            checkCornerChangeAt(level, pos.relative(direction));
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(direction);
            if (level.getBlockState(neighborPos).isRedstoneConductor(level, neighborPos))
                checkCornerChangeAt(level, neighborPos.above());
            else
                checkCornerChangeAt(level, neighborPos.below());
        }
    }

    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
            BlockPos neighborPos, boolean moving) {
        if (!level.isClientSide && !state.canSurvive(level, pos)) {
            dropResources(state, level, pos);
            level.removeBlock(pos, false);
        }
    }

    private static boolean isCross(BlockState state) {
        return state.getValue(NORTH).isConnected() && state.getValue(EAST).isConnected()
            && state.getValue(SOUTH).isConnected() && state.getValue(WEST).isConnected();
    }

    private static boolean isDot(BlockState state) {
        return !state.getValue(NORTH).isConnected() && !state.getValue(EAST).isConnected()
            && !state.getValue(SOUTH).isConnected() && !state.getValue(WEST).isConnected();
    }

    @Override public BlockState rotate(BlockState state, Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_180 -> state.setValue(NORTH, state.getValue(SOUTH)).setValue(EAST, state.getValue(WEST))
                .setValue(SOUTH, state.getValue(NORTH)).setValue(WEST, state.getValue(EAST));
            case COUNTERCLOCKWISE_90 -> state.setValue(NORTH, state.getValue(EAST)).setValue(EAST, state.getValue(SOUTH))
                .setValue(SOUTH, state.getValue(WEST)).setValue(WEST, state.getValue(NORTH));
            case CLOCKWISE_90 -> state.setValue(NORTH, state.getValue(WEST)).setValue(EAST, state.getValue(NORTH))
                .setValue(SOUTH, state.getValue(EAST)).setValue(WEST, state.getValue(SOUTH));
            default -> state;
        };
    }

    @Override public BlockState mirror(BlockState state, Mirror mirror) {
        return switch (mirror) {
            case LEFT_RIGHT -> state.setValue(NORTH, state.getValue(SOUTH)).setValue(SOUTH, state.getValue(NORTH));
            case FRONT_BACK -> state.setValue(EAST, state.getValue(WEST)).setValue(WEST, state.getValue(EAST));
            default -> super.mirror(state, mirror);
        };
    }

    private void spawnParticlesAlongLine(Level level, RandomSource random, BlockPos pos,
            Direction direction, Direction direction1, float from, float to) {
        float length = to - from;
        if (random.nextFloat() < 0.2F * length) {
            float offset = from + length * random.nextFloat();
            double x = 0.5D + 0.4375D * direction.getStepX() + offset * direction1.getStepX();
            double y = 0.5D + 0.4375D * direction.getStepY() + offset * direction1.getStepY();
            double z = 0.5D + 0.4375D * direction.getStepZ() + offset * direction1.getStepZ();
            level.addParticle(new DustParticleOptions(color, 1.0F),
                pos.getX() + x, pos.getY() + y, pos.getZ() + z, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            RedstoneSide side = state.getValue(PROPERTY_BY_DIRECTION.get(direction));
            if (side == RedstoneSide.UP) {
                spawnParticlesAlongLine(level, random, pos, direction, Direction.UP, -0.5F, 0.5F);
            } else if (side == RedstoneSide.SIDE) {
                spawnParticlesAlongLine(level, random, pos, Direction.DOWN, direction, 0.0F, 0.5F);
            } else {
                spawnParticlesAlongLine(level, random, pos, Direction.DOWN, direction, 0.0F, 0.3F);
            }
        }
    }

    public Vector3f getColor() { return color; }
}
