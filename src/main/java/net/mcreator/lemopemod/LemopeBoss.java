package net.mcreator.lemopemod;

import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.mcreator.lemopemod.equilibre.Puissance;
import java.util.UUID;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.play.server.STitlePacket;
import net.minecraft.network.play.server.SStopSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.exsangue.SeigneurEntity;
import net.mcreator.lemopemod.bestiaire.BeteBossEntity;

import java.util.Map;
import java.util.List;
import java.util.HashMap;

/**
 * Mise en scene des boss : entree avec titre et eclair, deuxieme phase a mi-vie, mort spectaculaire.
 */
@Mod.EventBusSubscriber
public class LemopeBoss {
	private static final String TAG_INTRO = "lemope_boss_intro";
	private static final String TAG_PHASE2 = "lemope_boss_phase2";

	private static class Boss {
		final String titre;
		final String histoire;
		final String serviteur; // null = pas de serviteurs
		final String son;
		String musique;

		Boss(String titre, String histoire, String serviteur, String son) {
			this.titre = titre;
			this.histoire = histoire;
			this.serviteur = serviteur;
			this.son = son;
		}
	}

	private static final Map<String, Boss> BOSS = new HashMap<>();
	static {
		BOSS.put("magesqueletique", new Boss("Le Mage Squelettique", "Gardien des premiers grimoires de la mort",
				"lemopemodv2:minisqueletteagressif", "entity.evoker.prepare_summon"));
		BOSS.put("chevalierboss", new Boss("Le Chevalier Maudit", "Son serment l'enchaîne encore à ce monde",
				null, "entity.wither_skeleton.ambient")); // il releve lui-meme ses chevaliers (CombatMaudit)
		BOSS.put("geantsquelette", new Boss("Le Géant d'Os", "Le sol tremble sous les pas des anciens",
				"lemopemodv2:squeletteavecepee", "entity.ravager.roar"));
		BOSS.put("trexsquelettique", new Boss("Le T-Rex Squelettique", "Un prédateur que même la mort n'a pas arrêté",
				null, "entity.ravager.roar")); // les raptors sont appeles par LemopeTrexIA
		BOSS.put("dragonsquelette", new Boss("Le Dragon Squelette", "Ses ailes d'os ont obscurci le ciel d'Arcanum Mortem",
				null, "entity.ender_dragon.growl")); // plus de petits dragons appeles en renfort
		BOSS.put("reinedessquelettes", new Boss("La Reine des Squelettes", "Elle règne sur les morts au nom de l'Empereur",
				"lemopemodv2:squeletteavecepeealpha", "entity.evoker.prepare_summon"));
		BOSS.put("empereurdessquelettes", new Boss("L'Empereur des Squelettes", "Le maître d'Arcanum Mortem s'éveille",
				"lemopemodv2:squeletteavecepeealpha", "entity.wither.spawn"));
		BOSS.put("grandyeti", new Boss("Le Grand Yéti", "Le blizzard se lève avec lui", null, "entity.polar_bear.warning"));
		BOSS.put("papillongeantboss", new Boss("Le Papillon Géant", "La reine des ailes protège son nid", null, "entity.phantom.swoop"));
		BOSS.put("fenrir", new Boss("Fenrir", "Le loup enchaîné a brisé ses fers", null, "entity.wolf.howl"));
		BOSS.put("taureau_celeste", new Boss("Le Taureau Céleste", "L'orage marche dans son ombre", null, "entity.ravager.roar"));
		BOSS.put("golem_ancien", new Boss("Le Golem Ancien", "La montagne ouvre les yeux", null, "entity.ravager.roar"));
		BOSS.put("matriarche", new Boss("La Matriarche", "Mère de tout ce qui rampe et tisse", null, "entity.spider.ambient"));
		BOSS.put("exsangue_premier_ne", new Boss("Le Premier-Né", "Un pieu dans le cœur, et il marche encore", null, "entity.wither.ambient"));
		BOSS.put("hydre_du_marais", new Boss("L'Hydre du Marais", "Ses blessures se referment : seul le feu l'en empêche", null, "entity.ender_dragon.growl"));
		BOSS.put("kraken", new Boss("Le Kraken", "La fosse ouvre les yeux", null, "entity.elder_guardian.curse"));
		BOSS.put("egypte_hierophante", new Boss("Le Hiérophante des Âmes", "Les morts du désert répondent à sa voix", null, "entity.evoker.prepare_summon"));
		BOSS.put("sphinx_scorpion", new Boss("Le Sphinx-scorpion", "La statue s'éveille et le sable tremble", null, "entity.ender_dragon.growl"));
		BOSS.put("gobelin_roi", new Boss("Le Roi des gobelins", "Sa couronne est faite des épées de ceux qui l'ont défié", null, "entity.ravager.roar")); // il siffle lui-meme ses larbins
		BOSS.put("champignon_chef", new Boss("Le Maréchal des Moisissures", "Tout ce qui pousse finit par pourrir à ses pieds", null, "entity.hoglin.angry")); // il sonne lui-meme le rassemblement
		// Musiques : seuls les anciens boss en ont une. Les autres attendent la leur (ne pas recycler celles-ci).
		BOSS.get("magesqueletique").musique = null; // mini-boss commun : pas de musique
		BOSS.get("chevalierboss").musique = "music.nether.crimson_forest";
		BOSS.get("geantsquelette").musique = "lemopemodv2:boss_bete";
		BOSS.get("trexsquelettique").musique = "lemopemodv2:boss_bete";
		BOSS.get("dragonsquelette").musique = "lemopemodv2:boss_bete";
		BOSS.get("reinedessquelettes").musique = "lemopemodv2:boss_reine";
		BOSS.get("empereurdessquelettes").musique = "lemopemodv2:boss_empereur";
		BOSS.get("grandyeti").musique = "lemopemodv2:boss_yeti";
		BOSS.put("seigneur_maitre", new Boss("Le Maître", "Il régnait déjà avant Arkhangrad", null, "entity.wither.ambient"));
		BOSS.get("papillongeantboss").musique = "lemopemodv2:boss_papillon";
	}

