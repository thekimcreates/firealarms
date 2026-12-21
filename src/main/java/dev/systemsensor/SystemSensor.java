package dev.systemsensor;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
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

public final class SystemSensor implements ModInitializer {
    public static Identifier id(String path) {
        return Identifier.of("systemsensor", path);
    }

    public static final HornStrobeBlock P2RLED = Registry.register(Registries.BLOCK, id("p2rled"),
            new HornStrobeBlock(AbstractBlock.Settings.create().mapColor(MapColor.RED)
                    .strength(0.5f).sounds(BlockSoundGroup.METAL).nonOpaque().noCollision()
                    .pistonBehavior(PistonBehavior.DESTROY)
                    .luminance(state -> state.get(HornStrobeBlock.LIT) ? 14 : 0)));
    public static final BlockItem P2RLED_ITEM = Registry.register(Registries.ITEM, id("p2rled"),
            new BlockItem(P2RLED, new Item.Settings()));
    public static final BlockEntityType<HornStrobeEntity> P2RLED_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, id("p2rled"),
            FabricBlockEntityTypeBuilder.create(HornStrobeEntity::new, P2RLED).build());
    public static final PullStationBlock NBG_12LX = Registry.register(Registries.BLOCK, id("nbg_12lx"),
            new PullStationBlock(AbstractBlock.Settings.create().mapColor(MapColor.RED)
                    .strength(0.5f).sounds(BlockSoundGroup.METAL).nonOpaque().noCollision()
                    .pistonBehavior(PistonBehavior.DESTROY)));
    public static final BlockItem NBG_12LX_ITEM = Registry.register(Registries.ITEM, id("nbg_12lx"),
            new BlockItem(NBG_12LX, new Item.Settings()));
    public static final BlockEntityType<PullStationEntity> NBG_12LX_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE, id("nbg_12lx"),
            FabricBlockEntityTypeBuilder.create(PullStationEntity::new, NBG_12LX).build());
    public static final SoundEvent HORN = Registry.register(Registries.SOUND_EVENT, id("horn"),
            SoundEvent.of(id("horn")));

    @Override
    public void onInitialize() {
        AlarmNetwork.register();
        Registry.register(Registries.ITEM_GROUP, id("devices"), FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.systemsensor.devices"))
                .icon(() -> new ItemStack(P2RLED))
                .entries((context, entries) -> {
                    entries.add(P2RLED_ITEM);
                    entries.add(NBG_12LX_ITEM);
                }).build());
        // Retain the original Redstone Blocks entries for this release.
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register(entries -> {
            entries.add(P2RLED_ITEM);
            entries.add(NBG_12LX_ITEM);
        });
    }
}
