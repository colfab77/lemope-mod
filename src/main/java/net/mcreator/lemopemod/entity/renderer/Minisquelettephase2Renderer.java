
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

import net.mcreator.lemopemod.entity.Minisquelettephase2Entity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class Minisquelettephase2Renderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(Minisquelettephase2Entity.entity, renderManager -> {
				return new MobRenderer(renderManager, new Modelmini_squelette_phase2(), 0.5f) {

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_mini_squelette_phase_2.png");
					}
				};
			});
		}
	}

	// Made with Blockbench 4.6.5
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelmini_squelette_phase2 extends EntityModel<Entity> {
		private final ModelRenderer all;
		private final ModelRenderer larm;
		private final ModelRenderer cube_r1;
		private final ModelRenderer sword;
		private final ModelRenderer rarm;
		private final ModelRenderer cube_r2;
		private final ModelRenderer cube_r3;
		private final ModelRenderer head;
		private final ModelRenderer casque;
		private final ModelRenderer cube_r4;
		private final ModelRenderer cube_r5;
		private final ModelRenderer cube_r6;
		private final ModelRenderer cube_r7;
		private final ModelRenderer cube_r8;
		private final ModelRenderer llegs;
		private final ModelRenderer rlegs;
		private final ModelRenderer body1;
		private final ModelRenderer cube_r9;
		private final ModelRenderer body;

		public Modelmini_squelette_phase2() {
			textureWidth = 64;
			textureHeight = 64;
			all = new ModelRenderer(this);
			all.setRotationPoint(0.0F, 24.0F, 0.0F);
			setRotationAngle(all, 0.0F, 3.1416F, 0.0F);
			larm = new ModelRenderer(this);
			larm.setRotationPoint(-4.0F, -11.0F, 0.0F);
			all.addChild(larm);
			cube_r1 = new ModelRenderer(this);
			cube_r1.setRotationPoint(0.0F, 0.0F, 0.0F);
			larm.addChild(cube_r1);
			setRotationAngle(cube_r1, 0.0F, 0.6981F, -0.6981F);
			cube_r1.setTextureOffset(0, 15).addBox(-5.0F, 0.0F, -0.5F, 5.0F, 2.0F, 1.0F, 0.0F, false);
			sword = new ModelRenderer(this);
			sword.setRotationPoint(-2.0F, 2.0F, 3.0F);
			larm.addChild(sword);
			setRotationAngle(sword, -0.2618F, 0.0F, 0.0F);
			sword.setTextureOffset(10, 0).addBox(-0.5F, -0.3F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			sword.setTextureOffset(34, -1).addBox(0.0F, -10.3F, -0.5F, 0.0F, 10.0F, 1.0F, 0.0F, true);
			sword.setTextureOffset(36, -1).addBox(0.0F, -8.3F, -1.5F, 0.0F, 8.0F, 1.0F, 0.0F, true);
			sword.setTextureOffset(38, -1).addBox(0.0F, -8.3F, 0.5F, 0.0F, 8.0F, 1.0F, 0.0F, true);
			sword.setTextureOffset(0, 5).addBox(-0.5F, -0.3F, -2.5F, 1.0F, 0.0F, 5.0F, 0.0F, false);
			rarm = new ModelRenderer(this);
			rarm.setRotationPoint(4.0F, -11.0F, 0.0F);
			all.addChild(rarm);
			cube_r2 = new ModelRenderer(this);
			cube_r2.setRotationPoint(2.0F, 3.0F, 3.0F);
			rarm.addChild(cube_r2);
			setRotationAngle(cube_r2, 0.1213F, -0.2642F, 0.1898F);
			cube_r2.setTextureOffset(20, 19).addBox(1.4208F, -2.0126F, -1.5738F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			cube_r2.setTextureOffset(34, 3).addBox(0.4208F, -7.0126F, -3.5738F, 1.0F, 14.0F, 8.0F, 0.0F, false);
			cube_r3 = new ModelRenderer(this);
			cube_r3.setRotationPoint(0.0F, 0.0F, 0.0F);
			rarm.addChild(cube_r3);
			setRotationAngle(cube_r3, 0.0F, -0.6981F, 0.6981F);
			cube_r3.setTextureOffset(0, 25).addBox(0.0F, 0.0F, -0.5F, 5.0F, 2.0F, 1.0F, 0.0F, false);
			head = new ModelRenderer(this);
			head.setRotationPoint(0.0F, -13.0F, 0.0F);
			all.addChild(head);
			setRotationAngle(head, -0.0873F, 0.0F, 0.0F);
			head.setTextureOffset(13, 10).addBox(-2.0F, -4.0872F, -2.0038F, 4.0F, 4.0F, 5.0F, 0.0F, false);
			head.setTextureOffset(22, 26).addBox(-2.0F, -0.0872F, 2.9962F, 4.0F, 1.0F, 0.0F, 0.0F, false);
			casque = new ModelRenderer(this);
			casque.setRotationPoint(-1.0F, 13.0F, 0.0F);
			head.addChild(casque);
			casque.setTextureOffset(17, 30).addBox(-1.1745F, -17.0038F, -2.0F, 5.0F, 4.0F, 0.0F, 0.0F, false);
			casque.setTextureOffset(0, 30).addBox(-2.0F, -18.0F, -2.0F, 6.0F, 1.0F, 5.0F, 0.0F, false);
			casque.setTextureOffset(35, 29).addBox(-2.0F, -17.0F, -2.0F, 1.0F, 4.0F, 5.0F, 0.0F, false);
			cube_r4 = new ModelRenderer(this);
			cube_r4.setRotationPoint(3.001F, -17.0436F, 0.0F);
			casque.addChild(cube_r4);
			cube_r4.setTextureOffset(22, 29).addBox(0.0F, 0.0F, -2.0F, 1.0F, 4.0F, 5.0F, 0.0F, false);
			cube_r5 = new ModelRenderer(this);
			cube_r5.setRotationPoint(-3.1948F, -16.5553F, 1.0F);
			casque.addChild(cube_r5);
			setRotationAngle(cube_r5, 0.0F, 0.0F, 1.309F);
			cube_r5.setTextureOffset(38, 25).addBox(-2.6605F, -1.1466F, -1.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			cube_r6 = new ModelRenderer(this);
			cube_r6.setRotationPoint(-1.0F, -17.0F, 0.0F);
			casque.addChild(cube_r6);
			setRotationAngle(cube_r6, 0.0F, 0.0F, 0.5672F);
			cube_r6.setTextureOffset(38, 25).addBox(-2.0F, 0.0F, 0.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			cube_r7 = new ModelRenderer(this);
			cube_r7.setRotationPoint(3.3119F, -15.9736F, 0.0F);
			casque.addChild(cube_r7);
			setRotationAngle(cube_r7, 0.0F, 0.0F, -1.309F);
			cube_r7.setTextureOffset(30, 25).addBox(2.0F, 1.0F, 0.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			cube_r8 = new ModelRenderer(this);
			cube_r8.setRotationPoint(3.0F, -18.0F, 0.0F);
			casque.addChild(cube_r8);
			setRotationAngle(cube_r8, 0.0F, 0.0F, -0.5672F);
			cube_r8.setTextureOffset(30, 25).addBox(0.0F, 1.0F, 0.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			llegs = new ModelRenderer(this);
			llegs.setRotationPoint(-2.0F, -3.0F, 0.0F);
			all.addChild(llegs);
			llegs.setTextureOffset(0, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.0F, false);
			rlegs = new ModelRenderer(this);
			rlegs.setRotationPoint(2.0F, -3.0F, 0.0F);
			all.addChild(rlegs);
			rlegs.setTextureOffset(12, 25).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.0F, false);
			body1 = new ModelRenderer(this);
			body1.setRotationPoint(0.0F, 24.0F, 0.0F);
			body1.setTextureOffset(10, 0).addBox(-4.0F, -11.0F, -2.0F, 8.0F, 4.0F, 4.0F, 0.0F, false);
			body1.setTextureOffset(30, 18).addBox(-0.5F, -11.0F, 1.0F, 1.0F, 6.0F, 1.0F, 0.0F, false);
			body1.setTextureOffset(0, 19).addBox(-3.0F, -5.0F, -2.0F, 6.0F, 2.0F, 4.0F, 0.0F, false);
			cube_r9 = new ModelRenderer(this);
			cube_r9.setRotationPoint(0.5F, -11.0F, 1.0F);
			body1.addChild(cube_r9);
			setRotationAngle(cube_r9, 0.5672F, 0.0F, 0.0F);
			cube_r9.setTextureOffset(0, 18).addBox(-1.0F, -3.0F, -0.7321F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			body = new ModelRenderer(this);
			body.setRotationPoint(0.0F, 0.0F, 0.0F);
			body1.addChild(body);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			all.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			body1.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
			this.larm.rotateAngleX = MathHelper.cos(f * 0.6662F) * f1;
			this.rlegs.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.head.rotateAngleY = f3 / (180F / (float) Math.PI);
			this.head.rotateAngleX = f4 / (180F / (float) Math.PI);
			this.llegs.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
			this.rarm.rotateAngleX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * f1;
		}
	}

}
