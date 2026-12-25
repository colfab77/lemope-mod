package net.mcreator.lemopemod.tortue;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.DamagingProjectileEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureAttribute;

import net.mcreator.lemopemod.sort.forge.SortsNecro;
import net.mcreator.lemopemod.magie.Ctx;
import net.mcreator.lemopemod.invocation.Invocations;
import net.mcreator.lemopemod.entity.Minisquelettephase3Entity;
import net.mcreator.lemopemod.LemopeBossIA;

import java.util.UUID;
import java.util.Set;
import java.util.Map;
import java.util.HashSet;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Le pouvoir du samourai des tortues, cote serveur. Accroupi une seconde sans bouger, avec un ennemi proche ou un avalvivant en main gauche :
 * le lotus se referme (5 secondes au plus), renvoie les fleches, puis s'ouvre en jardin. Voir {@link LotusEntity}.
 */
@Mod.EventBusSubscriber
public final class AbriLotus {
	/** Repos entre deux abris : 90 secondes. */
	public static final int REPOS = 1800;
	private static final int ATTENTE = 20;
	private static final double PRES = 12;
	/** Joueur : jusqu'a quand le bond du lotus bleu amortit la chute. */
	static final String BOND = "lemope_bond_lotus";

	private static final Map<UUID, LotusEntity> ABRIS = new HashMap<>();
	static final Set<LotusEntity> JARDINS_NOIRS = new HashSet<>();
	/** Joueur accroupi : sa place, et depuis combien de tics il n'a pas bouge. */
	private static final Map<UUID, double[]> ACCROUPIS = new HashMap<>();

	private AbriLotus() {
	}

	public static boolean mort(LivingEntity x) {
		return x.isEntityUndead() || x.getCreatureAttribute() == CreatureAttribute.UNDEAD;
	}

	/** Le lotus n'arrete pas les boss. */
	public static boolean petit(LivingEntity x) {
		return x.isNonBoss() && x.getMaxHealth() < 150 && !LemopeBossIA.estBoss(x);
	}

	private static boolean abrite(Entity e) {
		return e instanceof PlayerEntity && !e.world.isRemote && ABRIS.containsKey(e.getUniqueID());
	}

	/** L'abri de ce lotus est fini (ouvert ou disparu). */
	static void finir(LotusEntity l) {
		ABRIS.values().remove(l);
		if (!l.isAlive())
			JARDINS_NOIRS.remove(l);
	}

	// ------------------------------------------------------------------ la seve du lotus : tout le temps, en tenue complete
	/** Ce qui reste des coups des morts-vivants. */
	private static final float COUPS_DES_MORTS = 0.8F;

	@SubscribeEvent
	public static void seve(TickEvent.PlayerTickEvent event) {
		PlayerEntity p = event.player;
		if (event.phase != TickEvent.Phase.END || p.world.isRemote || p.ticksExisted % 20 != 0 || !p.isAlive() || p.isSpectator() || !Samourai.complete(p))
			return;
		// on attend la fin de l'effet pour le renouveler : le relancer plus tot remettrait sans cesse les soins a zero
		EffectInstance e = p.getActivePotionEffect(Effects.REGENERATION);
		if (e == null || e.getAmplifier() == 0 && e.getDuration() < 50)
			p.addPotionEffect(new EffectInstance(Effects.REGENERATION, 260, 0, true, false, true));
		if (p.ticksExisted % 100 == 0 && p.getFoodStats().needFood())
			p.getFoodStats().addStats(1, 0.5F);
	}

	@SubscribeEvent
	public static void coupDesMorts(LivingHurtEvent event) {
		Entity qui = event.getSource().getTrueSource();
		if (qui instanceof LivingEntity && event.getEntityLiving() instanceof PlayerEntity && mort((LivingEntity) qui) && Samourai.complete(event.getEntityLiving()))
			event.setAmount(event.getAmount() * COUPS_DES_MORTS);
	}

