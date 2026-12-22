package net.mcreator.lemopemod.grenouille;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.EntityType;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.ArrowRenderer;

import net.mcreator.lemopemod.rat.MontureRendu;
import net.mcreator.lemopemod.lezard.MontureLezard;
import net.mcreator.lemopemod.lezard.LezardRendu;
import net.mcreator.lemopemod.lezard.HommeLezard;

/** Rendus du peuple des grenouilles : ceux des lezards, avec un fichier d'animations par rang. */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class GrenouilleRendu {
	private static final String DOSSIER = "grenouilles";

	private GrenouilleRendu() {
	}

	private static <E extends HommeGrenouille> void homme(EntityType<E> t, String nom, float ombre) {
		RenderingRegistry.registerEntityRenderingHandler(t, m -> new LezardRendu<E>(m, DOSSIER, nom, nom, HommeLezard.NB_ROBES, HommeGrenouille::getVariante,
				ombre, new String[]{"tete"}));
	}

	@SubscribeEvent
	@SuppressWarnings({"unchecked", "rawtypes"})
	public static void rendus(final FMLClientSetupEvent event) {
		homme(GrenouillesPeuple.sauteur, "grenouille_sauteur", 0.5F);
		homme(GrenouillesPeuple.lame, "grenouille_lame", 0.5F);
		homme(GrenouillesPeuple.chevalier, "grenouille_chevalier", 0.6F);
		homme(GrenouillesPeuple.rempart, "grenouille_rempart", 1.1F);
		homme(GrenouillesPeuple.chamane, "grenouille_chamane", 0.6F);
		homme(GrenouillesPeuple.reine, "grenouille_reine", 0.8F);
		RenderingRegistry.registerEntityRenderingHandler((EntityType) GrenouillesPeuple.libellule,
				m -> new MontureRendu(m, DOSSIER, "libellule_des_brumes", MontureLezard.NB_ROBES, 1.1F, 2));
		RenderingRegistry.registerEntityRenderingHandler(GrenouillesPeuple.harpon, HarponRendu::new);
	}

	/** Le harpon : une fleche avec sa propre texture. */
	private static class HarponRendu extends ArrowRenderer<Harpon> {
		private static final ResourceLocation TEXTURE = new ResourceLocation("lemopemodv2", "textures/entities/grenouilles/harpon.png");

		HarponRendu(EntityRendererManager m) {
			super(m);
		}

		@Override
		public ResourceLocation getEntityTexture(Harpon h) {
			return TEXTURE;
		}
	}
}
