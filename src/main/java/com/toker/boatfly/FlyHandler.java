// java, FlyHandler.java, fabric client mod, target: minecraft 1.21.11
package com.toker.boatfly;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public final class FlyHandler {

    private static final double horizontal_speed = 0.85;
    private static final double ascend_speed = 0.6;
    private static final double descend_speed = 0.9; // ctrl: forced, overrides ascend/hover

    private FlyHandler() {}

    public static void apply(MinecraftClient client, BoatEntity boat) {
        GameOptions opts = client.options;
        double yaw_rad = Math.toRadians(client.player.getYaw());

        double forward = 0;
        if (opts.forwardKey.isPressed()) forward += 1;
        if (opts.backKey.isPressed()) forward -= 1;

        double strafe = 0;
        if (opts.leftKey.isPressed()) strafe += 1;
        if (opts.rightKey.isPressed()) strafe -= 1;

        double dx = 0;
        double dz = 0;
        if (forward != 0 || strafe != 0) {
            double len = Math.sqrt(forward * forward + strafe * strafe);
            forward /= len;
            strafe /= len;
            dx = (-Math.sin(yaw_rad) * forward + Math.cos(yaw_rad) * strafe) * horizontal_speed;
            dz = (Math.cos(yaw_rad) * forward + Math.sin(yaw_rad) * strafe) * horizontal_speed;
        }

        net.minecraft.client.util.Window window = client.getWindow();
        boolean ctrl_down = InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_LEFT_CONTROL)
                || InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_RIGHT_CONTROL);

        double dy;
        if (ctrl_down) {
            dy = -descend_speed;
        } else if (opts.jumpKey.isPressed()) {
            dy = ascend_speed;
        } else {
            dy = 0; // hover — overwritten every tick, so vanilla gravity never accumulates
        }

        boat.setVelocity(new Vec3d(dx, dy, dz));
    }
}
