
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

import net.mcreator.lemopemod.entity.ElemetaireacierEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class ElemetaireacierRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(ElemetaireacierEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new Modelelementaire_acier(), 0.5f) {

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_elementaire_metal.png");
					}
				};
			});
		}
	}

	// Made with Blockbench 4.6.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelelementaire_acier extends EntityModel<Entity> {
		private final ModelRenderer cadreroue;
		private final ModelRenderer roue;
		private final ModelRenderer body;
		private final ModelRenderer rightarm;
		private final ModelRenderer bone;
		private final ModelRenderer leftarm;
		private final ModelRenderer bone2;
		private final ModelRenderer head;
		private final ModelRenderer bb_main;

		public Modelelementaire_acier() {
			textureWidth = 64;
			textureHeight = 64;
			cadreroue = new ModelRenderer(this);
			cadreroue.setRotationPoint(0.0F, 19.0F, 0.0F);
			setRotationAngle(cadreroue, 0.1745F, 0.0F, 0.0F);
			cadreroue.setTextureOffset(0, 11).addBox(-1.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			cadreroue.setTextureOffset(0, 25).addBox(0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			cadreroue.setTextureOffset(19, 13).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			roue = new ModelRenderer(this);
			roue.setRotationPoint(0.0F, 23.0F, 1.0F);
			roue.setTextureOffset(0, 0).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			body = new ModelRenderer(this);
			body.setRotationPoint(0.0F, 16.0F, 0.0F);
			setRotationAngle(body, 0.1309F, 0.0F, 0.0F);
			body.setTextureOffset(0, 11).addBox(-3.5F, -3.0114F, -2.7615F, 7.0F, 3.0F, 5.0F, 0.0F, false);
			body.setTextureOffset(12, 25).addBox(4.5F, -7.0114F, -2.7615F, 1.0F, 5.0F, 5.0F, 0.0F, false);
			body.setTextureOffset(0, 25).addBox(-5.5F, -7.0114F, -2.7615F, 1.0F, 5.0F, 5.0F, 0.0F, false);
			body.setTextureOffset(0, 0).addBox(-4.5F, -7.0114F, -3.7615F, 9.0F, 4.0F, 7.0F, 0.0F, false);
			rightarm = new ModelRenderer(this);
			rightarm.setRotationPoint(-6.0F, -4.0114F, -0.2615F);
			body.addChild(rightarm);
			setRotationAngle(rightarm, 0.0F, -0.3054F, 0.0F);
			rightarm.setTextureOffset(18, 19).addBox(-4.5F, -2.0F, -1.5F, 6.0F, 3.0F, 3.0F, 0.0F, false);
			bone = new ModelRenderer(this);
			bone.setRotationPoint(-4.0F, 0.0F, 0.0F);
			rightarm.addChild(bone);
			setRotationAngle(bone, 0.0F, -1.1345F, 0.0F);
			bone.setTextureOffset(19, 25).addBox(-11.5F, -2.0F, 0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			bone.setTextureOffset(7, 25).addBox(-11.5F, -2.0F, -1.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			bone.setTextureOffset(19, 11).addBox(-11.5F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			bone.setTextureOffset(24, 31).addBox(-9.5F, -2.0F, -1.5F, 2.0F, 3.0F, 3.0F, 0.0F, false);
			bone.setTextureOffset(25, 2).addBox(-7.5F, -1.0F, -0.5F, 7.0F, 1.0F, 1.0F, 0.0F, false);
			leftarm = new ModelRenderer(this);
			leftarm.setRotationPoint(6.0F, -4.0114F, -0.2615F);
			body.addChild(leftarm);
			setRotationAngle(leftarm, 0.0F, 0.3054F, 0.0F);
			leftarm.setTextureOffset(0, 19).addBox(-1.5F, -2.0F, -1.5F, 6.0F, 3.0F, 3.0F, 0.0F, false);
			bone2 = new ModelRenderer(this);
			bone2.setRotationPoint(4.0F, 0.0F, 0.0F);
			leftarm.addChild(bone2);
			setRotationAngle(bone2, 0.0F, 1.1345F, 0.0F);
			bone2.setTextureOffset(25, 0).addBox(0.5F, -1.0F, -0.5F, 7.0F, 1.0F, 1.0F, 0.0F, false);
			bone2.setTextureOffset(32, 4).addBox(7.5F, -2.0F, -1.5F, 2.0F, 3.0F, 3.0F, 0.0F, false);
			bone2.setTextureOffset(25, 4).addBox(9.5F, -2.0F, -1.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			bone2.setTextureOffset(0, 4).addBox(9.5F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			bone2.setTextureOffset(15, 19).addBox(9.5F, -2.0F, 0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			head = new ModelRenderer(this);
			head.setRotationPoint(0.0F, 7.9886F, -0.2615F);
			body.addChild(head);
			head.setTextureOffset(24, 25).addBox(-1.5F, -18.0F, -1.5F, 3.0F, 3.0F, 3.0F, 0.0F, false);
			head.setTextureOffset(13, 25).addBox(-0.5F, -21.0F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			bb_main = new ModelRenderer(this);
			bb_main.setRotationPoint(0.0F, 24.0F, 0.0F);
			bb_main.setTextureOffset(24, 11).addBox(-1.5F, -9.0F, -1.5F, 3.0F, 4.0F, 3.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			cadreroue.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			roue.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			bb_main.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
			this.head.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.head.rotateAngleX = f4 / (180F / (float) Math.PI);
			this.rightarm.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * f1;
			this.roue.rotateAngleX = f2;
			this.leftarm.rotateAngleX = MathHelper.cos(f * 0.6662F) * f1;
		}
	}

}
