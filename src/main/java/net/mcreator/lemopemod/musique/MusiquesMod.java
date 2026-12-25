package net.mcreator.lemopemod.musique;

import net.minecraft.client.audio.BackgroundMusicSelector;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Les musiques des biomes et des boss. Les fichiers viennent de outils/musiques/preparer.py ; un nouveau morceau s'ajoute la-bas, puis ici.
 */
public final class MusiquesMod {
	private static final String[] MORCEAUX = {"biome_sanctuaire_verdoyant", "biome_valse_macabre", "biome_dunes_sans_fin",
			"biome_braises_blanches", "biome_froidhiver", "biome_montblizard", "boss_igrogne", "boss_papillon", "boss_yeti"};
	/** Silence entre deux morceaux, en ticks : de 1 a 3 minutes. */
	private static final int SILENCE_MIN = 1200, SILENCE_MAX = 3600;

	private static final Map<String, SoundEvent> SONS = new HashMap<>();
	static {
		for (String nom : MORCEAUX)
			SONS.put(nom, new SoundEvent(new ResourceLocation("lemopemodv2", nom)));
	}

	private MusiquesMod() {
	}

	/** Ajoute les morceaux aux sons que le mod enregistre. */
	public static void ajouter(Map<ResourceLocation, SoundEvent> sons) {
		SONS.forEach((nom, son) -> sons.put(new ResourceLocation("lemopemodv2", nom), son));
	}

	/** La musique d'un biome. Elle laisse finir le morceau en cours : passer une frontiere ne coupe rien. */
	public static BackgroundMusicSelector biome(String nom) {
		return new BackgroundMusicSelector(SONS.get(nom), SILENCE_MIN, SILENCE_MAX, false);
	}
}
