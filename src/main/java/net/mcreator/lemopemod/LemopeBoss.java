package net.mcreator.lemopemod;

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
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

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
				"lemopemodv2:chevaliersquelettique", "entity.wither_skeleton.ambient"));
		BOSS.put("geantsquelette", new Boss("Le Géant d'Os", "Le sol tremble sous les pas des anciens",
				"lemopemodv2:squeletteavecepee", "entity.ravager.roar"));
		BOSS.put("trexsquelettique", new Boss("Le T-Rex Squelettique", "Un prédateur que même la mort n'a pas arrêté",
				"lemopemodv2:loupssquelettique", "entity.ravager.roar"));
		BOSS.put("dragonsquelette", new Boss("Le Dragon Squelette", "Ses ailes d'os ont obscurci le ciel d'Arcanum Mortem",
				"lemopemodv2:dragonsquelettiqueinvocation", "entity.ender_dragon.growl"));
		BOSS.put("reinedessquelettes", new Boss("La Reine des Squelettes", "Elle règne sur les morts au nom de l'Empereur",
				"lemopemodv2:squeletteavecepeealpha", "entity.evoker.prepare_summon"));
		BOSS.put("empereurdessquelettes", new Boss("L'Empereur des Squelettes", "Le maître d'Arcanum Mortem s'éveille",
				"lemopemodv2:squeletteavecepeealpha", "entity.wither.spawn"));
		BOSS.put("papillongeantboss", new Boss("Le Papillon Géant", "La reine des ailes protège son nid", null, "entity.phantom.swoop"));
		BOSS.get("magesqueletique").musique = "music.nether.soul_sand_valley";
		BOSS.get("chevalierboss").musique = "music.nether.crimson_forest";
		BOSS.get("geantsquelette").musique = "music.nether.basalt_deltas";
		BOSS.get("trexsquelettique").musique = "music.nether.basalt_deltas";
		BOSS.get("dragonsquelette").musique = "music.dragon";
		BOSS.get("reinedessquelettes").musique = "music.dragon";
		BOSS.get("empereurdessquelettes").musique = "music.dragon";
		BOSS.get("papillongeantboss").musique = "music.nether.warped_forest";
	}

	private static Boss boss(Entity e) {
		ResourceLocation id = e.getType().getRegistryName();
		if (id == null || !"lemopemodv2".equals(id.getNamespace()))
			return null;
		return BOSS.get(id.getPath());
	}

	private static SoundEvent son(String nom) {
		return ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(nom));
	}

	private static List<ServerPlayerEntity> joueursProches(LivingEntity e, double rayon) {
		return e.world.getEntitiesWithinAABB(ServerPlayerEntity.class, e.getBoundingBox().grow(rayon));
	}

	private static void titre(ServerPlayerEntity p, String titre, String sousTitre) {
		p.connection.sendPacket(new STitlePacket(10, 70, 20));
		p.connection.sendPacket(new STitlePacket(STitlePacket.Type.SUBTITLE, new StringTextComponent(sousTitre)));
		p.connection.sendPacket(new STitlePacket(STitlePacket.Type.TITLE, new StringTextComponent(titre)));
	}

	private static void eclair(World world, double x, double y, double z) {
		LightningBoltEntity bolt = EntityType.LIGHTNING_BOLT.create(world);
		if (bolt != null) {
			bolt.setPosition(x, y, z);
			bolt.setEffectOnly(true);
			world.addEntity(bolt);
		}
	}

	/** Entree en scene : quand un joueur approche pour la premiere fois. */
	@SubscribeEvent
	public static void onBossTick(LivingEvent.LivingUpdateEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || e.ticksExisted % 10 != 0)
			return;
		Boss b = boss(e);
		if (b == null || e.getPersistentData().getBoolean(TAG_INTRO))
			return;
		List<ServerPlayerEntity> proches = joueursProches(e, 20);
		if (proches.isEmpty())
			return;
		e.getPersistentData().putBoolean(TAG_INTRO, true);
		SoundEvent musique = b.musique != null ? son(b.musique) : null;
		for (ServerPlayerEntity p : joueursProches(e, 48)) {
			titre(p, "§4§l" + b.titre, "§7§o" + b.histoire);
			if (musique != null) {
				// coupe la musique de fond puis lance la musique du combat
				p.connection.sendPacket(new SStopSoundPacket(null, SoundCategory.MUSIC));
				p.playSound(musique, SoundCategory.MUSIC, 4.0F, 1.0F);
			}
		}
		eclair(e.world, e.getPosX(), e.getPosY(), e.getPosZ());
		SoundEvent s = son(b.son);
		if (s != null)
			e.world.playSound(null, e.getPosX(), e.getPosY(), e.getPosZ(), s, SoundCategory.HOSTILE, 3.0F, 0.8F);
		if (e.world instanceof ServerWorld)
			((ServerWorld) e.world).spawnParticle(ParticleTypes.SOUL, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 60, 1.5, 1.5, 1.5, 0.05);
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
		e.addPotionEffect(new EffectInstance(Effects.STRENGTH, 999999, 1, false, false));
		e.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 999999, 0, false, false));
		for (ServerPlayerEntity p : joueursProches(e, 48))
			titre(p, "", "§c§l" + b.titre + " entre en fureur !");
		eclair(e.world, e.getPosX(), e.getPosY(), e.getPosZ());
		e.world.playSound(null, e.getPosX(), e.getPosY(), e.getPosZ(), son("entity.wither.spawn"), SoundCategory.HOSTILE, 2.0F, 1.2F);
		if (e.world instanceof ServerWorld) {
			ServerWorld sw = (ServerWorld) e.world;
			sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 80, 1.5, 1.5, 1.5, 0.05);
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
			sw.spawnParticle(ParticleTypes.SOUL, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 200, 2, 2, 2, 0.1);
			sw.spawnParticle(ParticleTypes.EXPLOSION_EMITTER, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 2, 0.5, 0.5, 0.5, 0);
			sw.spawnParticle(ParticleTypes.TOTEM_OF_UNDYING, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 120, 1.5, 2, 1.5, 0.4);
		}
		SoundEvent victoire = son("ui.toast.challenge_complete");
		for (ServerPlayerEntity p : joueursProches(e, 64)) {
			p.connection.sendPacket(new SStopSoundPacket(null, SoundCategory.MUSIC));
			if (victoire != null)
				p.playSound(victoire, SoundCategory.MASTER, 1.0F, 1.0F);
			titre(p, "§6§lVICTOIRE", "§e" + b.titre + " est vaincu");
		}
		Entity tueur = event.getSource().getTrueSource();
		MinecraftServer server = e.world.getServer();
		if (server != null) {
			String qui = tueur != null ? tueur.getDisplayName().getString() : "un héros inconnu";
			StringTextComponent msg = new StringTextComponent("§6§l⚔ " + b.titre + " a été vaincu par " + qui + " !");
			for (ServerPlayerEntity p : server.getPlayerList().getPlayers())
				p.sendStatusMessage(msg, false);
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
