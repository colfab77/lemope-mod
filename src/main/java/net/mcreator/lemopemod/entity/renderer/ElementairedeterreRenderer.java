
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

import net.mcreator.lemopemod.entity.ElementairedeterreEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class ElementairedeterreRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(ElementairedeterreEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new Modelelementaire_de_pierre(), 0.5f) {

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_elementaire_de_terre.png");
					}
				};
			});
		}
	}

	// Made with Blockbench 4.6.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelelementaire_de_pierre extends EntityModel<Entity> {
		private final ModelRenderer body;
		private final ModelRenderer head;
		private final ModelRenderer rightleg1;
		private final ModelRenderer rightleg2;
		private final ModelRenderer leftleg3;
		private final ModelRenderer leftleg2;
		private final ModelRenderer tail;

		public Modelelementaire_de_pierre() {
			textureWidth = 64;
			textureHeight = 64;
			body = new ModelRenderer(this);
			body.setRotationPoint(0.0F, 24.0F, 0.0F);
			body.setTextureOffset(0, 0).addBox(-4.0F, -6.0F, -6.0F, 7.0F, 4.0F, 12.0F, 0.0F, false);
			body.setTextureOffset(0, 16).addBox(-1.0F, -14.0F, -3.0F, 1.0F, 8.0F, 7.0F, 0.0F, false);
			head = new ModelRenderer(this);
			head.setRotationPoint(-0.5F, 18.0F, -4.0F);
			head.setTextureOffset(16, 16).addBox(-2.5F, -4.0F, -4.0F, 5.0F, 4.0F, 5.0F, 0.0F, false);
			head.setTextureOffset(0, 8).addBox(-1.5F, -3.0F, -5.0F, 3.0F, 3.0F, 1.0F, 0.0F, false);
			head.setTextureOffset(0, 0).addBox(-0.5F, -8.0F, -3.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			rightleg1 = new ModelRenderer(this);
			rightleg1.setRotationPoint(-4.0F, 19.0F, -5.0F);
			rightleg1.setTextureOffset(6, 2).addBox(-1.0F, 4.0F, -2.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			rightleg1.setTextureOffset(24, 25).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 5.0F, 2.0F, 0.0F, false);
			rightleg2 = new ModelRenderer(this);
			rightleg2.setRotationPoint(-4.0F, 19.0F, 5.0F);
			rightleg2.setTextureOffset(6, 0).addBox(-1.0F, 4.0F, -2.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			rightleg2.setTextureOffset(18, 25).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 5.0F, 2.0F, 0.0F, false);
			leftleg3 = new ModelRenderer(this);
			leftleg3.setRotationPoint(3.0F, 19.0F, -5.0F);
			leftleg3.setTextureOffset(0, 2).addBox(0.0F, 4.0F, -2.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			leftleg3.setTextureOffset(9, 16).addBox(0.0F, 0.0F, -1.0F, 1.0F, 5.0F, 2.0F, 0.0F, false);
			leftleg2 = new ModelRenderer(this);
			leftleg2.setRotationPoint(3.0F, 19.0F, 5.0F);
			leftleg2.setTextureOffset(0, 0).addBox(0.0F, 4.0F, -2.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			leftleg2.setTextureOffset(0, 16).addBox(0.0F, 0.0F, -1.0F, 1.0F, 5.0F, 2.0F, 0.0F, false);
			tail = new ModelRenderer(this);
			tail.setRotationPoint(-0.5F, 18.0F, 6.0F);
			tail.setTextureOffset(9, 25).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 2.0F, 7.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			head.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rightleg1.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rightleg2.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			leftleg3.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			leftleg2.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			tail.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
			this.head.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.head.rotateAngleX = f4 / (180F / (float) Math.PI);
			this.rightleg2.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
			this.tail.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.leftleg3.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.rightleg1.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.leftleg2.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
		}
	}

}
