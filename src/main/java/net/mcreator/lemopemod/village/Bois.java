package net.mcreator.lemopemod.village;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.util.ResourceLocation;
import net.minecraft.state.Property;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

/** Les bois que le joueur peut choisir pour un batiment. Les plans sont en chene (murs) et en epicea (toits et portes). */
public enum Bois {
	CHENE("oak", "Chêne", 0), EPICEA("spruce", "Épicéa", 0), BOULEAU("birch", "Bouleau", 0), JUNGLE("jungle", "Acajou", 0), ACACIA("acacia", "Acacia", 0), CHENE_NOIR(
			"dark_oak", "Chêne noir", 0), CERISIER("cerisier", "Cerisier", 1), COCOTIER("cocotier", "Cocotier", 1), BOIS_NOIR("blackdeathwood", "Bois de la mort", 1), ARGENTFEUILLE(
					"argentfeuille", "Argentfeuille", 2), PIN_DE_FER("pin_de_fer", "Pin de fer", 2), SAPIN_NEIGE("sapin_neige", "Sapin enneigé", 2), BOULEAU_HIVER(
							"bouleau_hiver", "Bouleau d'hiver", 2), BAOBAB("baobab_mort", "Baobab mort", 2);

	private final String cle;
	public final String nom;
	/** 0 : noms de Minecraft ; 1 : noms des anciens bois du mod ; 2 : noms francais des nouveaux bois. */
	private final int genre;

	Bois(String cle, String nom, int genre) {
		this.cle = cle;
		this.nom = nom;
		this.genre = genre;
	}

	public static Bois de(String s, Bois defaut) {
		for (Bois b : values())
			if (b.name().equals(s))
				return b;
		return defaut;
	}

	/** Le bloc de ce bois qui joue ce role (planks, log, stairs...), ou null s'il n'existe pas. */
	public Block bloc(String role) {
		String id;
		if (genre == 0)
			id = "minecraft:" + cle + "_" + role;
		else if (genre == 1)
			id = "lemopemodv2:" + (this == BOIS_NOIR && role.equals("log") ? "blackdeathlog" : cle + "_" + role);
		else {
			switch (role) {
				case "log" :
					id = "buche_" + cle;
					break;
				case "wood" :
					id = "bois_" + cle;
					break;
				case "planks" :
					id = "planches_" + cle;
					break;
				case "stairs" :
					id = "planches_" + cle + "_escalier";
					break;
				case "slab" :
					id = "planches_" + cle + "_dalle";
					break;
				case "fence" :
					id = "planches_" + cle + "_barriere";
					break;
				case "fence_gate" :
					id = "planches_" + cle + "_portillon";
					break;
				default :
					return null;
			}
			id = "lemopemodv2:" + id;
		}
		Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
		return b == null || b == Blocks.AIR ? null : b;
	}

	private static final String[] ROLES = {"log", "wood", "planks", "stairs", "slab", "fence", "fence_gate"};
	private static java.util.Map<Block, String> roles;

	/** Le role de ce bloc (log, planks, stairs...) s'il est taille dans un de ces bois, sinon null. */
	static synchronized String role(Block b) {
		if (roles == null) {
			roles = new java.util.IdentityHashMap<>();
			for (Bois x : values())
				for (String r : ROLES)
					if (x.bloc(r) != null)
						roles.put(x.bloc(r), r);
		}
		return roles.get(b);
	}

	/** Le meme bloc du plan, avec les bois choisis. Un bloc qui n'existe pas dans ce bois (portes, trappes) garde celui du plan. */
	public static BlockState changer(BlockState s, Bois murs, Bois toits) {
		ResourceLocation r = s.getBlock().getRegistryName();
		if (r == null || !r.getNamespace().equals("minecraft"))
			return s;
		Bois voulu;
		String role;
		if (r.getPath().startsWith("oak_")) {
			voulu = murs;
			role = r.getPath().substring(4);
		} else if (r.getPath().startsWith("spruce_")) {
			voulu = toits;
			role = r.getPath().substring(7);
		} else
			return s;
		Block b = voulu.bloc(role);
		if (b == null || b == s.getBlock())
			return s;
		BlockState n = b.getDefaultState();
		for (Property<?> p : s.getProperties())
			n = copier(s, n, p);
		return n;
	}

	private static <T extends Comparable<T>> BlockState copier(BlockState de, BlockState vers, Property<T> p) {
		return vers.hasProperty(p) ? vers.with(p, de.get(p)) : vers;
	}
}
