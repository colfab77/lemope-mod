package net.mcreator.lemopemod.magie;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.tags.BlockTags;

/**
 * Les 9 éléments de la magie (idée 41). Pour en ajouter un : à la fin de la liste, avec son blason (outils/livres/sorts.py) ;
 * le grimoire lui fait sa place tout seul. Chacun a sa couleur, son essence (alambic), son cristal,
 * et des bonus/malus liés au monde de Minecraft (météo, lumière, biome, bloc sous les pieds).
 */
public enum Element {
	EAU("eau", "Eau", 0x3A8FE8, "essence_rosee", "cristal_maree", "Cristal de marée"),
	AIR("air", "Air", 0xCFF2EA, "essence_brise", "cristal_nuee", "Cristal de nuée"),
	TERRE("terre", "Terre", 0xA07A4E, "essence_argile", "cristal_roche", "Cristal de roche-mère"),
	FEU("feu", "Feu", 0xFF6A1A, "essence_feu", "cristal_braise", "Cristal de braise"),
	OBSCUR("obscur", "Obscur", 0x7A3AC0, "essence_ombre", "cristal_ombre", "Cristal d'ombre"),
	LUMIERE("lumiere", "Lumière", 0xFFE070, "essence_solaire", "cristal_aube", "Cristal d'aube"),
	PLANTE("plante", "Plante", 0x5CC23A, "essence_vie", "cristal_seve", "Cristal de sève"),
	FOUDRE("foudre", "Foudre", 0x8AD8FF, "essence_arcane", "cristal_orage", "Cristal d'orage"),
	GLACE("glace", "Glace", 0xB8F0FF, "essence_givre", "cristal_givre", "Cristal de givre");

	public final String id, nom, essence, cristal, nomCristal;
	public final int couleur;

	Element(String id, String nom, int couleur, String essence, String cristal, String nomCristal) {
		this.id = id;
		this.nom = nom;
		this.couleur = couleur;
		this.essence = essence;
		this.cristal = cristal;
		this.nomCristal = nomCristal;
	}

	public float r() {
		return ((couleur >> 16) & 255) / 255F;
	}

	public float g() {
		return ((couleur >> 8) & 255) / 255F;
	}

	public float b() {
		return (couleur & 255) / 255F;
	}

	public static Element parId(String id) {
		for (Element e : values())
			if (e.id.equals(id))
				return e;
		return null;
	}

	private static boolean nether(World w) {
		return w.getDimensionKey() == World.THE_NETHER || w.getDimensionType().isUltrawarm();
	}

