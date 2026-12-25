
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

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@Lemopemodv2ModElements.ModElement.Tag
public class ArmuresquelettiquedebaseItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:armuresquelettiquedebase_helmet")
	public static final Item helmet = null;
	@ObjectHolder("lemopemodv2:armuresquelettiquedebase_chestplate")
	public static final Item body = null;
	@ObjectHolder("lemopemodv2:armuresquelettiquedebase_leggings")
	public static final Item legs = null;
	@ObjectHolder("lemopemodv2:armuresquelettiquedebase_boots")
	public static final Item boots = null;

	public ArmuresquelettiquedebaseItem(Lemopemodv2ModElements instance) {
		super(instance, 294);
	}

	@Override
	public void initElements() {
		IArmorMaterial armormaterial = new IArmorMaterial() {
			@Override
			public int getDurability(EquipmentSlotType slot) {
				return new int[]{13, 15, 16, 11}[slot.getIndex()] * 45;
			}

			@Override
			public int getDamageReductionAmount(EquipmentSlotType slot) {
				return new int[]{3, 6, 6, 3}[slot.getIndex()];
			}

			@Override
			public int getEnchantability() {
				return 9;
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
				return "armuresquelettiquedebase";
			}

			@Override
			public float getToughness() {
				return 2f;
			}

			@Override
			public float getKnockbackResistance() {
				return 0f;
			}
		};
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.HEAD, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedHead = new Modelarmure_squeletique_de_base().Head;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_squeletique_de_base.png";
			}
		}.setRegistryName("armuresquelettiquedebase_helmet"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.CHEST, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedBody = new Modelarmure_squeletique_de_base().Body;
				armorModel.bipedLeftArm = new Modelarmure_squeletique_de_base().LeftArm;
				armorModel.bipedRightArm = new Modelarmure_squeletique_de_base().RightArm;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_squeletique_de_base.png";
			}
		}.setRegistryName("armuresquelettiquedebase_chestplate"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.LEGS, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new Modelarmure_squeletique_de_base().LeftLeg;
				armorModel.bipedRightLeg = new Modelarmure_squeletique_de_base().RightLeg;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_squeletique_de_base.png";
			}
		}.setRegistryName("armuresquelettiquedebase_leggings"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.FEET, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new Modelarmure_squeletique_de_base().Leftboots2;
				armorModel.bipedRightLeg = new Modelarmure_squeletique_de_base().Rightboots2;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_squeletique_de_base.png";
			}
		}.setRegistryName("armuresquelettiquedebase_boots"));
	}

	// Made with Blockbench 4.7.2
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelarmure_squeletique_de_base extends EntityModel<Entity> {
		private final ModelRenderer Head;
		private final ModelRenderer Head_r1;
		private final ModelRenderer Head_r2;
		private final ModelRenderer Body;
		private final ModelRenderer Body_r1;
		private final ModelRenderer Body_r2;
		private final ModelRenderer Body_r3;
		private final ModelRenderer Body_r4;
		private final ModelRenderer Body_r5;
		private final ModelRenderer Body_r6;
		private final ModelRenderer RightArm;
		private final ModelRenderer LeftArm;
		private final ModelRenderer Rightboots2;
		private final ModelRenderer Leftboots2;
		private final ModelRenderer LeftLeg;
		private final ModelRenderer RightLeg;

		public Modelarmure_squeletique_de_base() {
			textureWidth = 128;
			textureHeight = 128;
			Head = new ModelRenderer(this);
			Head.setRotationPoint(0.0F, 0.0F, 0.0F);
			Head.setTextureOffset(0, 14).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 1.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(37, 57).addBox(-1.0F, -11.0F, -4.0F, 2.0F, 1.0F, 3.0F, 0.0F, false);
			Head.setTextureOffset(23, 57).addBox(-1.0F, -11.0F, 0.0F, 2.0F, 1.0F, 3.0F, 0.0F, false);
			Head.setTextureOffset(32, 21).addBox(-4.0F, -10.0F, -5.0F, 8.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 5).addBox(-1.0F, -9.0F, -5.0F, 2.0F, 5.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 5).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 1.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(0, 23).addBox(-4.0F, -9.0F, 4.0F, 8.0F, 8.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(26, 8).addBox(4.0F, -9.0F, -2.0F, 1.0F, 6.0F, 6.0F, 0.0F, false);
			Head.setTextureOffset(0, 43).addBox(5.0F, -8.0F, -1.0F, 2.0F, 4.0F, 4.0F, 0.0F, false);
			Head.setTextureOffset(36, 0).addBox(10.8505F, -9.3815F, -0.1F, 6.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(34, 10).addBox(-17.1495F, -9.3815F, -0.1F, 6.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(14, 40).addBox(-7.0F, -8.0F, -1.0F, 2.0F, 4.0F, 4.0F, 0.0F, false);
			Head.setTextureOffset(18, 23).addBox(4.0F, -9.0F, -4.0F, 1.0F, 4.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(0, 14).addBox(-5.0F, -9.0F, -4.0F, 1.0F, 4.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(18, 23).addBox(-5.0F, -9.0F, -2.0F, 1.0F, 6.0F, 6.0F, 0.0F, false);
			Head_r1 = new ModelRenderer(this);
			Head_r1.setRotationPoint(12.4569F, -5.767F, 0.9F);
			Head.addChild(Head_r1);
			setRotationAngle(Head_r1, 0.0F, 0.0F, -0.48F);
			Head_r1.setTextureOffset(26, 23).addBox(-5.548F, -4.347F, -1.5F, 6.0F, 3.0F, 3.0F, 0.0F, false);
			Head_r2 = new ModelRenderer(this);
			Head_r2.setRotationPoint(-4.5431F, -5.767F, 0.9F);
			Head.addChild(Head_r2);
			setRotationAngle(Head_r2, 0.0F, 0.0F, 0.48F);
			Head_r2.setTextureOffset(0, 32).addBox(-7.548F, -0.653F, -1.5F, 6.0F, 3.0F, 3.0F, 0.0F, false);
			Body = new ModelRenderer(this);
			Body.setRotationPoint(0.0F, 0.0F, 0.0F);
			setRotationAngle(Body, 0.0F, 3.1416F, 0.0F);
			Body.setTextureOffset(32, 38).addBox(-3.0F, -1.0F, 2.0F, 6.0F, 8.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(32, 29).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 8.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(0, 0).addBox(-8.0F, -1.0F, -2.0F, 16.0F, 1.0F, 4.0F, 0.0F, false);
			Body.setTextureOffset(45, 34).addBox(-6.0F, -2.0F, -2.0F, 3.0F, 1.0F, 4.0F, 0.0F, false);
			Body.setTextureOffset(41, 23).addBox(-4.0F, -3.0F, -1.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
			Body.setTextureOffset(32, 5).addBox(3.0F, -3.0F, -1.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
			Body.setTextureOffset(44, 23).addBox(3.0F, -2.0F, -2.0F, 3.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r1 = new ModelRenderer(this);
			Body_r1.setRotationPoint(-7.0F, 0.5567F, 3.3515F);
			Body.addChild(Body_r1);
			setRotationAngle(Body_r1, -0.6109F, 0.0F, 0.0F);
			Body_r1.setTextureOffset(34, 5).addBox(-1.0F, -0.5F, -2.0F, 5.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r1.setTextureOffset(14, 35).addBox(10.0F, -0.5F, -2.0F, 5.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r1.setTextureOffset(54, 26).addBox(10.0F, -1.5F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r1.setTextureOffset(54, 21).addBox(3.0F, -1.5F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r2 = new ModelRenderer(this);
			Body_r2.setRotationPoint(4.0F, 0.5567F, -3.3515F);
			Body.addChild(Body_r2);
			setRotationAngle(Body_r2, 0.6109F, 0.0F, 0.0F);
			Body_r2.setTextureOffset(36, 16).addBox(-1.0F, -0.5F, -2.0F, 5.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r2.setTextureOffset(16, 55).addBox(-1.0F, -1.5F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r2.setTextureOffset(30, 55).addBox(-8.0F, -1.5F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r2.setTextureOffset(0, 38).addBox(-12.0F, -0.5F, -2.0F, 5.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r3 = new ModelRenderer(this);
			Body_r3.setRotationPoint(11.0F, -0.6892F, 0.3435F);
			Body.addChild(Body_r3);
			setRotationAngle(Body_r3, -0.1745F, 0.0F, 0.0F);
			Body_r3.setTextureOffset(4, 20).addBox(-8.0F, -1.5F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body_r3.setTextureOffset(24, 11).addBox(-15.0F, -1.5F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body_r4 = new ModelRenderer(this);
			Body_r4.setRotationPoint(4.0F, 0.1512F, -3.2737F);
			Body.addChild(Body_r4);
			setRotationAngle(Body_r4, 0.3927F, 0.0F, 0.0F);
			Body_r4.setTextureOffset(4, 14).addBox(-8.0F, -1.5F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body_r4.setTextureOffset(0, 20).addBox(-1.0F, -1.5F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body_r5 = new ModelRenderer(this);
			Body_r5.setRotationPoint(-4.6561F, -0.0947F, 0.0F);
			Body.addChild(Body_r5);
			setRotationAngle(Body_r5, 0.0F, 0.0F, -0.48F);
			Body_r5.setTextureOffset(46, 10).addBox(-4.548F, -2.347F, -2.0F, 2.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r6 = new ModelRenderer(this);
			Body_r6.setRotationPoint(12.6561F, -0.0947F, 0.0F);
			Body.addChild(Body_r6);
			setRotationAngle(Body_r6, 0.0F, 0.0F, 0.48F);
			Body_r6.setTextureOffset(46, 28).addBox(-4.548F, 1.347F, -2.0F, 2.0F, 1.0F, 4.0F, 0.0F, false);
			RightArm = new ModelRenderer(this);
			RightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
			setRotationAngle(RightArm, 0.0F, 3.1416F, 0.0F);
			RightArm.setTextureOffset(0, 54).addBox(-3.0F, 2.0F, -3.0F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(26, 43).addBox(-4.0F, 2.0F, -2.0F, 1.0F, 5.0F, 4.0F, 0.0F, false);
			RightArm.setTextureOffset(52, 45).addBox(-3.0F, 2.0F, 2.0F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			LeftArm = new ModelRenderer(this);
			LeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
			setRotationAngle(LeftArm, 0.0F, 3.1416F, 0.0F);
			LeftArm.setTextureOffset(42, 43).addBox(3.0F, 2.0F, -2.0F, 1.0F, 5.0F, 4.0F, 0.0F, false);
			LeftArm.setTextureOffset(54, 15).addBox(-1.0F, 2.0F, 2.0F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(54, 7).addBox(-1.0F, 2.0F, -3.0F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			Rightboots2 = new ModelRenderer(this);
			Rightboots2.setRotationPoint(-1.9F, 12.0F, 0.0F);
			Rightboots2.setTextureOffset(8, 43).addBox(-1.0F, 9.0F, -3.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Rightboots2.setTextureOffset(0, 2).addBox(-2.0F, 11.0F, -3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Rightboots2.setTextureOffset(0, 0).addBox(1.0F, 11.0F, -3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Rightboots2.setTextureOffset(24, 5).addBox(-2.0F, 11.0F, 2.0F, 4.0F, 1.0F, 1.0F, 0.0F, false);
			Rightboots2.setTextureOffset(38, 52).addBox(2.0F, 11.0F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			Rightboots2.setTextureOffset(24, 52).addBox(-3.0F, 11.0F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			Leftboots2 = new ModelRenderer(this);
			Leftboots2.setRotationPoint(1.9F, 12.0F, 0.0F);
			Leftboots2.setTextureOffset(4, 11).addBox(1.0F, 11.0F, -3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Leftboots2.setTextureOffset(22, 40).addBox(-2.0F, 11.0F, 2.0F, 4.0F, 1.0F, 1.0F, 0.0F, false);
			Leftboots2.setTextureOffset(10, 54).addBox(2.0F, 11.0F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			Leftboots2.setTextureOffset(44, 53).addBox(-3.0F, 11.0F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			Leftboots2.setTextureOffset(0, 11).addBox(-2.0F, 11.0F, -3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Leftboots2.setTextureOffset(24, 7).addBox(-1.0F, 9.0F, -3.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			LeftLeg = new ModelRenderer(this);
			LeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			setRotationAngle(LeftLeg, 0.0F, 3.1416F, 0.0F);
			LeftLeg.setTextureOffset(32, 48).addBox(2.0F, 0.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			LeftLeg.setTextureOffset(18, 48).addBox(-3.0F, 0.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			LeftLeg.setTextureOffset(51, 51).addBox(-2.0F, 0.0F, 2.0F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(54, 0).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 3.0F, 1.0F, 0.0F, false);
			RightLeg = new ModelRenderer(this);
			RightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			setRotationAngle(RightLeg, 0.0F, 3.1416F, 0.0F);
			RightLeg.setTextureOffset(48, 0).addBox(2.0F, 0.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			RightLeg.setTextureOffset(8, 47).addBox(-3.0F, 0.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			RightLeg.setTextureOffset(48, 39).addBox(-2.0F, 0.0F, 2.0F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(55, 33).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 3.0F, 1.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			Head.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			Body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			RightArm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			LeftArm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			Rightboots2.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			Leftboots2.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			LeftLeg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			RightLeg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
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
