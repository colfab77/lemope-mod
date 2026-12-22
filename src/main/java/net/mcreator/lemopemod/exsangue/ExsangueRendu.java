package net.mcreator.lemopemod.exsangue;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.core.processor.IBone;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.nord.EpiqueRendu;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.function.Function;

/**
 * Rendu des Exsangues (outils/exsangues) : le rendu epique commun, plus les jeux d'ailes. Un modele contient les ailes ouvertes et
 * repliees ; on n'en montre qu'un jeu a la fois.
 */
@OnlyIn(Dist.CLIENT)
public class ExsangueRendu<T extends ExsangueEntity> extends EpiqueRendu<T> {
	private static final String[] OUVERTES = {"aile", "avant", "doigt1", "doigt2", "doigt3", "doigt4", "doigt5"};
	private static final String[] REPLIEES = {"ailep", "avantp", "doigtp1", "doigtp2", "doigtp3", "doigtp4"};

	public ExsangueRendu(EntityRendererManager m, String nom, float ombre, float regard, Function<T, String> robe) {
		super(m, nom, ombre, regard, e -> "", robe);
	}

	@Override
	public void renderEarly(T e, MatrixStack pile, float ticks, IRenderTypeBuffer buffer, IVertexBuilder vb, int lumiere, int overlay, float r, float g, float b, float partialTicks) {
		super.renderEarly(e, pile, ticks, buffer, vb, lumiere, overlay, r, g, b, partialTicks);
		String geste = e.geste();
		if (e instanceof VeilleurEntity) {
			boolean dort = e.getEtat() == VeilleurEntity.DORT && e.getHealth() > 0;
			boolean ouvert = !dort && e.getHealth() > 0 && (e.getEtat() != VeilleurEntity.SOL || "sweep".equals(geste) || "roar".equals(geste) || "reveil".equals(geste));
			montrer(ouvert, OUVERTES);
			montrer(dort, "cocon");
			montrer(!dort && !ouvert, "cape");
		} else if (e instanceof PremierNeEntity) {
			boolean ouvert = e.getEtat() == PremierNeEntity.DECHAINE || "leap".equals(geste);
			montrer(ouvert, OUVERTES);
			montrer(!ouvert, REPLIEES);
			os("pieu", e.getEtat() != PremierNeEntity.DECHAINE || "phase".equals(geste) && e.resteDuGeste() > 30);
		}
	}

	private void montrer(boolean visible, String... noms) {
		for (String n : noms) {
			os(n + "_l", visible);
			os(n + "_r", visible);
		}
	}

	@SuppressWarnings("rawtypes")
	private void os(String nom, boolean visible) {
		IBone o = ((AnimatedGeoModel) this.getGeoModelProvider()).getAnimationProcessor().getBone(nom);
		if (o != null)
			o.setHidden(!visible);
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		@SubscribeEvent
		public static void rendus(final FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(Exsangues.rampant, m -> new ExsangueRendu<RampantEntity>(m, "exsangue_rampant", 0.9F, 0.4F, e -> e.repu() ? "" : "_affame"));
			RenderingRegistry.registerEntityRenderingHandler(Exsangues.veilleur, m -> new ExsangueRendu<VeilleurEntity>(m, "exsangue_veilleur", 0.9F, 0.5F, e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(Exsangues.pleureuse, m -> new ExsangueRendu<PleureuseEntity>(m, "exsangue_pleureuse", 0.8F, 0.4F, e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(Exsangues.premier_ne, m -> new ExsangueRendu<PremierNeEntity>(m, "exsangue_premier_ne", 2.6F, 0.3F, e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(Exsangues.seigneur_maitre, m -> new ExsangueRendu<SeigneurEntity>(m, "seigneur_maitre", 0.6F, 0.8F, e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(Exsangues.seigneur_duc, m -> new ExsangueRendu<SeigneurEntity>(m, "seigneur_duc", 0.7F, 0.8F, e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(Exsangues.seigneur_comte, m -> new ExsangueRendu<SeigneurEntity>(m, "seigneur_comte", 0.5F, 0.8F, e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(Exsangues.seigneur_vicomte, m -> new ExsangueRendu<SeigneurEntity>(m, "seigneur_vicomte", 0.45F, 0.8F, e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(Exsangues.seigneur_marquise, m -> new ExsangueRendu<SeigneurEntity>(m, "seigneur_marquise", 0.6F, 0.8F, e -> ""));
		}
	}
}
