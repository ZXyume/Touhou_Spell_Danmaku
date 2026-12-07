package org.zxyume.danmaku.util;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * 子机环绕位置（渲染用几何）。
 *
 * <p>直接以水平朝向角做旋转，避免再构造前/右向量：
 * base = 眼位 + 水平前向 2 格，再沿"背后"方向按圆弧分布，半径 3.5、张角 60°。
 */
public final class OptionGeometry {
    private static final double RADIUS = 3.5;
    private static final double ARC = Math.toRadians(60.0);
    private static final double FORWARD = 2.0;
    private static final double DOWN = -0.4;
    private static final double HOVER = 0.05;

    private OptionGeometry() {
    }

    public static Vec3 getOptionPos(Player player, int index, int total, int ticks, float partialTick) {
        double eyeX = Mth.lerp((double)partialTick, player.xo, player.getX());
        double eyeY = Mth.lerp((double)partialTick, player.yo, player.getY()) + (double)player.getEyeHeight();
        double eyeZ = Mth.lerp((double)partialTick, player.zo, player.getZ());

        float yaw = Mth.lerp(partialTick, player.yRotO, player.getYRot());
        double yawRad = Math.toRadians((double)yaw);
        double sinYaw = Math.sin(yawRad);
        double cosYaw = Math.cos(yawRad);

        // 水平前向（与视角俯仰无关）
        double forwardX = -sinYaw;
        double forwardZ = cosYaw;

        double fraction = total > 1 ? (double)index / (double)(total - 1) - 0.5 : 0.0;
        double arc = fraction * ARC;
        double ringRadius = RADIUS;

        // 背后方向 = 前向取反；右向 = (cosYaw, sinYaw)
        double offsetX = (-forwardX * Math.cos(arc) + cosYaw * Math.sin(arc)) * ringRadius;
        double offsetZ = (-forwardZ * Math.cos(arc) + sinYaw * Math.sin(arc)) * ringRadius;
        double hover = Math.sin((double)((float)ticks + partialTick + (float)(index * 10)) * 0.1) * HOVER;

        return new Vec3(
            eyeX + forwardX * FORWARD + offsetX,
            eyeY + DOWN + hover,
            eyeZ + forwardZ * FORWARD + offsetZ
        );
    }
}
