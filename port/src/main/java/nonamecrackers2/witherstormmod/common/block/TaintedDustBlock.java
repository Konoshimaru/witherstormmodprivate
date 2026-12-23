package nonamecrackers2.witherstormmod.common.block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.joml.Vector3f;

public class TaintedDustBlock extends RedStoneWireBlock {
    private static final DustParticleOptions TAINTED_DUST_PARTICLE =
        new DustParticleOptions(new Vector3f(0.29F, 0.125F, 0.165F), 1.0F);

    public TaintedDustBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextFloat() < 0.2F) {
            double x = pos.getX() + 0.25D + random.nextDouble() * 0.5D;
            double y = pos.getY() + 0.0625D;
            double z = pos.getZ() + 0.25D + random.nextDouble() * 0.5D;
            level.addParticle(TAINTED_DUST_PARTICLE, x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }
}