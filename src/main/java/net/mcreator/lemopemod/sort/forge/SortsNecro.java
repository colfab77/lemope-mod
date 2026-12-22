package net.mcreator.lemopemod.sort.forge;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.horse.HorseEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.sort.RoueSorts;
import net.mcreator.lemopemod.procedures.MananecromancienProcedure;
import net.mcreator.lemopemod.procedures.LivresorttransmutationdistanceLorsqueLeProjectileToucheUnBlocProcedure;
import net.mcreator.lemopemod.outils.Differe;
import net.mcreator.lemopemod.magie.Ctx;
import net.mcreator.lemopemod.item.Batonnecromancien1Item;
import net.mcreator.lemopemod.invocation.Invocations;
import net.mcreator.lemopemod.entity.Minisquelettephase3Entity;
import net.mcreator.lemopemod.entity.Minisquelettephase2Entity;
import net.mcreator.lemopemod.LemopeBossIA;

import javax.annotation.Nullable;

import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.Iterator;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Le moteur des sorts de nécromancie : il lit une {@link Recette} (forme, effets, rites) et la joue.
 * Les sorts forgés et les 6 anciens livres de combat (malédiction, emprisonnement, armée d'os, drain de vie,
 * zone de dégâts, transmutation) passent tous par ici.
 */
@Mod.EventBusSubscriber
public final class SortsNecro {
	private SortsNecro() {
	}

	/** Le squelette levé par un sort : l'heure du monde où il retombe en poussière. */
	public static final String TEMPORAIRE = "lemope_temporaire";
	private static final String RELEVE_PAR = "lemope_releve_par", RELEVE_FIN = "lemope_releve_fin";
	private static final int SERVITEURS_MAX = 4;

	/** Un ancien livre : sa formule, avec son prix d'origine. */
	private static final class Ancien {
		final Recette recette;
		final int mana;

		Ancien(int mana, String nom, GlypheNecro... g) {
			this.mana = mana;
			this.recette = new Recette(Recette.masque(g), nom);
		}
	}

	private static final Map<Integer, Ancien> ANCIENS = new HashMap<>();
	static {
		ANCIENS.put(10, new Ancien(100, "Malédiction", GlypheNecro.CERCLE, GlypheNecro.MALEDICTION, GlypheNecro.DUREE));
		ANCIENS.put(11, new Ancien(100, "Emprisonnement", GlypheNecro.ORBE, GlypheNecro.CHAINES, GlypheNecro.DUREE));
		ANCIENS.put(12, new Ancien(150, "Armée d'os", GlypheNecro.CERCLE, GlypheNecro.RELEVE, GlypheNecro.PUISSANCE));
		ANCIENS.put(13, new Ancien(100, "Drain de vie", GlypheNecro.ORBE, GlypheNecro.SANG, GlypheNecro.PUISSANCE));
		ANCIENS.put(14, new Ancien(150, "Zone de dégâts", GlypheNecro.CERCLE, GlypheNecro.OS, GlypheNecro.ETENDUE));
		ANCIENS.put(17, new Ancien(300, "Transmutation", GlypheNecro.ORBE, GlypheNecro.TRANSMUTATION));
	}

	/** La formule d'un ancien livre de combat, ou null. */
	@Nullable
	public static Recette ancien(int id) {
		Ancien a = ANCIENS.get(id);
		return a == null ? null : a.recette;
	}

	// ================================================================ lancer

	/**
	 * Clic droit du bâton. Renvoie true si le sort actif passe par ce moteur (forgé, ou un des 6 livres de combat) ;
	 * sinon le bâton continue avec les invocations.
	 */
	public static boolean depuisBaton(World w, PlayerEntity p) {
		int id = (int) net.mcreator.lemopemod.Lemopemodv2ModVariables.pv(p).spawn_necomancien2;
		Ancien a = ANCIENS.get(id);
		boolean forge = id >= RoueSorts.FORGE;
		// accroupi, le livre de transmutation change le bloc visé : c'est l'ancienne procédure qui s'en charge
		if (!forge && (a == null || id == 17 && p.isSneaking()))
			return false;
		if (w.isRemote || !(p instanceof ServerPlayerEntity))
			return true;
		Recette r = forge ? RoueSorts.forge(p, id - RoueSorts.FORGE) : a.recette;
		if (r == null) {
			dire(p, TextFormatting.GRAY + "Cet emplacement est vide : lie un livre à l'autel.");
			return true;
		}
		lancer((ServerPlayerEntity) p, r, forge ? Recette.mana(r.glyphes) : a.mana);
		return true;
	}

