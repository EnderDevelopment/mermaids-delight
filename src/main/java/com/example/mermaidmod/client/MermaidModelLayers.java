package com.example.mermaidmod.client;

import com.example.mermaidmod.MermaidMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

public final class MermaidModelLayers {
    public static final ModelLayerLocation MERMAID_LAYER =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(MermaidMod.MOD_ID, "mermaid"), "main");

    private MermaidModelLayers() {
    }
}
