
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
public class ArmuresqueletteItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:armuresquelette_helmet")
	public static final Item helmet = null;
	@ObjectHolder("lemopemodv2:armuresquelette_chestplate")
	public static final Item body = null;
	@ObjectHolder("lemopemodv2:armuresquelette_leggings")
	public static final Item legs = null;
	@ObjectHolder("lemopemodv2:armuresquelette_boots")
	public static final Item boots = null;

	public ArmuresqueletteItem(Lemopemodv2ModElements instance) {
		super(instance, 293);
	}

	@Override
	public void initElements() {
		IArmorMaterial armormaterial = new IArmorMaterial() {
			@Override
			public int getDurability(EquipmentSlotType slot) {
				return new int[]{13, 15, 16, 11}[slot.getIndex()] * 60;
			}

			@Override
			public int getDamageReductionAmount(EquipmentSlotType slot) {
				return new int[]{4, 7, 9, 4}[slot.getIndex()];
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
				return "armuresquelette";
			}

			@Override
			public float getToughness() {
				return 4f;
			}

			@Override
			public float getKnockbackResistance() {
				return 0.1f;
			}
		};
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.HEAD, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedHead = new Modelarmure_squelette_teteV2().Head;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_squelette_tete.png";
			}
		}.setRegistryName("armuresquelette_helmet"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.CHEST, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedBody = new Modelarmure_squelette().Body;
				armorModel.bipedLeftArm = new Modelarmure_squelette().LeftArm;
				armorModel.bipedRightArm = new Modelarmure_squelette().RightArm;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_squelette.png";
			}
		}.setRegistryName("armuresquelette_chestplate"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.LEGS, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new Modelarmure_squelette_jambes().LeftLeg;
				armorModel.bipedRightLeg = new Modelarmure_squelette_jambes().RightLeg;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_squelette_jambes.png";
			}
		}.setRegistryName("armuresquelette_leggings"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.FEET, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new Modelarmure_squelette().Leftboots;
				armorModel.bipedRightLeg = new Modelarmure_squelette().Rightboots;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_squelette.png";
			}
		}.setRegistryName("armuresquelette_boots"));
	}

	// Made with Blockbench 4.7.2
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelarmure_squelette_teteV2 extends EntityModel<Entity> {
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

		public Modelarmure_squelette_teteV2() {
			textureWidth = 128;
			textureHeight = 128;
			Head = new ModelRenderer(this);
			Head.setRotationPoint(0.0F, 0.0F, 0.0F);
			Head.setTextureOffset(2, 1).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 1.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(34, 1).addBox(-4.0F, -9.0F, -5.0F, 8.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(18, 60).addBox(-4.0F, -7.0F, -5.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(42, 58).addBox(-0.5F, -7.0F, -5.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(2, 60).addBox(3.0F, -7.0F, -5.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(31, 68).addBox(-3.0F, -7.0F, -4.9F, 6.0F, 3.0F, 0.0F, 0.0F, false);
			Head.setTextureOffset(33, 24).addBox(-4.0F, -8.0F, 4.0F, 8.0F, 8.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(42, 48).addBox(-2.0F, -8.0F, 5.0F, 4.0F, 8.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(22, 24).addBox(4.0F, -8.0F, -4.0F, 1.0F, 8.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(2, 22).addBox(-5.0F, -8.0F, -4.0F, 1.0F, 8.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(13, 24).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 4.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(64, 48).addBox(-0.9377F, -4.0F, -6.8105F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(41, 4).addBox(-2.9377F, -4.0F, -5.8105F, 6.0F, 4.0F, 1.0F, 0.0F, false);
			Head_r1 = new ModelRenderer(this);
			Head_r1.setRotationPoint(2.1561F, -2.0F, -5.4053F);
			Head.addChild(Head_r1);
			setRotationAngle(Head_r1, 0.0F, -0.48F, 0.0F);
			Head_r1.setTextureOffset(42, 34).addBox(0.0F, 2.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r2 = new ModelRenderer(this);
			Head_r2.setRotationPoint(-2.3439F, -2.0F, -4.9053F);
			Head.addChild(Head_r2);
			setRotationAngle(Head_r2, 0.0F, 0.48F, 0.0F);
			Head_r2.setTextureOffset(46, 17).addBox(0.0F, 2.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r3 = new ModelRenderer(this);
			Head_r3.setRotationPoint(-1.5939F, -2.0F, -5.9053F);
			Head.addChild(Head_r3);
			setRotationAngle(Head_r3, 0.0F, 0.48F, 0.0F);
			Head_r3.setTextureOffset(5, 71).addBox(-1.0F, -2.0F, -0.5F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			Head_r4 = new ModelRenderer(this);
			Head_r4.setRotationPoint(-0.0316F, -2.0F, -6.8288F);
			Head.addChild(Head_r4);
			setRotationAngle(Head_r4, 0.0F, -0.48F, 0.0F);
			Head_r4.setTextureOffset(18, 72).addBox(1.0F, -2.0F, -0.5F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			Head_r5 = new ModelRenderer(this);
			Head_r5.setRotationPoint(0.0123F, -5.2107F, -5.1419F);
			Head.addChild(Head_r5);
			setRotationAngle(Head_r5, -0.6981F, 0.0F, 0.0F);
			Head_r5.setTextureOffset(22, 60).addBox(-0.5F, 0.0F, 0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r5.setTextureOffset(26, 46).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r6 = new ModelRenderer(this);
			Head_r6.setRotationPoint(0.0F, -8.307F, 5.9249F);
			Head.addChild(Head_r6);
			setRotationAngle(Head_r6, 0.829F, 0.0F, 0.0F);
			Head_r6.setTextureOffset(62, 3).addBox(-2.0F, -2.0F, -1.5F, 4.0F, 3.0F, 2.0F, 0.0F, false);
			Head_r7 = new ModelRenderer(this);
			Head_r7.setRotationPoint(-1.8154F, -4.0F, 5.5979F);
			Head.addChild(Head_r7);
			setRotationAngle(Head_r7, 0.0F, -0.9163F, 0.0F);
			Head_r7.setTextureOffset(26, 52).addBox(-2.0F, -4.0F, -1.0F, 3.0F, 8.0F, 2.0F, 0.0F, false);
			Head_r8 = new ModelRenderer(this);
			Head_r8.setRotationPoint(2.4242F, -4.0F, 4.8045F);
			Head.addChild(Head_r8);
			setRotationAngle(Head_r8, 0.0F, 0.9163F, 0.0F);
			Head_r8.setTextureOffset(54, 48).addBox(-2.0F, -4.0F, -1.0F, 3.0F, 8.0F, 2.0F, 0.0F, false);
			Head_r9 = new ModelRenderer(this);
			Head_r9.setRotationPoint(-1.5F, -9.5F, 0.0F);
			Head.addChild(Head_r9);
			setRotationAngle(Head_r9, 0.0F, 0.0F, -0.48F);
			Head_r9.setTextureOffset(14, 52).addBox(-3.5F, -6.5F, -1.5F, 3.0F, 5.0F, 3.0F, 0.0F, false);
			Head_r9.setTextureOffset(14, 46).addBox(-4.0F, -1.5F, -2.0F, 4.0F, 2.0F, 4.0F, 0.0F, false);
			Head_r9.setTextureOffset(2, 11).addBox(-2.0F, -0.5F, -4.0F, 4.0F, 2.0F, 9.0F, 0.0F, false);
			Head_r10 = new ModelRenderer(this);
			Head_r10.setRotationPoint(-8.7833F, -14.1255F, -1.0F);
			Head.addChild(Head_r10);
			setRotationAngle(Head_r10, 0.0F, 0.0F, -0.9599F);
			Head_r10.setTextureOffset(2, 1).addBox(0.25F, -3.5F, 0.0F, 2.0F, 6.0F, 2.0F, 0.0F, false);
			Head_r11 = new ModelRenderer(this);
			Head_r11.setRotationPoint(7.3658F, -16.0591F, -1.0F);
			Head.addChild(Head_r11);
			setRotationAngle(Head_r11, 0.0F, 0.0F, 0.9599F);
			Head_r11.setTextureOffset(2, 11).addBox(0.25F, -3.5F, 0.0F, 2.0F, 6.0F, 2.0F, 0.0F, false);
			Head_r12 = new ModelRenderer(this);
			Head_r12.setRotationPoint(1.5863F, -9.5F, 0.0F);
			Head.addChild(Head_r12);
			setRotationAngle(Head_r12, 0.0F, 0.0F, 0.48F);
			Head_r12.setTextureOffset(2, 52).addBox(0.5F, -6.5F, -1.5F, 3.0F, 5.0F, 3.0F, 0.0F, false);
			Head_r12.setTextureOffset(42, 42).addBox(0.0F, -1.5F, -2.0F, 4.0F, 2.0F, 4.0F, 0.0F, false);
			Head_r12.setTextureOffset(19, 13).addBox(-2.0F, -0.5F, -4.0F, 4.0F, 2.0F, 9.0F, 0.0F, false);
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

	// Made with Blockbench 4.7.2
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelarmure_squelette extends EntityModel<Entity> {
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
		private final ModelRenderer Body;
		private final ModelRenderer armor2;
		private final ModelRenderer cube_r1;
		private final ModelRenderer cube_r2;
		private final ModelRenderer cube_r3;
		private final ModelRenderer cube_r4;
		private final ModelRenderer cube_r5;
		private final ModelRenderer cube_r6;
		private final ModelRenderer cube_r7;
		private final ModelRenderer armor;
		private final ModelRenderer cube_r8;
		private final ModelRenderer cube_r9;
		private final ModelRenderer cube_r10;
		private final ModelRenderer cube_r11;
		private final ModelRenderer cube_r12;
		private final ModelRenderer cube_r13;
		private final ModelRenderer cube_r14;
		private final ModelRenderer cube_r15;
		private final ModelRenderer cube_r16;
		private final ModelRenderer cube_r17;
		private final ModelRenderer RightArm;
		private final ModelRenderer LeftArm;
		private final ModelRenderer RightLeg;
		private final ModelRenderer RightLeg_r1;
		private final ModelRenderer RightLeg_r2;
		private final ModelRenderer RightLeg_r3;
		private final ModelRenderer LeftLeg;
		private final ModelRenderer RightLeg_r4;
		private final ModelRenderer RightLeg_r5;
		private final ModelRenderer Leftboots;
		private final ModelRenderer Rightboots;

		public Modelarmure_squelette() {
			textureWidth = 128;
			textureHeight = 128;
			Head = new ModelRenderer(this);
			Head.setRotationPoint(0.0F, 0.0F, 0.0F);
			Head.setTextureOffset(0, 0).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 1.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(45, 0).addBox(-4.0F, -9.0F, -5.0F, 8.0F, 2.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(16, 59).addBox(-4.0F, -7.0F, -5.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(40, 57).addBox(-0.5F, -7.0F, -5.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 59).addBox(3.0F, -7.0F, -5.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(70, 62).addBox(-3.0F, -7.0F, -4.0F, 6.0F, 3.0F, 0.0F, 0.0F, false);
			Head.setTextureOffset(31, 23).addBox(-4.0F, -8.0F, 4.0F, 8.0F, 8.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(40, 47).addBox(-2.0F, -8.0F, 5.0F, 4.0F, 8.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(20, 23).addBox(4.0F, -8.0F, -4.0F, 1.0F, 8.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(0, 21).addBox(-5.0F, -8.0F, -4.0F, 1.0F, 8.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(11, 23).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 4.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(62, 47).addBox(-0.9377F, -4.0F, -6.8105F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(52, 3).addBox(-2.9377F, -4.0F, -5.8105F, 6.0F, 4.0F, 1.0F, 0.0F, false);
			Head_r1 = new ModelRenderer(this);
			Head_r1.setRotationPoint(2.1561F, -2.0F, -5.4053F);
			Head.addChild(Head_r1);
			setRotationAngle(Head_r1, 0.0F, -0.48F, 0.0F);
			Head_r1.setTextureOffset(40, 33).addBox(0.0F, 2.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r2 = new ModelRenderer(this);
			Head_r2.setRotationPoint(-2.3439F, -2.0F, -4.9053F);
			Head.addChild(Head_r2);
			setRotationAngle(Head_r2, 0.0F, 0.48F, 0.0F);
			Head_r2.setTextureOffset(50, 16).addBox(0.0F, 2.0F, -0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r3 = new ModelRenderer(this);
			Head_r3.setRotationPoint(-1.5939F, -2.0F, -5.9053F);
			Head.addChild(Head_r3);
			setRotationAngle(Head_r3, 0.0F, 0.48F, 0.0F);
			Head_r3.setTextureOffset(10, 74).addBox(-1.0F, -2.0F, -0.5F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			Head_r4 = new ModelRenderer(this);
			Head_r4.setRotationPoint(-0.0316F, -2.0F, -6.8288F);
			Head.addChild(Head_r4);
			setRotationAngle(Head_r4, 0.0F, -0.48F, 0.0F);
			Head_r4.setTextureOffset(49, 74).addBox(1.0F, -2.0F, -0.5F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			Head_r5 = new ModelRenderer(this);
			Head_r5.setRotationPoint(0.0123F, -5.2107F, -5.1419F);
			Head.addChild(Head_r5);
			setRotationAngle(Head_r5, -0.6981F, 0.0F, 0.0F);
			Head_r5.setTextureOffset(20, 59).addBox(-0.5F, 0.0F, 0.5F, 1.0F, 2.0F, 1.0F, 0.0F, false);
			Head_r5.setTextureOffset(24, 45).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			Head_r6 = new ModelRenderer(this);
			Head_r6.setRotationPoint(0.0F, -8.307F, 5.9249F);
			Head.addChild(Head_r6);
			setRotationAngle(Head_r6, 0.829F, 0.0F, 0.0F);
			Head_r6.setTextureOffset(62, 19).addBox(-2.0F, -2.0F, -1.5F, 4.0F, 3.0F, 2.0F, 0.0F, false);
			Head_r7 = new ModelRenderer(this);
			Head_r7.setRotationPoint(-1.8154F, -4.0F, 5.5979F);
			Head.addChild(Head_r7);
			setRotationAngle(Head_r7, 0.0F, -0.9163F, 0.0F);
			Head_r7.setTextureOffset(24, 51).addBox(-2.0F, -4.0F, -1.0F, 3.0F, 8.0F, 2.0F, 0.0F, false);
			Head_r8 = new ModelRenderer(this);
			Head_r8.setRotationPoint(2.4242F, -4.0F, 4.8045F);
			Head.addChild(Head_r8);
			setRotationAngle(Head_r8, 0.0F, 0.9163F, 0.0F);
			Head_r8.setTextureOffset(52, 47).addBox(-2.0F, -4.0F, -1.0F, 3.0F, 8.0F, 2.0F, 0.0F, false);
			Head_r9 = new ModelRenderer(this);
			Head_r9.setRotationPoint(-1.5F, -9.5F, 0.0F);
			Head.addChild(Head_r9);
			setRotationAngle(Head_r9, 0.0F, 0.0F, -0.48F);
			Head_r9.setTextureOffset(12, 51).addBox(-3.5F, -6.5F, -1.5F, 3.0F, 5.0F, 3.0F, 0.0F, false);
			Head_r9.setTextureOffset(12, 45).addBox(-4.0F, -1.5F, -2.0F, 4.0F, 2.0F, 4.0F, 0.0F, false);
			Head_r9.setTextureOffset(0, 10).addBox(-2.0F, -0.5F, -4.0F, 4.0F, 2.0F, 9.0F, 0.0F, false);
			Head_r10 = new ModelRenderer(this);
			Head_r10.setRotationPoint(-8.7833F, -14.1255F, -1.0F);
			Head.addChild(Head_r10);
			setRotationAngle(Head_r10, 0.0F, 0.0F, -0.9599F);
			Head_r10.setTextureOffset(0, 0).addBox(0.25F, -3.5F, 0.0F, 2.0F, 6.0F, 2.0F, 0.0F, false);
			Head_r11 = new ModelRenderer(this);
			Head_r11.setRotationPoint(7.3658F, -16.0591F, -1.0F);
			Head.addChild(Head_r11);
			setRotationAngle(Head_r11, 0.0F, 0.0F, 0.9599F);
			Head_r11.setTextureOffset(0, 10).addBox(0.25F, -3.5F, 0.0F, 2.0F, 6.0F, 2.0F, 0.0F, false);
			Head_r12 = new ModelRenderer(this);
			Head_r12.setRotationPoint(1.5863F, -9.5F, 0.0F);
			Head.addChild(Head_r12);
			setRotationAngle(Head_r12, 0.0F, 0.0F, 0.48F);
			Head_r12.setTextureOffset(0, 51).addBox(0.5F, -6.5F, -1.5F, 3.0F, 5.0F, 3.0F, 0.0F, false);
			Head_r12.setTextureOffset(40, 41).addBox(0.0F, -1.5F, -2.0F, 4.0F, 2.0F, 4.0F, 0.0F, false);
			Head_r12.setTextureOffset(17, 12).addBox(-2.0F, -0.5F, -4.0F, 4.0F, 2.0F, 9.0F, 0.0F, false);
			Body = new ModelRenderer(this);
			Body.setRotationPoint(0.0F, 0.0F, 0.0F);
			Body.setTextureOffset(12, 40).addBox(4.0F, -1.0F, -2.0F, 6.0F, 1.0F, 4.0F, 0.0F, false);
			Body.setTextureOffset(56, 44).addBox(4.0F, -2.0F, -1.0F, 6.0F, 1.0F, 2.0F, 0.0F, false);
			Body.setTextureOffset(72, 17).addBox(-8.0F, -2.0F, -1.0F, 4.0F, 1.0F, 2.0F, 0.0F, false);
			Body.setTextureOffset(50, 11).addBox(-8.0F, -1.0F, -2.0F, 4.0F, 1.0F, 4.0F, 0.0F, false);
			Body.setTextureOffset(25, 0).addBox(-4.0F, -1.0F, -2.0F, 8.0F, 1.0F, 4.0F, 0.0F, false);
			Body.setTextureOffset(34, 5).addBox(-4.0F, -1.0F, -3.0F, 8.0F, 9.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(34, 51).addBox(-1.0F, -1.0F, 2.0F, 2.0F, 13.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(0, 38).addBox(-3.0F, -1.0F, 2.0F, 6.0F, 13.0F, 0.0F, 0.0F, false);
			armor2 = new ModelRenderer(this);
			armor2.setRotationPoint(-15.3914F, -0.511F, 0.0F);
			Body.addChild(armor2);
			setRotationAngle(armor2, 0.0F, 0.0F, 0.3491F);
			cube_r1 = new ModelRenderer(this);
			cube_r1.setRotationPoint(7.389F, -2.4695F, 0.0F);
			armor2.addChild(cube_r1);
			setRotationAngle(cube_r1, 0.0F, 0.0F, -2.5744F);
			cube_r1.setTextureOffset(58, 53).addBox(0.0F, -0.5F, -2.0F, 3.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r2 = new ModelRenderer(this);
			cube_r2.setRotationPoint(6.2901F, -1.4081F, 5.3172F);
			armor2.addChild(cube_r2);
			setRotationAngle(cube_r2, -0.48F, 0.0F, -1.6581F);
			cube_r2.setTextureOffset(51, 26).addBox(-3.0F, -0.5F, -4.0F, 6.0F, 1.0F, 2.0F, 0.0F, false);
			cube_r3 = new ModelRenderer(this);
			cube_r3.setRotationPoint(7.2905F, -5.4965F, 5.3172F);
			armor2.addChild(cube_r3);
			setRotationAngle(cube_r3, -0.48F, 0.0F, -1.0036F);
			cube_r3.setTextureOffset(52, 8).addBox(-3.0F, -0.5F, -4.0F, 6.0F, 1.0F, 2.0F, 0.0F, false);
			cube_r4 = new ModelRenderer(this);
			cube_r4.setRotationPoint(4.9539F, -6.9851F, 0.0049F);
			armor2.addChild(cube_r4);
			setRotationAngle(cube_r4, 0.48F, 0.0F, -1.0036F);
			cube_r4.setTextureOffset(58, 16).addBox(-3.0F, -0.5F, -4.0F, 6.0F, 1.0F, 2.0F, 0.0F, false);
			cube_r5 = new ModelRenderer(this);
			cube_r5.setRotationPoint(3.5301F, -1.1666F, 0.0049F);
			armor2.addChild(cube_r5);
			setRotationAngle(cube_r5, 0.48F, 0.0F, -1.6581F);
			cube_r5.setTextureOffset(52, 41).addBox(-3.0F, -0.5F, -4.0F, 6.0F, 1.0F, 2.0F, 0.0F, false);
			cube_r6 = new ModelRenderer(this);
			cube_r6.setRotationPoint(5.7804F, -6.4586F, 0.0F);
			armor2.addChild(cube_r6);
			setRotationAngle(cube_r6, 0.0F, 0.0F, -1.0036F);
			cube_r6.setTextureOffset(36, 41).addBox(-3.0F, -1.5F, -1.0F, 2.0F, 1.0F, 2.0F, 0.0F, false);
			cube_r6.setTextureOffset(46, 57).addBox(0.0F, -1.5F, -1.0F, 2.0F, 1.0F, 2.0F, 0.0F, false);
			cube_r6.setTextureOffset(36, 36).addBox(-3.0F, -0.5F, -2.0F, 6.0F, 1.0F, 4.0F, 0.0F, false);
			cube_r7 = new ModelRenderer(this);
			cube_r7.setRotationPoint(3.9835F, -7.2292F, 0.0F);
			armor2.addChild(cube_r7);
			setRotationAngle(cube_r7, 0.0F, 0.0F, -1.6581F);
			cube_r7.setTextureOffset(25, 5).addBox(-9.0F, -1.5F, -1.0F, 2.0F, 1.0F, 2.0F, 0.0F, false);
			cube_r7.setTextureOffset(20, 28).addBox(-6.0F, -1.5F, -1.0F, 2.0F, 1.0F, 2.0F, 0.0F, false);
			cube_r7.setTextureOffset(34, 15).addBox(-9.0F, -0.5F, -2.0F, 6.0F, 1.0F, 4.0F, 0.0F, false);
			armor = new ModelRenderer(this);
			armor.setRotationPoint(14.2342F, -5.2099F, 0.0F);
			Body.addChild(armor);
			setRotationAngle(armor, 0.0F, 0.0F, -0.3054F);
			armor.setTextureOffset(50, 16).addBox(-5.5F, 2.5F, -2.0F, 2.0F, 6.0F, 4.0F, 0.0F, false);
			armor.setTextureOffset(6, 59).addBox(-3.5F, 3.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			armor.setTextureOffset(12, 42).addBox(-3.5F, 5.5F, -0.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			armor.setTextureOffset(56, 58).addBox(-3.5F, 6.25F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			cube_r8 = new ModelRenderer(this);
			cube_r8.setRotationPoint(-4.5871F, 9.6482F, -1.0F);
			armor.addChild(cube_r8);
			setRotationAngle(cube_r8, 0.0F, 0.0F, 0.4363F);
			cube_r8.setTextureOffset(55, 74).addBox(-0.5F, -1.5F, 0.0F, 1.0F, 3.0F, 2.0F, 0.0F, false);
			cube_r9 = new ModelRenderer(this);
			cube_r9.setRotationPoint(-7.8202F, 5.0662F, 0.0F);
			armor.addChild(cube_r9);
			setRotationAngle(cube_r9, 0.0F, 0.0F, -0.4363F);
			cube_r9.setTextureOffset(43, 26).addBox(3.0F, -8.5F, -3.0F, 1.0F, 2.0F, 6.0F, 0.0F, false);
			cube_r9.setTextureOffset(28, 41).addBox(3.0F, -6.5F, -2.0F, 2.0F, 6.0F, 4.0F, 0.0F, false);
			cube_r10 = new ModelRenderer(this);
			cube_r10.setRotationPoint(-5.1237F, 5.5F, 3.5374F);
			armor.addChild(cube_r10);
			setRotationAngle(cube_r10, 0.0F, -0.3491F, 0.0F);
			cube_r10.setTextureOffset(53, 30).addBox(0.0F, -3.0F, -2.0F, 1.0F, 6.0F, 4.0F, 0.0F, false);
			cube_r11 = new ModelRenderer(this);
			cube_r11.setRotationPoint(-6.2395F, 0.4673F, 3.5374F);
			armor.addChild(cube_r11);
			setRotationAngle(cube_r11, 0.0F, -0.3491F, -0.4363F);
			cube_r11.setTextureOffset(50, 57).addBox(0.0F, -3.0F, -2.0F, 1.0F, 6.0F, 4.0F, 0.0F, false);
			cube_r12 = new ModelRenderer(this);
			cube_r12.setRotationPoint(-6.3553F, 0.5213F, -3.39F);
			armor.addChild(cube_r12);
			setRotationAngle(cube_r12, 0.0F, 0.4363F, -0.4363F);
			cube_r12.setTextureOffset(0, 59).addBox(0.0F, -3.0F, -2.0F, 1.0F, 6.0F, 4.0F, 0.0F, false);
			cube_r13 = new ModelRenderer(this);
			cube_r13.setRotationPoint(-5.2515F, -0.5F, -3.39F);
			armor.addChild(cube_r13);
			setRotationAngle(cube_r13, 0.0F, 0.4363F, 0.0F);
			cube_r13.setTextureOffset(40, 57).addBox(0.0F, 3.0F, -2.0F, 1.0F, 6.0F, 4.0F, 0.0F, false);
			cube_r14 = new ModelRenderer(this);
			cube_r14.setRotationPoint(-2.0558F, 0.6855F, 0.0F);
			armor.addChild(cube_r14);
			setRotationAngle(cube_r14, 0.0F, 0.0F, -1.789F);
			cube_r14.setTextureOffset(25, 10).addBox(-2.75F, -2.0F, -0.5F, 3.0F, 1.0F, 1.0F, 0.0F, false);
			cube_r14.setTextureOffset(11, 28).addBox(-2.0F, -1.0F, -0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			cube_r15 = new ModelRenderer(this);
			cube_r15.setRotationPoint(-4.3001F, -3.691F, 0.0F);
			armor.addChild(cube_r15);
			setRotationAngle(cube_r15, 0.0F, 0.0F, -1.2217F);
			cube_r15.setTextureOffset(39, 74).addBox(-5.4322F, 0.6076F, -0.5F, 4.0F, 2.0F, 1.0F, 0.0F, false);
			cube_r16 = new ModelRenderer(this);
			cube_r16.setRotationPoint(-4.8189F, -1.7555F, 0.0F);
			armor.addChild(cube_r16);
			setRotationAngle(cube_r16, 0.0F, 0.0F, -1.2217F);
			cube_r16.setTextureOffset(17, 28).addBox(0.564F, 0.4331F, -0.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			cube_r16.setTextureOffset(16, 38).addBox(1.4768F, -3.565F, -0.5F, 1.0F, 1.0F, 1.0F, 0.0F, false);
			cube_r16.setTextureOffset(43, 20).addBox(-0.5232F, -3.565F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			cube_r16.setTextureOffset(73, 35).addBox(-1.5232F, -1.565F, -0.5F, 4.0F, 2.0F, 1.0F, 0.0F, false);
			cube_r17 = new ModelRenderer(this);
			cube_r17.setRotationPoint(-4.7362F, -1.7274F, 0.0F);
			armor.addChild(cube_r17);
			setRotationAngle(cube_r17, 0.0F, 0.0F, -1.2217F);
			cube_r17.setTextureOffset(11, 21).addBox(2.4749F, -1.6522F, -0.5F, 2.0F, 1.0F, 1.0F, 0.0F, false);
			RightArm = new ModelRenderer(this);
			RightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
			RightArm.setTextureOffset(0, 69).addBox(-3.0F, -2.0F, -3.0F, 4.0F, 6.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(68, 50).addBox(-3.0F, -2.0F, 2.0F, 4.0F, 6.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(68, 43).addBox(-4.0F, -2.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			RightArm.setTextureOffset(12, 38).addBox(-4.0F, 1.0F, -2.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(25, 0).addBox(-4.0F, 1.0F, 1.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			LeftArm = new ModelRenderer(this);
			LeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
			LeftArm.setTextureOffset(46, 67).addBox(-1.0F, -2.0F, 2.0F, 4.0F, 6.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(36, 67).addBox(3.0F, -2.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			LeftArm.setTextureOffset(12, 45).addBox(3.0F, 1.0F, -2.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(28, 40).addBox(3.0F, 1.0F, 1.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(10, 67).addBox(-1.0F, -2.0F, -3.0F, 4.0F, 6.0F, 1.0F, 0.0F, false);
			RightLeg = new ModelRenderer(this);
			RightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			RightLeg.setTextureOffset(66, 66).addBox(-2.0F, 1.0F, -3.0F, 4.0F, 6.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(65, 73).addBox(-2.0F, 1.0F, 2.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(63, 25).addBox(-3.0F, 1.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			RightLeg.setTextureOffset(20, 61).addBox(2.0F, 1.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			RightLeg_r1 = new ModelRenderer(this);
			RightLeg_r1.setRotationPoint(-0.0651F, 3.1132F, -5.5F);
			RightLeg.addChild(RightLeg_r1);
			setRotationAngle(RightLeg_r1, -0.1309F, -0.1309F, -0.7854F);
			RightLeg_r1.setTextureOffset(70, 38).addBox(-1.5F, -0.5F, -0.5F, 2.0F, 2.0F, 3.0F, 0.0F, false);
			RightLeg_r2 = new ModelRenderer(this);
			RightLeg_r2.setRotationPoint(-0.0651F, 3.1132F, -4.5F);
			RightLeg.addChild(RightLeg_r2);
			setRotationAngle(RightLeg_r2, 0.0F, 0.0F, -0.7854F);
			RightLeg_r2.setTextureOffset(51, 29).addBox(-1.5F, -0.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			RightLeg_r3 = new ModelRenderer(this);
			RightLeg_r3.setRotationPoint(-0.0651F, 3.8632F, -3.5F);
			RightLeg.addChild(RightLeg_r3);
			setRotationAngle(RightLeg_r3, 0.0F, 0.0F, -0.7854F);
			RightLeg_r3.setTextureOffset(0, 25).addBox(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 1.0F, 0.0F, false);
			LeftLeg = new ModelRenderer(this);
			LeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			LeftLeg.setTextureOffset(66, 0).addBox(-2.05F, 1.0F, -3.0F, 4.0F, 6.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(19, 73).addBox(-2.05F, 1.0F, 2.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(60, 58).addBox(-3.05F, 1.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			LeftLeg.setTextureOffset(10, 59).addBox(1.95F, 1.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			RightLeg_r4 = new ModelRenderer(this);
			RightLeg_r4.setRotationPoint(-0.0826F, 3.9102F, -3.5735F);
			LeftLeg.addChild(RightLeg_r4);
			setRotationAngle(RightLeg_r4, -0.1309F, -0.1309F, -0.7854F);
			RightLeg_r4.setTextureOffset(70, 30).addBox(-1.2156F, -0.823F, -2.5402F, 2.0F, 2.0F, 3.0F, 0.0F, false);
			RightLeg_r5 = new ModelRenderer(this);
			RightLeg_r5.setRotationPoint(-0.0826F, 3.9102F, -3.5735F);
			LeftLeg.addChild(RightLeg_r5);
			setRotationAngle(RightLeg_r5, 0.0F, 0.0F, -0.7854F);
			RightLeg_r5.setTextureOffset(9, 51).addBox(-0.9595F, -1.0865F, -1.4265F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			RightLeg_r5.setTextureOffset(0, 21).addBox(-1.4898F, -1.5562F, -0.4265F, 3.0F, 3.0F, 1.0F, 0.0F, false);
			Leftboots = new ModelRenderer(this);
			Leftboots.setRotationPoint(1.9F, 12.0F, 0.0F);
			Leftboots.setTextureOffset(69, 24).addBox(-2.0F, 10.0F, -4.0F, 4.0F, 2.0F, 2.0F, 0.0F, false);
			Leftboots.setTextureOffset(13, 14).addBox(-2.0F, 12.0F, -2.0F, 4.0F, 0.0F, 4.0F, 0.0F, false);
			Leftboots.setTextureOffset(74, 12).addBox(-2.0F, 8.0F, 2.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			Leftboots.setTextureOffset(29, 74).addBox(-2.0F, 8.0F, -3.0F, 4.0F, 2.0F, 1.0F, 0.0F, false);
			Leftboots.setTextureOffset(56, 66).addBox(2.0F, 8.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			Leftboots.setTextureOffset(26, 65).addBox(-3.0F, 8.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			Rightboots = new ModelRenderer(this);
			Rightboots.setRotationPoint(-1.9F, 12.0F, 0.0F);
			Rightboots.setTextureOffset(66, 58).addBox(-1.95F, 10.0F, -4.0F, 4.0F, 2.0F, 2.0F, 0.0F, false);
			Rightboots.setTextureOffset(74, 7).addBox(-1.95F, 8.0F, 2.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			Rightboots.setTextureOffset(13, 10).addBox(-1.95F, 12.0F, -2.0F, 4.0F, 0.0F, 4.0F, 0.0F, false);
			Rightboots.setTextureOffset(64, 7).addBox(2.05F, 8.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			Rightboots.setTextureOffset(74, 20).addBox(-1.95F, 8.0F, -3.0F, 4.0F, 2.0F, 1.0F, 0.0F, false);
			Rightboots.setTextureOffset(63, 33).addBox(-2.95F, 8.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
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
			Leftboots.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			Rightboots.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
		}
	}

	// Made with Blockbench 4.7.2
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelarmure_squelette_jambes extends EntityModel<Entity> {
		private final ModelRenderer RightLeg;
		private final ModelRenderer RightLeg_r1;
		private final ModelRenderer RightLeg_r2;
		private final ModelRenderer RightLeg_r3;
		private final ModelRenderer LeftLeg;
		private final ModelRenderer RightLeg_r4;
		private final ModelRenderer RightLeg_r5;

		public Modelarmure_squelette_jambes() {
			textureWidth = 128;
			textureHeight = 128;
			RightLeg = new ModelRenderer(this);
			RightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			RightLeg.setTextureOffset(10, 54).addBox(-2.0F, 1.0F, -3.0F, 4.0F, 6.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(9, 61).addBox(-2.0F, 1.0F, 2.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(18, 1).addBox(-3.0F, 1.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			RightLeg.setTextureOffset(15, 25).addBox(2.0F, 1.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			RightLeg_r1 = new ModelRenderer(this);
			RightLeg_r1.setRotationPoint(-0.0651F, 3.1132F, -5.5F);
			RightLeg.addChild(RightLeg_r1);
			setRotationAngle(RightLeg_r1, -0.1309F, -0.1309F, -0.7854F);
			RightLeg_r1.setTextureOffset(25, 14).addBox(-1.5F, -0.5F, -0.5F, 2.0F, 2.0F, 3.0F, 0.0F, false);
			RightLeg_r2 = new ModelRenderer(this);
			RightLeg_r2.setRotationPoint(-0.0651F, 3.1132F, -4.5F);
			RightLeg.addChild(RightLeg_r2);
			setRotationAngle(RightLeg_r2, 0.0F, 0.0F, -0.7854F);
			RightLeg_r2.setTextureOffset(29, 29).addBox(-1.5F, -0.5F, -0.5F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			RightLeg_r3 = new ModelRenderer(this);
			RightLeg_r3.setRotationPoint(-0.0651F, 3.8632F, -3.5F);
			RightLeg.addChild(RightLeg_r3);
			setRotationAngle(RightLeg_r3, 0.0F, 0.0F, -0.7854F);
			RightLeg_r3.setTextureOffset(3, 7).addBox(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 1.0F, 0.0F, false);
			LeftLeg = new ModelRenderer(this);
			LeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			LeftLeg.setTextureOffset(8, 74).addBox(-2.05F, 1.0F, -3.0F, 4.0F, 6.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(14, 37).addBox(-2.05F, 1.0F, 2.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(4, 46).addBox(-3.05F, 1.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			LeftLeg.setTextureOffset(5, 23).addBox(1.95F, 1.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			RightLeg_r4 = new ModelRenderer(this);
			RightLeg_r4.setRotationPoint(-0.0826F, 3.9102F, -3.5735F);
			LeftLeg.addChild(RightLeg_r4);
			setRotationAngle(RightLeg_r4, -0.1309F, -0.1309F, -0.7854F);
			RightLeg_r4.setTextureOffset(25, 6).addBox(-1.2156F, -0.823F, -2.5402F, 2.0F, 2.0F, 3.0F, 0.0F, false);
			RightLeg_r5 = new ModelRenderer(this);
			RightLeg_r5.setRotationPoint(-0.0826F, 3.9102F, -3.5735F);
			LeftLeg.addChild(RightLeg_r5);
			setRotationAngle(RightLeg_r5, 0.0F, 0.0F, -0.7854F);
			RightLeg_r5.setTextureOffset(4, 15).addBox(-0.9595F, -1.0865F, -1.4265F, 2.0F, 2.0F, 1.0F, 0.0F, false);
			RightLeg_r5.setTextureOffset(3, 3).addBox(-1.4898F, -1.5562F, -0.4265F, 3.0F, 3.0F, 1.0F, 0.0F, false);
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

}
