package net.mcreator.lemopemod.plante;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.entity.EntityType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.nord.EpiqueRendu;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Rendu des cactus vivants et des plantes carnivores : celui des grandes betes epiques (calque lumineux). */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PlantesRendu {
	private PlantesRendu() {
	}

	@SubscribeEvent
	public static void rendus(final FMLClientSetupEvent event) {
		cactus(PlantesVivantes.colosse, "colosse_saguaro", 1.8F, 0F);
		cactus(PlantesVivantes.guerrier, "piquant_guerrier", 0.6F, 0F);
		cactus(PlantesVivantes.chamane, "piquant_chamane", 0.6F, 0.5F);
		// le gardien est un des trois enfants du Vieux Geant : un modele par enfant et par age, dessine a la taille de sa croissance
		RenderingRegistry.registerEntityRenderingHandler(PlantesVivantes.gardien,
				m -> new EpiqueRendu<GardienPiquant>(m, "heritier", 0.5F, 0F, PlantesRendu::age, PlantesRendu::age) {
					@Override
					public void render(GardienPiquant e, float yaw, float partialTicks, MatrixStack stack, IRenderTypeBuffer buffer, int light) {
						stack.push();
						float t = e.echelle();
						stack.scale(t, t, t);
						super.render(e, yaw, partialTicks, stack, buffer, light);
						stack.pop();
					}
				});
		plante(PlantesVivantes.dionee, "dionee", 1.8F);
		plante(PlantesVivantes.nepenthes, "nepenthes", 1.6F);
		plante(PlantesVivantes.rossolis, "rossolis", 1.4F);
		plante(PlantesVivantes.rafflesia, "rafflesia", 0F);
	}

	private static String age(GardienPiquant e) {
		return "_" + e.enfant().id + e.stade();
	}

	private static void cactus(EntityType<CactusEntity> t, String nom, float ombre, float regard) {
		RenderingRegistry.registerEntityRenderingHandler(t, m -> new EpiqueRendu<CactusEntity>(m, nom, ombre, regard, e -> ""));
	}

	private static void plante(EntityType<PlanteCarnivore> t, String nom, float ombre) {
		RenderingRegistry.registerEntityRenderingHandler(t, m -> new EpiqueRendu<PlanteCarnivore>(m, nom, ombre, 0F, e -> ""));
	}
}
