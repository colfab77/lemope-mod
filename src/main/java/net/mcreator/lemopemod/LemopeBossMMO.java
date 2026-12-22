package net.mcreator.lemopemod;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.Explosion;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.projectile.EvokerFangsEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import java.util.function.Supplier;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

/**
 * Combats de boss facon MMO : attaques annoncees (zone de danger visible au sol, puis impact),
 * mecaniques a esquiver, invocations plafonnees, notifications discretes en haut a droite.
 */
public class LemopeBossMMO {
	// ------------------------------------------------------------------ planificateur
	private static class Action {
		long quand;
		Runnable quoi;

		Action(long quand, Runnable quoi) {
			this.quand = quand;
			this.quoi = quoi;
		}
	}

	private static final List<Action> ACTIONS = new ArrayList<>();
	private static long tick = 0;

	static void plus_tard(int ticks, Runnable r) {
		if (ACTIONS.size() < 400)
			ACTIONS.add(new Action(tick + ticks, r));
	}

	@Mod.EventBusSubscriber
	public static class Tick {
		@SubscribeEvent
		public static void onServerTick(TickEvent.ServerTickEvent event) {
			if (event.phase != TickEvent.Phase.END)
				return;
			tick++;
			if (ACTIONS.isEmpty())
				return;
			List<Action> pretes = new ArrayList<>();
			for (Iterator<Action> it = ACTIONS.iterator(); it.hasNext();) {
				Action a = it.next();
				if (a.quand <= tick) {
					pretes.add(a);
					it.remove();
				}
			}
			for (Action a : pretes) {
				try {
					a.quoi.run();
				} catch (Exception ex) {
					Lemopemodv2Mod.LOGGER.warn("Lemope boss : action ignoree", ex);
				}
			}
		}
	}

	// ------------------------------------------------------------------ notification (toast en haut a droite)
	public static class ToastMessage {
		final String titre, texte;

		ToastMessage(String titre, String texte) {
			this.titre = titre;
			this.texte = texte;
		}

		static void encode(ToastMessage m, PacketBuffer buf) {
			buf.writeString(m.titre, 128);
			buf.writeString(m.texte, 256);
		}

		static ToastMessage decode(PacketBuffer buf) {
			return new ToastMessage(buf.readString(128), buf.readString(256));
		}

