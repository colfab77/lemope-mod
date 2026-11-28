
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
public class ArmureOricronItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:armure_oricron_helmet")
	public static final Item helmet = null;
	@ObjectHolder("lemopemodv2:armure_oricron_chestplate")
	public static final Item body = null;
	@ObjectHolder("lemopemodv2:armure_oricron_leggings")
	public static final Item legs = null;
	@ObjectHolder("lemopemodv2:armure_oricron_boots")
	public static final Item boots = null;

	public ArmureOricronItem(Lemopemodv2ModElements instance) {
		super(instance, 200);
	}

	@Override
	public void initElements() {
		IArmorMaterial armormaterial = new IArmorMaterial() {
			@Override
			public int getDurability(EquipmentSlotType slot) {
				return new int[]{13, 15, 16, 11}[slot.getIndex()] * 80;
			}

			@Override
			public int getDamageReductionAmount(EquipmentSlotType slot) {
				return new int[]{7, 14, 16, 10}[slot.getIndex()];
			}

			@Override
			public int getEnchantability() {
				return 20;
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
				return "armure_oricron";
			}

			@Override
			public float getToughness() {
				return 9f;
			}

			@Override
			public float getKnockbackResistance() {
				return 0f;
			}
		};
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.HEAD, new Item.Properties().group(MajbiomeItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedHead = new Modelc_1_armure_oricron().Head;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_c_1_armure_oricron.png";
			}
		}.setRegistryName("armure_oricron_helmet"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.CHEST, new Item.Properties().group(MajbiomeItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedBody = new Modelpl_1_armure_oricron().Body;
				armorModel.bipedLeftArm = new Modelpl_1_armure_oricron().LeftArm;
				armorModel.bipedRightArm = new Modelpl_1_armure_oricron().RightArm;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_pl_1_armure_oricron_1.png";
			}
		}.setRegistryName("armure_oricron_chestplate"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.LEGS, new Item.Properties().group(MajbiomeItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new Modelpa_1_armure_oricron().LeftLeg;
				armorModel.bipedRightLeg = new Modelpa_1_armure_oricron().RightLeg;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_pa_1_armure_oricron.png";
			}
		}.setRegistryName("armure_oricron_leggings"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.FEET, new Item.Properties().group(MajbiomeItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new Modelpl_1_armure_oricron().Leftboots;
				armorModel.bipedRightLeg = new Modelpl_1_armure_oricron().Rightboots;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_pl_1_armure_oricron_1.png";
			}
		}.setRegistryName("armure_oricron_boots"));
	}

	// Made with Blockbench 4.7.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelpl_1_armure_oricron extends EntityModel<Entity> {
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
		private final ModelRenderer decacasque;
		private final ModelRenderer Head_r13;
		private final ModelRenderer Head_r14;
		private final ModelRenderer Head_r15;
		private final ModelRenderer Head_r16;
		private final ModelRenderer Head_r17;
		private final ModelRenderer Head_r18;
		private final ModelRenderer Head_r19;
		private final ModelRenderer Head_r20;
		private final ModelRenderer Head_r21;
		private final ModelRenderer Head_r22;
		private final ModelRenderer Head_r23;
		private final ModelRenderer Head_r24;
		private final ModelRenderer Head_r25;
		private final ModelRenderer Head_r26;
		private final ModelRenderer Head_r27;
		private final ModelRenderer Head_r28;
		private final ModelRenderer Body;
		private final ModelRenderer Body_r1;
		private final ModelRenderer Body_r2;
		private final ModelRenderer Body_r3;
		private final ModelRenderer Body_r4;
		private final ModelRenderer Body_r5;
		private final ModelRenderer Body_r6;
		private final ModelRenderer Body_r7;
		private final ModelRenderer RightArm;
		private final ModelRenderer LeftArm;
		private final ModelRenderer RightLeg;
		private final ModelRenderer LeftLeg;
		private final ModelRenderer Rightboots;
		private final ModelRenderer RightLeg_r1;
		private final ModelRenderer RightLeg_r2;
		private final ModelRenderer RightLeg_r3;
		private final ModelRenderer RightLeg_r4;
		private final ModelRenderer RightLeg_r5;
		private final ModelRenderer RightLeg_r6;
		private final ModelRenderer RightLeg_r7;
		private final ModelRenderer RightLeg_r8;
		private final ModelRenderer RightLeg_r9;
		private final ModelRenderer RightLeg_r10;
		private final ModelRenderer RightLeg_r11;
		private final ModelRenderer Leftboots;
		private final ModelRenderer RightLeg_r12;
		private final ModelRenderer RightLeg_r13;
		private final ModelRenderer RightLeg_r14;
		private final ModelRenderer RightLeg_r15;
		private final ModelRenderer RightLeg_r16;
		private final ModelRenderer RightLeg_r17;
		private final ModelRenderer RightLeg_r18;
		private final ModelRenderer RightLeg_r19;
		private final ModelRenderer RightLeg_r20;
		private final ModelRenderer RightLeg_r21;
		private final ModelRenderer RightLeg_r22;

		public Modelpl_1_armure_oricron() {
			textureWidth = 128;
			textureHeight = 128;
			Head = new ModelRenderer(this);
			Head.setRotationPoint(0.0F, 0.0F, 0.0F);
			Head.setTextureOffset(44, 32).addBox(-2.0F, -13.0F, -2.0F, 4.0F, 2.0F, 4.0F, 0.0F, false);
			Head.setTextureOffset(40, 71).addBox(-1.0F, -20.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(24, 0).addBox(-1.0F, -22.0F, 1.0F, 2.0F, 1.0F, 6.0F, 0.0F, false);
			Head.setTextureOffset(0, 14).addBox(0.0F, -21.0F, 1.0F, 0.0F, 8.0F, 6.0F, 0.0F, false);
			Head.setTextureOffset(86, 20).addBox(-4.0F, -8.0F, 4.0F, 8.0F, 8.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(44, 24).addBox(-4.0F, -8.0F, -5.0F, 8.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(44, 31).addBox(-2.0F, -1.0F, -5.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(10, 43).addBox(1.0F, -1.0F, -5.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(95, 77).addBox(-5.0F, -6.0F, -5.0F, 3.0F, 9.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(17, 74).addBox(-4.0F, 1.0F, -5.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(74, 2).addBox(-4.0F, -3.5F, -5.25F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(27, 72).addBox(-3.5F, -1.25F, -5.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(27, 72).addBox(-3.5F, -5.5F, -5.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(70, 22).addBox(2.5F, -1.25F, -5.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(70, 22).addBox(2.25F, -5.5F, -5.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(54, 71).addBox(3.0F, -3.5F, -5.25F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(54, 71).addBox(3.5F, 1.5F, -5.25F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(74, 2).addBox(-4.5F, 1.5F, -5.25F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(71, 67).addBox(3.0F, 1.0F, -5.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 96).addBox(2.0F, -6.0F, -5.0F, 3.0F, 9.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(41, 77).addBox(4.0F, -8.0F, -4.0F, 1.0F, 8.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(0, 111).addBox(-5.0F, -8.5F, -4.0F, 10.0F, 1.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(76, 24).addBox(-5.0F, -8.0F, -4.0F, 1.0F, 8.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(0, 88).addBox(-7.0F, -7.0F, -2.0F, 2.0F, 4.0F, 4.0F, 0.0F, false);
			Head.setTextureOffset(87, 81).addBox(-9.75F, -14.0F, -1.0F, 2.0F, 12.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(26, 103).addBox(-12.75F, -12.0F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(105, 47).addBox(-11.75F, -7.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(88, 5).addBox(-17.6835F, -23.8689F, -1.0F, 5.0F, 3.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(102, 99).addBox(-16.0059F, -17.7946F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(105, 51).addBox(-8.0F, -6.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(102, 74).addBox(-15.6649F, -0.5585F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(78, 0).addBox(12.6835F, -23.8689F, -1.0F, 5.0F, 3.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(101, 70).addBox(13.0059F, -17.7946F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(26, 84).addBox(7.75F, -14.0F, -1.0F, 2.0F, 12.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(101, 95).addBox(9.75F, -12.0F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(104, 19).addBox(9.75F, -7.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(104, 30).addBox(6.0F, -6.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(51, 77).addBox(5.0F, -7.0F, -2.0F, 2.0F, 4.0F, 4.0F, 0.0F, false);
			Head.setTextureOffset(102, 6).addBox(12.6649F, -0.5585F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Head_r1 = new ModelRenderer(this);
			Head_r1.setRotationPoint(10.8635F, -4.703F, 0.0F);
			Head.addChild(Head_r1);
			setRotationAngle(Head_r1, 0.0F, 0.0F, -0.9599F);
			Head_r1.setTextureOffset(0, 75).addBox(-4.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F, 0.0F, false);
			Head_r2 = new ModelRenderer(this);
			Head_r2.setRotationPoint(7.3668F, -20.1295F, 0.0F);
			Head.addChild(Head_r2);
			setRotationAngle(Head_r2, 0.0F, 0.0F, -0.2182F);
			Head_r2.setTextureOffset(95, 87).addBox(1.0F, 3.5F, -1.0F, 4.0F, 2.0F, 2.0F, 0.0F, false);
			Head_r2.setTextureOffset(60, 32).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 9.0F, 2.0F, 0.0F, false);
			Head_r2.setTextureOffset(90, 41).addBox(1.0F, -2.5F, -1.0F, 5.0F, 3.0F, 2.0F, 0.0F, false);
			Head_r3 = new ModelRenderer(this);
			Head_r3.setRotationPoint(-10.8635F, -4.703F, 0.0F);
			Head.addChild(Head_r3);
			setRotationAngle(Head_r3, 0.0F, 0.0F, 0.9599F);
			Head_r3.setTextureOffset(20, 96).addBox(2.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F, 0.0F, false);
			Head_r4 = new ModelRenderer(this);
			Head_r4.setRotationPoint(-7.3668F, -20.1295F, 0.0F);
			Head.addChild(Head_r4);
			setRotationAngle(Head_r4, 0.0F, 0.0F, 0.2182F);
			Head_r4.setTextureOffset(97, 91).addBox(-5.0F, 3.5F, -1.0F, 4.0F, 2.0F, 2.0F, 0.0F, false);
			Head_r4.setTextureOffset(12, 91).addBox(-6.0F, -2.5F, -1.0F, 5.0F, 3.0F, 2.0F, 0.0F, false);
			Head_r4.setTextureOffset(34, 91).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 9.0F, 2.0F, 0.0F, false);
			Head_r5 = new ModelRenderer(this);
			Head_r5.setRotationPoint(0.0F, -10.4749F, 0.0F);
			Head.addChild(Head_r5);
			setRotationAngle(Head_r5, 0.7854F, -0.7854F, 0.0F);
			Head_r5.setTextureOffset(103, 78).addBox(-1.0F, -0.7145F, 0.7855F, 2.0F, 6.0F, 1.0F, 0.0F, false);
			Head_r6 = new ModelRenderer(this);
			Head_r6.setRotationPoint(0.0F, -10.4749F, 0.0F);
			Head.addChild(Head_r6);
			setRotationAngle(Head_r6, -0.7854F, -0.7854F, 0.0F);
			Head_r6.setTextureOffset(55, 103).addBox(-1.0F, -0.7145F, -1.7855F, 2.0F, 6.0F, 1.0F, 0.0F, false);
			Head_r7 = new ModelRenderer(this);
			Head_r7.setRotationPoint(0.0F, -10.4749F, 0.0F);
			Head.addChild(Head_r7);
			setRotationAngle(Head_r7, 2.3562F, -0.7854F, 3.1416F);
			Head_r7.setTextureOffset(34, 84).addBox(-1.0F, -0.7145F, -1.7855F, 2.0F, 6.0F, 1.0F, 0.0F, false);
			Head_r8 = new ModelRenderer(this);
			Head_r8.setRotationPoint(0.0F, -10.4749F, 0.0F);
			Head.addChild(Head_r8);
			setRotationAngle(Head_r8, -2.3562F, -0.7854F, -3.1416F);
			Head_r8.setTextureOffset(49, 58).addBox(-1.0F, -0.7145F, 0.7855F, 2.0F, 6.0F, 1.0F, 0.0F, false);
			Head_r9 = new ModelRenderer(this);
			Head_r9.setRotationPoint(0.0F, -10.4749F, 0.0F);
			Head.addChild(Head_r9);
			setRotationAngle(Head_r9, 0.0F, -1.5708F, 0.7854F);
			Head_r9.setTextureOffset(72, 99).addBox(-2.0F, 0.2855F, 0.7855F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			Head_r10 = new ModelRenderer(this);
			Head_r10.setRotationPoint(0.0F, -10.4749F, 0.0F);
			Head.addChild(Head_r10);
			setRotationAngle(Head_r10, 0.0F, -1.5708F, -0.7854F);
			Head_r10.setTextureOffset(62, 99).addBox(-2.0F, 0.2855F, -1.7855F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			Head_r11 = new ModelRenderer(this);
			Head_r11.setRotationPoint(0.0F, -7.6464F, 4.6464F);
			Head.addChild(Head_r11);
			setRotationAngle(Head_r11, 0.7854F, 0.0F, 0.0F);
			Head_r11.setTextureOffset(82, 99).addBox(-2.0F, -5.0F, -0.5F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			Head_r12 = new ModelRenderer(this);
			Head_r12.setRotationPoint(0.0F, -7.6464F, -4.6464F);
			Head.addChild(Head_r12);
			setRotationAngle(Head_r12, -0.7854F, 0.0F, 0.0F);
			Head_r12.setTextureOffset(27, 74).addBox(-0.5F, -3.25F, -0.75F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r12.setTextureOffset(76, 48).addBox(-0.5F, -1.75F, -0.75F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r12.setTextureOffset(92, 99).addBox(-2.0F, -5.0F, -0.5F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			decacasque = new ModelRenderer(this);
			decacasque.setRotationPoint(0.0F, 25.5F, 0.0F);
			Head.addChild(decacasque);
			decacasque.setTextureOffset(20, 56).addBox(-3.0F, -48.0F, 1.0F, 6.0F, 6.0F, 4.0F, 0.0F, false);
			decacasque.setTextureOffset(0, 38).addBox(-2.0F, -47.0F, 5.0F, 4.0F, 4.0F, 14.0F, 0.0F, false);
			decacasque.setTextureOffset(12, 11).addBox(2.0F, -47.0F, 0.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			decacasque.setTextureOffset(0, 32).addBox(-3.0F, -48.0F, 0.0F, 6.0F, 1.0F, 1.0F, 0.0F, false);
			decacasque.setTextureOffset(10, 38).addBox(-3.0F, -47.0F, 0.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			Head_r13 = new ModelRenderer(this);
			Head_r13.setRotationPoint(0.0F, -51.7286F, 0.139F);
			decacasque.addChild(Head_r13);
			setRotationAngle(Head_r13, -0.7418F, 0.0F, 0.0F);
			Head_r13.setTextureOffset(22, 42).addBox(-2.0F, 0.0F, 6.75F, 4.0F, 4.0F, 6.0F, 0.0F, false);
			Head_r14 = new ModelRenderer(this);
			Head_r14.setRotationPoint(1.8878F, -41.869F, 16.5312F);
			decacasque.addChild(Head_r14);
			setRotationAngle(Head_r14, -0.607F, -0.228F, 0.2706F);
			Head_r14.setTextureOffset(0, 20).addBox(-2.0F, -2.0F, -8.0F, 4.0F, 4.0F, 14.0F, 0.0F, false);
			Head_r15 = new ModelRenderer(this);
			Head_r15.setRotationPoint(0.0F, -43.4663F, 3.4115F);
			decacasque.addChild(Head_r15);
			setRotationAngle(Head_r15, -0.1309F, 0.0F, 0.0F);
			Head_r15.setTextureOffset(32, 58).addBox(-2.0F, 0.0F, 12.75F, 4.0F, 4.0F, 9.0F, 0.0F, false);
			Head_r16 = new ModelRenderer(this);
			Head_r16.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r16);
			setRotationAngle(Head_r16, -0.2618F, 0.0F, 0.0F);
			Head_r16.setTextureOffset(49, 64).addBox(-2.0F, 0.0F, 3.75F, 4.0F, 4.0F, 9.0F, 0.0F, false);
			Head_r16.setTextureOffset(56, 48).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 12.0F, 0.0F, false);
			Head_r17 = new ModelRenderer(this);
			Head_r17.setRotationPoint(-1.8878F, -41.869F, 16.5312F);
			decacasque.addChild(Head_r17);
			setRotationAngle(Head_r17, -0.607F, 0.228F, -0.2706F);
			Head_r17.setTextureOffset(22, 24).addBox(-2.0F, -2.0F, -8.0F, 4.0F, 4.0F, 14.0F, 0.0F, false);
			Head_r18 = new ModelRenderer(this);
			Head_r18.setRotationPoint(0.0F, -39.1054F, 22.785F);
			decacasque.addChild(Head_r18);
			setRotationAngle(Head_r18, -0.3927F, 0.0F, 0.0F);
			Head_r18.setTextureOffset(26, 6).addBox(-2.0F, -2.0F, -7.0F, 4.0F, 4.0F, 14.0F, 0.0F, false);
			Head_r19 = new ModelRenderer(this);
			Head_r19.setRotationPoint(0.0F, -43.8678F, 19.5835F);
			decacasque.addChild(Head_r19);
			setRotationAngle(Head_r19, -0.7854F, 0.0F, 0.0F);
			Head_r19.setTextureOffset(0, 0).addBox(-2.0F, -2.0F, -7.0F, 4.0F, 4.0F, 16.0F, 0.0F, false);
			Head_r20 = new ModelRenderer(this);
			Head_r20.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r20);
			setRotationAngle(Head_r20, -0.1745F, 0.3054F, -1.2217F);
			Head_r20.setTextureOffset(36, 42).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 12.0F, 0.0F, false);
			Head_r21 = new ModelRenderer(this);
			Head_r21.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r21);
			setRotationAngle(Head_r21, -0.1745F, 0.1745F, -0.2182F);
			Head_r21.setTextureOffset(48, 0).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 12.0F, 0.0F, false);
			Head_r22 = new ModelRenderer(this);
			Head_r22.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r22);
			setRotationAngle(Head_r22, -0.1745F, -0.1745F, 0.2182F);
			Head_r22.setTextureOffset(50, 16).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 12.0F, 0.0F, false);
			Head_r23 = new ModelRenderer(this);
			Head_r23.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r23);
			setRotationAngle(Head_r23, -0.1745F, -0.3054F, 1.2217F);
			Head_r23.setTextureOffset(0, 56).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 12.0F, 0.0F, false);
			Head_r24 = new ModelRenderer(this);
			Head_r24.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r24);
			setRotationAngle(Head_r24, 0.2618F, 0.0F, 0.0F);
			Head_r24.setTextureOffset(56, 32).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 12.0F, 0.0F, false);
			Head_r25 = new ModelRenderer(this);
			Head_r25.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r25);
			setRotationAngle(Head_r25, 0.0F, -0.5236F, 0.0F);
			Head_r25.setTextureOffset(66, 68).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 9.0F, 0.0F, false);
			Head_r26 = new ModelRenderer(this);
			Head_r26.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r26);
			setRotationAngle(Head_r26, 0.0F, 0.5236F, 0.0F);
			Head_r26.setTextureOffset(71, 7).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 9.0F, 0.0F, false);
			Head_r27 = new ModelRenderer(this);
			Head_r27.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r27);
			setRotationAngle(Head_r27, 0.0F, 0.2182F, 0.0F);
			Head_r27.setTextureOffset(23, 71).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 9.0F, 0.0F, false);
			Head_r28 = new ModelRenderer(this);
			Head_r28.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r28);
			setRotationAngle(Head_r28, 0.0F, -0.2182F, 0.0F);
			Head_r28.setTextureOffset(0, 75).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 9.0F, 0.0F, false);
			Body = new ModelRenderer(this);
			Body.setRotationPoint(0.0F, 0.0F, 0.0F);
			Body.setTextureOffset(34, 0).addBox(-3.5F, 0.5F, -3.5F, 7.0F, 5.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(87, 47).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(20, 58).addBox(1.5F, 11.5F, -3.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(0, 58).addBox(-2.5F, 11.5F, -3.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(83, 64).addBox(-4.0F, 0.0F, 2.0F, 8.0F, 12.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(42, 42).addBox(-1.0F, 0.5F, 2.5F, 2.0F, 11.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(56, 0).addBox(-0.5F, 1.0F, 3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(0, 56).addBox(-0.5F, 2.75F, 3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(50, 2).addBox(-0.5F, 6.25F, 3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(10, 50).addBox(-0.5F, 4.5F, 3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(10, 48).addBox(-0.5F, 9.5F, 3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(50, 0).addBox(-0.5F, 7.75F, 3.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(73, 81).addBox(-5.0F, 0.0F, -3.0F, 1.0F, 12.0F, 6.0F, 0.0F, false);
			Body.setTextureOffset(59, 81).addBox(4.0F, 0.0F, -3.0F, 1.0F, 12.0F, 6.0F, 0.0F, false);
			Body.setTextureOffset(97, 13).addBox(-2.0F, 5.5F, -3.5F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(76, 50).addBox(-0.5F, 1.5F, -3.75F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(88, 10).addBox(3.0F, -1.0F, -1.0F, 6.0F, 1.0F, 2.0F, 0.0F, false);
			Body.setTextureOffset(0, 72).addBox(-9.0F, -1.0F, -1.0F, 6.0F, 1.0F, 2.0F, 0.0F, false);
			Body.setTextureOffset(70, 20).addBox(-5.5F, -1.5F, -0.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(68, 2).addBox(-7.25F, -1.5F, -0.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(36, 58).addBox(6.25F, -1.5F, -0.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(68, 0).addBox(4.5F, -1.5F, -0.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(34, 106).addBox(-4.0F, -2.0F, -1.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
			Body.setTextureOffset(56, 41).addBox(3.0F, -2.0F, -1.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
			Body_r1 = new ModelRenderer(this);
			Body_r1.setRotationPoint(3.5F, 0.1512F, 2.2737F);
			Body.addChild(Body_r1);
			setRotationAngle(Body_r1, -0.3927F, 0.0F, 0.0F);
			Body_r1.setTextureOffset(78, 5).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body_r1.setTextureOffset(66, 67).addBox(-0.5F, -1.5F, -2.0F, 1.0F, 1.0F, 3.0F, 0.0F, false);
			Body_r1.setTextureOffset(15, 103).addBox(-7.5F, -1.5F, -2.0F, 1.0F, 1.0F, 3.0F, 0.0F, false);
			Body_r1.setTextureOffset(23, 78).addBox(-7.5F, -0.5F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body_r2 = new ModelRenderer(this);
			Body_r2.setRotationPoint(3.5F, 0.1512F, -2.2737F);
			Body.addChild(Body_r2);
			setRotationAngle(Body_r2, 0.3927F, 0.0F, 0.0F);
			Body_r2.setTextureOffset(32, 7).addBox(-0.5F, -1.5F, -1.0F, 1.0F, 1.0F, 3.0F, 0.0F, false);
			Body_r2.setTextureOffset(51, 77).addBox(-0.5F, -0.5F, -1.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body_r2.setTextureOffset(78, 26).addBox(-7.5F, -0.5F, -1.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Body_r2.setTextureOffset(99, 103).addBox(-7.5F, -1.5F, -1.0F, 1.0F, 1.0F, 3.0F, 0.0F, false);
			Body_r3 = new ModelRenderer(this);
			Body_r3.setRotationPoint(-3.5F, -0.1554F, 1.7325F);
			Body.addChild(Body_r3);
			setRotationAngle(Body_r3, -0.3927F, 0.0F, 0.0F);
			Body_r3.setTextureOffset(76, 40).addBox(-5.5F, -0.5F, -1.0F, 6.0F, 1.0F, 2.0F, 0.0F, false);
			Body_r3.setTextureOffset(8, 88).addBox(6.5F, -0.5F, -1.0F, 6.0F, 1.0F, 2.0F, 0.0F, false);
			Body_r4 = new ModelRenderer(this);
			Body_r4.setRotationPoint(-3.5F, -0.1554F, -1.7325F);
			Body.addChild(Body_r4);
			setRotationAngle(Body_r4, 0.3927F, 0.0F, 0.0F);
			Body_r4.setTextureOffset(66, 64).addBox(-5.5F, -0.5F, -1.0F, 6.0F, 1.0F, 2.0F, 0.0F, false);
			Body_r4.setTextureOffset(86, 29).addBox(6.5F, -0.5F, -1.0F, 6.0F, 1.0F, 2.0F, 0.0F, false);
			Body_r5 = new ModelRenderer(this);
			Body_r5.setRotationPoint(9.6561F, -0.0947F, 0.0F);
			Body.addChild(Body_r5);
			setRotationAngle(Body_r5, 0.0F, 0.0F, 0.48F);
			Body_r5.setTextureOffset(77, 105).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F, 0.0F, false);
			Body_r6 = new ModelRenderer(this);
			Body_r6.setRotationPoint(-9.6561F, -0.0947F, 0.0F);
			Body.addChild(Body_r6);
			setRotationAngle(Body_r6, 0.0F, 0.0F, -0.48F);
			Body_r6.setTextureOffset(85, 105).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 1.0F, 2.0F, 0.0F, false);
			Body_r7 = new ModelRenderer(this);
			Body_r7.setRotationPoint(-4.0F, 12.4957F, -2.0653F);
			Body.addChild(Body_r7);
			setRotationAngle(Body_r7, -0.1309F, 0.0F, 0.0F);
			Body_r7.setTextureOffset(0, 38).addBox(2.0F, -0.5F, -1.0F, 4.0F, 11.0F, 1.0F, 0.0F, false);
			RightArm = new ModelRenderer(this);
			RightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
			RightArm.setTextureOffset(8, 96).addBox(-4.0F, 6.0F, -3.0F, 5.0F, 4.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(56, 34).addBox(-3.0F, 8.0F, -3.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(57, 16).addBox(-1.0F, 8.0F, -3.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(92, 0).addBox(-4.0F, 6.0F, 2.0F, 5.0F, 4.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(52, 95).addBox(-4.0F, 6.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			RightArm.setTextureOffset(22, 24).addBox(1.0F, 8.0F, -3.0F, 1.0F, 2.0F, 6.0F, 0.0F, false);
			RightArm.setTextureOffset(70, 26).addBox(-4.0F, -1.0F, -3.0F, 3.0F, 1.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(101, 65).addBox(-4.0F, -1.0F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			RightArm.setTextureOffset(46, 71).addBox(-4.0F, -1.0F, 2.0F, 3.0F, 1.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(47, 101).addBox(-4.0F, 2.0F, -1.5F, 1.0F, 4.0F, 3.0F, 0.0F, false);
			RightArm.setTextureOffset(0, 22).addBox(-1.0F, 6.0F, 3.0F, 0.0F, 4.0F, 6.0F, 0.0F, false);
			RightArm.setTextureOffset(106, 0).addBox(-4.5F, 4.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			RightArm.setTextureOffset(21, 105).addBox(-4.5F, 7.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			LeftArm = new ModelRenderer(this);
			LeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
			LeftArm.setTextureOffset(91, 91).addBox(3.0F, 6.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			LeftArm.setTextureOffset(106, 23).addBox(3.5F, 7.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			LeftArm.setTextureOffset(6, 106).addBox(3.5F, 4.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			LeftArm.setTextureOffset(39, 101).addBox(3.0F, 2.0F, -1.5F, 1.0F, 4.0F, 3.0F, 0.0F, false);
			LeftArm.setTextureOffset(67, 81).addBox(-1.0F, 6.0F, -3.0F, 5.0F, 4.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(56, 48).addBox(-1.0F, 6.0F, 2.0F, 5.0F, 4.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(0, 22).addBox(1.0F, 6.0F, 3.0F, 0.0F, 4.0F, 6.0F, 0.0F, false);
			LeftArm.setTextureOffset(24, 7).addBox(-2.0F, 8.0F, -3.0F, 1.0F, 2.0F, 6.0F, 0.0F, false);
			LeftArm.setTextureOffset(49, 65).addBox(1.0F, -1.0F, 2.0F, 3.0F, 1.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(100, 42).addBox(3.0F, -1.0F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			LeftArm.setTextureOffset(32, 11).addBox(1.0F, -1.0F, -3.0F, 3.0F, 1.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(20, 56).addBox(0.0F, 8.0F, -3.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(56, 2).addBox(2.0F, 8.0F, -3.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg = new ModelRenderer(this);
			RightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			RightLeg.setTextureOffset(20, 66).addBox(-2.0F, 1.0F, -3.0F, 4.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(55, 58).addBox(-2.0F, 1.0F, 2.0F, 4.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(30, 24).addBox(-1.0F, 2.0F, 2.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(100, 36).addBox(-3.0F, 1.0F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			RightLeg.setTextureOffset(22, 42).addBox(-3.0F, 2.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			RightLeg.setTextureOffset(22, 26).addBox(2.0F, 2.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			RightLeg.setTextureOffset(100, 25).addBox(2.0F, 1.0F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			LeftLeg = new ModelRenderer(this);
			LeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			LeftLeg.setTextureOffset(0, 50).addBox(-2.0F, 1.0F, -3.0F, 4.0F, 1.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(22, 32).addBox(-2.0F, 1.0F, 2.0F, 4.0F, 1.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(24, 7).addBox(-1.0F, 2.0F, 2.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(100, 1).addBox(2.0F, 1.0F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			LeftLeg.setTextureOffset(24, 0).addBox(2.0F, 2.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			LeftLeg.setTextureOffset(22, 22).addBox(-3.0F, 2.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			LeftLeg.setTextureOffset(28, 98).addBox(-3.0F, 1.0F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			Rightboots = new ModelRenderer(this);
			Rightboots.setRotationPoint(-1.9F, 12.0F, 0.0F);
			Rightboots.setTextureOffset(76, 48).addBox(2.0F, 5.0F, -2.0F, 1.0F, 7.0F, 4.0F, 0.0F, false);
			Rightboots.setTextureOffset(68, 0).addBox(-3.0F, 5.0F, -2.0F, 1.0F, 7.0F, 4.0F, 0.0F, false);
			Rightboots.setTextureOffset(81, 81).addBox(-3.5F, 6.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			Rightboots.setTextureOffset(80, 20).addBox(2.5F, 6.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			Rightboots.setTextureOffset(32, 32).addBox(-3.25F, 10.0F, -0.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Rightboots.setTextureOffset(8, 101).addBox(-2.0F, 8.0F, -3.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			Rightboots.setTextureOffset(0, 106).addBox(-1.0F, 3.4626F, -3.6237F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Rightboots.setTextureOffset(94, 32).addBox(-2.0F, 5.0F, 2.0F, 4.0F, 7.0F, 1.0F, 0.0F, false);
			Rightboots.setTextureOffset(105, 55).addBox(-1.0F, 11.0F, 2.5F, 2.0F, 1.0F, 2.0F, 0.0F, false);
			Rightboots.setTextureOffset(88, 60).addBox(-1.5F, 11.0F, -5.0F, 3.0F, 1.0F, 3.0F, 0.0F, false);
			Rightboots.setTextureOffset(12, 2).addBox(-1.5F, 11.0F, -6.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Rightboots.setTextureOffset(12, 0).addBox(0.5F, 11.0F, -6.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg_r1 = new ModelRenderer(this);
			RightLeg_r1.setRotationPoint(0.5F, 10.9568F, -3.4195F);
			Rightboots.addChild(RightLeg_r1);
			setRotationAngle(RightLeg_r1, 0.3491F, 0.0F, 0.0F);
			RightLeg_r1.setTextureOffset(18, 73).addBox(-2.0F, -0.5F, -1.5F, 3.0F, 1.0F, 3.0F, 0.0F, false);
			RightLeg_r2 = new ModelRenderer(this);
			RightLeg_r2.setRotationPoint(1.9F, 9.8182F, -0.3658F);
			Rightboots.addChild(RightLeg_r2);
			setRotationAngle(RightLeg_r2, -0.6981F, 0.0F, 0.0F);
			RightLeg_r2.setTextureOffset(104, 103).addBox(-2.9F, -2.0F, 2.5F, 2.0F, 1.0F, 2.0F, 0.0F, false);
			RightLeg_r3 = new ModelRenderer(this);
			RightLeg_r3.setRotationPoint(0.5852F, 3.4997F, -5.023F);
			Rightboots.addChild(RightLeg_r3);
			setRotationAngle(RightLeg_r3, 0.3927F, 0.3927F, 0.0F);
			RightLeg_r3.setTextureOffset(56, 32).addBox(-4.0F, 3.0F, -0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg_r4 = new ModelRenderer(this);
			RightLeg_r4.setRotationPoint(-0.5852F, 3.4997F, -5.023F);
			Rightboots.addChild(RightLeg_r4);
			setRotationAngle(RightLeg_r4, 0.3927F, -0.3927F, 0.0F);
			RightLeg_r4.setTextureOffset(36, 52).addBox(2.0F, 3.0F, -0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg_r5 = new ModelRenderer(this);
			RightLeg_r5.setRotationPoint(-0.6349F, 6.4527F, -4.903F);
			Rightboots.addChild(RightLeg_r5);
			setRotationAngle(RightLeg_r5, -0.3491F, -0.3927F, 0.0F);
			RightLeg_r5.setTextureOffset(66, 71).addBox(2.0F, -4.0F, -0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg_r6 = new ModelRenderer(this);
			RightLeg_r6.setRotationPoint(0.7638F, 6.3786F, -4.903F);
			Rightboots.addChild(RightLeg_r6);
			setRotationAngle(RightLeg_r6, -0.3491F, 0.3927F, -0.0436F);
			RightLeg_r6.setTextureOffset(14, 72).addBox(-4.0F, -4.0F, -0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg_r7 = new ModelRenderer(this);
			RightLeg_r7.setRotationPoint(1.0391F, 6.4626F, -3.9272F);
			Rightboots.addChild(RightLeg_r7);
			setRotationAngle(RightLeg_r7, 0.0F, 0.3927F, 0.0F);
			RightLeg_r7.setTextureOffset(105, 85).addBox(-4.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			RightLeg_r8 = new ModelRenderer(this);
			RightLeg_r8.setRotationPoint(-0.1152F, 6.4626F, -3.5445F);
			Rightboots.addChild(RightLeg_r8);
			setRotationAngle(RightLeg_r8, 0.0F, -0.3927F, 0.0F);
			RightLeg_r8.setTextureOffset(93, 105).addBox(1.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			RightLeg_r9 = new ModelRenderer(this);
			RightLeg_r9.setRotationPoint(0.0F, 8.3321F, -4.864F);
			Rightboots.addChild(RightLeg_r9);
			setRotationAngle(RightLeg_r9, -0.3491F, 0.0F, 0.0F);
			RightLeg_r9.setTextureOffset(74, 0).addBox(-1.0F, -6.0F, -0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg_r10 = new ModelRenderer(this);
			RightLeg_r10.setRotationPoint(0.0F, 6.2916F, -3.1539F);
			Rightboots.addChild(RightLeg_r10);
			setRotationAngle(RightLeg_r10, 0.3491F, 0.0F, 0.0F);
			RightLeg_r10.setTextureOffset(106, 34).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			RightLeg_r11 = new ModelRenderer(this);
			RightLeg_r11.setRotationPoint(0.5F, 9.1041F, -2.8238F);
			Rightboots.addChild(RightLeg_r11);
			setRotationAngle(RightLeg_r11, -0.3054F, 0.0F, 0.0F);
			RightLeg_r11.setTextureOffset(69, 105).addBox(-2.0F, -1.0F, -0.5F, 3.0F, 2.0F, 1.0F, 0.0F, false);
			Leftboots = new ModelRenderer(this);
			Leftboots.setRotationPoint(1.9F, 12.0F, 0.0F);
			Leftboots.setTextureOffset(48, 16).addBox(-1.5F, 11.0F, -5.0F, 3.0F, 1.0F, 3.0F, 0.0F, false);
			Leftboots.setTextureOffset(100, 60).addBox(-2.0F, 8.0F, -3.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			Leftboots.setTextureOffset(42, 93).addBox(-2.0F, 5.0F, 2.0F, 4.0F, 7.0F, 1.0F, 0.0F, false);
			Leftboots.setTextureOffset(0, 56).addBox(-3.0F, 5.0F, -2.0F, 1.0F, 7.0F, 4.0F, 0.0F, false);
			Leftboots.setTextureOffset(50, 0).addBox(2.0F, 5.0F, -2.0F, 1.0F, 7.0F, 4.0F, 0.0F, false);
			Leftboots.setTextureOffset(17, 78).addBox(-1.0F, 3.4626F, -3.6237F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Leftboots.setTextureOffset(44, 27).addBox(2.5F, 6.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			Leftboots.setTextureOffset(36, 42).addBox(-3.5F, 6.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			Leftboots.setTextureOffset(22, 20).addBox(2.25F, 10.0F, -0.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Leftboots.setTextureOffset(0, 2).addBox(0.5F, 11.0F, -6.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Leftboots.setTextureOffset(0, 0).addBox(-1.5F, 11.0F, -6.0F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Leftboots.setTextureOffset(104, 10).addBox(-1.0F, 11.0F, 2.5F, 2.0F, 1.0F, 2.0F, 0.0F, false);
			RightLeg_r12 = new ModelRenderer(this);
			RightLeg_r12.setRotationPoint(-1.9F, 9.8182F, -0.3658F);
			Leftboots.addChild(RightLeg_r12);
			setRotationAngle(RightLeg_r12, -0.6981F, 0.0F, 0.0F);
			RightLeg_r12.setTextureOffset(88, 13).addBox(0.9F, -2.0F, 2.5F, 2.0F, 1.0F, 2.0F, 0.0F, false);
			RightLeg_r13 = new ModelRenderer(this);
			RightLeg_r13.setRotationPoint(-0.5F, 9.1041F, -2.8238F);
			Leftboots.addChild(RightLeg_r13);
			setRotationAngle(RightLeg_r13, -0.3054F, 0.0F, 0.0F);
			RightLeg_r13.setTextureOffset(61, 105).addBox(-1.0F, -1.0F, -0.5F, 3.0F, 2.0F, 1.0F, 0.0F, false);
			RightLeg_r14 = new ModelRenderer(this);
			RightLeg_r14.setRotationPoint(0.5852F, 3.4997F, -5.023F);
			Leftboots.addChild(RightLeg_r14);
			setRotationAngle(RightLeg_r14, 0.3927F, 0.3927F, 0.0F);
			RightLeg_r14.setTextureOffset(24, 4).addBox(-4.0F, 3.0F, -0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg_r15 = new ModelRenderer(this);
			RightLeg_r15.setRotationPoint(-0.5852F, 3.4997F, -5.023F);
			Leftboots.addChild(RightLeg_r15);
			setRotationAngle(RightLeg_r15, 0.3927F, -0.3927F, 0.0F);
			RightLeg_r15.setTextureOffset(24, 11).addBox(2.0F, 3.0F, -0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg_r16 = new ModelRenderer(this);
			RightLeg_r16.setRotationPoint(0.6349F, 6.4527F, -4.903F);
			Leftboots.addChild(RightLeg_r16);
			setRotationAngle(RightLeg_r16, -0.3491F, 0.3927F, 0.0F);
			RightLeg_r16.setTextureOffset(30, 28).addBox(-4.0F, -4.0F, -0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg_r17 = new ModelRenderer(this);
			RightLeg_r17.setRotationPoint(-0.7638F, 6.3786F, -4.903F);
			Leftboots.addChild(RightLeg_r17);
			setRotationAngle(RightLeg_r17, -0.3491F, -0.3927F, 0.0436F);
			RightLeg_r17.setTextureOffset(22, 46).addBox(2.0F, -4.0F, -0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg_r18 = new ModelRenderer(this);
			RightLeg_r18.setRotationPoint(0.0F, 8.3321F, -4.864F);
			Leftboots.addChild(RightLeg_r18);
			setRotationAngle(RightLeg_r18, -0.3491F, 0.0F, 0.0F);
			RightLeg_r18.setTextureOffset(36, 46).addBox(-1.0F, -6.0F, -0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg_r19 = new ModelRenderer(this);
			RightLeg_r19.setRotationPoint(-1.0391F, 6.4626F, -3.9272F);
			Leftboots.addChild(RightLeg_r19);
			setRotationAngle(RightLeg_r19, 0.0F, -0.3927F, 0.0F);
			RightLeg_r19.setTextureOffset(6, 56).addBox(2.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			RightLeg_r20 = new ModelRenderer(this);
			RightLeg_r20.setRotationPoint(0.1152F, 6.4626F, -3.5445F);
			Leftboots.addChild(RightLeg_r20);
			setRotationAngle(RightLeg_r20, 0.0F, 0.3927F, 0.0F);
			RightLeg_r20.setTextureOffset(59, 77).addBox(-3.0F, -3.0F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			RightLeg_r21 = new ModelRenderer(this);
			RightLeg_r21.setRotationPoint(0.0F, 6.2916F, -3.1539F);
			Leftboots.addChild(RightLeg_r21);
			setRotationAngle(RightLeg_r21, 0.3491F, 0.0F, 0.0F);
			RightLeg_r21.setTextureOffset(44, 101).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			RightLeg_r22 = new ModelRenderer(this);
			RightLeg_r22.setRotationPoint(-0.5F, 10.9568F, -3.4195F);
			Leftboots.addChild(RightLeg_r22);
			setRotationAngle(RightLeg_r22, 0.3491F, 0.0F, 0.0F);
			RightLeg_r22.setTextureOffset(71, 21).addBox(-1.0F, -0.5F, -1.5F, 3.0F, 1.0F, 3.0F, 0.0F, false);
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
			Rightboots.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			Leftboots.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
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
	public static class Modelpa_1_armure_oricron extends EntityModel<Entity> {
		private final ModelRenderer RightLeg;
		private final ModelRenderer LeftLeg;

		public Modelpa_1_armure_oricron() {
			textureWidth = 128;
			textureHeight = 128;
			RightLeg = new ModelRenderer(this);
			RightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			RightLeg.setTextureOffset(0, 20).addBox(-2.0F, 1.0F, -3.0F, 4.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(0, 22).addBox(-2.0F, 1.0F, 2.0F, 4.0F, 1.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(6, 0).addBox(-1.0F, 2.0F, 2.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(0, 34).addBox(-3.0F, 1.0F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			RightLeg.setTextureOffset(6, 4).addBox(-3.0F, 2.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			RightLeg.setTextureOffset(0, 12).addBox(2.0F, 2.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			RightLeg.setTextureOffset(0, 29).addBox(2.0F, 1.0F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			LeftLeg = new ModelRenderer(this);
			LeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			LeftLeg.setTextureOffset(0, 18).addBox(-2.0F, 1.0F, -3.0F, 4.0F, 1.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 16).addBox(-2.0F, 1.0F, 2.0F, 4.0F, 1.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 4).addBox(-1.0F, 2.0F, 2.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 24).addBox(2.0F, 1.0F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 0).addBox(2.0F, 2.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 8).addBox(-3.0F, 2.0F, -1.0F, 1.0F, 2.0F, 2.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 39).addBox(-3.0F, 1.0F, -2.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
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
	public static class Modelc_1_armure_oricron extends EntityModel<Entity> {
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
		private final ModelRenderer decacasque;
		private final ModelRenderer Head_r13;
		private final ModelRenderer Head_r14;
		private final ModelRenderer Head_r15;
		private final ModelRenderer Head_r16;
		private final ModelRenderer Head_r17;
		private final ModelRenderer Head_r18;
		private final ModelRenderer Head_r19;
		private final ModelRenderer Head_r20;
		private final ModelRenderer Head_r21;
		private final ModelRenderer Head_r22;
		private final ModelRenderer Head_r23;
		private final ModelRenderer Head_r24;
		private final ModelRenderer Head_r25;
		private final ModelRenderer Head_r26;
		private final ModelRenderer Head_r27;
		private final ModelRenderer Head_r28;

		public Modelc_1_armure_oricron() {
			textureWidth = 128;
			textureHeight = 128;
			Head = new ModelRenderer(this);
			Head.setRotationPoint(0.0F, 0.0F, 0.0F);
			Head.setTextureOffset(0, 25).addBox(-2.0F, -13.0F, -2.0F, 4.0F, 2.0F, 4.0F, 0.0F, false);
			Head.setTextureOffset(0, 40).addBox(-1.0F, -20.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(0, 31).addBox(-4.0F, -8.0F, 4.0F, 8.0F, 8.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 21).addBox(-4.0F, -8.0F, -5.0F, 8.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 24).addBox(-2.0F, -1.0F, -5.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 16).addBox(1.0F, -1.0F, -5.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(28, 11).addBox(-5.0F, -6.0F, -5.0F, 3.0F, 9.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(8, 19).addBox(-4.0F, -3.5F, -5.25F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(8, 17).addBox(-3.5F, -1.25F, -5.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(8, 17).addBox(-3.5F, -5.5F, -5.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(8, 17).addBox(2.5F, -1.25F, -5.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(8, 17).addBox(2.25F, -5.5F, -5.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(8, 19).addBox(3.0F, -3.5F, -5.25F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(8, 19).addBox(3.5F, 1.5F, -5.25F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(8, 19).addBox(-4.5F, 1.5F, -5.25F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 49).addBox(2.0F, -6.0F, -5.0F, 3.0F, 9.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(10, 32).addBox(4.0F, -8.0F, -4.0F, 1.0F, 8.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(0, 70).addBox(-5.0F, -8.5F, -4.0F, 10.0F, 1.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(10, 32).addBox(-5.0F, -8.0F, -4.0F, 1.0F, 8.0F, 8.0F, 0.0F, true);
			Head.setTextureOffset(14, 20).addBox(-7.0F, -7.0F, -2.0F, 2.0F, 4.0F, 4.0F, 0.0F, true);
			Head.setTextureOffset(26, 21).addBox(-9.75F, -14.0F, -1.0F, 2.0F, 12.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(15, 48).addBox(-12.75F, -12.0F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(15, 48).addBox(-11.75F, -7.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(0, 0).addBox(-17.6835F, -23.8689F, -1.0F, 5.0F, 3.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(14, 48).addBox(-16.0059F, -17.7946F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(12, 53).addBox(-8.0F, -6.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, true);
			Head.setTextureOffset(0, 5).addBox(-15.6649F, -0.5585F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(0, 0).addBox(12.6835F, -23.8689F, -1.0F, 5.0F, 3.0F, 2.0F, 0.0F, true);
			Head.setTextureOffset(14, 48).addBox(13.0059F, -17.7946F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(26, 21).addBox(7.75F, -14.0F, -1.0F, 2.0F, 12.0F, 2.0F, 0.0F, true);
			Head.setTextureOffset(14, 48).addBox(9.75F, -12.0F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(15, 48).addBox(9.75F, -7.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(12, 53).addBox(6.0F, -6.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(14, 20).addBox(5.0F, -7.0F, -2.0F, 2.0F, 4.0F, 4.0F, 0.0F, false);
			Head.setTextureOffset(0, 5).addBox(12.6649F, -0.5585F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, true);
			Head_r1 = new ModelRenderer(this);
			Head_r1.setRotationPoint(10.8635F, -4.703F, 0.0F);
			Head.addChild(Head_r1);
			setRotationAngle(Head_r1, 0.0F, 0.0F, -0.9599F);
			Head_r1.setTextureOffset(10, 5).addBox(-4.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F, 0.0F, false);
			Head_r2 = new ModelRenderer(this);
			Head_r2.setRotationPoint(7.3668F, -20.1295F, 0.0F);
			Head.addChild(Head_r2);
			setRotationAngle(Head_r2, 0.0F, 0.0F, -0.2182F);
			Head_r2.setTextureOffset(14, 48).addBox(1.0F, 3.5F, -1.0F, 4.0F, 2.0F, 2.0F, 0.0F, false);
			Head_r2.setTextureOffset(28, 0).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 9.0F, 2.0F, 0.0F, false);
			Head_r2.setTextureOffset(14, 0).addBox(1.0F, -2.5F, -1.0F, 5.0F, 3.0F, 2.0F, 0.0F, false);
			Head_r3 = new ModelRenderer(this);
			Head_r3.setRotationPoint(-10.8635F, -4.703F, 0.0F);
			Head.addChild(Head_r3);
			setRotationAngle(Head_r3, 0.0F, 0.0F, 0.9599F);
			Head_r3.setTextureOffset(22, 52).addBox(2.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F, 0.0F, false);
			Head_r4 = new ModelRenderer(this);
			Head_r4.setRotationPoint(-7.3668F, -20.1295F, 0.0F);
			Head.addChild(Head_r4);
			setRotationAngle(Head_r4, 0.0F, 0.0F, 0.2182F);
			Head_r4.setTextureOffset(14, 48).addBox(-5.0F, 3.5F, -1.0F, 4.0F, 2.0F, 2.0F, 0.0F, false);
			Head_r4.setTextureOffset(8, 57).addBox(-6.0F, -2.5F, -1.0F, 5.0F, 3.0F, 2.0F, 0.0F, false);
			Head_r4.setTextureOffset(0, 59).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 9.0F, 2.0F, 0.0F, false);
			Head_r5 = new ModelRenderer(this);
			Head_r5.setRotationPoint(0.0F, -10.4749F, 0.0F);
			Head.addChild(Head_r5);
			setRotationAngle(Head_r5, 0.7854F, -0.7854F, 0.0F);
			Head_r5.setTextureOffset(2, 33).addBox(-1.0F, -0.7145F, 0.7855F, 2.0F, 6.0F, 1.0F, 0.0F, false);
			Head_r6 = new ModelRenderer(this);
			Head_r6.setRotationPoint(0.0F, -10.4749F, 0.0F);
			Head.addChild(Head_r6);
			setRotationAngle(Head_r6, -0.7854F, -0.7854F, 0.0F);
			Head_r6.setTextureOffset(8, 48).addBox(-1.0F, -0.7145F, -1.7855F, 2.0F, 6.0F, 1.0F, 0.0F, false);
			Head_r7 = new ModelRenderer(this);
			Head_r7.setRotationPoint(0.0F, -10.4749F, 0.0F);
			Head.addChild(Head_r7);
			setRotationAngle(Head_r7, 2.3562F, -0.7854F, 3.1416F);
			Head_r7.setTextureOffset(2, 33).addBox(-1.0F, -0.7145F, -1.7855F, 2.0F, 6.0F, 1.0F, 0.0F, false);
			Head_r8 = new ModelRenderer(this);
			Head_r8.setRotationPoint(0.0F, -10.4749F, 0.0F);
			Head.addChild(Head_r8);
			setRotationAngle(Head_r8, -2.3562F, -0.7854F, -3.1416F);
			Head_r8.setTextureOffset(1, 33).addBox(-1.0F, -0.7145F, 0.7855F, 2.0F, 6.0F, 1.0F, 0.0F, false);
			Head_r9 = new ModelRenderer(this);
			Head_r9.setRotationPoint(0.0F, -10.4749F, 0.0F);
			Head.addChild(Head_r9);
			setRotationAngle(Head_r9, 0.0F, -1.5708F, 0.7854F);
			Head_r9.setTextureOffset(6, 79).addBox(-2.0F, 0.2855F, 0.7855F, 4.0F, 5.0F, 1.0F, 0.0F, true);
			Head_r10 = new ModelRenderer(this);
			Head_r10.setRotationPoint(0.0F, -10.4749F, 0.0F);
			Head.addChild(Head_r10);
			setRotationAngle(Head_r10, 0.0F, -1.5708F, -0.7854F);
			Head_r10.setTextureOffset(0, 79).addBox(-2.0F, 0.2855F, -1.7855F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			Head_r11 = new ModelRenderer(this);
			Head_r11.setRotationPoint(0.0F, -7.6464F, 4.6464F);
			Head.addChild(Head_r11);
			setRotationAngle(Head_r11, 0.7854F, 0.0F, 0.0F);
			Head_r11.setTextureOffset(16, 79).addBox(-2.0F, -5.0F, -0.5F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			Head_r12 = new ModelRenderer(this);
			Head_r12.setRotationPoint(0.0F, -7.6464F, -4.6464F);
			Head.addChild(Head_r12);
			setRotationAngle(Head_r12, -0.7854F, 0.0F, 0.0F);
			Head_r12.setTextureOffset(8, 17).addBox(-0.5F, -3.25F, -0.75F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r12.setTextureOffset(8, 19).addBox(-0.5F, -1.75F, -0.75F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			Head_r12.setTextureOffset(14, 13).addBox(-2.0F, -5.0F, -0.5F, 4.0F, 5.0F, 1.0F, 0.0F, false);
			decacasque = new ModelRenderer(this);
			decacasque.setRotationPoint(0.0F, 25.5F, 0.0F);
			Head.addChild(decacasque);
			decacasque.setTextureOffset(22, 114).addBox(-3.0F, -48.0F, 1.0F, 6.0F, 6.0F, 4.0F, 0.0F, false);
			decacasque.setTextureOffset(0, 110).addBox(-2.0F, -47.0F, 5.0F, 4.0F, 4.0F, 14.0F, 0.0F, false);
			decacasque.setTextureOffset(0, 9).addBox(2.0F, -47.0F, 0.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			decacasque.setTextureOffset(0, 14).addBox(-3.0F, -48.0F, 0.0F, 6.0F, 1.0F, 1.0F, 0.0F, false);
			decacasque.setTextureOffset(0, 9).addBox(-3.0F, -47.0F, 0.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			Head_r13 = new ModelRenderer(this);
			Head_r13.setRotationPoint(0.0F, -51.7286F, 0.139F);
			decacasque.addChild(Head_r13);
			setRotationAngle(Head_r13, -0.7418F, 0.0F, 0.0F);
			Head_r13.setTextureOffset(0, 99).addBox(-2.0F, 0.0F, 6.75F, 4.0F, 4.0F, 6.0F, 0.0F, false);
			Head_r14 = new ModelRenderer(this);
			Head_r14.setRotationPoint(1.8878F, -41.869F, 16.5312F);
			decacasque.addChild(Head_r14);
			setRotationAngle(Head_r14, -0.607F, -0.228F, 0.2706F);
			Head_r14.setTextureOffset(26, 52).addBox(-2.0F, -2.0F, -8.0F, 4.0F, 4.0F, 14.0F, 0.0F, false);
			Head_r15 = new ModelRenderer(this);
			Head_r15.setRotationPoint(0.0F, -43.4663F, 3.4115F);
			decacasque.addChild(Head_r15);
			setRotationAngle(Head_r15, -0.1309F, 0.0F, 0.0F);
			Head_r15.setTextureOffset(36, 115).addBox(-2.0F, 0.0F, 12.75F, 4.0F, 4.0F, 9.0F, 0.0F, false);
			Head_r16 = new ModelRenderer(this);
			Head_r16.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r16);
			setRotationAngle(Head_r16, -0.2618F, 0.0F, 0.0F);
			Head_r16.setTextureOffset(34, 80).addBox(-2.0F, 0.0F, 3.75F, 4.0F, 4.0F, 9.0F, 0.0F, false);
			Head_r16.setTextureOffset(62, 112).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 12.0F, 0.0F, false);
			Head_r17 = new ModelRenderer(this);
			Head_r17.setRotationPoint(-1.8878F, -41.869F, 16.5312F);
			decacasque.addChild(Head_r17);
			setRotationAngle(Head_r17, -0.607F, 0.228F, -0.2706F);
			Head_r17.setTextureOffset(26, 52).addBox(-2.0F, -2.0F, -8.0F, 4.0F, 4.0F, 14.0F, 0.0F, false);
			Head_r18 = new ModelRenderer(this);
			Head_r18.setRotationPoint(0.0F, -39.1054F, 22.785F);
			decacasque.addChild(Head_r18);
			setRotationAngle(Head_r18, -0.3927F, 0.0F, 0.0F);
			Head_r18.setTextureOffset(32, 93).addBox(-2.0F, -2.0F, -7.0F, 4.0F, 4.0F, 14.0F, 0.0F, false);
			Head_r19 = new ModelRenderer(this);
			Head_r19.setRotationPoint(0.0F, -43.8678F, 19.5835F);
			decacasque.addChild(Head_r19);
			setRotationAngle(Head_r19, -0.7854F, 0.0F, 0.0F);
			Head_r19.setTextureOffset(88, 103).addBox(-2.0F, -2.0F, -7.0F, 4.0F, 4.0F, 16.0F, 0.0F, false);
			Head_r20 = new ModelRenderer(this);
			Head_r20.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r20);
			setRotationAngle(Head_r20, -0.1745F, 0.3054F, -1.2217F);
			Head_r20.setTextureOffset(34, 16).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 12.0F, 0.0F, false);
			Head_r21 = new ModelRenderer(this);
			Head_r21.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r21);
			setRotationAngle(Head_r21, -0.1745F, 0.1745F, -0.2182F);
			Head_r21.setTextureOffset(14, 84).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 12.0F, 0.0F, false);
			Head_r22 = new ModelRenderer(this);
			Head_r22.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r22);
			setRotationAngle(Head_r22, -0.1745F, -0.1745F, 0.2182F);
			Head_r22.setTextureOffset(34, 16).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 12.0F, 0.0F, false);
			Head_r23 = new ModelRenderer(this);
			Head_r23.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r23);
			setRotationAngle(Head_r23, -0.1745F, -0.3054F, 1.2217F);
			Head_r23.setTextureOffset(34, 16).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 12.0F, 0.0F, false);
			Head_r24 = new ModelRenderer(this);
			Head_r24.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r24);
			setRotationAngle(Head_r24, 0.2618F, 0.0F, 0.0F);
			Head_r24.setTextureOffset(34, 16).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 12.0F, 0.0F, false);
			Head_r25 = new ModelRenderer(this);
			Head_r25.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r25);
			setRotationAngle(Head_r25, 0.0F, -0.5236F, 0.0F);
			Head_r25.setTextureOffset(31, 57).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 9.0F, 0.0F, false);
			Head_r26 = new ModelRenderer(this);
			Head_r26.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r26);
			setRotationAngle(Head_r26, 0.0F, 0.5236F, 0.0F);
			Head_r26.setTextureOffset(4, 115).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 9.0F, 0.0F, false);
			Head_r27 = new ModelRenderer(this);
			Head_r27.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r27);
			setRotationAngle(Head_r27, 0.0F, 0.2182F, 0.0F);
			Head_r28 = new ModelRenderer(this);
			Head_r28.setRotationPoint(0.0F, -45.0F, 4.25F);
			decacasque.addChild(Head_r28);
			setRotationAngle(Head_r28, 0.0F, -0.2182F, 0.0F);
			Head_r28.setTextureOffset(3, 115).addBox(-2.0F, -2.0F, 0.75F, 4.0F, 4.0F, 9.0F, 0.0F, false);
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
