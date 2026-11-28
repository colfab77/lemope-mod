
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

import net.mcreator.lemopemod.entity.MoutonverdoyantTonduEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class MoutonverdoyantTonduRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(MoutonverdoyantTonduEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new ModelMouton_verdoyant(), 0.5f) {

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_mouton_verdoyant_tondu.png");
					}
				};
			});
		}
	}

	// Made with Blockbench 4.9.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class ModelMouton_verdoyant extends EntityModel<Entity> {
		private final ModelRenderer all;
		private final ModelRenderer body;
		private final ModelRenderer llegs1;
		private final ModelRenderer llegs;
		private final ModelRenderer llegs2;
		private final ModelRenderer rlegs;
		private final ModelRenderer rlegs1;
		private final ModelRenderer rlegs2;
		private final ModelRenderer head;
		private final ModelRenderer cube_r1;

		public ModelMouton_verdoyant() {
			textureWidth = 128;
			textureHeight = 128;
			all = new ModelRenderer(this);
			all.setRotationPoint(0.0F, 24.0F, 0.0F);
			body = new ModelRenderer(this);
			body.setRotationPoint(0.0F, 0.0F, 0.0F);
			all.addChild(body);
			body.setTextureOffset(0, 0).addBox(-6.0F, -17.0F, -11.0F, 13.0F, 12.0F, 23.0F, 0.0F, false);
			body.setTextureOffset(0, 35).addBox(-5.0F, -16.0F, -10.0F, 11.0F, 11.0F, 22.0F, 0.0F, false);
			llegs1 = new ModelRenderer(this);
			llegs1.setRotationPoint(-3.5F, -5.5F, 0.5F);
			all.addChild(llegs1);
			llegs1.setTextureOffset(0, 35).addBox(-1.5F, 0.5F, -1.5F, 3.0F, 5.0F, 3.0F, 0.0F, false);
			llegs = new ModelRenderer(this);
			llegs.setRotationPoint(-3.5F, -5.5F, -7.5F);
			all.addChild(llegs);
			llegs.setTextureOffset(0, 35).addBox(-1.5F, 0.5F, -1.5F, 3.0F, 5.0F, 3.0F, 0.0F, false);
			llegs2 = new ModelRenderer(this);
			llegs2.setRotationPoint(-3.5F, -5.5F, 8.5F);
			all.addChild(llegs2);
			llegs2.setTextureOffset(0, 35).addBox(-1.5F, 0.5F, -1.5F, 3.0F, 5.0F, 3.0F, 0.0F, false);
			rlegs = new ModelRenderer(this);
			rlegs.setRotationPoint(4.5F, -5.5F, -7.5F);
			all.addChild(rlegs);
			rlegs.setTextureOffset(0, 35).addBox(-1.5F, 0.5F, -1.5F, 3.0F, 5.0F, 3.0F, 0.0F, true);
			rlegs1 = new ModelRenderer(this);
			rlegs1.setRotationPoint(4.5F, -5.5F, 0.5F);
			all.addChild(rlegs1);
			rlegs1.setTextureOffset(0, 35).addBox(-1.5F, 0.5F, -1.5F, 3.0F, 5.0F, 3.0F, 0.0F, true);
			rlegs2 = new ModelRenderer(this);
			rlegs2.setRotationPoint(4.5F, -5.5F, 8.5F);
			all.addChild(rlegs2);
			rlegs2.setTextureOffset(0, 35).addBox(-1.5F, 0.5F, -1.5F, 3.0F, 5.0F, 3.0F, 0.0F, true);
			head = new ModelRenderer(this);
			head.setRotationPoint(0.0F, -15.6674F, -9.6702F);
			all.addChild(head);
			head.setTextureOffset(44, 35).addBox(-3.0F, -2.3326F, -6.3298F, 6.0F, 6.0F, 6.0F, 0.0F, false);
			cube_r1 = new ModelRenderer(this);
			cube_r1.setRotationPoint(4.0F, 0.6674F, -3.3298F);
			head.addChild(cube_r1);
			setRotationAngle(cube_r1, -0.3927F, 0.0F, 0.0F);
			cube_r1.setTextureOffset(0, 0).addBox(-10.0F, -5.0F, -3.0F, 3.0F, 5.0F, 5.0F, 0.0F, false);
			cube_r1.setTextureOffset(0, 0).addBox(-1.0F, -5.0F, -3.0F, 3.0F, 5.0F, 5.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			all.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
			this.head.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.head.rotateAngleX = f4 / (180F / (float) Math.PI);
			this.rlegs2.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.rlegs1.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
			this.llegs.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
			this.llegs1.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.llegs2.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
			this.rlegs.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
		}
	}

}
