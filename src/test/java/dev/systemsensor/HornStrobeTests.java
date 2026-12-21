package dev.systemsensor;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

import static dev.systemsensor.HornStrobeBlock.*;

public final class HornStrobeTests implements FabricGameTest {
    private static final BlockPos WALL = new BlockPos(3, 2, 3);

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void wallMount(TestContext test) {
        var player = test.createMockPlayer(GameMode.CREATIVE);
        test.setBlockState(WALL, Blocks.STONE);
        BlockPos abs = test.getAbsolutePos(WALL);
        for (var side : Direction.values()) {
            var hit = new BlockHitResult(Vec3d.ofCenter(abs).offset(side, 0.5), side, abs, false);
            var stack = new ItemStack(SystemSensor.P2RLED_ITEM);
            var context = new ItemPlacementContext(player, Hand.MAIN_HAND, stack, hit);
            var result = SystemSensor.P2RLED_ITEM.place(context);
            if (side.getAxis().isVertical()) {
                test.assertFalse(result.isAccepted(), "Mounting on a floor or ceiling must fail");
                continue;
            }
            test.assertTrue(result.isAccepted(), "Mount failed on " + side);
            BlockPos alarm = WALL.offset(side);
            test.expectBlockProperty(alarm, FACING, side);
            test.expectBlockProperty(alarm, ACTIVE, false);
            var outline = test.getBlockState(alarm).getOutlineShape(test.getWorld(), abs.offset(side)).getBoundingBox();
            test.assertTrue(Math.abs(outline.getLengthY() - HEIGHT) < 0.00001, "Incorrect model height");
            test.assertTrue(Math.abs(outline.getLengthX() * outline.getLengthZ() - WIDTH * DEPTH) < 0.00001,
                    "Incorrect footprint");
        }
        test.removeBlock(WALL);
        for (var side : Direction.Type.HORIZONTAL) test.expectBlock(Blocks.AIR, WALL.offset(side));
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

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void creativeTab(TestContext test) {
        var world = test.getWorld();
        ItemGroups.updateDisplayContext(world.getEnabledFeatures(), true, world.getRegistryManager());
        var tab = Registries.ITEM_GROUP.get(SystemSensor.id("devices"));
        test.assertTrue(tab != null && tab.getDisplayStacks().size() == 1, "Wrong tab contents");
        for (var item : Registries.ITEM) {
            if (!Registries.ITEM.getId(item).getNamespace().equals("systemsensor")) continue;
            var stack = item.getDefaultStack();
            test.assertTrue(tab.contains(stack), "Missing item " + item);
            test.assertTrue(Registries.ITEM_GROUP.getOrThrow(ItemGroups.REDSTONE).contains(stack), "Lost Redstone entry");
            test.assertTrue(Registries.ITEM_GROUP.getOrThrow(ItemGroups.SEARCH).contains(stack), "Not searchable");
        }
        test.complete();
    }
}
