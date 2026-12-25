package net.mcreator.lemopemod.outils;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.player.BonemealEvent;

import net.minecraft.world.IWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Les cultures du mod (riz, mandragore, ortie, gingembre...) : chaque plante est une suite de blocs « nom_phase_0 », « nom_phase_1 »...
 * Cette classe leur donne le comportement d'une vraie culture :
 *  - elles poussent lentement (plus vite sur une terre labouree et humide) ;
 *  - la poudre d'os les fait avancer d'une phase ;
 *  - le squelette fermier et les autres outils savent les reconnaitre (phase suivante, plante mure, graine).
 */
@Mod.EventBusSubscriber
public final class Cultures {
	private Cultures() {
	}

	private static final Pattern PHASE = Pattern.compile("^(.*)(?:phase|stage)_(\\d+)$");
	/** nom de la plante -> blocs de ses phases, dans l'ordre. */
	private static Map<String, List<Block>> familles;
	/** graine (nom d'objet) -> premier bloc de la plante. */
	private static final String[][] GRAINES = {{"rizseed", "rizphase_0"}, {"mandragoreseed", "mandragorephase_0"}, {"menthegraine", "menthephase_0"},
			{"ortieseed", "ortiephase_0"}, {"chevrefeilleseed", "chevrefeillephase_0"}, {"fleuredeluneseed", "fleuredelunephase_0"},
			{"grainefleureetoile", "fleureetoilephase_0"}, {"grainedefleurededragon", "platedudragonphase_0"}, {"grainepicenlie", "picenliphase_0"},
			{"saladeseed", "saladestage_0"}, {"gingembre", "gingembrephase_0"}};

	/** Le pissenlit s'ecrit « picenliphase_0 » puis « piceliphase_1 » et « piceliphase_2 » : c'est la meme plante. */
	private static String plante(Matcher m) {
		return "piceli".equals(m.group(1)) ? "picenli" : m.group(1);
	}

	private static Map<String, List<Block>> familles() {
		if (familles == null) {
			Map<String, List<Block>> m = new HashMap<>();
			Map<String, Map<Integer, Block>> tmp = new HashMap<>();
			for (Block b : ForgeRegistries.BLOCKS.getValues()) {
				ResourceLocation id = b.getRegistryName();
				if (id == null || !"lemopemodv2".equals(id.getNamespace()))
					continue;
				Matcher mt = PHASE.matcher(id.getPath());
				if (mt.matches())
					tmp.computeIfAbsent(plante(mt), k -> new HashMap<>()).put(Integer.parseInt(mt.group(2)), b);
			}
			for (Map.Entry<String, Map<Integer, Block>> e : tmp.entrySet()) {
				List<Integer> cles = new ArrayList<>(e.getValue().keySet());
				java.util.Collections.sort(cles);
				List<Block> l = new ArrayList<>();
				for (int k : cles)
					l.add(e.getValue().get(k));
				m.put(e.getKey(), l);
			}
			familles = m;
		}
		return familles;
	}

	private static List<Block> famille(Block b) {
		ResourceLocation id = b.getRegistryName();
		if (id == null)
			return null;
		Matcher mt = PHASE.matcher(id.getPath());
		return mt.matches() ? familles().get(plante(mt)) : null;
	}

	/** Cette plante du mod est-elle une culture a phases ? */
	public static boolean estCulture(BlockState s) {
		return famille(s.getBlock()) != null;
	}

	/** La phase suivante, ou null si la plante est mure. */
	public static Block prochaine(Block b) {
		List<Block> l = famille(b);
		if (l == null)
			return null;
		int i = l.indexOf(b);
		return i >= 0 && i + 1 < l.size() ? l.get(i + 1) : null;
	}

	public static boolean estMure(BlockState s) {
		return estCulture(s) && prochaine(s.getBlock()) == null;
	}

	/** Plantes mures qu'on recolte en les cassant (les autres se recoltent par clic droit). */
	private static final java.util.Set<String> RECOLTABLES = new java.util.HashSet<>(java.util.Arrays.asList("chevrefeillephase_2",
			"fleuredelunephase_2", "gingembrephase_2", "mandragorephase_2", "menthephase_1", "ortiephase_2", "platedudragonphase_1", "rizphase_3", "saladestage_2", "piceliphase_2"));

	public static boolean recoltable(BlockState s) {
		ResourceLocation id = s.getBlock().getRegistryName();
		return id != null && "lemopemodv2".equals(id.getNamespace()) && RECOLTABLES.contains(id.getPath());
	}

	/** La premiere phase (apres une recolte, on replante). */
	public static Block premiere(Block b) {
		List<Block> l = famille(b);
		return l == null ? null : l.get(0);
	}

	/** Le bloc qu'on plante avec cette graine, ou null. */
	public static Block blocDeGraine(Item graine) {
		if (graine instanceof net.mcreator.lemopemod.agriculture.GraineItem)
			return ((net.mcreator.lemopemod.agriculture.GraineItem) graine).espece.bloc();
		ResourceLocation id = graine.getRegistryName();
		if (id == null || !"lemopemodv2".equals(id.getNamespace()))
			return null;
		for (String[] g : GRAINES)
			if (g[0].equals(id.getPath()))
				return ForgeRegistries.BLOCKS.getValue(new ResourceLocation("lemopemodv2", g[1]));
		return null;
	}

	/** Appele a chaque tick aleatoire d'une plante : vrai quand elle a le droit d'avancer d'une phase. */
	public static boolean pousse(IWorld w, BlockPos p) {
		// du semis a la recolte : environ 14 minutes, quel que soit le nombre de phases (avant : de 3 a 14 minutes selon la plante)
		BlockState sol = w.getBlockState(p.down());
		boolean seche = sol.getBlock() instanceof FarmlandBlock && sol.get(FarmlandBlock.MOISTURE) == 0;
		List<Block> l = famille(w.getBlockState(p).getBlock());
		int etapes = l == null ? 2 : Math.max(1, l.size() - 1);
		return w.getRandom().nextFloat() < 0.081f * etapes * (seche ? 0.55f : 1f);
	}

	/** La poudre d'os fait avancer une culture du mod d'une phase. */
	@SubscribeEvent
	public static void poudreDos(BonemealEvent event) {
		Block suivante = prochaine(event.getBlock().getBlock());
		if (suivante == null || event.getWorld().isRemote)
			return;
		event.getWorld().setBlockState(event.getPos(), suivante.getDefaultState(), 3);
		event.setResult(Event.Result.ALLOW);
	}
}