	// ------------------------------------------------------------------ se refermer
	@SubscribeEvent
	public static void accroupi(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayerEntity))
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) event.player;
		if (!p.isSneaking() || p.isSpectator() || p.isPassenger() || p.isHandActive() || p.isSwingInProgress || !p.isOnGround() || !Samourai.complete(p) || abrite(p)
				|| p.getCooldownTracker().hasCooldown(Samourai.plastron)) {
			ACCROUPIS.remove(p.getUniqueID());
			return;
		}
		double[] d = ACCROUPIS.get(p.getUniqueID());
		if (d == null || Math.abs(d[0] - p.getPosX()) + Math.abs(d[1] - p.getPosZ()) > 0.02)
			ACCROUPIS.put(p.getUniqueID(), new double[]{p.getPosX(), p.getPosZ(), 0});
		else if (++d[2] >= ATTENTE && (d[2] - ATTENTE) % 5 == 0 && (Avalvivant.de(p.getHeldItemOffhand()) != null || menace(p))) {
			ACCROUPIS.remove(p.getUniqueID());
			p.getCooldownTracker().setCooldown(Samourai.plastron, REPOS);
			ABRIS.put(p.getUniqueID(), LotusEntity.refermer(p));
		}
	}

	/** Un ennemi est-il assez pres ? Sans cela, on pourrait s'enfermer en construisant. */
	private static boolean menace(ServerPlayerEntity p) {
		return !p.world.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(PRES, 5, PRES),
				x -> ArmesSanctuaire.ennemi(p, x) || mort(x) && Ctx.ennemi(p, x)).isEmpty();
	}

	@SubscribeEvent
	public static void depart(PlayerEvent.PlayerLoggedOutEvent event) {
		ACCROUPIS.remove(event.getPlayer().getUniqueID());
		LotusEntity l = ABRIS.remove(event.getPlayer().getUniqueID());
		if (l != null)
			l.remove();
		JARDINS_NOIRS.removeIf(j -> j.maitre() == event.getPlayer());
	}

	// ------------------------------------------------------------------ dans l'abri : rien n'entre, rien ne sort
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void coup(LivingAttackEvent event) {
		if (abrite(event.getEntityLiving()) && event.getSource() != DamageSource.OUT_OF_WORLD && !event.getSource().canHarmInCreative())
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void frapper(AttackEntityEvent event) {
		if (abrite(event.getPlayer()))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void utiliser(PlayerInteractEvent.RightClickItem event) {
		if (abrite(event.getPlayer()))
			event.setCanceled(true);
	}

	/** Les projectiles rebondissent sur les petales et repartent vers le tireur. */
	@SubscribeEvent
	public static void rebond(ProjectileImpactEvent event) {
		RayTraceResult r = event.getRayTraceResult();
		if (!(r instanceof EntityRayTraceResult) || !(event.getEntity() instanceof ProjectileEntity))
			return;
		Entity touche = ((EntityRayTraceResult) r).getEntity();
		if (!abrite(touche))
			return;
		event.setCanceled(true);
		ProjectileEntity f = (ProjectileEntity) event.getEntity();
		Entity tireur = f.func_234616_v_();
		if (tireur == touche)
			return;
		double vitesse = Math.max(1, f.getMotion().length());
		Vector3d v = tireur == null
				? f.getMotion().scale(-1)
				: new Vector3d(tireur.getPosX(), tireur.getPosYHeight(0.6), tireur.getPosZ()).subtract(f.getPositionVec()).normalize().scale(vitesse);
		f.setMotion(v);
		f.velocityChanged = true;
		f.setShooter(touche);
		if (f instanceof DamagingProjectileEntity) {
			Vector3d a = v.normalize().scale(0.1);
			((DamagingProjectileEntity) f).accelerationX = a.x;
			((DamagingProjectileEntity) f).accelerationY = a.y;
			((DamagingProjectileEntity) f).accelerationZ = a.z;
		}
		touche.world.playSound(null, touche.getPosX(), touche.getPosY(), touche.getPosZ(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.PLAYERS, 0.8F, 1.5F);
	}

	// ------------------------------------------------------------------ les avalvivants bleu et noir
	@SubscribeEvent
	public static void chute(LivingFallEvent event) {
		LivingEntity x = event.getEntityLiving();
		if (x.world.isRemote || !(x instanceof PlayerEntity) || !x.getPersistentData().contains(BOND))
			return;
		if (x.world.getGameTime() < x.getPersistentData().getLong(BOND))
			event.setCanceled(true);
		x.getPersistentData().remove(BOND);
	}

	@SubscribeEvent
	public static void trepas(LivingDeathEvent event) {
		LivingEntity x = event.getEntityLiving();
		if (JARDINS_NOIRS.isEmpty() || x.world.isRemote || !mort(x) || !petit(x))
			return;
		for (LotusEntity l : new ArrayList<>(JARDINS_NOIRS)) {
			ServerPlayerEntity p = l.maitre();
			if (l.world == x.world && p != null && l.getDistanceSq(x) < 10 * 10 && !Invocations.estAmi(x) && l.relever()) {
				relever(p, x);
				return;
			}
		}
	}

	/** Le mort se releve pour vingt secondes, du cote du samourai (meme regle que les serviteurs des sorts de necromancie). */
	private static void relever(ServerPlayerEntity p, LivingEntity x) {
		ServerWorld w = p.getServerWorld();
		Entity e = Minisquelettephase3Entity.entity.create(w);
		if (!(e instanceof TameableEntity))
			return;
		TameableEntity m = (TameableEntity) e;
		m.setLocationAndAngles(x.getPosX(), x.getPosY(), x.getPosZ(), x.rotationYaw, 0);
		m.setTamed(true);
		m.setTamedBy(p);
		CompoundNBT d = m.getPersistentData();
		d.putBoolean(Invocations.IA_POSEE, true);
		d.putUniqueId(Invocations.MAITRE, p.getUniqueID());
		d.putInt(Invocations.MODE, Invocations.ATTAQUE);
		d.putLong(SortsNecro.TEMPORAIRE, w.getGameTime() + 400);
		w.addEntity(m);
		w.spawnParticle(ParticleTypes.SOUL, x.getPosX(), x.getPosY() + 0.4, x.getPosZ(), 12, 0.3, 0.4, 0.3, 0.03);
		w.playSound(null, x.getPosX(), x.getPosY(), x.getPosZ(), SoundEvents.PARTICLE_SOUL_ESCAPE, SoundCategory.PLAYERS, 1.5F, 0.7F);
	}
}
