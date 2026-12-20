package net.mcreator.lemopemod.guilde.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.entity.model.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.BipedRenderer;

import net.mcreator.lemopemod.guilde.MaitresseGuildeEntity;

/** Rendu provisoire de la maitresse de guilde : un corps de joueur (bras fins) avec sa propre tenue. */
@OnlyIn(Dist.CLIENT)
public class MaitresseRendu extends BipedRenderer<MaitresseGuildeEntity, PlayerModel<MaitresseGuildeEntity>> {
	private static final ResourceLocation TEXTURE = new ResourceLocation("lemopemodv2", "textures/entities/guilde/maitresse_guilde.png");

	public MaitresseRendu(EntityRendererManager m) {
		super(m, new PlayerModel<>(0.0F, true), 0.5F);
	}

	@Override
	public ResourceLocation getEntityTexture(MaitresseGuildeEntity e) {
		return TEXTURE;
	}
}