		static void handle(ToastMessage m, Supplier<NetworkEvent.Context> ctx) {
			ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> LemopeToastClient.montrer(m.titre, m.texte)));
			ctx.get().setPacketHandled(true);
		}
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
	public static class Reseau {
		@SubscribeEvent
		public static void init(FMLCommonSetupEvent event) {
			Lemopemodv2Mod.PACKET_HANDLER.registerMessage(201, ToastMessage.class, ToastMessage::encode, ToastMessage::decode, ToastMessage::handle);
		}
	}

	/** Petite notification en haut a droite de l'ecran (comme un succes). */
	public static void notif(ServerPlayerEntity p, String titre, String texte) {
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), new ToastMessage(titre, texte));
	}

	public static void notifAutour(LivingEntity e, double rayon, String titre, String texte) {
		for (ServerPlayerEntity p : e.world.getEntitiesWithinAABB(ServerPlayerEntity.class, e.getBoundingBox().grow(rayon)))
			notif(p, titre, texte);
	}

	// ------------------------------------------------------------------ outils
	static List<PlayerEntity> joueurs(LivingEntity e, double rayon) {
		return e.world.getEntitiesWithinAABB(PlayerEntity.class, e.getBoundingBox().grow(rayon),
				p -> p.isAlive() && !p.isSpectator() && !p.isCreative() && p.getDistance(e) <= rayon);
	}

	static void son(ServerWorld sw, double x, double y, double z, String nom, float vol, float pitch) {
		SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(nom));
		if (s != null)
			sw.playSound(null, x, y, z, s, SoundCategory.HOSTILE, vol, pitch);
	}

	/** Cercle de particules au sol (peu de particules : lisible et sans lag). */
	static void cercle(ServerWorld sw, IParticleData p, double x, double y, double z, double r) {
		int n = (int) Math.max(8, Math.min(28, r * 5));
		for (int i = 0; i < n; i++) {
			double a = 2 * Math.PI * i / n;
			sw.spawnParticle(p, x + Math.cos(a) * r, y + 0.1, z + Math.sin(a) * r, 1, 0, 0, 0, 0);
		}
	}

	/** Zone de danger annoncee : le cercle clignote pendant 'duree' ticks, puis l'impact a lieu. */
	static void zoneAnnoncee(ServerWorld sw, double x, double y, double z, double r, int duree, IParticleData marque, Runnable impact) {
		for (int t = 0; t < duree; t += 5) {
			final double rr = r * (0.4 + 0.6 * t / (double) duree);
			plus_tard(t, () -> {
				cercle(sw, marque, x, y, z, r);
				cercle(sw, ParticleTypes.SMOKE, x, y, z, rr);
			});
		}
		plus_tard(duree, impact);
	}

	static void blesser(LivingEntity source, double x, double y, double z, double r, float degats, boolean auSolSeulement) {
		if (!source.isAlive())
			return;
		for (PlayerEntity p : source.world.getEntitiesWithinAABB(PlayerEntity.class,
				new net.minecraft.util.math.AxisAlignedBB(x - r, y - 2, z - r, x + r, y + 3, z + r),
				p -> p.isAlive() && !p.isCreative() && !p.isSpectator())) {
			double dx = p.getPosX() - x, dz = p.getPosZ() - z;
			if (dx * dx + dz * dz > r * r)
				continue;
			if (auSolSeulement && !p.isOnGround())
				continue;
			p.attackEntityFrom(DamageSource.causeMobDamage(source), degats);
		}
	}

	/** Nombre de creatures d'un type autour du boss (pour plafonner les invocations). */
	static int compter(LivingEntity e, EntityType<?> type, double rayon) {
		return e.world.getEntitiesWithinAABB(Entity.class, e.getBoundingBox().grow(rayon), x -> x.getType() == type && x.isAlive()).size();
	}

	static void invoquer(LivingEntity e, ServerWorld sw, String id, int nombre, int max) {
		EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(id));
		if (type == null)
			return;
		int place = max - compter(e, type, 32);
		for (int i = 0; i < Math.min(nombre, place); i++) {
			double a = e.getRNG().nextDouble() * Math.PI * 2;
			double x = e.getPosX() + Math.cos(a) * 3, z = e.getPosZ() + Math.sin(a) * 3;
			cercle(sw, ParticleTypes.SOUL_FIRE_FLAME, x, e.getPosY(), z, 1);
			plus_tard(20, () -> {
				if (!e.isAlive())
					return;
				Entity m = type.create(sw);
				if (m == null)
					return;
				m.setLocationAndAngles(x, e.getPosY(), z, e.rotationYaw, 0);
				sw.addEntity(m);
				sw.spawnParticle(ParticleTypes.SOUL, x, e.getPosY() + 0.5, z, 10, 0.3, 0.5, 0.3, 0.02);
			});
		}
	}

	/** Cherche un endroit libre (sol plein dessous, 3 blocs d'air) autour de la direction donnee et s'y deplace. */
	static boolean tpSur(ServerWorld sw, LivingEntity e, double angleBase, double[] distances) {
		double[] decal = {0, 0.5, -0.5, 1.0, -1.0};
		for (double d : distances) {
			for (double dec : decal) {
				double a = angleBase + dec;
				double x = e.getPosX() + Math.cos(a) * d, z = e.getPosZ() + Math.sin(a) * d;
				for (int dy = 2; dy >= -3; dy--) {
					net.minecraft.util.math.BlockPos pied = new net.minecraft.util.math.BlockPos(x, e.getPosY() + dy, z);
					if (sw.getBlockState(pied.down()).isSolid() && sw.isAirBlock(pied) && sw.isAirBlock(pied.up()) && sw.isAirBlock(pied.up(2))
							&& sw.getBlockState(pied.up(3)).getMaterial() != net.minecraft.block.material.Material.LAVA) {
						e.setPositionAndUpdate(pied.getX() + 0.5, pied.getY(), pied.getZ() + 0.5);
						return true;
					}
				}
			}
		}
		return false;
	}

	// ------------------------------------------------------------------ EMPEREUR : roi-mage qui garde ses distances
	public static int empereur(LivingEntity e, LivingEntity cible, ServerWorld sw, boolean phase2) {
		// s'il est trop pres, il se retire dans un voile d'ames
		if (e.getDistance(cible) < 6 && sw.getGameTime() >= e.getPersistentData().getLong("lemope_recul_fin")) {
			// il ne recule que de temps en temps, et seulement vers un endroit libre (jamais dans un mur ni sous le sol)
			double base = Math.atan2(e.getPosZ() - cible.getPosZ(), e.getPosX() - cible.getPosX());
			sw.spawnParticle(ParticleTypes.SOUL, e.getPosX(), e.getPosY() + 1, e.getPosZ(), 20, 0.5, 1, 0.5, 0.02);
			if (tpSur(sw, e, base, new double[]{9, 7, 5})) {
				e.getPersistentData().putLong("lemope_recul_fin", sw.getGameTime() + 200);
				son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.illusioner.mirror_move", 2, 0.6F);
				return 40;
			}
		}
		int choix = e.getRNG().nextInt(phase2 ? 4 : 3);
		if (phase2 && !e.getPersistentData().getBoolean("lemope_royaume_fait") && e.getHealth() < e.getMaxHealth() * 0.4F) {
			e.getPersistentData().putBoolean("lemope_royaume_fait", true);
			choix = 3;
		}
		switch (choix) {
			case 0 : { // Sentence : des colonnes d'ames jaillissent sous les joueurs
				notifAutour(e, 32, "§6Empereur", "§eSentence de l'Empereur");
				jouer(e, "cast");
				son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.evoker.prepare_wololo", 2.5F, 0.5F);
				for (PlayerEntity p : joueurs(e, 24)) {
					for (int i = 0; i < (phase2 ? 3 : 2); i++) {
						double x = p.getPosX() + (i == 0 ? 0 : (e.getRNG().nextDouble() - 0.5) * 6), z = p.getPosZ() + (i == 0 ? 0 : (e.getRNG().nextDouble() - 0.5) * 6);
						double y = p.getPosY();
						zoneAnnoncee(sw, x, y, z, 2, 30 + i * 6, ParticleTypes.SOUL_FIRE_FLAME, () -> {
							son(sw, x, y, z, "entity.zombie_villager.converted", 1.5F, 0.6F);
							for (int k = 0; k < 6; k++)
								sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y + k * 0.7, z, 4, 0.3, 0.2, 0.3, 0.01);
							blesser(e, x, y, z, 2, phase2 ? 14 : 10, false);
							for (PlayerEntity q : sw.getEntitiesWithinAABB(PlayerEntity.class, new net.minecraft.util.math.AxisAlignedBB(x - 2, y - 1, z - 2, x + 2, y + 3, z + 2)))
								q.addVelocity(0, 0.9, 0);
						});
					}
				}
				return 90;
			}
			case 1 : { // Lances d'os : 3 lignes de crocs en eventail vers le joueur, annoncees par de la fumee
				notifAutour(e, 32, "§6Empereur", "§eLances d'os");
				jouer(e, "lances");
				son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.evoker.prepare_attack", 2.5F, 0.6F);
				float base = (float) MathHelper.atan2(cible.getPosZ() - e.getPosZ(), cible.getPosX() - e.getPosX());
				for (int l = -1; l <= 1; l++) {
					float a = base + l * 0.35F;
					for (int i = 1; i <= 16; i += 3) {
						double x = e.getPosX() + MathHelper.cos(a) * i, z = e.getPosZ() + MathHelper.sin(a) * i;
						sw.spawnParticle(ParticleTypes.LARGE_SMOKE, x, cible.getPosY() + 0.1, z, 1, 0.1, 0, 0.1, 0);
					}
					final float aa = a;
					plus_tard(25, () -> {
						if (!e.isAlive())
							return;
						for (int i = 1; i <= 16; i++) {
							double x = e.getPosX() + MathHelper.cos(aa) * i * 1.1, z = e.getPosZ() + MathHelper.sin(aa) * i * 1.1;
							sw.addEntity(new EvokerFangsEntity(sw, x, cible.getPosY(), z, aa, i / 2, e));
						}
					});
				}
				return 80;
			}
			case 2 : { // Garde royale : 2 chevaliers squelettes au plus, jamais de Reine
				notifAutour(e, 32, "§6Empereur", "§eLa garde royale répond à l'appel");
				jouer(e, "summon");
				son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.evoker.prepare_summon", 2.5F, 0.6F);
				invoquer(e, sw, "lemopemodv2:chevaliersquelettique", 2, 3);
				return 120;
			}
			default : { // Royaume des morts : seul le cercle autour de l'Empereur protege
				notifAutour(e, 32, "§4Royaume des morts", "§cRejoins le cercle de l'Empereur !");
				jouer(e, "royaume");
				son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.wither.spawn", 2.5F, 0.6F);
				double x = e.getPosX(), y = e.getPosY(), z = e.getPosZ();
				for (int t = 0; t < 80; t += 5) {
					plus_tard(t, () -> {
						cercle(sw, ParticleTypes.END_ROD, x, y, z, 4);
						cercle(sw, ParticleTypes.SOUL, x, y + 0.5, z, 14);
					});
				}
				plus_tard(80, () -> {
					if (!e.isAlive())
						return;
					son(sw, x, y, z, "entity.wither.break_block", 3, 0.5F);
					for (PlayerEntity p : joueurs(e, 24)) {
						double dx = p.getPosX() - x, dz = p.getPosZ() - z;
						if (dx * dx + dz * dz > 16) {
							p.attackEntityFrom(DamageSource.causeIndirectMagicDamage(e, e), 18);
							p.addPotionEffect(new EffectInstance(Effects.WITHER, 100, 1));
						}
					}
					sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y + 1, z, 40, 8, 0.5, 8, 0.02);
				});
				return 140;
			}
		}
	}

	// ------------------------------------------------------------------ DRAGON : souffle balaye, pluie d'os, battement d'ailes
	public static int dragon(LivingEntity e, LivingEntity cible, ServerWorld sw, boolean phase2) {
		int choix = e.getRNG().nextInt(3);
		switch (choix) {
			case 0 : { // Souffle balaye : un cone annonce devant le dragon, puis le souffle part
				notifAutour(e, 40, "§5Dragon squelette", "§dIl prend une grande inspiration...");
				son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.ender_dragon.growl", 3, 0.7F);
				double ang = Math.atan2(cible.getPosZ() - e.getPosZ(), cible.getPosX() - e.getPosX());
				double y = cible.getPosY();
				for (int t = 0; t < 30; t += 5) {
					plus_tard(t, () -> {
						for (int d = 3; d <= 18; d += 3)
							for (int s = -1; s <= 1; s++) {
								double a = ang + s * 0.3;
								sw.spawnParticle(ParticleTypes.DRAGON_BREATH, e.getPosX() + Math.cos(a) * d, y + 0.1, e.getPosZ() + Math.sin(a) * d, 1, 0, 0, 0, 0);
							}
					});
				}
				plus_tard(30, () -> {
					if (!e.isAlive())
						return;
					son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.ender_dragon.shoot", 3, 0.6F);
					for (int d = 2; d <= 18; d += 2)
						sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, e.getPosX() + Math.cos(ang) * d, e.getPosYHeight(0.5), e.getPosZ() + Math.sin(ang) * d, 6, 0.6, 0.4, 0.6, 0.02);
					for (PlayerEntity p : joueurs(e, 20)) {
						double a = Math.atan2(p.getPosZ() - e.getPosZ(), p.getPosX() - e.getPosX());
						double diff = Math.abs(MathHelper.wrapDegrees(Math.toDegrees(a - ang)));
						if (diff < 22) {
							p.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 16 : 12);
							p.addPotionEffect(new EffectInstance(Effects.WITHER, 80, 1));
							p.setFire(4);
						}
					}
				});
				return 100;
			}
			case 1 : { // Pluie d'os : des cercles au sol, puis les os s'ecrasent
				notifAutour(e, 40, "§5Dragon squelette", "§dPluie d'os !");
				son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.phantom.swoop", 3, 0.5F);
				for (PlayerEntity p : joueurs(e, 30)) {
					for (int i = 0; i < (phase2 ? 5 : 3); i++) {
						double x = p.getPosX() + (e.getRNG().nextDouble() - 0.5) * 8, z = p.getPosZ() + (e.getRNG().nextDouble() - 0.5) * 8, y = p.getPosY();
						zoneAnnoncee(sw, x, y, z, 1.8, 30 + i * 5, ParticleTypes.CRIT, () -> {
							sw.spawnParticle(ParticleTypes.EXPLOSION, x, y + 0.3, z, 1, 0, 0, 0, 0);
							sw.spawnParticle(ParticleTypes.POOF, x, y + 0.3, z, 10, 0.5, 0.2, 0.5, 0.05);
							son(sw, x, y, z, "entity.skeleton.death", 1.2F, 0.5F);
							blesser(e, x, y, z, 1.8, 10, false);
						});
					}
				}
				return 90;
			}
			default : { // Battement d'ailes : souffle qui repousse tout le monde, a annoncer
				notifAutour(e, 40, "§5Dragon squelette", "§dDéploie ses ailes !");
				son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.ender_dragon.flap", 3, 0.5F);
				plus_tard(20, () -> {
					if (!e.isAlive())
						return;
					cercle(sw, ParticleTypes.CLOUD, e.getPosX(), e.getPosY(), e.getPosZ(), 4);
					cercle(sw, ParticleTypes.CLOUD, e.getPosX(), e.getPosY(), e.getPosZ(), 8);
					son(sw, e.getPosX(), e.getPosY(), e.getPosZ(), "entity.ender_dragon.flap", 3, 0.4F);
					for (PlayerEntity p : joueurs(e, 10)) {
						Vector3d d = new Vector3d(p.getPosX() - e.getPosX(), 0, p.getPosZ() - e.getPosZ()).normalize();
						p.addVelocity(d.x * 2.2, 0.6, d.z * 2.2);
						p.velocityChanged = true;
						p.attackEntityFrom(DamageSource.causeMobDamage(e), 6);
					}
				});
				return 80;
			}
		}
	}

	// ------------------------------------------------------------------ animations des attaques (envoyees au client)
	private static final String[] ANIMS = {"slam", "sweep", "throw", "stomp", "roar", "dash", "spin", "cast", "summon", "lances", "royaume", "charge",
			"bite", "breath", "leap", "blizzard"};
	private static final int[] DUREES = {36, 32, 28, 32, 36, 28, 48, 32, 32, 28, 60, 36, 24, 50, 40, 60};
	private static final int PREMIER_CODE = 71;

	/** Nom de l'animation pour un code recu par handleStatusUpdate (null si ce n'est pas un des notres). */
	public static String nomAnimation(byte id) {
		int i = id - PREMIER_CODE;
		return i >= 0 && i < ANIMS.length ? ANIMS[i] : null;
	}

	public static int dureeAnimation(byte id) {
		int i = id - PREMIER_CODE;
		return i >= 0 && i < DUREES.length ? DUREES[i] : 0;
	}

	public static void jouer(LivingEntity e, String anim) {
		for (int i = 0; i < ANIMS.length; i++)
			if (ANIMS[i].equals(anim))
				e.world.setEntityState(e, (byte) (PREMIER_CODE + i));
	}

	/** Le boss reste sur place pendant qu'il prepare son coup. */
	static void immobiliser(LivingEntity e, int ticks) {
		if (e instanceof MobEntity)
			((MobEntity) e).getNavigator().clearPath();
		e.addPotionEffect(new EffectInstance(Effects.SLOWNESS, ticks, 6, false, false));
	}

	static final net.minecraft.particles.RedstoneParticleData ROUGE = new net.minecraft.particles.RedstoneParticleData(0.9F, 0.08F, 0.15F, 1.6F);

	static boolean dansCone(PlayerEntity p, LivingEntity e, double ang, double demiAngle, double portee) {
		double dx = p.getPosX() - e.getPosX(), dz = p.getPosZ() - e.getPosZ();
		if (dx * dx + dz * dz > portee * portee)
			return false;
		double a = Math.atan2(dz, dx);
		return Math.abs(MathHelper.wrapDegrees(Math.toDegrees(a - ang))) <= demiAngle;
	}

	/** Distance d'un joueur au segment (x0,z0)-(x1,z1). */
	static double distSegment(PlayerEntity p, double x0, double z0, double x1, double z1) {
		double vx = x1 - x0, vz = z1 - z0, wx = p.getPosX() - x0, wz = p.getPosZ() - z0;
		double L = vx * vx + vz * vz;
		double t = L < 1e-6 ? 0 : MathHelper.clamp((wx * vx + wz * vz) / L, 0, 1);
		double dx = wx - t * vx, dz = wz - t * vz;
		return Math.sqrt(dx * dx + dz * dz);
	}

	// ------------------------------------------------------------------ GEANT D'OS : massue, balayage, barils de poudre, seisme
	public static int geant(LivingEntity e, LivingEntity cible, ServerWorld sw, boolean phase2) {
		double dist = e.getDistance(cible);
		int r = e.getRNG().nextInt(100);
		double ang = Math.atan2(cible.getPosZ() - e.getPosZ(), cible.getPosX() - e.getPosX());
		double x = e.getPosX(), y = e.getPosY(), z = e.getPosZ();
		if (dist <= 7 && r < 40) { // Ecrasement : une bande au sol devant lui, la massue tombe 1 s plus tard
			jouer(e, "slam");
			immobiliser(e, 30);
			notifAutour(e, 32, "§cGéant d'Os", "§6Écrasement : sors de la ligne !");
			son(sw, x, y, z, "entity.ravager.roar", 2, 0.7F);
			double cx = Math.cos(ang), cz = Math.sin(ang);
			for (int t = 0; t < 22; t += 5)
				plus_tard(t, () -> {
					for (int d = 1; d <= 8; d++)
						for (int s = -1; s <= 1; s += 2)
							sw.spawnParticle(ParticleTypes.FLAME, x + cx * d - cz * s * 1.6, y + 0.1, z + cz * d + cx * s * 1.6, 1, 0, 0, 0, 0);
				});
			plus_tard(23, () -> {
				if (!e.isAlive())
					return;
				son(sw, x + cx * 4, y, z + cz * 4, "entity.generic.explode", 2, 0.6F);
				son(sw, x + cx * 4, y, z + cz * 4, "block.anvil.land", 1.5F, 0.5F);
				for (int d = 2; d <= 8; d += 2)
					sw.spawnParticle(ParticleTypes.EXPLOSION, x + cx * d, y + 0.3, z + cz * d, 1, 0, 0, 0, 0);
				for (PlayerEntity p : joueurs(e, 10))
					if (distSegment(p, x, z, x + cx * 8, z + cz * 8) < 1.8) {
						p.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 20 : 15);
						p.addVelocity(0, 0.8, 0);
						p.velocityChanged = true;
					}
			});
			return 70;
		}
		if (dist <= 7 && r < 75) { // Balayage : un grand arc devant lui ; recule ou passe dans son dos
			jouer(e, "sweep");
			immobiliser(e, 26);
			notifAutour(e, 32, "§cGéant d'Os", "§6Balayage : recule !");
			son(sw, x, y, z, "entity.ravager.attack", 2, 0.5F);
			for (int t = 0; t < 20; t += 5)
				plus_tard(t, () -> {
					for (int k = -6; k <= 6; k++) {
						double a = ang + k * Math.PI / 12;
						sw.spawnParticle(ParticleTypes.CRIT, x + Math.cos(a) * 6.5, y + 0.1, z + Math.sin(a) * 6.5, 1, 0, 0, 0, 0);
					}
				});
			plus_tard(22, () -> {
				if (!e.isAlive())
					return;
				son(sw, x, y, z, "entity.player.attack.sweep", 2.5F, 0.5F);
				sw.spawnParticle(ParticleTypes.SWEEP_ATTACK, x + Math.cos(ang) * 3, y + 1.5, z + Math.sin(ang) * 3, 4, 1.5, 0.3, 1.5, 0);
				for (PlayerEntity p : joueurs(e, 8))
					if (dansCone(p, e, ang, 95, 6.5)) {
						p.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 15 : 11);
						Vector3d d = new Vector3d(p.getPosX() - x, 0, p.getPosZ() - z).normalize();
						p.addVelocity(d.x * 1.6, 0.4, d.z * 1.6);
						p.velocityChanged = true;
					}
			});
			return 60;
		}
		if (r < 85 && (dist <= 7 || r >= 60)) { // Seisme : onde a sauter
			jouer(e, "stomp");
			immobiliser(e, 30);
			notifAutour(e, 32, "§cGéant d'Os", "§6Saute quand l'onde arrive !");
			son(sw, x, y, z, "entity.ravager.roar", 2.5F, 0.5F);
			for (int k = 1; k <= 6; k++) {
				final double rr = k * 2;
				plus_tard(19 + k * 4, () -> {
					if (!e.isAlive())
						return;
					cercle(sw, ParticleTypes.CLOUD, x, y, z, rr);
					son(sw, x + rr, y, z, "entity.generic.explode", 0.6F, 0.4F);
					for (PlayerEntity p : joueurs(e, 14)) {
						double dx = p.getPosX() - x, dz = p.getPosZ() - z;
						if (Math.abs(Math.sqrt(dx * dx + dz * dz) - rr) < 1.2 && p.isOnGround()) {
							p.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 12 : 9);
							p.addVelocity(0, 0.7, 0);
							p.velocityChanged = true;
						}
					}
				});
			}
			return 90;
		}
		if (phase2 && r >= 92) { // Kamikazes : 2 au plus (3 maximum en vie)
			jouer(e, "roar");
			immobiliser(e, 30);
			notifAutour(e, 32, "§cGéant d'Os", "§6Les kamikazes arrivent !");
			son(sw, x, y, z, "entity.ravager.roar", 2.5F, 0.6F);
			invoquer(e, sw, "lemopemodv2:minisquelettebombe", 2, 3);
			return 110;
		}
		// Barils de poudre : il les lance, les points d'impact sont marques au sol
		jouer(e, "throw");
		immobiliser(e, 20);
		notifAutour(e, 32, "§cGéant d'Os", "§6Barils de poudre !");
		son(sw, x, y, z, "entity.tnt.primed", 2.5F, 0.7F);
		List<PlayerEntity> cibles = joueurs(e, 24);
		for (int n = 0; n < Math.min(3, cibles.size()); n++) {
			PlayerEntity p = cibles.get(n);
			for (int i = 0; i < (phase2 ? 3 : 2); i++) {
				double bx = p.getPosX() + (i == 0 ? 0 : (e.getRNG().nextDouble() - 0.5) * 7), bz = p.getPosZ() + (i == 0 ? 0 : (e.getRNG().nextDouble() - 0.5) * 7),
						by = p.getPosY();
				zoneAnnoncee(sw, bx, by, bz, 2.5, 34 + i * 5, ParticleTypes.FLAME, () -> {
					if (!e.isAlive())
						return;
					sw.createExplosion(e, bx, by, bz, 1.5F, Explosion.Mode.NONE);
					LemopeEffets.bombe(sw, bx, by, bz);
					blesser(e, bx, by, bz, 2.5, phase2 ? 12 : 9, false);
				});
			}
		}
		return 80;
	}

	// ------------------------------------------------------------------ REINE : danse des lames, valse macabre, sentence, crocs, garde
	public static int reine(LivingEntity e, LivingEntity cible, ServerWorld sw, boolean phase2) {
		double dist = e.getDistance(cible);
		int r = e.getRNG().nextInt(100);
		double x = e.getPosX(), y = e.getPosY(), z = e.getPosZ();
		int nb = e.getPersistentData().getInt("lemope_reine_coups") + 1;
		e.getPersistentData().putInt("lemope_reine_coups", nb);
		if (phase2 && nb % 4 == 0) { // Garde d'honneur : 2 gardes au plus
			jouer(e, "summon");
			immobiliser(e, 30);
			notifAutour(e, 32, "§5Reine des Squelettes", "§dLa garde d'honneur se lève");
			son(sw, x, y, z, "entity.evoker.prepare_summon", 2.5F, 0.7F);
			invoquer(e, sw, "lemopemodv2:squeletteavecepeealpha", 2, 2);
			return 90;
		}
		if (dist <= 5 && r < 45) { // Valse macabre : elle tourne lames sorties, il faut sortir du cercle
			jouer(e, "spin");
			immobiliser(e, 48);
			notifAutour(e, 32, "§5Reine des Squelettes", "§dValse macabre : éloigne-toi !");
			son(sw, x, y, z, "entity.evoker.prepare_attack", 2.5F, 0.6F);
			for (int t = 0; t < 22; t += 4)
				plus_tard(t, () -> cercle(sw, ROUGE, x, y, z, 4.5));
			for (int k = 0; k < 3; k++)
				plus_tard(22 + k * 7, () -> {
					if (!e.isAlive())
						return;
					son(sw, x, y, z, "entity.player.attack.sweep", 2, 0.8F);
					sw.spawnParticle(ParticleTypes.SWEEP_ATTACK, x, y + 1.2, z, 4, 2, 0.2, 2, 0);
					for (PlayerEntity p : joueurs(e, 4.5)) {
						p.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 9 : 7);
						Vector3d d = new Vector3d(p.getPosX() - x, 0, p.getPosZ() - z).normalize();
						p.addVelocity(d.x * 0.6, 0.2, d.z * 0.6);
						p.velocityChanged = true;
					}
				});
			return 70;
		}
		if (r < 40 || dist > 5 && r < 60) { // Danse des lames : ligne rouge vers le joueur, puis elle fonce
			jouer(e, "dash");
			immobiliser(e, 15);
			notifAutour(e, 32, "§5Reine des Squelettes", "§dDanse des lames !");
			son(sw, x, y, z, "item.trident.riptide_1", 2, 0.7F);
			double ang = Math.atan2(cible.getPosZ() - z, cible.getPosX() - x);
			double L = Math.min(12, dist + 3);
			double fx = x + Math.cos(ang) * L, fz = z + Math.sin(ang) * L;
			for (int t = 0; t < 15; t += 4)
				plus_tard(t, () -> {
					for (double d = 1; d <= L; d += 1)
						sw.spawnParticle(ROUGE, x + Math.cos(ang) * d, y + 0.1, z + Math.sin(ang) * d, 1, 0.1, 0, 0.1, 0);
				});
			plus_tard(16, () -> {
				if (!e.isAlive())
					return;
				// elle avance par petits pas pour ne pas traverser les murs
				double px = x, pz = z;
				for (double d = 1; d <= L; d += 1) {
					double nx = x + Math.cos(ang) * d, nz = z + Math.sin(ang) * d;
					net.minecraft.util.math.BlockPos bp = new net.minecraft.util.math.BlockPos(nx, y + 1, nz);
					if (!sw.isAirBlock(bp) || !sw.isAirBlock(bp.up()))
						break;
					px = nx;
					pz = nz;
				}
				e.setPositionAndUpdate(px, y, pz);
				sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, (x + px) / 2, y + 1, (z + pz) / 2, 20, Math.abs(px - x) / 3, 0.3, Math.abs(pz - z) / 3, 0.01);
				son(sw, px, y, pz, "entity.player.attack.sweep", 2, 1.2F);
				for (PlayerEntity p : joueurs(e, 16))
					if (distSegment(p, x, z, px, pz) < 1.6) {
						p.attackEntityFrom(DamageSource.causeMobDamage(e), phase2 ? 16 : 12);
						p.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 40, 1));
					}
			});
			return 60;
		}
		if (r < 75) { // Sentence de la Reine : cercles rouges sous les joueurs, puis piliers d'ames
			jouer(e, "cast");
			immobiliser(e, 25);
			notifAutour(e, 32, "§5Reine des Squelettes", "§dSentence de la Reine");
			son(sw, x, y, z, "entity.evoker.prepare_wololo", 2.5F, 0.7F);
			for (PlayerEntity p : joueurs(e, 24)) {
				for (int i = 0; i < (phase2 ? 2 : 1); i++) {
					double bx = p.getPosX() + (i == 0 ? 0 : (e.getRNG().nextDouble() - 0.5) * 6), bz = p.getPosZ() + (i == 0 ? 0 : (e.getRNG().nextDouble() - 0.5) * 6),
							by = p.getPosY();
					zoneAnnoncee(sw, bx, by, bz, 2, 30 + i * 6, ROUGE, () -> {
						son(sw, bx, by, bz, "entity.zombie_villager.converted", 1.5F, 0.6F);
						for (int k = 0; k < 6; k++)
							sw.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, bx, by + k * 0.7, bz, 3, 0.3, 0.2, 0.3, 0.01);
						blesser(e, bx, by, bz, 2, phase2 ? 14 : 10, false);
						for (PlayerEntity q : sw.getEntitiesWithinAABB(PlayerEntity.class, new net.minecraft.util.math.AxisAlignedBB(bx - 2, by - 1, bz - 2, bx + 2, by + 3, bz + 2)))
							q.addPotionEffect(new EffectInstance(Effects.WITHER, 40, 1));
					});
				}
			}
			return 80;
		}
		// Crocs royaux : lignes de fumee, puis les crocs jaillissent
		jouer(e, "summon");
		immobiliser(e, 25);
		notifAutour(e, 32, "§5Reine des Squelettes", "§dCrocs royaux");
		son(sw, x, y, z, "entity.evoker.prepare_attack", 2.5F, 0.7F);
		float base = (float) MathHelper.atan2(cible.getPosZ() - z, cible.getPosX() - x);
		double cy = cible.getPosY();
		for (int l = (phase2 ? -1 : 0); l <= (phase2 ? 1 : 0); l++) {
			float a = base + l * 0.4F;
			for (int i = 1; i <= 14; i += 2)
				sw.spawnParticle(ParticleTypes.LARGE_SMOKE, x + MathHelper.cos(a) * i, cy + 0.1, z + MathHelper.sin(a) * i, 1, 0.1, 0, 0.1, 0);
			plus_tard(22, () -> {
				if (!e.isAlive())
					return;
				for (int i = 1; i <= 12; i++)
					sw.addEntity(new EvokerFangsEntity(sw, x + MathHelper.cos(a) * i * 1.1, cy, z + MathHelper.sin(a) * i * 1.1, a, i / 2, e));
			});
		}
		return 80;
	}
}
