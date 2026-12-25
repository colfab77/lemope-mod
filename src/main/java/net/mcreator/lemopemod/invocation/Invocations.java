package net.mcreator.lemopemod.invocation;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.world.server.ServerWorld;

import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

/**
 * Cerveau des invocations du nécromancien.
 *
 * Accroupi + clic droit main vide sur une invocation :
 *  - squelette fermier : fixe sa zone de travail à l'endroit où il se trouve (récolte et replante tout seul) ;
 *  - squelettes soldats : change de mode (Escorte, Défense, Attaque) ;
 *  - dragon compagnon : change de mode d'attaque (Équilibré, Corps à corps, Souffle, Passif).
 * Clic droit à l'arrière du carrosse : ouvre son coffre.
 *
 * Tout est rangé dans les données persistantes de la créature, donc gardé à la sauvegarde.
 */
@Mod.EventBusSubscriber
public class Invocations {
	public static final String MODE = "lemope_mode";
	public static final String GARDE_X = "lemope_garde_x", GARDE_Y = "lemope_garde_y", GARDE_Z = "lemope_garde_z";
	public static final String ZONE = "lemope_zone";
	public static final String MAITRE = "lemope_maitre";
	public static final String IA_POSEE = "lemope_ia";

	public static final Set<String> SOLDATS = new HashSet<>(Arrays.asList("minisquelettephase_1", "minisquelettephase_2", "minisquelettephase_3",
			"loupssquelettique"));
	public static final String FERMIER = "minisquelettefermier";
	public static final String DRAGON = "dragonsquelettiqueinvocation";
	public static final String CARROSSE = "charsquelettique";
	/** Le char de Wylkroms : même carrosse, autres montures. */
	public static final String CARROSSE_WYLKROMS = "char_wylkroms";
	/** Les créatures amies du nécromancien, qu'un soldat ne doit jamais attaquer. */
	public static final Set<String> AMIS = new HashSet<>(Arrays.asList("minisquelettephase_1", "minisquelettephase_2", "minisquelettephase_3",
			"loupssquelettique", FERMIER, DRAGON, CARROSSE, CARROSSE_WYLKROMS, "wylkroms_squelettique", "dromaxe_squelettique", "coffreentitesquelettique", "squelettepacifie", "monturesquelletique",
			"monturesquelettiquenonsquelettique", "empereurdessquelettespassif"));

	/** Jusqu'où un soldat en mode Attaque chasse, autour de son maître. */
	public static final int RAYON_ATTAQUE = 32;

	public static final int ESCORTE = 0, DEFENSE = 1, ATTAQUE = 2, RESTER = 3, PASSIF = 4;
	public static final String[] NOMS_SOLDAT = {"Escorte", "Défense", "Attaque", "Reste ici", "Passif"};
	public static final String[] AIDE_SOLDAT = {"Te suit et tue tout monstre qui t'attaque ou te vise",
			"Garde cet endroit : chasse les monstres qui approchent, puis revient à son poste",
			"Chasse tous les monstres dans un rayon de " + RAYON_ATTAQUE + " blocs autour de toi", "Ne bouge plus d'ici, frappe seulement ce qui vient au contact",
			"Te suit sans jamais attaquer"};

	public static final int D_EQUILIBRE = 0, D_MELEE = 1, D_SOUFFLE = 2, D_PASSIF = 3;
	private static final String[] NOMS_DRAGON = {"Équilibré", "Corps à corps", "Souffle à distance", "Passif"};
	private static final String[] AIDE_DRAGON = {"mord et crache son souffle", "fonce et mord, sans souffle",
			"reste à distance et crache son souffle", "n'attaque plus, suit son maître"};

	public static String id(Entity e) {
		ResourceLocation rl = e.getType().getRegistryName();
		return rl != null && "lemopemodv2".equals(rl.getNamespace()) ? rl.getPath() : "";
	}

	public static boolean estCarrosse(String id) {
		return CARROSSE.equals(id) || CARROSSE_WYLKROMS.equals(id);
	}

	public static int mode(Entity e) {
		return e.getPersistentData().getInt(MODE);
	}

	public static boolean estAmi(Entity e) {
		return AMIS.contains(id(e));
	}

	// ---------- Dragon : utilisé par DragonsquelettiqueinvocationEntity ----------
	public static boolean dragonPeutMordre(Entity dragon) {
		int m = mode(dragon);
		return m == D_EQUILIBRE || m == D_MELEE;
	}

