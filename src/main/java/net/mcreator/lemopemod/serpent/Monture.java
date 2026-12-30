package net.mcreator.lemopemod.serpent;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectType;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.fluid.FluidState;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import java.util.List;
import java.util.ArrayList;

/**
 * Ce que chaque grand serpent sait faire quand son maitre le monte (cote serveur). Clic gauche : morsure. Clic droit ou R : son pouvoir,
 * la ou regarde le cavalier. V : sa capacite, une par espece :
 * a sonnette, il plonge sous le sable et ressurgit sous les ennemis ; a plumes, il pique du ciel comme la foudre ;
 * basilic, il laisse sa mue en leurre ; des glaces, il crache une route de givre dans le vide ;
 * a collerette, un blizzard tourne autour de lui et renvoie les projectiles.
 */
class Monture {
	/** Etats de {@link GrandSerpentEntity#getEtat()}. */
	static final int RIEN = 0, PLONGE = 1, PIQUE = 2, ROUTE = 3, COURONNE = 4, MUE = 5;
	/** Marque des betes changees en pierre par le regard du basilic : heure du monde ou la pierre se defait. */
	static final String PIERRE = "lemope_pierre";
	private static final RedstoneParticleData GIVRE = new RedstoneParticleData(0.7F, 0.92F, 1.0F, 1.5F);
	private static final RedstoneParticleData JADE = new RedstoneParticleData(0.2F, 0.95F, 0.7F, 1.6F);
	private static final RedstoneParticleData VENIN = new RedstoneParticleData(0.6F, 1.0F, 0.2F, 1.6F);

	private final GrandSerpentEntity s;
	/** Temps restant de la capacite en cours, puis temps avant de pouvoir la relancer. */
	private int reste, repos;
	private double altitude;

	Monture(GrandSerpentEntity s) {
		this.s = s;
	}

	private ServerWorld monde() {
		return (ServerWorld) this.s.world;
	}

	// ------------------------------------------------------------------ lancer

	void capacite(PlayerEntity j) {
		int etat = this.s.getEtat();
		if (etat == PLONGE) {
			this.surgir();
			return;
		}
		if (etat != RIEN)
			return;
		if (this.repos > 0) {
			GrandSerpentEntity.dire(j, "Ton serpent reprend son souffle : encore " + (this.repos + 19) / 20 + " s.");
			return;
		}
		switch (this.s.espece) {
			case SONNETTE :
				this.plonger(j);
				break;
			case PLUMES :
				this.altitude = this.s.getPosY();
				if (this.s.getPosY() - this.s.world.getHeight(Heightmap.Type.MOTION_BLOCKING, this.s.getPosition().getX(), this.s.getPosition().getZ()) < 6) {
					GrandSerpentEntity.dire(j, "Trop bas pour piquer : prends de la hauteur.");
					return;
				}
				this.debut(PIQUE, 80, 160);
				this.son(SoundEvents.ENTITY_PHANTOM_SWOOP, 3.0F, 0.5F);
				break;
			case BASILIC :
				this.muer(j);
				break;
			case GLACE :
				this.debut(ROUTE, 260, 200);
				this.son(SoundEvents.BLOCK_GLASS_BREAK, 1.6F, 0.6F);
				GrandSerpentEntity.dire(j, "Route de glace : avance dans le vide, un pont de glace se forme sous lui pendant 13 s. Regarde en haut : il monte ; en bas : il descend.");
				break;
			default :
				this.debut(COURONNE, 200, 300);
				this.son(SoundEvents.ENTITY_EVOKER_PREPARE_ATTACK, 2.0F, 0.6F);
				break;
		}
	}

	private void debut(int etat, int duree, int attente) {
		this.s.setEtat(etat);
		this.reste = duree;
		this.repos = attente;
	}

	private void son(net.minecraft.util.SoundEvent e, float force, float ton) {
		this.s.world.playSound(null, this.s.getPosX(), this.s.getPosY(), this.s.getPosZ(), e, this.s.getSoundCategory(), force, ton);
	}

	// ------------------------------------------------------------------ a chaque instant

