package dev.systemsensor.client;

import dev.systemsensor.HornStrobeBlock;
import dev.systemsensor.SystemSensor;
import dev.systemsensor.WallDeviceBlock;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.util.math.RotationAxis;

public final class SystemSensorClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        var horn = new P2rledModel();
        var station = new PullStationModel();
        register(SystemSensor.P2RLED_ENTITY, SystemSensor.P2RLED_ITEM, 26.3,
                (entity, delta, matrices, buffers, light, overlay) -> horn.draw(matrices.peek(), buffers, light, overlay,
                        entity != null && entity.getCachedState().get(HornStrobeBlock.LIT)));
        register(SystemSensor.NBG_12LX_ENTITY, SystemSensor.NBG_12LX_ITEM, 17.655, station::draw);
    }

    @FunctionalInterface
    private interface Model<T> {
        void draw(T entity, float delta, MatrixStack matrices, VertexConsumerProvider buffers, int light, int overlay);
    }

    private static <T extends BlockEntity> void register(BlockEntityType<T> type, BlockItem item,
                                                          double halfDepth, Model<T> model) {
        BlockEntityRenderer<T> renderer = (entity, delta, matrices, buffers, light, overlay) -> {
            var facing = entity.getCachedState().get(WallDeviceBlock.FACING);
            matrices.push();
            matrices.translate(0.5, 0.5, 0.5);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-facing.asRotation()));
            matrices.translate(0, 0, -0.5);
            float scale = (float) WallDeviceBlock.BLOCKS_PER_MM;
            matrices.scale(scale, scale, scale);
            model.draw(entity, delta, matrices, buffers, light, overlay);
            matrices.pop();
        };
        BlockEntityRendererRegistry.register(type, context -> renderer);
        BuiltinItemRendererRegistry.INSTANCE.register(item, (stack, mode, matrices, buffers, light, overlay) -> {
            matrices.push();
            matrices.translate(0.5, 0.5, 0.5);
            matrices.scale(0.006f, 0.006f, 0.006f);
            matrices.translate(0, 0, -halfDepth);
            model.draw(null, 0, matrices, buffers, light, overlay);
            matrices.pop();
        });
    }
}
