package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import software.bernie.geckolib3.core.IAnimatable;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Rendu du Dragon Squelette (boss) : le nouveau modele, en grand.
 * Easter egg : un dragon nomme « Ancien » (etiquette) reprend l'ancien modele.
 */
@OnlyIn(Dist.CLIENT)
public class DragonsqueletteRenduChoix<T extends LivingEntity & IAnimatable> extends DragonsqueletteroyalRenderer<T> {
	private static final ResourceLocation ANCIENNE_TEXTURE = new ResourceLocation("lemopemodv2:textures/entities/texture_dragon_fini.png");
	/** Le boss est bien plus grand qu'un dragon apprivoise adulte. */
	public static final float ECHELLE = 1.7F;
	@SuppressWarnings("rawtypes")
	private MobRenderer ancien;
	private final EntityRendererManager gestionnaire;

	public DragonsqueletteRenduChoix(EntityRendererManager m) {
		super(m, e -> ECHELLE, DragonsqueletteroyalRenderer.TEXTURE_BOSS, DragonsqueletteroyalRenderer.LUEUR_BOSS);
		this.gestionnaire = m;
		this.shadowSize = 5.0F;
	}

	private static boolean estAncien(LivingEntity e) {
		return e.hasCustomName() && e.getCustomName().getString().toLowerCase().contains("ancien");
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void render(T e, float yaw, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, int light) {
		if (estAncien(e)) {
			if (this.ancien == null) {
				this.ancien = new MobRenderer(this.gestionnaire, new DragonsqueletteRenderer.ModelDragon_squelette(), 0.5f) {
					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return ANCIENNE_TEXTURE;
					}
				};
			}
			this.ancien.render(e, yaw, partialTicks, stack, buffer, light);
		} else {
			super.render(e, yaw, partialTicks, stack, buffer, light);
		}
	}
}
