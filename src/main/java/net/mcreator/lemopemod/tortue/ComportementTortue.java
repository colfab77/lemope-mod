package net.mcreator.lemopemod.tortue;

import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.Tortuewarrior2Entity;
import net.mcreator.lemopemod.entity.Tortuewarrior1Entity;
import net.mcreator.lemopemod.entity.TortuereineEntity;
import net.mcreator.lemopemod.entity.TortuegeantEntity;
import net.mcreator.lemopemod.entity.ReinetortueavecdressEntity;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;

/**
 * Colere de la Tribu des Tortues, facon « etoiles » :
 * <ul>
 * <li>Une tortue n'est plus jamais remplacee par une autre creature quand on la frappe (l'ancien systeme
 * la rendait hostile pour toujours, d'ou les poursuites sans fin).</li>
 * <li>Un coup leger (1 degat ou moins, comme un poing) compte 1, un coup d'arme compte 2. A 5 en moins de
 * 10 secondes, la tortue comprend qu'on lui veut du mal : elle et ses voisines contre-attaquent, la Reine
 * appelle ses gardes.</li>
 * <li>Si le joueur ne frappe plus pendant 10 secondes, tout le monde se calme et les gardes appeles repartent.
 * Mais la tribu se mefie : vigilance +1 (max 3). La vigilance baisse de 1 toutes les 10 minutes.</li>
 * <li>Vigilance : il faut moins de coups pour les facher, le commerce coute plus cher (surtaxe) et la
 * reputation gagnee est reduite.</li>
 * </ul>
 */
@Mod.EventBusSubscriber
public final class ComportementTortue {
	private static final String T_COLERE_J = "lemope_colere_j", T_COLERE_DERNIER = "lemope_colere_dernier";
	private static final String T_COUPS_J = "lemope_coups_j", T_COUPS_N = "lemope_coups_n", T_COUPS_T = "lemope_coups_t";
	private static final String T_GARDE = "lemope_garde_reine";
	private static final String P_VIG = "lemope_tortue_vigilance", P_VIG_T = "lemope_tortue_vigilance_t";
	private static final String P_EPISODE = "lemope_tortue_colere_t", P_CALME_MSG = "lemope_tortue_calme_msg";
	public static final int FENETRE = 200; // 10 secondes
	private static final int SEUIL = 5;
	private static final int VIG_MAX = 3, VIG_BAISSE = 12000;
	private static final int MAX_GARDES = 4;

	private ComportementTortue() {
	}

	// ---------- outils ----------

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

	/** Gardes hostiles de nature : ils attaquent les etrangers a la tribu d'eux-memes. */
	private static boolean hostileDeNature(Entity m) {
		return m instanceof Tortuewarrior1Entity.CustomEntity || m instanceof Tortuewarrior2Entity.CustomEntity
				|| m instanceof TortuegeantEntity.CustomEntity || m instanceof ReinetortueavecdressEntity.CustomEntity;
	}

	private static CompoundNBT pdata(PlayerEntity p) {
		CompoundNBT root = p.getPersistentData();
		if (!root.contains(PlayerEntity.PERSISTED_NBT_TAG))
			root.put(PlayerEntity.PERSISTED_NBT_TAG, new CompoundNBT());
		return root.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
	}

	/** Mefiance de la tribu envers ce joueur, de 0 a 3. */
	public static int vigilance(PlayerEntity p) {
		CompoundNBT d = pdata(p);
		int v = d.getInt(P_VIG);
		if (v <= 0)
			return 0;
		long ecoule = p.world.getGameTime() - d.getLong(P_VIG_T);
		int baisse = (int) Math.max(0, ecoule / VIG_BAISSE);
		if (baisse > 0) {
			v = Math.max(0, v - baisse);
			d.putInt(P_VIG, v);
			d.putLong(P_VIG_T, d.getLong(P_VIG_T) + (long) baisse * VIG_BAISSE);
		}
		return v;
	}

	/** Pieces en plus a payer a cause de la mefiance. */
	public static int surtaxe(PlayerEntity p) {
		return vigilance(p);
	}

	/** Part de reputation gardee (1 = tout, 0.25 = un quart). */
	public static double partReputation(PlayerEntity p) {
		return 1 - 0.25 * vigilance(p);
	}

	private static int seuil(PlayerEntity p) {
		return Math.max(2, SEUIL - vigilance(p));
	}

	/** Cette tortue est-elle en colere contre ce joueur ? */
	public static boolean enColereContre(Entity m, PlayerEntity p) {
		CompoundNBT d = m.getPersistentData();
		return d.hasUniqueId(T_COLERE_J) && d.getUniqueId(T_COLERE_J).equals(p.getUniqueID());
	}

