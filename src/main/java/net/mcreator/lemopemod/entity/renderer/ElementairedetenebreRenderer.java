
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

import net.mcreator.lemopemod.entity.ElementairedetenebreEntity;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@OnlyIn(Dist.CLIENT)
public class ElementairedetenebreRenderer {
	public static class ModelRegisterHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public void registerModels(ModelRegistryEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(ElementairedetenebreEntity.entity, renderManager -> {
				return new MobRenderer(renderManager, new Modelelementaire_de_tenebre(), 0.4f) {

					@Override
					public ResourceLocation getEntityTexture(Entity entity) {
						return new ResourceLocation("lemopemodv2:textures/entities/texture_elementaire_de_tenebre.png");
					}
				};
			});
		}
	}

	// Made with Blockbench 4.6.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelelementaire_de_tenebre extends EntityModel<Entity> {
		private final ModelRenderer all;
		private final ModelRenderer leftlegs;
		private final ModelRenderer rightlegs;
		private final ModelRenderer body;
		private final ModelRenderer head;
		private final ModelRenderer rorreil_r1;
		private final ModelRenderer gorreil_r1;
		private final ModelRenderer rightdent_r1;
		private final ModelRenderer leftdent_r1;

		public Modelelementaire_de_tenebre() {
			textureWidth = 64;
			textureHeight = 64;
			all = new ModelRenderer(this);
			all.setRotationPoint(0.0F, 25.0F, 0.0F);
			leftlegs = new ModelRenderer(this);
			leftlegs.setRotationPoint(1.5F, -2.0F, 0.0F);
			all.addChild(leftlegs);
			leftlegs.setTextureOffset(11, 32).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			rightlegs = new ModelRenderer(this);
			rightlegs.setRotationPoint(-0.5F, -3.0F, 0.0F);
			all.addChild(rightlegs);
			rightlegs.setTextureOffset(32, 17).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			body = new ModelRenderer(this);
			body.setRotationPoint(0.0F, 0.0F, 0.0F);
			all.addChild(body);
			body.setTextureOffset(0, 22).addBox(-1.0F, -7.0F, -0.5F, 3.0F, 4.0F, 2.0F, 0.0F, false);
			head = new ModelRenderer(this);
			head.setRotationPoint(0.0F, 0.0F, 0.0F);
			all.addChild(head);
			head.setTextureOffset(0, 0).addBox(-3.0F, -13.0F, -2.0F, 7.0F, 6.0F, 5.0F, 0.0F, false);
			rorreil_r1 = new ModelRenderer(this);
			rorreil_r1.setRotationPoint(2.0498F, -1.5297F, 1.0306F);
			head.addChild(rorreil_r1);
			setRotationAngle(rorreil_r1, 0.0871F, 0.0076F, -0.1739F);
			rorreil_r1.setTextureOffset(26, 25).addBox(-9.0F, -9.0F, 0.0F, 3.0F, 2.0F, 1.0F, 0.0F, false);
			rorreil_r1.setTextureOffset(24, 5).addBox(-9.0F, -13.0F, 1.0F, 3.0F, 4.0F, 1.0F, 0.0F, false);
			rorreil_r1.setTextureOffset(25, 31).addBox(-9.0F, -7.0F, 0.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			rorreil_r1.setTextureOffset(0, 17).addBox(-9.0F, -17.0F, 1.0F, 7.0F, 4.0F, 1.0F, 0.0F, false);
			rorreil_r1.setTextureOffset(18, 22).addBox(-10.0F, -17.0F, 0.0F, 1.0F, 8.0F, 1.0F, 0.0F, false);
			rorreil_r1.setTextureOffset(14, 22).addBox(-2.0F, -21.0F, 0.0F, 1.0F, 9.0F, 1.0F, 0.0F, false);
			rorreil_r1.setTextureOffset(0, 29).addBox(-5.0F, -13.0F, 0.0F, 3.0F, 1.0F, 1.0F, 0.0F, false);
			rorreil_r1.setTextureOffset(0, 11).addBox(-9.0F, -18.0F, 0.0F, 7.0F, 1.0F, 2.0F, 0.0F, false);
			rorreil_r1.setTextureOffset(28, 10).addBox(-4.0F, -21.0F, 0.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			rorreil_r1.setTextureOffset(26, 28).addBox(-6.0F, -20.0F, 0.0F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			rorreil_r1.setTextureOffset(29, 31).addBox(-8.0F, -19.0F, 0.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			rorreil_r1.setTextureOffset(16, 11).addBox(-7.0F, -19.0F, 1.0F, 5.0F, 1.0F, 1.0F, 0.0F, false);
			rorreil_r1.setTextureOffset(17, 31).addBox(-6.0F, -13.0F, 0.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			gorreil_r1 = new ModelRenderer(this);
			gorreil_r1.setRotationPoint(-2.0384F, -1.7027F, 0.986F);
			head.addChild(gorreil_r1);
			setRotationAngle(gorreil_r1, 0.0859F, -0.0151F, 0.1739F);
			gorreil_r1.setTextureOffset(10, 22).addBox(2.0F, -21.0F, 0.0F, 1.0F, 9.0F, 1.0F, 0.0F, false);
			gorreil_r1.setTextureOffset(27, 0).addBox(3.0F, -21.0F, 0.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			gorreil_r1.setTextureOffset(28, 14).addBox(5.0F, -20.0F, 0.0F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			gorreil_r1.setTextureOffset(0, 14).addBox(3.0F, -18.0F, 0.0F, 7.0F, 1.0F, 2.0F, 0.0F, false);
			gorreil_r1.setTextureOffset(16, 14).addBox(3.0F, -19.0F, 1.0F, 5.0F, 1.0F, 1.0F, 0.0F, false);
			gorreil_r1.setTextureOffset(31, 4).addBox(7.0F, -19.0F, 0.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			gorreil_r1.setTextureOffset(21, 31).addBox(9.0F, -7.0F, 0.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			gorreil_r1.setTextureOffset(26, 22).addBox(7.0F, -9.0F, 0.0F, 3.0F, 2.0F, 1.0F, 0.0F, false);
			gorreil_r1.setTextureOffset(22, 22).addBox(10.0F, -17.0F, 0.0F, 1.0F, 8.0F, 1.0F, 0.0F, false);
			gorreil_r1.setTextureOffset(5, 31).addBox(3.0F, -13.0F, 0.0F, 3.0F, 1.0F, 1.0F, 0.0F, false);
			gorreil_r1.setTextureOffset(0, 0).addBox(6.0F, -13.0F, 0.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			gorreil_r1.setTextureOffset(19, 0).addBox(7.0F, -13.0F, 1.0F, 3.0F, 4.0F, 1.0F, 0.0F, false);
			gorreil_r1.setTextureOffset(16, 17).addBox(3.0F, -17.0F, 1.0F, 7.0F, 4.0F, 1.0F, 0.0F, false);
			rightdent_r1 = new ModelRenderer(this);
			rightdent_r1.setRotationPoint(-4.5859F, -2.4714F, -0.7833F);
			head.addChild(rightdent_r1);
			setRotationAngle(rightdent_r1, -0.1186F, 0.1284F, 0.8214F);
			rightdent_r1.setTextureOffset(0, 32).addBox(-1.0F, -6.5F, -1.8415F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			leftdent_r1 = new ModelRenderer(this);
			leftdent_r1.setRotationPoint(-3.6593F, -3.4677F, -0.6075F);
			head.addChild(leftdent_r1);
			setRotationAngle(leftdent_r1, -0.1293F, 0.1176F, 0.7341F);
			leftdent_r1.setTextureOffset(32, 6).addBox(1.0F, -6.5F, -1.8415F, 1.0F, 1.0F, 1.0F, 0.0F, false);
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
			this.rightlegs.rotateAngleX = MathHelper.cos(f * 1.0F) * 1.0F * f1;
			this.leftlegs.rotateAngleX = MathHelper.cos(f * 1.0F) * -1.0F * f1;
		}
	}

}
