package net.mcreator.lemopemod.tortue;

import java.util.List;
import java.util.function.Predicate;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.Tortuewarrior2passifEntity;
import net.mcreator.lemopemod.entity.Tortuewarrior2Entity;
import net.mcreator.lemopemod.entity.Tortuewarrior1passifEntity;
import net.mcreator.lemopemod.entity.Tortuewarrior1Entity;
import net.mcreator.lemopemod.entity.TortuereineEntity;
import net.mcreator.lemopemod.entity.TortuegeantEntity;
import net.mcreator.lemopemod.entity.ReinetortueavecdressEntity;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;

/**
 * Comportement commun de la Tribu des Tortues.
 * <ul>
 * <li>Les gardes hostiles n'attaquent pas d'eux-memes les membres de la tribu.</li>
 * <li>Une tortue paisible ne devient hostile que si un etre vivant (pas une tortue) la frappe ; elle garde sa vie,
 * vise l'agresseur et appelle les tortues voisines a l'aide. Un Tribulon qui frappe : elle se defend sans changer.</li>
 * <li>La Reine passe en tenue de guerre quand on l'attaque (vie conservee) et appelle des gardes, avec une limite.</li>
 * <li>Les tortues en colere se calment apres une minute sans cible et redeviennent paisibles.</li>
 * </ul>
 */
public final class ComportementTortue {
	private static final String TAG_COLERE = "lemope_colere";
	private static final String TAG_CALME = "lemope_calme";
	private static final String TAG_RENFORT = "lemope_renfort";
	private static final int DUREE_CALME = 1200; // 1 minute sans cible
	private static final int DELAI_RENFORT = 400; // la Reine appelle un garde toutes les 20 s au plus
	private static final int MAX_GARDES = 6;
	private static final double RAYON_ALERTE = 12;

	private ComportementTortue() {
	}

	/** Membre de la tribu : les gardes ne l'attaquent pas d'eux-memes. */
	public static boolean estMembre(Entity e) {
		return e instanceof PlayerEntity && Lemopemodv2ModVariables.pv(e).afiliation_tortue;
	}

	/** Filtre pour les buts « attaquer le joueur le plus proche » des tortues hostiles. */
	public static final Predicate<LivingEntity> CIBLE_JOUEUR = e -> !estMembre(e);

	public static boolean estTortue(Entity e) {
		if (e == null)
			return false;
		ResourceLocation id = e.getType().getRegistryName();
		return id != null && "lemopemodv2".equals(id.getNamespace()) && id.getPath().contains("tortue");
	}

	/** Agresseur qui fache la tribu : un etre vivant qui n'est ni une tortue ni un joueur en creatif. */
	private static LivingEntity agresseur(DamageSource source) {
		Entity src = source == null ? null : source.getTrueSource();
		if (!(src instanceof LivingEntity) || estTortue(src))
			return null;
		if (src instanceof PlayerEntity && ((PlayerEntity) src).isCreative())
			return null;
		return (LivingEntity) src;
	}

	private static boolean estTribulon(Entity e) {
		ResourceLocation id = e.getType().getRegistryName();
		return id != null && "lemopemodv2".equals(id.getNamespace()) && (id.getPath().equals("tribulon") || id.getPath().equals("glacies"));
	}

	// ---------- coups legers ----------

	/** Un simple coup de poing d'un joueur : la tortue proteste mais ne se fache pas (et ne prend pas de degats). */
	private static boolean coupLeger(MobEntity m, DamageSource source, float degats) {
		Entity src = source == null ? null : source.getTrueSource();
		if (!(src instanceof PlayerEntity) || source.getImmediateSource() != src)
			return false;
		PlayerEntity p = (PlayerEntity) src;
		if (degats >= 3 || !p.getHeldItemMainhand().isEmpty())
			return false;
		if (m.world instanceof ServerWorld)
			((ServerWorld) m.world).spawnParticle(ParticleTypes.ANGRY_VILLAGER, m.getPosX(), m.getPosY() + m.getHeight() + 0.3, m.getPosZ(), 1, 0.2,
					0.1, 0.2, 0);
		p.sendStatusMessage(new net.minecraft.util.text.StringTextComponent(
				net.minecraft.util.text.TextFormatting.GOLD + "La tortue te regarde de travers... Ne recommence pas avec une arme."), true);
		return true;
	}

	/** Un membre de la tribu qui fache une tortue perd de la reputation. */
	private static void punir(LivingEntity cible) {
		if (!(cible instanceof PlayerEntity) || !estMembre(cible))
			return;
		Lemopemodv2ModVariables.PlayerVariables v = Lemopemodv2ModVariables.pv(cible);
		v.nv_tortue = Math.max(0, v.nv_tortue - 25);
		cible.getPersistentData().putDouble("nv_tortue", v.nv_tortue);
		v.syncPlayerVariables(cible);
		((PlayerEntity) cible).sendStatusMessage(new net.minecraft.util.text.StringTextComponent(
				net.minecraft.util.text.TextFormatting.RED + "-25 réputation : tu as attaqué un membre de la tribu."), true);
	}

