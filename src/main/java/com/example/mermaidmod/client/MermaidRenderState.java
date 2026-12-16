package com.example.mermaidmod.client;

import com.example.mermaidmod.MermaidEntity;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * Render state carrying the tail variant from the server entity to the model/renderer.
 */
public class MermaidRenderState extends LivingEntityRenderState {
    public int tailVariant;
}
