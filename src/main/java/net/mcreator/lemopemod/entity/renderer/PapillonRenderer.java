package net.mcreator.lemopemod.entity.renderer;

import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;

import net.mcreator.lemopemod.papillon.PapillonColore;

/** Papillon geant : meme modele, mais une texture par couleur (papillon_bleu.png, papillon_bleu_c1.png, ...). */
@OnlyIn(Dist.CLIENT)
public class PapillonRenderer<T extends LivingEntity & IAnimatable> extends LemopeBossRenderer<T> {
	private final ResourceLocation[] textures = new ResourceLocation[PapillonColore.NB];
	private final ResourceLocation[] lueurs = new ResourceLocation[PapillonColore.NB];

	public PapillonRenderer(EntityRendererManager renderManager, String nom, String animations, float ombre) {
		super(renderManager, nom, animations, ombre);
		for (int i = 0; i < PapillonColore.NB; i++) {
			String n = i == 0 ? nom : nom + "_c" + i;
			textures[i] = new ResourceLocation("lemopemodv2", "textures/entities/" + n + ".png");
			lueurs[i] = new ResourceLocation("lemopemodv2", "textures/entities/" + n + "_glow.png");
		}
	}

	private int couleur(T entity) {
		return entity instanceof PapillonColore ? Math.floorMod(((PapillonColore) entity).getCouleur(), PapillonColore.NB) : 0;
	}

	@Override
	public ResourceLocation getEntityTexture(T entity) {
		return textures[couleur(entity)];
	}

	@Override
	protected ResourceLocation getLueur(T entity) {
		return lueurs[couleur(entity)];
	}

	/** Un papillon apprivoisé est plus grand (x1,3) : plus imposant à monter, et plus facile à viser. */
	public static final float ECHELLE_APPRIVOISE = 1.3F;

	@Override
	public void render(T entity, float entityYaw, float partialTicks, MatrixStack stack, IRenderTypeBuffer bufferIn, int packedLightIn) {
		boolean apprivoise = entity instanceof TameableEntity && ((TameableEntity) entity).isTamed();
		stack.push();
		if (apprivoise)
			stack.scale(ECHELLE_APPRIVOISE, ECHELLE_APPRIVOISE, ECHELLE_APPRIVOISE);
		super.render(entity, entityYaw, partialTicks, stack, bufferIn, packedLightIn);
		stack.pop();
	}
}