	// ---------- guerriers paisibles ----------

	/** Appele quand un guerrier paisible est blesse. Renvoie true si le guerrier a ete remplace (le coup est alors donne au nouveau). */
	public static boolean guerrierBlesse(MobEntity passif, DamageSource source, float degats) {
		if (passif.world.isRemote() || passif.removed)
			return false;
		if (coupLeger(passif, source, degats))
			return true;
		LivingEntity cible = agresseur(source);
		if (cible == null || estTribulon(cible))
			return false; // chute, cactus, Tribulon... : il se defend normalement
		punir(cible);
		MobEntity hostile = enColere(passif, cible);
		if (hostile == null)
			return false;
		alerter(passif.world, passif, cible);
		hostile.attackEntityFrom(source, degats);
		return true;
	}

	/** Remplace une tortue paisible par sa version en colere. */
	private static MobEntity enColere(MobEntity passif, LivingEntity cible) {
		MobEntity hostile;
		if (passif instanceof Tortuewarrior1passifEntity.CustomEntity)
			hostile = new Tortuewarrior1Entity.CustomEntity(Tortuewarrior1Entity.entity, passif.world);
		else if (passif instanceof Tortuewarrior2passifEntity.CustomEntity)
			hostile = new Tortuewarrior2Entity.CustomEntity(Tortuewarrior2Entity.entity, passif.world);
		else if (passif instanceof TortuereineEntity.CustomEntity)
			hostile = new ReinetortueavecdressEntity.CustomEntity(ReinetortueavecdressEntity.entity, passif.world);
		else
			return null;
		remplacer(passif, hostile);
		hostile.getPersistentData().putBoolean(TAG_COLERE, true);
		hostile.setAttackTarget(cible);
		hostile.setRevengeTarget(cible);
		return hostile;
	}

	private static void remplacer(MobEntity ancien, MobEntity nouveau) {
		nouveau.setLocationAndAngles(ancien.getPosX(), ancien.getPosY(), ancien.getPosZ(), ancien.rotationYaw, ancien.rotationPitch);
		nouveau.setRenderYawOffset(ancien.renderYawOffset);
		nouveau.setRotationYawHead(ancien.getRotationYawHead());
		float ratio = ancien.getHealth() / Math.max(1f, ancien.getMaxHealth());
		nouveau.setHealth(Math.max(1f, nouveau.getMaxHealth() * ratio));
		if (ancien.hasCustomName()) {
			nouveau.setCustomName(ancien.getCustomName());
			nouveau.setCustomNameVisible(ancien.isCustomNameVisible());
		}
		if (ancien.isNoDespawnRequired())
			nouveau.enablePersistence();
		ancien.world.addEntity(nouveau);
		ancien.remove();
	}

	/** Les tortues voisines viennent a l'aide : les paisibles se fachent, les gardes visent l'agresseur. */
	private static void alerter(World world, Entity centre, LivingEntity cible) {
		AxisAlignedBB zone = centre.getBoundingBox().grow(RAYON_ALERTE);
		List<MobEntity> voisins = world.getEntitiesWithinAABB(MobEntity.class, zone, e -> e != centre && e.isAlive() && estTortue(e));
		int n = 0;
		for (MobEntity m : voisins) {
			if (n++ >= 8)
				break;
			if (m instanceof Tortuewarrior1passifEntity.CustomEntity || m instanceof Tortuewarrior2passifEntity.CustomEntity) {
				enColere(m, cible);
			} else if (m instanceof Tortuewarrior1Entity.CustomEntity || m instanceof Tortuewarrior2Entity.CustomEntity
					|| m instanceof TortuegeantEntity.CustomEntity || m instanceof ReinetortueavecdressEntity.CustomEntity) {
				if (m.getAttackTarget() == null)
					m.setAttackTarget(cible);
			}
		}
	}

	// ---------- la Reine ----------

