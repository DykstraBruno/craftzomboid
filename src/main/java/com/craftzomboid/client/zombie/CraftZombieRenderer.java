package com.craftzomboid.client.zombie;

import com.craftzomboid.zombie.CraftZombieEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Reuses vanilla zombie ModelLayer + zombie texture for a familiar silhouette
 * without shipping a custom rig. ZombieModel itself cannot be reused because
 * its T is bounded to vanilla Zombie; HumanoidModel is bounded to LivingEntity
 * and renders the same skeleton with the standard arms-out idle when we don't
 * override the pose explicitly.
 */
public final class CraftZombieRenderer extends HumanoidMobRenderer<CraftZombieEntity, HumanoidModel<CraftZombieEntity>> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation("textures/entity/zombie/zombie.png");

    public CraftZombieRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(
                this,
                new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)),
                new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)),
                ctx.getModelManager()));
    }

    @Override
    public ResourceLocation getTextureLocation(CraftZombieEntity entity) {
        return TEXTURE;
    }
}
