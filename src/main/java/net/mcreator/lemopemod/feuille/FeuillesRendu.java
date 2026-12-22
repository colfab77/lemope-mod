package net.mcreator.lemopemod.feuille;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.entity.EntityType;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.rat.MontureRendu;
import net.mcreator.lemopemod.lezard.LezardRendu;

/** Rendu du peuple des feuilles, du clan des champignons et de leurs betes : un modele et des animations par rang. */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FeuillesRendu {
	private FeuillesRendu() {
	}

	/** regard : l'os qui suit le regard. */
	private static <E extends RatTribuEntity> void rang(EntityType<E> t, String nom, float ombre, String regard) {
		RenderingRegistry.registerEntityRenderingHandler(t, m -> new LezardRendu<E>(m, "feuilles", nom, nom, 1, RatTribuEntity::getVariante, ombre, new String[]{regard}));
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void monture(EntityType<?> t, String nom, float ombre) {
		RenderingRegistry.registerEntityRenderingHandler((EntityType) t, m -> new MontureRendu(m, "feuilles", nom, 1, ombre, 1));
	}

	@SubscribeEvent
	public static void rendus(final FMLClientSetupEvent event) {
		rang(PeupleFeuilles.lancier, "feuille_lancier", 0.5F, "tete");
		rang(PeupleFeuilles.duelliste, "feuille_duelliste", 0.5F, "tete");
		rang(PeupleFeuilles.tireur, "feuille_tireur", 0.5F, "torse"); // la sarbacane reste devant sa bouche
		rang(PeupleFeuilles.mage, "feuille_mage", 0.5F, "tete");
		rang(PeupleFeuilles.reine, "feuille_reine", 0.9F, "tete");
		rang(PeupleFeuilles.trouffion, "champignon_trouffion", 0.55F, "tete");
		rang(PeupleFeuilles.piquier, "champignon_piquier", 0.5F, "tete");
		rang(PeupleFeuilles.grenadier, "champignon_grenadier", 0.6F, "tete");
		rang(PeupleFeuilles.brute, "champignon_brute", 1.0F, "tete");
		rang(PeupleFeuilles.chamane, "champignon_chamane", 0.6F, "tete");
		rang(PeupleFeuilles.marechal, "champignon_chef", 1.3F, "tete");
		rang(PeupleFeuilles.colibri, "feuillage_colibri", 0.8F, "tete");
		monture(PeupleFeuilles.moineau, "feuillage_moineau", 1.1F);
		monture(PeupleFeuilles.scolopendre, "feuillage_scolopendre", 0.9F);
		monture(PeupleFeuilles.araignee, "feuillage_araignee", 1.6F);
	}
}
