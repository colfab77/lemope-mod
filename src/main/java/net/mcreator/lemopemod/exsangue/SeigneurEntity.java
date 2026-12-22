package net.mcreator.lemopemod.exsangue;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.server.ServerBossInfo;
import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.BossInfo;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;

import net.mcreator.lemopemod.vampire.VampireNoble;

import javax.annotation.Nullable;

/**
 * Les seigneurs vampires, maitres des Exsangues et rivaux de la cour d'Arkhangrad.
 *
 * Polis, eux : ils ne lancent jamais le combat contre un joueur. Clic droit : une reverence et une replique. Tant qu'un seigneur est en paix,
 * il tient ses betes : les Exsangues proches ne chassent pas les joueurs. Frapper le seigneur, ou l'une de ses betes, les lache toutes.
 * Entre eux et les nobles d'Arkhangrad, c'est la guerre a vue. Au soleil, ils faiblissent.
 * Attaques annoncees : LemopeBossSeigneurs. Modeles et animations : outils/exsangues (seigneurs.py, anim_seigneurs.py).
 */
public class SeigneurEntity extends ExsangueEntity {
	public enum Titre {
		MAITRE("Le Maître", 3.4, false,
				"Entre librement, et de ton plein gré. Laisse ici un peu du bonheur que tu apportes.",
				"Écoute-les, les enfants de la nuit... Quelle musique ils font.",
				"Arkhangrad joue à la cour. Moi, j'étais là avant leur première couronne.",
				"Ne me regarde pas trop longtemps dans les yeux. C'est un conseil d'hôte."),
		DUC("Le Duc", 3.8, false,
				"Mes ennemis décorent ma route. Regarde bien les pals en repartant.",
				"Un homme d'honneur frappe de face. Les autres, je les expose.",
				"Range ton arme, ou sers-t'en. Je n'aime pas attendre."),
		COMTE("Le Comte", 3.2, false,
				"... Tu as un joli cou.",
				"Mes rats m'ont parlé de toi. Ils t'ont trouvé appétissant.",
				"Souffle la bougie en sortant. La lumière me fatigue."),
		VICOMTE("Le Vicomte", 3.2, false,
				"Quelle nuit délicieuse ! Et voilà que le dîner se présente tout seul.",
				"On m'a banni de trois bals cette saison. Les invités manquaient, à la fin.",
				"Un duel ? Quel dommage de tacher un si beau gilet. Surtout le tien."),
		MARQUISE("La Marquise", 3.2, true,
				"Approche, mon cœur. Je l'entends battre d'ici.",
				"J'ai aimé sept fois. Ils sont tous encore chez moi.",
				"Accorde-moi une danse. Une seule. Personne n'en a jamais demandé deux.");

		final String nom;
		final double portee;
		final boolean dame;
		final String[] repliques;

		Titre(String nom, double portee, boolean dame, String... repliques) {
			this.nom = nom;
			this.portee = portee;
			this.dame = dame;
			this.repliques = repliques;
		}
	}

	private static final double GARDE = 24;
	private final Titre titre;
	/** Seul le Maitre a une barre de boss, visible quand il se bat. */
	private final ServerBossInfo barre;
	private int parleDans;

	public SeigneurEntity(EntityType<? extends SeigneurEntity> type, World world, Titre titre) {
		super(type, world, titre == Titre.MAITRE ? 300 : 60);
		this.titre = titre;
		this.barre = titre == Titre.MAITRE ? new net.mcreator.lemopemod.equilibre.BarreBoss(this, BossInfo.Color.RED, BossInfo.Overlay.NOTCHED_10) : null;
		if (titre == Titre.MAITRE)
			this.enablePersistence();
	}

	public Titre titre() {
		return this.titre;
	}

	@Override
	protected double portee() {
		return this.titre.portee;
	}

