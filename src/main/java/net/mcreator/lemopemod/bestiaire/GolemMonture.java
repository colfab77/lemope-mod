package net.mcreator.lemopemod.bestiaire;

import net.minecraftforge.common.Tags;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.tags.ItemTags;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

/**
 * Le golem a soi : on plante le coeur du Golem ancien, un caillou pousse, et il grandit (pierre, sable et minerais l'aident).
 * Adulte (5 blocs), on s'assied sur la dalle entre ses epaules, sans selle. S'il saute, il ebranle le sol en retombant.
 */
public class GolemMonture extends MontureBete {
	private int enLAir;

	public GolemMonture(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.stepHeight = 1.6F;
	}

	@Override
	protected int nbVariantes() {
		return 2;
	}

	@Override
	protected int duree() {
		return 36000; // 30 minutes, dont 6 sous forme de caillou
	}

	@Override
	protected float tailleAdulte() {
		return 0.7F;
	}

	@Override
	protected double vieAdulte() {
		return 200;
	}

	@Override
	protected double siegeHaut() {
		return 6.26;
	}

	@Override
	protected double siegeRecul() {
		return 0.55;
	}

	@Override
	protected int aliment(ItemStack s) {
		if (s.getItem() == Items.DIAMOND || s.getItem() == Items.EMERALD)
			return 6000;
		if (s.getItem().isIn(Tags.Items.ORES))
			return 1800;
		return s.getItem().isIn(Tags.Items.STONE) || s.getItem().isIn(Tags.Items.COBBLESTONE) || s.getItem().isIn(ItemTags.SAND) || s.getItem().isIn(Tags.Items.SANDSTONE)
				? 300 : 0;
	}

	@Override
	protected String conseilAliment() {
		return "pierre, sable et minerais le font grandir";
	}

	@Override
	protected String nomEspece() {
		return "golem";
	}

	@Override
	public String nomFamilier() {
		return "Ton golem";
	}

	@Override
	protected String texteNaissance() {
		return "Le caillou a bougé… Ton golem est né ! Donne-lui de la pierre, du sable ou des minerais : il grandira plus vite.";
	}

	@Override
	protected String texteGerme() {
		return "Ce caillou dort encore.";
	}

	@Override
	protected String texteAdulte() {
		return "Ton golem a fini de grandir ! Clic droit à main vide pour monter sur ses épaules.";
	}

	@Override
	protected boolean peutEtreMonte() {
		return adulte();
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (!adulte() || sauvage() || !isOwner(joueur))
			return super.func_230254_b_(joueur, main);
		ItemStack s = joueur.getHeldItem(main);
		boolean serveur = !this.world.isRemote;
		if (aliment(s) > 0 && this.getHealth() < this.getMaxHealth()) {
			if (serveur) {
				this.heal(aliment(s) / 60F);
				if (!joueur.abilities.isCreativeMode)
					s.shrink(1);
				particules(ParticleTypes.HAPPY_VILLAGER, 6);
				this.playSound(SoundEvents.BLOCK_STONE_PLACE, 1F, 0.6F);
			}
		} else if (s.isEmpty() && !joueur.isSecondaryUseActive() && !this.isBeingRidden()) {
			if (serveur) {
				joueur.rotationYaw = this.rotationYaw;
				joueur.startRiding(this);
			}
		} else if (serveur && s.getItem() == Items.SADDLE)
			dire(joueur, TextFormatting.GRAY + "Pas besoin de selle : clic droit à main vide.");
		return ActionResultType.func_233537_a_(!serveur);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote)
			return;
		if (!this.onGround && !this.isInWater()) {
			this.enLAir++;
			return;
		}
		if (this.enLAir > 8 && this.isBeingRidden())
			ebranler();
		this.enLAir = 0;
	}

	/** Il retombe de tout son poids : les ennemis autour sont blesses et projetes. */
	private void ebranler() {
		this.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE, 1.2F, 0.6F);
		((ServerWorld) this.world).spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, (getVariante() == 1 ? Blocks.SANDSTONE : Blocks.STONE).getDefaultState()),
				this.getPosX(), this.getPosY() + 0.2, this.getPosZ(), 80, 2.5, 0.2, 2.5, 0.15);
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(4, 1, 4),
				c -> c != this && c.isAlive() && c instanceof IMob && !memeCamp(c)
						&& !(c instanceof net.mcreator.lemopemod.rat.RatTribuEntity && !((net.mcreator.lemopemod.rat.RatTribuEntity) c).sauvage())))
			if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 12))
				c.setMotion(c.getMotion().add(0, 0.55, 0));
	}

	@Override
	public boolean onLivingFall(float distance, float multiplicateur) {
		return false;
	}

	@Override
	public boolean isPotionApplicable(EffectInstance effet) {
		return effet.getPotion() != Effects.POISON && super.isPotionApplicable(effet);
	}

	/** Le caillou : la pose « rocher » du golem ancien, en tout petit. */
	@Override
	public float echelle() {
		return enGerme() ? 0.16F + croissance() * 0.3F : super.echelle();
	}

	@Override
	protected String animRepos() {
		return enGerme() ? "sleep" : "idle";
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.BLOCK_STONE_BREAK;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_IRON_GOLEM_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState bloc) {
		this.playSound(SoundEvents.ENTITY_IRON_GOLEM_STEP, 0.8F, 0.7F);
	}
}
