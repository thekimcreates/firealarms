package dev.systemsensor;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.List;

public final class SystemSensor implements ModInitializer {
    public static Identifier id(String path) {
        return Identifier.of("systemsensor", path);
    }

    private static AbstractBlock.Settings housing() {
        return AbstractBlock.Settings.create().mapColor(MapColor.RED).strength(0.5f)
                .sounds(BlockSoundGroup.METAL).nonOpaque().noCollision().pistonBehavior(PistonBehavior.DESTROY);
    }

    private static HornStrobeBlock register(Appliance type) {
        var settings = housing().mapColor(type.white() ? MapColor.WHITE : MapColor.RED)
                .luminance(state -> state.get(HornStrobeBlock.LIT) ? 14 : 0);
        var block = Registry.register(Registries.BLOCK, id(type.id), new HornStrobeBlock(settings, type));
        Registry.register(Registries.ITEM, id(type.id), new BlockItem(block, new Item.Settings()));
        return block;
    }

    private static final EnumMap<Appliance, HornStrobeBlock> BLOCKS = new EnumMap<>(Appliance.class);
    static {
        for (var model : Appliance.values()) BLOCKS.put(model, register(model));
    }

    public static HornStrobeBlock strobe(Appliance model) {
        return BLOCKS.get(model);
    }

    public static final List<HornStrobeBlock> STROBES = List.copyOf(BLOCKS.values());
    public static final HornStrobeBlock P2RLED = strobe(Appliance.P2RLED);

    // Keep the original block entity ID for existing worlds. Each block determines its model and tone.
    public static final BlockEntityType<HornStrobeEntity> STROBE_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, id("p2rled"),
            FabricBlockEntityTypeBuilder.create(HornStrobeEntity::new, STROBES.toArray(Block[]::new)).build());
    public static final PullStationBlock NBG_12LX = Registry.register(Registries.BLOCK, id("nbg_12lx"),
            new PullStationBlock(housing()));
    public static final BlockItem NBG_12LX_ITEM = Registry.register(Registries.ITEM, id("nbg_12lx"),
            new BlockItem(NBG_12LX, new Item.Settings()));
    public static final BlockEntityType<PullStationEntity> NBG_12LX_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, id("nbg_12lx"),
            FabricBlockEntityTypeBuilder.create(PullStationEntity::new, NBG_12LX).build());
    private static DetectorBlock detector(String name, boolean smoke) {
        var block = Registry.register(Registries.BLOCK, id(name),
                new DetectorBlock(housing().mapColor(MapColor.WHITE), smoke));
        Registry.register(Registries.ITEM, id(name), new BlockItem(block, new Item.Settings()));
        return block;
    }
    public static final DetectorBlock FST_951 = detector("fst_951", false);
    public static final DetectorBlock FSP_951 = detector("fsp_951", true);
    public static final BlockEntityType<DetectorEntity> DETECTOR_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, id("detector"),
            FabricBlockEntityTypeBuilder.create(DetectorEntity::new, FST_951, FSP_951).build());
    public static final SoundEvent HORN = Registry.register(Registries.SOUND_EVENT, id("horn"),
            SoundEvent.of(id("horn")));
    public static final SoundEvent LOW_FREQUENCY = Registry.register(Registries.SOUND_EVENT, id("low_frequency"),
            SoundEvent.of(id("low_frequency")));

    @Override
    public void onInitialize() {
        AlarmNetwork.register();
        Registry.register(Registries.ITEM_GROUP, id("devices"), FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.systemsensor.devices"))
                .icon(() -> new ItemStack(P2RLED))
                .entries((context, entries) -> {
                    // First column for initiating devices, then pairs of each finish.
                    entries.add(FST_951);
                    for (var block : STROBES) if (block.ceiling) entries.add(block);
                    entries.add(FSP_951);
                    for (var block : STROBES) if (!block.ceiling) entries.add(block);
                    entries.add(NBG_12LX_ITEM);
                }).build());
    }
}
