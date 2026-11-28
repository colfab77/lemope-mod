
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.ArmorItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.entity.model.BipedModel;

import net.mcreator.lemopemod.itemgroup.MajbiomeItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@Lemopemodv2ModElements.ModElement.Tag
public class ArmurepapillonItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:armurepapillon_helmet")
	public static final Item helmet = null;
	@ObjectHolder("lemopemodv2:armurepapillon_chestplate")
	public static final Item body = null;
	@ObjectHolder("lemopemodv2:armurepapillon_leggings")
	public static final Item legs = null;
	@ObjectHolder("lemopemodv2:armurepapillon_boots")
	public static final Item boots = null;

	public ArmurepapillonItem(Lemopemodv2ModElements instance) {
		super(instance, 137);
	}

	@Override
	public void initElements() {
		IArmorMaterial armormaterial = new IArmorMaterial() {
			@Override
			public int getDurability(EquipmentSlotType slot) {
				return new int[]{13, 15, 16, 11}[slot.getIndex()] * 25;
			}

			@Override
			public int getDamageReductionAmount(EquipmentSlotType slot) {
				return new int[]{3, 6, 7, 2}[slot.getIndex()];
			}

			@Override
			public int getEnchantability() {
				return 30;
			}

			@Override
			public net.minecraft.util.SoundEvent getSoundEvent() {
				return (net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(""));
			}

			@Override
			public Ingredient getRepairMaterial() {
				return Ingredient.EMPTY;
			}

			@OnlyIn(Dist.CLIENT)
			@Override
			public String getName() {
				return "armurepapillon";
			}

			@Override
			public float getToughness() {
				return 3f;
			}

			@Override
			public float getKnockbackResistance() {
				return 0.1f;
			}
		};
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.HEAD, new Item.Properties().group(MajbiomeItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedHead = new Modelarmure_papillon_tete().armorHead;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_papillon_tete.png";
			}
		}.setRegistryName("armurepapillon_helmet"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.CHEST, new Item.Properties().group(MajbiomeItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedBody = new Modelarmure_papillon().armorBody;
				armorModel.bipedLeftArm = new Modelarmure_papillon().armorLeftArm;
				armorModel.bipedRightArm = new Modelarmure_papillon().armorRightArm;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_papillon.png";
			}
		}.setRegistryName("armurepapillon_chestplate"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.LEGS, new Item.Properties().group(MajbiomeItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new Modelarmure_papillon_jambes().armorLeftLeg;
				armorModel.bipedRightLeg = new Modelarmure_papillon_jambes().armorRightLeg;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_papillon_jambes.png";
			}
		}.setRegistryName("armurepapillon_leggings"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.FEET, new Item.Properties().group(MajbiomeItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new Modelarmure_papillon().armorLeftBoot;
				armorModel.bipedRightLeg = new Modelarmure_papillon().armorRightBoot;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_papillon.png";
			}
		}.setRegistryName("armurepapillon_boots"));
	}

	// Made with Blockbench 4.7.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelarmure_papillon_jambes extends EntityModel<Entity> {
		private final ModelRenderer armorLeftLeg;
		private final ModelRenderer armorRightLeg;

		public Modelarmure_papillon_jambes() {
			textureWidth = 128;
			textureHeight = 128;
			armorLeftLeg = new ModelRenderer(this);
			armorLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			armorLeftLeg.setTextureOffset(0, 0).addBox(-2.0F, 1.0F, -3.0F, 4.0F, 7.0F, 1.0F, 0.0F, false);
			armorLeftLeg.setTextureOffset(11, 0).addBox(-1.5F, 3.0F, -4.0F, 3.0F, 3.0F, 1.0F, 0.0F, false);
			armorRightLeg = new ModelRenderer(this);
			armorRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			armorRightLeg.setTextureOffset(0, 9).addBox(-2.0F, 1.0F, -3.0F, 4.0F, 7.0F, 1.0F, 0.0F, false);
			armorRightLeg.setTextureOffset(11, 10).addBox(-1.5F, 3.0F, -4.0F, 3.0F, 3.0F, 1.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			armorLeftLeg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			armorRightLeg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
		}
	}

	// Made with Blockbench 4.7.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelarmure_papillon_tete extends EntityModel<Entity> {
		private final ModelRenderer armorHead;

		public Modelarmure_papillon_tete() {
			textureWidth = 128;
			textureHeight = 128;
			armorHead = new ModelRenderer(this);
			armorHead.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorHead.setTextureOffset(12, 0).addBox(-1.0F, -8.0F, -5.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			armorHead.setTextureOffset(0, 0).addBox(-4.0F, -6.5F, -5.0F, 3.0F, 1.0F, 1.0F, 0.0F, false);
			armorHead.setTextureOffset(0, 3).addBox(1.0F, -6.5F, -5.0F, 3.0F, 1.0F, 1.0F, 0.0F, false);
			armorHead.setTextureOffset(0, 0).addBox(4.0F, -6.5F, -5.0F, 1.0F, 1.0F, 9.0F, 0.0F, false);
			armorHead.setTextureOffset(0, 13).addBox(-5.0F, -6.5F, -5.0F, 1.0F, 1.0F, 9.0F, 0.0F, false);
			armorHead.setTextureOffset(0, 10).addBox(-5.0F, -6.5F, 4.0F, 10.0F, 1.0F, 1.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			armorHead.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
		}
	}

	// Made with Blockbench 4.7.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelarmure_papillon extends EntityModel<Entity> {
		private final ModelRenderer armorBody;
		private final ModelRenderer Body_r1;
		private final ModelRenderer rwing;
		private final ModelRenderer lwing;
		private final ModelRenderer armorHead;
		private final ModelRenderer armorRightArm;
		private final ModelRenderer armorLeftArm;
		private final ModelRenderer armorLeftLeg;
		private final ModelRenderer armorLeftBoot;
		private final ModelRenderer armorRightLeg;
		private final ModelRenderer armorRightBoot;

		public Modelarmure_papillon() {
			textureWidth = 128;
			textureHeight = 128;
			armorBody = new ModelRenderer(this);
			armorBody.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorBody.setTextureOffset(60, 35).addBox(-2.0F, 3.0F, 3.0F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			Body_r1 = new ModelRenderer(this);
			Body_r1.setRotationPoint(0.0F, 6.0F, -2.5F);
			armorBody.addChild(Body_r1);
			setRotationAngle(Body_r1, 0.0F, 0.0F, -0.5672F);
			Body_r1.setTextureOffset(54, 24).addBox(-1.0F, 7.0F, -0.5F, 2.0F, 1.0F, 6.0F, 0.0F, false);
			Body_r1.setTextureOffset(54, 17).addBox(-1.0F, -8.0F, -0.5F, 2.0F, 1.0F, 6.0F, 0.0F, false);
			Body_r1.setTextureOffset(54, 31).addBox(-1.0F, -7.0F, 4.5F, 2.0F, 14.0F, 1.0F, 0.0F, false);
			Body_r1.setTextureOffset(0, 58).addBox(-1.0F, -7.0F, -0.5F, 2.0F, 14.0F, 1.0F, 0.0F, false);
			rwing = new ModelRenderer(this);
			rwing.setRotationPoint(-2.5F, 5.5F, 3.75F);
			armorBody.addChild(rwing);
			rwing.setTextureOffset(0, 0).addBox(-26.5F, -10.5F, 0.0F, 27.0F, 29.0F, 0.0F, 0.0F, false);
			lwing = new ModelRenderer(this);
			lwing.setRotationPoint(2.5F, 5.5F, 3.75F);
			armorBody.addChild(lwing);
			lwing.setTextureOffset(0, 0).addBox(-0.5F, -10.5F, 0.0F, 27.0F, 29.0F, 0.0F, 0.0F, true);
			armorHead = new ModelRenderer(this);
			armorHead.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorHead.setTextureOffset(54, 17).addBox(-1.0F, -8.0F, -5.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			armorHead.setTextureOffset(64, 24).addBox(-4.0F, -6.5F, -5.0F, 3.0F, 1.0F, 1.0F, 0.0F, false);
			armorHead.setTextureOffset(63, 55).addBox(1.0F, -6.5F, -5.0F, 3.0F, 1.0F, 1.0F, 0.0F, false);
			armorHead.setTextureOffset(54, 0).addBox(4.0F, -6.5F, -5.0F, 1.0F, 1.0F, 9.0F, 0.0F, false);
			armorHead.setTextureOffset(45, 49).addBox(-5.0F, -6.5F, -5.0F, 1.0F, 1.0F, 9.0F, 0.0F, false);
			armorHead.setTextureOffset(54, 10).addBox(-5.0F, -6.5F, 4.0F, 10.0F, 1.0F, 1.0F, 0.0F, false);
			armorRightArm = new ModelRenderer(this);
			armorRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
			armorRightArm.setTextureOffset(6, 58).addBox(-4.0F, -2.0F, -2.0F, 1.0F, 6.0F, 4.0F, 0.0F, false);
			armorRightArm.setTextureOffset(62, 59).addBox(-3.0F, -2.0F, -3.0F, 4.0F, 3.0F, 1.0F, 0.0F, false);
			armorRightArm.setTextureOffset(62, 41).addBox(-3.0F, -2.0F, 2.0F, 4.0F, 3.0F, 1.0F, 0.0F, false);
			armorLeftArm = new ModelRenderer(this);
			armorLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
			armorLeftArm.setTextureOffset(56, 42).addBox(3.0F, -2.0F, -2.0F, 1.0F, 6.0F, 4.0F, 0.0F, false);
			armorLeftArm.setTextureOffset(62, 12).addBox(-1.0F, -2.0F, -3.0F, 4.0F, 3.0F, 1.0F, 0.0F, false);
			armorLeftArm.setTextureOffset(50, 59).addBox(-1.0F, -2.0F, 2.0F, 4.0F, 3.0F, 1.0F, 0.0F, false);
			armorLeftLeg = new ModelRenderer(this);
			armorLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			armorLeftLeg.setTextureOffset(26, 58).addBox(-2.0F, 1.0F, -3.0F, 4.0F, 7.0F, 1.0F, 0.0F, false);
			armorLeftLeg.setTextureOffset(54, 5).addBox(-1.5F, 3.0F, -4.0F, 3.0F, 3.0F, 1.0F, 0.0F, false);
			armorLeftBoot = new ModelRenderer(this);
			armorLeftBoot.setRotationPoint(1.9F, 12.0F, 0.0F);
			armorLeftBoot.setTextureOffset(64, 16).addBox(-2.0F, 10.0F, -3.0F, 4.0F, 2.0F, 1.0F, 0.0F, false);
			armorLeftBoot.setTextureOffset(49, 0).addBox(-2.0F, 12.0F, -2.0F, 4.0F, 0.0F, 5.0F, 0.0F, false);
			armorLeftBoot.setTextureOffset(55, 59).addBox(2.0F, 10.0F, -3.0F, 1.0F, 1.0F, 5.0F, 0.0F, false);
			armorLeftBoot.setTextureOffset(43, 59).addBox(-3.0F, 10.0F, -3.0F, 1.0F, 1.0F, 5.0F, 0.0F, false);
			armorLeftBoot.setTextureOffset(60, 33).addBox(-3.0F, 10.0F, 2.0F, 6.0F, 1.0F, 1.0F, 0.0F, false);
			armorRightLeg = new ModelRenderer(this);
			armorRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			armorRightLeg.setTextureOffset(16, 58).addBox(-2.0F, 1.0F, -3.0F, 4.0F, 7.0F, 1.0F, 0.0F, false);
			armorRightLeg.setTextureOffset(64, 19).addBox(-1.5F, 3.0F, -4.0F, 3.0F, 3.0F, 1.0F, 0.0F, false);
			armorRightBoot = new ModelRenderer(this);
			armorRightBoot.setRotationPoint(-1.9F, 12.0F, 0.0F);
			armorRightBoot.setTextureOffset(63, 52).addBox(-2.0F, 10.0F, -3.0F, 4.0F, 2.0F, 1.0F, 0.0F, false);
			armorRightBoot.setTextureOffset(49, 12).addBox(-2.0F, 12.0F, -2.0F, 4.0F, 0.0F, 5.0F, 0.0F, false);
			armorRightBoot.setTextureOffset(36, 58).addBox(2.0F, 10.0F, -3.0F, 1.0F, 1.0F, 5.0F, 0.0F, false);
			armorRightBoot.setTextureOffset(56, 52).addBox(-3.0F, 10.0F, -3.0F, 1.0F, 1.0F, 5.0F, 0.0F, false);
			armorRightBoot.setTextureOffset(60, 31).addBox(-3.0F, 10.0F, 2.0F, 6.0F, 1.0F, 1.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			armorBody.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			armorHead.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			armorRightArm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			armorLeftArm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			armorLeftLeg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			armorLeftBoot.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			armorRightLeg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			armorRightBoot.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
		}
	}

}
