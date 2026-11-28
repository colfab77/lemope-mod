
package net.mcreator.lemopemod.entity.renderer;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.entity.MobRenderer;

import net.mcreator.lemopemod.entity.ElementairedairEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class ElementairedairRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(ElementairedairEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new Modelelementaire_de_vent(), 0.5f) {

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_elementaire_d_air.png");
					}
				};
			});
		}
	}

	// Made with Blockbench 4.6.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelelementaire_de_vent extends EntityModel<Entity> {
		private final ModelRenderer body;
		private final ModelRenderer tail;
		private final ModelRenderer cube_r1;
		private final ModelRenderer cube_r2;
		private final ModelRenderer cube_r3;
		private final ModelRenderer rwind;
		private final ModelRenderer lwind;
		private final ModelRenderer head;
		private final ModelRenderer cube_r4;
		private final ModelRenderer rorreil;
		private final ModelRenderer Gorreil;
		private final ModelRenderer leftlegs1;
		private final ModelRenderer leftlegs2;
		private final ModelRenderer rightlegs1;
		private final ModelRenderer leftlegs3;

		public Modelelementaire_de_vent() {
			textureWidth = 64;
			textureHeight = 64;
			body = new ModelRenderer(this);
			body.setRotationPoint(0.0F, 24.0F, 0.0F);
			body.setTextureOffset(16, 20).addBox(-3.0F, -6.0F, -5.0F, 6.0F, 2.0F, 3.0F, 0.0F, false);
			body.setTextureOffset(0, 43).addBox(-2.0F, -4.0F, -5.0F, 4.0F, 1.0F, 9.0F, 0.0F, false);
			body.setTextureOffset(16, 11).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 1.0F, 5.0F, 0.0F, false);
			body.setTextureOffset(0, 5).addBox(-1.0F, -6.0F, -2.0F, 2.0F, 2.0F, 3.0F, 0.0F, false);
			body.setTextureOffset(18, 0).addBox(-2.0F, -3.0F, -5.0F, 4.0F, 1.0F, 5.0F, 0.0F, false);
			tail = new ModelRenderer(this);
			tail.setRotationPoint(0.0F, -5.0F, 3.0F);
			body.addChild(tail);
			setRotationAngle(tail, 0.3927F, 0.0F, 0.0F);
			tail.setTextureOffset(28, 6).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 1.0F, 3.0F, 0.0F, false);
			cube_r1 = new ModelRenderer(this);
			cube_r1.setRotationPoint(0.0F, 1.0F, 3.0F);
			tail.addChild(cube_r1);
			setRotationAngle(cube_r1, -0.1745F, 0.0F, 0.0F);
			cube_r1.setTextureOffset(0, 11).addBox(-2.0F, -1.0F, 0.0F, 4.0F, 1.0F, 8.0F, 0.0F, false);
			cube_r2 = new ModelRenderer(this);
			cube_r2.setRotationPoint(0.0F, 1.0F, 11.0F);
			tail.addChild(cube_r2);
			setRotationAngle(cube_r2, -0.3491F, 0.0F, 0.0F);
			cube_r2.setTextureOffset(18, 6).addBox(-1.0F, 0.5F, 0.0F, 2.0F, 1.0F, 3.0F, 0.0F, false);
			cube_r3 = new ModelRenderer(this);
			cube_r3.setRotationPoint(0.0F, 1.0F, 14.0F);
			tail.addChild(cube_r3);
			setRotationAngle(cube_r3, -0.3491F, 0.0F, 0.0F);
			cube_r3.setTextureOffset(0, 0).addBox(-1.0F, 2.0F, 0.0F, 2.0F, 0.0F, 5.0F, 0.0F, false);
			rwind = new ModelRenderer(this);
			rwind.setRotationPoint(-2.0F, 19.0F, 0.0F);
			setRotationAngle(rwind, 0.0F, 0.0F, -0.3927F);
			rwind.setTextureOffset(0, 11).addBox(0.0F, -3.0F, -1.0F, 1.0F, 3.0F, 3.0F, 0.0F, false);
			rwind.setTextureOffset(32, 30).addBox(0.0F, -6.0F, -1.0F, 1.0F, 3.0F, 2.0F, 0.0F, false);
			lwind = new ModelRenderer(this);
			lwind.setRotationPoint(2.0F, 19.0F, 0.0F);
			setRotationAngle(lwind, 0.0F, 0.0F, 0.3927F);
			lwind.setTextureOffset(0, 27).addBox(-1.0F, -3.0F, -1.0F, 1.0F, 3.0F, 3.0F, 0.0F, false);
			lwind.setTextureOffset(0, 33).addBox(-1.0F, -6.0F, -1.0F, 1.0F, 3.0F, 2.0F, 0.0F, false);
			head = new ModelRenderer(this);
			head.setRotationPoint(0.0F, 18.0F, -3.0F);
			head.setTextureOffset(35, 5).addBox(-1.0F, -3.0F, 1.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(12, 25).addBox(-2.0F, -4.0F, -3.0F, 4.0F, 1.0F, 4.0F, 0.0F, false);
			head.setTextureOffset(16, 30).addBox(-1.0F, -2.0F, -5.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			head.setTextureOffset(0, 20).addBox(-2.0F, -3.0F, -3.0F, 4.0F, 3.0F, 4.0F, 0.0F, false);
			cube_r4 = new ModelRenderer(this);
			cube_r4.setRotationPoint(0.0F, -4.0F, -3.0F);
			head.addChild(cube_r4);
			setRotationAngle(cube_r4, -0.6545F, 0.0F, 0.0F);
			cube_r4.setTextureOffset(24, 26).addBox(-0.5F, -1.0F, -3.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			rorreil = new ModelRenderer(this);
			rorreil.setRotationPoint(-1.0F, 14.0F, -4.0F);
			setRotationAngle(rorreil, 0.0F, 0.0F, -0.0873F);
			rorreil.setTextureOffset(20, 35).addBox(-1.0872F, -5.0038F, 0.0F, 1.0F, 3.0F, 2.0F, 0.0F, false);
			rorreil.setTextureOffset(30, 25).addBox(-1.0872F, -2.0038F, -1.0F, 1.0F, 2.0F, 3.0F, 0.0F, false);
			Gorreil = new ModelRenderer(this);
			Gorreil.setRotationPoint(1.0F, 14.0F, -3.0F);
			setRotationAngle(Gorreil, 0.0F, 0.0F, 0.0873F);
			Gorreil.setTextureOffset(31, 0).addBox(0.0872F, -2.0038F, -2.0F, 1.0F, 2.0F, 3.0F, 0.0F, false);
			Gorreil.setTextureOffset(14, 35).addBox(0.0872F, -5.0038F, -1.0F, 1.0F, 3.0F, 2.0F, 0.0F, false);
			leftlegs1 = new ModelRenderer(this);
			leftlegs1.setRotationPoint(2.0F, 21.0F, 3.0F);
			leftlegs1.setTextureOffset(31, 17).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.0F, false);
			leftlegs1.setTextureOffset(16, 17).addBox(-1.0F, 2.0F, -2.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			leftlegs2 = new ModelRenderer(this);
			leftlegs2.setRotationPoint(3.0F, 21.0F, -4.0F);
			leftlegs2.setTextureOffset(8, 30).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 4.0F, 2.0F, 0.0F, false);
			leftlegs2.setTextureOffset(22, 17).addBox(-1.0F, 2.0F, -2.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			rightlegs1 = new ModelRenderer(this);
			rightlegs1.setRotationPoint(-2.0F, 21.0F, 3.0F);
			rightlegs1.setTextureOffset(24, 31).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.0F, false);
			rightlegs1.setTextureOffset(0, 17).addBox(-1.0F, 2.0F, -2.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			leftlegs3 = new ModelRenderer(this);
			leftlegs3.setRotationPoint(-3.0F, 21.0F, -5.0F);
			leftlegs3.setTextureOffset(29, 10).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 4.0F, 2.0F, 0.0F, false);
			leftlegs3.setTextureOffset(12, 20).addBox(-1.0F, 2.0F, -1.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rwind.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			lwind.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			head.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rorreil.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			Gorreil.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			leftlegs1.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			leftlegs2.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rightlegs1.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			leftlegs3.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
			this.leftlegs1.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
			this.leftlegs2.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.leftlegs3.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.tail.rotateAngleX = f3 / (180F / (float) Math.PI);
			this.rightlegs1.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
			this.head.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.head.rotateAngleX = f4 / (180F / (float) Math.PI);
		}
	}

}