	private static Boss boss(Entity e) {
		ResourceLocation id = e.getType().getRegistryName();
		if (id == null || !"lemopemodv2".equals(id.getNamespace()))
			return null;
		// le Dragon Squelette Royal (nouveau modele) se bat comme le Dragon Squelette
		return BOSS.get("dragonsqueletteroyal".equals(id.getPath()) ? "dragonsquelette" : id.getPath());
	}

	private static SoundEvent son(String nom) {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(nom));
	}

	private static List<ServerPlayerEntity> joueursProches(LivingEntity e, double rayon) {
		return e.world.getEntitiesWithinAABB(ServerPlayerEntity.class, e.getBoundingBox().grow(rayon));
	}

	/** Petite notification discrete (barre d'action) au lieu d'un titre plein ecran. */
	private static void titre(ServerPlayerEntity p, String titre, String sousTitre) {
		// notification discrete en haut a droite, comme un succes
		LemopeBossMMO.notif(p, titre.isEmpty() ? "§cBoss" : titre, sousTitre);
	}

	private static void eclair(World world, double x, double y, double z) {
		LightningBoltEntity bolt = EntityType.LIGHTNING_BOLT.create(world);
		if (bolt != null) {
			bolt.setPosition(x, y, z);
			bolt.setEffectOnly(true);
			world.addEntity(bolt);
		}
	}

	/** Il vise un joueur, ou un joueur l'a frappe. */
	private static boolean enCombat(LivingEntity e) {
		return e instanceof MobEntity && ((MobEntity) e).getAttackTarget() instanceof PlayerEntity || e.getRevengeTarget() instanceof PlayerEntity;
	}

	/** Entree en scene : au debut du combat, pas avant, pour laisser la surprise. */
	@SubscribeEvent
	public static void onBossTick(LivingEvent.LivingUpdateEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || e.ticksExisted % 10 != 0)
			return;
		Boss b = boss(e);
		if (b == null)
			return;
		// le golem ancien se fait passer pour un rocher : pas d'annonce tant qu'il dort
		if (e instanceof BeteBossEntity && ((BeteBossEntity) e).endormi())
			return;
		// le Maitre recoit poliment : pas d'annonce tant qu'il n'a pas de cible
		if (e instanceof SeigneurEntity && ((SeigneurEntity) e).getAttackTarget() == null)
			return;
		if (e.getPersistentData().getBoolean(TAG_INTRO)) {
			relancerMusique(e, b);
			return;
		}
		if (!enCombat(e))
			return;
		e.getPersistentData().putBoolean(TAG_INTRO, true);
		e.getPersistentData().putLong("lemope_musique_fin", e.world.getGameTime() + duree(b));
		SoundEvent musique = b.musique != null ? son(b.musique) : null;
		for (ServerPlayerEntity p : joueursProches(e, 48)) {
			titre(p, "§4" + b.titre, "§7Un boss s'éveille");
			if (musique != null) {
				// coupe la musique de fond puis lance la musique du combat
				p.connection.sendPacket(new SStopSoundPacket(null, SoundCategory.MUSIC));
				p.playSound(musique, SoundCategory.RECORDS, 4.0F, 1.0F);
			}
		}
		SoundEvent s = son(b.son);
		if (s != null)
			e.world.playSound(null, e.getPosX(), e.getPosY(), e.getPosZ(), s, SoundCategory.HOSTILE, 3.0F, 0.8F);
		if (e.world instanceof ServerWorld)
			((ServerWorld) e.world).spawnParticle(ParticleTypes.SOUL, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 25, 1.5, 1.5, 1.5, 0.05);
	}

	/** Duree de la musique du Grand Yeti (outils/yeti/musique.py). */
	private static final long DUREE_YETI = 2400;

	/** Duree du morceau en ticks (les morceaux font environ 2 min). */
	private static long duree(Boss b) {
		if (b.musique == null)
			return 20 * 60;
		switch (b.musique) {
			case "lemopemodv2:boss_empereur" :
				return 2688;
			case "lemopemodv2:boss_reine" :
				return 2946;
			case "lemopemodv2:boss_papillon" :
				return 2960;
			case "lemopemodv2:boss_bete" :
				return 2344;
			case "lemopemodv2:boss_yeti" :
				return DUREE_YETI;
			case "lemopemodv2:boss_mage" :
				return 2590;
			default :
				return 20 * 60;
		}
	}

	/** Relance la musique du boss a la fin du morceau, tant qu'un joueur combat a proximite. */
	private static void relancerMusique(LivingEntity e, Boss b) {
		if (b.musique == null || !b.musique.startsWith("lemopemodv2:"))
			return;
		long t = e.world.getGameTime();
		long fin = e.getPersistentData().getLong("lemope_musique_fin");
		if (t < fin) {
			// la musique du biome ne doit pas se lancer par-dessus celle du combat
			if (e.ticksExisted % 40 == 0)
				for (ServerPlayerEntity p : joueursProches(e, 40))
					p.connection.sendPacket(new SStopSoundPacket(null, SoundCategory.MUSIC));
			return;
		}
		List<ServerPlayerEntity> proches = joueursProches(e, 40);
		if (proches.isEmpty())
			return;
		SoundEvent s = son(b.musique);
		if (s == null)
			return;
		for (ServerPlayerEntity p : proches)
			p.playSound(s, SoundCategory.RECORDS, 4.0F, 1.0F);
		e.getPersistentData().putLong("lemope_musique_fin", t + duree(b));
	}

	private static final UUID FUREUR = UUID.fromString("5b0e6f0c-7c1d-4f5e-9a53-2f6f3f6f1c25");

	/**
	 * La force de la fureur. La potion ajoute 6 points AVANT la multiplication de Puissance : la reine des papillons passait ainsi de 12 a 36
	 * et tuait d'un coup. Les boss regles par Puissance gagnent donc un tiers de force, les autres gardent la potion.
	 */
	private static void renforcer(LivingEntity e) {
		ModifiableAttributeInstance coup = e.getAttribute(Attributes.ATTACK_DAMAGE);
		if (coup == null || Puissance.facteurCoup(e) <= 1.01)
			e.addPotionEffect(new EffectInstance(Effects.STRENGTH, 999999, 1, false, false));
		else if (coup.getModifier(FUREUR) == null)
			coup.applyPersistentModifier(new AttributeModifier(FUREUR, "fureur", 0.33, AttributeModifier.Operation.MULTIPLY_BASE));
	}

	/** Deuxieme phase : a mi-vie, le boss devient plus fort et appelle des serviteurs. */
	@SubscribeEvent
	public static void onBossHurt(LivingHurtEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote)
			return;
		Boss b = boss(e);
		if (b == null || e.getPersistentData().getBoolean(TAG_PHASE2))
			return;
		if (e.getHealth() - event.getAmount() > e.getMaxHealth() / 2)
			return;
		e.getPersistentData().putBoolean(TAG_PHASE2, true);
		e.addPotionEffect(new EffectInstance(Effects.SPEED, 999999, 0, false, false));
		renforcer(e);
		e.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 999999, 0, false, false));
		for (ServerPlayerEntity p : joueursProches(e, 48))
			titre(p, "§c" + b.titre, "§6Entre en fureur !");
		e.world.playSound(null, e.getPosX(), e.getPosY(), e.getPosZ(), son("entity.wither.spawn"), SoundCategory.HOSTILE, 2.0F, 1.2F);
		if (e.world instanceof ServerWorld) {
			ServerWorld sw = (ServerWorld) e.world;
			sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 30, 1.5, 1.5, 1.5, 0.05);
			if (b.serviteur != null) {
				EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(b.serviteur));
				for (int i = 0; type != null && i < 3; i++) {
					Entity m = type.create(sw);
					if (m == null)
						break;
					double a = i * 2.094;
					m.setLocationAndAngles(e.getPosX() + Math.cos(a) * 3, e.getPosY(), e.getPosZ() + Math.sin(a) * 3, e.rotationYaw, 0);
					sw.addEntity(m);
					sw.spawnParticle(ParticleTypes.SOUL, m.getPosX(), m.getPosY() + 0.5, m.getPosZ(), 20, 0.4, 0.6, 0.4, 0.03);
				}
			}
		}
	}

	/** Mort spectaculaire et annonce a tout le serveur. */
	@SubscribeEvent
	public static void onBossDeath(LivingDeathEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote)
			return;
		Boss b = boss(e);
		if (b == null)
			return;
		if (e.world instanceof ServerWorld) {
			ServerWorld sw = (ServerWorld) e.world;
			sw.spawnParticle(ParticleTypes.SOUL, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 60, 2, 2, 2, 0.1);
			sw.spawnParticle(ParticleTypes.EXPLOSION_EMITTER, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 1, 0.5, 0.5, 0.5, 0);
			sw.spawnParticle(ParticleTypes.TOTEM_OF_UNDYING, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 40, 1.5, 2, 1.5, 0.4);
		}
		SoundEvent victoire = son("ui.toast.challenge_complete");
		for (ServerPlayerEntity p : joueursProches(e, 64)) {
			p.connection.sendPacket(new SStopSoundPacket(null, SoundCategory.MUSIC));
			p.connection.sendPacket(new SStopSoundPacket(null, SoundCategory.RECORDS));
			if (victoire != null)
				p.playSound(victoire, SoundCategory.MASTER, 1.0F, 1.0F);
			titre(p, "§6Victoire !", "§e" + b.titre + " est vaincu");
		}
	}

	/** Mort des morts-vivants du mod (squelettes, ames...) : leur ame s'echappe. */
	@SubscribeEvent
	public static void onUndeadDeath(LivingDeathEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || !(e.world instanceof ServerWorld) || boss(e) != null)
			return;
		ResourceLocation id = e.getType().getRegistryName();
		if (id == null || !"lemopemodv2".equals(id.getNamespace()) || e.getCreatureAttribute() != net.minecraft.entity.CreatureAttribute.UNDEAD)
			return;
		ServerWorld sw = (ServerWorld) e.world;
		sw.spawnParticle(ParticleTypes.SOUL, e.getPosX(), e.getPosYHeight(0.6), e.getPosZ(), 12, 0.3, 0.4, 0.3, 0.04);
		sw.spawnParticle(ParticleTypes.SMOKE, e.getPosX(), e.getPosYHeight(0.5), e.getPosZ(), 15, 0.3, 0.3, 0.3, 0.02);
		SoundEvent ame = son("particle.soul_escape");
		if (ame != null)
			e.world.playSound(null, e.getPosX(), e.getPosY(), e.getPosZ(), ame, SoundCategory.HOSTILE, 1.0F, 0.8F);
	}
}
