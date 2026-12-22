package net.mcreator.lemopemod.gobelin;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.entity.EntityType;

import net.mcreator.lemopemod.lezard.LezardRendu;

/** Rendu des gobelins : celui des hommes-lezards, avec un modele et des animations par caste. */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class GobelinRendu {
	private GobelinRendu() {
	}

	private static <E extends Gobelin> void caste(EntityType<E> t, String nom, int teintes, float ombre) {
		RenderingRegistry.registerEntityRenderingHandler(t, m -> new LezardRendu<E>(m, "gobelins", nom, nom, teintes, Gobelin::getVariante, ombre,
				new String[]{"tete"}));
	}

	@SubscribeEvent
	public static void rendus(final FMLClientSetupEvent event) {
		caste(Gobelins.larbin, "gobelin_larbin", Gobelin.NB_TEINTES, 0.35F);
		caste(Gobelins.rodeur, "gobelin_rodeur", Gobelin.NB_TEINTES, 0.35F);
		caste(Gobelins.egorgeur, "gobelin_egorgeur", Gobelin.NB_TEINTES, 0.35F);
		caste(Gobelins.chamane, "gobelin_chamane", Gobelin.NB_TEINTES, 0.4F);
		caste(Gobelins.soldat, "gobelin_soldat", Gobelin.NB_TEINTES, 0.5F);
		caste(Gobelins.broyeur, "gobelin_broyeur", Gobelin.NB_TEINTES, 0.9F);
		caste(Gobelins.capitaine, "gobelin_capitaine", Gobelin.NB_TEINTES, 0.6F);
		caste(Gobelins.roi, "gobelin_roi", 1, 1.3F);
	}
}