	/** Lance le sort si le joueur a assez de mana et si le sort trouve où agir. */
	public static boolean lancer(ServerPlayerEntity p, Recette r, int mana) {
		boolean creatif = p.abilities.isCreativeMode;
		double reserve = p.getPersistentData().getDouble("mana_necromancien");
		if (!creatif && reserve < mana) {
			dire(p, mana > MananecromancienProcedure.max(p)
					? TextFormatting.RED + "Ce sort demande " + mana + " mana : il te faut une armure de nécromancien ou l'amulette."
					: TextFormatting.RED + "Pas assez de mana (" + (int) reserve + "/" + mana + ").");
			return false;
		}
		if (!executer(p, r))
			return false;
		if (!creatif)
			MananecromancienProcedure.ajouter(p, -mana);
		p.getCooldownTracker().setCooldown(Batonnecromancien1Item.block, Recette.recharge(r.glyphes));
		if (r.a(GlypheNecro.ECHO))
			Differe.plusTard(p.getServerWorld(), 12, () -> {
				if (p.isAlive() && !p.hasDisconnected())
					executer(p, r);
			});
		return true;
	}

	private static boolean executer(ServerPlayerEntity p, Recette r) {
		ServerWorld w = p.getServerWorld();
		Vector3d oeil = p.getEyePosition(1F), regard = p.getLookVec();
		switch (r.forme()) {
			case TOUCHER : {
				double portee = r.a(GlypheNecro.ETENDUE) ? 6 : 4;
				List<LivingEntity> cibles = ennemis(p, oeil, portee + 1);
				cibles.removeIf(x -> {
					Vector3d d = x.getPositionVec().add(0, x.getHeight() / 2, 0).subtract(oeil);
					return d.length() > 1.5 + x.getWidth() / 2 && d.normalize().dotProduct(regard) < 0.55 || !p.canEntityBeSeen(x);
				});
				if (cibles.isEmpty()) {
					dire(p, TextFormatting.GRAY + "Personne à portée de main.");
					return false;
				}
				Vector3d devant = p.getPositionVec().add(new Vector3d(regard.x, 0, regard.z).normalize().scale(portee * 0.45));
				SortNecroEntity.poser(p, r, SortNecroEntity.ECLAT, devant.add(0, 0.08, 0), (float) portee * 0.6F, 14, null, Vector3d.ZERO);
				son(w, p.getPositionVec(), SoundEvents.ENTITY_EVOKER_CAST_SPELL, 0.8F, 0.7F);
				for (LivingEntity x : cibles)
					frapper(p, r, x, 1.4F);
				return true;
			}
			case CERCLE : {
				Vector3d sol = solVise(p, 24);
				if (sol == null) {
					dire(p, TextFormatting.GRAY + "Vise le sol, à moins de 24 blocs.");
					return false;
				}
				SortNecroEntity.poser(p, r, SortNecroEntity.CERCLE, sol, r.a(GlypheNecro.ETENDUE) ? 5F : 3.2F, r.a(GlypheNecro.DUREE) ? 170 : 100, null,
						Vector3d.ZERO);
				son(w, sol, SoundEvents.ENTITY_EVOKER_PREPARE_ATTACK, 1F, 0.6F);
				return true;
			}
			case SOI :
				soi(p, r);
				return true;
			default : {
				int cote = r.a(GlypheNecro.FOURCHE) ? 1 : 0;
				for (int i = -cote; i <= cote; i++) {
					double a = Math.toRadians(i * 14), c = Math.cos(a), s = Math.sin(a);
					Vector3d d = new Vector3d(regard.x * c - regard.z * s, regard.y, regard.x * s + regard.z * c);
					SortNecroEntity.poser(p, r, SortNecroEntity.ORBE, oeil.add(d.scale(0.8)).add(0, -0.25, 0), 0.45F, 50, null, d.scale(1.15));
				}
				son(w, oeil, SoundEvents.ENTITY_WITHER_SHOOT, 0.35F, 1.5F);
				return true;
			}
		}
	}

