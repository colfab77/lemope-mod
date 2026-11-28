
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
public class ArmureguerriernecomancienItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:armureguerriernecomancien_helmet")
	public static final Item helmet = null;
	@ObjectHolder("lemopemodv2:armureguerriernecomancien_chestplate")
	public static final Item body = null;
	@ObjectHolder("lemopemodv2:armureguerriernecomancien_leggings")
	public static final Item legs = null;
	@ObjectHolder("lemopemodv2:armureguerriernecomancien_boots")
	public static final Item boots = null;

	public ArmureguerriernecomancienItem(Lemopemodv2ModElements instance) {
		super(instance, 291);
	}

	@Override
	public void initElements() {
		IArmorMaterial armormaterial = new IArmorMaterial() {
			@Override
			public int getDurability(EquipmentSlotType slot) {
				return new int[]{13, 15, 16, 11}[slot.getIndex()] * 140;
			}

			@Override
			public int getDamageReductionAmount(EquipmentSlotType slot) {
				return new int[]{6, 9, 11, 6}[slot.getIndex()];
			}

			@Override
			public int getEnchantability() {
				return 40;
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
				return "armureguerriernecomancien";
			}

			@Override
			public float getToughness() {
				return 5f;
			}

			@Override
			public float getKnockbackResistance() {
				return 0.2f;
			}
		};
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.HEAD, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedHead = new Modelarmure_guerrier_necomancien_tete().Head;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_guerrier_necromancien_tete.png";
			}
		}.setRegistryName("armureguerriernecomancien_helmet"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.CHEST, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedBody = new Modelarmure_guerrier_necomancien().Body;
				armorModel.bipedLeftArm = new Modelarmure_guerrier_necomancien().LeftArm;
				armorModel.bipedRightArm = new Modelarmure_guerrier_necomancien().RightArm;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_guerrier_necromancien.png";
			}
		}.setRegistryName("armureguerriernecomancien_chestplate"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.LEGS, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new Modelarmure_guerrier_necomancien_jambe().LeftLeg;
				armorModel.bipedRightLeg = new Modelarmure_guerrier_necomancien_jambe().RightLeg;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_guerrier_necromancien_jambes.png";
			}
		}.setRegistryName("armureguerriernecomancien_leggings"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.FEET, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedLeftLeg = new Modelarmure_guerrier_necomancien().Leftboots;
				armorModel.bipedRightLeg = new Modelarmure_guerrier_necomancien().Rightboots;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_guerrier_necromancien.png";
			}
		}.setRegistryName("armureguerriernecomancien_boots"));
	}

	// Made with Blockbench 4.7.2
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modelarmure_guerrier_necomancien_jambe extends EntityModel<Entity> {
		private final ModelRenderer RightLeg;
		private final ModelRenderer LeftLeg;

		public Modelarmure_guerrier_necomancien_jambe() {
			textureWidth = 128;
			textureHeight = 128;
			RightLeg = new ModelRenderer(this);
			RightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			RightLeg.setTextureOffset(1, 48).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(19, 26).addBox(-1.0F, 2.0F, -4.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(55, 46).addBox(-2.0F, 0.0F, 2.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(59, 39).addBox(-3.0F, 2.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			RightLeg.setTextureOffset(41, 45).addBox(2.0F, 2.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			RightLeg.setTextureOffset(19, 27).addBox(2.0F, 6.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			RightLeg.setTextureOffset(27, 45).addBox(-3.0F, 6.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			LeftLeg = new ModelRenderer(this);
			LeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			LeftLeg.setTextureOffset(20, 7).addBox(-1.8F, 0.0F, -3.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(1, 1).addBox(-0.8F, 2.0F, -4.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(18, 19).addBox(-2.8F, 6.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			LeftLeg.setTextureOffset(14, 0).addBox(-2.8F, 2.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 19).addBox(-1.8F, 0.0F, 2.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(13, 38).addBox(2.2F, 2.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			LeftLeg.setTextureOffset(12, 12).addBox(2.2F, 6.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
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
	public static class Modelarmure_guerrier_necomancien extends EntityModel<Entity> {
		private final ModelRenderer Head;
		private final ModelRenderer cube_r1;
		private final ModelRenderer cube_r2;
		private final ModelRenderer cube_r3;
		private final ModelRenderer cube_r4;
		private final ModelRenderer cube_r5;
		private final ModelRenderer Body;
		private final ModelRenderer Body_r1;
		private final ModelRenderer Body_r2;
		private final ModelRenderer Body_r3;
		private final ModelRenderer Body_r4;
		private final ModelRenderer Body_r5;
		private final ModelRenderer Body_r6;
		private final ModelRenderer Body_r7;
		private final ModelRenderer Body_r8;
		private final ModelRenderer Body_r9;
		private final ModelRenderer Body_r10;
		private final ModelRenderer RightArm;
		private final ModelRenderer cube_r6;
		private final ModelRenderer cube_r7;
		private final ModelRenderer cube_r8;
		private final ModelRenderer LeftArm;
		private final ModelRenderer cube_r9;
		private final ModelRenderer cube_r10;
		private final ModelRenderer cube_r11;
		private final ModelRenderer RightLeg;
		private final ModelRenderer LeftLeg;
		private final ModelRenderer Leftboots;
		private final ModelRenderer Rightboots;

		public Modelarmure_guerrier_necomancien() {
			textureWidth = 128;
			textureHeight = 128;
			Head = new ModelRenderer(this);
			Head.setRotationPoint(0.0F, 0.0F, 0.0F);
			Head.setTextureOffset(38, 38).addBox(-5.0F, -8.0F, -5.0F, 1.0F, 8.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(68, 72).addBox(-10.0F, -10.0F, -1.0F, 5.0F, 3.0F, 3.0F, 0.0F, false);
			Head.setTextureOffset(49, 43).addBox(-5.0F, -10.0F, -1.0F, 10.0F, 1.0F, 3.0F, 0.0F, false);
			Head.setTextureOffset(54, 78).addBox(-1.0F, -10.0F, 1.0F, 2.0F, 1.0F, 4.0F, 0.0F, false);
			Head.setTextureOffset(20, 70).addBox(-1.0F, -16.0F, -5.0F, 2.0F, 7.0F, 4.0F, 0.0F, false);
			Head.setTextureOffset(52, 72).addBox(5.0F, -10.0F, -1.0F, 5.0F, 3.0F, 3.0F, 0.0F, false);
			Head.setTextureOffset(38, 21).addBox(4.0F, -8.0F, -5.0F, 1.0F, 8.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(55, 9).addBox(-5.0F, -8.0F, 4.0F, 10.0F, 8.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 19).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 1.0F, 10.0F, 0.0F, false);
			Head.setTextureOffset(94, 63).addBox(-1.0F, -7.0F, -5.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(61, 7).addBox(-4.0F, -8.0F, -5.0F, 8.0F, 1.0F, 1.0F, 0.0F, false);
			cube_r1 = new ModelRenderer(this);
			cube_r1.setRotationPoint(0.0F, 0.4048F, -4.2589F);
			Head.addChild(cube_r1);
			setRotationAngle(cube_r1, -0.48F, 0.0F, 0.0F);
			cube_r1.setTextureOffset(30, 21).addBox(-2.0F, -24.0F, -3.0F, 4.0F, 4.0F, 4.0F, 0.0F, false);
			cube_r1.setTextureOffset(30, 10).addBox(-4.0F, -20.0F, -5.0F, 8.0F, 2.0F, 9.0F, 0.0F, false);
			cube_r1.setTextureOffset(10, 92).addBox(7.0F, -19.0F, -1.5F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			cube_r1.setTextureOffset(56, 92).addBox(-9.0F, -19.0F, -1.5F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			cube_r1.setTextureOffset(86, 44).addBox(5.0F, -17.0F, -1.5F, 4.0F, 2.0F, 2.0F, 0.0F, false);
			cube_r1.setTextureOffset(86, 72).addBox(-9.0F, -17.0F, -1.5F, 4.0F, 2.0F, 2.0F, 0.0F, false);
			cube_r1.setTextureOffset(0, 0).addBox(-5.0F, -18.0F, -5.0F, 10.0F, 10.0F, 9.0F, 0.0F, false);
			cube_r2 = new ModelRenderer(this);
			cube_r2.setRotationPoint(19.4048F, -6.2589F, 0.5F);
			Head.addChild(cube_r2);
			setRotationAngle(cube_r2, 0.0F, 0.0F, -0.48F);
			cube_r2.setTextureOffset(85, 58).addBox(-8.0F, -8.0F, -1.0F, 4.0F, 3.0F, 2.0F, 0.0F, false);
			cube_r3 = new ModelRenderer(this);
			cube_r3.setRotationPoint(5.548F, -4.847F, 1.5F);
			Head.addChild(cube_r3);
			setRotationAngle(cube_r3, 0.0F, 0.0F, 1.5708F);
			cube_r3.setTextureOffset(78, 64).addBox(-10.0F, -8.0F, -2.0F, 6.0F, 2.0F, 2.0F, 0.0F, false);
			cube_r4 = new ModelRenderer(this);
			cube_r4.setRotationPoint(-18.548F, -4.847F, 1.5F);
			Head.addChild(cube_r4);
			setRotationAngle(cube_r4, 0.0F, 0.0F, 1.5708F);
			cube_r4.setTextureOffset(80, 36).addBox(-10.0F, -7.0F, -2.0F, 6.0F, 2.0F, 2.0F, 0.0F, false);
			cube_r5 = new ModelRenderer(this);
			cube_r5.setRotationPoint(-8.7607F, -0.718F, 1.5F);
			Head.addChild(cube_r5);
			setRotationAngle(cube_r5, 0.0F, 0.0F, 0.48F);
			cube_r5.setTextureOffset(85, 52).addBox(-8.0F, -8.0F, -2.0F, 4.0F, 3.0F, 2.0F, 0.0F, false);
			Body = new ModelRenderer(this);
			Body.setRotationPoint(0.0F, 0.0F, 0.0F);
			Body.setTextureOffset(0, 55).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 9.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(94, 68).addBox(-6.0F, 0.0F, -3.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(48, 71).addBox(4.0F, 0.0F, -3.0F, 2.0F, 3.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(49, 38).addBox(-5.0F, -1.0F, -2.0F, 10.0F, 1.0F, 4.0F, 0.0F, false);
			Body.setTextureOffset(29, 0).addBox(-5.0F, 0.0F, 2.0F, 10.0F, 3.0F, 6.0F, 0.0F, false);
			Body.setTextureOffset(50, 85).addBox(-10.0F, 0.0F, 3.0F, 5.0F, 2.0F, 2.0F, 0.0F, false);
			Body.setTextureOffset(85, 17).addBox(5.0F, 0.0F, 3.0F, 5.0F, 2.0F, 2.0F, 0.0F, false);
			Body.setTextureOffset(86, 76).addBox(13.854F, -1.2612F, 3.5F, 5.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(86, 30).addBox(-19.146F, -1.2612F, 3.5F, 5.0F, 1.0F, 1.0F, 0.0F, false);
			Body.setTextureOffset(56, 67).addBox(-5.0F, 6.0F, 2.0F, 10.0F, 3.0F, 2.0F, 0.0F, false);
			Body.setTextureOffset(49, 21).addBox(-5.0F, 3.0F, 2.0F, 10.0F, 3.0F, 4.0F, 0.0F, false);
			Body_r1 = new ModelRenderer(this);
			Body_r1.setRotationPoint(0.0F, -0.9554F, 8.6529F);
			Body.addChild(Body_r1);
			setRotationAngle(Body_r1, -0.5672F, 0.0F, 0.0F);
			Body_r1.setTextureOffset(89, 4).addBox(-2.0F, -20.0F, 0.0F, 4.0F, 4.0F, 1.0F, 0.0F, false);
			Body_r1.setTextureOffset(36, 55).addBox(-4.0F, -16.0F, 0.0F, 8.0F, 8.0F, 1.0F, 0.0F, false);
			Body_r2 = new ModelRenderer(this);
			Body_r2.setRotationPoint(-1.0F, -0.7097F, 8.496F);
			Body.addChild(Body_r2);
			setRotationAngle(Body_r2, -0.5672F, 0.0F, 0.0F);
			Body_r2.setTextureOffset(0, 92).addBox(-6.0F, -14.0F, -0.5F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Body_r2.setTextureOffset(89, 9).addBox(-8.0F, -17.0F, -0.5F, 2.0F, 5.0F, 2.0F, 0.0F, false);
			Body_r2.setTextureOffset(38, 38).addBox(-10.0F, -11.0F, -0.5F, 2.0F, 5.0F, 2.0F, 0.0F, false);
			Body_r2.setTextureOffset(0, 0).addBox(-11.0F, -5.0F, -0.5F, 2.0F, 5.0F, 2.0F, 0.0F, false);
			Body_r2.setTextureOffset(18, 91).addBox(8.0F, -17.0F, -0.5F, 2.0F, 5.0F, 2.0F, 0.0F, false);
			Body_r2.setTextureOffset(70, 89).addBox(10.0F, -11.0F, -0.5F, 2.0F, 5.0F, 2.0F, 0.0F, false);
			Body_r2.setTextureOffset(48, 89).addBox(11.0F, -5.0F, -0.5F, 2.0F, 5.0F, 2.0F, 0.0F, false);
			Body_r2.setTextureOffset(26, 92).addBox(5.0F, -14.0F, -0.5F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Body_r2.setTextureOffset(80, 68).addBox(6.0F, -2.0F, -0.5F, 5.0F, 2.0F, 2.0F, 0.0F, false);
			Body_r2.setTextureOffset(80, 40).addBox(-9.0F, -2.0F, -0.5F, 5.0F, 2.0F, 2.0F, 0.0F, false);
			Body_r2.setTextureOffset(58, 47).addBox(6.0F, -8.0F, -0.5F, 4.0F, 2.0F, 2.0F, 0.0F, false);
			Body_r2.setTextureOffset(86, 26).addBox(-8.0F, -8.0F, -0.5F, 4.0F, 2.0F, 2.0F, 0.0F, false);
			Body_r2.setTextureOffset(24, 30).addBox(-2.0F, -9.0F, 1.5F, 6.0F, 23.0F, 1.0F, 0.0F, false);
			Body_r2.setTextureOffset(0, 30).addBox(-4.0F, -9.0F, -0.5F, 10.0F, 23.0F, 2.0F, 0.0F, false);
			Body_r3 = new ModelRenderer(this);
			Body_r3.setRotationPoint(19.3429F, 21.9427F, 4.0F);
			Body.addChild(Body_r3);
			setRotationAngle(Body_r3, 0.0F, 0.0F, -0.3927F);
			Body_r3.setTextureOffset(81, 0).addBox(-1.0F, -24.0F, -1.0F, 5.0F, 2.0F, 2.0F, 0.0F, false);
			Body_r4 = new ModelRenderer(this);
			Body_r4.setRotationPoint(3.7541F, 31.5098F, 4.0F);
			Body.addChild(Body_r4);
			setRotationAngle(Body_r4, 0.0F, 0.0F, 0.3927F);
			Body_r4.setTextureOffset(85, 21).addBox(-29.0F, -24.0F, -1.0F, 5.0F, 2.0F, 2.0F, 0.0F, false);
			Body_r5 = new ModelRenderer(this);
			Body_r5.setRotationPoint(22.1265F, 21.8101F, 0.0F);
			Body.addChild(Body_r5);
			setRotationAngle(Body_r5, 0.0F, 0.0F, -0.2182F);
			Body_r5.setTextureOffset(90, 48).addBox(-4.0F, -25.0F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Body_r5.setTextureOffset(40, 83).addBox(-5.0F, -26.0F, -2.0F, 1.0F, 4.0F, 4.0F, 0.0F, false);
			Body_r5.setTextureOffset(38, 91).addBox(-12.0F, -28.0F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Body_r5.setTextureOffset(90, 91).addBox(-8.0F, -28.0F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Body_r5.setTextureOffset(32, 66).addBox(-12.0F, -26.0F, -2.0F, 8.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r6 = new ModelRenderer(this);
			Body_r6.setRotationPoint(20.448F, 14.2385F, -16.6316F);
			Body.addChild(Body_r6);
			setRotationAngle(Body_r6, -0.8727F, 0.0F, -0.2182F);
			Body_r6.setTextureOffset(55, 0).addBox(-12.0F, -26.0F, -2.0F, 8.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r7 = new ModelRenderer(this);
			Body_r7.setRotationPoint(20.448F, 14.2385F, 16.6316F);
			Body.addChild(Body_r7);
			setRotationAngle(Body_r7, 0.8727F, 0.0F, -0.2182F);
			Body_r7.setTextureOffset(58, 33).addBox(-12.0F, -26.0F, -2.0F, 8.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r8 = new ModelRenderer(this);
			Body_r8.setRotationPoint(-6.5058F, 25.2732F, 0.0F);
			Body.addChild(Body_r8);
			setRotationAngle(Body_r8, 0.0F, 0.0F, 0.2182F);
			Body_r8.setTextureOffset(90, 32).addBox(-15.0F, -25.0F, -1.0F, 3.0F, 2.0F, 2.0F, 0.0F, false);
			Body_r8.setTextureOffset(60, 85).addBox(-12.0F, -25.0F, -2.0F, 1.0F, 3.0F, 4.0F, 0.0F, false);
			Body_r8.setTextureOffset(73, 19).addBox(-7.0F, -28.0F, -1.0F, 3.0F, 3.0F, 2.0F, 0.0F, false);
			Body_r8.setTextureOffset(82, 88).addBox(-11.0F, -28.0F, -1.0F, 3.0F, 3.0F, 2.0F, 0.0F, false);
			Body_r8.setTextureOffset(66, 47).addBox(-12.0F, -26.0F, -2.0F, 8.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r9 = new ModelRenderer(this);
			Body_r9.setRotationPoint(-4.8272F, 17.7016F, -16.6316F);
			Body.addChild(Body_r9);
			setRotationAngle(Body_r9, -0.8727F, 0.0F, 0.2182F);
			Body_r9.setTextureOffset(58, 28).addBox(-12.0F, -26.0F, -2.0F, 8.0F, 1.0F, 4.0F, 0.0F, false);
			Body_r10 = new ModelRenderer(this);
			Body_r10.setRotationPoint(-4.8272F, 17.7016F, 16.6316F);
			Body.addChild(Body_r10);
			setRotationAngle(Body_r10, 0.8727F, 0.0F, 0.2182F);
			Body_r10.setTextureOffset(0, 66).addBox(-12.0F, -26.0F, -2.0F, 8.0F, 1.0F, 4.0F, 0.0F, false);
			RightArm = new ModelRenderer(this);
			RightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
			RightArm.setTextureOffset(42, 71).addBox(-4.0F, 1.0F, -2.0F, 1.0F, 8.0F, 4.0F, 0.0F, false);
			RightArm.setTextureOffset(32, 71).addBox(1.0F, 1.0F, -2.0F, 1.0F, 8.0F, 4.0F, 0.0F, false);
			RightArm.setTextureOffset(84, 79).addBox(-3.0F, 1.0F, -3.0F, 4.0F, 8.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(94, 78).addBox(-3.0F, 8.0F, -4.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(70, 58).addBox(-1.0F, 8.0F, -4.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			RightArm.setTextureOffset(30, 83).addBox(-3.0F, 1.0F, 2.0F, 4.0F, 8.0F, 1.0F, 0.0F, false);
			cube_r6 = new ModelRenderer(this);
			cube_r6.setRotationPoint(-4.1699F, -7.2942F, 0.0F);
			RightArm.addChild(cube_r6);
			setRotationAngle(cube_r6, 0.0F, 0.0F, -0.5236F);
			cube_r6.setTextureOffset(84, 93).addBox(-5.0F, 6.0F, -1.0F, 1.0F, 3.0F, 2.0F, 0.0F, false);
			cube_r7 = new ModelRenderer(this);
			cube_r7.setRotationPoint(-4.1699F, -4.2942F, 0.0F);
			RightArm.addChild(cube_r7);
			setRotationAngle(cube_r7, 0.0F, 0.0F, -0.5236F);
			cube_r7.setTextureOffset(34, 94).addBox(-5.0F, 6.0F, -1.0F, 1.0F, 3.0F, 2.0F, 0.0F, false);
			cube_r8 = new ModelRenderer(this);
			cube_r8.setRotationPoint(-4.1699F, -1.2942F, 0.0F);
			RightArm.addChild(cube_r8);
			setRotationAngle(cube_r8, 0.0F, 0.0F, -0.5236F);
			cube_r8.setTextureOffset(94, 38).addBox(-5.0F, 6.0F, -1.0F, 1.0F, 3.0F, 2.0F, 0.0F, false);
			LeftArm = new ModelRenderer(this);
			LeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
			LeftArm.setTextureOffset(10, 71).addBox(-2.0F, 1.0F, -2.0F, 1.0F, 8.0F, 4.0F, 0.0F, false);
			LeftArm.setTextureOffset(0, 71).addBox(3.0F, 1.0F, -2.0F, 1.0F, 8.0F, 4.0F, 0.0F, false);
			LeftArm.setTextureOffset(10, 83).addBox(-1.0F, 1.0F, -3.0F, 4.0F, 8.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(0, 83).addBox(-1.0F, 1.0F, 2.0F, 4.0F, 8.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(70, 52).addBox(0.0F, 8.0F, -4.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			LeftArm.setTextureOffset(0, 65).addBox(2.0F, 8.0F, -4.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
			cube_r9 = new ModelRenderer(this);
			cube_r9.setRotationPoint(11.9641F, 3.2058F, 0.0F);
			LeftArm.addChild(cube_r9);
			setRotationAngle(cube_r9, 0.0F, 0.0F, 0.5236F);
			cube_r9.setTextureOffset(68, 78).addBox(-5.0F, 6.0F, -1.0F, 1.0F, 3.0F, 2.0F, 0.0F, false);
			cube_r10 = new ModelRenderer(this);
			cube_r10.setRotationPoint(11.9641F, -2.7942F, 0.0F);
			LeftArm.addChild(cube_r10);
			setRotationAngle(cube_r10, 0.0F, 0.0F, 0.5236F);
			cube_r10.setTextureOffset(64, 92).addBox(-5.0F, 6.0F, -1.0F, 1.0F, 3.0F, 2.0F, 0.0F, false);
			cube_r11 = new ModelRenderer(this);
			cube_r11.setRotationPoint(11.9641F, 0.2058F, 0.0F);
			LeftArm.addChild(cube_r11);
			setRotationAngle(cube_r11, 0.0F, 0.0F, 0.5236F);
			cube_r11.setTextureOffset(78, 91).addBox(-5.0F, 6.0F, -1.0F, 1.0F, 3.0F, 2.0F, 0.0F, false);
			RightLeg = new ModelRenderer(this);
			RightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			RightLeg.setTextureOffset(20, 81).addBox(-2.0F, 0.0F, -3.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(78, 26).addBox(-1.0F, 2.0F, -4.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(74, 79).addBox(-2.0F, 0.0F, 2.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			RightLeg.setTextureOffset(78, 72).addBox(-3.0F, 2.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			RightLeg.setTextureOffset(60, 78).addBox(2.0F, 2.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			RightLeg.setTextureOffset(78, 27).addBox(2.0F, 6.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			RightLeg.setTextureOffset(46, 78).addBox(-3.0F, 6.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			LeftLeg = new ModelRenderer(this);
			LeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			LeftLeg.setTextureOffset(79, 7).addBox(-1.8F, 0.0F, -3.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(29, 0).addBox(-0.8F, 2.0F, -4.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(77, 19).addBox(-2.8F, 6.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			LeftLeg.setTextureOffset(73, 0).addBox(-2.8F, 2.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			LeftLeg.setTextureOffset(0, 19).addBox(-1.8F, 0.0F, 2.0F, 4.0F, 9.0F, 1.0F, 0.0F, false);
			LeftLeg.setTextureOffset(72, 38).addBox(2.2F, 2.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			LeftLeg.setTextureOffset(71, 12).addBox(2.2F, 6.0F, -3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
			Leftboots = new ModelRenderer(this);
			Leftboots.setRotationPoint(1.9F, 12.0F, 0.0F);
			Leftboots.setTextureOffset(70, 52).addBox(-3.0F, 11.0F, -3.0F, 5.0F, 1.0F, 5.0F, 0.0F, false);
			Leftboots.setTextureOffset(36, 64).addBox(-3.0F, 10.0F, -3.0F, 5.0F, 1.0F, 1.0F, 0.0F, false);
			Leftboots.setTextureOffset(49, 28).addBox(-3.0F, 10.0F, 1.0F, 5.0F, 1.0F, 1.0F, 0.0F, false);
			Leftboots.setTextureOffset(66, 85).addBox(1.0F, 10.0F, -2.0F, 1.0F, 1.0F, 3.0F, 0.0F, false);
			Leftboots.setTextureOffset(38, 71).addBox(-3.0F, 10.0F, -2.0F, 1.0F, 1.0F, 3.0F, 0.0F, false);
			Rightboots = new ModelRenderer(this);
			Rightboots.setRotationPoint(-1.9F, 12.0F, 0.0F);
			Rightboots.setTextureOffset(70, 58).addBox(-2.0F, 11.0F, -3.0F, 5.0F, 1.0F, 5.0F, 0.0F, false);
			Rightboots.setTextureOffset(78, 34).addBox(-2.0F, 10.0F, -3.0F, 5.0F, 1.0F, 1.0F, 0.0F, false);
			Rightboots.setTextureOffset(61, 5).addBox(-2.0F, 10.0F, 1.0F, 5.0F, 1.0F, 1.0F, 0.0F, false);
			Rightboots.setTextureOffset(91, 85).addBox(-2.0F, 10.0F, -2.0F, 1.0F, 1.0F, 3.0F, 0.0F, false);
			Rightboots.setTextureOffset(6, 71).addBox(2.0F, 10.0F, -2.0F, 1.0F, 1.0F, 3.0F, 0.0F, false);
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
	public static class Modelarmure_guerrier_necomancien_tete extends EntityModel<Entity> {
		private final ModelRenderer Head;
		private final ModelRenderer cube_r1;
		private final ModelRenderer cube_r2;
		private final ModelRenderer cube_r3;
		private final ModelRenderer cube_r4;
		private final ModelRenderer cube_r5;

		public Modelarmure_guerrier_necomancien_tete() {
			textureWidth = 128;
			textureHeight = 128;
			Head = new ModelRenderer(this);
			Head.setRotationPoint(0.0F, 0.0F, 0.0F);
			Head.setTextureOffset(38, 38).addBox(-5.0F, -8.0F, -5.0F, 1.0F, 8.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(81, 20).addBox(-10.0F, -10.0F, -1.0F, 5.0F, 3.0F, 3.0F, 0.0F, false);
			Head.setTextureOffset(49, 43).addBox(-5.0F, -10.0F, -1.0F, 10.0F, 1.0F, 3.0F, 0.0F, false);
			Head.setTextureOffset(87, 28).addBox(-1.0F, -10.0F, 1.0F, 2.0F, 1.0F, 4.0F, 0.0F, false);
			Head.setTextureOffset(2, 32).addBox(-1.0F, -16.0F, -5.0F, 2.0F, 7.0F, 4.0F, 0.0F, false);
			Head.setTextureOffset(65, 20).addBox(5.0F, -10.0F, -1.0F, 5.0F, 3.0F, 3.0F, 0.0F, false);
			Head.setTextureOffset(38, 21).addBox(4.0F, -8.0F, -5.0F, 1.0F, 8.0F, 9.0F, 0.0F, false);
			Head.setTextureOffset(55, 9).addBox(-5.0F, -8.0F, 4.0F, 10.0F, 8.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(0, 19).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 1.0F, 10.0F, 0.0F, false);
			Head.setTextureOffset(18, 72).addBox(-1.0F, -7.0F, -5.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
			Head.setTextureOffset(61, 7).addBox(-4.0F, -8.0F, -5.0F, 8.0F, 1.0F, 1.0F, 0.0F, false);
			cube_r1 = new ModelRenderer(this);
			cube_r1.setRotationPoint(0.0F, 0.4048F, -4.2589F);
			Head.addChild(cube_r1);
			setRotationAngle(cube_r1, -0.48F, 0.0F, 0.0F);
			cube_r1.setTextureOffset(30, 21).addBox(-2.0F, -24.0F, -3.0F, 4.0F, 4.0F, 4.0F, 0.0F, false);
			cube_r1.setTextureOffset(30, 10).addBox(-4.0F, -20.0F, -5.0F, 8.0F, 2.0F, 9.0F, 0.0F, false);
			cube_r1.setTextureOffset(53, 24).addBox(7.0F, -19.0F, -1.5F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			cube_r1.setTextureOffset(64, 29).addBox(-9.0F, -19.0F, -1.5F, 2.0F, 2.0F, 2.0F, 0.0F, false);
			cube_r1.setTextureOffset(10, 53).addBox(5.0F, -17.0F, -1.5F, 4.0F, 2.0F, 2.0F, 0.0F, false);
			cube_r1.setTextureOffset(10, 81).addBox(-9.0F, -17.0F, -1.5F, 4.0F, 2.0F, 2.0F, 0.0F, false);
			cube_r1.setTextureOffset(0, 0).addBox(-5.0F, -18.0F, -5.0F, 10.0F, 10.0F, 9.0F, 0.0F, false);
			cube_r2 = new ModelRenderer(this);
			cube_r2.setRotationPoint(19.4048F, -6.2589F, 0.5F);
			Head.addChild(cube_r2);
			setRotationAngle(cube_r2, 0.0F, 0.0F, -0.48F);
			cube_r2.setTextureOffset(9, 67).addBox(-8.0F, -8.0F, -1.0F, 4.0F, 3.0F, 2.0F, 0.0F, false);
			cube_r3 = new ModelRenderer(this);
			cube_r3.setRotationPoint(5.548F, -4.847F, 1.5F);
			Head.addChild(cube_r3);
			setRotationAngle(cube_r3, 0.0F, 0.0F, 1.5708F);
			cube_r3.setTextureOffset(2, 73).addBox(-10.0F, -8.0F, -2.0F, 6.0F, 2.0F, 2.0F, 0.0F, false);
			cube_r4 = new ModelRenderer(this);
			cube_r4.setRotationPoint(-18.548F, -4.847F, 1.5F);
			Head.addChild(cube_r4);
			setRotationAngle(cube_r4, 0.0F, 0.0F, 1.5708F);
			cube_r4.setTextureOffset(4, 45).addBox(-10.0F, -7.0F, -2.0F, 6.0F, 2.0F, 2.0F, 0.0F, false);
			cube_r5 = new ModelRenderer(this);
			cube_r5.setRotationPoint(-8.7607F, -0.718F, 1.5F);
			Head.addChild(cube_r5);
			setRotationAngle(cube_r5, 0.0F, 0.0F, 0.48F);
			cube_r5.setTextureOffset(9, 61).addBox(-8.0F, -8.0F, -2.0F, 4.0F, 3.0F, 2.0F, 0.0F, false);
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
