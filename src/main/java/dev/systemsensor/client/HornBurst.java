package dev.systemsensor.client;

import dev.systemsensor.Appliance;
import dev.systemsensor.HornStrobeBlock;
import dev.systemsensor.MountedDeviceBlock;
import dev.systemsensor.HornStrobeEntity;
import dev.systemsensor.SystemSensor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public final class HornBurst extends MovingSoundInstance {
    private final HornStrobeEntity alarm;

    private HornBurst(HornStrobeEntity alarm, HornStrobeBlock block) {
        super(block.appliance.tone == Appliance.Tone.LOW_FREQUENCY ? SystemSensor.LOW_FREQUENCY : SystemSensor.HORN,
                SoundCategory.BLOCKS, SoundInstance.createRandom());
        this.alarm = alarm;
        Vec3d source = alarm.getPos().toCenterPos()
                .offset(block.front(alarm.getCachedState()), block.appliance.depth * MountedDeviceBlock.BLOCKS_PER_MM - 0.5);
        x = source.x;
        y = source.y;
        z = source.z;
        volume = 0.65f;
    }

    public static void play(HornStrobeEntity alarm) {
        var block = (HornStrobeBlock) alarm.getCachedState().getBlock();
        MinecraftClient.getInstance().getSoundManager().play(new HornBurst(alarm, block));
    }

    @Override
    public void tick() {
        if (alarm.isRemoved() || !alarm.getCachedState().get(HornStrobeBlock.ACTIVE)) setDone();
    }
}
