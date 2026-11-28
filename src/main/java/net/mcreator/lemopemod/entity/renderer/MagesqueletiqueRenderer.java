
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

import net.mcreator.lemopemod.entity.MagesqueletiqueEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class MagesqueletiqueRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(MagesqueletiqueEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new Modelsquelette_mage(), 0.5f) {

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_mage_squeletique.png");
					}
				};
			});
		}
	}

	// Made with Blockbench 4.7.2
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelsquelette_mage extends EntityModel<Entity> {
		private final ModelRenderer body;
		private final ModelRenderer head;
		private final ModelRenderer bone;
		private final ModelRenderer cube_r1;
		private final ModelRenderer cube_r2;
		private final ModelRenderer cube_r3;
		private final ModelRenderer leftarms;
		private final ModelRenderer cube_r4;
		private final ModelRenderer baton;
		private final ModelRenderer cube_r5;
		private final ModelRenderer cube_r6;
		private final ModelRenderer rightarm;
		private final ModelRenderer cube_r7;
		private final ModelRenderer leftlegs;
		private final ModelRenderer rightlegs;

		public Modelsquelette_mage() {
			textureWidth = 64;
			textureHeight = 64;
			body = new ModelRenderer(this);
			body.setRotationPoint(0.0F, 24.0F, 0.0F);
			body.setTextureOffset(0, 5).addBox(-1.0F, -12.0F, -2.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			body.setTextureOffset(0, 15).addBox(-4.0F, -10.0F, -3.0F, 8.0F, 8.0F, 5.0F, 0.0F, false);
			head = new ModelRenderer(this);
			head.setRotationPoint(0.0F, 13.0F, -1.0F);
			bone = new ModelRenderer(this);
			bone.setRotationPoint(0.0F, 0.3695F, -0.1121F);
			head.addChild(bone);
			setRotationAngle(bone, 0.1309F, 0.0F, 0.0F);
			bone.setTextureOffset(22, 24).addBox(-2.0F, -4.3695F, -1.8879F, 4.0F, 4.0F, 4.0F, 0.0F, false);
			bone.setTextureOffset(6, 7).addBox(-1.0F, -2.3695F, -3.8879F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			cube_r1 = new ModelRenderer(this);
			cube_r1.setRotationPoint(0.0F, 10.0F, 5.0F);
			bone.addChild(cube_r1);
			setRotationAngle(cube_r1, 0.2182F, 0.0F, 0.0F);
			cube_r1.setTextureOffset(6, 11).addBox(-1.0F, -13.0F, -8.0F, 2.0F, 1.0F, 2.0F, 0.0F, false);
			cube_r2 = new ModelRenderer(this);
			cube_r2.setRotationPoint(-2.5743F, 10.0553F, 0.1121F);
			bone.addChild(cube_r2);
			setRotationAngle(cube_r2, 0.0F, 0.0F, 0.1745F);
			cube_r2.setTextureOffset(0, 13).addBox(2.0F, -17.0F, -1.0F, 0.0F, 3.0F, 2.0F, 0.0F, false);
			cube_r3 = new ModelRenderer(this);
			cube_r3.setRotationPoint(2.5743F, 10.0553F, 0.1121F);
			bone.addChild(cube_r3);
			setRotationAngle(cube_r3, 0.0F, 0.0F, -0.1745F);
			cube_r3.setTextureOffset(16, 4).addBox(-2.0F, -17.0F, -1.0F, 0.0F, 3.0F, 2.0F, 0.0F, false);
			leftarms = new ModelRenderer(this);
			leftarms.setRotationPoint(4.0F, 16.0F, 0.0F);
			cube_r4 = new ModelRenderer(this);
			cube_r4.setRotationPoint(0.0F, 0.0F, 0.0F);
			leftarms.addChild(cube_r4);
			setRotationAngle(cube_r4, -0.2182F, 0.0F, 0.0F);
			cube_r4.setTextureOffset(16, 0).addBox(0.0F, -1.0F, -1.0F, 1.0F, 4.0F, 2.0F, 0.0F, false);
			baton = new ModelRenderer(this);
			baton.setRotationPoint(-4.0F, 8.0F, 0.0F);
			leftarms.addChild(baton);
			cube_r5 = new ModelRenderer(this);
			cube_r5.setRotationPoint(4.0F, -14.7856F, -2.7752F);
			baton.addChild(cube_r5);
			setRotationAngle(cube_r5, 0.1309F, 0.0F, 0.0F);
			cube_r5.setTextureOffset(10, 0).addBox(0.0F, 2.0F, -13.0F, 1.0F, 6.0F, 1.0F, 0.0F, false);
			cube_r6 = new ModelRenderer(this);
			cube_r6.setRotationPoint(4.0F, -8.0F, 0.0F);
			baton.addChild(cube_r6);
			setRotationAngle(cube_r6, -0.2182F, 0.0F, 0.0F);
			cube_r6.setTextureOffset(0, 0).addBox(-1.0F, 0.0F, -13.0F, 3.0F, 3.0F, 2.0F, 0.0F, false);
			cube_r6.setTextureOffset(16, 0).addBox(0.0F, 5.0F, -14.0F, 1.0F, 1.0F, 10.0F, 0.0F, false);
			cube_r6.setTextureOffset(26, 19).addBox(0.0F, 3.0F, -9.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			cube_r6.setTextureOffset(0, 0).addBox(0.0F, 2.0F, -10.0F, 1.0F, 1.0F, 14.0F, 0.0F, false);
			rightarm = new ModelRenderer(this);
			rightarm.setRotationPoint(-4.0F, 16.0F, 0.0F);
			cube_r7 = new ModelRenderer(this);
			cube_r7.setRotationPoint(0.0F, 0.0F, 0.0F);
			rightarm.addChild(cube_r7);
			setRotationAngle(cube_r7, -0.2182F, 0.0F, 0.0F);
			cube_r7.setTextureOffset(20, 4).addBox(-1.0F, -1.0F, -1.0F, 1.0F, 4.0F, 2.0F, 0.0F, false);
			leftlegs = new ModelRenderer(this);
			leftlegs.setRotationPoint(-2.0F, 22.0F, -1.0F);
			leftlegs.setTextureOffset(21, 15).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			rightlegs = new ModelRenderer(this);
			rightlegs.setRotationPoint(2.0F, 22.0F, -1.0F);
			rightlegs.setTextureOffset(0, 9).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			head.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			leftarms.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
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
			this.rightlegs.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.rightarm.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * f1;
			this.leftarms.rotateAngleX = MathHelper.cos(f * 0.6662F) * f1;
			this.head.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.head.rotateAngleX = f4 / (180F / (float) Math.PI);
			this.leftlegs.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
		}
	}

}
