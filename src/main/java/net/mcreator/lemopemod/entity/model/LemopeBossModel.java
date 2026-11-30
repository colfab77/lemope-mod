package net.mcreator.lemopemod.entity.model;

import software.bernie.geckolib3.model.provider.data.EntityModelData;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.LivingEntity;

import net.mcreator.lemopemod.papillon.PapillonColore;

import java.util.List;

/** Modele des nouveaux boss squelettes (Geant d'Os, Reine) : fichiers "nom", la tete suit le regard. */
public class LemopeBossModel<T extends LivingEntity & IAnimatable> extends AnimatedGeoModel<T> {
	private final ResourceLocation geo, texture, anim;
	/** Papillons sellés : un second modele avec les sacoches en bois, utilise seulement quand il en porte. */
	private final ResourceLocation geoSacoches;
	/** Papillons geants : une texture par couleur (nom_c1.png, nom_c2.png...). */
	private final ResourceLocation[] couleurs = new ResourceLocation[PapillonColore.NB];

	public LemopeBossModel(String nom) {
		this(nom, nom);
	}

	/** Plusieurs modeles peuvent partager le meme fichier d'animations (ex. les papillons geants). */
	public LemopeBossModel(String nom, String animations) {
		this.geo = new ResourceLocation("lemopemodv2", "geo/" + nom + ".geo.json");
		this.geoSacoches = nom.endsWith("_selle") ? new ResourceLocation("lemopemodv2", "geo/" + nom + "_sac.geo.json") : null;
		this.texture = new ResourceLocation("lemopemodv2", "textures/entities/" + nom + ".png");
		this.anim = new ResourceLocation("lemopemodv2", "animations/" + animations + ".animation.json");
		this.couleurs[0] = this.texture;
		for (int i = 1; i < PapillonColore.NB; i++)
			this.couleurs[i] = new ResourceLocation("lemopemodv2", "textures/entities/" + nom + "_c" + i + ".png");
	}

	@Override
	public ResourceLocation getModelLocation(T entity) {
		if (geoSacoches != null && net.mcreator.lemopemod.papillon.PapillonGestion.aSacoches(entity))
			return geoSacoches;
		return geo;
	}

	@Override
	public ResourceLocation getTextureLocation(T entity) {
		if (entity instanceof PapillonColore)
			return couleurs[Math.floorMod(((PapillonColore) entity).getCouleur(), PapillonColore.NB)];
		return texture;
	}

	@Override
	public ResourceLocation getAnimationFileLocation(T entity) {
		return anim;
	}

	@Override
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void setCustomAnimations(T animatable, int instanceId, AnimationEvent animationEvent) {
		super.setCustomAnimations(animatable, instanceId, animationEvent);
		// papillons : les sacoches ne se voient que si le papillon en porte
		IBone sacoches = this.getAnimationProcessor().getBone("sacoches");
		if (sacoches != null)
			sacoches.setHidden(!net.mcreator.lemopemod.papillon.PapillonGestion.aSacoches(animatable));
		if (animatable.getHealth() <= 0)
			return;
		List<EntityModelData> extra = animationEvent.getExtraDataOfType(EntityModelData.class);
		if (extra.isEmpty())
			return;
		IBone tete = this.getAnimationProcessor().getBone("tete");
		if (tete == null)
			tete = this.getAnimationProcessor().getBone("head"); // modeles d'origine du joueur
		if (tete != null) {
			tete.setRotationY(tete.getRotationY() + extra.get(0).netHeadYaw * ((float) Math.PI / 180F) * 0.7F);
			tete.setRotationX(tete.getRotationX() + extra.get(0).headPitch * ((float) Math.PI / 180F) * 0.5F);
		}
	}
}