	/** Le sol à l'endroit visé (on redescend si on vise un mur ou le vide). */
	@Nullable
	private static Vector3d solVise(ServerPlayerEntity p, double portee) {
		Vector3d a = p.getEyePosition(1F), regard = p.getLookVec();
		BlockRayTraceResult r = tracer(p.world, a, a.add(regard.scale(portee)), p);
		Vector3d v = r.getHitVec();
		if (r.getType() == RayTraceResult.Type.BLOCK && r.getFace() == net.minecraft.util.Direction.UP)
			return v.add(0, 0.02, 0);
		v = v.subtract(regard.scale(0.3));
		BlockRayTraceResult bas = tracer(p.world, v, v.add(0, -10, 0), p);
		return bas.getType() == RayTraceResult.Type.BLOCK ? bas.getHitVec().add(0, 0.02, 0) : null;
	}

	private static BlockRayTraceResult tracer(World w, Vector3d a, Vector3d b, Entity e) {
		return w.rayTraceBlocks(new RayTraceContext(a, b, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, e));
	}

	// ================================================================ les formes, à chaque tick

	static void tick(SortNecroEntity e, Vector3d avant) {
		if (e.forme() == SortNecroEntity.ORBE)
			orbe(e, avant);
		else if (e.forme() == SortNecroEntity.CERCLE)
			cercle(e);
		else if (e.forme() == SortNecroEntity.AURA)
			aura(e);
		else if (e.forme() == SortNecroEntity.CHAINES)
			chaines(e);
	}

