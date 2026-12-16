package com.example.mermaidmod.client;

import com.example.mermaidmod.MermaidEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class MermaidModel extends EntityModel<MermaidRenderState> {
    public static final LayerDefinition MERMAID_LAYER_DEFINITION = createBodyLayer();

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;

    public MermaidModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.tail = this.body.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, 0.0F, -3.0F, 6, 8, 6)
                        .texOffs(0, 14).addBox(-2.0F, 8.0F, -2.0F, 4, 6, 4),
                PartPose.offset(0.0F, 8.0F, 0.0F));

        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 24).addBox(-3.0F, -6.0F, -3.0F, 6, 6, 6),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-2.0F, -2.0F, 0.0F, 4, 4, 10)
                        .texOffs(24, 14).addBox(-4.0F, -1.0F, 10.0F, 8, 2, 0),
                PartPose.offset(0.0F, 12.0F, -2.0F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(MermaidRenderState state) {
        this.head.yRot = state.yRot * ((float) Math.PI / 180F);
        this.head.xRot = state.xRot * ((float) Math.PI / 180F);

        float swimSpeed = state.isInWater ? 1.3F : 1.0F;
        float tailSwing = state.ageInTicks * 0.33F;
        this.tail.yRot = Mth.cos(tailSwing) * 0.5F * swimSpeed * state.walkAnimationPos;
        this.body.xRot = state.isInWater ? ((float) Math.PI / 2F) : 0.0F;
        this.body.y = 8.0F;
        this.tail.y = 8.0F;
    }
}
