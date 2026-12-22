package net.mcreator.lemopemod.bestiaire;

import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.core.processor.IBone;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.entity.LivingEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.nord.EpiqueRendu;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.function.Function;

/** Rendu du bestiaire (outils/bestiaire) : le rendu epique commun, avec la taille (croissance) et la selle montree ou cachee. */
@OnlyIn(Dist.CLIENT)
public class BestiaireRendu<T extends LivingEntity & IAnimatable> extends EpiqueRendu<T> {
	private static final String[] ROBE_ARAIGNEE = {"", "_foret", "_blanche"}, ROBE_HIPPOCAMPE = {"", "_abysse", "_nacre"};
	private final float ombre;

	public BestiaireRendu(EntityRendererManager m, String nom, float ombre, float regard, Function<T, String> suffixe, Function<T, String> robe) {
		super(m, nom, ombre, regard, suffixe, robe);
		this.ombre = ombre;
	}

	@Override
	public void render(T e, float lacet, float partialTicks, MatrixStack pile, IRenderTypeBuffer buffer, int lumiere) {
		float k = e instanceof MontureBete ? ((MontureBete) e).echelle() : 1F;
		this.shadowSize = this.ombre * k;
		pile.push();
		pile.scale(k, k, k);
		super.render(e, lacet, partialTicks, pile, buffer, lumiere);
		pile.pop();
	}

	@Override
	@SuppressWarnings("rawtypes")
	public void renderEarly(T e, MatrixStack pile, float ticks, IRenderTypeBuffer buffer, IVertexBuilder vb, int lumiere, int overlay, float r, float g, float b,
			float partialTicks) {
		super.renderEarly(e, pile, ticks, buffer, vb, lumiere, overlay, r, g, b, partialTicks);
		IBone selle = ((AnimatedGeoModel) this.getGeoModelProvider()).getAnimationProcessor().getBone("selle");
		if (selle != null)
			selle.setHidden(!(e instanceof MontureBete && ((MontureBete) e).aSelle()));
	}

	private static String robe(String[] robes, int v) {
		return robes[Math.floorMod(v, robes.length)];
	}

	private static String golem(int variante, boolean dort) {
		return (variante == 1 ? "_sable" : "") + (dort ? "_dort" : "");
	}

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Enregistrement {
		@SubscribeEvent
		public static void rendus(final FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(Bestiaire.fenrir, m -> new BestiaireRendu<BeteBossEntity>(m, "fenrir", 2.2F, 0.4F, e -> "", e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(Bestiaire.decharne, m -> new BestiaireRendu<BeteBossEntity>(m, "decharne", 1.1F, 0.5F, e -> "", e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(Bestiaire.taureau_celeste,
					m -> new BestiaireRendu<BeteBossEntity>(m, "taureau_celeste", 2.4F, 0.4F, e -> "", e -> ""));
			RenderingRegistry.registerEntityRenderingHandler(Bestiaire.golem_ancien, m -> new BestiaireRendu<BeteBossEntity>(m, "golem_ancien", 2.6F, 0.4F,
					e -> golem(e.getVariante(), false), e -> golem(e.getVariante(), e.endormi())));
			RenderingRegistry.registerEntityRenderingHandler(Bestiaire.matriarche,
					m -> new BestiaireRendu<BeteBossEntity>(m, "matriarche", 2.6F, 0.2F, e -> "", e -> robe(ROBE_ARAIGNEE, e.getVariante())));
			RenderingRegistry.registerEntityRenderingHandler(Bestiaire.araignee_monture, m -> new BestiaireRendu<AraigneeMonture>(m, "matriarche", 2.6F, 0.2F,
					e -> e.enGerme() ? "_oeuf" : "", e -> (e.enGerme() ? "_oeuf" : "") + robe(ROBE_ARAIGNEE, e.getVariante())));
			RenderingRegistry.registerEntityRenderingHandler(Bestiaire.golem_monture, m -> new BestiaireRendu<GolemMonture>(m, "golem_ancien", 2.6F, 0.4F,
					e -> golem(e.getVariante(), false), e -> golem(e.getVariante(), e.enGerme())));
			RenderingRegistry.registerEntityRenderingHandler(Bestiaire.hippocampe,
					m -> new BestiaireRendu<HippocampeEntity>(m, "hippocampe", 0.8F, 0.4F, e -> "", e -> robe(ROBE_HIPPOCAMPE, e.getVariante())));
			RenderingRegistry.registerEntityRenderingHandler(Flakes.villageoisflake, m -> new EpiqueRendu<FlakeEntity>(m, "flake", 0.35F, 0.6F,
					e -> e.semeur() ? "_semeur" : "_cueilleur", e -> (e.semeur() ? "_semeur" : "_cueilleur") + (e.roux() ? "_roux" : "")));
			RenderingRegistry.registerEntityRenderingHandler(Flakes.roiflake, m -> new EpiqueRendu<FlakeEntity>(m, "flake_chef", 0.7F, 0.6F, e -> "", e -> ""));
		}
	}
}
