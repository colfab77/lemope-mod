package net.mcreator.lemopemod.outils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.mcreator.lemopemod.block.NoixdecocoblocBlock;
import net.mcreator.lemopemod.block.CocotierLogBlock;
import net.mcreator.lemopemod.block.CocotierLeavesBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

/**
 * Abattage des arbres : quand un joueur coupe une buche et que le reste du tronc ne touche plus le sol,
 * l'arbre se defait de bas en haut (buches puis feuilles), et tout tombe au pied de l'arbre.
 *
 * La hache ne s'use que pour les buches coupees a la main : ce qui tombe tout seul ne compte pas (choix du proprietaire).
 *
 * Garde-fous :
 * - accroupi (Maj), on coupe une seule buche comme avant ;
 * - il faut des feuilles naturelles (pas posees par un joueur) : les maisons en rondins ne s'effondrent pas ;
 * - un morceau qui touche encore un bloc solide (terre, pierre...) par en dessous reste en place ;
 * - au-dela de 600 buches, on ne fait rien (structure geante).
 */
@Mod.EventBusSubscriber
public final class Abattage {
	private static final int MAX_BUCHES = 600;
	private static final int MAX_FEUILLES = 6000;
	private static final int PORTEE_FEUILLES = 7;

	/** Buches du mod qui ne sont pas dans le tag minecraft:logs. */
	private static final Set<String> BUCHES_DU_MOD = new HashSet<>(Arrays.asList("cerisier_log", "cerisier_wood", "cocotier_log", "cocotier_wood",
			"blackdeathlog", "blackdeathwood_wood"));

	private Abattage() {
	}

	public static boolean estBuche(BlockState s) {
		if (s.isIn(BlockTags.LOGS))
			return true;
		ResourceLocation id = s.getBlock().getRegistryName();
		return id != null && "lemopemodv2".equals(id.getNamespace()) && BUCHES_DU_MOD.contains(id.getPath());
	}

	static boolean estFeuille(BlockState s) {
		return s.getBlock() instanceof LeavesBlock || s.isIn(BlockTags.LEAVES) || estPalme(s);
	}

	/** Palmes et noix du cocotier : ce ne sont pas de vraies feuilles de Minecraft, et elles se touchent aussi en diagonale. */
	static boolean estPalme(BlockState s) {
		return s.getBlock() == CocotierLeavesBlock.block || s.getBlock() == NoixdecocoblocBlock.block;
	}

	/** Feuille poussee naturellement (pas posee a la main). */
	public static boolean estFeuilleNaturelle(BlockState s) {
		if (!estFeuille(s))
			return false;
		if (s.getBlock() == CocotierLeavesBlock.block)
			return !s.get(CocotierLeavesBlock.CustomBlock.POSEE);
		return !s.hasProperty(LeavesBlock.PERSISTENT) || !s.get(LeavesBlock.PERSISTENT);
	}

	@SubscribeEvent
	public static void onCoupe(BlockEvent.BreakEvent event) {
		if (!(event.getWorld() instanceof ServerWorld))
			return;
		final PlayerEntity joueur = event.getPlayer();
		if (joueur == null || joueur.isSneaking())
			return;
		if (!estBuche(event.getState()))
			return;
		final ServerWorld sw = (ServerWorld) event.getWorld();
		final BlockPos coupe = event.getPos().toImmutable();
		// Un tick plus tard : la buche coupee a disparu (si un autre mod n'a pas annule la coupe).
		Differe.plusTard(sw, 1, new Runnable() {
			@Override
			public void run() {
				if (estBuche(sw.getBlockState(coupe)))
					return;
				abattre(sw, coupe, joueur);
			}
		});
	}

	private static void abattre(ServerWorld sw, BlockPos coupe, PlayerEntity joueur) {
		Set<BlockPos> vus = new HashSet<>();
		for (int dx = -1; dx <= 1; dx++)
			for (int dy = -1; dy <= 1; dy++)
				for (int dz = -1; dz <= 1; dz++) {
					BlockPos depart = coupe.add(dx, dy, dz);
					if (vus.contains(depart) || !sw.isBlockLoaded(depart) || !estBuche(sw.getBlockState(depart)))
						continue;
					List<BlockPos> morceau = relies(sw, depart, vus);
					if (morceau == null || touche(sw, morceau))
						continue;
					List<BlockPos> feuilles = feuillesQuiTombent(sw, morceau);
					if (feuilles == null)
						continue; // pas de feuilles naturelles : une construction, on n'y touche pas
					faireTomber(sw, coupe, morceau, feuilles, joueur);
				}
	}

