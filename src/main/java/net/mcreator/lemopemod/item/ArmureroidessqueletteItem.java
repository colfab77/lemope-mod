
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
public class ArmureroidessqueletteItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:armureroidessquelette_helmet")
	public static final Item helmet = null;
	@ObjectHolder("lemopemodv2:armureroidessquelette_chestplate")
	public static final Item body = null;
	@ObjectHolder("lemopemodv2:armureroidessquelette_leggings")
	public static final Item legs = null;
	@ObjectHolder("lemopemodv2:armureroidessquelette_boots")
	public static final Item boots = null;

	public ArmureroidessqueletteItem(Lemopemodv2ModElements instance) {
		super(instance, 292);
	}

	@Override
	public void initElements() {
		IArmorMaterial armormaterial = new IArmorMaterial() {
			@Override
			public int getDurability(EquipmentSlotType slot) {
				return new int[]{13, 15, 16, 11}[slot.getIndex()] * 120;
			}

			@Override
			public int getDamageReductionAmount(EquipmentSlotType slot) {
				return new int[]{10, 13, 15, 9}[slot.getIndex()];
			}

			@Override
			public int getEnchantability() {
				return 60;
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
				return "armureroidessquelette";
			}

			@Override
			public float getToughness() {
				return 9f;
			}

			@Override
			public float getKnockbackResistance() {
				return 0.5f;
			}
		};
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.HEAD, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedHead = new ModelArmure_roi_squelette_casque().Head;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_roi_squelette_casque.png";
			}
		}.setRegistryName("armureroidessquelette_helmet"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.CHEST, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedBody = new ModelArmure_roi_squelette().Body;
				armorModel.bipedLeftArm = new ModelArmure_roi_squelette().LeftArm;
				armorModel.bipedRightArm = new ModelArmure_roi_squelette().RightArm;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_roi_squelette.png";
			}
		}.setRegistryName("armureroidessquelette_chestplate"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.LEGS, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new ModelArmure_roi_squelette_jambiere().LeftLeg;
				armorModel.bipedRightLeg = new ModelArmure_roi_squelette_jambiere().RightLeg;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_roi_squelette_jambiere.png";
			}
		}.setRegistryName("armureroidessquelette_leggings"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.FEET, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new ModelArmure_roi_squelette().LeftBoots;
				armorModel.bipedRightLeg = new ModelArmure_roi_squelette().RightBoots;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_roi_squelette.png";
			}
		}.setRegistryName("armureroidessquelette_boots"));
	}

	// Made with Blockbench 4.7.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class ModelArmure_roi_squelette extends EntityModel<Entity> {
		private final ModelRenderer Head;
		private final ModelRenderer Head_r1;
		private final ModelRenderer Head_r2;
		private final ModelRenderer Head_r3;
		private final ModelRenderer Head_r4;
		private final ModelRenderer Head_r5;
		private final ModelRenderer Head_r6;
		private final ModelRenderer Head_r7;
		private final ModelRenderer Head_r8;
		private final ModelRenderer Head_r9;
		private final ModelRenderer Head_r10;
		private final ModelRenderer Head_r11;
		private final ModelRenderer Head_r12;
		private final ModelRenderer Head_r13;
		private final ModelRenderer Head_r14;
		private final ModelRenderer Body;
		private final ModelRenderer Body_r1;
		private final ModelRenderer Body_r2;
		private final ModelRenderer Body_r3;
		private final ModelRenderer Body_r4;
		private final ModelRenderer Body_r5;
		private final ModelRenderer RightArm;
		private final ModelRenderer RightArm_r1;
		private final ModelRenderer RightArm_r2;
		private final ModelRenderer RightArm_r3;
		private final ModelRenderer RightArm_r4;
		private final ModelRenderer RightArm_r5;
		private final ModelRenderer RightArm_r6;
		private final ModelRenderer RightArm_r7;
		private final ModelRenderer RightArm_r8;
		private final ModelRenderer RightArm_r9;
		private final ModelRenderer RightArm_r10;
		private final ModelRenderer RightArm_r11;
		private final ModelRenderer LeftArm;
		private final ModelRenderer RightArm_r12;
		private final ModelRenderer RightArm_r13;
		private final ModelRenderer RightArm_r14;
		private final ModelRenderer RightArm_r15;
		private final ModelRenderer RightArm_r16;
		private final ModelRenderer RightArm_r17;
		private final ModelRenderer RightArm_r18;
		private final ModelRenderer RightArm_r19;
		private final ModelRenderer RightArm_r20;
		private final ModelRenderer RightArm_r21;
		private final ModelRenderer RightArm_r22;
		private final ModelRenderer RightLeg;
		private final ModelRenderer LeftLeg;
		private final ModelRenderer LeftBoots;
		private final ModelRenderer RightLeg_r1;
		private final ModelRenderer RightBoots;
		private final ModelRenderer RightLeg_r2;

		public ModelArmure_roi_squelette() {
			textureWidth = 128;
			textureHeight = 128;
			Head = new ModelRenderer(this);
			Head.setRotationPoint(0.0F, 0.0F, 0.0F);
			Head.setTextureOffset(30, 31).addBox(4.0F, -9.0F, -4.0F, 1.0F, 2.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(6, 33).addBox(-5.0F, -9.0F, -4.0F, 1.0F, 2.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(40, 29).addBox(-5.0F, -9.0F, 4.0F, 10.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(34, 26).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(64, 75).addBox(-1.0F, -11.6049F, -6.0012F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(51, 75).addBox(-5.0F, -10.5708F, -5.76F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(45, 75).addBox(3.0F, -10.639F, -5.7424F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 73).addBox(3.0F, -10.5708F, 4.76F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(6, 74).addBox(-5.0F, -10.5708F, 4.76F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(72, 65).addBox(-1.0F, -10.5708F, 4.76F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r1 = new ModelRenderer(this);
			Head_r1.setRotationPoint(0.0F, -7.3195F, 4.8712F);
			Head.addChild(Head_r1);
			setRotationAngle(Head_r1, -0.2618F, 0.0F, 0.0F);
			Head_r1.setTextureOffset(47, 71).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r1.setTextureOffset(22, 72).addBox(3.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r1.setTextureOffset(53, 71).addBox(-5.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r1.setTextureOffset(0, 41).addBox(3.5F, -0.5F, -0.2F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r1.setTextureOffset(26, 39).addBox(-0.5F, -0.5F, -0.2F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r1.setTextureOffset(38, 8).addBox(-4.5F, -0.5F, -0.2F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r2 = new ModelRenderer(this);
			Head_r2.setRotationPoint(-4.9053F, -7.3195F, -3.7159F);
			Head.addChild(Head_r2);
			setRotationAngle(Head_r2, 0.2618F, 1.5708F, 0.0F);
			Head_r2.setTextureOffset(50, 45).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r3 = new ModelRenderer(this);
			Head_r3.setRotationPoint(-5.2765F, -10.139F, -3.7159F);
			Head.addChild(Head_r3);
			setRotationAngle(Head_r3, 0.0F, 1.5708F, 0.0F);
			Head_r3.setTextureOffset(16, 62).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r4 = new ModelRenderer(this);
			Head_r4.setRotationPoint(4.9053F, -7.3195F, 3.7841F);
			Head.addChild(Head_r4);
			setRotationAngle(Head_r4, 0.2618F, -1.5708F, 0.0F);
			Head_r4.setTextureOffset(16, 35).addBox(-4.325F, -0.5F, -0.775F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r4.setTextureOffset(8, 23).addBox(-0.525F, -0.5F, -0.775F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r4.setTextureOffset(8, 27).addBox(-8.025F, -0.5F, -0.775F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r4.setTextureOffset(10, 57).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r5 = new ModelRenderer(this);
			Head_r5.setRotationPoint(-4.9053F, -7.3195F, 3.7841F);
			Head.addChild(Head_r5);
			setRotationAngle(Head_r5, 0.2618F, 1.5708F, 0.0F);
			Head_r5.setTextureOffset(16, 37).addBox(7.025F, -0.5F, -0.775F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r5.setTextureOffset(38, 6).addBox(3.325F, -0.5F, -0.775F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r5.setTextureOffset(8, 25).addBox(-0.475F, -0.5F, -0.775F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r5.setTextureOffset(42, 50).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r6 = new ModelRenderer(this);
			Head_r6.setRotationPoint(-5.2765F, -10.139F, 3.7841F);
			Head.addChild(Head_r6);
			setRotationAngle(Head_r6, 0.0F, 1.5708F, 0.0F);
			Head_r6.setTextureOffset(48, 40).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r7 = new ModelRenderer(this);
			Head_r7.setRotationPoint(-5.2765F, -10.139F, -0.0159F);
			Head.addChild(Head_r7);
			setRotationAngle(Head_r7, 0.0F, 1.5708F, 0.0F);
			Head_r7.setTextureOffset(0, 26).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r8 = new ModelRenderer(this);
			Head_r8.setRotationPoint(-4.9053F, -7.3195F, -0.0159F);
			Head.addChild(Head_r8);
			setRotationAngle(Head_r8, 0.2618F, 1.5708F, 0.0F);
			Head_r8.setTextureOffset(20, 13).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r9 = new ModelRenderer(this);
			Head_r9.setRotationPoint(5.2765F, -10.139F, 3.7841F);
			Head.addChild(Head_r9);
			setRotationAngle(Head_r9, 0.0F, -1.5708F, 0.0F);
			Head_r9.setTextureOffset(72, 40).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r10 = new ModelRenderer(this);
			Head_r10.setRotationPoint(4.9053F, -7.3195F, -0.0159F);
			Head.addChild(Head_r10);
			setRotationAngle(Head_r10, 0.2618F, -1.5708F, 0.0F);
			Head_r10.setTextureOffset(70, 24).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r11 = new ModelRenderer(this);
			Head_r11.setRotationPoint(5.2765F, -10.139F, -0.0159F);
			Head.addChild(Head_r11);
			setRotationAngle(Head_r11, 0.0F, -1.5708F, 0.0F);
			Head_r11.setTextureOffset(72, 56).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r12 = new ModelRenderer(this);
			Head_r12.setRotationPoint(5.2765F, -10.139F, -3.7159F);
			Head.addChild(Head_r12);
			setRotationAngle(Head_r12, 0.0F, -1.5708F, 0.0F);
			Head_r12.setTextureOffset(72, 62).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r13 = new ModelRenderer(this);
			Head_r13.setRotationPoint(4.9053F, -7.3195F, -3.7159F);
			Head.addChild(Head_r13);
			setRotationAngle(Head_r13, 0.2618F, -1.5708F, 0.0F);
			Head_r13.setTextureOffset(70, 43).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r14 = new ModelRenderer(this);
			Head_r14.setRotationPoint(4.0F, -7.3195F, -4.8712F);
			Head.addChild(Head_r14);
			setRotationAngle(Head_r14, 0.2618F, 0.0F, 0.0F);
			Head_r14.setTextureOffset(28, 72).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r14.setTextureOffset(34, 72).addBox(-9.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r14.setTextureOffset(14, 43).addBox(-8.5F, -0.6F, -0.8F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r14.setTextureOffset(20, 43).addBox(-0.5F, -0.6F, -0.8F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r14.setTextureOffset(44, 13).addBox(-4.5F, -2.1F, -0.8F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r14.setTextureOffset(18, 55).addBox(-5.0F, -2.5F, -0.5F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			Body = new ModelRenderer(this);
			Body.setRotationPoint(0.0F, 0.0F, 0.0F);
			Body.setTextureOffset(26, 13).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(20, 0).addBox(-4.0F, 0.0F, 2.0F, 8.0F, 12.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(38, 0).addBox(-5.0F, 0.0F, -4.0F, 10.0F, 5.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(50, 61).addBox(-3.0F, 5.0F, -4.0F, 6.0F, 3.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(70, 15).addBox(-2.0F, 8.0F, -4.0F, 4.0F, 2.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(0, 23).addBox(4.0F, 0.0F, -3.0F, 1.0F, 12.0F, 6.0F, 0.0F, false);
			Body.setTextureOffset(10, 55).addBox(4.0F, -1.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			Body.setTextureOffset(10, 62).addBox(4.0F, -2.0F, -2.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(50, 11).addBox(-1.5F, 1.0F, -4.4F, 3.0F, 3.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(44, 61).addBox(4.0F, -2.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(61, 9).addBox(4.0F, -2.0F, 2.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(32, 56).addBox(4.0F, -1.0F, 3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(26, 56).addBox(4.0F, 1.0F, 3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(32, 54).addBox(4.0F, 3.0F, 3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(24, 51).addBox(-5.0F, -2.0F, -2.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(36, 51).addBox(-5.0F, -2.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(0, 52).addBox(-5.0F, -1.0F, 3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(52, 51).addBox(-5.0F, 1.0F, 3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(0, 54).addBox(-5.0F, 3.0F, 3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(14, 45).addBox(4.0F, 1.0F, -5.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(20, 45).addBox(4.0F, 3.0F, -5.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(24, 49).addBox(-5.0F, 3.0F, -5.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(36, 49).addBox(-5.0F, 1.0F, -5.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(26, 54).addBox(-5.0F, -2.0F, 2.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(18, 54).addBox(-5.0F, -1.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			Body.setTextureOffset(12, 11).addBox(-5.0F, 0.0F, -3.0F, 1.0F, 12.0F, 6.0F, 0.0F, false);
			Body_r1 = new ModelRenderer(this);
			Body_r1.setRotationPoint(4.5F, 12.0F, 0.0F);
			Body.addChild(Body_r1);
			setRotationAngle(Body_r1, 0.0F, 0.0F, -0.0873F);
			Body_r1.setTextureOffset(14, 43).addBox(-0.5F, 0.0F, -2.0F, 1.0F, 8.0F, 4.0F, 0.0F, false);
			Body_r1.setTextureOffset(40, 72).addBox(-0.5F, 8.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			Body_r2 = new ModelRenderer(this);
			Body_r2.setRotationPoint(-4.5F, 12.0F, 0.0F);
			Body.addChild(Body_r2);
			setRotationAngle(Body_r2, 0.0F, 0.0F, 0.0873F);
			Body_r2.setTextureOffset(72, 48).addBox(-0.5F, 8.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			Body_r2.setTextureOffset(44, 11).addBox(-0.5F, 0.0F, -2.0F, 1.0F, 8.0F, 4.0F, 0.0F, false);
			Body_r3 = new ModelRenderer(this);
			Body_r3.setRotationPoint(0.0F, 1.25F, 2.75F);
			Body.addChild(Body_r3);
			setRotationAngle(Body_r3, 0.2182F, 0.0F, 0.0F);
			Body_r3.setTextureOffset(0, 0).addBox(-4.0F, -1.0F, -0.5F, 8.0F, 16.0F, 1.0F, 0.0F, false);
			Body_r4 = new ModelRenderer(this);
			Body_r4.setRotationPoint(0.0F, 12.0F, 2.5F);
			Body.addChild(Body_r4);
			setRotationAngle(Body_r4, 0.1309F, 0.0F, 0.0F);
			Body_r4.setTextureOffset(70, 6).addBox(-2.0F, 8.0F, -0.5F, 4.0F, 2.0F, 1.0F, 0.0F, false);
			Body_r4.setTextureOffset(0, 43).addBox(-3.0F, 0.0F, -0.5F, 6.0F, 8.0F, 1.0F, 0.0F, false);
			Body_r5 = new ModelRenderer(this);
			Body_r5.setRotationPoint(0.0F, 12.0F, -2.5F);
			Body.addChild(Body_r5);
			setRotationAngle(Body_r5, -0.1309F, 0.0F, 0.0F);
			Body_r5.setTextureOffset(17, 76).addBox(-1.0F, 8.0F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Body_r5.setTextureOffset(60, 0).addBox(-2.0F, 0.0F, -0.5F, 4.0F, 8.0F, 1.0F, 0.0F, false);
			RightArm = new ModelRenderer(this);
			RightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
			RightArm.setTextureOffset(46, 50).addBox(-4.0F, 3.0F, -2.0F, 1.0F, 7.0F, 4.0F, 0.0F, false);
			RightArm.setTextureOffset(44, 61).addBox(1.0F, 6.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			RightArm.setTextureOffset(48, 32).addBox(1.0F, 2.0F, -1.0F, 1.0F, 4.0F, 2.0F, 0.0F, false);
			RightArm.setTextureOffset(66, 12).addBox(-4.0F, 8.0F, -3.0F, 6.0F, 2.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(16, 71).addBox(-2.0F, 4.0F, -3.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(70, 70).addBox(-2.0F, 4.0F, 2.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(66, 9).addBox(-4.0F, 8.0F, 2.0F, 6.0F, 2.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(54, 11).addBox(-4.0F, -3.0F, -2.0F, 4.0F, 1.0F, 4.0F, 0.0F, false);
			RightArm_r1 = new ModelRenderer(this);
			RightArm_r1.setRotationPoint(-2.2258F, -4.0242F, -1.7691F);
			RightArm.addChild(RightArm_r1);
			setRotationAngle(RightArm_r1, 0.48F, 0.0F, -0.7418F);
			RightArm_r1.setTextureOffset(69, 18).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 1.0F, 2.0F, 0.0F, false);
			RightArm_r2 = new ModelRenderer(this);
			RightArm_r2.setRotationPoint(-1.6019F, -3.3433F, 3.5431F);
			RightArm.addChild(RightArm_r2);
			setRotationAngle(RightArm_r2, -0.48F, 0.0F, -0.7418F);
			RightArm_r2.setTextureOffset(24, 69).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 1.0F, 2.0F, 0.0F, false);
			RightArm_r3 = new ModelRenderer(this);
			RightArm_r3.setRotationPoint(-2.1877F, -3.9825F, 0.0F);
			RightArm.addChild(RightArm_r3);
			setRotationAngle(RightArm_r3, 0.0F, 0.0F, -0.7418F);
			RightArm_r3.setTextureOffset(0, 52).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 1.0F, 4.0F, 0.0F, false);
			RightArm_r4 = new ModelRenderer(this);
			RightArm_r4.setRotationPoint(-4.4433F, -1.0F, 1.7691F);
			RightArm.addChild(RightArm_r4);
			setRotationAngle(RightArm_r4, -0.48F, 0.0F, -1.1345F);
			RightArm_r4.setTextureOffset(36, 69).addBox(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 2.0F, 0.0F, false);
			RightArm_r5 = new ModelRenderer(this);
			RightArm_r5.setRotationPoint(-3.6063F, -0.6097F, -3.5431F);
			RightArm.addChild(RightArm_r5);
			setRotationAngle(RightArm_r5, 0.48F, 0.0F, -1.1345F);
			RightArm_r5.setTextureOffset(70, 0).addBox(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 2.0F, 0.0F, false);
			RightArm_r6 = new ModelRenderer(this);
			RightArm_r6.setRotationPoint(-4.3921F, -0.9761F, 0.0F);
			RightArm.addChild(RightArm_r6);
			setRotationAngle(RightArm_r6, 0.0F, 0.0F, -1.1345F);
			RightArm_r6.setTextureOffset(52, 46).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 1.0F, 4.0F, 0.0F, false);
			RightArm_r7 = new ModelRenderer(this);
			RightArm_r7.setRotationPoint(-5.5F, 0.5F, 0.0F);
			RightArm.addChild(RightArm_r7);
			setRotationAngle(RightArm_r7, 0.0F, 0.0F, -0.5672F);
			RightArm_r7.setTextureOffset(66, 50).addBox(-0.5F, 1.5F, -2.0F, 1.0F, 2.0F, 4.0F, 0.0F, false);
			RightArm_r8 = new ModelRenderer(this);
			RightArm_r8.setRotationPoint(-5.5F, 2.5F, 0.0F);
			RightArm.addChild(RightArm_r8);
			setRotationAngle(RightArm_r8, 0.0F, 0.0F, -0.5672F);
			RightArm_r8.setTextureOffset(66, 56).addBox(-0.5F, 1.5F, -2.0F, 1.0F, 2.0F, 4.0F, 0.0F, false);
			RightArm_r9 = new ModelRenderer(this);
			RightArm_r9.setRotationPoint(-5.5F, 4.5F, 0.0F);
			RightArm.addChild(RightArm_r9);
			setRotationAngle(RightArm_r9, 0.0F, 0.0F, -0.5672F);
			RightArm_r9.setTextureOffset(66, 64).addBox(-0.5F, 1.5F, -2.0F, 1.0F, 2.0F, 4.0F, 0.0F, false);
			RightArm_r10 = new ModelRenderer(this);
			RightArm_r10.setRotationPoint(-6.5F, 6.5F, 0.0F);
			RightArm.addChild(RightArm_r10);
			setRotationAngle(RightArm_r10, 0.0F, 0.0F, -0.5672F);
			RightArm_r10.setTextureOffset(34, 61).addBox(-0.5F, -3.5F, 0.0F, 5.0F, 8.0F, 0.0F, 0.0F, false);
			RightArm_r11 = new ModelRenderer(this);
			RightArm_r11.setRotationPoint(-5.5F, 6.5F, 0.0F);
			RightArm.addChild(RightArm_r11);
			setRotationAngle(RightArm_r11, 0.0F, 0.0F, -0.5672F);
			RightArm_r11.setTextureOffset(0, 67).addBox(-0.5F, 1.5F, -2.0F, 1.0F, 2.0F, 4.0F, 0.0F, false);
			LeftArm = new ModelRenderer(this);
			LeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
			LeftArm.setTextureOffset(40, 32).addBox(-2.0F, 2.0F, -1.0F, 1.0F, 4.0F, 2.0F, 0.0F, false);
			LeftArm.setTextureOffset(36, 50).addBox(3.0F, 3.0F, -2.0F, 1.0F, 7.0F, 4.0F, 0.0F, false);
			LeftArm.setTextureOffset(64, 28).addBox(-2.0F, 8.0F, -3.0F, 6.0F, 2.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(64, 70).addBox(0.0F, 4.0F, -3.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(58, 28).addBox(-2.0F, 6.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			LeftArm.setTextureOffset(56, 20).addBox(-2.0F, 8.0F, 2.0F, 6.0F, 2.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(10, 69).addBox(0.0F, 4.0F, 2.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(24, 49).addBox(0.0F, -3.0F, -2.0F, 4.0F, 1.0F, 4.0F, 0.0F, false);
			RightArm_r12 = new ModelRenderer(this);
			RightArm_r12.setRotationPoint(5.5F, 0.5F, 0.0F);
			LeftArm.addChild(RightArm_r12);
			setRotationAngle(RightArm_r12, 0.0F, 0.0F, 0.5672F);
			RightArm_r12.setTextureOffset(16, 35).addBox(-0.5F, 1.5F, -2.0F, 1.0F, 2.0F, 4.0F, 0.0F, false);
			RightArm_r13 = new ModelRenderer(this);
			RightArm_r13.setRotationPoint(5.5F, 2.5F, 0.0F);
			LeftArm.addChild(RightArm_r13);
			setRotationAngle(RightArm_r13, 0.0F, 0.0F, 0.5672F);
			RightArm_r13.setTextureOffset(26, 54).addBox(-0.5F, 1.5F, -2.0F, 1.0F, 2.0F, 4.0F, 0.0F, false);
			RightArm_r14 = new ModelRenderer(this);
			RightArm_r14.setRotationPoint(5.5F, 4.5F, 0.0F);
			LeftArm.addChild(RightArm_r14);
			setRotationAngle(RightArm_r14, 0.0F, 0.0F, 0.5672F);
			RightArm_r14.setTextureOffset(16, 65).addBox(-0.5F, 1.5F, -2.0F, 1.0F, 2.0F, 4.0F, 0.0F, false);
			RightArm_r15 = new ModelRenderer(this);
			RightArm_r15.setRotationPoint(5.5F, 6.5F, 0.0F);
			LeftArm.addChild(RightArm_r15);
			setRotationAngle(RightArm_r15, 0.0F, 0.0F, 0.5672F);
			RightArm_r15.setTextureOffset(50, 65).addBox(-0.5F, 1.5F, -2.0F, 1.0F, 2.0F, 4.0F, 0.0F, false);
			RightArm_r16 = new ModelRenderer(this);
			RightArm_r16.setRotationPoint(6.5F, 6.5F, 0.0F);
			LeftArm.addChild(RightArm_r16);
			setRotationAngle(RightArm_r16, 0.0F, 0.0F, 0.5672F);
			RightArm_r16.setTextureOffset(24, 61).addBox(-4.5F, -3.5F, 0.0F, 5.0F, 8.0F, 0.0F, 0.0F, false);
			RightArm_r17 = new ModelRenderer(this);
			RightArm_r17.setRotationPoint(4.3921F, -0.9761F, 0.0F);
			LeftArm.addChild(RightArm_r17);
			setRotationAngle(RightArm_r17, 0.0F, 0.0F, 1.1345F);
			RightArm_r17.setTextureOffset(38, 6).addBox(-2.0F, -0.5F, -2.0F, 7.0F, 1.0F, 4.0F, 0.0F, false);
			RightArm_r18 = new ModelRenderer(this);
			RightArm_r18.setRotationPoint(4.4433F, -1.0F, 1.7691F);
			LeftArm.addChild(RightArm_r18);
			setRotationAngle(RightArm_r18, -0.48F, 0.0F, 1.1345F);
			RightArm_r18.setTextureOffset(68, 21).addBox(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 2.0F, 0.0F, false);
			RightArm_r19 = new ModelRenderer(this);
			RightArm_r19.setRotationPoint(3.6063F, -0.6097F, -3.5431F);
			LeftArm.addChild(RightArm_r19);
			setRotationAngle(RightArm_r19, 0.48F, 0.0F, 1.1345F);
			RightArm_r19.setTextureOffset(68, 31).addBox(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 2.0F, 0.0F, false);
			RightArm_r20 = new ModelRenderer(this);
			RightArm_r20.setRotationPoint(2.2258F, -4.0242F, -1.7691F);
			LeftArm.addChild(RightArm_r20);
			setRotationAngle(RightArm_r20, 0.48F, 0.0F, 0.7418F);
			RightArm_r20.setTextureOffset(68, 34).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 1.0F, 2.0F, 0.0F, false);
			RightArm_r21 = new ModelRenderer(this);
			RightArm_r21.setRotationPoint(2.1877F, -3.9825F, 0.0F);
			LeftArm.addChild(RightArm_r21);
			setRotationAngle(RightArm_r21, 0.0F, 0.0F, 0.7418F);
			RightArm_r21.setTextureOffset(50, 40).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 1.0F, 4.0F, 0.0F, false);
			RightArm_r22 = new ModelRenderer(this);
			RightArm_r22.setRotationPoint(1.6019F, -3.3433F, 3.5431F);
			LeftArm.addChild(RightArm_r22);
			setRotationAngle(RightArm_r22, -0.48F, 0.0F, 0.7418F);
			RightArm_r22.setTextureOffset(68, 37).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 1.0F, 2.0F, 0.0F, false);
			RightLeg = new ModelRenderer(this);
			RightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			RightLeg.setTextureOffset(60, 68).addBox(-0.5F, 1.0F, 2.0F, 1.0F, 8.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(0, 57).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(16, 33).addBox(-1.0F, 9.0F, -3.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(48, 33).addBox(-3.0F, 0.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			RightLeg.setTextureOffset(44, 24).addBox(-2.0F, 0.0F, 2.0F, 4.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(48, 17).addBox(2.0F, 0.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			RightLeg.setTextureOffset(24, 35).addBox(-1.0F, 0.0F, -9.0F, 0.0F, 8.0F, 6.0F, 0.0F, false);
			LeftLeg = new ModelRenderer(this);
			LeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			LeftLeg.setTextureOffset(42, 43).addBox(-3.0F, 0.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			LeftLeg.setTextureOffset(56, 51).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(36, 35).addBox(1.0F, 0.0F, -9.0F, 0.0F, 8.0F, 6.0F, 0.0F, false);
			LeftLeg.setTextureOffset(4, 21).addBox(-1.0F, 9.0F, -3.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(40, 32).addBox(2.0F, 0.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			LeftLeg.setTextureOffset(38, 11).addBox(-2.0F, 0.0F, 2.0F, 4.0F, 1.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 17).addBox(-0.5F, 1.0F, 2.0F, 1.0F, 8.0F, 1.0F, 0.0F, false);
			LeftBoots = new ModelRenderer(this);
			LeftBoots.setRotationPoint(1.9F, 12.0F, 0.0F);
			LeftBoots.setTextureOffset(10, 62).addBox(2.0F, 9.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			LeftBoots.setTextureOffset(60, 61).addBox(-3.0F, 9.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			LeftBoots.setTextureOffset(56, 36).addBox(-2.0F, 10.0F, -3.0F, 4.0F, 2.0F, 1.0F, 0.0F, false);
			LeftBoots.setTextureOffset(56, 16).addBox(-3.0F, 9.0F, 2.0F, 6.0F, 3.0F, 1.0F, 0.0F, false);
			LeftBoots.setTextureOffset(70, 75).addBox(-1.0F, 9.5F, 3.0F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			LeftBoots.setTextureOffset(0, 17).addBox(-2.0F, 12.0F, -2.0F, 4.0F, 0.0F, 4.0F, 0.0F, false);
			RightLeg_r1 = new ModelRenderer(this);
			RightLeg_r1.setRotationPoint(0.0F, 10.25F, 4.5F);
			LeftBoots.addChild(RightLeg_r1);
			setRotationAngle(RightLeg_r1, 0.5672F, 0.0F, 0.0F);
			RightLeg_r1.setTextureOffset(56, 7).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
			RightBoots = new ModelRenderer(this);
			RightBoots.setRotationPoint(-1.9F, 12.0F, 0.0F);
			RightBoots.setTextureOffset(64, 43).addBox(-3.0F, 9.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			RightBoots.setTextureOffset(62, 36).addBox(2.0F, 9.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			RightBoots.setTextureOffset(70, 3).addBox(-2.0F, 10.0F, -3.0F, 4.0F, 2.0F, 1.0F, 0.0F, false);
			RightBoots.setTextureOffset(56, 24).addBox(-3.0F, 9.0F, 2.0F, 6.0F, 3.0F, 1.0F, 0.0F, false);
			RightBoots.setTextureOffset(10, 29).addBox(-2.0F, 12.0F, -2.0F, 4.0F, 0.0F, 4.0F, 0.0F, false);
			RightBoots.setTextureOffset(0, 76).addBox(-1.0F, 9.5F, 3.0F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			RightLeg_r2 = new ModelRenderer(this);
			RightLeg_r2.setRotationPoint(0.0F, 10.25F, 4.5F);
			RightBoots.addChild(RightLeg_r2);
			setRotationAngle(RightLeg_r2, 0.5672F, 0.0F, 0.0F);
			RightLeg_r2.setTextureOffset(12, 74).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			Head.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			Body.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			RightArm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			LeftArm.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			RightLeg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			LeftLeg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			LeftBoots.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			RightBoots.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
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
	public static class ModelArmure_roi_squelette_jambiere extends EntityModel<Entity> {
		private final ModelRenderer RightLeg;
		private final ModelRenderer LeftLeg;

		public ModelArmure_roi_squelette_jambiere() {
			textureWidth = 128;
			textureHeight = 128;
			RightLeg = new ModelRenderer(this);
			RightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			RightLeg.setTextureOffset(0, 34).addBox(-0.5F, 1.0F, 2.0F, 1.0F, 8.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(0, 18).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(0, 31).addBox(-1.0F, 9.0F, -3.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(0, 0).addBox(-3.0F, 0.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			RightLeg.setTextureOffset(0, 28).addBox(-2.0F, 0.0F, 2.0F, 4.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(0, 0).addBox(2.0F, 0.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			RightLeg.setTextureOffset(0, 2).addBox(-1.0F, 0.0F, -9.0F, 0.0F, 8.0F, 6.0F, 0.0F, false);
			LeftLeg = new ModelRenderer(this);
			LeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			LeftLeg.setTextureOffset(0, 0).addBox(-3.0F, 0.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 18).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 2).addBox(1.0F, 0.0F, -9.0F, 0.0F, 8.0F, 6.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 31).addBox(-1.0F, 9.0F, -3.0F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 0).addBox(2.0F, 0.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 28).addBox(-2.0F, 0.0F, 2.0F, 4.0F, 1.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 34).addBox(-0.5F, 1.0F, 2.0F, 1.0F, 8.0F, 1.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			RightLeg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			LeftLeg.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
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
	public static class ModelArmure_roi_squelette_casque extends EntityModel<Entity> {
		private final ModelRenderer Head;
		private final ModelRenderer Head_r1;
		private final ModelRenderer Head_r2;
		private final ModelRenderer Head_r3;
		private final ModelRenderer Head_r4;
		private final ModelRenderer Head_r5;
		private final ModelRenderer Head_r6;
		private final ModelRenderer Head_r7;
		private final ModelRenderer Head_r8;
		private final ModelRenderer Head_r9;
		private final ModelRenderer Head_r10;
		private final ModelRenderer Head_r11;
		private final ModelRenderer Head_r12;
		private final ModelRenderer Head_r13;
		private final ModelRenderer Head_r14;

		public ModelArmure_roi_squelette_casque() {
			textureWidth = 128;
			textureHeight = 128;
			Head = new ModelRenderer(this);
			Head.setRotationPoint(0.0F, 0.0F, 0.0F);
			Head.setTextureOffset(13, 18).addBox(4.0F, -9.0F, -4.0F, 1.0F, 2.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(24, 20).addBox(-5.0F, -9.0F, -4.0F, 1.0F, 2.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(0, 46).addBox(-5.0F, -9.0F, 4.0F, 10.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 43).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(6, 40).addBox(-1.0F, -11.6049F, -6.0012F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 39).addBox(-5.0F, -10.5708F, -5.76F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(6, 37).addBox(3.0F, -10.639F, -5.7424F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 17).addBox(3.0F, -10.5708F, 4.76F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(6, 16).addBox(-5.0F, -10.5708F, 4.76F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 32).addBox(-1.0F, -10.5708F, 4.76F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r1 = new ModelRenderer(this);
			Head_r1.setRotationPoint(0.0F, -7.3195F, 4.8712F);
			Head.addChild(Head_r1);
			setRotationAngle(Head_r1, -0.2618F, 0.0F, 0.0F);
			Head_r1.setTextureOffset(0, 35).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r1.setTextureOffset(0, 24).addBox(3.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r1.setTextureOffset(6, 33).addBox(-5.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r1.setTextureOffset(12, 22).addBox(3.5F, -0.5F, -0.2F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r1.setTextureOffset(12, 20).addBox(-0.5F, -0.5F, -0.2F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r1.setTextureOffset(12, 12).addBox(-4.5F, -0.5F, -0.2F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r2 = new ModelRenderer(this);
			Head_r2.setRotationPoint(-4.9053F, -7.3195F, -3.7159F);
			Head.addChild(Head_r2);
			setRotationAngle(Head_r2, 0.2618F, 1.5708F, 0.0F);
			Head_r2.setTextureOffset(0, 3).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r3 = new ModelRenderer(this);
			Head_r3.setRotationPoint(-5.2765F, -10.139F, -3.7159F);
			Head.addChild(Head_r3);
			setRotationAngle(Head_r3, 0.0F, 1.5708F, 0.0F);
			Head_r3.setTextureOffset(0, 14).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r4 = new ModelRenderer(this);
			Head_r4.setRotationPoint(4.9053F, -7.3195F, 3.7841F);
			Head.addChild(Head_r4);
			setRotationAngle(Head_r4, 0.2618F, -1.5708F, 0.0F);
			Head_r4.setTextureOffset(12, 16).addBox(-4.325F, -0.5F, -0.775F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r4.setTextureOffset(12, 0).addBox(-0.525F, -0.5F, -0.775F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r4.setTextureOffset(12, 4).addBox(-8.025F, -0.5F, -0.775F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r4.setTextureOffset(6, 4).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r5 = new ModelRenderer(this);
			Head_r5.setRotationPoint(-4.9053F, -7.3195F, 3.7841F);
			Head.addChild(Head_r5);
			setRotationAngle(Head_r5, 0.2618F, 1.5708F, 0.0F);
			Head_r5.setTextureOffset(12, 18).addBox(7.025F, -0.5F, -0.775F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r5.setTextureOffset(12, 10).addBox(3.325F, -0.5F, -0.775F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r5.setTextureOffset(12, 2).addBox(-0.475F, -0.5F, -0.775F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r5.setTextureOffset(0, 7).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r6 = new ModelRenderer(this);
			Head_r6.setRotationPoint(-5.2765F, -10.139F, 3.7841F);
			Head.addChild(Head_r6);
			setRotationAngle(Head_r6, 0.0F, 1.5708F, 0.0F);
			Head_r6.setTextureOffset(0, 0).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r7 = new ModelRenderer(this);
			Head_r7.setRotationPoint(-5.2765F, -10.139F, -0.0159F);
			Head.addChild(Head_r7);
			setRotationAngle(Head_r7, 0.0F, 1.5708F, 0.0F);
			Head_r7.setTextureOffset(6, 13).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r8 = new ModelRenderer(this);
			Head_r8.setRotationPoint(-4.9053F, -7.3195F, -0.0159F);
			Head.addChild(Head_r8);
			setRotationAngle(Head_r8, 0.2618F, 1.5708F, 0.0F);
			Head_r8.setTextureOffset(0, 20).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r9 = new ModelRenderer(this);
			Head_r9.setRotationPoint(5.2765F, -10.139F, 3.7841F);
			Head.addChild(Head_r9);
			setRotationAngle(Head_r9, 0.0F, -1.5708F, 0.0F);
			Head_r9.setTextureOffset(0, 11).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r10 = new ModelRenderer(this);
			Head_r10.setRotationPoint(4.9053F, -7.3195F, -0.0159F);
			Head.addChild(Head_r10);
			setRotationAngle(Head_r10, 0.2618F, -1.5708F, 0.0F);
			Head_r10.setTextureOffset(6, 19).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r11 = new ModelRenderer(this);
			Head_r11.setRotationPoint(5.2765F, -10.139F, -0.0159F);
			Head.addChild(Head_r11);
			setRotationAngle(Head_r11, 0.0F, -1.5708F, 0.0F);
			Head_r11.setTextureOffset(6, 27).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r12 = new ModelRenderer(this);
			Head_r12.setRotationPoint(5.2765F, -10.139F, -3.7159F);
			Head.addChild(Head_r12);
			setRotationAngle(Head_r12, 0.0F, -1.5708F, 0.0F);
			Head_r12.setTextureOffset(6, 30).addBox(-1.0F, -0.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r13 = new ModelRenderer(this);
			Head_r13.setRotationPoint(4.9053F, -7.3195F, -3.7159F);
			Head.addChild(Head_r13);
			setRotationAngle(Head_r13, 0.2618F, -1.5708F, 0.0F);
			Head_r13.setTextureOffset(6, 0).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r14 = new ModelRenderer(this);
			Head_r14.setRotationPoint(4.0F, -7.3195F, -4.8712F);
			Head.addChild(Head_r14);
			setRotationAngle(Head_r14, 0.2618F, 0.0F, 0.0F);
			Head_r14.setTextureOffset(6, 23).addBox(-1.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r14.setTextureOffset(0, 28).addBox(-9.0F, -1.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r14.setTextureOffset(12, 6).addBox(-8.5F, -0.6F, -0.8F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r14.setTextureOffset(12, 8).addBox(-0.5F, -0.6F, -0.8F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r14.setTextureOffset(12, 14).addBox(-4.5F, -2.1F, -0.8F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r14.setTextureOffset(6, 8).addBox(-5.0F, -2.5F, -0.5F, 2.0F, 4.0F, 1.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			Head.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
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
