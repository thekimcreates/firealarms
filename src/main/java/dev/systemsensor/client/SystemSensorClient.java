package dev.systemsensor.client;

import dev.systemsensor.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.util.math.RotationAxis;

import java.util.EnumMap;

public final class SystemSensorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        var models = new EnumMap<Appliance, StrobeModel>(Appliance.class);
        for (var block : SystemSensor.STROBES) {
            var type = block.appliance;
            var model = new StrobeModel(type);
            models.put(type, model);
            registerItem(block.asItem(), type.depth, type.height,
                    (entity, delta, matrices, buffers, light, overlay) ->
                            model.draw(matrices.peek(), buffers, light, overlay, false));
        }
        registerBlock(SystemSensor.STROBE_ENTITY, (entity, delta, matrices, buffers, light, overlay) -> {
            var state = entity.getCachedState();
            var block = (HornStrobeBlock) state.getBlock();
            models.get(block.appliance).draw(matrices.peek(), buffers, light, overlay, state.get(HornStrobeBlock.LIT));
        });
        var station = new PullStationModel();
        registerBlock(SystemSensor.NBG_12LX_ENTITY, station::draw);
        registerItem(SystemSensor.NBG_12LX_ITEM, 35.31, 139.7, station::draw);
        var heat = new DetectorModel(false);
        var smoke = new DetectorModel(true);
        registerBlock(SystemSensor.DETECTOR_ENTITY, (entity, delta, matrices, buffers, light, overlay) -> {
            var state = entity.getCachedState();
            var head = state.isOf(SystemSensor.FSP_951) ? smoke : heat;
            head.draw(matrices, buffers, light, overlay, state.get(DetectorBlock.ACTIVE),
                    entity.getWorld().getTime() % 100 < 4);
        });
        registerDetector(SystemSensor.FST_951, heat);
        registerDetector(SystemSensor.FSP_951, smoke);
    }

    private static void registerDetector(DetectorBlock block, DetectorModel head) {
        registerItem(block.asItem(), DetectorBlock.DEPTH, DetectorBlock.DIAMETER,
                (entity, delta, matrices, buffers, light, overlay) ->
                        head.draw(matrices, buffers, light, overlay, false, false));
    }

    @FunctionalInterface
    private interface Model<T> {
        void draw(T entity, float delta, MatrixStack matrices, VertexConsumerProvider buffers, int light, int overlay);
    }

    private static <T extends BlockEntity> void registerBlock(BlockEntityType<T> type, Model<T> model) {
        BlockEntityRendererRegistry.register(type, context -> (entity, delta, matrices, buffers, light, overlay) -> {
            var state = entity.getCachedState();
            var facing = state.get(MountedDeviceBlock.FACING);
            matrices.push();
            matrices.translate(0.5, 0.5, 0.5);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-facing.asRotation()));
            if (((MountedDeviceBlock) state.getBlock()).ceiling) {
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90));
                // Both vanilla directional lights come from above. Approximate
                // reflected light on the underside while keeping the world lightmap.
                matrices.peek().getNormalMatrix().scale(1, 1, -0.34f);
            }
            matrices.translate(0, 0, -0.5);
            float scale = (float) MountedDeviceBlock.BLOCKS_PER_MM;
            matrices.scale(scale, scale, scale);
            model.draw(entity, delta, matrices, buffers, light, overlay);
            matrices.pop();
        });
    }

    private static <T extends BlockEntity> void registerItem(Item item, double depth, double height, Model<T> model) {
        BuiltinItemRendererRegistry.INSTANCE.register(item, (stack, mode, matrices, buffers, light, overlay) -> {
            matrices.push();
            matrices.translate(0.5, 0.5, 0.5);
            float scale = (float) Math.min(0.006, 0.89 / height);
            matrices.scale(scale, scale, scale);
            matrices.translate(0, 0, -depth / 2);
            model.draw(null, 0, matrices, buffers, light, overlay);
            matrices.pop();
        });
    }
}
