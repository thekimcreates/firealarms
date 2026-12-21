package dev.systemsensor.client;

import dev.systemsensor.HornStrobeBlock;
import dev.systemsensor.HornStrobeEntity;
import dev.systemsensor.SystemSensor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

public final class SystemSensorClient implements ClientModInitializer, BlockEntityRenderer<HornStrobeEntity> {
    private final P2rledModel model = new P2rledModel();

    @Override
    public void onInitializeClient() {
        BlockEntityRendererRegistry.register(SystemSensor.P2RLED_ENTITY, context -> this);
        BuiltinItemRendererRegistry.INSTANCE.register(SystemSensor.P2RLED_ITEM,
                (stack, mode, matrices, consumers, light, overlay) -> {
                    matrices.push();
                    matrices.translate(0.5, 0.5, 0.5);
                    matrices.scale(0.006f, 0.006f, 0.006f);
                    matrices.translate(0, 0, -26.3);
                    model.draw(matrices.peek(), consumers, light, overlay, false);
                    matrices.pop();
                });
    }

    @Override
    public void render(HornStrobeEntity entity, float delta, MatrixStack matrices,
                       VertexConsumerProvider consumers, int light, int overlay) {
        var state = entity.getCachedState();
        matrices.push();
        matrices.translate(0.5, 0.5, 0.5);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-state.get(HornStrobeBlock.FACING).asRotation()));
        matrices.translate(0, 0, -0.5);
        matrices.scale(0.001f, 0.001f, 0.001f);
        model.draw(matrices.peek(), consumers, light, overlay, state.get(HornStrobeBlock.LIT));
        matrices.pop();
    }
}