	/** La Reine est attaquee : tenue de guerre, deux gardes, parfois une tortue geante. */
	public static boolean reineAttaquee(MobEntity reine, DamageSource source, float degats) {
		if (reine.world.isRemote() || reine.removed)
			return false;
		if (coupLeger(reine, source, degats))
			return true;
		LivingEntity cible = agresseur(source);
		if (cible == null || estTribulon(cible))
			return false;
		World world = reine.world;
		if (!(cible instanceof PlayerEntity)) {
			// un monstre attaque la Reine : elle reste calme et ses gardes s'en occupent
			if (reine.getPersistentData().getInt(TAG_RENFORT) <= 0 || reine.ticksExisted - reine.getPersistentData().getInt(TAG_RENFORT) > DELAI_RENFORT) {
				reine.getPersistentData().putInt(TAG_RENFORT, Math.max(1, reine.ticksExisted));
				appelerGarde(reine, cible, world.getRandom().nextBoolean());
			}
			alerter(world, reine, cible);
			return false;
		}
		punir(cible);
		MobEntity guerre = enColere(reine, cible);
		if (guerre == null)
			return false;
		appelerGarde(guerre, cible, true);
		appelerGarde(guerre, cible, false);
		if (world.getRandom().nextInt(20) == 0) {
			TortuegeantEntity.CustomEntity geant = new TortuegeantEntity.CustomEntity(TortuegeantEntity.entity, world);
			geant.setLocationAndAngles(guerre.getPosX(), guerre.getPosY(), guerre.getPosZ() - 1, world.getRandom().nextFloat() * 360F, 0);
			geant.getPersistentData().putBoolean(TAG_COLERE, true);
			geant.setAttackTarget(cible);
			world.addEntity(geant);
		}
		alerter(world, guerre, cible);
		if (world instanceof ServerWorld)
			((ServerWorld) world).spawnParticle(ParticleTypes.ANGRY_VILLAGER, guerre.getPosX(), guerre.getPosY() + 2, guerre.getPosZ(), 6, 0.6, 0.4,
					0.6, 0);
		guerre.attackEntityFrom(source, degats);
		return true;
	}

	private static void appelerGarde(MobEntity reine, LivingEntity cible, boolean type1) {
		World world = reine.world;
		MobEntity garde = type1
				? new Tortuewarrior1Entity.CustomEntity(Tortuewarrior1Entity.entity, world)
				: new Tortuewarrior2Entity.CustomEntity(Tortuewarrior2Entity.entity, world);
		double dx = world.getRandom().nextInt(3) - 1, dz = world.getRandom().nextInt(3) - 1;
		garde.setLocationAndAngles(reine.getPosX() + dx, reine.getPosY(), reine.getPosZ() + dz, world.getRandom().nextFloat() * 360F, 0);
		garde.getPersistentData().putBoolean(TAG_COLERE, true);
		if (cible != null)
			garde.setAttackTarget(cible);
		world.addEntity(garde);
	}

	/** Reine en tenue de guerre, a chaque tick : renforts limites pendant le combat, puis retour au calme. */
	public static void reineEnGuerreTick(MobEntity reine) {
		if (reine.world.isRemote() || !reine.isAlive())
			return;
		LivingEntity cible = reine.getAttackTarget();
		CompoundNBT d = reine.getPersistentData();
		if (cible != null && cible.isAlive()) {
			int t = d.getInt(TAG_RENFORT) + 1;
			if (t >= DELAI_RENFORT) {
				t = 0;
				int gardes = reine.world.getEntitiesWithinAABB(MobEntity.class, reine.getBoundingBox().grow(16),
						e -> e instanceof Tortuewarrior1Entity.CustomEntity || e instanceof Tortuewarrior2Entity.CustomEntity).size();
				if (gardes < MAX_GARDES)
					appelerGarde(reine, cible, reine.world.getRandom().nextBoolean());
			}
			d.putInt(TAG_RENFORT, t);
		}
		tickColere(reine);
	}

	// ---------- retour au calme ----------

	/** Une tortue en colere (fachee par un coup) se calme apres une minute sans cible. */
	public static void tickColere(MobEntity m) {
		if (m.world.isRemote() || !m.isAlive() || (m.ticksExisted % 20) != 0)
			return;
		CompoundNBT d = m.getPersistentData();
		if (!d.getBoolean(TAG_COLERE))
			return;
		LivingEntity cible = m.getAttackTarget();
		if (cible != null && cible.isAlive()) {
			d.putInt(TAG_CALME, 0);
			return;
		}
		int calme = d.getInt(TAG_CALME) + 20;
		if (calme < DUREE_CALME) {
			d.putInt(TAG_CALME, calme);
			return;
		}
		MobEntity paisible;
		if (m instanceof Tortuewarrior1Entity.CustomEntity)
			paisible = new Tortuewarrior1passifEntity.CustomEntity(Tortuewarrior1passifEntity.entity, m.world);
		else if (m instanceof Tortuewarrior2Entity.CustomEntity)
			paisible = new Tortuewarrior2passifEntity.CustomEntity(Tortuewarrior2passifEntity.entity, m.world);
		else if (m instanceof ReinetortueavecdressEntity.CustomEntity)
			paisible = new TortuereineEntity.CustomEntity(TortuereineEntity.entity, m.world);
		else {
			d.remove(TAG_COLERE); // geante : elle reste, mais n'est plus en colere
			return;
		}
		remplacer(m, paisible);
	}
}
