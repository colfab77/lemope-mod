
package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.entity.ElementairedetempsEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class ElementairedetempsRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(ElementairedetempsEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new Modelelementaire_de_temps(), 0.5f) {
					{
						this.addLayer(new GlowingLayer<>(this));
					}

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_elementaire_de_temps_texture_classique2.png");
					}
				};
			});
		}
	}

	@OnlyIn(Dist.CLIENT)
	private static class GlowingLayer<T extends Entity, M extends EntityModel<T>> extends LayerRenderer<T, M> {
		public GlowingLayer(IEntityRenderer<T, M> er) {
			super(er);
		}

		public void render(MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn, T entitylivingbaseIn, float limbSwing,
				float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
			IVertexBuilder ivertexbuilder = bufferIn.getBuffer(
					RenderType.getEyes(new ResourceLocation("lemopemodv2:textures/entities/texture_elementaire_de_temps_texture_glowing2.png")));
			this.getEntityModel().render(matrixStackIn, ivertexbuilder, 15728640, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
		}
	}

	// Made with Blockbench 4.6.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelelementaire_de_temps extends EntityModel<Entity> {
		private final ModelRenderer head;
		private final ModelRenderer cape;
		private final ModelRenderer cube_r1;
		private final ModelRenderer cube_r2;
		private final ModelRenderer cube_r3;
		private final ModelRenderer body;
		private final ModelRenderer cube_r4;
		private final ModelRenderer legall;
		private final ModelRenderer cube_r5;
		private final ModelRenderer cube_r6;
		private final ModelRenderer cube_r7;
		private final ModelRenderer cube_r8;

		public Modelelementaire_de_temps() {
			textureWidth = 64;
			textureHeight = 64;
			head = new ModelRenderer(this);
			head.setRotationPoint(0.0F, 11.0F, -1.0F);
			setRotationAngle(head, 0.2182F, 0.0F, 0.0F);
			head.setTextureOffset(0, 14).addBox(-3.0F, -5.9763F, -0.7836F, 6.0F, 5.0F, 5.0F, 0.0F, false);
			head.setTextureOffset(24, 17).addBox(-2.0F, -5.9763F, -1.7836F, 4.0F, 1.0F, 5.0F, 0.0F, false);
			head.setTextureOffset(19, 11).addBox(-2.0F, -1.9763F, -1.7836F, 4.0F, 1.0F, 5.0F, 0.0F, false);
			head.setTextureOffset(18, 0).addBox(-3.0F, -5.9763F, -1.7836F, 1.0F, 5.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(0, 0).addBox(2.0F, -5.9763F, -1.7836F, 1.0F, 5.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(0, 24).addBox(3.0F, -4.9763F, 0.2164F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(24, 17).addBox(4.0F, -5.9763F, 0.2164F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(17, 14).addBox(-5.0F, -4.9763F, 0.2164F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(17, 17).addBox(-5.0F, -5.9763F, 0.2164F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(30, 23).addBox(-2.0F, -7.9763F, 0.2164F, 4.0F, 1.0F, 4.0F, 0.0F, false);
			head.setTextureOffset(14, 34).addBox(-2.0F, -7.9763F, 4.2164F, 4.0F, 6.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(25, 29).addBox(-2.0F, -6.9763F, -0.7836F, 4.0F, 1.0F, 5.0F, 0.0F, false);
			head.setTextureOffset(38, 28).addBox(-1.0F, -8.9763F, 1.2164F, 2.0F, 1.0F, 3.0F, 0.0F, false);
			head.setTextureOffset(8, 24).addBox(-1.0F, -10.9763F, 2.2164F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			head.setTextureOffset(0, 14).addBox(-0.5F, -10.9763F, 4.2164F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			cape = new ModelRenderer(this);
			cape.setRotationPoint(0.0F, 3.0F, 1.0F);
			head.addChild(cape);
			cube_r1 = new ModelRenderer(this);
			cube_r1.setRotationPoint(0.0F, 0.0F, 0.0F);
			cape.addChild(cube_r1);
			setRotationAngle(cube_r1, -0.0436F, 0.0F, 0.0F);
			cube_r1.setTextureOffset(0, 53).addBox(-4.0F, -3.0F, 2.5F, 7.0F, 10.0F, 1.0F, 0.0F, false);
			cube_r2 = new ModelRenderer(this);
			cube_r2.setRotationPoint(0.0F, 0.0F, 0.0F);
			cape.addChild(cube_r2);
			setRotationAngle(cube_r2, -0.0873F, 0.0F, 0.0F);
			cube_r2.setTextureOffset(0, 47).addBox(-4.0F, -3.0F, -4.0F, 1.0F, 10.0F, 7.0F, 0.0F, false);
			cube_r2.setTextureOffset(0, 47).addBox(3.0F, -3.0F, -4.0F, 1.0F, 10.0F, 7.0F, 0.0F, false);
			cube_r3 = new ModelRenderer(this);
			cube_r3.setRotationPoint(0.0F, 0.0F, 0.0F);
			cape.addChild(cube_r3);
			setRotationAngle(cube_r3, -0.3054F, 0.0F, 0.0F);
			cube_r3.setTextureOffset(0, 53).addBox(-3.0F, -2.0F, -4.0F, 6.0F, 10.0F, 1.0F, 0.0F, false);
			body = new ModelRenderer(this);
			body.setRotationPoint(0.0F, 14.0F, 0.0F);
			body.setTextureOffset(34, 7).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 3.0F, 4.0F, 0.0F, false);
			cube_r4 = new ModelRenderer(this);
			cube_r4.setRotationPoint(0.0F, 0.0F, 0.0F);
			body.addChild(cube_r4);
			setRotationAngle(cube_r4, -0.0873F, 0.0F, 0.0F);
			cube_r4.setTextureOffset(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 8.0F, 6.0F, 0.0F, false);
			legall = new ModelRenderer(this);
			legall.setRotationPoint(-2.0F, 19.0F, -2.0F);
			cube_r5 = new ModelRenderer(this);
			cube_r5.setRotationPoint(0.0F, 0.0F, 0.0F);
			legall.addChild(cube_r5);
			setRotationAngle(cube_r5, 0.3927F, 0.0F, 0.1745F);
			cube_r5.setTextureOffset(24, 35).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F, 0.0F, false);
			cube_r6 = new ModelRenderer(this);
			cube_r6.setRotationPoint(4.0F, 0.0F, 0.0F);
			legall.addChild(cube_r6);
			setRotationAngle(cube_r6, 0.3927F, 0.0F, -0.1745F);
			cube_r6.setTextureOffset(32, 35).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F, 0.0F, false);
			cube_r7 = new ModelRenderer(this);
			cube_r7.setRotationPoint(4.0F, 0.0F, 4.0F);
			legall.addChild(cube_r7);
			setRotationAngle(cube_r7, 0.5672F, 0.0F, -0.0873F);
			cube_r7.setTextureOffset(37, 14).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F, 0.0F, false);
			cube_r8 = new ModelRenderer(this);
			cube_r8.setRotationPoint(0.0F, 0.0F, 4.0F);
			legall.addChild(cube_r8);
			setRotationAngle(cube_r8, 0.5672F, 0.0F, 0.0873F);
			cube_r8.setTextureOffset(38, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			head.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			legall.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
			this.head.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.head.rotateAngleX = f4 / (180F / (float) Math.PI);
		}
	}

}
