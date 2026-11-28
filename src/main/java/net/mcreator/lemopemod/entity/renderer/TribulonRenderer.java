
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

import net.mcreator.lemopemod.entity.TribulonEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class TribulonRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(TribulonEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new Modeltribulon(), 0.5f) {

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_tribulon.png");
					}
				};
			});
		}
	}

	// Made with Blockbench 4.7.1
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modeltribulon extends EntityModel<Entity> {
		private final ModelRenderer body;
		private final ModelRenderer cube_r1;
		private final ModelRenderer head;
		private final ModelRenderer leftarm;
		private final ModelRenderer cube_r2;
		private final ModelRenderer rightarm;
		private final ModelRenderer cube_r3;
		private final ModelRenderer leftlegs;
		private final ModelRenderer rightlegs;

		public Modeltribulon() {
			textureWidth = 32;
			textureHeight = 32;
			body = new ModelRenderer(this);
			body.setRotationPoint(0.0F, 24.0F, 0.0F);
			body.setTextureOffset(0, 10).addBox(-3.0F, -7.0F, -2.0F, 6.0F, 5.0F, 3.0F, 0.0F, false);
			body.setTextureOffset(15, 10).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			cube_r1 = new ModelRenderer(this);
			cube_r1.setRotationPoint(0.0F, -2.0F, 1.0F);
			body.addChild(cube_r1);
			setRotationAngle(cube_r1, -0.3054F, 0.0F, 0.0F);
			cube_r1.setTextureOffset(8, 18).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 1.0F, 3.0F, 0.0F, false);
			head = new ModelRenderer(this);
			head.setRotationPoint(0.0F, 16.0F, -1.0F);
			head.setTextureOffset(21, 0).addBox(-7.0F, -4.0F, 0.0F, 3.0F, 3.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(15, 21).addBox(4.0F, -4.0F, 0.0F, 3.0F, 3.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(0, 18).addBox(-1.0F, -8.0F, 3.0F, 2.0F, 10.0F, 2.0F, 0.0F, false);
			head.setTextureOffset(13, 13).addBox(-1.0F, -8.0F, -2.0F, 2.0F, 3.0F, 5.0F, 0.0F, false);
			head.setTextureOffset(0, 0).addBox(-4.0F, -5.0F, -2.0F, 8.0F, 5.0F, 5.0F, 0.0F, false);
			leftarm = new ModelRenderer(this);
			leftarm.setRotationPoint(-3.0F, 18.0F, 0.0F);
			cube_r2 = new ModelRenderer(this);
			cube_r2.setRotationPoint(0.0F, 1.0F, 0.0F);
			leftarm.addChild(cube_r2);
			setRotationAngle(cube_r2, 0.0F, 0.0F, 0.3054F);
			cube_r2.setTextureOffset(8, 22).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			rightarm = new ModelRenderer(this);
			rightarm.setRotationPoint(3.0F, 18.0F, 0.0F);
			cube_r3 = new ModelRenderer(this);
			cube_r3.setRotationPoint(0.0F, 1.0F, 0.0F);
			rightarm.addChild(cube_r3);
			setRotationAngle(cube_r3, 0.0F, 0.0F, -0.3054F);
			cube_r3.setTextureOffset(0, 0).addBox(0.0F, -1.0F, -1.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			leftlegs = new ModelRenderer(this);
			leftlegs.setRotationPoint(-2.0F, 22.0F, 0.0F);
			leftlegs.setTextureOffset(22, 13).addBox(0.0F, 0.0F, -1.0F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			rightlegs = new ModelRenderer(this);
			rightlegs.setRotationPoint(2.0F, 22.0F, 0.0F);
			rightlegs.setTextureOffset(21, 10).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 2.0F, 1.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			head.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			leftarm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rightarm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			leftlegs.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rightlegs.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
			this.head.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.head.rotateAngleX = f4 / (180F / (float) Math.PI);
			this.rightlegs.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * f1;
			this.rightarm.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * f1;
			this.leftarm.rotateAngleX = MathHelper.cos(f * 0.6662F) * f1;
			this.leftlegs.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
		}
	}

}