	private static void orbe(SortNecroEntity e, Vector3d avant) {
		Vector3d ici = e.getPositionVec();
		BlockRayTraceResult mur = tracer(e.world, avant, ici, e);
		boolean touche = mur.getType() == RayTraceResult.Type.BLOCK;
		Vector3d bout = touche ? mur.getHitVec() : ici;
		boolean transmute = e.recette.a(GlypheNecro.TRANSMUTATION);
		LivingEntity cible = null;
		double loin = Double.MAX_VALUE;
		for (LivingEntity x : e.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(avant, bout).grow(1.2),
				x -> Ctx.ennemi(e.lanceur, x) || transmute && transmutable(x))) {
			AxisAlignedBB boite = x.getBoundingBox().grow(0.35);
			if (!boite.contains(avant) && !boite.rayTrace(avant, bout).isPresent())
				continue;
			double d = x.getDistanceSq(avant);
			if (d < loin) {
				loin = d;
				cible = x;
			}
		}
		if (cible == null && !touche)
			return;
		Vector3d v = cible != null ? cible.getPositionVec().add(0, cible.getHeight() / 2, 0) : bout;
		float rayon = e.recette.a(GlypheNecro.ETENDUE) ? 4F : 2F;
		SortNecroEntity.poser(e.lanceur, e.recette, SortNecroEntity.ECLAT, v, rayon, 14, null, Vector3d.ZERO);
		son((ServerWorld) e.world, v, SoundEvents.PARTICLE_SOUL_ESCAPE, 1.5F, 0.8F);
		if (transmute) {
			if (cible != null)
				transmuter(e.lanceur, cible);
		} else {
			if (cible != null)
				frapper(e.lanceur, e.recette, cible, 1F);
			for (LivingEntity x : ennemis(e.lanceur, v, rayon))
				if (x != cible)
					frapper(e.lanceur, e.recette, x, 0.7F);
		}
		e.remove();
	}

	private static void cercle(SortNecroEntity e) {
		int t = e.ticksExisted;
		Recette r = e.recette;
		if (r.a(GlypheNecro.RELEVE) && t >= 15 && t <= 15 + 12 * (r.a(GlypheNecro.PUISSANCE) ? 2 : 1) && (t - 15) % 12 == 0) {
			double a = e.world.rand.nextDouble() * Math.PI * 2;
			lever(e.lanceur, e.getPositionVec().add(Math.cos(a) * e.taille() * 0.5, 0, Math.sin(a) * e.taille() * 0.5), r);
		}
		if (t % 20 != 10)
			return;
		if (r.a(GlypheNecro.OS)) {
			SortNecroEntity.poser(e.lanceur, r, SortNecroEntity.PICS, e.getPositionVec(), e.taille() * 0.85F, 18, null, Vector3d.ZERO);
			son((ServerWorld) e.world, e.getPositionVec(), SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, 0.7F, 0.7F);
		}
		// un cylindre : le rayon au sol, et la hauteur d'une grande créature
		for (LivingEntity x : ennemis(e.lanceur, e.getPositionVec(), e.taille() + 2)) {
			double dx = x.getPosX() - e.getPosX(), dz = x.getPosZ() - e.getPosZ(), rayon = e.taille() + x.getWidth() / 2;
			if (dx * dx + dz * dz <= rayon * rayon && Math.abs(x.getPosY() - e.getPosY()) < 3)
				effets(e.lanceur, r, x, 0.5F, true, e.touches.add(x.getEntityId()));
		}
	}

	private static void aura(SortNecroEntity e) {
		if (!e.recette.a(GlypheNecro.MALEDICTION) || e.ticksExisted % 20 != 5)
			return;
		boolean fort = e.recette.a(GlypheNecro.PUISSANCE);
		for (LivingEntity x : ennemis(e.lanceur, e.getPositionVec(), e.recette.a(GlypheNecro.ETENDUE) ? 7 : 4.5)) {
			x.addPotionEffect(new EffectInstance(Effects.WITHER, 60, fort ? 1 : 0));
			x.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 60, 0));
		}
	}

	/** Tant que les chaînes tiennent, la cible ne bouge plus (un boss est seulement ralenti). */
	private static void chaines(SortNecroEntity e) {
		Entity s = e.suivi();
		if (s instanceof LivingEntity && !boss((LivingEntity) s))
			s.setMotion(0, Math.min(0, s.getMotion().y), 0);
	}

	// ================================================================ les effets

	private static void frapper(ServerPlayerEntity p, Recette r, LivingEntity x, float force) {
		effets(p, r, x, force, false, true);
	}

	/**
	 * Tous les effets du sort sur une cible.
	 *
	 * @param cercle  dans un cercle : les pics sont déjà dessinés partout, et les squelettes sortent du cercle
	 * @param premier premier passage sur cette cible (les chaînes ne se posent qu'une fois par cercle)
	 */
	private static void effets(ServerPlayerEntity p, Recette r, LivingEntity x, float force, boolean cercle, boolean premier) {
		boolean fort = r.a(GlypheNecro.PUISSANCE);
		float f = force * (fort ? 1.6F : 1F), duree = r.a(GlypheNecro.DUREE) ? 1.75F : 1F;
		Vector3d v = x.getPositionVec();
		if (r.a(GlypheNecro.RELEVE) && !cercle) {
			// la marque d'abord : si un autre effet tue la cible, elle se relève quand même
			CompoundNBT d = x.getPersistentData();
			d.putUniqueId(RELEVE_PAR, p.getUniqueID());
			d.putLong(RELEVE_FIN, x.world.getGameTime() + 200);
			d.putInt("lemope_releve_glyphes", r.glyphes);
			Ctx.blesser(p, x, 5 * f);
		}
		if (r.a(GlypheNecro.CHAINES) && premier) {
			boolean boss = boss(x);
			int t = (int) ((boss ? 30 : 80) * duree);
			x.addPotionEffect(new EffectInstance(Effects.SLOWNESS, t, boss ? 1 : 6, false, false));
			SortNecroEntity.poser(p, r, SortNecroEntity.CHAINES, v, Math.max(0.6F, x.getWidth()), t, x, Vector3d.ZERO);
			son((ServerWorld) x.world, v, SoundEvents.BLOCK_CHAIN_PLACE, 1.5F, 0.6F);
			Ctx.blesser(p, x, 2 * f);
		}
		if (r.a(GlypheNecro.AME)) {
			x.addPotionEffect(new EffectInstance(Effects.SLOWNESS, (int) (100 * duree), 0));
			if (x instanceof MobEntity && !boss(x) && !r.a(GlypheNecro.CHAINES))
				PEURS.add(new Peur((MobEntity) x, p, x.world.getGameTime() + (int) (80 * duree)));
			Ctx.blesser(p, x, 3 * f);
		}
		if (r.a(GlypheNecro.MALEDICTION)) {
			x.addPotionEffect(new EffectInstance(Effects.WITHER, (int) (120 * duree), fort ? 1 : 0));
			x.addPotionEffect(new EffectInstance(Effects.WEAKNESS, (int) (160 * duree), fort ? 1 : 0));
			Ctx.blesser(p, x, 2 * f);
		}
		if (r.a(GlypheNecro.SANG)) {
			float avant = x.getHealth();
			Ctx.blesser(p, x, 6 * f);
			float vole = avant - Math.max(0, x.getHealth());
			if (vole > 0) {
				p.heal(vole * 0.5F);
				SortNecroEntity.poser(p, r, SortNecroEntity.RUBAN, v.add(0, x.getHeight() * 0.6, 0), 0.22F, 18, p, Vector3d.ZERO);
			}
		}
		if (r.a(GlypheNecro.OS)) {
			if (!cercle) {
				SortNecroEntity.poser(p, r, SortNecroEntity.PICS, v, 0.5F + x.getWidth() / 2, 20, null, Vector3d.ZERO);
				son((ServerWorld) x.world, v, SoundEvents.BLOCK_BONE_BLOCK_BREAK, 1.2F, 0.7F);
			}
			Ctx.blesser(p, x, 9 * f);
			if (!boss(x) && x.isAlive() && !r.a(GlypheNecro.CHAINES)) {
				x.setMotion(x.getMotion().add(0, 0.28, 0));
				x.velocityChanged = true;
			}
		}
	}

	/** La forme « Soi ». */
	private static void soi(ServerPlayerEntity p, Recette r) {
		ServerWorld w = p.getServerWorld();
		boolean fort = r.a(GlypheNecro.PUISSANCE), large = r.a(GlypheNecro.ETENDUE);
		int duree = r.a(GlypheNecro.DUREE) ? 350 : 200;
		Vector3d v = p.getPositionVec();
		if (r.a(GlypheNecro.OS)) {
			p.addPotionEffect(new EffectInstance(Effects.RESISTANCE, duree, fort ? 1 : 0, false, false));
			p.addPotionEffect(new EffectInstance(Effects.ABSORPTION, duree, fort ? 2 : 1, false, false));
		}
		if (r.a(GlypheNecro.SANG)) {
			p.heal(fort ? 10 : 6);
			p.addPotionEffect(new EffectInstance(Effects.REGENERATION, duree / 2, 0, false, false));
		}
		if (r.a(GlypheNecro.AME)) {
			p.addPotionEffect(new EffectInstance(Effects.INVISIBILITY, duree, 0, false, false));
			p.addPotionEffect(new EffectInstance(Effects.SPEED, duree, fort ? 2 : 1, false, false));
			for (MobEntity m : w.getEntitiesWithinAABB(MobEntity.class, p.getBoundingBox().grow(large ? 24 : 16),
					m -> m.getAttackTarget() == p && !boss(m)))
				m.setAttackTarget(null);
		}
		if (r.a(GlypheNecro.CHAINES)) {
			for (LivingEntity x : ennemis(p, v, large ? 12 : 8)) {
				if (!boss(x)) {
					// ramené à deux pas du lanceur, là où il y a de la place
					Vector3d d = x.getPositionVec().subtract(v);
					double l = Math.sqrt(d.x * d.x + d.z * d.z);
					if (l > 2.5) {
						Vector3d but = v.add(d.x / l * 2.2, 0.1, d.z / l * 2.2);
						if (w.hasNoCollisions(x, x.getBoundingBox().offset(but.subtract(x.getPositionVec()))))
							x.setPositionAndUpdate(but.x, but.y, but.z);
					}
				}
				effets(p, new Recette(Recette.masque(GlypheNecro.SOI, GlypheNecro.CHAINES) | r.glyphes & (GlypheNecro.PUISSANCE.bit() | GlypheNecro.DUREE.bit()),
						"-"), x, 1F, false, true);
			}
		}
		if (r.a(GlypheNecro.RELEVE))
			for (int i = 0; i < (fort ? 2 : 1); i++) {
				double a = Math.toRadians(p.rotationYaw + 90 + (i == 0 ? 40 : -40));
				lever(p, v.add(Math.cos(a) * 1.8, 0, Math.sin(a) * 1.8), r);
			}
		// une seule aura à la fois : la nouvelle remplace l'ancienne
		for (SortNecroEntity e : w.getEntitiesWithinAABB(SortNecroEntity.class, p.getBoundingBox().grow(3),
				e -> e.forme() == SortNecroEntity.AURA && e.lanceur == p))
			e.remove();
		SortNecroEntity.poser(p, r, SortNecroEntity.AURA, v, large ? 1.8F : 1.3F, duree, p, Vector3d.ZERO);
		SortNecroEntity.poser(p, r, SortNecroEntity.ECLAT, v.add(0, 0.08, 0), 2.5F, 14, null, Vector3d.ZERO);
		son(w, v, SoundEvents.ENTITY_EVOKER_CAST_SPELL, 1F, 0.6F);
	}

	// ================================================================ transmutation (ancien livre)

	private static boolean transmutable(LivingEntity x) {
		if (x instanceof TameableEntity && ((TameableEntity) x).isTamed() || x instanceof HorseEntity && ((HorseEntity) x).isTame())
			return false;
		return x.isAlive() && (x instanceof HorseEntity || x instanceof VillagerEntity || x instanceof WolfEntity);
	}

	private static void transmuter(ServerPlayerEntity p, LivingEntity x) {
		if (!transmutable(x)) {
			Ctx.blesser(p, x, 8);
			return;
		}
		Map<String, Object> d = new HashMap<>();
		d.put("world", x.world);
		d.put("x", x.getPosX());
		d.put("y", x.getPosY());
		d.put("z", x.getPosZ());
		d.put("entity", x);
		LivresorttransmutationdistanceLorsqueLeProjectileToucheUnBlocProcedure.executeProcedure(d);
	}

	// ================================================================ la relève : squelettes temporaires

	private static void lever(ServerPlayerEntity p, Vector3d v, Recette r) {
		ServerWorld w = p.getServerWorld();
		Entity e = (r.a(GlypheNecro.PUISSANCE) ? Minisquelettephase3Entity.entity : Minisquelettephase2Entity.entity).create(w);
		if (!(e instanceof TameableEntity))
			return;
		TameableEntity m = (TameableEntity) e;
		List<TameableEntity> siens = new ArrayList<>(w.getEntitiesWithinAABB(TameableEntity.class, p.getBoundingBox().grow(96),
				x -> x.isAlive() && x.getPersistentData().contains(TEMPORAIRE) && Invocations.estMaitre(x, p)));
		siens.sort((a, b) -> Integer.compare(b.ticksExisted, a.ticksExisted));
		for (int i = 0; i <= siens.size() - SERVITEURS_MAX; i++)
			poussiere(siens.get(i));
		m.setLocationAndAngles(v.x, v.y, v.z, p.rotationYaw, 0);
		m.setTamed(true);
		m.setTamedBy(p);
		CompoundNBT d = m.getPersistentData();
		// déjà lié et déjà placé : pas la mise en place des invocations durables (ni leur limite de 5)
		d.putBoolean(Invocations.IA_POSEE, true);
		d.putUniqueId(Invocations.MAITRE, p.getUniqueID());
		d.putInt(Invocations.MODE, Invocations.ATTAQUE);
		d.putLong(TEMPORAIRE, w.getGameTime() + (r.a(GlypheNecro.DUREE) ? 1000 : 600));
		w.addEntity(m);
		SortNecroEntity.poser(p, r, SortNecroEntity.ECLAT, v.add(0, 0.06, 0), 1.1F, 16, null, Vector3d.ZERO);
		w.spawnParticle(ParticleTypes.SOUL, v.x, v.y + 0.3, v.z, 6, 0.25, 0.3, 0.25, 0.02);
		son(w, v, SoundEvents.ENTITY_SKELETON_AMBIENT, 1F, 0.6F);
	}

	private static void poussiere(Entity m) {
		if (m.world instanceof ServerWorld)
			((ServerWorld) m.world).spawnParticle(ParticleTypes.LARGE_SMOKE, m.getPosX(), m.getPosY() + 0.5, m.getPosZ(), 8, 0.2, 0.4, 0.2, 0.01);
		m.remove();
	}

	@SubscribeEvent
	public static void vieDuServiteur(LivingEvent.LivingUpdateEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || e.ticksExisted % 20 != 0 || !(e instanceof TameableEntity))
			return;
		CompoundNBT d = e.getPersistentData();
		if (d.contains(TEMPORAIRE) && e.world.getGameTime() >= d.getLong(TEMPORAIRE))
			poussiere(e);
	}

	/** Un serviteur levé par un sort ne laisse rien derrière lui (pas d'usine à os). */
	@SubscribeEvent
	public static void butinDuServiteur(LivingDropsEvent event) {
		if (event.getEntityLiving().getPersistentData().contains(TEMPORAIRE))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void mortMarquee(LivingDeathEvent event) {
		LivingEntity x = event.getEntityLiving();
		if (!(x.world instanceof ServerWorld))
			return;
		CompoundNBT d = x.getPersistentData();
		if (!d.hasUniqueId(RELEVE_PAR) || x.world.getGameTime() > d.getLong(RELEVE_FIN))
			return;
		UUID id = d.getUniqueId(RELEVE_PAR);
		int glyphes = d.getInt("lemope_releve_glyphes");
		d.remove(RELEVE_FIN);
		Vector3d v = x.getPositionVec();
		// au tick suivant : on n'ajoute pas de créature pendant la mort d'une autre
		Differe.plusTard((ServerWorld) x.world, 10, () -> {
			PlayerEntity p = x.world.getPlayerByUuid(id);
			if (p instanceof ServerPlayerEntity && p.isAlive())
				lever((ServerPlayerEntity) p, v, new Recette(glyphes, "-"));
		});
	}

	// ================================================================ la peur

	private static final class Peur {
		final MobEntity mob;
		final PlayerEntity de;
		final long fin;

		Peur(MobEntity mob, PlayerEntity de, long fin) {
			this.mob = mob;
			this.de = de;
			this.fin = fin;
		}
	}

	private static final List<Peur> PEURS = new ArrayList<>();

	/** Entre deux ticks des créatures (jamais pendant leur IA) : les apeurés oublient leur cible et s'éloignent. */
	@SubscribeEvent
	public static void fuite(TickEvent.WorldTickEvent event) {
		if (event.phase != TickEvent.Phase.END || PEURS.isEmpty() || !(event.world instanceof ServerWorld) || event.world.getGameTime() % 5 != 0)
			return;
		Iterator<Peur> it = PEURS.iterator();
		while (it.hasNext()) {
			Peur q = it.next();
			if (q.mob.world != event.world)
				continue;
			if (!q.mob.isAlive() || event.world.getGameTime() >= q.fin) {
				it.remove();
				continue;
			}
			q.mob.setAttackTarget(null);
			Vector3d d = q.mob.getPositionVec().subtract(q.de.getPositionVec());
			d = new Vector3d(d.x, 0, d.z);
			if (d.lengthSquared() < 1e-3)
				d = new Vector3d(1, 0, 0);
			Vector3d but = q.mob.getPositionVec().add(d.normalize().scale(8));
			q.mob.getNavigator().tryMoveToXYZ(but.x, but.y, but.z, 1.5);
		}
	}

	@SubscribeEvent
	public static void decharge(WorldEvent.Unload event) {
		PEURS.removeIf(q -> q.mob.world == event.getWorld());
	}

	// ================================================================ petits outils

	private static boolean boss(LivingEntity x) {
		return !x.isNonBoss() || LemopeBossIA.estBoss(x);
	}

	private static List<LivingEntity> ennemis(ServerPlayerEntity p, Vector3d c, double r) {
		return p.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(c, c).grow(r),
				x -> Ctx.ennemi(p, x) && x.getBoundingBox().getCenter().squareDistanceTo(c) <= (r + x.getWidth() / 2) * (r + x.getWidth() / 2));
	}

	private static void son(ServerWorld w, Vector3d v, SoundEvent s, float volume, float ton) {
		w.playSound(null, v.x, v.y, v.z, s, SoundCategory.PLAYERS, volume, ton);
	}

	private static void dire(PlayerEntity p, String texte) {
		p.sendStatusMessage(new StringTextComponent(texte), true);
	}
}
