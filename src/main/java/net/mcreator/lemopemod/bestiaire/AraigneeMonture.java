package net.mcreator.lemopemod.bestiaire;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

/**
 * L'araignee a soi, nee de l'oeuf de la Matriarche. Selle = monture qui grimpe aux murs, ne craint ni chute ni toile, et empoisonne.
 */
public class AraigneeMonture extends MontureBete {
	public AraigneeMonture(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.6F;
	}

	@Override
	protected int nbVariantes() {
		return 3;
	}

	@Override
	protected int duree() {
		return 24000; // 20 minutes, dont 4 dans l'oeuf
	}

	@Override
	protected float tailleAdulte() {
		return 0.75F;
	}

	@Override
	protected double vieAdulte() {
		return 90;
	}

	@Override
	protected double siegeHaut() {
		return 2.35;
	}

	@Override
	protected double siegeRecul() {
		return -0.25;
	}

	@Override
	protected int aliment(ItemStack s) {
		return s.getItem() == Items.SPIDER_EYE ? 2400 : estViande(s) ? 1200 : 0;
	}

	@Override
	protected String conseilAliment() {
		return "de la viande la fait grandir plus vite";
	}

	@Override
	protected String nomEspece() {
		return "araignée";
	}

	@Override
	public String nomFamilier() {
		return "Ton araignée";
	}

	@Override
	protected String texteNaissance() {
		return "Ton araignée est née ! Donne-lui de la viande : elle grandira plus vite.";
	}

	@Override
	protected String texteAdulte() {
		return "Ton araignée est adulte ! Pose-lui une selle : montée, elle grimpe aux murs.";
	}

	/** Elle grimpe a tout mur qu'elle touche. */
	@Override
	public boolean isOnLadder() {
		return this.collidedHorizontally && adulte() || super.isOnLadder();
	}

	@Override
	public boolean onLivingFall(float distance, float multiplicateur) {
		return false;
	}

	@Override
	public void setMotionMultiplier(BlockState bloc, Vector3d frein) {
		if (!bloc.isIn(Blocks.COBWEB))
			super.setMotionMultiplier(bloc, frein);
	}

	@Override
	public boolean attackEntityAsMob(Entity cible) {
		boolean touche = super.attackEntityAsMob(cible);
		if (touche && cible instanceof LivingEntity)
			((LivingEntity) cible).addPotionEffect(new EffectInstance(Effects.POISON, 80, 0));
		return touche;
	}

	@Override
	protected String animRepos() {
		return enGerme() ? croissance() > GERME * 0.7F ? "eclosion" : "oeuf" : "idle";
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return enGerme() ? null : SoundEvents.ENTITY_SPIDER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ENTITY_SPIDER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_SPIDER_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState bloc) {
		this.playSound(SoundEvents.ENTITY_SPIDER_STEP, 0.3F, 0.8F);
	}
}