	public static boolean dragonPeutSouffler(Entity dragon) {
		int m = mode(dragon);
		return m == D_EQUILIBRE || m == D_SOUFFLE;
	}

	// ---------- Mise en place de l'IA quand la créature arrive dans le monde ----------
	@SubscribeEvent
	public static void arrivee(EntityJoinWorldEvent event) {
		if (event.getWorld().isRemote() || !(event.getEntity() instanceof MobEntity))
			return;
		MobEntity mob = (MobEntity) event.getEntity();
		String id = id(mob);
		if (id.isEmpty())
			return;
		if (!mob.getPersistentData().getBoolean(IA_POSEE)) {
			mob.getPersistentData().putBoolean(IA_POSEE, true);
			apparition(mob, id);
			if (FERMIER.equals(id)) {
				PlayerEntity joueur = mob.world.getClosestPlayer(mob, 6);
				if (!Totem.poser(mob, joueur, mob.getPosition())) {
					event.setCanceled(true);
					return;
				}
			}
		}
		if (SOLDATS.contains(id)) {
			mob.goalSelector.addGoal(2, new GoalGarde(mob));
			mob.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(mob, MonsterEntity.class, 10, true, false,
					cible -> cibleValable(mob, cible)));
			mob.goalSelector.addGoal(0, new GoalImmobile(mob));
		} else if (FERMIER.equals(id)) {
			mob.goalSelector.addGoal(0, new GoalFermier(mob));
		}
	}

	/** La « laisse » : avant l'IA de chaque tick, jamais pendant (sinon le but d'attaque perd sa cible en plein tick et plante). */
	@SubscribeEvent
	public static void laisse(net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent event) {
		Entity e = event.getEntity();
		if (e.world.isRemote() || !(e instanceof MobEntity) || ((MobEntity) e).getAttackTarget() == null)
			return;
		String id = id(e);
		if (SOLDATS.contains(id) || DRAGON.equals(id))
			GoalLaisse.verifier((MobEntity) e);
	}

	@SubscribeEvent
	public static void depart(net.minecraftforge.event.entity.EntityLeaveWorldEvent event) {
		if (event.getWorld().isRemote())
			return;
		Entity e = event.getEntity();
		// renvoyé ou disparu (pas un simple chunk déchargé) : le fermier lâche son sac et son totem s'éteint
		if (!e.isAlive() && FERMIER.equals(id(e)) && e instanceof LivingEntity && ((LivingEntity) e).getHealth() > 0) {
			CoffreCarrosse.vider(e);
			Totem.retirer(e);
		}
		CoffreCarrosse.oublier(e);
	}

	@SubscribeEvent
	public static void mort(LivingDeathEvent event) {
		String id = id(event.getEntity());
		if (event.getEntity().world.isRemote())
			return;
		if (FERMIER.equals(id)) {
			// le fermier a un totem : son âme y retourne et il réapparaît quelques secondes plus tard (avec son sac)
			TotemEntity t = Totem.de(event.getEntity());
			if (t != null && t.estSonFermier(event.getEntity())) {
				t.mortDuFermier(event.getEntity());
				return;
			}
		}
		if (estCarrosse(id) || FERMIER.equals(id))
			CoffreCarrosse.vider(event.getEntity());
		if (FERMIER.equals(id))
			Totem.retirer(event.getEntity());
	}

	/** Le totem du fermier : clic droit = plan du champ, accroupi + clic droit = sa réserve. */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void clicTotem(PlayerInteractEvent.EntityInteract event) {
		if (!(event.getTarget() instanceof TotemEntity))
			return;
		event.setCancellationResult(ActionResultType.SUCCESS);
		event.setCanceled(true);
		if (event.getWorld().isRemote() || event.getHand() != Hand.MAIN_HAND)
			return;
		TotemEntity t = (TotemEntity) event.getTarget();
		PlayerEntity joueur = event.getPlayer();
		if (!t.estMaitre(joueur)) {
			dire(joueur, TextFormatting.GRAY + "Ce totem ne t'obéit pas.");
			return;
		}
		if (joueur.isSneaking())
			CoffreCarrosse.ouvrir(joueur, t, "Réserve du totem (outils, tuteurs, graines)");
		else if (joueur instanceof net.minecraft.entity.player.ServerPlayerEntity)
			ChampReseau.envoyerChamp((net.minecraft.entity.player.ServerPlayerEntity) joueur, t, true);
	}

	/** Accroupi + coup sur son totem : il est détruit (le fermier perd son champ, la réserve tombe par terre). */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void coupTotem(net.minecraftforge.event.entity.player.AttackEntityEvent event) {
		if (!(event.getTarget() instanceof TotemEntity))
			return;
		event.setCanceled(true);
		PlayerEntity joueur = event.getPlayer();
		if (joueur.world.isRemote())
			return;
		TotemEntity t = (TotemEntity) event.getTarget();
		if (!t.estMaitre(joueur))
			return;
		if (joueur.isSneaking()) {
			t.detruire();
			dire(joueur, TextFormatting.YELLOW + "Totem détruit : le fermier n'a plus de champ.");
		} else
			dire(joueur, TextFormatting.GRAY + "Accroupi + coup pour détruire le totem.");
	}

	/**
	 * Première apparition d'une invocation : elle sort de terre devant son maître (et plus dans ses pieds),
	 * et elle lui est liée tout de suite (avant, si deux invocations étaient proches, la mauvaise pouvait être apprivoisée).
	 */
	private static void apparition(MobEntity mob, String id) {
		if (!(SOLDATS.contains(id) || FERMIER.equals(id) || DRAGON.equals(id)))
			return;
		PlayerEntity joueur = mob.world.getClosestPlayer(mob, 3);
		if (joueur == null || joueur.isSpectator())
			return;
		mob.getPersistentData().putUniqueId(MAITRE, joueur.getUniqueID());
		if (mob instanceof TameableEntity && !((TameableEntity) mob).isTamed()) {
			((TameableEntity) mob).setTamed(true);
			((TameableEntity) mob).setTamedBy(joueur);
		}
		if (SOLDATS.contains(id))
			limiter(mob, joueur);
		Vector3d regard = joueur.getLookVec();
		Vector3d avant = new Vector3d(regard.x, 0, regard.z);
		if (avant.lengthSquared() < 1.0E-4)
			return;
		avant = avant.normalize().scale(2.0 + mob.getWidth());
		BlockPos p = new BlockPos(joueur.getPosX() + avant.x, joueur.getPosY(), joueur.getPosZ() + avant.z);
		World w = mob.world;
		for (int dy = 1; dy >= -2; dy--) {
			BlockPos q = p.up(dy);
			if (w.getBlockState(q.down()).isSolid() && w.isAirBlock(q) && w.isAirBlock(q.up())) {
				mob.setLocationAndAngles(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, joueur.rotationYaw, 0);
				mob.rotationYawHead = joueur.rotationYaw;

				if (w instanceof ServerWorld)
					((ServerWorld) w).spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, q.getX() + 0.5, q.getY() + 0.2, q.getZ() + 0.5, 25, 0.4,
							0.1, 0.4, 0.02);
				return;
			}
		}
	}

	public static final int LIMITE = 5;

	/** Au plus 5 soldats en vie par nécromancien : une 6e invocation fait se dissiper la plus ancienne. */
	private static void limiter(MobEntity nouveau, PlayerEntity joueur) {
		java.util.List<MobEntity> siens = new java.util.ArrayList<>(nouveau.world.getEntitiesWithinAABB(MobEntity.class,
				joueur.getBoundingBox().grow(160), m -> m != nouveau && m.isAlive() && SOLDATS.contains(id(m)) && estMaitre(m, joueur)
						&& !m.getPersistentData().contains(net.mcreator.lemopemod.sort.forge.SortsNecro.TEMPORAIRE)));
		if (siens.size() < LIMITE)
			return;
		siens.sort((a, b) -> Integer.compare(b.ticksExisted, a.ticksExisted));
		MobEntity ancien = siens.get(0);
		effet(ancien);
		ancien.remove();
		dire(joueur, TextFormatting.YELLOW + "Limite de " + LIMITE + " invocations : la plus ancienne se dissipe.");
	}

	/** Un soldat en mode Défense ou Attaque choisit lui-même ses ennemis. */
	static boolean cibleValable(MobEntity soldat, LivingEntity cible) {
		int m = mode(soldat);
		if (m == PASSIF || estAmi(cible) || cible instanceof CreeperEntity)
			return false;
		if (cible instanceof TameableEntity && ((TameableEntity) cible).isTamed())
			return false;
		if (m == ESCORTE) { // seulement les monstres qui s'en prennent au maître
			LivingEntity maitre = maitre(soldat);
			return maitre != null && cible instanceof MobEntity && ((MobEntity) cible).getAttackTarget() == maitre
					&& cible.getDistanceSq(maitre) < 24 * 24;
		}
		if (m == RESTER)
			return cible.getDistanceSq(soldat) < 4 * 4;
		if (m == DEFENSE) {
			CompoundNBT d = soldat.getPersistentData();
			return cible.getDistanceSq(d.getDouble(GARDE_X), d.getDouble(GARDE_Y), d.getDouble(GARDE_Z)) < 14 * 14;
		}
		LivingEntity maitre = maitre(soldat);
		return maitre == null || cible.getDistanceSq(maitre) < RAYON_ATTAQUE * RAYON_ATTAQUE;
	}

	/** Le joueur peut-il commander cette invocation ? Il faut en être le maître : une créature sauvage n'obéit à personne. */
	public static boolean estMaitre(Entity e, PlayerEntity joueur) {
		LivingEntity m = maitre(e);
		if (m != null)
			return m == joueur;
		CompoundNBT d = e.getPersistentData();
		return d.hasUniqueId(MAITRE) && d.getUniqueId(MAITRE).equals(joueur.getUniqueID());
	}

	static LivingEntity maitre(Entity e) {
		return e instanceof TameableEntity ? ((TameableEntity) e).getOwner() : null;
	}

	// ---------- Commandes du joueur ----------
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void clicPrecis(PlayerInteractEvent.EntityInteractSpecific event) {
		Entity cible = event.getTarget();
		PlayerEntity joueur = event.getPlayer();
		String id = id(cible);
		if (id.isEmpty() || event.getHand() != Hand.MAIN_HAND)
			return;
		// Carrosse : clic à l'arrière = coffre
		if (estCarrosse(id) && !joueur.isSneaking() && estArriere(cible, event.getLocalPos())) {
			if (!event.getWorld().isRemote())
				CoffreCarrosse.ouvrir(joueur, cible);
			event.setCancellationResult(ActionResultType.SUCCESS);
			event.setCanceled(true);
			return;
		}
		// Squelette fermier : clic droit = son sac (graines, poudre d'os, récoltes)
		if (FERMIER.equals(id) && !joueur.isSneaking()) {
			event.setCancellationResult(ActionResultType.SUCCESS);
			event.setCanceled(true);
			if (!event.getWorld().isRemote()) {
				if (!estMaitre(cible, joueur))
					dire(joueur, TextFormatting.GRAY + "Ce fermier ne t'obéit pas.");
				else
					CoffreCarrosse.ouvrir(joueur, cible, "Sac du squelette fermier");
			}
			return;
		}
		// Soldats : accroupi + clic droit (avec n'importe quoi en main) = menu des ordres (seulement pour son maître)
		if (SOLDATS.contains(id) && joueur.isSneaking() && estMaitre(cible, joueur)) {
			event.setCancellationResult(ActionResultType.SUCCESS);
			event.setCanceled(true);
			if (event.getWorld().isRemote())
				net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
						() -> () -> net.mcreator.lemopemod.invocation.client.OrdresScreen.ouvrir(cible));
			return;
		}
		if (!joueur.isSneaking() || !(joueur.getHeldItemMainhand().isEmpty()
				|| joueur.getHeldItemMainhand().getItem() == net.mcreator.lemopemod.item.Batonnecromancien1Item.block))
			return;
		if (!(SOLDATS.contains(id) || FERMIER.equals(id) || DRAGON.equals(id)))
			return;
		event.setCancellationResult(ActionResultType.SUCCESS);
		event.setCanceled(true);
		if (event.getWorld().isRemote())
			return;
		if (!estMaitre(cible, joueur)) {
			dire(joueur, TextFormatting.GRAY + "Cette invocation ne t'obéit pas.");
			return;
		}
		CompoundNBT d = cible.getPersistentData();
		if (FERMIER.equals(id)) {
			BlockPos p = cible.getPosition();
			Totem.deplacer((MobEntity) cible, p);
			dire(joueur, TextFormatting.GOLD + "Squelette fermier : " + TextFormatting.WHITE + "totem et champ déplacés ici ("
					+ (GoalFermier.RAYON * 2 + 1) + "×" + (GoalFermier.RAYON * 2 + 1) + " blocs). Il récolte et replante tout seul.");
			effet(cible);
			etiquette(cible, "Champ ici");
		} else if (SOLDATS.contains(id)) {
			int m = (mode(cible) + 1) % 3;
			d.putInt(MODE, m);
			d.putDouble(GARDE_X, cible.getPosX());
			d.putDouble(GARDE_Y, cible.getPosY());
			d.putDouble(GARDE_Z, cible.getPosZ());
			((MobEntity) cible).setAttackTarget(null);
			dire(joueur, TextFormatting.GOLD + "Mode " + NOMS_SOLDAT[m] + " : " + TextFormatting.WHITE + AIDE_SOLDAT[m]);
			etiquette(cible, NOMS_SOLDAT[m]);
			effet(cible);
		} else {
			int m = (mode(cible) + 1) % 4;
			d.putInt(MODE, m);
			((MobEntity) cible).setAttackTarget(null);
			etiquette(cible, NOMS_DRAGON[m]);
			dire(joueur, TextFormatting.GOLD + "Dragon : " + NOMS_DRAGON[m] + TextFormatting.WHITE + " (" + AIDE_DRAGON[m] + ")");
			effet(cible);
		}
	}

	/** Un ordre choisi dans le menu (côté serveur, après vérification). 0..4 = mode, RAPPEL = viens ici, RENVOYER = disparaît. */
	public static final int RAPPEL = 20, RENVOYER = 21;

	public static void ordonner(PlayerEntity joueur, Entity cible, int m) {
		if (!SOLDATS.contains(id(cible)) || !(cible instanceof MobEntity) || !estMaitre(cible, joueur) || joueur.getDistanceSq(cible) > 160 * 160)
			return;
		MobEntity mob = (MobEntity) cible;
		if (m == RAPPEL) {
			mob.getNavigator().clearPath();
			mob.setAttackTarget(null);
			mob.setLocationAndAngles(joueur.getPosX(), joueur.getPosY(), joueur.getPosZ(), mob.rotationYaw, 0);
			dire(joueur, TextFormatting.GOLD + "Il te rejoint.");
			effet(cible);
			return;
		}
		if (m == RENVOYER) {
			effet(cible);
			dire(joueur, TextFormatting.GOLD + "Invocation renvoyée.");
			cible.remove();
			return;
		}
		if (m < 0 || m >= NOMS_SOLDAT.length)
			return;
		CompoundNBT d = cible.getPersistentData();
		d.putInt(MODE, m);
		d.putDouble(GARDE_X, cible.getPosX());
		d.putDouble(GARDE_Y, cible.getPosY());
		d.putDouble(GARDE_Z, cible.getPosZ());
		mob.setAttackTarget(null);
		mob.getNavigator().clearPath();
		dire(joueur, TextFormatting.GOLD + NOMS_SOLDAT[m] + " : " + TextFormatting.WHITE + AIDE_SOLDAT[m]);
		etiquette(cible, NOMS_SOLDAT[m]);
		effet(cible);
	}

	/** Le point cliqué est-il derrière la créature ? (localPos est relatif à sa position) */
	static boolean estArriere(Entity e, Vector3d local) {
		double yaw = Math.toRadians(e.rotationYaw);
		double avantX = -Math.sin(yaw), avantZ = Math.cos(yaw);
		double avance = local.x * avantX + local.z * avantZ;
		return avance < -e.getWidth() * 0.15;
	}

	/** Affiche le mode au-dessus de la tête : nom de la créature + mode, visible de près. */
	static void etiquette(Entity e, String mode) {
		e.setCustomName(new StringTextComponent(e.getType().getName().getString()).appendString(" ")
				.append(new StringTextComponent("[" + mode + "]").mergeStyle(TextFormatting.GOLD)));
		e.setCustomNameVisible(true);
	}

	public static void dire(PlayerEntity joueur, String texte) {
		joueur.sendStatusMessage(new StringTextComponent(texte), true);
	}

	static void effet(Entity e) {
		World w = e.world;
		w.playSound(null, e.getPosition(), SoundEvents.ENTITY_SKELETON_AMBIENT, SoundCategory.NEUTRAL, 1f, 0.7f);
		if (w instanceof ServerWorld)
			((ServerWorld) w).spawnParticle(ParticleTypes.SOUL, e.getPosX(), e.getPosY() + e.getHeight() * 0.8, e.getPosZ(), 12, 0.3, 0.3, 0.3,
					0.02);
	}
}
