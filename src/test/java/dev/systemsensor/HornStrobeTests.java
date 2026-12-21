package dev.systemsensor;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

import static dev.systemsensor.HornStrobeBlock.*;

public final class HornStrobeTests implements FabricGameTest {
    private static final BlockPos WALL = new BlockPos(3, 2, 3);

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void wallMount(TestContext test) {
        for (var model : new Appliance[]{Appliance.P2RLED, Appliance.P2WLED, Appliance.SRLED, Appliance.SWLED}) {
            checkMount(test, (BlockItem) SystemSensor.strobe(model).asItem(), 5, 5 * 119.4 / 144, 5 * 52.6 / 144);
        }
        for (var model : new Appliance[]{Appliance.P2GRKLED, Appliance.P2GWKLED}) {
            checkMount(test, (BlockItem) SystemSensor.strobe(model).asItem(), 5 * 148.0 / 144, 5 * 95.5 / 144, 5 * 94.5 / 144);
        }
        for (var model : new Appliance[]{Appliance.P2RLED_LF, Appliance.P2WLED_LF}) {
            checkMount(test, (BlockItem) SystemSensor.strobe(model).asItem(), 5, 5 * 119.4 / 144, 5 * 55.8 / 144);
            test.assertTrue(model.tone == Appliance.Tone.LOW_FREQUENCY, "Incorrect wall tone");
        }
        checkMount(test, SystemSensor.NBG_12LX_ITEM, 5 * 139.7 / 144, 5 * 104.67 / 144, 5 * 35.31 / 144);
        test.complete();
    }

