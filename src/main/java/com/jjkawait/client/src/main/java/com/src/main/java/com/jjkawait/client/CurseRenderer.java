package com.jjkawait.client;

import com.jjkawait.JjkAwait;
import com.jjkawait.entity.CurseEntity;
import com.jjkawait.entity.CurseVariant;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Renders a curse with a stock model shape and its own original texture. */
public class CurseRenderer extends MobEntityRenderer<CurseEntity, EntityModel<CurseEntity>> {
    private final Identifier texture;
    private final float scale;

    public CurseRenderer(EntityRendererFactory.Context ctx, EntityModel<CurseEntity> model, CurseVariant v) {
        super(ctx, model, 0.5f * v.scale);
        this.texture = Identifier.of(JjkAwait.MOD_ID, "textures/entity/" + v.id + ".png");
        this.scale = v.scale;
    }

    @Override
    public Identifier getTexture(CurseEntity entity) {
        return texture;
    }

    @Override
    protected void scale(CurseEntity entity, MatrixStack matrices, float amount) {
        matrices.scale(scale, scale, scale);
    }
}
