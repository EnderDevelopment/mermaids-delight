package com.example.mermaidmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MermaidMod implements ModInitializer {
    public static final String MOD_ID = "mermaidmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModEntities.init();
        ModItems.init();
        FabricDefaultAttributeRegistry.register(ModEntities.MERMAID, MermaidEntity.createMermaidAttributes());
        LOGGER.info("Mermaid Mod initialized");
    }
}
