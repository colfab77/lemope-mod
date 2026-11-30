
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

import net.mcreator.lemopemod.entity.MonturesquelettiquenonsquelettiqueEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class MonturesquelettiquenonsquelettiqueRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(MonturesquelettiquenonsquelettiqueEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new Modelmonture_squelettique(), 0.5f) {

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_monture_non_squelette.png");
					}
				};
			});
		}
	}

	// Made with Blockbench 4.7.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelmonture_squelettique extends EntityModel<Entity> {
		private final ModelRenderer all;
		private final ModelRenderer rlegs1;
		private final ModelRenderer rlegs;
		private final ModelRenderer cube_r1;
		private final ModelRenderer cube_r2;
		private final ModelRenderer cube_r3;
		private final ModelRenderer cube_r4;
		private final ModelRenderer llegs1;
		private final ModelRenderer llegs;
		private final ModelRenderer cube_r5;
		private final ModelRenderer cube_r6;
		private final ModelRenderer cube_r7;
		private final ModelRenderer cube_r8;
		private final ModelRenderer head;
		private final ModelRenderer cube_r9;
		private final ModelRenderer cube_r10;
		private final ModelRenderer body;
		private final ModelRenderer cube_r11;
		private final ModelRenderer cube_r12;
		private final ModelRenderer cube_r13;

		public Modelmonture_squelettique() {
			textureWidth = 64;
			textureHeight = 64;
			all = new ModelRenderer(this);
			all.setRotationPoint(0.0F, 24.0F, 0.0F);
			rlegs1 = new ModelRenderer(this);
			rlegs1.setRotationPoint(-4.5F, -13.0F, 0.0F);
			all.addChild(rlegs1);
			rlegs1.setTextureOffset(44, 45).addBox(-1.0F, -1.025F, -5.925F, 1.0F, 6.0F, 6.0F, 0.0F, false);
			rlegs = new ModelRenderer(this);
			rlegs.setRotationPoint(5.0F, 13.0F, 0.0F);
			rlegs1.addChild(rlegs);
			setRotationAngle(rlegs, -0.3927F, 0.0F, 0.0F);
			rlegs.setTextureOffset(0, 19).addBox(-6.75F, -3.6594F, -3.2336F, 1.0F, 4.0F, 3.0F, 0.0F, false);
			cube_r1 = new ModelRenderer(this);
			cube_r1.setRotationPoint(-6.0F, -4.5F, 0.0F);
			rlegs.addChild(cube_r1);
			setRotationAngle(cube_r1, 0.829F, 0.0F, 0.0F);
			cube_r1.setTextureOffset(0, 0).addBox(-0.75F, -8.6043F, -3.7775F, 1.0F, 9.0F, 3.0F, 0.0F, false);
			cube_r2 = new ModelRenderer(this);
			cube_r2.setRotationPoint(-6.0F, 0.0F, -4.5F);
			rlegs.addChild(cube_r2);
			setRotationAngle(cube_r2, 0.4013F, 0.2013F, 0.0846F);
			cube_r2.setTextureOffset(16, 53).addBox(-1.5907F, 0.7363F, -3.53F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r3 = new ModelRenderer(this);
			cube_r3.setRotationPoint(-6.0F, 0.0F, -4.5F);
			rlegs.addChild(cube_r3);
			setRotationAngle(cube_r3, 0.4013F, -0.2013F, -0.0846F);
			cube_r3.setTextureOffset(30, 49).addBox(0.5907F, 0.7363F, -3.455F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r4 = new ModelRenderer(this);
			cube_r4.setRotationPoint(-6.0F, 0.0F, 0.0F);
			rlegs.addChild(cube_r4);
			setRotationAngle(cube_r4, 0.3927F, 0.0F, 0.0F);
			cube_r4.setTextureOffset(48, 28).addBox(-0.75F, -0.9858F, 0.426F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r4.setTextureOffset(20, 48).addBox(-1.5F, -0.9858F, -3.574F, 3.0F, 1.0F, 4.0F, 0.0F, false);
			llegs1 = new ModelRenderer(this);
			llegs1.setRotationPoint(4.0F, -13.0F, -1.0F);
			all.addChild(llegs1);
			llegs1.setTextureOffset(36, 39).addBox(0.5F, -1.025F, -4.925F, 1.0F, 6.0F, 6.0F, 0.0F, false);
			llegs = new ModelRenderer(this);
			llegs.setRotationPoint(2.0F, 13.0F, 1.0F);
			llegs1.addChild(llegs);
			setRotationAngle(llegs, -0.3927F, 0.0F, 0.0F);
			llegs.setTextureOffset(27, 20).addBox(-0.75F, -3.6594F, -3.2336F, 1.0F, 4.0F, 3.0F, 0.0F, false);
			cube_r5 = new ModelRenderer(this);
			cube_r5.setRotationPoint(0.0F, 0.0F, -4.5F);
			llegs.addChild(cube_r5);
			setRotationAngle(cube_r5, 0.4051F, -0.2415F, -0.1022F);
			cube_r5.setTextureOffset(50, 4).addBox(0.5999F, 0.7363F, -3.4747F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r6 = new ModelRenderer(this);
			cube_r6.setRotationPoint(0.0F, 0.0F, -3.0F);
			llegs.addChild(cube_r6);
			setRotationAngle(cube_r6, 0.3981F, 0.1611F, 0.0674F);
			cube_r6.setTextureOffset(52, 44).addBox(-1.3379F, 0.1623F, -4.8006F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r7 = new ModelRenderer(this);
			cube_r7.setRotationPoint(0.0F, 0.0F, 0.0F);
			llegs.addChild(cube_r7);
			setRotationAngle(cube_r7, 0.3927F, 0.0F, 0.0F);
			cube_r7.setTextureOffset(48, 23).addBox(-0.75F, -0.9608F, 0.376F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r7.setTextureOffset(44, 39).addBox(-1.5F, -0.9858F, -3.574F, 3.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r8 = new ModelRenderer(this);
			cube_r8.setRotationPoint(0.0F, -4.5F, 0.0F);
			llegs.addChild(cube_r8);
			setRotationAngle(cube_r8, 0.829F, 0.0F, 0.0F);
			cube_r8.setTextureOffset(0, 47).addBox(-0.75F, -8.6043F, -3.7775F, 1.0F, 9.0F, 3.0F, 0.0F, false);
			head = new ModelRenderer(this);
			head.setRotationPoint(0.0F, -18.5F, -16.5F);
			all.addChild(head);
			head.setTextureOffset(18, 39).addBox(-3.0F, -3.025F, -13.425F, 6.0F, 6.0F, 3.0F, 0.0F, false);
			head.setTextureOffset(0, 19).addBox(-4.5F, -3.025F, -10.425F, 9.0F, 7.0F, 9.0F, 0.0F, false);
			head.setTextureOffset(8, 54).addBox(4.5F, -1.525F, -7.425F, 1.0F, 3.0F, 3.0F, 0.0F, false);
			head.setTextureOffset(12, 35).addBox(-5.5F, -1.525F, -7.425F, 1.0F, 3.0F, 3.0F, 0.0F, false);
			cube_r9 = new ModelRenderer(this);
			cube_r9.setRotationPoint(0.0F, -2.5F, -3.0F);
			head.addChild(cube_r9);
			setRotationAngle(cube_r9, -0.5672F, 0.0F, 0.0F);
			cube_r9.setTextureOffset(8, 47).addBox(-1.5F, -2.9121F, -2.178F, 3.0F, 4.0F, 3.0F, 0.0F, false);
			cube_r9.setTextureOffset(0, 35).addBox(-1.5F, -1.4121F, -3.678F, 3.0F, 6.0F, 6.0F, 0.0F, false);
			cube_r10 = new ModelRenderer(this);
			cube_r10.setRotationPoint(0.0F, 2.0F, -9.0F);
			head.addChild(cube_r10);
			setRotationAngle(cube_r10, 0.4363F, 0.0F, 0.0F);
			cube_r10.setTextureOffset(43, 0).addBox(-3.0F, 0.2815F, -4.7035F, 6.0F, 1.0F, 3.0F, 0.0F, false);
			body = new ModelRenderer(this);
			body.setRotationPoint(0.0F, 0.0F, 0.0F);
			all.addChild(body);
			body.setTextureOffset(0, 0).addBox(-4.5F, -17.025F, -11.925F, 9.0F, 7.0F, 12.0F, 0.0F, false);
			cube_r11 = new ModelRenderer(this);
			cube_r11.setRotationPoint(0.0F, -13.5F, 12.0F);
			body.addChild(cube_r11);
			setRotationAngle(cube_r11, 0.0873F, 0.0F, 0.0F);
			cube_r11.setTextureOffset(30, 0).addBox(-1.5F, 0.1552F, -3.0804F, 3.0F, 3.0F, 7.0F, 0.0F, false);
			cube_r12 = new ModelRenderer(this);
			cube_r12.setRotationPoint(0.0F, -15.0F, 1.5F);
			body.addChild(cube_r12);
			setRotationAngle(cube_r12, -0.2182F, 0.0F, 0.0F);
			cube_r12.setTextureOffset(24, 23).addBox(-3.0F, -0.2396F, -2.6802F, 6.0F, 4.0F, 12.0F, 0.0F, false);
			cube_r13 = new ModelRenderer(this);
			cube_r13.setRotationPoint(0.0F, -16.5F, -10.5F);
			body.addChild(cube_r13);
			setRotationAngle(cube_r13, -0.3491F, 0.0F, 0.0F);
			cube_r13.setTextureOffset(33, 10).addBox(-3.0F, -0.0964F, -8.5055F, 6.0F, 4.0F, 9.0F, 0.0F, false);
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
			this.llegs1.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
			this.head.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.head.rotateAngleX = f4 / (180F / (float) Math.PI);
			this.rlegs1.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
		}
	}

}
