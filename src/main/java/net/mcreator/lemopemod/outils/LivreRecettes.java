package net.mcreator.lemopemod.outils;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import net.minecraft.item.crafting.IRecipe;
import net.minecraft.entity.player.ServerPlayerEntity;

import java.util.List;
import java.util.ArrayList;

/**
 * Le livre de recettes de Minecraft ne montre que les recettes debloquees, et le mod n'en debloquait aucune : ses crafts
 * n'y apparaissaient donc qu'apres avoir ete trouves au hasard. A la connexion, on les debloque toutes (une fois faites,
 * elles sont gardees avec le joueur). Les plats restent dans la liste de l'atelier de cuisine (recettes « dynamiques »).
 */
@Mod.EventBusSubscriber(modid = "lemopemodv2")
public final class LivreRecettes {
	private LivreRecettes() {
	}

	@SubscribeEvent
	public static void connexion(PlayerEvent.PlayerLoggedInEvent event) {
		if (!(event.getPlayer() instanceof ServerPlayerEntity))
			return;
		ServerPlayerEntity j = (ServerPlayerEntity) event.getPlayer();
		List<IRecipe<?>> l = new ArrayList<>();
		for (IRecipe<?> r : j.server.getRecipeManager().getRecipes())
			if ("lemopemodv2".equals(r.getId().getNamespace()) && !r.isDynamic())
				l.add(r);
		j.unlockRecipes(l);
	}
}