	void tick() {
		int etat = this.s.getEtat();
		boolean monte = this.s.canBeSteered();
		if (etat == RIEN) {
			if (this.repos > 0)
				this.repos--;
		} else if (etat == MUE) {
			this.tickMue();
			return;
		} else {
			this.reste--;
			if (etat == PLONGE)
				this.sousTerre();
			else if (!monte || this.reste <= 0 && etat != PIQUE)
				this.s.setEtat(RIEN);
			else if (etat == PIQUE)
				this.piquer();
			else if (etat == ROUTE)
				this.route();
			else if (etat == COURONNE)
				this.couronne();
		}
		if (!monte)
			return;
		if (this.s.espece == Espece.GLACE || this.s.espece == Espece.COLLERETTE)
			this.gelerFluides();
	}

	/** Betes hostiles, ou qui en veulent a quelqu'un : les pouvoirs de zone epargnent les betes tranquilles et les peuples paisibles. */
	private List<LivingEntity> ennemis(double rayon, double haut) {
		List<LivingEntity> l = new ArrayList<>();
		for (LivingEntity c : this.s.world.getEntitiesWithinAABB(LivingEntity.class, this.s.getBoundingBox().grow(rayon, haut, rayon)))
			if (this.s.viseZone(c) && this.s.getDistance(c) <= rayon + this.s.getWidth() / 2)
				l.add(c);
		return l;
	}

