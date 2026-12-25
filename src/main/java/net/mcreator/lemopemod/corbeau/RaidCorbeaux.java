package net.mcreator.lemopemod.corbeau;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.GameRules;
import net.minecraft.world.Difficulty;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.RegistryKey;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;

import net.minecraft.entity.player.PlayerEntity;
import net.mcreator.lemopemod.equilibre.Puissance;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;

/**
 * Les raids des corbeaux pillards : dans Arcanum Mortem seulement, une bande arrive par le ciel sur un joueur a l'air libre.
 * Environ un raid par heure de jeu et par joueur ; apres trois minutes, les survivants repartent en fumee.
 * Ils laissent les debutants tranquilles : aucun raid avant d'avoir porte une armure meilleure que le fer (voir {@link #PRET}).
 * Un raid s'annonce {@link #ANNONCE} ticks avant d'arriver ; qui se met sous un toit a temps y echappe.
 */
@Mod.EventBusSubscriber
public final class RaidCorbeaux {
	static final RegistryKey<World> DIMENSION = RegistryKey.getOrCreateKey(Registry.WORLD_KEY, new ResourceLocation("lemopemodv2", "arcanum_mortem"));
	private static final String PROCHAIN = "lemope_raid_corbeaux";
	private static final int HEURE = 20 * 60 * 60, DUREE = 20 * 60 * 3, LOIN = 40, ANNONCE = 20 * 15;
	/** Memoire du joueur : l'heure d'arrivee du raid annonce. */
	private static final String ARRIVEE = "lemope_raid_arrivee";
	/** Memoire gardee apres la mort : ce joueur a deja porte de quoi se defendre. Le fer et l'armure papillon valent 1, le diamant 2. */
	private static final String PRET = "lemope_raid_pret";
	private static final double ARMURE_VOULUE = 1.5;

	private RaidCorbeaux() {
	}

	@SubscribeEvent
	public static void tic(TickEvent.WorldTickEvent e) {
		if (e.phase != TickEvent.Phase.END || !(e.world instanceof ServerWorld) || e.world.getGameTime() % 20 != 0 || e.world.getDimensionKey() != DIMENSION
				|| !e.world.getGameRules().getBoolean(GameRules.DO_MOB_SPAWNING))
			return;
		ServerWorld w = (ServerWorld) e.world;
		long maintenant = w.getGameTime();
		for (ServerPlayerEntity j : new ArrayList<>(w.getPlayers())) {
			CompoundNBT memoire = j.getPersistentData();
			if (memoire.contains(ARRIVEE))
				attendre(w, j, memoire, maintenant);
			if (maintenant % 600 != 0 || !pret(j))
				continue;
			if (!memoire.contains(PROCHAIN))
				memoire.putLong(PROCHAIN, maintenant + HEURE / 3);
			// une fois l'heure passee, il arrive a un moment imprevu
			if (maintenant >= memoire.getLong(PROCHAIN) && w.rand.nextInt(6) == 0)
				lancer(w, j);
		}
	}

	private static boolean pret(ServerPlayerEntity j) {
		CompoundNBT racine = j.getPersistentData();
		CompoundNBT garde = racine.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		if (garde.getBoolean(PRET))
			return true;
		if (Puissance.niveauPorte(j) < ARMURE_VOULUE)
			return false;
		garde.putBoolean(PRET, true);
		racine.put(PlayerEntity.PERSISTED_NBT_TAG, garde);
		return true;
	}

	private static boolean possible(ServerWorld w, ServerPlayerEntity j) {
		return w.getDimensionKey() == DIMENSION && w.getDifficulty() != Difficulty.PEACEFUL && j.isAlive() && !j.isCreative() && !j.isSpectator()
				&& w.canSeeSky(j.getPosition().up());
	}

	private static void dire(ServerPlayerEntity j, String texte) {
		j.sendMessage(new StringTextComponent(texte), net.minecraft.util.Util.DUMMY_UUID);
	}

	/** Annonce un raid a ce joueur ; faux si ce n'est pas possible ici (grotte, mode paisible ou creatif, autre dimension) ou s'il y en a deja un. */
	static boolean lancer(ServerWorld w, ServerPlayerEntity j) {
		CompoundNBT memoire = j.getPersistentData();
		long maintenant = w.getGameTime();
		if (memoire.contains(ARRIVEE) || !possible(w, j))
			return false;
		memoire.putLong(ARRIVEE, maintenant + ANNONCE);
		memoire.putLong(PROCHAIN, maintenant + HEURE * 3 / 4 + w.rand.nextInt(HEURE / 2));
		dire(j, TextFormatting.DARK_PURPLE + "Des croassements dans le ciel… " + TextFormatting.RED + "Les corbeaux pillards arrivent dans "
				+ ANNONCE / 20 + " secondes ! " + TextFormatting.GRAY + "Prépare-toi, ou cache-toi sous un toit.");
		w.playSound(null, j.getPosition(), SoundEvents.ENTITY_PARROT_AMBIENT, SoundCategory.HOSTILE, 3F, 0.5F);
		return true;
	}