    private void checkMount(TestContext test, BlockItem item, double height, double width, double depth) {
        var player = test.createMockPlayer(GameMode.CREATIVE);
        test.setBlockState(WALL, Blocks.STONE);
        BlockPos abs = test.getAbsolutePos(WALL);
        for (var side : Direction.values()) {
            var hit = new BlockHitResult(Vec3d.ofCenter(abs).offset(side, 0.5), side, abs, false);
            var stack = new ItemStack(item);
            var context = new ItemPlacementContext(player, Hand.MAIN_HAND, stack, hit);
            var result = item.place(context);
            if (side.getAxis().isVertical()) {
                test.assertFalse(result.isAccepted(), "Mounting on a floor or ceiling must fail");
                continue;
            }
            test.assertTrue(result.isAccepted(), "Mount failed on " + side);
            BlockPos alarm = WALL.offset(side);
            test.expectBlock(item.getBlock(), alarm);
            test.expectBlockProperty(alarm, FACING, side);
            test.expectBlockProperty(alarm, ACTIVE, false);
            var outline = test.getBlockState(alarm).getOutlineShape(test.getWorld(), abs.offset(side)).getBoundingBox();
            test.assertTrue(Math.abs(outline.getLengthY() * 16 - height) < 0.00001, "Incorrect model height");
            boolean alongZ = side.getAxis() == Direction.Axis.Z;
            test.assertTrue(Math.abs(outline.getLengthX() * 16 - (alongZ ? width : depth)) < 0.00001, "X size");
            test.assertTrue(Math.abs(outline.getLengthZ() * 16 - (alongZ ? depth : width)) < 0.00001, "Z size");
        }
        test.removeBlock(WALL);
        for (var side : Direction.Type.HORIZONTAL) test.expectBlock(Blocks.AIR, WALL.offset(side));
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void ceilingMount(TestContext test) {
        for (var model : new Appliance[]{Appliance.SCRLED, Appliance.SCWLED, Appliance.PC2RLED, Appliance.PC2WLED}) {
            checkCeiling(test, SystemSensor.strobe(model), 173.5, 52.6);
        }
        for (var model : new Appliance[]{Appliance.PC2RLED_LF, Appliance.PC2WLED_LF}) {
            checkCeiling(test, SystemSensor.strobe(model), 172.7, 55.8);
        }
        for (var model : new Appliance[]{Appliance.PC2RKLED, Appliance.PC2WKLED}) {
            checkCeiling(test, SystemSensor.strobe(model), 177.3, 118.4);
        }
        checkCeiling(test, SystemSensor.FST_951, 156, 51);
        checkCeiling(test, SystemSensor.FSP_951, 156, 51);
        test.complete();
    }

    private void checkCeiling(TestContext test, MountedDeviceBlock block, double diameter, double depth) {
        var player = test.createMockPlayer(GameMode.CREATIVE);
        test.setBlockState(WALL, Blocks.STONE);
        BlockPos abs = test.getAbsolutePos(WALL);
        var item = (BlockItem) block.asItem();
        for (var side : Direction.values()) {
            var hit = new BlockHitResult(Vec3d.ofCenter(abs).offset(side, 0.5), side, abs, false);
            var context = new ItemPlacementContext(player, Hand.MAIN_HAND, new ItemStack(item), hit);
            var result = item.place(context);
            test.assertTrue(result.isAccepted() == (side == Direction.DOWN), "Incorrect mount face " + side);
        }
        var pos = WALL.down();
        test.expectBlock(block, pos);
        test.expectBlockProperty(pos, ACTIVE, false);
        var shape = test.getBlockState(pos).getOutlineShape(test.getWorld(), abs.down());
        var box = shape.getBoundingBox();
        test.assertTrue(Math.abs(box.getLengthX() - diameter * BLOCKS_PER_MM) < 1e-6, "Diameter X");
        test.assertTrue(Math.abs(box.getLengthZ() - diameter * BLOCKS_PER_MM) < 1e-6, "Diameter Z");
        test.assertTrue(Math.abs(box.getLengthY() - depth * BLOCKS_PER_MM) < 1e-6 && box.maxY == 1, "Depth");
        test.removeBlock(WALL);
        test.expectBlock(Blocks.AIR, pos);
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "mixed", tickLimit = 115)
    public void mixedDevices(TestContext test) {
        BlockPos station = new BlockPos(4,1,2);
        test.setBlockState(station.north(), Blocks.STONE);
        test.setBlockState(station, SystemSensor.NBG_12LX.getDefaultState().with(FACING, Direction.SOUTH));
        var positions = new java.util.ArrayList<BlockPos>();
        int ceiling = 0, wall = 0;
        for (var block : SystemSensor.STROBES) {
            var model = block.appliance;
            BlockPos pos;
            if (model.ceiling) {
                pos = new BlockPos(1 + ceiling % 4, 4, 3 + ceiling / 4);
                test.setBlockState(pos.up(), Blocks.STONE);
                ceiling++;
            } else {
                pos = new BlockPos(1 + wall % 3, 1 + wall / 3, 2);
                test.setBlockState(pos.north(), Blocks.STONE);
                wall++;
            }
            positions.add(pos);
            test.setBlockState(pos, block.getDefaultState().with(FACING, Direction.SOUTH));
            test.useBlock(pos);
            test.expectBlockProperty(pos, ACTIVE, true);
            test.expectBlockProperty(pos, LIT, true);
            var entity = test.getWorld().getBlockEntity(test.getAbsolutePos(pos));
            boolean audible = switch (model) {
                case SRLED, SWLED, SCRLED, SCWLED -> false;
                default -> true;
            };
            test.assertTrue(entity.onSyncedBlockEvent(1, 0) == audible, "Incorrect audio for " + model);
            test.useBlock(pos);
            test.expectBlockProperty(pos, ACTIVE, false);
            test.expectBlockProperty(pos, LIT, false);
        }
        test.assertTrue(wall == 8 && ceiling == 8, "Missing models");
        test.useBlock(station);
        long start = test.getWorld().getTime();
        test.runAtEveryTick(() -> {
            long t = test.getWorld().getTime() - start;
            if (t == 81) test.useBlock(station);
            for (var pos : positions) {
                test.expectBlockProperty(pos, ACTIVE, t < 81);
                test.expectBlockProperty(pos, LIT, t < 81 && t % 20 < 2);
            }
            if (t == 103) test.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void creativeTab(TestContext test) {
        var world = test.getWorld();
        ItemGroups.updateDisplayContext(world.getEnabledFeatures(), true, world.getRegistryManager());
        var tab = Registries.ITEM_GROUP.get(SystemSensor.id("devices"));
        test.assertTrue(tab != null && tab.getDisplayStacks().size() == 19, "Expected a 19-item mod tab");
        test.assertTrue(tab.contains(SystemSensor.NBG_12LX_ITEM.getDefaultStack()), "Missing station");
        for (var detector : java.util.List.of(SystemSensor.FST_951, SystemSensor.FSP_951)) {
            var stack = detector.asItem().getDefaultStack();
            test.assertTrue(tab.contains(stack), "Missing detector");
            test.assertTrue(Registries.ITEM_GROUP.getOrThrow(ItemGroups.SEARCH).contains(stack), "Detector missing in search");
        }
        for (var model : Appliance.values()) {
            var block = SystemSensor.strobe(model);
            var id = SystemSensor.id(model.id);
            test.assertTrue(Registries.BLOCK.get(id) == block && Registries.ITEM.get(id) == block.asItem(), "Missing " + id);
            var stack = block.asItem().getDefaultStack();
            test.assertTrue(tab.contains(stack), "Missing tab item " + id);
            test.assertTrue(Registries.ITEM_GROUP.getOrThrow(ItemGroups.SEARCH).contains(stack), "Not searchable " + id);
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 120)
    public void activation(TestContext test) {
        BlockPos pos = WALL.south();
        test.setBlockState(WALL, Blocks.STONE);
        test.setBlockState(pos, SystemSensor.P2RLED.getDefaultState().with(FACING, Direction.SOUTH));
        test.useBlock(pos);
        test.expectBlockProperty(pos, ACTIVE, true);
        test.expectBlockProperty(pos, LIT, true);
        long start = test.getWorld().getTime();
        test.runAtEveryTick(() -> {
            long t = test.getWorld().getTime() - start;
            if (t < 85) {
                test.expectBlockProperty(pos, ACTIVE, true);
                test.expectBlockProperty(pos, LIT, t % 20 < 2);
            } else if (t == 85) {
                test.useBlock(pos);
                test.expectBlockProperty(pos, ACTIVE, false);
                test.expectBlockProperty(pos, LIT, false);
                test.useBlock(pos);
                test.expectBlockProperty(pos, LIT, true);
            } else if (t == 86) {
                test.useBlock(pos);
                test.expectBlockProperty(pos, LIT, false);
            } else if (t > 86) {
                test.expectBlockProperty(pos, ACTIVE, false);
                test.expectBlockProperty(pos, LIT, false);
                if (t >= 109) test.complete();
            }
        });
    }

    // Separate batch so an intentional global activation cannot affect the local timer test.
    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "network")
    public void pullAndReset(TestContext test) {
        BlockPos station = WALL.south(), left = WALL.west(), right = WALL.east(), late = WALL.north();
        test.setBlockState(WALL, Blocks.STONE);
        test.setBlockState(station, SystemSensor.NBG_12LX.getDefaultState().with(FACING, Direction.SOUTH));
        test.setBlockState(left, SystemSensor.P2RLED.getDefaultState().with(FACING, Direction.WEST));
        test.setBlockState(right, SystemSensor.P2RLED.getDefaultState().with(FACING, Direction.EAST));
        test.useBlock(left);
        test.useBlock(station);
        test.expectBlockProperty(station, ACTIVE, true);
        test.expectBlockProperty(left, LIT, true);
        test.expectBlockProperty(right, LIT, true);
        test.runAtTick(6, () -> {
            test.expectBlockProperty(right, LIT, false);
            test.setBlockState(late, SystemSensor.P2RLED.getDefaultState());
        });
        test.runAtTick(10, () -> {
            test.expectBlockProperty(late, ACTIVE, true);
            test.expectBlockProperty(late, LIT, false);
        });
        test.runAtTick(20, () -> {
            for (BlockPos pos : new BlockPos[]{left, right, late}) test.expectBlockProperty(pos, LIT, true);
            test.useBlock(station);
            test.expectBlockProperty(station, ACTIVE, false);
            for (BlockPos pos : new BlockPos[]{left, right, late}) {
                test.expectBlockProperty(pos, ACTIVE, false);
                test.expectBlockProperty(pos, LIT, false);
            }
            test.useBlock(station);
            test.expectBlockProperty(left, ACTIVE, true);
            test.removeBlock(station);
            test.expectBlockProperty(left, ACTIVE, false);
            test.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "dimensions")
    public void severalStations(TestContext test) {
        var world = test.getWorld();
        var nether = world.getServer().getWorld(World.NETHER);
        BlockPos first = WALL.south(), second = WALL.north(), local = WALL.east();
        BlockPos remote = new BlockPos(1, 96, 1);
        nether.getChunk(0, 0);
        nether.setBlockState(remote.north(), Blocks.STONE.getDefaultState());
        nether.setBlockState(remote, SystemSensor.P2RLED.getDefaultState().with(FACING, Direction.SOUTH));
        test.setBlockState(WALL, Blocks.STONE);
        test.setBlockState(first, SystemSensor.NBG_12LX.getDefaultState().with(FACING, Direction.SOUTH));
        test.setBlockState(second, SystemSensor.NBG_12LX.getDefaultState());
        test.setBlockState(local, SystemSensor.P2RLED.getDefaultState().with(FACING, Direction.EAST));
        test.useBlock(first);
        test.assertTrue(nether.getBlockState(remote).get(LIT), "Nether horn failed to flash");
        test.useBlock(local);
        test.expectBlockProperty(local, ACTIVE, true);
        test.useBlock(second);
        test.expectBlockProperty(second, ACTIVE, true);
        var registries = world.getRegistryManager();
        var data = AlarmNetwork.get(world).writeNbt(new NbtCompound(), registries);
        var restored = AlarmNetwork.read(data, registries);
        test.assertTrue(restored.active(), "Pulls lost on reload");
        test.assertFalse(restored.toggle(world, test.getAbsolutePos(second)), "Second latch lost on reload");
        test.assertFalse(restored.active(), "Reset did not clear all latches");
        test.removeBlock(first);
        test.expectBlockProperty(local, ACTIVE, true);
        test.useBlock(second);
        test.expectBlockProperty(local, ACTIVE, false);
        test.assertFalse(nether.getBlockState(remote).get(ACTIVE), "Nether horn missed reset");
        nether.removeBlock(remote, false);
        nether.removeBlock(remote.north(), false);
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "distance", tickLimit = 600)
    public void remoteChunk(TestContext test) {
        var world = test.getWorld();
        BlockPos station = WALL.south();
        test.setBlockState(WALL, Blocks.STONE);
        test.setBlockState(station, SystemSensor.NBG_12LX.getDefaultState().with(FACING, Direction.SOUTH));
        BlockPos distant = test.getAbsolutePos(station).east(1024);
        int cx = distant.getX() >> 4, cz = distant.getZ() >> 4;
        world.getChunk(cx, cz);
        world.setBlockState(distant.north(), Blocks.STONE.getDefaultState());
        world.setBlockState(distant, SystemSensor.P2RLED.getDefaultState().with(FACING, Direction.SOUTH));
        test.useBlock(station);
        test.assertTrue(world.getBlockState(distant).get(ACTIVE), "Distant strobe failed to start");
        // Let the temporary chunk ticket expire before resetting.
        test.runAtEveryTick(() -> {
            if (!world.isChunkLoaded(distant) && test.getBlockState(station).get(ACTIVE)) {
                test.useBlock(station);
                test.assertFalse(world.isChunkLoaded(distant), "Reset force-loaded the remote chunk");
                world.getChunk(cx, cz);
                test.waitAndRun(1, () -> {
                    test.assertFalse(world.getBlockState(distant).get(ACTIVE), "Missed reset on reload");
                    test.assertFalse(world.getBlockState(distant).get(LIT), "Stale flash on reload");
                    world.removeBlock(distant, false);
                    world.removeBlock(distant.north(), false);
                    test.complete();
                });
            }
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "range")
    public void detectorRange(TestContext test) {
        var world = test.getWorld();
        // Start beside a chunk boundary and exercise both sides of it.
        var corner = test.getAbsolutePos(WALL).up(15);
        var center = new BlockPos(corner.getX() & ~15, corner.getY(), corner.getZ() & ~15);
        for (int x : new int[]{-1, 0}) for (int z : new int[]{-1, 0}) {
            world.getChunk((center.getX() >> 4) + x, (center.getZ() >> 4) + z);
        }
        for (int[] delta : new int[][]{{5,0,0},{-5,0,0},{0,0,5},{0,0,-5},{0,-5,0},
                {3,-4,0},{-3,0,-4},{2,-3,3},{0,1,1},{5,-1,0},{0,-6,0},{0,0,-6},{4,-3,1},{4,-4,4}}) {
            var pos = center.add(delta[0], delta[1], delta[2]);
            world.setBlockState(pos, Blocks.LAVA.getDefaultState());
            boolean inside = pos.getY() <= center.getY() && pos.getSquaredDistance(center) <= 25;
            for (boolean smoke : new boolean[]{true, false}) {
                test.assertTrue(DetectorEntity.detects(world, center, smoke) == inside, "Lava boundary " + pos.subtract(center));
            }
            world.setBlockState(pos, Blocks.AIR.getDefaultState());
        }
        var below = center.down(5);
        world.setBlockState(below, Blocks.LAVA.getDefaultState().with(net.minecraft.block.FluidBlock.LEVEL, 3));
        test.assertTrue(DetectorEntity.detects(world, center, false), "Missed flowing lava");
        world.setBlockState(below, Blocks.AIR.getDefaultState());
        for (var camp : new net.minecraft.block.Block[]{Blocks.CAMPFIRE, Blocks.SOUL_CAMPFIRE}) {
            for (boolean lit : new boolean[]{true, false}) {
                world.setBlockState(below, camp.getDefaultState().with(LIT, lit));
                test.assertFalse(DetectorEntity.detects(world, center, false), "Heat head responded to campfire");
                test.assertTrue(DetectorEntity.detects(world, center, true) == lit, "Campfire state ignored");
            }
            world.setBlockState(below, Blocks.AIR.getDefaultState());
        }
        test.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE, batchId = "automatic", tickLimit = 125)
    public void automaticAlarm(TestContext test) {
        BlockPos heat = new BlockPos(2,5,2), smoke = heat.east(2), source = heat.down(4).east();
        BlockPos station = new BlockPos(1,2,1);
        test.setBlockState(station.north(), Blocks.STONE);
        test.setBlockState(station, SystemSensor.NBG_12LX.getDefaultState().with(FACING, Direction.SOUTH));
        test.setBlockState(heat.up(), Blocks.STONE);
        test.setBlockState(smoke.up(), Blocks.STONE);
        test.setBlockState(heat, SystemSensor.FST_951);
        test.setBlockState(smoke, SystemSensor.FSP_951);
        var receivers = new java.util.ArrayList<BlockPos>();
        int i = 0;
        for (var block : SystemSensor.STROBES) {
            BlockPos p = block.ceiling ? new BlockPos(1 + i%4, 5, 3 + i/4)
                                       : new BlockPos(1 + i%4, 1 + (i-8)/4, 5);
            test.setBlockState(block.ceiling ? p.up() : p.south(), Blocks.STONE);
            test.setBlockState(p, block);
            receivers.add(p);
            i++;
        }
        java.util.function.Consumer<Boolean> expect = active -> {
            for (var p : receivers) test.expectBlockProperty(p, ACTIVE, active);
        };
        test.setBlockState(source.down(), Blocks.NETHERRACK);
        test.setBlockState(source, Blocks.CAMPFIRE);
        test.waitAndRun(13, () -> {
            test.expectBlockProperty(heat, ACTIVE, false);
            test.expectBlockProperty(smoke, ACTIVE, true);
            test.expectBlockProperty(station, ACTIVE, false);
            expect.accept(true);
            var world = test.getWorld();
            var data = AlarmNetwork.get(world).writeNbt(new NbtCompound(), world.getRegistryManager());
            test.assertTrue(AlarmNetwork.read(data, world.getRegistryManager()).active(), "Detection lost after saving");
            data.remove("Detected");
            test.assertFalse(AlarmNetwork.read(data, world.getRegistryManager()).active(), "Old saves must load idle");
            test.setBlockState(source, Blocks.CAMPFIRE.getDefaultState().with(LIT, false));
        });
        test.waitAndRun(26, () -> {
            expect.accept(false);
            test.setBlockState(source, Blocks.FIRE);
        });
        test.waitAndRun(39, () -> {
            test.expectBlockProperty(heat, ACTIVE, true);
            test.expectBlockProperty(smoke, ACTIVE, true);
            expect.accept(true);
            long before = AlarmNetwork.get(test.getWorld()).revision();
            test.useBlock(station);
            test.useBlock(station);
            test.expectBlockProperty(station, ACTIVE, false);
            test.removeBlock(smoke);
            expect.accept(true);
            test.assertTrue(before == AlarmNetwork.get(test.getWorld()).revision(), "Alarm phase restarted");
        });
        test.waitAndRun(52, () -> {
            expect.accept(true);
            test.useBlock(station);
            test.setBlockState(source, Blocks.AIR);
        });
        test.waitAndRun(65, () -> {
            test.expectBlockProperty(heat, ACTIVE, false);
            expect.accept(true);
            test.useBlock(station);
            expect.accept(false);
            test.setBlockState(source, Blocks.LAVA);
        });
        test.waitAndRun(78, () -> {
            test.expectBlockProperty(heat, ACTIVE, true);
            expect.accept(true);
            test.removeBlock(heat.up());
            test.expectBlock(Blocks.AIR, heat);
            expect.accept(false);
            test.setBlockState(source, Blocks.AIR);
            test.complete();
        });
    }
}
