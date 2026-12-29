package io.github.sanowo0390.anchoredfreecam;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.BoundingBox;

final class BambooSupport {
    private static final double EPSILON = 1.0e-6;

    private BambooSupport() {}

    static boolean supported(LivingEntity entity) {
        return at(entity.getLocation(), entity.getWidth());
    }

    // A stalk's collision shape is offset within its block. Check all cells
    // under the footprint, including the one touched only by the player's edge.
    static boolean at(Location feet, double width) {
        double top = Math.rint(feet.getY());
        if (Math.abs(feet.getY() - top) > EPSILON || width <= 0 || feet.getWorld() == null) return false;
        int y = (int) top - 1;
        if (y < feet.getWorld().getMinHeight() || y >= feet.getWorld().getMaxHeight()) return false;
        double half = width / 2;
        double left = feet.getX() - half, right = feet.getX() + half;
        double back = feet.getZ() - half, front = feet.getZ() + half;
        for (int x = (int) Math.floor(left); x < right; x++) {
            for (int z = (int) Math.floor(back); z < front; z++) {
                Block block = feet.getWorld().getBlockAt(x, y, z);
                if (block.getType() != Material.BAMBOO) continue;
                for (BoundingBox box : block.getCollisionShape().getBoundingBoxes()) {
                    if (Math.abs(box.getMaxY() - 1) <= EPSILON
                            && left < x + box.getMaxX() && right > x + box.getMinX()
                            && back < z + box.getMaxZ() && front > z + box.getMinZ()) return true;
                }
            }
        }
        return false;
    }
}