	private static void particules(Entity m, net.minecraft.particles.IParticleData type, int n) {
		if (m.world instanceof ServerWorld)
			((ServerWorld) m.world).spawnParticle(type, m.getPosX(), m.getPosY() + m.getHeight() + 0.3, m.getPosZ(), n, 0.3, 0.2, 0.3, 0);
	}

	// ---------- les coups ----------

	@SubscribeEvent
	public static void onAttack(LivingAttackEvent event) {
		LivingEntity cible = event.getEntityLiving();
		if (cible.world.isRemote() || !(cible instanceof MobEntity) || !estTortue(cible))
			return;
		Entity src = event.getSource().getTrueSource();
		if (!(src instanceof PlayerEntity))
			return;
		MobEntity m = (MobEntity) cible;
		PlayerEntity p = (PlayerEntity) src;
		long now = m.world.getGameTime();
		CompoundNBT d = m.getPersistentData();
		if (enColereContre(m, p)) {
			d.putLong(T_COLERE_DERNIER, now);
			return;
		}
		boolean leger = event.getAmount() <= 1;
		boolean memeJoueur = d.hasUniqueId(T_COUPS_J) && d.getUniqueId(T_COUPS_J).equals(p.getUniqueID());
		int n = memeJoueur && now - d.getLong(T_COUPS_T) <= FENETRE ? d.getInt(T_COUPS_N) : 0;
		n += leger ? 1 : 2;
		d.putUniqueId(T_COUPS_J, p.getUniqueID());
		d.putInt(T_COUPS_N, n);
		d.putLong(T_COUPS_T, now);
		int seuil = seuil(p);
		if (n >= seuil) {
			d.putInt(T_COUPS_N, 0);
			declencher(m, p);
			return;
		}
		particules(m, ParticleTypes.ANGRY_VILLAGER, 1);
		m.world.playSound(null, m.getPosX(), m.getPosY(), m.getPosZ(), SoundEvents.ENTITY_TURTLE_HURT, SoundCategory.NEUTRAL, 0.8f, 0.7f);
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + (leger ? "La tortue proteste" : "La tortue n'apprécie pas du tout")
				+ TextFormatting.GRAY + " (" + n + "/" + seuil + ")"), true);
		if (leger)
			event.setCanceled(true); // un coup de poing ne blesse pas et ne fâche pas
	}

	/** Le joueur a depasse les bornes : la tortue et ses voisines se fâchent. */
	private static void declencher(MobEntity m, PlayerEntity p) {
		World world = m.world;
		long now = world.getGameTime();
		CompoundNBT pd = pdata(p);
		boolean nouvelEpisode = now - pd.getLong(P_EPISODE) > FENETRE;
		pd.putLong(P_EPISODE, now);
		if (nouvelEpisode) {
			int v = Math.min(VIG_MAX, vigilance(p) + 1);
			pd.putInt(P_VIG, v);
			pd.putLong(P_VIG_T, now);
			if (estMembre(p)) {
				Lemopemodv2ModVariables.PlayerVariables vars = Lemopemodv2ModVariables.pv(p);
				vars.nv_tortue = Math.max(0, vars.nv_tortue - 25);
				p.getPersistentData().putDouble("nv_tortue", vars.nv_tortue);
				vars.syncPlayerVariables(p);
			}
			p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "La tribu a compris que tu lui veux du mal ! "
					+ TextFormatting.GRAY + "Arrête de frapper 10 secondes pour qu'elle se calme."), false);
		}
		double rayon = 10 + 4 * vigilance(p);
		AxisAlignedBB zone = m.getBoundingBox().grow(rayon);
		List<MobEntity> voisins = world.getEntitiesWithinAABB(MobEntity.class, zone, e -> e.isAlive() && estTortue(e));
		int k = 0;
		for (MobEntity t : voisins) {
			if (t != m && k++ >= 10)
				continue;
			facher(t, p, now);
		}
		facher(m, p, now);
		if (m instanceof TortuereineEntity.CustomEntity || m instanceof ReinetortueavecdressEntity.CustomEntity) {
			int gardes = world.getEntitiesWithinAABB(MobEntity.class, m.getBoundingBox().grow(16), e -> e.getPersistentData().getBoolean(T_GARDE))
					.size();
			for (int i = gardes; i < Math.min(MAX_GARDES, gardes + 2); i++)
				appelerGarde(m, p, i % 2 == 0, now);
			world.playSound(null, m.getPosX(), m.getPosY(), m.getPosZ(), SoundEvents.EVENT_RAID_HORN, SoundCategory.HOSTILE, 1.2f, 1.3f);
		}
	}

	private static void facher(MobEntity t, PlayerEntity p, long now) {
		CompoundNBT d = t.getPersistentData();
		d.putUniqueId(T_COLERE_J, p.getUniqueID());
		d.putLong(T_COLERE_DERNIER, now);
		t.setAttackTarget(p);
		particules(t, ParticleTypes.ANGRY_VILLAGER, 4);
	}

	private static void appelerGarde(MobEntity reine, PlayerEntity p, boolean type1, long now) {
		World world = reine.world;
		MobEntity garde = type1
				? new Tortuewarrior1Entity.CustomEntity(Tortuewarrior1Entity.entity, world)
				: new Tortuewarrior2Entity.CustomEntity(Tortuewarrior2Entity.entity, world);
		double dx = world.getRandom().nextInt(5) - 2, dz = world.getRandom().nextInt(5) - 2;
		garde.setLocationAndAngles(reine.getPosX() + dx, reine.getPosY(), reine.getPosZ() + dz, world.getRandom().nextFloat() * 360F, 0);
		garde.getPersistentData().putBoolean(T_GARDE, true);
		world.addEntity(garde);
		facher(garde, p, now);
		if (world instanceof ServerWorld)
			((ServerWorld) world).spawnParticle(ParticleTypes.CLOUD, garde.getPosX(), garde.getPosY() + 0.5, garde.getPosZ(), 10, 0.3, 0.5, 0.3, 0.02);
	}

	// ---------- chaque tick : garder la cible ou se calmer ----------

	@SubscribeEvent
	public static void onTick(LivingEvent.LivingUpdateEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote() || !(e instanceof MobEntity) || (e.ticksExisted % 5) != 0 || !estTortue(e))
			return;
		MobEntity m = (MobEntity) e;
		CompoundNBT d = m.getPersistentData();
		long now = m.world.getGameTime();
		if (d.hasUniqueId(T_COLERE_J)) {
			UUID id = d.getUniqueId(T_COLERE_J);
			PlayerEntity p = m.world.getPlayerByUuid(id);
			boolean fini = p == null || !p.isAlive() || p.isSpectator() || now - d.getLong(T_COLERE_DERNIER) > FENETRE
					|| m.getDistanceSq(p) > 48 * 48;
			if (!fini) {
				if (m.getAttackTarget() != p)
					m.setAttackTarget(p);
				return;
			}
			calmer(m, p);
			return;
		}
		LivingEntity t = m.getAttackTarget();
		if (t instanceof PlayerEntity && !(hostileDeNature(m) && !estMembre(t)))
			m.setAttackTarget(null);
		if (m.getRevengeTarget() instanceof PlayerEntity)
			m.setRevengeTarget(null);
	}

	private static void calmer(MobEntity m, PlayerEntity p) {
		CompoundNBT d = m.getPersistentData();
		d.remove(T_COLERE_J);
		d.remove(T_COLERE_DERNIER);
		m.setAttackTarget(null);
		m.setRevengeTarget(null);
		if (d.getBoolean(T_GARDE)) {
			if (m.world instanceof ServerWorld)
				((ServerWorld) m.world).spawnParticle(ParticleTypes.CLOUD, m.getPosX(), m.getPosY() + 0.5, m.getPosZ(), 12, 0.3, 0.5, 0.3, 0.02);
			m.remove();
		} else {
			particules(m, ParticleTypes.HAPPY_VILLAGER, 3);
		}
		if (p != null) {
			CompoundNBT pd = pdata(p);
			long now = m.world.getGameTime();
			if (now - pd.getLong(P_CALME_MSG) > 100) {
				pd.putLong(P_CALME_MSG, now);
				int v = vigilance(p);
				p.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "La tribu se calme... mais se méfie de toi. "
						+ TextFormatting.GRAY + "Méfiance " + v + "/3 : surtaxe de " + v + " pièce(s), réputation gagnée -" + (25 * v) + "%."), false);
			}
		}
	}

	// ---------- anciens appels des entites (gardes pour compatibilite) ----------

	/** Ancien point d'entree : la colere est geree par {@link #onAttack}. */
	public static boolean guerrierBlesse(MobEntity passif, DamageSource source, float degats) {
		return false;
	}

	/** Ancien point d'entree : la colere est geree par {@link #onAttack}. */
	public static boolean reineAttaquee(MobEntity reine, DamageSource source, float degats) {
		return false;
	}

	/** Ancien point d'entree : le calme est gere par {@link #onTick}. */
	public static void reineEnGuerreTick(MobEntity reine) {
	}

	/** Ancien point d'entree : le calme est gere par {@link #onTick}. */
	public static void tickColere(MobEntity m) {
	}
}