	/** Un arbre entier, encore debout : {ses buches, ses feuilles} ; null si ce n'est pas un vrai arbre (les compagnons s'en servent). */
	@SuppressWarnings("unchecked")
	public static List<BlockPos>[] arbre(ServerWorld sw, BlockPos pied) {
		List<BlockPos> buches = relies(sw, pied, new HashSet<>());
		List<BlockPos> feuilles = buches == null ? null : feuillesQuiTombent(sw, buches);
		if (feuilles == null)
			return null;
		buches.sort((a, b) -> Integer.compare(a.getY(), b.getY()));
		return new List[]{buches, feuilles};
	}

	/** Toutes les buches reliees (y compris en diagonale) ; null si c'est trop grand. */
	private static List<BlockPos> relies(ServerWorld sw, BlockPos depart, Set<BlockPos> vus) {
		List<BlockPos> res = new ArrayList<>();
		ArrayDeque<BlockPos> file = new ArrayDeque<>();
		file.add(depart);
		vus.add(depart);
		boolean tropGrand = false;
		while (!file.isEmpty()) {
			BlockPos p = file.poll();
			res.add(p);
			if (res.size() > MAX_BUCHES) {
				tropGrand = true;
				continue; // on vide quand meme pour marquer "vus"
			}
			for (int dx = -1; dx <= 1; dx++)
				for (int dy = -1; dy <= 1; dy++)
					for (int dz = -1; dz <= 1; dz++) {
						if (dx == 0 && dy == 0 && dz == 0)
							continue;
						BlockPos q = p.add(dx, dy, dz);
						if (vus.contains(q) || !sw.isBlockLoaded(q))
							continue;
						if (estBuche(sw.getBlockState(q))) {
							vus.add(q);
							file.add(q);
						}
					}
			if (res.size() > MAX_BUCHES * 4)
				return null;
		}
		return tropGrand ? null : res;
	}

	/** Le morceau repose-t-il encore sur quelque chose de solide (terre, pierre...) ? */
	private static boolean touche(ServerWorld sw, List<BlockPos> morceau) {
		for (BlockPos p : morceau) {
			BlockPos b = p.down();
			BlockState s = sw.getBlockState(b);
			if (s.isAir(sw, b) || estBuche(s) || estFeuille(s))
				continue;
			if (s.getMaterial().blocksMovement())
				return true;
		}
		return false;
	}

	/**
	 * Les feuilles naturelles qui ne tiennent qu'a ce morceau (comme en vanilla : une feuille vit si une buche
	 * est a 6 pas ou moins). Renvoie null s'il n'y a aucune feuille naturelle autour.
	 */
	private static List<BlockPos> feuillesQuiTombent(ServerWorld sw, List<BlockPos> morceau) {
		Set<BlockPos> tronc = new HashSet<>(morceau);
		Map<BlockPos, Integer> dist = new HashMap<>();
		ArrayDeque<BlockPos> file = new ArrayDeque<>();
		Set<BlockPos> autresBuches = new HashSet<>();
		for (BlockPos p : morceau)
			for (BlockPos q : voisins(sw, p))
				if (!dist.containsKey(q) && sw.isBlockLoaded(q) && estFeuilleNaturelle(sw.getBlockState(q))) {
					dist.put(q, 1);
					file.add(q);
				}
		if (dist.isEmpty())
			return null;
		while (!file.isEmpty() && dist.size() < MAX_FEUILLES) {
			BlockPos p = file.poll();
			int d = dist.get(p);
			for (BlockPos q : voisins(sw, p)) {
				if (dist.containsKey(q) || tronc.contains(q) || !sw.isBlockLoaded(q))
					continue;
				BlockState s = sw.getBlockState(q);
				if (estBuche(s)) {
					autresBuches.add(q);
				} else if (d < PORTEE_FEUILLES && estFeuilleNaturelle(s)) {
					dist.put(q, d + 1);
					file.add(q);
				}
			}
		}
		// Les feuilles encore tenues par un autre arbre (a 6 pas ou moins d'une autre buche) restent.
		Map<BlockPos, Integer> tenues = new HashMap<>();
		ArrayDeque<BlockPos> f2 = new ArrayDeque<>();
		for (BlockPos b : autresBuches)
			for (BlockPos q : voisins(sw, b))
				if (dist.containsKey(q) && !tenues.containsKey(q)) {
					tenues.put(q, 1);
					f2.add(q);
				}
		while (!f2.isEmpty()) {
			BlockPos p = f2.poll();
			int d = tenues.get(p);
			if (d >= 6)
				continue;
			for (BlockPos q : voisins(sw, p))
				if (dist.containsKey(q) && !tenues.containsKey(q)) {
					tenues.put(q, d + 1);
					f2.add(q);
				}
		}
		List<BlockPos> res = new ArrayList<>();
		for (Map.Entry<BlockPos, Integer> e : dist.entrySet())
			if (e.getValue() <= 6 && !tenues.containsKey(e.getKey()))
				res.add(e.getKey());
		return res;
	}

