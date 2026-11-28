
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
public class RobenecromancienItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:robenecromancien_helmet")
	public static final Item helmet = null;
	@ObjectHolder("lemopemodv2:robenecromancien_chestplate")
	public static final Item body = null;
	@ObjectHolder("lemopemodv2:robenecromancien_leggings")
	public static final Item legs = null;
	@ObjectHolder("lemopemodv2:robenecromancien_boots")
	public static final Item boots = null;

	public RobenecromancienItem(Lemopemodv2ModElements instance) {
		super(instance, 290);
	}

	@Override
	public void initElements() {
		IArmorMaterial armormaterial = new IArmorMaterial() {
			@Override
			public int getDurability(EquipmentSlotType slot) {
				return new int[]{13, 15, 16, 11}[slot.getIndex()] * 50;
			}

			@Override
			public int getDamageReductionAmount(EquipmentSlotType slot) {
				return new int[]{4, 7, 8, 4}[slot.getIndex()];
			}

			@Override
			public int getEnchantability() {
				return 15;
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
				return "robenecromancien";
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
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.HEAD, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedHead = new Modelrobe_necro_tete_V4().Head;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_robe_necro_casque_v4.png";
			}
		}.setRegistryName("robenecromancien_helmet"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.CHEST, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedBody = new Modelrobe_necro_V4().Body;
				armorModel.bipedLeftArm = new Modelrobe_necro_V4().LeftArm;
				armorModel.bipedRightArm = new Modelrobe_necro_V4().RightArm;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_robe_necro_v4.png";
			}
		}.setRegistryName("robenecromancien_chestplate"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.LEGS, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new Modelrobe_necro_jambes_V4v2().LeftLeg;
				armorModel.bipedRightLeg = new Modelrobe_necro_jambes_V4v2().RightLeg;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/robe_necro_jambes_v4v2.png";
			}
		}.setRegistryName("robenecromancien_leggings"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.FEET, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new Modelrobe_necro_V4().leftboots2;
				armorModel.bipedRightLeg = new Modelrobe_necro_V4().rightboots2;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_robe_necro_v4.png";
			}
		}.setRegistryName("robenecromancien_boots"));
	}

	// Made with Blockbench 4.7.2
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelrobe_necro_V4 extends EntityModel<Entity> {
		private final ModelRenderer Head;
		private final ModelRenderer head3;
		private final ModelRenderer Body;
		private final ModelRenderer body3;
		private final ModelRenderer cube_r5;
		private final ModelRenderer cube_r6;
		private final ModelRenderer cube_r7;
		private final ModelRenderer cube_r8;
		private final ModelRenderer RightArm;
		private final ModelRenderer leftArm3;
		private final ModelRenderer LeftArm;
		private final ModelRenderer rightArm3;
		private final ModelRenderer RightLeg;
		private final ModelRenderer rightLeg3;
		private final ModelRenderer LeftLeg;
		private final ModelRenderer leftLeg3;
		private final ModelRenderer leftboots2;
		private final ModelRenderer rightboots2;

		public Modelrobe_necro_V4() {
			textureWidth = 128;
			textureHeight = 128;
			Head = new ModelRenderer(this);
			Head.setRotationPoint(0.0F, 0.0F, 0.0F);
			head3 = new ModelRenderer(this);
			head3.setRotationPoint(0.0F, 0.0F, 0.0F);
			Head.addChild(head3);
			head3.setTextureOffset(18, 55).addBox(-4.0F, -8.0F, 4.0F, 8.0F, 8.0F, 1.0F, 0.0F, false);
			head3.setTextureOffset(26, 0).addBox(-4.0F, -9.0F, -6.0F, 8.0F, 1.0F, 1.0F, 0.0F, false);
			head3.setTextureOffset(0, 0).addBox(-4.0F, -9.0F, -5.0F, 8.0F, 1.0F, 10.0F, 0.0F, false);
			head3.setTextureOffset(0, 11).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 1.0F, 9.0F, 0.0F, false);
			head3.setTextureOffset(66, 0).addBox(-3.0F, -10.0F, 5.0F, 6.0F, 10.0F, 1.0F, 0.0F, false);
			head3.setTextureOffset(25, 11).addBox(-5.0F, -8.0F, 5.0F, 2.0F, 8.0F, 1.0F, 0.0F, false);
			head3.setTextureOffset(0, 11).addBox(3.0F, -8.0F, 5.0F, 2.0F, 8.0F, 1.0F, 0.0F, false);
			head3.setTextureOffset(42, 40).addBox(-5.0F, -4.0F, -4.0F, 1.0F, 4.0F, 9.0F, 0.0F, false);
			head3.setTextureOffset(22, 21).addBox(-5.0F, -9.0F, -5.0F, 1.0F, 5.0F, 10.0F, 0.0F, false);
			head3.setTextureOffset(0, 21).addBox(4.0F, -9.0F, -5.0F, 1.0F, 5.0F, 10.0F, 0.0F, false);
			head3.setTextureOffset(36, 27).addBox(4.0F, -4.0F, -4.0F, 1.0F, 4.0F, 9.0F, 0.0F, false);
			Body = new ModelRenderer(this);
			Body.setRotationPoint(0.0F, 0.0F, 0.0F);
			body3 = new ModelRenderer(this);
			body3.setRotationPoint(0.0F, 0.0F, 0.0F);
			Body.addChild(body3);
			body3.setTextureOffset(47, 28).addBox(-4.0F, -1.0F, -2.0F, 8.0F, 1.0F, 4.0F, 0.0F, false);
			body3.setTextureOffset(0, 55).addBox(-4.0F, -1.0F, -3.0F, 8.0F, 13.0F, 1.0F, 0.0F, false);
			body3.setTextureOffset(42, 53).addBox(-4.0F, -1.0F, 2.0F, 8.0F, 13.0F, 1.0F, 0.0F, false);
			body3.setTextureOffset(28, 36).addBox(-5.0F, -1.0F, -3.0F, 1.0F, 13.0F, 6.0F, 0.0F, false);
			body3.setTextureOffset(14, 36).addBox(4.0F, -1.0F, -3.0F, 1.0F, 13.0F, 6.0F, 0.0F, false);
			cube_r5 = new ModelRenderer(this);
			cube_r5.setRotationPoint(4.0F, 9.0F, 0.0F);
			body3.addChild(cube_r5);
			setRotationAngle(cube_r5, 0.0F, 0.0F, -0.1309F);
			cube_r5.setTextureOffset(22, 36).addBox(0.0F, 12.0F, -2.0F, 1.0F, 2.0F, 4.0F, 0.0F, false);
			cube_r5.setTextureOffset(0, 36).addBox(0.0F, -1.0F, -3.0F, 1.0F, 13.0F, 6.0F, 0.0F, false);
			cube_r6 = new ModelRenderer(this);
			cube_r6.setRotationPoint(-4.0F, 9.0F, 5.0F);
			body3.addChild(cube_r6);
			setRotationAngle(cube_r6, 0.1309F, 0.0F, 0.0F);
			cube_r6.setTextureOffset(26, 5).addBox(1.0F, 12.0F, -3.0F, 6.0F, 2.0F, 1.0F, 0.0F, false);
			cube_r6.setTextureOffset(48, 14).addBox(0.0F, -1.0F, -3.0F, 8.0F, 13.0F, 1.0F, 0.0F, false);
			cube_r7 = new ModelRenderer(this);
			cube_r7.setRotationPoint(-4.0F, 9.0F, 0.0F);
			body3.addChild(cube_r7);
			setRotationAngle(cube_r7, -0.1309F, 0.0F, 0.0F);
			cube_r7.setTextureOffset(26, 2).addBox(1.0F, 12.0F, -3.0F, 6.0F, 2.0F, 1.0F, 0.0F, false);
			cube_r7.setTextureOffset(48, 0).addBox(0.0F, -1.0F, -3.0F, 8.0F, 13.0F, 1.0F, 0.0F, false);
			cube_r8 = new ModelRenderer(this);
			cube_r8.setRotationPoint(-5.0F, 9.0F, 0.0F);
			body3.addChild(cube_r8);
			setRotationAngle(cube_r8, 0.0F, 0.0F, 0.1309F);
			cube_r8.setTextureOffset(8, 36).addBox(0.0F, 12.0F, -2.0F, 1.0F, 2.0F, 4.0F, 0.0F, false);
			cube_r8.setTextureOffset(34, 5).addBox(0.0F, -1.0F, -3.0F, 1.0F, 13.0F, 6.0F, 0.0F, false);
			RightArm = new ModelRenderer(this);
			RightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
			leftArm3 = new ModelRenderer(this);
			leftArm3.setRotationPoint(0.0F, 0.0F, 0.0F);
			RightArm.addChild(leftArm3);
			leftArm3.setTextureOffset(56, 64).addBox(1.0F, -2.0F, -2.0F, 1.0F, 11.0F, 4.0F, 0.0F, false);
			leftArm3.setTextureOffset(18, 64).addBox(-4.0F, -2.0F, -2.0F, 1.0F, 11.0F, 4.0F, 0.0F, false);
			leftArm3.setTextureOffset(28, 75).addBox(-3.0F, -2.0F, 2.0F, 4.0F, 11.0F, 1.0F, 0.0F, false);
			leftArm3.setTextureOffset(66, 74).addBox(-3.0F, -2.0F, -3.0F, 4.0F, 11.0F, 1.0F, 0.0F, false);
			leftArm3.setTextureOffset(53, 34).addBox(-3.0F, -3.0F, -3.0F, 4.0F, 1.0F, 6.0F, 0.0F, false);
			LeftArm = new ModelRenderer(this);
			LeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
			rightArm3 = new ModelRenderer(this);
			rightArm3.setRotationPoint(0.0F, 0.0F, 0.0F);
			LeftArm.addChild(rightArm3);
			rightArm3.setTextureOffset(71, 25).addBox(-1.0F, -2.0F, 2.0F, 4.0F, 11.0F, 1.0F, 0.0F, false);
			rightArm3.setTextureOffset(60, 49).addBox(-2.0F, -2.0F, -2.0F, 1.0F, 11.0F, 4.0F, 0.0F, false);
			rightArm3.setTextureOffset(32, 60).addBox(3.0F, -2.0F, -2.0F, 1.0F, 11.0F, 4.0F, 0.0F, false);
			rightArm3.setTextureOffset(66, 41).addBox(-1.0F, -2.0F, -3.0F, 4.0F, 11.0F, 1.0F, 0.0F, false);
			rightArm3.setTextureOffset(12, 21).addBox(-1.0F, -3.0F, -3.0F, 4.0F, 1.0F, 6.0F, 0.0F, false);
			RightLeg = new ModelRenderer(this);
			RightLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			rightLeg3 = new ModelRenderer(this);
			rightLeg3.setRotationPoint(0.0F, 0.0F, 0.0F);
			RightLeg.addChild(rightLeg3);
			rightLeg3.setTextureOffset(66, 60).addBox(2.0F, -1.0F, -2.0F, 1.0F, 10.0F, 4.0F, 0.0F, false);
			rightLeg3.setTextureOffset(66, 11).addBox(-3.0F, -1.0F, -2.0F, 1.0F, 10.0F, 4.0F, 0.0F, false);
			rightLeg3.setTextureOffset(76, 11).addBox(-2.0F, -1.0F, -3.0F, 4.0F, 10.0F, 1.0F, 0.0F, false);
			rightLeg3.setTextureOffset(72, 53).addBox(-2.0F, -1.0F, 2.0F, 4.0F, 10.0F, 1.0F, 0.0F, false);
			LeftLeg = new ModelRenderer(this);
			LeftLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			leftLeg3 = new ModelRenderer(this);
			leftLeg3.setRotationPoint(0.0F, 0.0F, 0.0F);
			LeftLeg.addChild(leftLeg3);
			leftLeg3.setTextureOffset(76, 64).addBox(-2.2F, -1.0F, 2.0F, 4.0F, 10.0F, 1.0F, 0.0F, false);
			leftLeg3.setTextureOffset(76, 37).addBox(-2.2F, -1.0F, -3.0F, 4.0F, 10.0F, 1.0F, 0.0F, false);
			leftLeg3.setTextureOffset(0, 69).addBox(1.8F, -1.0F, -2.0F, 1.0F, 10.0F, 4.0F, 0.0F, false);
			leftLeg3.setTextureOffset(42, 67).addBox(-3.2F, -1.0F, -2.0F, 1.0F, 10.0F, 4.0F, 0.0F, false);
			leftboots2 = new ModelRenderer(this);
			leftboots2.setRotationPoint(-1.9F, 12.0F, 0.0F);
			leftboots2.setTextureOffset(53, 41).addBox(-3.2F, 9.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			leftboots2.setTextureOffset(34, 24).addBox(1.8F, 9.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			leftboots2.setTextureOffset(10, 79).addBox(-2.2F, 9.0F, -3.0F, 4.0F, 3.0F, 1.0F, 0.0F, false);
			leftboots2.setTextureOffset(0, 28).addBox(-2.2F, 10.0F, -4.0F, 3.0F, 2.0F, 1.0F, 0.0F, false);
			leftboots2.setTextureOffset(76, 75).addBox(-2.2F, 9.0F, 2.0F, 4.0F, 3.0F, 1.0F, 0.0F, false);
			rightboots2 = new ModelRenderer(this);
			rightboots2.setRotationPoint(1.9F, 12.0F, 0.0F);
			rightboots2.setTextureOffset(0, 21).addBox(-3.0F, 9.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			rightboots2.setTextureOffset(0, 0).addBox(2.0F, 9.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			rightboots2.setTextureOffset(76, 48).addBox(-2.0F, 9.0F, -3.0F, 4.0F, 3.0F, 1.0F, 0.0F, false);
			rightboots2.setTextureOffset(0, 7).addBox(-1.0F, 10.0F, -4.0F, 3.0F, 2.0F, 1.0F, 0.0F, false);
			rightboots2.setTextureOffset(6, 69).addBox(-2.0F, 9.0F, 2.0F, 4.0F, 3.0F, 1.0F, 0.0F, false);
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
			leftboots2.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			rightboots2.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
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
	public static class Modelrobe_necro_jambes_V4v2 extends EntityModel<Entity> {
		private final ModelRenderer RightLeg;
		private final ModelRenderer rightLeg3;
		private final ModelRenderer LeftLeg;
		private final ModelRenderer leftLeg3;

		public Modelrobe_necro_jambes_V4v2() {
			textureWidth = 128;
			textureHeight = 128;
			RightLeg = new ModelRenderer(this);
			RightLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			rightLeg3 = new ModelRenderer(this);
			rightLeg3.setRotationPoint(0.0F, 0.0F, 0.0F);
			RightLeg.addChild(rightLeg3);
			rightLeg3.setTextureOffset(8, 21).addBox(2.0F, -1.0F, -2.0F, 1.0F, 10.0F, 4.0F, 0.0F, false);
			rightLeg3.setTextureOffset(3, 2).addBox(-3.0F, -1.0F, -2.0F, 1.0F, 10.0F, 4.0F, 0.0F, false);
			rightLeg3.setTextureOffset(13, 2).addBox(-2.0F, -1.0F, -3.0F, 4.0F, 10.0F, 1.0F, 0.0F, false);
			rightLeg3.setTextureOffset(14, 14).addBox(-2.0F, -1.0F, 2.0F, 4.0F, 10.0F, 1.0F, 0.0F, false);
			LeftLeg = new ModelRenderer(this);
			LeftLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			leftLeg3 = new ModelRenderer(this);
			leftLeg3.setRotationPoint(0.0F, 0.0F, 0.0F);
			LeftLeg.addChild(leftLeg3);
			leftLeg3.setTextureOffset(25, 29).addBox(-2.2F, -1.0F, 2.0F, 4.0F, 10.0F, 1.0F, 0.0F, false);
			leftLeg3.setTextureOffset(25, 2).addBox(-2.2F, -1.0F, -3.0F, 4.0F, 10.0F, 1.0F, 0.0F, false);
			leftLeg3.setTextureOffset(3, 39).addBox(1.8F, -1.0F, -2.0F, 1.0F, 10.0F, 4.0F, 0.0F, false);
			leftLeg3.setTextureOffset(16, 39).addBox(-3.2F, -1.0F, -2.0F, 1.0F, 10.0F, 4.0F, 0.0F, false);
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

	// Made with Blockbench 4.7.2
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelrobe_necro_tete_V4 extends EntityModel<Entity> {
		private final ModelRenderer Head;
		private final ModelRenderer head3;

		public Modelrobe_necro_tete_V4() {
			textureWidth = 128;
			textureHeight = 128;
			Head = new ModelRenderer(this);
			Head.setRotationPoint(0.0F, 0.0F, 0.0F);
			head3 = new ModelRenderer(this);
			head3.setRotationPoint(0.0F, 0.0F, 0.0F);
			Head.addChild(head3);
			head3.setTextureOffset(18, 55).addBox(-4.0F, -8.0F, 4.0F, 8.0F, 8.0F, 1.0F, 0.0F, false);
			head3.setTextureOffset(26, 0).addBox(-4.0F, -9.0F, -6.0F, 8.0F, 1.0F, 1.0F, 0.0F, false);
			head3.setTextureOffset(0, 0).addBox(-4.0F, -9.0F, -5.0F, 8.0F, 1.0F, 10.0F, 0.0F, false);
			head3.setTextureOffset(0, 11).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 1.0F, 9.0F, 0.0F, false);
			head3.setTextureOffset(66, 0).addBox(-3.0F, -10.0F, 5.0F, 6.0F, 10.0F, 1.0F, 0.0F, false);
			head3.setTextureOffset(25, 11).addBox(-5.0F, -8.0F, 5.0F, 2.0F, 8.0F, 1.0F, 0.0F, false);
			head3.setTextureOffset(0, 11).addBox(3.0F, -8.0F, 5.0F, 2.0F, 8.0F, 1.0F, 0.0F, false);
			head3.setTextureOffset(42, 40).addBox(-5.0F, -4.0F, -4.0F, 1.0F, 4.0F, 9.0F, 0.0F, false);
			head3.setTextureOffset(22, 21).addBox(-5.0F, -9.0F, -5.0F, 1.0F, 5.0F, 10.0F, 0.0F, false);
			head3.setTextureOffset(0, 21).addBox(4.0F, -9.0F, -5.0F, 1.0F, 5.0F, 10.0F, 0.0F, false);
			head3.setTextureOffset(36, 27).addBox(4.0F, -4.0F, -4.0F, 1.0F, 4.0F, 9.0F, 0.0F, false);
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
