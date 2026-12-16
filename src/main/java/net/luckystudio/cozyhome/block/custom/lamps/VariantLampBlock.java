package net.luckystudio.cozyhome.block.custom.lamps;
import net.minecraft.world.level.block.BaseEntityBlock;
import com.mojang.serialization.MapCodec;

import net.luckystudio.cozyhome.block.util.enums.VerticalLinearConnectionBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 参数化灯方块：用一个类覆盖 Fabric 版全部 11 种专属灯
 * （形状/火焰粒子/孢子粒子/放置默认染色各不相同）。
 */
public class VariantLampBlock extends AbstractLampBlock {

    public enum LampParticle { NONE, FLAME, SPORE }

    private final VoxelShape singleShape;
    private final VoxelShape headShape;
    private final VoxelShape middleShape;
    private final VoxelShape tailShape;
    private final LampParticle particle;
    private final float flameY;
    private final boolean flameOnlyHead;
    @Nullable
    private final SimpleParticleType sporeType;
    /** 放置时写入方块实体的默认颜色（ARGB；null 表示不染）。 */
    @Nullable
    private final Integer defaultPlacedColor;
    /** 1.21 起方块必须提供 codec；本方块不参与数据驱动序列化。 */
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    public VariantLampBlock(Properties properties, VoxelShape single, VoxelShape head, VoxelShape middle,
                            VoxelShape tail, LampParticle particle, float flameY, boolean flameOnlyHead,
                            @Nullable SimpleParticleType sporeType, @Nullable Integer defaultPlacedColor) {
        super(properties);
        this.singleShape = single;
        this.headShape = head;
        this.middleShape = middle;
        this.tailShape = tail;
        this.particle = particle;
        this.flameY = flameY;
        this.flameOnlyHead = flameOnlyHead;
        this.sporeType = sporeType;
        this.defaultPlacedColor = defaultPlacedColor;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(CONNECTION)) {
            case HEAD -> this.headShape;
            case MIDDLE -> this.middleShape;
            case TAIL -> this.tailShape;
            default -> this.singleShape;
        };
    }

    /** 对应 Fabric IronLampBlock#onPlaced：按物品染色或变体默认色写入方块实体。 */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (this.defaultPlacedColor != null && level.getBlockEntity(pos) instanceof LampBlockEntity lampBlockEntity) {
            int argb = net.luckystudio.cozyhome.util.ModColorHandler.hasStackColor(stack)
                    ? net.luckystudio.cozyhome.util.ModColorHandler.getStackColorArgb(stack)
                    : this.defaultPlacedColor;
            lampBlockEntity.setDyeColor(argb & 0xFFFFFF);
            lampBlockEntity.setChanged();
        }
        super.setPlacedBy(level, pos, state, placer, stack);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        if (this.particle == LampParticle.FLAME) {
            VerticalLinearConnectionBlock connection = state.getValue(CONNECTION);
            if (!this.flameOnlyHead || connection == VerticalLinearConnectionBlock.HEAD
                    || connection == VerticalLinearConnectionBlock.SINGLE) {
                double x = pos.getX() + 0.5D;
                double y = pos.getY() + this.flameY;
                double z = pos.getZ() + 0.5D;
                level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
                level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0.0D, 0.0D, 0.0D);
            }
        } else if (this.particle == LampParticle.SPORE && this.sporeType != null) {
            level.addParticle(this.sporeType,
                    pos.getX() + random.nextDouble(), pos.getY() + 0.7D, pos.getZ() + random.nextDouble(),
                    0.0D, 0.0D, 0.0D);
        }
    }
}
