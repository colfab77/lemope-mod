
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
public class GivrelithearmureArmorItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:givrelithearmure_armor_helmet")
	public static final Item helmet = null;
	@ObjectHolder("lemopemodv2:givrelithearmure_armor_chestplate")
	public static final Item body = null;
	@ObjectHolder("lemopemodv2:givrelithearmure_armor_leggings")
	public static final Item legs = null;
	@ObjectHolder("lemopemodv2:givrelithearmure_armor_boots")
	public static final Item boots = null;

	public GivrelithearmureArmorItem(Lemopemodv2ModElements instance) {
		super(instance, 178);
	}

	@Override
	public void initElements() {
		IArmorMaterial armormaterial = new IArmorMaterial() {
			@Override
			public int getDurability(EquipmentSlotType slot) {
				return new int[]{13, 15, 16, 11}[slot.getIndex()] * 30;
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
				return Ingredient.fromStacks(new ItemStack(GivrelitheitemItem.block));
			}

			@OnlyIn(Dist.CLIENT)
			@Override
			public String getName() {
				return "givrelithearmure_armor";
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
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.HEAD, new Item.Properties().group(MajbiomeItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedHead = new Modelcasque_givrelithe().Head;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_en_givrelithe.png";
			}
		}.setRegistryName("givrelithearmure_armor_helmet"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.CHEST, new Item.Properties().group(MajbiomeItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedBody = new Modelarmure_givrelithe().Body;
				armorModel.bipedLeftArm = new Modelarmure_givrelithe().LeftArm;
				armorModel.bipedRightArm = new Modelarmure_givrelithe().RightArm;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_en_givrelithe_complette_sans_casque.png";
			}
		}.setRegistryName("givrelithearmure_armor_chestplate"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.LEGS, new Item.Properties().group(MajbiomeItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new Modelarmure_givrelith_pentalon().LeftLeg;
				armorModel.bipedRightLeg = new Modelarmure_givrelith_pentalon().RightLeg;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_en_givrelithe_pantalon.png";
			}
		}.setRegistryName("givrelithearmure_armor_leggings"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.FEET, new Item.Properties().group(MajbiomeItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new Modelarmure_givrelithe().LeftBoots;
				armorModel.bipedRightLeg = new Modelarmure_givrelithe().RightBoots;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_en_givrelithe_complette_sans_casque.png";
			}
		}.setRegistryName("givrelithearmure_armor_boots"));
	}

	// Made with Blockbench 4.7.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelcasque_givrelithe extends EntityModel<Entity> {
		private final ModelRenderer Head;

		public Modelcasque_givrelithe() {
			textureWidth = 128;
			textureHeight = 128;
			Head = new ModelRenderer(this);
			Head.setRotationPoint(0.0F, 0.0F, 0.0F);
			Head.setTextureOffset(11, 36).addBox(-1.0F, -8.0F, -5.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 45).addBox(-5.0F, -8.0F, -5.0F, 2.0F, 8.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(4, 46).addBox(-5.0F, -8.0F, -4.0F, 1.0F, 7.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(6, 45).addBox(3.0F, -8.0F, -5.0F, 2.0F, 8.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 62).addBox(4.0F, -8.0F, -4.0F, 1.0F, 7.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(15, 40).addBox(-1.0F, -12.0F, -5.0F, 2.0F, 4.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(20, 12).addBox(-1.0F, -14.0F, -5.0F, 2.0F, 2.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(10, 20).addBox(-1.0F, -12.0F, 4.0F, 2.0F, 13.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(0, 35).addBox(1.0F, -9.0F, 4.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 25).addBox(-5.0F, -9.0F, 4.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 10).addBox(1.0F, -9.0F, -5.0F, 4.0F, 1.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(0, 0).addBox(-5.0F, -9.0F, -5.0F, 4.0F, 1.0F, 9.0F, 0.0F, false);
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

	// Made with Blockbench 4.7.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelarmure_givrelith_pentalon extends EntityModel<Entity> {
		private final ModelRenderer RightLeg;
		private final ModelRenderer LeftLeg;

		public Modelarmure_givrelith_pentalon() {
			textureWidth = 128;
			textureHeight = 128;
			RightLeg = new ModelRenderer(this);
			RightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			RightLeg.setTextureOffset(24, 8).addBox(-2.0F, 2.0F, -3.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(10, -4).addBox(0.0F, 2.0F, -7.0F, 0.0F, 4.0F, 4.0F, 0.0F, false);
			RightLeg.setTextureOffset(-4, 10).addBox(-2.0F, 4.0F, -7.0F, 4.0F, 0.0F, 4.0F, 0.0F, false);
			RightLeg.setTextureOffset(9, 18).addBox(2.0F, 3.0F, -3.0F, 1.0F, 2.0F, 5.0F, 0.0F, false);
			RightLeg.setTextureOffset(24, 27).addBox(-3.0F, 3.0F, -3.0F, 1.0F, 2.0F, 5.0F, 0.0F, false);
			RightLeg.setTextureOffset(22, 0).addBox(-3.0F, 3.0F, 2.0F, 6.0F, 2.0F, 1.0F, 0.0F, false);
			LeftLeg = new ModelRenderer(this);
			LeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			LeftLeg.setTextureOffset(0, 16).addBox(-2.0F, 2.0F, -3.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, -4).addBox(0.0F, 2.0F, -7.0F, 0.0F, 4.0F, 4.0F, 0.0F, false);
			LeftLeg.setTextureOffset(-4, 6).addBox(-2.0F, 4.0F, -7.0F, 4.0F, 0.0F, 4.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 23).addBox(-3.0F, 3.0F, -3.0F, 1.0F, 2.0F, 5.0F, 0.0F, false);
			LeftLeg.setTextureOffset(23, 20).addBox(2.0F, 3.0F, -3.0F, 1.0F, 2.0F, 5.0F, 0.0F, false);
			LeftLeg.setTextureOffset(22, 15).addBox(-3.0F, 3.0F, 2.0F, 6.0F, 2.0F, 1.0F, 0.0F, false);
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
	public static class Modelarmure_givrelithe extends EntityModel<Entity> {
		private final ModelRenderer Head;
		private final ModelRenderer Body;
		private final ModelRenderer RightArm;
		private final ModelRenderer RightArm_r1;
		private final ModelRenderer LeftArm;
		private final ModelRenderer RightArm_r2;
		private final ModelRenderer RightLeg;
		private final ModelRenderer LeftLeg;
		private final ModelRenderer RightBoots;
		private final ModelRenderer LeftBoots;

		public Modelarmure_givrelithe() {
			textureWidth = 128;
			textureHeight = 128;
			Head = new ModelRenderer(this);
			Head.setRotationPoint(0.0F, 0.0F, 0.0F);
			Head.setTextureOffset(84, 104).addBox(-1.0F, -8.0F, -5.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(72, 104).addBox(-5.0F, -8.0F, -5.0F, 2.0F, 8.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(91, 52).addBox(-5.0F, -8.0F, -4.0F, 1.0F, 7.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(102, 102).addBox(3.0F, -8.0F, -5.0F, 2.0F, 8.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(52, 65).addBox(4.0F, -8.0F, -4.0F, 1.0F, 7.0F, 8.0F, 0.0F, false);
			Head.setTextureOffset(65, 60).addBox(-1.0F, -12.0F, -5.0F, 2.0F, 4.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(78, 64).addBox(-1.0F, -14.0F, -5.0F, 2.0F, 2.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(112, 30).addBox(-1.0F, -12.0F, 4.0F, 2.0F, 13.0F, 2.0F, 0.0F, false);
			Head.setTextureOffset(117, 61).addBox(1.0F, -9.0F, 4.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(52, 94).addBox(-5.0F, -9.0F, 4.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(69, 31).addBox(1.0F, -9.0F, -5.0F, 4.0F, 1.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(52, 30).addBox(-5.0F, -9.0F, -5.0F, 4.0F, 1.0F, 9.0F, 0.0F, false);
			Body = new ModelRenderer(this);
			Body.setRotationPoint(0.0F, 0.0F, 0.0F);
			Body.setTextureOffset(49, 16).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 6.0F, 2.0F, 0.0F, false);
			Body.setTextureOffset(30, 42).addBox(0.0F, 0.0F, -6.0F, 0.0F, 11.0F, 3.0F, 0.0F, false);
			Body.setTextureOffset(0, 50).addBox(-4.0F, 6.0F, -3.0F, 8.0F, 6.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(22, 17).addBox(-5.0F, 0.0F, 2.0F, 10.0F, 12.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(43, 40).addBox(-5.0F, 0.0F, -3.0F, 1.0F, 12.0F, 5.0F, 0.0F, false);
			Body.setTextureOffset(18, 43).addBox(4.0F, 0.0F, -3.0F, 1.0F, 12.0F, 5.0F, 0.0F, false);
			RightArm = new ModelRenderer(this);
			RightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
			RightArm.setTextureOffset(57, 24).addBox(-3.0F, -5.0F, -2.0F, 4.0F, 3.0F, 4.0F, 0.0F, false);
			RightArm.setTextureOffset(63, 72).addBox(-3.0F, -5.0F, -3.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(72, 53).addBox(-3.0F, -5.0F, 2.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(50, 41).addBox(-3.0F, -9.0F, 2.5F, 4.0F, 4.0F, 0.0F, 0.0F, false);
			RightArm.setTextureOffset(68, 0).addBox(-4.0F, -5.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			RightArm.setTextureOffset(0, 74).addBox(-3.0F, 6.0F, -3.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(44, 14).addBox(-1.0F, 4.0F, -5.0F, 0.0F, 6.0F, 2.0F, 0.0F, false);
			RightArm.setTextureOffset(74, 27).addBox(-2.0F, 2.0F, -3.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(26, 74).addBox(-2.0F, 2.0F, 2.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(73, 72).addBox(-3.0F, 6.0F, 2.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(59, 57).addBox(-4.0F, 1.0F, -2.0F, 1.0F, 9.0F, 4.0F, 0.0F, false);
			RightArm.setTextureOffset(57, 70).addBox(-7.0F, 1.0F, 0.0F, 3.0F, 9.0F, 0.0F, 0.0F, false);
			RightArm_r1 = new ModelRenderer(this);
			RightArm_r1.setRotationPoint(-3.5F, -5.5F, -1.5F);
			RightArm.addChild(RightArm_r1);
			setRotationAngle(RightArm_r1, 0.0F, 0.0F, -0.7854F);
			RightArm_r1.setTextureOffset(42, 0).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			RightArm_r1.setTextureOffset(28, 61).addBox(-3.5F, -4.25F, 1.0F, 5.0F, 7.0F, 1.0F, 0.0F, false);
			RightArm_r1.setTextureOffset(18, 43).addBox(-0.5F, -1.5F, 2.5F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			LeftArm = new ModelRenderer(this);
			LeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
			LeftArm.setTextureOffset(40, 57).addBox(3.0F, 1.0F, -2.0F, 1.0F, 9.0F, 4.0F, 0.0F, false);
			LeftArm.setTextureOffset(40, 72).addBox(-1.0F, 6.0F, 2.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(59, 31).addBox(0.0F, 2.0F, 2.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(57, 51).addBox(0.0F, 2.0F, -3.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(10, 72).addBox(-1.0F, 6.0F, -3.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(10, 64).addBox(3.0F, -5.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			LeftArm.setTextureOffset(71, 65).addBox(-1.0F, -5.0F, 2.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(0, 0).addBox(-1.0F, -9.0F, 2.5F, 4.0F, 4.0F, 0.0F, 0.0F, false);
			LeftArm.setTextureOffset(71, 44).addBox(-1.0F, -5.0F, -3.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(0, 57).addBox(-1.0F, -5.0F, -2.0F, 4.0F, 3.0F, 4.0F, 0.0F, false);
			LeftArm.setTextureOffset(36, 43).addBox(1.0F, 4.0F, -5.0F, 0.0F, 6.0F, 2.0F, 0.0F, false);
			LeftArm.setTextureOffset(52, 61).addBox(4.0F, 1.0F, 0.0F, 3.0F, 9.0F, 0.0F, 0.0F, false);
			RightArm_r2 = new ModelRenderer(this);
			RightArm_r2.setRotationPoint(3.5F, -5.5F, 0.0F);
			LeftArm.addChild(RightArm_r2);
			setRotationAngle(RightArm_r2, 0.0F, 0.0F, 0.7854F);
			RightArm_r2.setTextureOffset(16, 60).addBox(-1.5F, -4.25F, -0.5F, 5.0F, 7.0F, 1.0F, 0.0F, false);
			RightArm_r2.setTextureOffset(34, 30).addBox(-0.5F, -1.5F, -2.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			RightArm_r2.setTextureOffset(18, 35).addBox(-0.5F, -1.5F, 1.0F, 1.0F, 3.0F, 1.0F, 0.0F, false);
			RightLeg = new ModelRenderer(this);
			RightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			RightLeg.setTextureOffset(69, 22).addBox(-2.0F, 2.0F, -3.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(10, 31).addBox(0.0F, 2.0F, -7.0F, 0.0F, 4.0F, 4.0F, 0.0F, false);
			RightLeg.setTextureOffset(30, 4).addBox(-2.0F, 4.0F, -7.0F, 4.0F, 0.0F, 4.0F, 0.0F, false);
			RightLeg.setTextureOffset(64, 65).addBox(2.0F, 3.0F, -3.0F, 1.0F, 2.0F, 5.0F, 0.0F, false);
			RightLeg.setTextureOffset(65, 53).addBox(-3.0F, 3.0F, -3.0F, 1.0F, 2.0F, 5.0F, 0.0F, false);
			RightLeg.setTextureOffset(67, 14).addBox(-3.0F, 3.0F, 2.0F, 6.0F, 2.0F, 1.0F, 0.0F, false);
			LeftLeg = new ModelRenderer(this);
			LeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			LeftLeg.setTextureOffset(20, 69).addBox(-2.0F, 2.0F, -3.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 31).addBox(0.0F, 2.0F, -7.0F, 0.0F, 4.0F, 4.0F, 0.0F, false);
			LeftLeg.setTextureOffset(30, 0).addBox(-2.0F, 4.0F, -7.0F, 4.0F, 0.0F, 4.0F, 0.0F, false);
			LeftLeg.setTextureOffset(45, 65).addBox(-3.0F, 3.0F, -3.0F, 1.0F, 2.0F, 5.0F, 0.0F, false);
			LeftLeg.setTextureOffset(64, 46).addBox(2.0F, 3.0F, -3.0F, 1.0F, 2.0F, 5.0F, 0.0F, false);
			LeftLeg.setTextureOffset(63, 41).addBox(-3.0F, 3.0F, 2.0F, 6.0F, 2.0F, 1.0F, 0.0F, false);
			RightBoots = new ModelRenderer(this);
			RightBoots.setRotationPoint(-1.9F, 12.0F, 0.0F);
			RightBoots.setTextureOffset(69, 60).addBox(-2.0F, 8.0F, -3.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			RightBoots.setTextureOffset(49, 20).addBox(-2.0F, 8.0F, -7.0F, 0.0F, 4.0F, 4.0F, 0.0F, false);
			RightBoots.setTextureOffset(39, 33).addBox(2.0F, 8.0F, -7.0F, 0.0F, 4.0F, 4.0F, 0.0F, false);
			RightBoots.setTextureOffset(0, 35).addBox(0.0F, 8.0F, -7.0F, 0.0F, 4.0F, 4.0F, 0.0F, false);
			RightBoots.setTextureOffset(55, 41).addBox(-3.0F, 8.0F, -3.0F, 1.0F, 4.0F, 6.0F, 0.0F, false);
			RightBoots.setTextureOffset(49, 51).addBox(2.0F, 8.0F, -3.0F, 1.0F, 4.0F, 6.0F, 0.0F, false);
			RightBoots.setTextureOffset(30, 69).addBox(-2.0F, 8.0F, 2.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			RightBoots.setTextureOffset(13, 4).addBox(-2.0F, 12.0F, -2.0F, 4.0F, 0.0F, 4.0F, 0.0F, false);
			LeftBoots = new ModelRenderer(this);
			LeftBoots.setRotationPoint(1.9F, 12.0F, 0.0F);
			LeftBoots.setTextureOffset(69, 17).addBox(-2.0F, 8.0F, -3.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			LeftBoots.setTextureOffset(26, 30).addBox(2.0F, 8.0F, -7.0F, 0.0F, 4.0F, 4.0F, 0.0F, false);
			LeftBoots.setTextureOffset(26, 26).addBox(-2.0F, 8.0F, -7.0F, 0.0F, 4.0F, 4.0F, 0.0F, false);
			LeftBoots.setTextureOffset(0, 0).addBox(0.0F, 8.0F, -7.0F, 0.0F, 4.0F, 4.0F, 0.0F, false);
			LeftBoots.setTextureOffset(51, 31).addBox(2.0F, 8.0F, -3.0F, 1.0F, 4.0F, 6.0F, 0.0F, false);
			LeftBoots.setTextureOffset(30, 51).addBox(-3.0F, 8.0F, -3.0F, 1.0F, 4.0F, 6.0F, 0.0F, false);
			LeftBoots.setTextureOffset(68, 8).addBox(-2.0F, 8.0F, 2.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			LeftBoots.setTextureOffset(13, 0).addBox(-2.0F, 12.0F, -2.0F, 4.0F, 0.0F, 4.0F, 0.0F, false);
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
			RightBoots.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
			LeftBoots.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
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