	private void frapper(LivingEntity c, float degats, double loin, double haut) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this.s), degats))
			return;
		Vector3d v = c.getPositionVec().subtract(this.s.getPositionVec()).mul(1, 0, 1);
		v = v.lengthSquared() < 0.01 ? Vector3d.ZERO : v.normalize().scale(loin);
		c.setMotion(v.x, haut, v.z);
		c.velocityChanged = true;
	}

	private float force() {
		return (float) this.s.getAttributeValue(Attributes.ATTACK_DAMAGE);
	}

	// ------------------------------------------------------------------ a sonnette : nager sous le sable

	private static boolean meuble(BlockState b) {
		Material m = b.getMaterial();
		return m == Material.SAND || m == Material.EARTH || m == Material.ORGANIC || m == Material.CLAY || m == Material.SNOW_BLOCK;
	}

	private BlockState sol() {
		return this.s.world.getBlockState(new BlockPos(this.s.getPosX(), this.s.getPosY() - 0.2, this.s.getPosZ()));
	}

	private void plonger(PlayerEntity j) {
		BlockState sol = this.sol();
		if (!meuble(sol)) {
			GrandSerpentEntity.dire(j, "Il lui faut du sable ou de la terre pour plonger.");
			return;
		}
		this.debut(PLONGE, 240, 160);
		this.son(SoundEvents.ENTITY_RAVAGER_STEP, 2.0F, 0.5F);
		this.gerbe(sol, 120, 1.6);
		this.oublier();
		GrandSerpentEntity.dire(j, "Sous le sable : personne ne te voit. V pour surgir.");
	}

	private void gerbe(BlockState sol, int n, double large) {
		this.monde().spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, sol), this.s.getPosX(), this.s.getPosY() + 0.3, this.s.getPosZ(), n, large, 0.3, large, 0.25);
	}

	/** Plus rien ne le poursuit. */
	private void oublier() {
		for (MobEntity m : this.s.world.getEntitiesWithinAABB(MobEntity.class, this.s.getBoundingBox().grow(32)))
			if (m.getAttackTarget() != null && (m.getAttackTarget() == this.s || this.s.isPassenger(m.getAttackTarget())))
				m.setAttackTarget(null);
	}

	private void sousTerre() {
		BlockState sol = this.sol();
		boolean roche = !sol.isAir() && sol.getMaterial().blocksMovement() && !meuble(sol);
		if (this.reste <= 0 || roche || this.s.isInWater() || !this.s.canBeSteered()) {
			if (this.surgir())
				return;
		}
		if (this.s.ticksExisted % 2 == 0 && meuble(sol))
			this.gerbe(sol, 18, 0.9);
		if (this.s.ticksExisted % 7 == 0)
			this.s.world.playSound(null, this.s.getPosition(), SoundType.SAND.getBreakSound(), this.s.getSoundCategory(), 1.2F, 0.5F);
		if (this.s.ticksExisted % 10 == 0)
			this.oublier();
	}

	/** Il jaillit du sol et projette tout ce qui se trouve autour. Impossible sous un plafond trop bas : il attend d'avoir la place. */
	private boolean surgir() {
		if (!this.s.aLaPlace())
			return false;
		BlockState sol = this.sol();
		this.s.setEtat(RIEN);
		this.reste = 0;
		if (!sol.isAir())
			this.gerbe(sol, 260, 3);
		this.son(SoundEvents.ENTITY_GENERIC_EXPLODE, 2.0F, 0.6F);
		this.son(SoundEvents.ENTITY_RAVAGER_ROAR, 2.0F, 0.8F);
		for (LivingEntity c : this.ennemis(6, 3))
			this.frapper(c, this.force() * 2, 0.5, 1.15);
		return true;
	}

	// ------------------------------------------------------------------ a plumes : tomber du ciel

	private void piquer() {
		ServerWorld sw = this.monde();
		Vector3d p = this.s.getPositionVec();
		sw.spawnParticle(JADE, p.x, p.y + 2, p.z, 14, 1.4, 1.4, 1.4, 0);
		sw.spawnParticle(ParticleTypes.CLOUD, p.x, p.y + 4, p.z, 4, 1, 1, 1, 0.02);
		boolean touche = !sw.hasNoCollisions(this.s, this.s.getBoundingBox().offset(0, -0.7, 0)) || this.s.isInWater();
		if (!touche && this.reste > 0)
			return;
		this.s.setEtat(RIEN);
		if (!touche)
			return;
		double chute = Math.max(0, this.altitude - p.y);
		double r = Math.min(12, 5 + chute / 6);
		float degats = (float) Math.min(60, this.force() + chute * 0.8);
		LightningBoltEntity eclair = EntityType.LIGHTNING_BOLT.create(sw);
		if (eclair != null) {
			eclair.setPosition(p.x, p.y, p.z);
			eclair.setEffectOnly(true);
			sw.addEntity(eclair);
		}
		for (double d = 1; d < r; d += 0.8)
			for (int i = 0; i < 6 + d * 4; i++) {
				double a = Math.PI * 2 * i / (6 + d * 4);
				sw.spawnParticle(d % 1.6 < 0.8 ? JADE : ParticleTypes.CLOUD, p.x + Math.cos(a) * d, p.y + 0.3, p.z + Math.sin(a) * d, 1, 0, 0.1, 0, 0);
			}
		this.son(SoundEvents.ENTITY_GENERIC_EXPLODE, 3.0F, 0.7F);
		for (LivingEntity c : this.ennemis(r, 4))
			this.frapper(c, degats, 1.2, 0.9);
	}

	// ------------------------------------------------------------------ basilic : la mue

	private void muer(PlayerEntity j) {
		ServerWorld sw = this.monde();
		GrandSerpentEntity peau = GrandsSerpents.basilic.create(sw);
		if (peau == null)
			return;
		peau.setLocationAndAngles(this.s.getPosX(), this.s.getPosY(), this.s.getPosZ(), this.s.rotationYaw, 0);
		peau.renderYawOffset = this.s.renderYawOffset;
		peau.rotationYawHead = this.s.renderYawOffset;
		peau.setNoAI(true);
		peau.setSilent(true);
		peau.setTamed(true);
		peau.setOwnerId(this.s.getOwnerId());
		peau.setEtat(MUE);
		peau.monture.reste = 160;
		sw.addEntity(peau);
		this.repos = 900;
		this.s.heal(this.s.getMaxHealth() * 0.4F);
		j.heal(6);
		purifier(this.s);
		purifier(j);
		this.s.addPotionEffect(new EffectInstance(Effects.SPEED, 120, 1));
		this.son(SoundEvents.ENTITY_CAT_HISS, 2.5F, 0.4F);
		sw.spawnParticle(VENIN, this.s.getPosX(), this.s.getPosY() + 2, this.s.getPosZ(), 80, 2, 1.5, 2, 0);
		GrandSerpentEntity.dire(j, "Il laisse sa peau aux ennemis : elle éclatera dans 8 secondes.");
	}

	private static void purifier(LivingEntity e) {
		for (EffectInstance i : new ArrayList<>(e.getActivePotionEffects()))
			if (i.getPotion().getEffectType() == EffectType.HARMFUL)
				e.removePotionEffect(i.getPotion());
	}

	/** La peau vide attire les ennemis, puis eclate en venin. */
	private void tickMue() {
		if (--this.reste > 0) {
			if (this.reste % 10 == 0)
				for (LivingEntity c : this.ennemis(24, 8))
					if (c instanceof MobEntity)
						((MobEntity) c).setAttackTarget(this.s);
			return;
		}
		Vector3d p = this.s.getPositionVec();
		this.monde().spawnParticle(VENIN, p.x, p.y + 1.5, p.z, 220, 3, 1.5, 3, 0);
		this.monde().spawnParticle(ParticleTypes.POOF, p.x, p.y + 1, p.z, 40, 2.5, 1, 2.5, 0.05);
		this.son(SoundEvents.ENTITY_DRAGON_FIREBALL_EXPLODE, 2.0F, 0.8F);
		for (LivingEntity c : this.ennemis(6, 4)) {
			this.frapper(c, 14, 0.6, 0.4);
			c.addPotionEffect(new EffectInstance(Effects.POISON, 200, 1));
		}
		this.s.remove();
	}

	/** Le regard du basilic monte : la proie devient pierre. Une morsure la brise. */
	static void petrifier(GrandSerpentEntity s, LivingEntity c) {
		boolean colosse = !c.isNonBoss() || c.getMaxHealth() > 200;
		int duree = colosse ? 50 : 120;
		c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, duree, colosse ? 2 : 8));
		c.addPotionEffect(new EffectInstance(Effects.WEAKNESS, duree, colosse ? 0 : 6));
		c.getPersistentData().putLong(PIERRE, s.world.getGameTime() + duree);
		((ServerWorld) s.world).spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.STONE.getDefaultState()), c.getPosX(), c.getPosY() + c.getHeight() / 2,
				c.getPosZ(), 30, c.getWidth() / 2, c.getHeight() / 3, c.getWidth() / 2, 0);
	}

	// ------------------------------------------------------------------ morsure du cavalier

	void mordre() {
		Vector3d b = this.s.bouche();
		this.s.world.playSound(null, b.x, b.y, b.z, SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, this.s.getSoundCategory(), 1.6F, 0.7F);
		AxisAlignedBB zone = new AxisAlignedBB(b, b.add(0, -this.s.espece.boucheHaut, 0)).grow(2.4, 1, 2.4);
		for (LivingEntity c : this.s.world.getEntitiesWithinAABB(LivingEntity.class, zone)) {
			if (!this.s.vise(c))
				continue;
			boolean pierre = c.getPersistentData().getLong(PIERRE) > this.s.world.getGameTime();
			if (pierre) {
				c.getPersistentData().remove(PIERRE);
				c.removePotionEffect(Effects.SLOWNESS);
				this.monde().spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.STONE.getDefaultState()), c.getPosX(), c.getPosY() + 1, c.getPosZ(), 120, 0.5,
						0.7, 0.5, 0.3);
				this.son(SoundEvents.BLOCK_STONE_BREAK, 2.5F, 0.5F);
				c.attackEntityFrom(DamageSource.causeMobDamage(this.s).setDamageBypassesArmor(), this.force() * 3);
			} else
				this.s.mordre(c);
		}
	}

	// ------------------------------------------------------------------ les serpents des glaces : la route de givre

	/** Cases sous lui et devant lui ; {avance, cote}. */
	private void poser(double arriere, double devant, int pente, boolean vide) {
		ServerWorld sw = this.monde();
		Vector3d av = Vector3d.fromPitchYaw(0, this.s.renderYawOffset);
		int sol = MathHelper.floor(this.s.getPosY() - 0.01);
		for (double d = arriere; d <= devant; d += 0.7)
			for (double c = -2.4; c <= 2.4; c += 0.8) {
				int marche = pente == 0 || d < 2.2 ? 0 : d < 5 ? pente : 2 * pente;
				BlockPos p = new BlockPos(this.s.getPosX() + av.x * d - av.z * c, sol + marche, this.s.getPosZ() + av.z * d + av.x * c);
				geler(sw, p, vide);
				if (!vide)
					geler(sw, p.down(), false);
			}
	}

	private static void geler(ServerWorld sw, BlockPos p, boolean vide) {
		BlockState b = sw.getBlockState(p);
		FluidState f = b.getFluidState();
		boolean fluide = !f.isEmpty() && b.getMaterial().isLiquid() && !sw.getBlockState(p.up()).getMaterial().isLiquid();
		if (!fluide && !(vide && b.isAir()))
			return;
		int dessous = !fluide || !f.isSource() ? 0 : b.getMaterial() == Material.LAVA ? 2 : 1;
		sw.setBlockState(p, RouteDeGivre.glace.getDefaultState().with(RouteDeGivre.Glace.FLUIDE, dessous), 3);
	}

	private void gelerFluides() {
		this.poser(-1.5, 6.5, 0, false);
	}

	private void route() {
		LivingEntity j = (LivingEntity) this.s.getControllingPassenger();
		int pente = j.rotationPitch < -12 ? 1 : j.rotationPitch > 28 ? -1 : 0;
		this.poser(-1.5, 6.5, pente, true);
		Vector3d b = this.s.bouche();
		Vector3d av = Vector3d.fromPitchYaw(0, this.s.renderYawOffset);
		this.monde().spawnParticle(GIVRE, b.x + av.x * 2, b.y - 1.5, b.z + av.z * 2, 10, 1.2, 1.2, 1.2, 0);
		this.monde().spawnParticle(ParticleTypes.ITEM_SNOWBALL, b.x + av.x * 3, b.y - 3, b.z + av.z * 3, 5, 1.4, 0.4, 1.4, 0);
	}

	// ------------------------------------------------------------------ a collerette : la couronne d'hiver

	private void couronne() {
		ServerWorld sw = this.monde();
		int t = this.s.ticksExisted;
		Vector3d o = this.s.getPositionVec();
		for (int i = 0; i < 12; i++) {
			double k = (i / 12.0 + t * 0.013) % 1, a = t * 0.22 + i * Math.PI * 2 / 3 + k * 3, r = 7.5 - k * 3;
			sw.spawnParticle(i % 3 == 0 ? ParticleTypes.CLOUD : i % 3 == 1 ? GIVRE : ParticleTypes.ITEM_SNOWBALL, o.x + Math.cos(a) * r, o.y + 0.3 + k * 7,
					o.z + Math.sin(a) * r, 1, 0.1, 0.1, 0.1, 0);
		}
		// fleches et boules de feu repartent d'ou elles viennent
		for (ProjectileEntity x : sw.getEntitiesWithinAABB(ProjectileEntity.class, this.s.getBoundingBox().grow(6))) {
			net.minecraft.entity.Entity tireur = x.func_234616_v_();
			if (x.getMotion().lengthSquared() < 0.05 || tireur == this.s || tireur instanceof LivingEntity && this.s.ami((LivingEntity) tireur))
				continue;
			Vector3d m = tireur == null ? x.getMotion().scale(-1)
					: tireur.getPositionVec().add(0, tireur.getHeight() * 0.6, 0).subtract(x.getPositionVec()).normalize().scale(Math.max(1.2, x.getMotion().length() * 1.3));
			x.setShooter(this.s);
			x.setMotion(m);
			x.velocityChanged = true;
			sw.spawnParticle(GIVRE, x.getPosX(), x.getPosY(), x.getPosZ(), 12, 0.2, 0.2, 0.2, 0);
			sw.playSound(null, x.getPosition(), SoundEvents.BLOCK_GLASS_BREAK, this.s.getSoundCategory(), 0.8F, 1.6F);
		}
		if (t % 20 == 0)
			this.son(SoundEvents.ITEM_ELYTRA_FLYING, 0.5F, 1.4F);
		if (t % 12 != 0)
			return;
		for (LivingEntity c : this.ennemis(8, 4))
			if (c.attackEntityFrom(DamageSource.causeMobDamage(this.s), 5))
				c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 3));
		LivingEntity j = (LivingEntity) this.s.getControllingPassenger();
		j.extinguish();
	}

	/** Sous le sable, le cavalier est hors d'atteinte ; il n'etouffe jamais dans un mur que longe son serpent. */
	@Mod.EventBusSubscriber
	public static class Protection {
		@SubscribeEvent
		public static void surAttaque(LivingAttackEvent e) {
			if (e.getEntityLiving().getRidingEntity() instanceof GrandSerpentEntity && e.getSource() != DamageSource.OUT_OF_WORLD
					&& (e.getSource() == DamageSource.IN_WALL || ((GrandSerpentEntity) e.getEntityLiving().getRidingEntity()).getEtat() == PLONGE))
				e.setCanceled(true);
		}
	}
}