	private static BlockPos[] voisins(ServerWorld sw, BlockPos p) {
		BlockState s = sw.getBlockState(p);
		if (estPalme(s) || s.getBlock() == CocotierLogBlock.block) { // cocotier : les 26 voisins
			BlockPos[] l = new BlockPos[26];
			int n = 0;
			for (int dx = -1; dx <= 1; dx++)
				for (int dy = -1; dy <= 1; dy++)
					for (int dz = -1; dz <= 1; dz++)
						if (dx != 0 || dy != 0 || dz != 0)
							l[n++] = p.add(dx, dy, dz);
			return l;
		}
		return new BlockPos[] { p.up(), p.down(), p.north(), p.south(), p.east(), p.west() };
	}

	private static void faireTomber(final ServerWorld sw, final BlockPos coupe, List<BlockPos> morceau, List<BlockPos> feuilles, final PlayerEntity joueur) {
		final boolean creatif = joueur.abilities.isCreativeMode;
		sw.playSound(null, coupe, SoundEvents.BLOCK_WOOD_BREAK, SoundCategory.BLOCKS, 1.2f, 0.5f);

		// Buches : de bas en haut, une couche par tick.
		List<BlockPos> buches = new ArrayList<>(morceau);
		Collections.sort(buches, (a, b) -> Integer.compare(a.getY(), b.getY()));
		int base = buches.get(0).getY();
		int haut = base;
		for (final BlockPos p : buches) {
			haut = Math.max(haut, p.getY());
			Differe.plusTard(sw, 2 + (p.getY() - base), new Runnable() {
				@Override
				public void run() {
					BlockState s = sw.getBlockState(p);
					if (!estBuche(s))
						return;
					casser(sw, p, s, coupe, creatif);
					if (!creatif)
						joueur.addExhaustion(0.005f);
				}
			});
		}
		final int fin = 2 + (haut - base);
		Differe.plusTard(sw, fin + 1, new Runnable() {
			@Override
			public void run() {
				sw.playSound(null, coupe, SoundEvents.ENTITY_GENERIC_BIG_FALL, SoundCategory.BLOCKS, 1.0f, 0.6f);
			}
		});

		// Feuilles : juste apres, du haut vers le bas, par paquets.
		List<BlockPos> f = new ArrayList<>(feuilles);
		Collections.sort(f, (a, b) -> Integer.compare(b.getY(), a.getY()));
		for (int i = 0; i < f.size(); i++) {
			final BlockPos p = f.get(i);
			Differe.plusTard(sw, fin + 2 + i / 24, new Runnable() {
				@Override
				public void run() {
					BlockState s = sw.getBlockState(p);
					if (!estFeuilleNaturelle(s))
						return;
					casser(sw, p, s, coupe, creatif);
				}
			});
		}
	}

	/** Casse le bloc avec ses particules ; ce qu'il donne tombe au pied de l'arbre. */
	private static void casser(ServerWorld sw, BlockPos p, BlockState s, BlockPos coupe, boolean creatif) {
		if (!sw.isBlockLoaded(p))
			return;
		sw.playEvent(2001, p, Block.getStateId(s));
		if (!creatif) {
			List<ItemStack> drops = Block.getDrops(s, sw, p, sw.getTileEntity(p));
			for (ItemStack it : drops)
				Block.spawnAsEntity(sw, coupe, it);
		}
		sw.setBlockState(p, Blocks.AIR.getDefaultState(), 3);
	}
}
