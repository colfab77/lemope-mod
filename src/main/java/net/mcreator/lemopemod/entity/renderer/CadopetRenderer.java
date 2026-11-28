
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

import net.mcreator.lemopemod.entity.CadopetEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class CadopetRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(CadopetEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new ModelCadopet(), 0.5f) {

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_cadopet.png");
					}
				};
			});
		}
	}

	// Made with Blockbench 4.6.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class ModelCadopet extends EntityModel<Entity> {
		private final ModelRenderer bone2;
		private final ModelRenderer cube_r1;
		private final ModelRenderer cube_r2;
		private final ModelRenderer bone;
		private final ModelRenderer cube_r3;
		private final ModelRenderer cube_r4;
		private final ModelRenderer leftleg;
		private final ModelRenderer rightleg;
		private final ModelRenderer bb_main;
		private final ModelRenderer cube_r5;

		public ModelCadopet() {
			textureWidth = 128;
			textureHeight = 128;
			bone2 = new ModelRenderer(this);
			bone2.setRotationPoint(1.5F, 6.0F, 0.0F);
			setRotationAngle(bone2, 0.0F, 0.0F, -0.0436F);
			cube_r1 = new ModelRenderer(this);
			cube_r1.setRotationPoint(1.5F, 0.0F, 0.0F);
			bone2.addChild(cube_r1);
			setRotationAngle(cube_r1, 0.0F, 0.0F, -0.3927F);
			cube_r1.setTextureOffset(6, 0).addBox(7.0F, -6.0F, -1.0F, 1.0F, 6.0F, 2.0F, 0.0F, false);
			cube_r1.setTextureOffset(48, 13).addBox(-1.0F, -1.0F, -1.0F, 9.0F, 1.0F, 2.0F, 0.0F, false);
			cube_r2 = new ModelRenderer(this);
			cube_r2.setRotationPoint(1.5F, 0.0F, 0.0F);
			bone2.addChild(cube_r2);
			setRotationAngle(cube_r2, 0.0F, 0.0F, -0.9163F);
			cube_r2.setTextureOffset(40, 30).addBox(-1.0F, -2.0F, -1.0F, 11.0F, 1.0F, 2.0F, 0.0F, false);
			bone = new ModelRenderer(this);
			bone.setRotationPoint(-3.0F, 6.0F, 0.0F);
			cube_r3 = new ModelRenderer(this);
			cube_r3.setRotationPoint(0.0F, 0.0F, 0.0F);
			bone.addChild(cube_r3);
			setRotationAngle(cube_r3, 0.0F, 0.0F, 0.3927F);
			cube_r3.setTextureOffset(48, 0).addBox(-9.0F, -1.0F, -1.0F, 10.0F, 1.0F, 2.0F, 0.0F, false);
			cube_r3.setTextureOffset(0, 0).addBox(-9.0F, -7.0F, -1.0F, 1.0F, 6.0F, 2.0F, 0.0F, false);
			cube_r4 = new ModelRenderer(this);
			cube_r4.setRotationPoint(0.0F, 0.0F, 0.0F);
			bone.addChild(cube_r4);
			setRotationAngle(cube_r4, 0.0F, 0.0F, 0.9163F);
			cube_r4.setTextureOffset(0, 40).addBox(-11.0F, -2.0F, -1.0F, 12.0F, 1.0F, 2.0F, 0.0F, false);
			leftleg = new ModelRenderer(this);
			leftleg.setRotationPoint(4.0F, 22.0F, 0.0F);
			leftleg.setTextureOffset(37, 33).addBox(-2.0F, 1.0F, -6.0F, 4.0F, 1.0F, 7.0F, 0.0F, false);
			leftleg.setTextureOffset(0, 8).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			rightleg = new ModelRenderer(this);
			rightleg.setRotationPoint(-4.0F, 22.0F, 0.0F);
			rightleg.setTextureOffset(21, 40).addBox(-2.0F, 1.0F, -6.0F, 4.0F, 1.0F, 7.0F, 0.0F, false);
			rightleg.setTextureOffset(8, 8).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			bb_main = new ModelRenderer(this);
			bb_main.setRotationPoint(0.0F, 24.0F, 0.0F);
			bb_main.setTextureOffset(0, 0).addBox(-8.0F, -17.0F, -8.0F, 16.0F, 14.0F, 16.0F, 0.0F, false);
			bb_main.setTextureOffset(20, 48).addBox(-9.0F, -17.0F, -2.0F, 1.0F, 14.0F, 4.0F, 0.0F, false);
			bb_main.setTextureOffset(0, 43).addBox(8.0F, -18.0F, -2.0F, 1.0F, 15.0F, 4.0F, 0.0F, false);
			bb_main.setTextureOffset(0, 35).addBox(-9.0F, -18.0F, -2.0F, 18.0F, 1.0F, 4.0F, 0.0F, false);
			bb_main.setTextureOffset(0, 30).addBox(-9.0F, -3.0F, -2.0F, 18.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r5 = new ModelRenderer(this);
			cube_r5.setRotationPoint(8.0F, -8.0F, -10.0F);
			bb_main.addChild(cube_r5);
			setRotationAngle(cube_r5, 0.0F, 1.5708F, 0.0F);
			cube_r5.setTextureOffset(48, 3).addBox(-8.0F, 5.0F, -10.0F, 7.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r5.setTextureOffset(48, 8).addBox(-19.0F, 5.0F, -10.0F, 7.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r5.setTextureOffset(52, 33).addBox(-19.0F, -10.0F, -10.0F, 7.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r5.setTextureOffset(53, 41).addBox(-8.0F, -10.0F, -10.0F, 7.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r5.setTextureOffset(10, 43).addBox(-2.0F, -9.0F, -10.0F, 1.0F, 14.0F, 4.0F, 0.0F, false);
			cube_r5.setTextureOffset(43, 41).addBox(-19.0F, -9.0F, -10.0F, 1.0F, 14.0F, 4.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			bone2.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			bone.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			leftleg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rightleg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			bb_main.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
			this.rightleg.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.leftleg.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
		}
	}

}
