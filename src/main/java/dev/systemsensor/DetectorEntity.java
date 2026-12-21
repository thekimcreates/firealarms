package dev.systemsensor;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class DetectorEntity extends BlockEntity {
    private static final int RADIUS = 5;
    private static final int SCAN_INTERVAL = 10;
    private boolean firstScan = true;

    public DetectorEntity(BlockPos pos, BlockState state) {
        super(SystemSensor.DETECTOR_ENTITY, pos, state);
    }

    static void tick(World world, BlockPos pos, BlockState state, DetectorEntity detector) {
        // Scan immediately on load. Distribute later scans across half a second.
        if (!detector.firstScan && (world.getTime() + pos.hashCode()) % SCAN_INTERVAL != 0) return;
        ServerWorld server = (ServerWorld) world;
        boolean alarm = detects(server, pos, ((DetectorBlock) state.getBlock()).smoke);
        if (detector.firstScan || state.get(DetectorBlock.ACTIVE) != alarm) {
            detector.firstScan = false;
            server.setBlockState(pos, state.with(DetectorBlock.ACTIVE, alarm), Block.NOTIFY_LISTENERS);
            AlarmNetwork.get(server).signal(server, pos, alarm);
        }
    }

    // The lower half of a sphere, including the horizontal plane and the boundary.
    // Query at most four loaded chunks. Never generate terrain for a detector.
    static boolean detects(ServerWorld world, BlockPos origin, boolean smoke) {
        int x0 = origin.getX(), z0 = origin.getZ();
        var cursor = new BlockPos.Mutable();
        for (int cx = (x0 - RADIUS) >> 4; cx <= (x0 + RADIUS) >> 4; cx++) {
            for (int cz = (z0 - RADIUS) >> 4; cz <= (z0 + RADIUS) >> 4; cz++) {
                var chunk = world.getChunkManager().getWorldChunk(cx, cz, false);
                if (chunk == null) continue;
                int minX = Math.max(-RADIUS, cx * 16 - x0), maxX = Math.min(RADIUS, cx * 16 + 15 - x0);
                int minZ = Math.max(-RADIUS, cz * 16 - z0), maxZ = Math.min(RADIUS, cz * 16 + 15 - z0);
                for (int dx = minX; dx <= maxX; dx++) {
                    for (int dz = minZ; dz <= maxZ; dz++) {
                        int remaining = RADIUS * RADIUS - dx * dx - dz * dz;
                        for (int down = 0; down * down <= remaining; down++) {
                            var state = chunk.getBlockState(cursor.set(x0 + dx, origin.getY() - down, z0 + dz));
                            if (state.isAir()) continue;
                            if (state.isIn(BlockTags.FIRE) || state.getFluidState().isIn(FluidTags.LAVA)
                                    || (smoke && CampfireBlock.isLitCampfire(state))) return true;
                        }
                    }
                }
            }
        }
        return false;
    }
}
