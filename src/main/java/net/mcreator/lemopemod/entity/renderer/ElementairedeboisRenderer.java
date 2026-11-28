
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

import net.mcreator.lemopemod.entity.ElementairedeboisEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class ElementairedeboisRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(ElementairedeboisEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new Modelelementaire_de_bois(), 0.4f) {

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_elementaire_de_bois.png");
					}
				};
			});
		}
	}

	// Made with Blockbench 4.6.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelelementaire_de_bois extends EntityModel<Entity> {
		private final ModelRenderer tigearbre;
		private final ModelRenderer leftarm;
		private final ModelRenderer cube_r1;
		private final ModelRenderer rightarm;
		private final ModelRenderer cube_r2;
		private final ModelRenderer leftleg;
		private final ModelRenderer rightleg;
		private final ModelRenderer body;

		public Modelelementaire_de_bois() {
			textureWidth = 32;
			textureHeight = 32;
			tigearbre = new ModelRenderer(this);
			tigearbre.setRotationPoint(0.0F, 18.0F, 0.0F);
			tigearbre.setTextureOffset(12, 0).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 1.0F, 2.0F, 0.0F, false);
			tigearbre.setTextureOffset(0, 8).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 2.0F, 4.0F, 0.0F, false);
			tigearbre.setTextureOffset(4, 14).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			leftarm = new ModelRenderer(this);
			leftarm.setRotationPoint(2.0F, 19.0F, 0.0F);
			cube_r1 = new ModelRenderer(this);
			cube_r1.setRotationPoint(0.0F, 0.0F, 0.0F);
			leftarm.addChild(cube_r1);
			setRotationAngle(cube_r1, 0.0F, 0.0F, -0.3054F);
			cube_r1.setTextureOffset(0, 8).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			rightarm = new ModelRenderer(this);
			rightarm.setRotationPoint(2.0F, 19.0F, 0.0F);
			cube_r2 = new ModelRenderer(this);
			cube_r2.setRotationPoint(-4.0F, 0.0F, 0.0F);
			rightarm.addChild(cube_r2);
			setRotationAngle(cube_r2, 0.0F, 0.0F, 0.3054F);
			cube_r2.setTextureOffset(0, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			leftleg = new ModelRenderer(this);
			leftleg.setRotationPoint(1.0F, 22.0F, 0.0F);
			leftleg.setTextureOffset(12, 8).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			rightleg = new ModelRenderer(this);
			rightleg.setRotationPoint(-1.0F, 22.0F, 0.0F);
			rightleg.setTextureOffset(0, 14).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			body = new ModelRenderer(this);
			body.setRotationPoint(0.0F, 24.0F, 0.0F);
			body.setTextureOffset(0, 0).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 4.0F, 4.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			tigearbre.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			leftarm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rightarm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			leftleg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rightleg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
			this.rightleg.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.rightarm.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * f1;
			this.leftleg.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
			this.leftarm.rotateAngleX = MathHelper.cos(f * 0.6662F) * f1;
		}
	}

}
