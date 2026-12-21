package dev.systemsensor.client;

import dev.systemsensor.HornStrobeBlock;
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

    private HornBurst(HornStrobeEntity alarm) {
        super(SystemSensor.HORN, SoundCategory.BLOCKS, SoundInstance.createRandom());
        this.alarm = alarm;
        Vec3d source = alarm.getPos().toCenterPos()
                .offset(alarm.getCachedState().get(HornStrobeBlock.FACING), -0.43);
        x = source.x;
        y = source.y;
        z = source.z;
        volume = 0.65f;
    }

    public static void play(HornStrobeEntity alarm) {
        MinecraftClient.getInstance().getSoundManager().play(new HornBurst(alarm));
    }

    @Override
    public void tick() {
        if (alarm.isRemoved() || !alarm.getCachedState().get(HornStrobeBlock.ACTIVE)) setDone();
    }
}