	@Override
	protected boolean chasseALaVue() {
		return false;
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, VampireNoble.class, true));
	}

	/** Un seigneur qui chasse la nuit ne sort pas sans ses betes. */
	@Override
	@Nullable
	public ILivingEntityData onInitialSpawn(IServerWorld monde, DifficultyInstance difficulte, SpawnReason raison, @Nullable ILivingEntityData data, @Nullable CompoundNBT nbt) {
		if (raison == SpawnReason.NATURAL && this.titre != Titre.MAITRE)
			for (int i = 1 + this.rand.nextInt(2); i > 0; i--) {
				RampantEntity r = Exsangues.rampant.create(this.world);
				if (r == null)
					continue;
				r.setLocationAndAngles(this.getPosX() + this.rand.nextDouble() - 0.5, this.getPosY(), this.getPosZ() + this.rand.nextDouble() - 0.5, this.rotationYaw, 0);
				r.onInitialSpawn(monde, difficulte, SpawnReason.EVENT, null, null);
				monde.addEntity(r);
			}
		return super.onInitialSpawn(monde, difficulte, raison, data, nbt);
	}

	// ================================================================== parler
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (main != Hand.MAIN_HAND || this.getAttackTarget() != null || !this.isAlive())
			return super.func_230254_b_(joueur, main);
		if (!this.world.isRemote && this.parleDans <= 0) {
			this.parleDans = 45;
			this.leve = 40; // il ne marche pas pendant sa reverence
			this.getNavigator().clearPath();
			this.getLookController().setLookPositionWithEntity(joueur, 30F, 30F);
			this.world.setEntityState(this, SALUT);
			String[] r = this.titre.repliques;
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.DARK_RED + this.titre.nom + TextFormatting.GRAY + " : « " + TextFormatting.WHITE
					+ r[this.rand.nextInt(r.length)] + TextFormatting.GRAY + " »"), false);
			this.playSound(SoundEvents.ENTITY_EVOKER_AMBIENT, 0.6F, this.titre.dame ? 1.25F : 0.6F);
		}
		return ActionResultType.func_233537_a_(this.world.isRemote);
	}

	// ================================================================== ses betes
	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive())
			return;
		if (this.parleDans > 0)
			this.parleDans--;
		if (this.ticksExisted % 10 == 0)
			commander();
		if (this.ticksExisted % 20 == 0 && auSoleil()) {
			this.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 50, 0, false, false));
			this.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 50, 0, false, false));
			((ServerWorld) this.world).spawnParticle(ParticleTypes.SMOKE, this.getPosX(), this.getPosYHeight(0.8), this.getPosZ(), 5, 0.25, 0.4, 0.25, 0.01);
		}
	}

	/** En paix, il retient ses betes ; si l'une d'elles est frappee, il la venge ; en guerre, elles attaquent sa cible. */
	private void commander() {
		LivingEntity cible = this.getAttackTarget();
		for (ExsangueEntity b : this.world.getEntitiesWithinAABB(ExsangueEntity.class, this.getBoundingBox().grow(GARDE, 12, GARDE), x -> x != this && x.isAlive())) {
			LivingEntity agresseur = b.getRevengeTarget();
			if (cible == null && proie(agresseur) && !(agresseur instanceof ExsangueEntity) && this.getDistanceSq(agresseur) < 32 * 32) {
				cible = agresseur;
				this.setAttackTarget(cible);
			}
			if (cible == null)
				b.retenir(20);
			else if (b.getAttackTarget() == null && b.pretAuCombat()) {
				b.retenir(0);
				b.setAttackTarget(cible);
			}
		}
	}

	// ================================================================== le Maitre est un boss
	@Override
	public void baseTick() {
		super.baseTick();
		if (this.barre != null && !this.world.isRemote) {
			this.barre.setPercent(this.getHealth() / this.getMaxHealth());
			this.barre.setVisible(this.getAttackTarget() != null);
		}
	}

	@Override
	public void addTrackingPlayer(ServerPlayerEntity joueur) {
		super.addTrackingPlayer(joueur);
		if (this.barre != null)
			this.barre.addPlayer(joueur);
	}

	@Override
	public void removeTrackingPlayer(ServerPlayerEntity joueur) {
		super.removeTrackingPlayer(joueur);
		if (this.barre != null)
			this.barre.removePlayer(joueur);
	}

	@Override
	public boolean isNonBoss() {
		return this.titre != Titre.MAITRE;
	}

	@Override
	public boolean canDespawn(double distance) {
		return this.titre != Titre.MAITRE && super.canDespawn(distance);
	}

	@Override
	protected boolean isDespawnPeaceful() {
		return this.titre != Titre.MAITRE && super.isDespawnPeaceful();
	}

	@Override
	public float getBlockPathWeight(BlockPos pos, IWorldReader monde) {
		return 0F;
	}

	/** Son medaillon ; le reste du butin est en tables. */
	@Override
	protected void dropSpecialItems(DamageSource source, int pillage, boolean parJoueur) {
		super.dropSpecialItems(source, pillage, parJoueur);
		if (this.titre == Titre.MAITRE)
			this.entityDropItem(new ItemStack(Exsangues.medaillon_du_maitre));
	}

	@Override
	protected int dureeMort() {
		return 40;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return this.titre.dame ? SoundEvents.ENTITY_WITCH_HURT : SoundEvents.ENTITY_EVOKER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return this.titre.dame ? SoundEvents.ENTITY_WITCH_DEATH : SoundEvents.ENTITY_EVOKER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return this.titre.dame ? 1.2F : 0.7F;
	}
}
