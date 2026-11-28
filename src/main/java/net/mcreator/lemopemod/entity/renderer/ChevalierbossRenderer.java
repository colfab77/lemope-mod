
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

import net.mcreator.lemopemod.entity.ChevalierbossEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class ChevalierbossRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(ChevalierbossEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new Modelbosschevalier(), 0.6f) {

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texturebosschevalier.png");
					}
				};
			});
		}
	}

	// Made with Blockbench 4.6.1
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelbosschevalier extends EntityModel<Entity> {
		private final ModelRenderer fullbody;
		private final ModelRenderer head;
		private final ModelRenderer body;
		private final ModelRenderer arm2;
		private final ModelRenderer sword;
		private final ModelRenderer arm1;
		private final ModelRenderer legs1;
		private final ModelRenderer legs2;

		public Modelbosschevalier() {
			textureWidth = 128;
			textureHeight = 128;
			fullbody = new ModelRenderer(this);
			fullbody.setRotationPoint(0.0F, 24.0F, 0.0F);
			setRotationAngle(fullbody, 0.0F, 3.1416F, 0.0F);
			head = new ModelRenderer(this);
			head.setRotationPoint(0.0F, -39.0F, 0.0F);
			fullbody.addChild(head);
			head.setTextureOffset(0, 109).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 9.0F, 8.0F, 0.0F, false);
			head.setTextureOffset(0, 10).addBox(-9.0F, -9.0F, -1.0F, 5.0F, 2.0F, 2.0F, 0.0F, false);
			head.setTextureOffset(0, 6).addBox(4.0F, -9.0F, -1.0F, 5.0F, 2.0F, 2.0F, 0.0F, false);
			head.setTextureOffset(84, 118).addBox(8.0F, -15.0F, -1.0F, 1.0F, 6.0F, 2.0F, 0.0F, false);
			head.setTextureOffset(0, 84).addBox(3.0F, -9.0F, 4.0F, 1.0F, 9.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(68, 63).addBox(-4.0F, -9.0F, 4.0F, 1.0F, 9.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(0, 0).addBox(-3.0F, -5.0F, 4.0F, 6.0F, 5.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(12, 41).addBox(-3.0F, -9.0F, 4.0F, 6.0F, 1.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(0, 33).addBox(-1.0F, -8.0F, 4.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(75, 118).addBox(-9.0F, -15.0F, -1.0F, 1.0F, 6.0F, 2.0F, 0.0F, false);
			head.setTextureOffset(18, 25).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 4.0F, 2.0F, 0.0F, false);
			head.setTextureOffset(18, 25).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 4.0F, 2.0F, 0.0F, false);
			body = new ModelRenderer(this);
			body.setRotationPoint(0.0F, -22.0F, 0.0F);
			fullbody.addChild(body);
			body.setTextureOffset(0, 75).addBox(4.0F, -18.0F, -4.0F, 7.0F, 1.0F, 8.0F, 0.0F, false);
			body.setTextureOffset(0, 0).addBox(-11.0F, -17.0F, -7.0F, 22.0F, 11.0F, 14.0F, 0.0F, false);
			body.setTextureOffset(31, 25).addBox(-8.0F, 2.0F, -6.0F, 16.0F, 8.0F, 12.0F, 0.0F, false);
			body.setTextureOffset(48, 45).addBox(-7.0F, -6.0F, -5.0F, 14.0F, 8.0F, 10.0F, 0.0F, false);
			body.setTextureOffset(62, 63).addBox(9.0F, -16.0F, -5.0F, 5.0F, 7.0F, 10.0F, 0.0F, false);
			body.setTextureOffset(82, 63).addBox(2.0F, -15.0F, 7.0F, 7.0F, 7.0F, 1.0F, 0.0F, false);
			body.setTextureOffset(78, 80).addBox(-9.0F, -15.0F, 7.0F, 7.0F, 7.0F, 1.0F, 0.0F, false);
			body.setTextureOffset(58, 0).addBox(-9.0F, -15.0F, -8.0F, 18.0F, 7.0F, 1.0F, 0.0F, false);
			body.setTextureOffset(32, 63).addBox(-14.0F, -16.0F, -5.0F, 5.0F, 7.0F, 10.0F, 0.0F, false);
			body.setTextureOffset(72, 8).addBox(-11.0F, -18.0F, -4.0F, 7.0F, 1.0F, 8.0F, 0.0F, false);
			arm2 = new ModelRenderer(this);
			arm2.setRotationPoint(-13.0F, -33.0F, 0.0F);
			fullbody.addChild(arm2);
			arm2.setTextureOffset(87, 99).addBox(-2.0F, 15.0F, -2.0F, 4.0F, 4.0F, 4.0F, 0.0F, false);
			arm2.setTextureOffset(0, 41).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 7.0F, 4.0F, 0.0F, false);
			arm2.setTextureOffset(30, 80).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 21.0F, 2.0F, 0.0F, false);
			sword = new ModelRenderer(this);
			sword.setRotationPoint(0.0F, 18.0F, 0.0F);
			arm2.addChild(sword);
			sword.setTextureOffset(31, 45).addBox(-1.0F, -4.0F, 2.0F, 2.0F, 6.0F, 1.0F, 0.0F, false);
			sword.setTextureOffset(0, 25).addBox(-1.0F, -2.0F, -4.0F, 2.0F, 2.0F, 27.0F, 0.0F, false);
			sword.setTextureOffset(0, 25).addBox(-1.0F, -3.0F, -5.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			sword.setTextureOffset(0, 35).addBox(0.0F, -3.0F, 3.0F, 0.0F, 4.0F, 21.0F, 0.0F, false);
			arm1 = new ModelRenderer(this);
			arm1.setRotationPoint(14.0F, -32.0F, 0.0F);
			fullbody.addChild(arm1);
			arm1.setTextureOffset(62, 80).addBox(-3.0F, -4.0F, -2.0F, 4.0F, 7.0F, 4.0F, 0.0F, false);
			arm1.setTextureOffset(38, 80).addBox(-2.0F, -4.0F, -1.0F, 2.0F, 21.0F, 2.0F, 0.0F, false);
			arm1.setTextureOffset(52, 63).addBox(-3.0F, 14.0F, -2.0F, 4.0F, 4.0F, 4.0F, 0.0F, false);
			arm1.setTextureOffset(16, 43).addBox(-3.0F, 15.0F, 2.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			legs1 = new ModelRenderer(this);
			legs1.setRotationPoint(-4.0F, -12.0F, 0.0F);
			fullbody.addChild(legs1);
			legs1.setTextureOffset(46, 80).addBox(-1.9F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F, 0.0F, false);
			legs1.setTextureOffset(31, 33).addBox(-1.0F, 7.0F, 2.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			legs1.setTextureOffset(31, 29).addBox(-2.0F, 10.0F, 3.0F, 4.0F, 2.0F, 2.0F, 0.0F, false);
			legs1.setTextureOffset(0, 33).addBox(-3.0F, 10.0F, -3.0F, 6.0F, 2.0F, 6.0F, 0.0F, false);
			legs2 = new ModelRenderer(this);
			legs2.setRotationPoint(4.0F, -12.0F, 0.0F);
			fullbody.addChild(legs2);
			legs2.setTextureOffset(0, 25).addBox(-3.0F, 10.0F, -3.0F, 6.0F, 2.0F, 6.0F, 0.0F, false);
			legs2.setTextureOffset(31, 25).addBox(-2.0F, 10.0F, 3.0F, 4.0F, 2.0F, 2.0F, 0.0F, false);
			legs2.setTextureOffset(75, 17).addBox(-2.1F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F, 0.0F, false);
			legs2.setTextureOffset(18, 33).addBox(-1.0F, 7.0F, 2.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			fullbody.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
			this.head.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.head.rotateAngleX = f4 / (180F / (float) Math.PI);
			this.arm1.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * f1;
			this.arm2.rotateAngleX = MathHelper.cos(f * 0.6662F) * f1;
			this.legs2.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.legs1.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
		}
	}

}
