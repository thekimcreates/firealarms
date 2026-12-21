package dev.systemsensor;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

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
        var settings = housing().luminance(state -> state.get(HornStrobeBlock.LIT) ? 14 : 0);
        var block = Registry.register(Registries.BLOCK, id(type.id), new HornStrobeBlock(settings, type));
        Registry.register(Registries.ITEM, id(type.id), new BlockItem(block, new Item.Settings()));
        return block;
    }

    public static final HornStrobeBlock P2RLED = register(Appliance.P2RLED);
    public static final HornStrobeBlock SRLED = register(Appliance.SRLED);
    public static final HornStrobeBlock SCRLED = register(Appliance.SCRLED);
    public static final HornStrobeBlock PC2RLED_LF = register(Appliance.PC2RLED_LF);
    public static final HornStrobeBlock P2GRKLED = register(Appliance.P2GRKLED);
    public static final List<HornStrobeBlock> STROBES = List.of(P2RLED, SRLED, SCRLED, PC2RLED_LF, P2GRKLED);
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
                    for (var block : STROBES) entries.add(block);
                    entries.add(NBG_12LX_ITEM);
                }).build());
        // Retain the original Redstone Blocks entries for this release.
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register(entries -> {
            for (var block : STROBES) entries.add(block);
            entries.add(NBG_12LX_ITEM);
        });
    }
}
