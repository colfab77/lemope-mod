package net.mcreator.lemopemod.guilde;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.Event;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.Entity;
import net.minecraft.command.Commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;

/**
 * La Grande Guilde : rang de l'aventurier (F a SS+), points de guilde, voyage vers la dimension de la guilde
 * (un espace hors du temps) et protection de cette dimension.
 * Les donnees sont gardees dans le joueur (elles survivent a la mort).
 */
@Mod.EventBusSubscriber
public final class Guilde {
	public static final RegistryKey<World> DIMENSION = RegistryKey.getOrCreateKey(Registry.WORLD_KEY,
			new ResourceLocation("lemopemodv2:grande_guilde"));
	/** Les rangs, du plus bas au plus haut. Jamais « SS » seul. */
	public static final String[] RANGS = {"F", "E", "D", "C", "B", "A", "S", "SS+"};
	/** Points de guilde pour atteindre chaque rang. Pour l'instant on monte par les points jusqu'au rang D. */
	public static final int[] SEUILS = {0, 60, 200};
	/** Couleurs des rangs (cartes, affiches). */
	public static final int[] COULEURS = {0xFF9A9A9A, 0xFF7FBF5A, 0xFF4FA3D9, 0xFFB46CE0, 0xFFE0A030, 0xFFE05A3A, 0xFFFFD84A, 0xFFFF4AD8};
	/** Point d'arrivee dans la salle de la guilde. */
	public static final double ARRIVEE_X = 0.5, ARRIVEE_Y = 65, ARRIVEE_Z = 7.5;

	private static final String CLE = "lemope_guilde";

	private Guilde() {
	}

	// ---------------------------------------------------------------- donnees du joueur

	public static CompoundNBT donnees(PlayerEntity p) {
		CompoundNBT root = p.getPersistentData();
		if (!root.contains(PlayerEntity.PERSISTED_NBT_TAG))
			root.put(PlayerEntity.PERSISTED_NBT_TAG, new CompoundNBT());
		CompoundNBT pers = root.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		if (!pers.contains(CLE))
			pers.put(CLE, new CompoundNBT());
		return pers.getCompound(CLE);
	}

	public static int indexRang(String r) {
		for (int i = 0; i < RANGS.length; i++)
			if (RANGS[i].equalsIgnoreCase(r))
				return i;
		return 0;
	}

	public static int niveau(PlayerEntity p) {
		return Math.max(0, Math.min(RANGS.length - 1, donnees(p).getInt("rang")));
	}

	public static String rang(PlayerEntity p) {
		return RANGS[niveau(p)];
	}

	public static int points(PlayerEntity p) {
		return donnees(p).getInt("points");
	}

	/** On peut prendre une affiche de son rang ou du rang juste au-dessus (comme dans les guildes des isekai). */
	public static boolean peutPrendre(PlayerEntity p, String rangAffiche) {
		return indexRang(rangAffiche) <= niveau(p) + 1;
	}

	/** Points pour le rang suivant, ou -1 si le rang suivant ne s'obtient pas encore par les points. */
	public static int seuilSuivant(PlayerEntity p) {
		int n = niveau(p) + 1;
		return n < SEUILS.length ? SEUILS[n] : -1;
	}

	public static void ajouterPoints(ServerPlayerEntity p, int n) {
		CompoundNBT d = donnees(p);
		d.putInt("points", d.getInt("points") + n);
		d.putInt("quetes", d.getInt("quetes") + 1);
		p.sendStatusMessage(new StringTextComponent(TextFormatting.AQUA + "+" + n + " points de guilde"), false);
		while (niveau(p) + 1 < SEUILS.length && d.getInt("points") >= SEUILS[niveau(p) + 1])
			monter(p);
	}

