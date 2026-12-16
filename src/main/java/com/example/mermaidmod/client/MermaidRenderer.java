package com.example.mermaidmod.client;

import com.example.mermaidmod.MermaidEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class MermaidRenderer extends MobRenderer<MermaidEntity, MermaidRenderState, MermaidModel> {
    private static final Identifier[] TEXTURES = new Identifier[] {
            Identifier.fromNamespaceAndPath("mermaidmod", "textures/entity/mermaid/tail_0.png"),
            Identifier.fromNamespaceAndPath("mermaidmod", "textures/entity/mermaid/tail_1.png"),
            Identifier.fromNamespaceAndPath("mermaidmod", "textures/entity/mermaid/tail_2.png"),
            Identifier.fromNamespaceAndPath("mermaidmod", "textures/entity/mermaid/tail_3.png"),
            Identifier.fromNamespaceAndPath("mermaidmod", "textures/entity/mermaid/tail_4.png")
    };

    public MermaidRenderer(EntityRendererProvider.Context context) {
        super(context, new MermaidModel(MermaidModel.MERMAID_LAYER_DEFINITION.bakeRoot()), 0.6F);
    }

    @Override
    public MermaidRenderState createRenderState() {
        return new MermaidRenderState();
    }

    @Override
    public Identifier getTextureLocation(MermaidRenderState state) {
        return TEXTURES[state.tailVariant % TEXTURES.length];
    }

    @Override
    public void extractRenderState(MermaidEntity entity, MermaidRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.tailVariant = entity.getTailVariant();
    }
}
