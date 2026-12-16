package com.example.mermaidmod;

import java.util.function.Supplier;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    public static final EntityType<MermaidEntity> MERMAID = register("mermaid",
            EntityType.Builder.of(MermaidEntity::new, MobCategory.WATER_CREATURE)
                    .sized(0.6F, 1.95F)
                    .eyeHeight(1.65F)
                    .clientTrackingRange(10));

    private ModEntities() {
    }

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> register(String name,
            EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key =
                ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MermaidMod.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void init() {
    }
}
