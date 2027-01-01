package com.example.bossrush;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

@Mod(BossRush.ID)
public class BossRush {
    public static final String ID = "bossrush";
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final Map<Spec, RegistryObject<EntityType<CombatMob>>> MOBS = new LinkedHashMap<>();
    private static final Map<Spec, RegistryObject<Item>> EGGS = new LinkedHashMap<>();

    static {
        for (Spec s : Spec.ALL) {
            RegistryObject<EntityType<CombatMob>> type = ENTITIES.register(s.id(), () -> EntityType.Builder
                    .<CombatMob>of((t, level) -> new CombatMob(t, level, s), MobCategory.MONSTER)
                    .sized(s.width(), s.height()).clientTrackingRange(10).build(s.id()));
            MOBS.put(s, type);
            EGGS.put(s, ITEMS.register(s.id() + "_spawn_egg",
                    () -> new ForgeSpawnEggItem(type, s.color1(), s.color2(), new Item.Properties())));
        }
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup." + ID))
                .icon(() -> new ItemStack(EGGS.values().iterator().next().get()))
                .displayItems((params, out) -> EGGS.values().forEach(e -> out.accept(e.get())))
                .build());
    }

    public BossRush() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        bus.addListener(this::attributes);
        bus.addListener(this::placements);
        Net.register();
        MinecraftForge.EVENT_BUS.register(CombatManager.class);
    }

    private void attributes(EntityAttributeCreationEvent event) {
        MOBS.forEach((spec, type) -> event.put(type.get(), CombatMob.attributes(spec).build()));
    }

    private void placements(SpawnPlacementRegisterEvent event) {
        MOBS.forEach((spec, type) -> {
            if (!spec.boss()) {
                event.register(type.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        Monster::checkAnyLightMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
            }
        });
    }
}
