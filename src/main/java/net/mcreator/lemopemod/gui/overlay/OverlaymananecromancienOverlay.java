
package net.mcreator.lemopemod.gui.overlay;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.procedures.PrecedurebarrenecromancienpleineProcedure;
import net.mcreator.lemopemod.procedures.Precedurebarrenecromancien67Procedure;
import net.mcreator.lemopemod.procedures.Precedurebarrenecromancien57Procedure;
import net.mcreator.lemopemod.procedures.Precedurebarrenecromancien47Procedure;
import net.mcreator.lemopemod.procedures.Precedurebarrenecromancien37Procedure;
import net.mcreator.lemopemod.procedures.Precedurebarrenecromancien27Procedure;
import net.mcreator.lemopemod.procedures.Precedurebarrenecromancien17Procedure;
import net.mcreator.lemopemod.procedures.OverlaymananecromancienAfficherLoverlayEnJeuProcedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id9Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id8Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id7Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id6Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id5Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id4Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id3Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id2Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id1Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id17Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id16Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id15Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id14Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id13Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id12Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id11Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien2id10Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id9Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id8Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id7Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id6Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id5Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id4Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id3Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id2Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id1Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id17Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id16Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id15Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id14Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id13Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id12Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id11Procedure;
import net.mcreator.lemopemod.procedures.Overlaylivrenecromancien1id10Procedure;
import net.mcreator.lemopemod.procedures.OverlayarmuresquelettenecromancientplastronProcedure;
import net.mcreator.lemopemod.procedures.OverlayarmuresquelettenecromancientpantalonProcedure;
import net.mcreator.lemopemod.procedures.OverlayarmuresquelettenecromancientcasqueProcedure;
import net.mcreator.lemopemod.procedures.OverlayarmuresquelettenecromancientbotteProcedure;
import net.mcreator.lemopemod.procedures.OverlayarmuresqueletteguerriernecromancientplastronProcedure;
import net.mcreator.lemopemod.procedures.OverlayarmuresqueletteguerriernecromancientpantalonProcedure;
import net.mcreator.lemopemod.procedures.OverlayarmuresqueletteguerriernecromancientcasqueProcedure;
import net.mcreator.lemopemod.procedures.OverlayarmuresqueletteguerriernecromancientbotteProcedure;
import net.mcreator.lemopemod.procedures.OverlayarmureroisquelettenecromancientplastronProcedure;
import net.mcreator.lemopemod.procedures.OverlayarmureroisquelettenecromancientjembiereProcedure;
import net.mcreator.lemopemod.procedures.OverlayarmureroisquelettenecromancientcasqueProcedure;
import net.mcreator.lemopemod.procedures.OverlayarmureroisquelettenecromancientbotteProcedure;
import net.mcreator.lemopemod.procedures.AmulettenecrodansinventaireoverlayProcedure;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;

import java.util.stream.Stream;
import java.util.Map;
import java.util.HashMap;
import java.util.AbstractMap;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.GlStateManager;

@Mod.EventBusSubscriber
public class OverlaymananecromancienOverlay {
	@OnlyIn(Dist.CLIENT)
	@SubscribeEvent(priority = EventPriority.NORMAL)
	public static void eventHandler(RenderGameOverlayEvent.Post event) {
		if (event.getType() == RenderGameOverlayEvent.ElementType.HELMET) {
			int w = event.getWindow().getScaledWidth();
			int h = event.getWindow().getScaledHeight();
			int posX = w / 2;
			int posY = h / 2;
			World _world = null;
			double _x = 0;
			double _y = 0;
			double _z = 0;
			PlayerEntity entity = Minecraft.getInstance().player;
			if (entity != null) {
				_world = entity.world;
				_x = entity.getPosX();
				_y = entity.getPosY();
				_z = entity.getPosZ();
			}
			World world = _world;
			double x = _x;
			double y = _y;
			double z = _z;
			RenderSystem.disableDepthTest();
			RenderSystem.depthMask(false);
			RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
					GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
			RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
			RenderSystem.disableAlphaTest();
			if (OverlaymananecromancienAfficherLoverlayEnJeuProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity))
					.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
				Minecraft.getInstance().getTextureManager().bindTexture(new ResourceLocation("lemopemodv2:textures/screens/barre_vide.png"));
				Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -198, posY + 77, 0, 0, 182, 5, 182, 5);

				if (PrecedurebarrenecromancienpleineProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager().bindTexture(new ResourceLocation("lemopemodv2:textures/screens/barre_pleine.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -198, posY + 77, 0, 0, 182, 5, 182, 5);
				}
				if (Precedurebarrenecromancien67Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager().bindTexture(new ResourceLocation("lemopemodv2:textures/screens/barre_6_7.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -198, posY + 77, 0, 0, 182, 5, 182, 5);
				}
				if (Precedurebarrenecromancien57Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager().bindTexture(new ResourceLocation("lemopemodv2:textures/screens/barre_5_7.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -198, posY + 77, 0, 0, 182, 5, 182, 5);
				}
				if (Precedurebarrenecromancien47Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager().bindTexture(new ResourceLocation("lemopemodv2:textures/screens/barre_4_7.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -198, posY + 77, 0, 0, 182, 5, 182, 5);
				}
				if (Precedurebarrenecromancien37Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager().bindTexture(new ResourceLocation("lemopemodv2:textures/screens/barre_3_7.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -198, posY + 77, 0, 0, 182, 5, 182, 5);
				}
				if (Precedurebarrenecromancien27Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager().bindTexture(new ResourceLocation("lemopemodv2:textures/screens/barre_2_7.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -198, posY + 77, 0, 0, 182, 5, 182, 5);
				}
				if (Precedurebarrenecromancien17Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager().bindTexture(new ResourceLocation("lemopemodv2:textures/screens/barre_1_7.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -198, posY + 77, 0, 0, 182, 5, 182, 5);
				}
				if (Overlaylivrenecromancien1id1Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_squelette_t1.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id2Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_squelette_t2.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id3Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_squelette_t3.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id4Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_dragon_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id5Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_monture_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id6Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_char_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id7Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_loup_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id8Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_fermier_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id9Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_chest_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id10Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_sort_malediction_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id11Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_sort_emprisonement_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id12Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_sort_generateur_de_squelette_ultra_agressif.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id13Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_sort_drenage_de_vie_necromancien.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id14Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_sort_zone_de_degat_necromancien.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id15Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_eppee_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id16Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_armure_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien1id17Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/sort_de_transmutation.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -162, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id1Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_squelette_t1.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id2Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_squelette_t2.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id3Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_squelette_t3.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id4Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_dragon_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id5Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_monture_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id6Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_char_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id7Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_loup_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id8Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_fermier_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id9Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_chest_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id10Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_sort_malediction_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id11Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_sort_emprisonement_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id12Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_sort_generateur_de_squelette_ultra_agressif.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id13Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_sort_drenage_de_vie_necromancien.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id14Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_sort_zone_de_degat_necromancien.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id15Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_eppee_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id16Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/livre_armure_squelettique.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (Overlaylivrenecromancien2id17Procedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/sort_de_transmutation.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -144, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (OverlaymananecromancienAfficherLoverlayEnJeuProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll)))
					Minecraft.getInstance().fontRenderer.drawString(event.getMatrixStack(),
							"" + (int) (Lemopemodv2ModVariables.pv(entity).mana_necromancien) + "", posX + -189, posY + 63, -12829636);
				if (AmulettenecrodansinventaireoverlayProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/amulette_de_mana_necromencien.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -126, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (OverlayarmuresquelettenecromancientbotteProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/overlayarmuresquelettenecromancientbotte.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -45, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (OverlayarmuresquelettenecromancientcasqueProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/overlayarmuresquelettenecromancientcasque.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -99, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (OverlayarmuresquelettenecromancientplastronProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/overlayarmuresquelettenecromancientplastron.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -81, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (OverlayarmuresquelettenecromancientpantalonProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/overlayarmuresquelettenecromancientpantalon.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -63, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (OverlayarmuresqueletteguerriernecromancientcasqueProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity)).collect(HashMap::new,
								(_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/overlayarmuresqueletteguerriernecromancientcasque.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -99, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (OverlayarmuresqueletteguerriernecromancientbotteProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity)).collect(HashMap::new,
								(_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/overlayarmuresqueletteguerriernecromancientbotte.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -45, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (OverlayarmuresqueletteguerriernecromancientplastronProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity)).collect(HashMap::new,
								(_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager().bindTexture(
							new ResourceLocation("lemopemodv2:textures/screens/overlayarmuresqueletteguerriernecromancientplastron.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -81, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (OverlayarmuresqueletteguerriernecromancientpantalonProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity)).collect(HashMap::new,
								(_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager().bindTexture(
							new ResourceLocation("lemopemodv2:textures/screens/overlayarmuresqueletteguerriernecromancientpantalon.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -63, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (OverlayarmureroisquelettenecromancientplastronProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity)).collect(HashMap::new,
								(_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/armure_roi_squelette_armure_overlay.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -81, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (OverlayarmureroisquelettenecromancientbotteProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/armure_roi_squelette_botte_overlay.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -45, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (OverlayarmureroisquelettenecromancientcasqueProcedure.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/armure_roi_squelette_casque_overlay.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -99, posY + 59, 0, 0, 16, 16, 16, 16);
				}
				if (OverlayarmureroisquelettenecromancientjembiereProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("entity", entity)).collect(HashMap::new,
								(_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll))) {
					Minecraft.getInstance().getTextureManager()
							.bindTexture(new ResourceLocation("lemopemodv2:textures/screens/armure_roi_squelette_jambiere_overlay.png"));
					Minecraft.getInstance().ingameGUI.blit(event.getMatrixStack(), posX + -63, posY + 59, 0, 0, 16, 16, 16, 16);
				}
			}
			RenderSystem.depthMask(true);
			RenderSystem.enableDepthTest();
			RenderSystem.enableAlphaTest();
			RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
		}
	}
}
