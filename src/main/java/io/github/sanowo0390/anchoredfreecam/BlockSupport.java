package io.github.sanowo0390.anchoredfreecam;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.BoundingBox;

final class BlockSupport {
    private static final double EPSILON = 1.0e-6;

    private BlockSupport() {}

    static boolean supported(LivingEntity entity) {
        return at(entity.getLocation(), entity.getWidth());
    }

    // Local collision boxes may end within the feet's cell (slabs) or extend
    // up into it from below (fences). Only a touching top face supports feet.
    static boolean at(Location feet, double width) {
        var world = feet.getWorld();
        if (width <= 0 || world == null) return false;
        int cell = (int) Math.floor(feet.getY() + EPSILON);
        int minY = Math.max(cell - 1, world.getMinHeight());
        int maxY = Math.min(cell, world.getMaxHeight() - 1);
        double half = width / 2;
        double left = feet.getX() - half, right = feet.getX() + half;
        double back = feet.getZ() - half, front = feet.getZ() + half;
        for (int x = (int) Math.floor(left); x < right; x++) {
            for (int z = (int) Math.floor(back); z < front; z++) {
                for (int y = minY; y <= maxY; y++) {
                    Block block = world.getBlockAt(x, y, z);
                    Material type = block.getType();
                    // Leave entity-dependent pass-through rules to the server.
                    if (type == Material.AIR || type == Material.SCAFFOLDING || type == Material.POWDER_SNOW) continue;
                    for (BoundingBox box : block.getCollisionShape().getBoundingBoxes()) {
                        if (Math.abs(y + box.getMaxY() - feet.getY()) <= EPSILON
                                && left < x + box.getMaxX() && right > x + box.getMinX()
                                && back < z + box.getMaxZ() && front > z + box.getMinZ()) return true;
                    }
                }
            }
        }
        return false;
    }
}