	private static void monter(ServerPlayerEntity p) {
		CompoundNBT d = donnees(p);
		d.putInt("rang", niveau(p) + 1);
		String r = rang(p);
		p.sendMessage(new StringTextComponent(TextFormatting.GOLD + "✦ Ta carte d'aventurier brille : tu passes au " + TextFormatting.YELLOW + "rang " + r
				+ TextFormatting.GOLD + " ! ✦"), p.getUniqueID());
		if (niveau(p) + 1 >= SEUILS.length)
			p.sendMessage(new StringTextComponent(TextFormatting.GRAY + "Les rangs suivants s'obtiendront plus tard (donjon, butin rapporté)."),
					p.getUniqueID());
		p.world.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1f, 1.2f);
		if (p.world instanceof ServerWorld)
			((ServerWorld) p.world).spawnParticle(ParticleTypes.TOTEM_OF_UNDYING, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 60, 0.6, 0.9, 0.6, 0.3);
	}

	// ---------------------------------------------------------------- voyage

	public static boolean dansLaGuilde(World w) {
		return w.getDimensionKey() == DIMENSION;
	}

	/** Aller a la Grande Guilde, ou en revenir (a l'endroit d'ou l'on etait parti). */
	public static void voyager(ServerPlayerEntity p) {
		CompoundNBT d = donnees(p);
		if (dansLaGuilde(p.world)) {
			ServerWorld cible = null;
			if (d.contains("retour")) {
				CompoundNBT r = d.getCompound("retour");
				cible = p.getServer().getWorld(RegistryKey.getOrCreateKey(Registry.WORLD_KEY, new ResourceLocation(r.getString("dim"))));
				if (cible != null) {
					effet(p);
					p.teleport(cible, r.getDouble("x"), r.getDouble("y"), r.getDouble("z"), r.getFloat("yaw"), p.rotationPitch);
					arrivee(p, "Tu quittes la Grande Guilde.");
					return;
				}
			}
			cible = p.getServer().getWorld(World.OVERWORLD);
			effet(p);
			p.teleport(cible, cible.getWorldInfo().getSpawnX() + 0.5, cible.getHeight(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING,
					cible.getWorldInfo().getSpawnX(), cible.getWorldInfo().getSpawnZ()) + 0.1, cible.getWorldInfo().getSpawnZ() + 0.5, p.rotationYaw, p.rotationPitch);
			arrivee(p, "Tu quittes la Grande Guilde.");
			return;
		}
		ServerWorld guilde = p.getServer().getWorld(DIMENSION);
		if (guilde == null) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "La Grande Guilde est introuvable."), true);
			return;
		}
		CompoundNBT r = new CompoundNBT();
		r.putDouble("x", p.getPosX());
		r.putDouble("y", p.getPosY());
		r.putDouble("z", p.getPosZ());
		r.putFloat("yaw", p.rotationYaw);
		r.putString("dim", p.world.getDimensionKey().getLocation().toString());
		d.put("retour", r);
		GrandeGuildeConstruction.verifier(guilde);
		effet(p);
		p.teleport(guilde, ARRIVEE_X, ARRIVEE_Y, ARRIVEE_Z, 180f, 0f);
		GrandeGuildeConstruction.verifierMaitresse(guilde);
		arrivee(p, "Bienvenue à la Grande Guilde.");
	}

	private static void effet(ServerPlayerEntity p) {
		((ServerWorld) p.world).spawnParticle(ParticleTypes.ENCHANT, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 60, 0.5, 1, 0.5, 0.6);
	}

	private static void arrivee(ServerPlayerEntity p, String message) {
		p.fallDistance = 0;
		p.world.playSound(null, p.getPosition(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.6f, 1.6f);
		((ServerWorld) p.world).spawnParticle(ParticleTypes.END_ROD, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 30, 0.5, 1, 0.5, 0.05);
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + message), true);
	}

	// ---------------------------------------------------------------- protection de la dimension

	private static boolean protege(PlayerEntity p) {
		return p != null && !p.isCreative() && dansLaGuilde(p.world);
	}

	@SubscribeEvent
	public static void onCasser(BlockEvent.BreakEvent e) {
		if (protege(e.getPlayer())) {
			e.setCanceled(true);
			e.getPlayer().sendStatusMessage(new StringTextComponent(TextFormatting.RED + "On ne casse rien dans la Grande Guilde."), true);
		}
	}

	@SubscribeEvent
	public static void onPoser(BlockEvent.EntityPlaceEvent e) {
		Entity en = e.getEntity();
		if (en instanceof PlayerEntity && protege((PlayerEntity) en))
			e.setCanceled(true);
	}

	@SubscribeEvent
	public static void onExplosion(ExplosionEvent.Detonate e) {
		if (dansLaGuilde(e.getWorld()))
			e.getAffectedBlocks().clear();
	}

	/** Aucun monstre ne vient dans la guilde. */
	@SubscribeEvent
	public static void onApparition(LivingSpawnEvent.CheckSpawn e) {
		if (e.getEntity() instanceof IMob && e.getEntity().world != null && dansLaGuilde(e.getEntity().world))
			e.setResult(Event.Result.DENY);
	}

	/** Hors du temps : on n'a ni faim ni blessure qui dure dans la guilde. */
	@SubscribeEvent
	public static void onTick(net.minecraftforge.event.TickEvent.PlayerTickEvent e) {
		if (e.phase != net.minecraftforge.event.TickEvent.Phase.END || e.player.world.isRemote() || e.player.ticksExisted % 40 != 0)
			return;
		if (dansLaGuilde(e.player.world)) {
			e.player.getFoodStats().addStats(1, 0.5f);
			if (e.player.getHealth() < e.player.getMaxHealth())
				e.player.heal(1f);
		}
	}

	@SubscribeEvent
	public static void onChangement(PlayerEvent.PlayerChangedDimensionEvent e) {
		if (e.getTo() == DIMENSION && e.getPlayer() instanceof ServerPlayerEntity) {
			ServerWorld w = ((ServerPlayerEntity) e.getPlayer()).getServerWorld();
			GrandeGuildeConstruction.verifier(w);
			GrandeGuildeConstruction.verifierMaitresse(w);
		}
	}

	// ---------------------------------------------------------------- commandes (op)

	@SubscribeEvent
	public static void onCommandes(RegisterCommandsEvent e) {
		e.getDispatcher().register(Commands.literal("guilde").requires(s -> s.hasPermissionLevel(2))
				.then(Commands.literal("aller").executes(ctx -> {
					voyager(ctx.getSource().asPlayer());
					return 1;
				})).then(Commands.literal("points").then(Commands.argument("n", IntegerArgumentType.integer(1, 100000)).executes(ctx -> {
					ajouterPoints(ctx.getSource().asPlayer(), IntegerArgumentType.getInteger(ctx, "n"));
					return 1;
				}))).then(Commands.literal("rang").then(Commands.argument("niveau", IntegerArgumentType.integer(0, RANGS.length - 1)).executes(ctx -> {
					ServerPlayerEntity p = ctx.getSource().asPlayer();
					donnees(p).putInt("rang", IntegerArgumentType.getInteger(ctx, "niveau"));
					p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Rang : " + rang(p)), false);
					return 1;
				}))).then(Commands.literal("reset").executes(ctx -> {
					ServerPlayerEntity p = ctx.getSource().asPlayer();
					CompoundNBT d = donnees(p);
					d.putInt("rang", 0);
					d.putInt("points", 0);
					d.putInt("quetes", 0);
					p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Carte d'aventurier remise au rang F."), false);
					return 1;
				})).then(Commands.literal("tableau").executes(ctx -> {
					net.mcreator.lemopemod.quete.QuetesServeur.envoyerTableau(ctx.getSource().asPlayer());
					return 1;
				})).then(Commands.literal("carte").executes(ctx -> {
					GuildeReseau.envoyerCarte(ctx.getSource().asPlayer());
					return 1;
				})).then(Commands.literal("frontieres").executes(ctx -> {
					Territoires.montrer(ctx.getSource().asPlayer());
					return 1;
				})).then(Commands.literal("batir").executes(ctx -> { // finit d'un coup les chantiers de sa cite
					ServerPlayerEntity p = ctx.getSource().asPlayer();
					Territoires.Cite c = Territoires.citeDe(p.getServer(), p.getUniqueID());
					int n = c == null || !c.dim.equals(p.world.getDimensionKey().getLocation().toString()) ? 0
							: net.mcreator.lemopemod.village.Chantiers.toutFinir(p.getServerWorld(), c);
					p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Chantiers finis : " + n), false);
					return n;
				})).then(Commands.literal("cite").then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("y", IntegerArgumentType.integer())
						.then(Commands.argument("z", IntegerArgumentType.integer()).executes(ctx -> {
							Territoires.ouvrir(ctx.getSource().asPlayer(), new net.minecraft.util.math.BlockPos(IntegerArgumentType.getInteger(ctx, "x"),
									IntegerArgumentType.getInteger(ctx, "y"), IntegerArgumentType.getInteger(ctx, "z")));
							return 1;
						}))))).then(Commands.literal("reconstruire").executes(ctx -> {
					ServerWorld g = ctx.getSource().getServer().getWorld(DIMENSION);
					if (g != null) {
						GrandeGuildeConstruction.construire(g);
						GrandeGuildeConstruction.verifierMaitresse(g);
					}
					return 1;
				})));
	}
}