	/**
	 * La puissance de l'élément à l'endroit du joueur : 0 = impossible ici, 1 = normal, plus = plus fort.
	 * C'est le lien avec Minecraft : pluie, orage, lumière, altitude, biome, bloc sous les pieds.
	 */
	public float puissance(PlayerEntity p) {
		World w = p.world;
		BlockPos pos = p.getPosition();
		Biome biome = w.getBiome(pos);
		Biome.Category cat = biome.getCategory();
		boolean pluie = w.isRainingAt(pos.up());
		boolean ciel = w.canSeeSky(pos.up());
		int lumiere = w.getLight(pos.up());
		BlockState sol = w.getBlockState(pos.down());
		boolean jour = w.isDaytime();
		float f = 1F;
		switch (this) {
			case EAU :
				if (nether(w))
					return 0F;
				if (pluie || p.isInWater())
					f *= 1.3F;
				if (cat == Biome.Category.OCEAN || cat == Biome.Category.RIVER || cat == Biome.Category.SWAMP || cat == Biome.Category.BEACH)
					f *= 1.15F;
				if (cat == Biome.Category.DESERT || cat == Biome.Category.MESA)
					f *= 0.8F;
				break;
			case AIR :
				if (p.getPosY() > 100)
					f *= 1.3F;
				if (w.isThundering())
					f *= 1.2F;
				if (!ciel)
					f *= 0.8F;
				break;
			case TERRE :
				if (p.getPosY() < 30)
					f *= 1.3F;
				if (sol.isIn(BlockTags.BASE_STONE_OVERWORLD) || sol.isIn(BlockTags.SAND) || net.mcreator.lemopemod.deco.SolsBiomes.desert(sol))
					f *= 1.15F;
				if (!p.isOnGround() || p.isInWater())
					f *= 0.8F;
				break;
			case FEU :
				if (p.areEyesInFluid(net.minecraft.tags.FluidTags.WATER))
					return 0F;
				if (pluie)
					f *= 0.5F;
				if (nether(w) || cat == Biome.Category.DESERT || cat == Biome.Category.SAVANNA || cat == Biome.Category.MESA)
					f *= 1.3F;
				else if (jour && ciel)
					f *= 1.1F;
				break;
			case OBSCUR :
				if (lumiere <= 7)
					f *= 1.3F;
				else if (jour && ciel)
					f *= 0.6F;
				if (!jour && w.getDimensionType().getMoonPhase(w.func_241851_ab()) == 4)
					f *= 1.5F;
				break;
			case LUMIERE :
				if (jour && ciel)
					f *= 1.3F;
				else if (lumiere < 5)
					f *= 0.8F;
				if (!jour && w.getDimensionType().getMoonPhase(w.func_241851_ab()) == 0)
					f *= 1.2F;
				break;
			case PLANTE :
				if (sol.getBlock() == Blocks.GRASS_BLOCK || sol.getBlock() == Blocks.PODZOL)
					f *= 1.2F;
				if (cat == Biome.Category.FOREST || cat == Biome.Category.JUNGLE || cat == Biome.Category.TAIGA)
					f *= 1.15F;
				if (cat == Biome.Category.DESERT || nether(w))
					f *= 0.6F;
				if (pluie)
					f *= 1.1F;
				break;
			case FOUDRE :
				if (w.isThundering())
					f *= 2F;
				else if (pluie)
					f *= 1.5F;
				break;
			case GLACE :
				if (nether(w))
					return 0F;
				if (biome.getTemperature(pos) < 0.15F)
					f *= 1.3F;
				if (net.mcreator.lemopemod.deco.SolsBiomes.neige(sol) || sol.isIn(BlockTags.ICE) || sol.getBlock() == Blocks.ICE || sol.getBlock() == Blocks.PACKED_ICE
						|| sol.getBlock() == Blocks.BLUE_ICE || w.getBlockState(pos).getBlock() == Blocks.SNOW)
					f *= 1.1F;
				if (cat == Biome.Category.DESERT || cat == Biome.Category.MESA)
					f *= 0.6F;
				if (!jour)
					f *= 1.1F;
				break;
		}
		return f;
	}

	/** Explication courte du bonus, pour le grimoire. */
	public String bonus() {
		switch (this) {
			case EAU :
				return "Plus fort sous la pluie, dans l'eau, près de l'océan. Impossible dans le Nether.";
			case AIR :
				return "Plus fort en altitude (au-dessus de y 100) et sous l'orage. Plus faible sous un toit.";
			case TERRE :
				return "Plus fort sous terre (sous y 30) et pieds sur la pierre ou le sable. Plus faible en l'air.";
			case FEU :
				return "Plus fort au soleil, au désert, dans le Nether. Moitié moins fort sous la pluie, impossible sous l'eau.";
			case OBSCUR :
				return "Plus fort dans le noir (lumière 7 ou moins) et les nuits de nouvelle lune. Faible en plein soleil.";
			case LUMIERE :
				return "Plus fort de jour sous le ciel, et les nuits de pleine lune. Plus faible dans les grottes.";
			case PLANTE :
				return "Plus fort sur l'herbe, en forêt et en jungle, sous la pluie. Faible au désert.";
			case FOUDRE :
				return "Deux fois plus fort sous l'orage, une fois et demie sous la pluie.";
			case GLACE :
				return "Plus fort dans le froid, la nuit, sur la neige ou la glace. Impossible dans le Nether.";
			default : // un élément ajouté plus tard, sans texte à lui
				return "Sa force est la même partout.";
		}
	}
}
