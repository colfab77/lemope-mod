package net.mcreator.lemopemod.tortue;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.ItemParticleData;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.pratique.TenueLaine;
import net.mcreator.lemopemod.item.BoussoleArenesItem;
import net.mcreator.lemopemod.decouverte.Lieu;
import net.mcreator.lemopemod.decouverte.Decouverte;

import java.util.UUID;
import java.util.Map;
import java.util.HashMap;

/** Les pouvoirs du voyageur au lotus, piece par piece. Le vol plane lui-meme est dans client/CapeDePetales.java : c'est le joueur qui se deplace. */
@Mod.EventBusSubscriber
public final class PasDuVoyageur {
	/** Chapeau : tics accroupi le nez en l'air, repos, portee et pas de la recherche (blocs), duree du vol du petale. */
	private static final int GESTE = 25, REPOS = 400, PORTEE = 5000, PAS = 64, VOL = 50;
	/** Sans jambieres, puis avec : une valeur que rien d'autre n'utilise, pour savoir si c'est nous qui l'avons mise. */
	private static final float PAS_NORMAL = 0.6F, GRAND_PAS = 1.03F;
	/** Au-dela de cette distance, un monstre ordinaire ne remarque pas un voyageur. */
	private static final double DISCRET = 7;

	private static final class Etat {
		double y;
		int geste;
		/** Le petale en vol : depart, direction et tics deja passes. */
		Vector3d depart, vers;
		int vol;
	}

	private static final Map<UUID, Etat> ETATS = new HashMap<>();

	private PasDuVoyageur() {
	}

	@SubscribeEvent
	public static void marcher(TickEvent.PlayerTickEvent event) {
		PlayerEntity p = event.player;
		if (event.phase != TickEvent.Phase.END)
			return;
		enjamber(p);
		if (!(p instanceof ServerPlayerEntity) || !p.isAlive() || p.isSpectator())
			return;
		ServerPlayerEntity s = (ServerPlayerEntity) p;
		Etat e = ETATS.computeIfAbsent(p.getUniqueID(), k -> new Etat());
		// en vol plane on descend doucement : la chute ne compte pas
		if (Voyageur.porte(p, EquipmentSlotType.CHEST) && p.getPosY() - e.y > -0.3)
			p.fallDistance = 0;
		e.y = p.getPosY();
		if (Voyageur.porte(p, EquipmentSlotType.FEET))
			feuilles(s);
		if (e.vers != null)
			voler(s.getServerWorld(), e);
		if (Voyageur.porte(p, EquipmentSlotType.HEAD) && p.isSneaking() && p.rotationPitch < -55 && p.isOnGround()
				&& !p.getCooldownTracker().hasCooldown(Voyageur.chapeau)) {
			if (++e.geste == GESTE)
				eclairer(s, e);
		} else
			e.geste = 0;
	}

	@SubscribeEvent
	public static void depart(PlayerEvent.PlayerLoggedOutEvent event) {
		ETATS.remove(event.getPlayer().getUniqueID());
	}

	// ------------------------------------------------------------------ jambieres
	private static void enjamber(PlayerEntity p) {
		if (Voyageur.porte(p, EquipmentSlotType.LEGS) && !p.isSneaking()) {
			if (p.stepHeight < GRAND_PAS)
				p.stepHeight = GRAND_PAS;
		} else if (p.stepHeight == GRAND_PAS)
			p.stepHeight = PAS_NORMAL;
	}

	@SubscribeEvent
	public static void pietiner(BlockEvent.FarmlandTrampleEvent event) {
		if (event.getEntity() instanceof PlayerEntity && Voyageur.porte((PlayerEntity) event.getEntity(), EquipmentSlotType.LEGS))
			event.setCanceled(true);
	}

