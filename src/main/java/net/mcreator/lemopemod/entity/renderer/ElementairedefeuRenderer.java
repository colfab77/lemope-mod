
package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.MathHelper;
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

import net.mcreator.lemopemod.entity.ElementairedefeuEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class ElementairedefeuRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(ElementairedefeuEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new Modelelementaire_de_feu(), 0.5f) {
					{
						this.addLayer(new GlowingLayer<>(this));
					}

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_elemantaire_de_feu.png");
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
			IVertexBuilder ivertexbuilder = bufferIn
					.getBuffer(RenderType.getEyes(new ResourceLocation("lemopemodv2:textures/entities/texture_elemantaire_de_feu_glowing.png")));
			this.getEntityModel().render(matrixStackIn, ivertexbuilder, 15728640, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
		}
	}

	// Made with Blockbench 4.6.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelelementaire_de_feu extends EntityModel<Entity> {
		private final ModelRenderer head;
		private final ModelRenderer cube_r1;
		private final ModelRenderer body;
		private final ModelRenderer tail;
		private final ModelRenderer cube_r2;
		private final ModelRenderer rlegs;
		private final ModelRenderer llegs;
		private final ModelRenderer rarm;
		private final ModelRenderer cube_r3;
		private final ModelRenderer larm;
		private final ModelRenderer cube_r4;

		public Modelelementaire_de_feu() {
			textureWidth = 64;
			textureHeight = 64;
			head = new ModelRenderer(this);
			head.setRotationPoint(0.0F, 14.0F, 0.0F);
			cube_r1 = new ModelRenderer(this);
			cube_r1.setRotationPoint(0.0F, 0.0F, 0.0F);
			head.addChild(cube_r1);
			setRotationAngle(cube_r1, 0.3054F, 0.0F, 0.0F);
			cube_r1.setTextureOffset(22, 22).addBox(-3.0F, -6.0F, 1.0F, 1.0F, 4.0F, 2.0F, 0.0F, false);
			cube_r1.setTextureOffset(1, 34).addBox(-3.0F, -1.0F, -4.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r1.setTextureOffset(18, 32).addBox(-3.0F, -2.0F, 0.0F, 1.0F, 2.0F, 3.0F, 0.0F, false);
			cube_r1.setTextureOffset(32, 36).addBox(-2.0F, -2.0F, -5.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			cube_r1.setTextureOffset(27, 47).addBox(1.0F, -2.0F, -5.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			cube_r1.setTextureOffset(50, 24).addBox(-3.0F, -1.0F, -5.0F, 6.0F, 1.0F, 1.0F, 0.0F, false);
			cube_r1.setTextureOffset(54, 0).addBox(2.0F, -1.0F, -4.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r1.setTextureOffset(35, 0).addBox(2.0F, -2.0F, 0.0F, 1.0F, 2.0F, 3.0F, 0.0F, false);
			cube_r1.setTextureOffset(0, 11).addBox(-2.0F, -3.0F, -4.0F, 4.0F, 3.0F, 7.0F, 0.0F, false);
			cube_r1.setTextureOffset(17, 0).addBox(-2.0F, -4.0F, -1.0F, 4.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r1.setTextureOffset(8, 26).addBox(2.0F, -6.0F, 1.0F, 1.0F, 4.0F, 2.0F, 0.0F, false);
			body = new ModelRenderer(this);
			body.setRotationPoint(0.0F, 24.0F, 0.0F);
			body.setTextureOffset(0, 0).addBox(-3.0F, -9.0F, -2.0F, 6.0F, 6.0F, 5.0F, 0.0F, false);
			body.setTextureOffset(15, 11).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 1.0F, 5.0F, 0.0F, false);
			body.setTextureOffset(19, 18).addBox(-2.0F, -11.0F, 0.0F, 4.0F, 1.0F, 3.0F, 0.0F, false);
			tail = new ModelRenderer(this);
			tail.setRotationPoint(0.0F, 20.0F, 3.0F);
			cube_r2 = new ModelRenderer(this);
			cube_r2.setRotationPoint(0.0F, 0.0F, 0.0F);
			tail.addChild(cube_r2);
			setRotationAngle(cube_r2, -0.6109F, 0.0F, 0.0F);
			cube_r2.setTextureOffset(26, 26).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 1.0F, 2.0F, 0.0F, false);
			cube_r2.setTextureOffset(0, 21).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F, 0.0F, false);
			rlegs = new ModelRenderer(this);
			rlegs.setRotationPoint(-2.0F, 21.0F, 0.0F);
			rlegs.setTextureOffset(22, 5).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.0F, false);
			llegs = new ModelRenderer(this);
			llegs.setRotationPoint(2.0F, 21.0F, 0.0F);
			llegs.setTextureOffset(8, 21).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.0F, false);
			rarm = new ModelRenderer(this);
			rarm.setRotationPoint(-3.0F, 16.0F, 0.0F);
			cube_r3 = new ModelRenderer(this);
			cube_r3.setRotationPoint(0.0F, 0.0F, 0.0F);
			rarm.addChild(cube_r3);
			setRotationAngle(cube_r3, -0.3927F, 0.0F, 0.0F);
			cube_r3.setTextureOffset(16, 22).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 4.0F, 2.0F, 0.0F, false);
			larm = new ModelRenderer(this);
			larm.setRotationPoint(3.0F, 16.0F, 0.0F);
			cube_r4 = new ModelRenderer(this);
			cube_r4.setRotationPoint(0.0F, 0.0F, 0.0F);
			larm.addChild(cube_r4);
			setRotationAngle(cube_r4, -0.3927F, 0.0F, 0.0F);
			cube_r4.setTextureOffset(0, 11).addBox(0.0F, -1.0F, -1.0F, 1.0F, 4.0F, 2.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			head.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			tail.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rlegs.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			llegs.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rarm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			larm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
			this.head.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.head.rotateAngleX = f4 / (180F / (float) Math.PI);
			this.larm.rotateAngleX = MathHelper.cos(f * 0.6662F) * f1;
			this.llegs.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
			this.tail.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.rlegs.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.rarm.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * f1;
		}
	}

}