	/** Une fois par seconde entre l'annonce et l'arrivee. */
	private static void attendre(ServerWorld w, ServerPlayerEntity j, CompoundNBT memoire, long maintenant) {
		long reste = memoire.getLong(ARRIVEE) - maintenant;
		if (reste > 0) {
			j.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Raid des corbeaux dans " + (reste + 19) / 20 + " s"), true);
			if (reste / 20 % 3 == 0)
				w.playSound(null, j.getPosition(), SoundEvents.ENTITY_PARROT_AMBIENT, SoundCategory.HOSTILE, 3F, 0.5F);
			return;
		}
		memoire.remove(ARRIVEE);
		if (reste < -100) // il avait quitte la dimension ou la partie entre-temps
			return;
		if (!possible(w, j) || !debarquer(w, j)) {
			memoire.putLong(PROCHAIN, maintenant + HEURE / 4);
			dire(j, TextFormatting.GRAY + "Les corbeaux tournent un moment, puis perdent ta trace.");
		}
	}

	private static boolean debarquer(ServerWorld w, ServerPlayerEntity j) {
		Random r = w.rand;
		List<EntityType<? extends PillardEntity>> bande = new ArrayList<>();
		bande.add(CorbeauxPeuple.harponneur);
		bande.add(CorbeauxPeuple.rodeur);
		if (w.getDifficulty() != Difficulty.EASY)
			bande.add(r.nextBoolean() ? CorbeauxPeuple.rodeur : CorbeauxPeuple.enfumeuse);
		if (r.nextInt(5) == 0)
			bande.add(CorbeauxPeuple.roi);
		else if (w.getDifficulty() == Difficulty.HARD)
			bande.add(CorbeauxPeuple.harponneur);
		if (arriver(w, j, bande) == 0)
			return false;
		dire(j, TextFormatting.RED + "Les corbeaux pillards sont là !");
		w.playSound(null, j.getPosition(), SoundEvents.EVENT_RAID_HORN, SoundCategory.HOSTILE, 8F, 0.7F);
		return true;
	}

	/** Deux harponneurs viennent au secours de leur roi. */
	static void renfort(ServerWorld w, PillardEntity roi, LivingEntity cible) {
		List<EntityType<? extends PillardEntity>> bande = new ArrayList<>();
		bande.add(CorbeauxPeuple.harponneur);
		bande.add(CorbeauxPeuple.harponneur);
		arriver(w, cible, bande);
	}

	/** La bande apparait en vol, cote a cote, et fonce sur la cible. Rend le nombre de pillards arrives. */
	private static int arriver(ServerWorld w, LivingEntity cible, List<EntityType<? extends PillardEntity>> bande) {
		double a = w.rand.nextDouble() * Math.PI * 2;
		int n = 0;
		for (int i = 0; i < bande.size(); i++) {
			double b = a + (i - (bande.size() - 1) / 2.0) * 0.28;
			double x = cible.getPosX() + Math.cos(b) * LOIN, z = cible.getPosZ() + Math.sin(b) * LOIN;
			BlockPos pos = new BlockPos(x, cible.getPosY(), z);
			if (!w.isBlockLoaded(pos) || !w.getWorldBorder().contains(pos))
				continue;
			PillardEntity p = bande.get(i).create(w);
			if (p == null)
				continue;
			double y = Math.max(cible.getPosY() + 14, w.getHeight(Heightmap.Type.MOTION_BLOCKING, pos).getY() + 6) + i % 2 * 3;
			float lacet = (float) Math.toDegrees(Math.atan2(cible.getPosZ() - z, cible.getPosX() - x)) - 90F;
			p.setLocationAndAngles(x, Math.min(y, w.getHeight() - 6), z, lacet, 0F);
			p.onInitialSpawn(w, w.getDifficultyForLocation(pos), SpawnReason.PATROL, null, null);
			if (p.mettreEnSelle(w, w.getDifficultyForLocation(pos)) == null)
				continue;
			w.addEntity(p);
			p.entrerEnRaid(cible, DUREE);
			n++;
		}
		return n;
	}
}
