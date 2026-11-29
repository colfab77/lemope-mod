package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.entity.DragonsqueletteEntity;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Rendu du Dragon Squelette : le nouveau modele.
 * Easter egg : un dragon nomme « Ancien » (etiquette) reprend l'ancien modele.
 */
@OnlyIn(Dist.CLIENT)
public class DragonsqueletteRenduChoix<T extends DragonsqueletteEntity.CustomEntity> extends EntityRenderer<T> {
	private static final ResourceLocation ANCIENNE_TEXTURE = new ResourceLocation("lemopemodv2:textures/entities/texture_dragon_fini.png");
	/** Le boss est bien plus grand qu'un dragon apprivoise adulte. */
	public static final float ECHELLE = 1.7F;
	private final DragonsqueletteroyalRenderer<T> nouveau;
	@SuppressWarnings("rawtypes")
	private final MobRenderer ancien;

	@SuppressWarnings({"rawtypes", "unchecked"})
	public DragonsqueletteRenduChoix(EntityRendererManager m) {
		super(m);
		this.nouveau = new DragonsqueletteroyalRenderer<T>(m, e -> ECHELLE, DragonsqueletteroyalRenderer.TEXTURE_BOSS, DragonsqueletteroyalRenderer.LUEUR_BOSS);
		this.ancien = new MobRenderer(m, new DragonsqueletteRenderer.ModelDragon_squelette(), 0.5f) {
			@Override
			public ResourceLocation getEntityTexture(Entity entity) {
				return ANCIENNE_TEXTURE;
			}
		};
		this.shadowSize = 5.0F;
	}

	private boolean estAncien(T e) {
		return e.hasCustomName() && e.getCustomName().getString().toLowerCase().contains("ancien");
	}

	@Override
	@SuppressWarnings("unchecked")
	public void render(T e, float yaw, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, int light) {
		if (estAncien(e))
			this.ancien.render(e, yaw, partialTicks, stack, buffer, light);
		else
			this.nouveau.render(e, yaw, partialTicks, stack, buffer, light);
	}

	@Override
	public ResourceLocation getEntityTexture(T e) {
		return estAncien(e) ? ANCIENNE_TEXTURE : DragonsqueletteroyalRenderer.TEXTURE_BOSS;
	}
}
