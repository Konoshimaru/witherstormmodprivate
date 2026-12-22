package nonamecrackers2.witherstormmod.common.block;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Decorative, non-cubic tainted remains. The block models are the original Blockbench
 * meshes; these shapes provide matching approximate selection/collision bounds and avoid
 * treating the cutout meshes as opaque full cubes.
 */
public class TaintedStatue extends Block {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

   public static final VoxelShape ZOMBIE_SITTING = union(
      shapeBox(4, 9, 3, 12, 17, 11),
      shapeBox(4, 1, 9, 12, 13, 14),
      shapeBox(0, 0, 6, 4, 13, 11),
      shapeBox(12, 0, 8, 17, 13, 13),
      shapeBox(0, 0, 1, 16, 5, 14));

   public static final VoxelShape ZOMBIE_WALL = union(
      shapeBox(2, 0, 10, 16, 25, 19));

   public static final VoxelShape ZOMBIE_LYING = union(
      shapeBox(4, 0, 13, 12, 6, 22),
      shapeBox(4, 0, 2, 12, 4, 14),
      shapeBox(-2, 0, 3, 2, 4, 16),
      shapeBox(11, 0, 9, 24, 4, 14),
      shapeBox(2, 0, -9, 16, 4, 5));

   public static final VoxelShape BONE_PILE = union(
      shapeBox(1, 0, 2, 11, 5, 16),
      shapeBox(9, 0, -3, 12, 3, 10),
      shapeBox(12, 3, 1, 15, 16, 4),
      shapeBox(10, 0, 4, 13, 6, 7));

   public static final VoxelShape SKELETON_WALL = union(
      shapeBox(2, 0, 10, 16, 25, 19));

   public static final VoxelShape SKULL_CEILING = union(
      shapeBox(4, 9, 4, 12, 19, 13));

   private final VoxelShape northShape;
   private final Map<Direction, VoxelShape> rotatedShapes = new EnumMap<>(Direction.class);

   public TaintedStatue(Properties properties, VoxelShape shape) {
      super(properties.noOcclusion());
      this.northShape = shape;
      this.rotatedShapes.put(Direction.NORTH, shape);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
   }

   private static VoxelShape shapeBox(double x0, double y0, double z0,
         double x1, double y1, double z1) {
      return Shapes.box(x0 / 16.0D, y0 / 16.0D, z0 / 16.0D,
         x1 / 16.0D, y1 / 16.0D, z1 / 16.0D);
   }

   private static VoxelShape union(VoxelShape... shapes) {
      VoxelShape result = Shapes.empty();
      for (VoxelShape shape : shapes) {
         result = Shapes.or(result, shape);
      }
      return result;
   }

   private VoxelShape shapeFor(BlockState state) {
      Direction facing = state.getValue(FACING);
      return this.rotatedShapes.computeIfAbsent(facing, direction -> {
         if (direction == Direction.NORTH) {
            return this.northShape;
         }
         VoxelShape rotated = Shapes.empty();
         for (AABB box : this.northShape.toAabbs()) {
            AABB transformed;
            switch (direction) {
               case EAST -> transformed = new AABB(
                  1.0D - box.maxZ, box.minY, box.minX,
                  1.0D - box.minZ, box.maxY, box.maxX);
               case SOUTH -> transformed = new AABB(
                  1.0D - box.maxX, box.minY, 1.0D - box.maxZ,
                  1.0D - box.minX, box.maxY, 1.0D - box.minZ);
               case WEST -> transformed = new AABB(
                  box.minZ, box.minY, 1.0D - box.maxX,
                  box.maxZ, box.maxY, 1.0D - box.minX);
               default -> transformed = box;
            }
            rotated = Shapes.or(rotated, Shapes.create(transformed));
         }
         return rotated;
      });
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.shapeFor(state);
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.shapeFor(state);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   @Override
   protected BlockState rotate(BlockState state, Rotation rotation) {
      return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
   }

   @Override
   protected BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation(state.getValue(FACING)));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(FACING);
   }
}
