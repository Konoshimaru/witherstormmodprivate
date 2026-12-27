/*
 * Decompiled with https://jar.tools
 */
package nonamecrackers2.witherstormmod.common.block;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Iterator;
import java.util.Map;
import javax.annotation.Nullable;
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
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import nonamecrackers2.witherstormmod.common.init.WitherStormModBlocks;
import org.joml.Vector3f;

public class WireBlock
extends Block {
    public static final EnumProperty<RedstoneSide> NORTH = (EnumProperty<RedstoneSide>)(EnumProperty)BlockStateProperties.f_61383_;
    public static final EnumProperty<RedstoneSide> EAST = (EnumProperty<RedstoneSide>)(EnumProperty)BlockStateProperties.f_61382_;
    public static final EnumProperty<RedstoneSide> SOUTH = (EnumProperty<RedstoneSide>)(EnumProperty)BlockStateProperties.f_61384_;
    public static final EnumProperty<RedstoneSide> WEST = (EnumProperty<RedstoneSide>)(EnumProperty)BlockStateProperties.f_61385_;
    public static final Map<Direction, EnumProperty<RedstoneSide>> PROPERTY_BY_DIRECTION = (Map<Direction, EnumProperty<RedstoneSide>>)(Map)Maps.newEnumMap(ImmutableMap.of(Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH, Direction.WEST, WEST));
    private static final VoxelShape SHAPE_DOT = Block.m_49796_(3.0, 0.0, 3.0, 13.0, 1.0, 13.0);
    private static final Map<Direction, VoxelShape> SHAPES_FLOOR = (Map<Direction, VoxelShape>)(Map)Maps.newEnumMap(ImmutableMap.of(Direction.NORTH, Block.m_49796_(3.0, 0.0, 0.0, 13.0, 1.0, 13.0), Direction.SOUTH, Block.m_49796_(3.0, 0.0, 3.0, 13.0, 1.0, 16.0), Direction.EAST, Block.m_49796_(3.0, 0.0, 3.0, 16.0, 1.0, 13.0), Direction.WEST, Block.m_49796_(0.0, 0.0, 3.0, 13.0, 1.0, 13.0)));
    private static final Map<Direction, VoxelShape> SHAPES_UP = (Map<Direction, VoxelShape>)(Map)Maps.newEnumMap(ImmutableMap.of(Direction.NORTH, Shapes.m_83110_((VoxelShape)SHAPES_FLOOR.get(Direction.NORTH), Block.m_49796_(3.0, 0.0, 0.0, 13.0, 16.0, 1.0)), Direction.SOUTH, Shapes.m_83110_((VoxelShape)SHAPES_FLOOR.get(Direction.SOUTH), Block.m_49796_(3.0, 0.0, 15.0, 13.0, 16.0, 16.0)), Direction.EAST, Shapes.m_83110_((VoxelShape)SHAPES_FLOOR.get(Direction.EAST), Block.m_49796_(15.0, 0.0, 3.0, 16.0, 16.0, 13.0)), Direction.WEST, Shapes.m_83110_((VoxelShape)SHAPES_FLOOR.get(Direction.WEST), Block.m_49796_(0.0, 0.0, 3.0, 1.0, 16.0, 13.0))));
    private final Map<BlockState, VoxelShape> shapesCache = (Map<BlockState, VoxelShape>)(Map)Maps.newHashMap();
    protected final Vector3f color;

    public WireBlock(float r, float g, float b, BlockBehaviour.Properties properties) {
        super(properties);
        this.m_49959_((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.f_49792_.m_61090_()).m_61124_(NORTH, RedstoneSide.NONE)).m_61124_(EAST, RedstoneSide.NONE)).m_61124_(SOUTH, RedstoneSide.NONE)).m_61124_(WEST, RedstoneSide.NONE));
        UnmodifiableIterator var5 = this.m_49965_().m_61056_().iterator();
        while (true) {
            if (!var5.hasNext()) break;
            BlockState state = (BlockState)var5.next();
            this.shapesCache.put(state, this.calculateShape(state));
        }
        this.color = new Vector3f(r, g, b);
    }

    protected VoxelShape calculateShape(BlockState state) {
        VoxelShape voxelshape = SHAPE_DOT;
        Iterator var3 = Direction.Plane.HORIZONTAL.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            Direction direction = (Direction)var3.next();
            RedstoneSide redstoneside = (RedstoneSide)state.m_61143_((Property)PROPERTY_BY_DIRECTION.get(direction));
            if (redstoneside == RedstoneSide.SIDE) {
                voxelshape = Shapes.m_83110_(voxelshape, (VoxelShape)SHAPES_FLOOR.get(direction));
                continue;
            }
            if (redstoneside != RedstoneSide.UP) {
                continue;
            }
            voxelshape = Shapes.m_83110_(voxelshape, (VoxelShape)SHAPES_UP.get(direction));
        }
        return voxelshape;
    }

    public VoxelShape m_5940_(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext context) {
        return (VoxelShape)this.shapesCache.get(state);
    }

    public BlockState m_5573_(BlockPlaceContext context) {
        return this.getConnectionState(context.m_43725_(), this.m_49966_(), context.m_8083_());
    }

    protected BlockState getConnectionState(BlockGetter reader, BlockState state, BlockPos pos) {
        boolean flag = WireBlock.isDot(state);
        state = this.getMissingConnections(reader, this.m_49966_(), pos);
        if (!(!flag) && (!(!WireBlock.isDot(state)))) {
            return state;
        }
        boolean flag1 = ((RedstoneSide)state.m_61143_(NORTH)).m_61761_();
        boolean flag2 = ((RedstoneSide)state.m_61143_(SOUTH)).m_61761_();
        boolean flag3 = ((RedstoneSide)state.m_61143_(EAST)).m_61761_();
        boolean flag4 = ((RedstoneSide)state.m_61143_(WEST)).m_61761_();
        boolean flag5 = !(flag1) && (!(flag2));
        boolean flag6 = !(flag3) && (!(flag4));
        if (!flag4 && flag5) {
            state = (BlockState)state.m_61124_(WEST, RedstoneSide.SIDE);
        }
        if (!flag3 && flag5) {
            state = (BlockState)state.m_61124_(EAST, RedstoneSide.SIDE);
        }
        if (!flag1 && flag6) {
            state = (BlockState)state.m_61124_(NORTH, RedstoneSide.SIDE);
        }
        if (!flag2 && flag6) {
            state = (BlockState)state.m_61124_(SOUTH, RedstoneSide.SIDE);
        }
        return state;
    }

    protected BlockState getMissingConnections(BlockGetter reader, BlockState state, BlockPos pos) {
        boolean flag = !reader.m_8055_(pos.m_7494_()).m_60796_(reader, pos);
        Iterator var5 = Direction.Plane.HORIZONTAL.iterator();
        while (true) {
            if (!var5.hasNext()) break;
            Direction direction = (Direction)var5.next();
            if (((RedstoneSide)state.m_61143_((Property)PROPERTY_BY_DIRECTION.get(direction))).m_61761_()) {
                continue;
            }
            RedstoneSide redstoneside = this.getConnectingSide(reader, pos, direction, flag);
            state = (BlockState)state.m_61124_((Property)PROPERTY_BY_DIRECTION.get(direction), redstoneside);
        }
        return state;
    }

    public BlockState m_7417_(BlockState state, Direction direction, BlockState state1, LevelAccessor world, BlockPos pos, BlockPos pos1) {
        if (direction == Direction.DOWN) {
            return state;
        }
        if (direction == Direction.UP) {
            return this.getConnectionState(world, state, pos);
        }
        RedstoneSide redstoneside = this.getConnectingSide(world, pos, direction);
        return (redstoneside.m_61761_()) == (((RedstoneSide)state.m_61143_((Property)PROPERTY_BY_DIRECTION.get(direction))).m_61761_()) && !WireBlock.isCross(state) ? (BlockState)state.m_61124_((Property)PROPERTY_BY_DIRECTION.get(direction), redstoneside) : this.getConnectionState(world, (BlockState)this.m_49966_().m_61124_((Property)PROPERTY_BY_DIRECTION.get(direction), redstoneside), pos);
    }

    protected static boolean isCross(BlockState state) {
        return !(!((RedstoneSide)state.m_61143_(NORTH)).m_61761_()) && (!(!((RedstoneSide)state.m_61143_(SOUTH)).m_61761_()) && (!(!((RedstoneSide)state.m_61143_(EAST)).m_61761_()) && (!(!((RedstoneSide)state.m_61143_(WEST)).m_61761_()))));
    }

    protected static boolean isDot(BlockState state) {
        return !(((RedstoneSide)state.m_61143_(NORTH)).m_61761_()) && (!(((RedstoneSide)state.m_61143_(SOUTH)).m_61761_()) && (!(((RedstoneSide)state.m_61143_(EAST)).m_61761_()) && (!(((RedstoneSide)state.m_61143_(WEST)).m_61761_()))));
    }

    public void m_7742_(BlockState state, LevelAccessor world, BlockPos pos, int p_196248_4_, int p_196248_5_) {
        BlockPos.MutableBlockPos blockpos_mutable = new BlockPos.MutableBlockPos();
        Iterator var7 = Direction.Plane.HORIZONTAL.iterator();
        while (true) {
            if (!var7.hasNext()) break;
            Direction direction = (Direction)var7.next();
            RedstoneSide redstoneside = (RedstoneSide)state.m_61143_((Property)PROPERTY_BY_DIRECTION.get(direction));
            if (redstoneside == RedstoneSide.NONE) {
                continue;
            }
            if (world.m_8055_(blockpos_mutable.m_122159_(pos, direction)).m_60713_(this)) {
                continue;
            }
            blockpos_mutable.m_122173_(Direction.DOWN);
            BlockState blockstate = world.m_8055_(blockpos_mutable);
            if (!blockstate.m_60713_(Blocks.f_50455_)) {
                BlockPos blockpos = blockpos_mutable.m_121945_(direction.m_122424_());
                BlockState blockstate1 = blockstate.m_60728_(direction.m_122424_(), world.m_8055_(blockpos), world, blockpos_mutable, blockpos);
                WireBlock.m_49908_(blockstate, blockstate1, world, blockpos_mutable, p_196248_4_, p_196248_5_);
            }
            blockpos_mutable.m_122159_(pos, direction).m_122173_(Direction.UP);
            BlockState blockstate3 = world.m_8055_(blockpos_mutable);
            if (blockstate3.m_60713_(Blocks.f_50455_)) {
                continue;
            }
            BlockPos blockpos1 = blockpos_mutable.m_121945_(direction.m_122424_());
            BlockState blockstate2 = blockstate3.m_60728_(direction.m_122424_(), world.m_8055_(blockpos1), world, blockpos_mutable, blockpos1);
            WireBlock.m_49908_(blockstate3, blockstate2, world, blockpos_mutable, p_196248_4_, p_196248_5_);
        }
    }

    protected RedstoneSide getConnectingSide(BlockGetter reader, BlockPos pos, Direction direction) {
        return this.getConnectingSide(reader, pos, direction, !reader.m_8055_(pos.m_7494_()).m_60796_(reader, pos));
    }

    protected RedstoneSide getConnectingSide(BlockGetter reader, BlockPos pos, Direction direction, boolean upCheck) {
        BlockPos blockpos = pos.m_121945_(direction);
        BlockState blockstate = reader.m_8055_(blockpos);
        if (upCheck) {
            boolean flag = this.canSurviveOn(reader, blockpos, blockstate);
            if (flag) {
                if (WireBlock.canConnectTo((BlockState)reader.m_8055_(blockpos.m_7494_()), reader, (BlockPos)blockpos.m_7494_(), null)) {
                    if (blockstate.m_60783_(reader, blockpos, (Direction)direction.m_122424_())) {
                        return RedstoneSide.UP;
                    }
                    return RedstoneSide.SIDE;
                }
            }
        }
        return !(WireBlock.canConnectTo(blockstate, reader, blockpos, direction)) && ((blockstate.m_60796_(reader, blockpos)) || (!(WireBlock.canConnectTo((BlockState)reader.m_8055_(blockpos.m_7495_()), reader, (BlockPos)blockpos.m_7495_(), null)))) ? RedstoneSide.NONE : RedstoneSide.SIDE;
    }

    public boolean m_7898_(BlockState state, LevelReader reader, BlockPos pos) {
        BlockPos blockpos = pos.m_7495_();
        BlockState blockstate = reader.m_8055_(blockpos);
        return this.canSurviveOn(reader, blockpos, blockstate);
    }

    protected boolean canSurviveOn(BlockGetter reader, BlockPos pos, BlockState state) {
        return (state.m_60783_(reader, pos, Direction.UP)) || (!(!state.m_60713_(Blocks.f_50332_)));
    }

    protected void checkCornerChangeAt(Level world, BlockPos pos) {
        if (world.m_8055_(pos).m_60713_(this)) {
            world.m_46672_(pos, this);
            for (Direction direction : Direction.values()) {
                world.m_46672_((BlockPos)pos.m_121945_(direction), this);
            }
        }
    }

    public void m_6807_(BlockState state, Level world, BlockPos pos, BlockState state1, boolean flag) {
        if (!state1.m_60713_((Block)state.m_60734_())) {
            if (!world.f_46443_) {
                Iterator var6 = Direction.Plane.VERTICAL.iterator();
                while (true) {
                    if (!var6.hasNext()) break;
                    Direction direction = (Direction)var6.next();
                    world.m_46672_((BlockPos)pos.m_121945_(direction), this);
                }
                this.updateNeighborsOfNeighboringWires(world, pos);
            }
        }
    }

    public void m_6810_(BlockState state, Level world, BlockPos pos, BlockState state1, boolean flag) {
        if (!flag) {
            if (!state.m_60713_((Block)state1.m_60734_())) {
                super.m_6810_(state, world, pos, state1, flag);
                if (!world.f_46443_) {
                    for (Direction direction : Direction.values()) {
                        world.m_46672_((BlockPos)pos.m_121945_(direction), this);
                    }
                    this.updateNeighborsOfNeighboringWires(world, pos);
                }
            }
        }
    }

    protected void updateNeighborsOfNeighboringWires(Level world, BlockPos pos) {
        Iterator var3 = Direction.Plane.HORIZONTAL.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            Direction direction = (Direction)var3.next();
            this.checkCornerChangeAt(world, (BlockPos)pos.m_121945_(direction));
        }
        var3 = Direction.Plane.HORIZONTAL.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            Direction direction1 = (Direction)var3.next();
            BlockPos blockpos = pos.m_121945_(direction1);
            if (world.m_8055_(blockpos).m_60796_(world, blockpos)) {
                this.checkCornerChangeAt(world, (BlockPos)blockpos.m_7494_());
                continue;
            }
            this.checkCornerChangeAt(world, (BlockPos)blockpos.m_7495_());
        }
    }

    public void m_6861_(BlockState state, Level world, BlockPos pos, Block block, BlockPos pos1, boolean flag) {
        if (!world.f_46443_ && !state.m_60710_(world, pos)) {
            WireBlock.m_49950_(state, world, pos);
            world.m_7471_(pos, false);
        }
    }

    protected static boolean canConnectTo(BlockState state, BlockGetter world, BlockPos pos, @Nullable Direction direction) {
        return state.m_60713_((Block)WitherStormModBlocks.TAINTED_DUST.get());
    }

    protected void spawnParticlesAlongLine(Level world, RandomSource random, BlockPos pos, Vector3f colors, Direction direction, Direction direction1, float f3, float f4) {
        float f = f4 - f3;
        if (random.m_188501_() < 0.2f * f) {
            float f1 = 0.4375f;
            float f2 = f3 + f * random.m_188501_();
            double d0 = 0.5 + (double)(f1 * (float)direction.m_122429_()) + (double)(f2 * (float)direction1.m_122429_());
            double d1 = 0.5 + (double)(f1 * (float)direction.m_122430_()) + (double)(f2 * (float)direction1.m_122430_());
            double d2 = 0.5 + (double)(f1 * (float)direction.m_122431_()) + (double)(f2 * (float)direction1.m_122431_());
            world.m_7106_(new DustParticleOptions(new Vector3f(colors.x(), colors.y(), colors.z()), 1f), (double)pos.m_123341_() + d0, (double)pos.m_123342_() + d1, (double)pos.m_123343_() + d2, 0.0, 0.0, 0.0);
        }
    }

    public void m_214162_(BlockState state, Level world, BlockPos pos, RandomSource random) {
        Iterator var5 = Direction.Plane.HORIZONTAL.iterator();
        while (true) {
            if (!var5.hasNext()) break;
            Direction direction = (Direction)var5.next();
            RedstoneSide redstoneside = (RedstoneSide)state.m_61143_((Property)PROPERTY_BY_DIRECTION.get(direction));
            switch (WireBlock.1.$SwitchMap$net$minecraft$world$level$block$state$properties$RedstoneSide[redstoneside.ordinal()]) {
                case 1:
                    this.spawnParticlesAlongLine(world, random, pos, this.color, direction, Direction.UP, -0.5f, 0.5f);
                case 2:
                    this.spawnParticlesAlongLine(world, random, pos, this.color, Direction.DOWN, direction, 0f, 0.5f);
                    break;
                case 3:
                default:
                    this.spawnParticlesAlongLine(world, random, pos, this.color, Direction.DOWN, direction, 0f, 0.3f);
            }
        }
    }

    public BlockState m_6843_(BlockState state, Rotation rotation) {
        switch (WireBlock.1.$SwitchMap$net$minecraft$world$level$block$Rotation[rotation.ordinal()]) {
            case 1:
                return (BlockState)((BlockState)((BlockState)((BlockState)state.m_61124_(NORTH, (RedstoneSide)state.m_61143_(SOUTH))).m_61124_(EAST, (RedstoneSide)state.m_61143_(WEST))).m_61124_(SOUTH, (RedstoneSide)state.m_61143_(NORTH))).m_61124_(WEST, (RedstoneSide)state.m_61143_(EAST));
            case 2:
                return (BlockState)((BlockState)((BlockState)((BlockState)state.m_61124_(NORTH, (RedstoneSide)state.m_61143_(EAST))).m_61124_(EAST, (RedstoneSide)state.m_61143_(SOUTH))).m_61124_(SOUTH, (RedstoneSide)state.m_61143_(WEST))).m_61124_(WEST, (RedstoneSide)state.m_61143_(NORTH));
            case 3:
                return (BlockState)((BlockState)((BlockState)((BlockState)state.m_61124_(NORTH, (RedstoneSide)state.m_61143_(WEST))).m_61124_(EAST, (RedstoneSide)state.m_61143_(NORTH))).m_61124_(SOUTH, (RedstoneSide)state.m_61143_(EAST))).m_61124_(WEST, (RedstoneSide)state.m_61143_(SOUTH));
            default:
                return state;
        }
    }

    public BlockState m_6943_(BlockState state, Mirror mirror) {
        switch (WireBlock.1.$SwitchMap$net$minecraft$world$level$block$Mirror[mirror.ordinal()]) {
            case 1:
                return (BlockState)((BlockState)state.m_61124_(NORTH, (RedstoneSide)state.m_61143_(SOUTH))).m_61124_(SOUTH, (RedstoneSide)state.m_61143_(NORTH));
            case 2:
                return (BlockState)((BlockState)state.m_61124_(EAST, (RedstoneSide)state.m_61143_(WEST))).m_61124_(WEST, (RedstoneSide)state.m_61143_(EAST));
            default:
                return super.m_6943_(state, mirror);
        }
    }

    protected void m_7926_(StateDefinition.Builder<Block, BlockState> builder) {
        Property[] tmp0 = new Property[4];
        tmp0[0] = NORTH;
        tmp0[1] = EAST;
        tmp0[2] = SOUTH;
        tmp0[3] = WEST;
        builder.m_61104_(tmp0);
    }

    public Vector3f getColor() {
        return this.color;
    }
}
