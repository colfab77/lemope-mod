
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

import net.mcreator.lemopemod.entity.TortuegeantEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class TortuegeantRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(TortuegeantEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new Modelgeant_tortue(), 0.5f) {

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_geant_tortue.png");
					}
				};
			});
		}
	}

	// Made with Blockbench 4.6.5
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelgeant_tortue extends EntityModel<Entity> {
		private final ModelRenderer leftleg;
		private final ModelRenderer cube_r1;
		private final ModelRenderer rightleg;
		private final ModelRenderer cube_r2;
		private final ModelRenderer righthand;
		private final ModelRenderer cube_r3;
		private final ModelRenderer cube_r4;
		private final ModelRenderer righthand2;
		private final ModelRenderer cube_r5;
		private final ModelRenderer cube_r6;
		private final ModelRenderer body;
		private final ModelRenderer head;

		public Modelgeant_tortue() {
			textureWidth = 64;
			textureHeight = 64;
			leftleg = new ModelRenderer(this);
			leftleg.setRotationPoint(5.0F, 13.0F, 2.0F);
			leftleg.setTextureOffset(52, 51).addBox(-2.0F, 4.0F, -3.0F, 3.0F, 5.0F, 3.0F, 0.0F, false);
			leftleg.setTextureOffset(32, 0).addBox(-3.0F, 9.0F, -4.0F, 5.0F, 2.0F, 5.0F, 0.0F, false);
			cube_r1 = new ModelRenderer(this);
			cube_r1.setRotationPoint(-18.0F, 4.0F, -2.0F);
			leftleg.addChild(cube_r1);
			setRotationAngle(cube_r1, -0.4363F, 0.0F, 0.0F);
			cube_r1.setTextureOffset(12, 49).addBox(16.0F, -5.0F, -1.0F, 3.0F, 5.0F, 3.0F, 0.0F, false);
			rightleg = new ModelRenderer(this);
			rightleg.setRotationPoint(-5.0F, 13.0F, 2.0F);
			rightleg.setTextureOffset(26, 37).addBox(-2.0F, 9.0F, -4.0F, 5.0F, 2.0F, 5.0F, 0.0F, false);
			rightleg.setTextureOffset(52, 23).addBox(-1.0F, 4.0F, -3.0F, 3.0F, 5.0F, 3.0F, 0.0F, false);
			cube_r2 = new ModelRenderer(this);
			cube_r2.setRotationPoint(0.0F, 4.0F, -2.0F);
			rightleg.addChild(cube_r2);
			setRotationAngle(cube_r2, -0.4363F, 0.0F, 0.0F);
			cube_r2.setTextureOffset(40, 51).addBox(-1.0F, -5.0F, -1.0F, 3.0F, 5.0F, 3.0F, 0.0F, false);
			righthand = new ModelRenderer(this);
			righthand.setRotationPoint(-6.0F, 3.0F, 2.0F);
			cube_r3 = new ModelRenderer(this);
			cube_r3.setRotationPoint(0.0F, 0.0F, 0.0F);
			righthand.addChild(cube_r3);
			setRotationAngle(cube_r3, -0.2618F, 0.0F, 0.0F);
			cube_r3.setTextureOffset(26, 44).addBox(-3.0F, -1.0F, -2.0F, 3.0F, 7.0F, 4.0F, 0.0F, false);
			cube_r4 = new ModelRenderer(this);
			cube_r4.setRotationPoint(-2.0F, 6.0F, -2.0F);
			righthand.addChild(cube_r4);
			setRotationAngle(cube_r4, -1.2217F, 0.0F, 0.0F);
			cube_r4.setTextureOffset(49, 4).addBox(-1.0F, -1.0F, -2.0F, 3.0F, 7.0F, 3.0F, 0.0F, false);
			righthand2 = new ModelRenderer(this);
			righthand2.setRotationPoint(7.0F, 3.0F, 2.0F);
			cube_r5 = new ModelRenderer(this);
			cube_r5.setRotationPoint(-15.0F, 6.0F, -2.0F);
			righthand2.addChild(cube_r5);
			setRotationAngle(cube_r5, -1.2217F, 0.0F, 0.0F);
			cube_r5.setTextureOffset(0, 49).addBox(14.0F, -1.0F, -2.0F, 3.0F, 7.0F, 3.0F, 0.0F, false);
			cube_r6 = new ModelRenderer(this);
			cube_r6.setRotationPoint(-1.0F, 0.0F, 0.0F);
			righthand2.addChild(cube_r6);
			setRotationAngle(cube_r6, -0.2618F, 0.0F, 0.0F);
			cube_r6.setTextureOffset(42, 40).addBox(0.0F, -1.0F, -2.0F, 3.0F, 7.0F, 4.0F, 0.0F, false);
			body = new ModelRenderer(this);
			body.setRotationPoint(-4.0F, 24.0F, 0.0F);
			body.setTextureOffset(0, 0).addBox(-2.0F, -22.0F, -2.0F, 12.0F, 12.0F, 8.0F, 0.0F, false);
			body.setTextureOffset(0, 20).addBox(-3.0F, -23.0F, 6.0F, 14.0F, 14.0F, 2.0F, 0.0F, false);
			body.setTextureOffset(0, 36).addBox(-2.0F, -22.0F, 8.0F, 12.0F, 12.0F, 1.0F, 0.0F, false);
			body.setTextureOffset(26, 30).addBox(-1.0F, -23.0F, -2.0F, 10.0F, 1.0F, 6.0F, 0.0F, false);
			head = new ModelRenderer(this);
			head.setRotationPoint(0.0F, 1.0F, 0.0F);
			head.setTextureOffset(35, 15).addBox(-3.0F, -5.0F, -4.0F, 5.0F, 6.0F, 5.0F, 0.0F, false);
			head.setTextureOffset(28, 58).addBox(-2.0F, -2.0F, -5.0F, 3.0F, 3.0F, 2.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			leftleg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rightleg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			righthand.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			righthand2.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			head.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
			this.head.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.head.rotateAngleX = f4 / (180F / (float) Math.PI);
			this.rightleg.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.righthand2.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * f1;
			this.leftleg.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
			this.righthand.rotateAngleX = MathHelper.cos(f * 0.6662F) * f1;
		}
	}

}