	// ------------------------------------------------------------------ bottes
	private static void feuilles(ServerPlayerEntity p) {
		if (p.isSneaking() || p.isPassenger() || p.abilities.isFlying || p.isElytraFlying() || p.areEyesInFluid(net.minecraft.tags.FluidTags.WATER))
			return;
		ServerWorld w = p.getServerWorld();
		boolean nage = p.isInWater();
		// marcher, atterrir (la feuille est un ou deux blocs plus bas), ou nager en surface : les feuilles poussent autour pour remonter
		int haut = MathHelper.floor(p.getPosY() + 0.01) + (nage ? 1 : 0);
		for (int bas = 0; bas <= (nage ? 0 : 2); bas++) {
			BlockPos c = new BlockPos(p.getPosX(), haut - bas, p.getPosZ());
			boolean pousse = false;
			for (int dx = -2; dx <= 2; dx++)
				for (int dz = -2; dz <= 2; dz++) {
					BlockPos q = c.add(dx, 0, dz);
					if (dx * dx + dz * dz > 5 || !FeuilleVoyageuse.possible(w, q) || !w.isBlockModifiable(p, q)
							|| nage && p.getBoundingBox().intersects(q.getX(), q.getY(), q.getZ(), q.getX() + 1, q.getY() + 1, q.getZ() + 1))
						continue;
					FeuilleVoyageuse.pousser(w, q);
					pousse = true;
				}
			if (pousse) {
				w.playSound(null, c, SoundEvents.BLOCK_LILY_PAD_PLACE, SoundCategory.PLAYERS, 0.25F, 1.1F + w.rand.nextFloat() * 0.3F);
				return;
			}
		}
	}

	// ------------------------------------------------------------------ chapeau
	private static void eclairer(ServerPlayerEntity p, Etat e) {
		p.getCooldownTracker().setCooldown(Voyageur.chapeau, REPOS);
		ServerWorld w = p.getServerWorld();
		BlockPos ici = p.getPosition(), but = null;
		Lieu lieu = null;
		for (int r = 1; r <= PORTEE / PAS && but == null; r++)
			for (int i = -r; i <= r && but == null; i++)
				for (int j = -r; j <= r; j += Math.abs(i) == r ? 1 : 2 * r) {
					BlockPos q = ici.add(i * PAS, 0, j * PAS);
					ResourceLocation id = w.getBiome(q).getRegistryName();
					Lieu l = id != null && "lemopemodv2".equals(id.getNamespace()) ? Lieu.de(id.getPath()) : null;
					if (l != null && !Decouverte.connait(p, l)) {
						but = q;
						lieu = l;
						break;
					}
				}
		w.playSound(null, ici, SoundEvents.BLOCK_BEEHIVE_EXIT, SoundCategory.PLAYERS, 0.8F, 1.5F);
		e.depart = p.getEyePosition(1).add(0, 0.6, 0);
		e.vol = 0;
		if (but == null) {
			e.vers = new Vector3d(0, 0.2, 0);
			dire(p, "Le pétale monte, tourne, et revient. Tu connais toutes les terres d'ici.");
			return;
		}
		double dx = but.getX() - p.getPosX(), dz = but.getZ() - p.getPosZ(), loin = Math.sqrt(dx * dx + dz * dz);
		e.vers = new Vector3d(dx / loin * 0.7, 0.05, dz / loin * 0.7);
		dire(p, "Le pétale file vers une terre inconnue : " + BoussoleArenesItem.direction(ici, but) + ", environ " + Math.round(loin / 50) * 50 + " blocs. "
				+ TextFormatting.ITALIC + "« " + lieu.phrase + ". »");
	}

	private static void dire(ServerPlayerEntity p, String texte) {
		p.sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + texte), false);
	}

	/** Le petale s'en va en se balancant, suivi d'une trainee de petales. */
	private static void voler(ServerWorld w, Etat e) {
		double t = e.vol++;
		Vector3d q = e.depart.add(e.vers.scale(t)).add(Math.sin(t * 0.35) * 0.35, Math.sin(t * 0.22) * 0.4, Math.cos(t * 0.35) * 0.35);
		w.spawnParticle(new ItemParticleData(ParticleTypes.ITEM, new ItemStack(Samourai.coeur)), q.x, q.y, q.z, 3, 0.08, 0.08, 0.08, 0.01);
		w.spawnParticle(ParticleTypes.END_ROD, q.x, q.y, q.z, 1, 0, 0, 0, 0);
		if (e.vol >= VOL)
			e.vers = null;
	}

	// ------------------------------------------------------------------ les quatre pieces : discretion
	@SubscribeEvent
	public static void remarquer(LivingSetAttackTargetEvent event) {
		Entity m = event.getEntity();
		if (!(event.getTarget() instanceof PlayerEntity) || !(m instanceof MobEntity) || m.world.isRemote)
			return;
		PlayerEntity p = (PlayerEntity) event.getTarget();
		// qui frappe un monstre se fait remarquer ; les boss voient tout
		if (Voyageur.complete(p) && ((MobEntity) m).getRevengeTarget() != p && AbriLotus.petit((MobEntity) m) && m.getDistanceSq(p) > DISCRET * DISCRET)
			TenueLaine.oublier((MobEntity) m);
	}
}
