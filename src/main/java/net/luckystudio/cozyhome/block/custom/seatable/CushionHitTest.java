package net.luckystudio.cozyhome.block.custom.seatable;

import net.luckystudio.cozyhome.block.custom.seatable.couches.CouchBlock;
import net.luckystudio.cozyhome.block.custom.seatable.sofas.SofaBlock;
import net.luckystudio.cozyhome.block.util.ModProperties;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

/** 按靠枕模型的八个顶点和 BER 变换计算世界空间盒体，三种染色操作共用。 */
public final class CushionHitTest {

    private static final double HIT_TOLERANCE = 0.05;
    private static final AABB SEAT_BASE = new AABB(0.0, 2.0 / 16.0, 0.0, 1.0, 8.0 / 16.0, 1.0);

    /** 模型参数分别来自 SofaCushionModel 与 CouchCushionModel 的 cube_r1。 */
    private static final Map<Class<?>, CushionModel> CUSHION_MODELS = Map.of(
            SofaBlock.class, new CushionModel(2.0, 0.2618),
            CouchBlock.class, new CushionModel(1.0, 0.3927)
    );

    private CushionHitTest() {
    }

    public static boolean targetsCushion(SeatWithCushionBlockEntity blockEntity, BlockHitResult hit) {
        if (blockEntity.isEmpty()) return false;
        BlockState state = blockEntity.getBlockState();
        CushionModel model = CUSHION_MODELS.get(state.getBlock().getClass());
        if (model == null) return false;

        // UseOnContext/BlockHitResult 使用世界坐标，必须先减方块原点。
        Vec3 localHit = hit.getLocation().subtract(Vec3.atLowerCornerOf(hit.getBlockPos()));
        // 外扩盒体与基座下缘重叠时，实际座面顶面仍归本体；靠枕侧面命中优先。
        if (hit.getDirection() == Direction.UP && SEAT_BASE.contains(localHit)) return false;
        return worldCushionBounds(state).inflate(HIT_TOLERANCE).contains(localHit);
    }

    /** 让真实靠枕参与方块射线检测；碰撞箱仍由方块类保持为原基座。 */
    public static VoxelShape getCushionShape(BlockState state) {
        CushionModel model = CUSHION_MODELS.get(state.getBlock().getClass());
        return model == null ? Shapes.empty() : Shapes.create(worldCushionBounds(state));
    }

    /** 靠枕模型的 8 个方块局部坐标顶点，射线判定与斜框渲染共用。 */
    public static Vec3[] getCushionVertices(BlockState state) {
        CushionModel model = CUSHION_MODELS.get(state.getBlock().getClass());
        if (model == null) return new Vec3[0];

        double yaw = renderYaw(state);
        Vec3[] vertices = new Vec3[8];
        int index = 0;
        for (double x : new double[]{-5.0, 5.0}) {
            for (double y : new double[]{-10.0, 0.0}) {
                for (double z : new double[]{-1.0, 1.0}) {
                    vertices[index++] = modelToBlock(x, y, z, model, yaw);
                }
            }
        }
        return vertices;
    }

    private static AABB worldCushionBounds(BlockState state) {
        double minX = Double.POSITIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        double maxZ = Double.NEGATIVE_INFINITY;

        for (Vec3 vertex : getCushionVertices(state)) {
            minX = Math.min(minX, vertex.x);
            minY = Math.min(minY, vertex.y);
            minZ = Math.min(minZ, vertex.z);
            maxX = Math.max(maxX, vertex.x);
            maxY = Math.max(maxY, vertex.y);
            maxZ = Math.max(maxZ, vertex.z);
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private static Vec3 modelToBlock(double x, double y, double z, CushionModel model, double yawDegrees) {
        double sin = Math.sin(model.tilt());
        double cos = Math.cos(model.tilt());

        // cube_r1 的 X 倾角为 -tilt；bb_main(0,24,0) 与 cube_r1(0,-8,zOffset)
        // 合成后的旋转 pivot 是 (0,16,zOffset)，不是方块原点或座面。
        double tiltedY = cos * y + sin * z + 16.0;
        double tiltedZ = -sin * y + cos * z + model.zOffset();

        // PoseStack 对顶点按调用逆序生效：模型倾角 → Y 朝向 → X 轴 180° → 平移。
        double yaw = Math.toRadians(yawDegrees);
        double sinYaw = Math.sin(yaw);
        double cosYaw = Math.cos(yaw);
        double rotatedX = cosYaw * x + sinYaw * tiltedZ;
        double rotatedZ = -sinYaw * x + cosYaw * tiltedZ;
        return new Vec3(
                0.5 + rotatedX / 16.0,
                1.5 - tiltedY / 16.0,
                0.5 - rotatedZ / 16.0
        );
    }

    private static float renderYaw(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof SofaBlock) {
            return ModProperties.setSeatRotationFromRotation(state);
        }
        return ModProperties.setSeatRotationFromShape(state) + 180.0F;
    }

    private record CushionModel(double zOffset, double tilt) {
    }
}
