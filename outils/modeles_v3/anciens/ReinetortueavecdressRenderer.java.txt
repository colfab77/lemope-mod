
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

import net.mcreator.lemopemod.entity.ReinetortueavecdressEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class ReinetortueavecdressRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(ReinetortueavecdressEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new Modeltortue_reine_with_dress(), 0.5f) {

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_tortue_reine_with_dress.png");
					}
				};
			});
		}
	}

	// Made with Blockbench 4.6.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modeltortue_reine_with_dress extends EntityModel<Entity> {
		private final ModelRenderer carapace;
		private final ModelRenderer head;
		private final ModelRenderer leftarm;
		private final ModelRenderer cube_r1_r1;
		private final ModelRenderer rightarm;
		private final ModelRenderer cube_r1_r2;
		private final ModelRenderer rightlegs;
		private final ModelRenderer leftlegs;
		private final ModelRenderer body;
		private final ModelRenderer body_r1;
		private final ModelRenderer body_r2;
		private final ModelRenderer body_r3;

		public Modeltortue_reine_with_dress() {
			textureWidth = 64;
			textureHeight = 64;
			carapace = new ModelRenderer(this);
			carapace.setRotationPoint(0.0F, 24.0F, 0.0F);
			carapace.setTextureOffset(20, 8).addBox(-3.0F, -12.0F, 3.0F, 6.0F, 8.0F, 1.0F, 0.0F, false);
			carapace.setTextureOffset(0, 0).addBox(-4.0F, -13.0F, 2.0F, 8.0F, 10.0F, 1.0F, 0.0F, false);
			head = new ModelRenderer(this);
			head.setRotationPoint(0.0F, 13.0F, 0.0F);
			head.setTextureOffset(18, 0).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F, 0.0F, false);
			head.setTextureOffset(28, 30).addBox(-1.0F, -2.0F, -3.0F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(0, 21).addBox(-2.0F, -5.0F, -2.0F, 4.0F, 1.0F, 4.0F, 0.0F, false);
			head.setTextureOffset(22, 30).addBox(1.0F, -6.0F, -1.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
			head.setTextureOffset(0, 20).addBox(1.0F, -7.0F, -2.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(20, 27).addBox(1.0F, -7.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(6, 26).addBox(-2.0F, -7.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(15, 11).addBox(-2.0F, -7.0F, -2.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(18, 0).addBox(-0.5F, -8.0F, -2.0F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(12, 23).addBox(-0.5F, -7.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(0, 22).addBox(-2.0F, -7.0F, -0.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(12, 21).addBox(1.0F, -7.0F, -0.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(30, 17).addBox(-2.0F, -6.0F, -1.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
			head.setTextureOffset(0, 31).addBox(-1.0F, -6.0F, 1.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(26, 17).addBox(-1.0F, -6.0F, -2.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			leftarm = new ModelRenderer(this);
			leftarm.setRotationPoint(3.0F, 16.0F, 0.0F);
			cube_r1_r1 = new ModelRenderer(this);
			cube_r1_r1.setRotationPoint(-3.0F, 5.9282F, -4.0F);
			leftarm.addChild(cube_r1_r1);
			setRotationAngle(cube_r1_r1, -0.5236F, 0.0F, 0.0F);
			cube_r1_r1.setTextureOffset(16, 27).addBox(3.0F, -8.0F, 0.0F, 1.0F, 4.0F, 2.0F, 0.0F, false);
			cube_r1_r1.setTextureOffset(24, 25).addBox(2.0F, -6.0F, -9.0F, 3.0F, 3.0F, 2.0F, 0.0F, false);
			cube_r1_r1.setTextureOffset(11, 13).addBox(3.0F, -5.0F, -7.0F, 1.0F, 1.0F, 7.0F, 0.0F, false);
			cube_r1_r1.setTextureOffset(30, 0).addBox(3.0F, -5.0F, -11.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
			rightarm = new ModelRenderer(this);
			rightarm.setRotationPoint(-3.0F, 16.0F, 0.0F);
			cube_r1_r2 = new ModelRenderer(this);
			cube_r1_r2.setRotationPoint(3.0F, 5.9282F, -4.0F);
			rightarm.addChild(cube_r1_r2);
			setRotationAngle(cube_r1_r2, -0.5236F, 0.0F, 0.0F);
			cube_r1_r2.setTextureOffset(26, 19).addBox(-4.0F, -8.0F, 0.0F, 1.0F, 4.0F, 2.0F, 0.0F, false);
			rightlegs = new ModelRenderer(this);
			rightlegs.setRotationPoint(-2.0F, 20.0F, 0.0F);
			rightlegs.setTextureOffset(8, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.0F, false);
			rightlegs.setTextureOffset(32, 20).addBox(-0.5F, 3.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			rightlegs.setTextureOffset(11, 32).addBox(-1.0F, 3.0F, -2.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			leftlegs = new ModelRenderer(this);
			leftlegs.setRotationPoint(2.0F, 20.0F, 0.0F);
			leftlegs.setTextureOffset(0, 26).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.0F, false);
			leftlegs.setTextureOffset(32, 22).addBox(-0.5F, 3.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			leftlegs.setTextureOffset(6, 31).addBox(-1.0F, 3.0F, -2.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			body = new ModelRenderer(this);
			body.setRotationPoint(0.0F, 24.0F, 0.0F);
			body.setTextureOffset(20, 17).addBox(-1.0F, -11.0F, 0.0F, 2.0F, 1.0F, 2.0F, 0.0F, false);
			body.setTextureOffset(16, 21).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			body.setTextureOffset(0, 11).addBox(-3.0F, -10.0F, -1.0F, 6.0F, 6.0F, 3.0F, 0.0F, false);
			body_r1 = new ModelRenderer(this);
			body_r1.setRotationPoint(0.0F, -10.0F, -2.0F);
			body.addChild(body_r1);
			setRotationAngle(body_r1, 0.0F, 0.0F, -0.0436F);
			body_r1.setTextureOffset(40, -4).addBox(3.0F, 0.0F, 0.0F, 0.0F, 10.0F, 4.0F, 0.0F, false);
			body_r2 = new ModelRenderer(this);
			body_r2.setRotationPoint(0.0F, -10.0F, -2.0F);
			body.addChild(body_r2);
			setRotationAngle(body_r2, 0.0F, 0.0F, 0.0436F);
			body_r2.setTextureOffset(37, 21).addBox(-3.0F, 0.0F, 0.0F, 0.0F, 10.0F, 4.0F, 0.0F, false);
			body_r3 = new ModelRenderer(this);
			body_r3.setRotationPoint(0.0F, -10.0F, -2.0F);
			body.addChild(body_r3);
			setRotationAngle(body_r3, -0.0873F, 0.0F, 0.0F);
			body_r3.setTextureOffset(0, 35).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 10.0F, 0.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			carapace.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			head.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			leftarm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rightarm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rightlegs.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			leftlegs.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
			this.head.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.head.rotateAngleX = f4 / (180F / (float) Math.PI);
			this.rightlegs.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.rightarm.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * f1;
			this.leftarm.rotateAngleX = MathHelper.cos(f * 0.6662F) * f1;
			this.leftlegs.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
		}
	}

}
