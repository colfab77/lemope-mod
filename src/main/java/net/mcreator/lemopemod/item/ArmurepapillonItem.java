
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.ArmorItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.entity.model.BipedModel;

import net.mcreator.lemopemod.itemgroup.MajbiomeItemGroup;
import net.mcreator.lemopemod.itemgroup.EquipementItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.List;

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

	private static void infos(List<ITextComponent> lignes) {
		lignes.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Armure complète : vol illimité"));
		lignes.add(new StringTextComponent(TextFormatting.RED + "Armure complète : -3 cœurs"));
	}

	@Override
	public void initElements() {
		IArmorMaterial armormaterial = new IArmorMaterial() {
			@Override
			public int getDurability(EquipmentSlotType slot) {
				return new int[]{13, 15, 16, 11}[slot.getIndex()] * 40;
			}

			@Override
			public int getDamageReductionAmount(EquipmentSlotType slot) {
				return new int[]{1, 3, 4, 2}[slot.getIndex()]; // faite pour voler, pas pour encaisser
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
				return 0f;
			}

			@Override
			public float getKnockbackResistance() {
				return 0f;
			}
		};
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.HEAD, new Item.Properties().group(EquipementItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				ModeleArmurePapillon m = new ModeleArmurePapillon();
				armorModel.bipedHead = m.armorHead;
				armorModel.bipedHeadwear = m.vide;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_papillon.png";
			}

			@Override
			@OnlyIn(Dist.CLIENT)
			public void addInformation(ItemStack pile, World world, List<ITextComponent> lignes, ITooltipFlag drapeau) {
				infos(lignes);
			}
		}.setRegistryName("armurepapillon_helmet"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.CHEST, new Item.Properties().group(EquipementItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				ModeleArmurePapillon m = new ModeleArmurePapillon();
				m.animer(living);
				armorModel.bipedBody = m.armorBody;
				armorModel.bipedRightArm = m.armorRightArm;
				armorModel.bipedLeftArm = m.armorLeftArm;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_papillon.png";
			}

			@Override
			@OnlyIn(Dist.CLIENT)
			public void addInformation(ItemStack pile, World world, List<ITextComponent> lignes, ITooltipFlag drapeau) {
				infos(lignes);
			}
		}.setRegistryName("armurepapillon_chestplate"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.LEGS, new Item.Properties().group(EquipementItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				ModeleArmurePapillon m = new ModeleArmurePapillon();
				armorModel.bipedBody = m.armorBelt;
				armorModel.bipedRightLeg = m.armorRightLeg;
				armorModel.bipedLeftLeg = m.armorLeftLeg;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_papillon.png";
			}

			@Override
			@OnlyIn(Dist.CLIENT)
			public void addInformation(ItemStack pile, World world, List<ITextComponent> lignes, ITooltipFlag drapeau) {
				infos(lignes);
			}
		}.setRegistryName("armurepapillon_leggings"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.FEET, new Item.Properties().group(EquipementItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				ModeleArmurePapillon m = new ModeleArmurePapillon();
				armorModel.bipedRightLeg = m.armorRightBoot;
				armorModel.bipedLeftLeg = m.armorLeftBoot;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_papillon.png";
			}

			@Override
			@OnlyIn(Dist.CLIENT)
			public void addInformation(ItemStack pile, World world, List<ITextComponent> lignes, ITooltipFlag drapeau) {
				infos(lignes);
			}
		}.setRegistryName("armurepapillon_boots"));
	}

	/**
	 * Modele de l'armure papillon (genere par outils/armure_papillon/fabriquer.py : ne pas retoucher a la main).
	 */
	public static class ModeleArmurePapillon extends EntityModel<Entity> {
		private final ModelRenderer armorHead;
		private final ModelRenderer antenneD;
		private final ModelRenderer antenneG;
		private final ModelRenderer tempeD;
		private final ModelRenderer tempeG;
		private final ModelRenderer armorBody;
		private final ModelRenderer aileHautD;
		private final ModelRenderer aileHautG;
		private final ModelRenderer aileBasD;
		private final ModelRenderer aileBasG;
		private final ModelRenderer armorRightArm;
		private final ModelRenderer armorLeftArm;
		private final ModelRenderer armorBelt;
		private final ModelRenderer armorRightLeg;
		private final ModelRenderer hancheD;
		private final ModelRenderer armorLeftLeg;
		private final ModelRenderer hancheG;
		private final ModelRenderer armorRightBoot;
		private final ModelRenderer chevilleD;
		private final ModelRenderer armorLeftBoot;
		private final ModelRenderer chevilleG;
		final ModelRenderer vide;

		public ModeleArmurePapillon() {
			textureWidth = 128;
			textureHeight = 64;
			armorHead = new ModelRenderer(this);
			armorHead.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorHead.setTextureOffset(0, 0).addBox(-4.5F, -8.6F, -4.5F, 9.0F, 3.2F, 9.0F, 0.0F, false);
			armorHead.setTextureOffset(21, 25).addBox(-4.5F, -5.4F, 1.4F, 9.0F, 4.6F, 3.1F, 0.0F, false);
			armorHead.setTextureOffset(35, 14).addBox(-4.6F, -5.4F, -3.4F, 1.4F, 4.0F, 4.8F, 0.0F, false);
			armorHead.setTextureOffset(49, 14).addBox(3.2F, -5.4F, -3.4F, 1.4F, 4.0F, 4.8F, 0.0F, false);
			armorHead.setTextureOffset(9, 43).addBox(-4.7F, -6.3F, -4.75F, 9.4F, 1.1F, 1.2F, 0.0F, false);
			armorHead.setTextureOffset(63, 14).addBox(-0.6F, -9.4F, -4.0F, 1.2F, 0.8F, 8.0F, 0.0F, false);
			armorHead.setTextureOffset(32, 43).addBox(-0.8F, -6.8F, -5.05F, 1.6F, 1.6F, 0.6F, 0.0F, false);
			armorHead.setTextureOffset(38, 43).addBox(-4.3F, -8.0F, -4.9F, 2.8F, 1.7F, 0.5F, 0.0F, false);
			armorHead.setTextureOffset(46, 43).addBox(1.5F, -8.0F, -4.9F, 2.8F, 1.7F, 0.5F, 0.0F, false);
			antenneD = new ModelRenderer(this);
			antenneD.setRotationPoint(-1.4F, -8.6F, -3.2F);
			armorHead.addChild(antenneD);
			setRotationAngle(antenneD, 0.32F, 0.0F, -0.38F);
			antenneD.setTextureOffset(100, 25).addBox(-0.3F, -6.0F, -0.3F, 0.6F, 6.0F, 0.6F, 0.0F, false);
			antenneD.setTextureOffset(54, 43).addBox(-0.6F, -7.2F, -0.6F, 1.2F, 1.2F, 1.2F, 0.0F, false);
			antenneG = new ModelRenderer(this);
			antenneG.setRotationPoint(1.4F, -8.6F, -3.2F);
			armorHead.addChild(antenneG);
			setRotationAngle(antenneG, 0.32F, 0.0F, 0.38F);
			antenneG.setTextureOffset(100, 25).addBox(-0.3F, -6.0F, -0.3F, 0.6F, 6.0F, 0.6F, 0.0F, true);
			antenneG.setTextureOffset(54, 43).addBox(-0.6F, -7.2F, -0.6F, 1.2F, 1.2F, 1.2F, 0.0F, true);
			tempeD = new ModelRenderer(this);
			tempeD.setRotationPoint(-4.6F, -6.0F, -0.5F);
			armorHead.addChild(tempeD);
			setRotationAngle(tempeD, -0.45F, -0.25F, 0.0F);
			tempeD.setTextureOffset(116, 0).addBox(0.0F, -5.0F, 0.0F, 0.0F, 5.0F, 4.5F, 0.0F, false);
			tempeG = new ModelRenderer(this);
			tempeG.setRotationPoint(4.6F, -6.0F, -0.5F);
			armorHead.addChild(tempeG);
			setRotationAngle(tempeG, -0.45F, 0.25F, 0.0F);
			tempeG.setTextureOffset(116, 0).addBox(0.0F, -5.0F, 0.0F, 0.0F, 5.0F, 4.5F, 0.0F, true);
			armorBody = new ModelRenderer(this);
			armorBody.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorBody.setTextureOffset(37, 0).addBox(-4.6F, -0.4F, -2.7F, 9.2F, 7.6F, 5.4F, 0.0F, false);
			armorBody.setTextureOffset(0, 35).addBox(-4.3F, 7.2F, -2.5F, 8.6F, 1.3F, 5.0F, 0.0F, false);
			armorBody.setTextureOffset(80, 35).addBox(-4.0F, 8.5F, -2.4F, 8.0F, 1.2F, 4.8F, 0.0F, false);
			armorBody.setTextureOffset(107, 35).addBox(-2.6F, 0.8F, 2.6F, 5.2F, 5.0F, 0.8F, 0.0F, false);
			aileHautD = new ModelRenderer(this);
			aileHautD.setRotationPoint(-1.0F, 2.4F, 3.3F);
			armorBody.addChild(aileHautD);
			setRotationAngle(aileHautD, 0.0F, 0.42F, 0.08F);
			aileHautD.setTextureOffset(68, 0).addBox(-13.0F, -9.0F, 0.0F, 13.0F, 12.0F, 0.0F, 0.0F, false);
			aileHautG = new ModelRenderer(this);
			aileHautG.setRotationPoint(1.0F, 2.4F, 3.3F);
			armorBody.addChild(aileHautG);
			setRotationAngle(aileHautG, 0.0F, -0.42F, -0.08F);
			aileHautG.setTextureOffset(68, 0).addBox(0.0F, -9.0F, 0.0F, 13.0F, 12.0F, 0.0F, 0.0F, true);
			aileBasD = new ModelRenderer(this);
			aileBasD.setRotationPoint(-1.0F, 4.9F, 3.2F);
			armorBody.addChild(aileBasD);
			setRotationAngle(aileBasD, 0.0F, 0.36F, -0.12F);
			aileBasD.setTextureOffset(83, 14).addBox(-9.0F, -1.0F, 0.0F, 9.0F, 9.0F, 0.0F, 0.0F, false);
			aileBasG = new ModelRenderer(this);
			aileBasG.setRotationPoint(1.0F, 4.9F, 3.2F);
			armorBody.addChild(aileBasG);
			setRotationAngle(aileBasG, 0.0F, -0.36F, 0.12F);
			aileBasG.setTextureOffset(83, 14).addBox(0.0F, -1.0F, 0.0F, 9.0F, 9.0F, 0.0F, 0.0F, true);
			armorRightArm = new ModelRenderer(this);
			armorRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
			armorRightArm.setTextureOffset(102, 14).addBox(-4.0F, -2.9F, -2.9F, 5.0F, 3.2F, 5.8F, 0.0F, false);
			armorRightArm.setTextureOffset(0, 14).addBox(-4.6F, -2.0F, -2.5F, 1.0F, 4.2F, 5.0F, 0.0F, false);
			armorRightArm.setTextureOffset(0, 25).addBox(-3.5F, 5.6F, -2.5F, 4.9F, 3.8F, 5.0F, 0.0F, false);
			armorRightArm.setTextureOffset(47, 25).addBox(-3.7F, 6.6F, -2.7F, 0.4F, 1.8F, 5.4F, 0.0F, false);
			armorLeftArm = new ModelRenderer(this);
			armorLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
			armorLeftArm.setTextureOffset(102, 14).addBox(-1.0F, -2.9F, -2.9F, 5.0F, 3.2F, 5.8F, 0.0F, true);
			armorLeftArm.setTextureOffset(0, 14).addBox(3.6F, -2.0F, -2.5F, 1.0F, 4.2F, 5.0F, 0.0F, true);
			armorLeftArm.setTextureOffset(0, 25).addBox(-1.4F, 5.6F, -2.5F, 4.9F, 3.8F, 5.0F, 0.0F, true);
			armorLeftArm.setTextureOffset(47, 25).addBox(3.3F, 6.6F, -2.7F, 0.4F, 1.8F, 5.4F, 0.0F, true);
			armorBelt = new ModelRenderer(this);
			armorBelt.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorBelt.setTextureOffset(60, 25).addBox(-4.7F, 9.6F, -2.8F, 9.4F, 1.8F, 5.6F, 0.0F, false);
			armorBelt.setTextureOffset(60, 43).addBox(-1.1F, 9.3F, -3.35F, 2.2F, 2.4F, 0.6F, 0.0F, false);
			armorBelt.setTextureOffset(67, 43).addBox(-4.3F, 11.4F, -2.95F, 3.4F, 2.4F, 0.5F, 0.0F, false);
			armorBelt.setTextureOffset(76, 43).addBox(0.9F, 11.4F, -2.95F, 3.4F, 2.4F, 0.5F, 0.0F, false);
			armorRightLeg = new ModelRenderer(this);
			armorRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			armorRightLeg.setTextureOffset(95, 0).addBox(-2.45F, -0.2F, -2.45F, 4.9F, 5.6F, 4.9F, 0.0F, false);
			armorRightLeg.setTextureOffset(0, 43).addBox(-1.6F, 4.5F, -2.95F, 3.2F, 2.4F, 0.7F, 0.0F, false);
			armorRightLeg.setTextureOffset(29, 35).addBox(-2.35F, 6.2F, -2.35F, 4.7F, 2.2F, 4.7F, 0.0F, false);
			hancheD = new ModelRenderer(this);
			hancheD.setRotationPoint(-2.45F, 0.6F, -1.4F);
			armorRightLeg.addChild(hancheD);
			setRotationAngle(hancheD, 0.0F, 0.0F, 0.12F);
			hancheD.setTextureOffset(91, 25).addBox(0.0F, 0.0F, 0.0F, 0.0F, 4.2F, 3.8F, 0.0F, false);
			armorLeftLeg = new ModelRenderer(this);
			armorLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			armorLeftLeg.setTextureOffset(95, 0).addBox(-2.45F, -0.2F, -2.45F, 4.9F, 5.6F, 4.9F, 0.0F, true);
			armorLeftLeg.setTextureOffset(0, 43).addBox(-1.6F, 4.5F, -2.95F, 3.2F, 2.4F, 0.7F, 0.0F, true);
			armorLeftLeg.setTextureOffset(29, 35).addBox(-2.35F, 6.2F, -2.35F, 4.7F, 2.2F, 4.7F, 0.0F, true);
			hancheG = new ModelRenderer(this);
			hancheG.setRotationPoint(2.45F, 0.6F, -1.4F);
			armorLeftLeg.addChild(hancheG);
			setRotationAngle(hancheG, 0.0F, 0.0F, -0.12F);
			hancheG.setTextureOffset(91, 25).addBox(0.0F, 0.0F, 0.0F, 0.0F, 4.2F, 3.8F, 0.0F, true);
			armorRightBoot = new ModelRenderer(this);
			armorRightBoot.setRotationPoint(-1.9F, 12.0F, 0.0F);
			armorRightBoot.setTextureOffset(13, 14).addBox(-2.55F, 8.0F, -2.55F, 5.1F, 4.1F, 5.1F, 0.0F, false);
			armorRightBoot.setTextureOffset(49, 35).addBox(-2.75F, 7.6F, -2.75F, 5.5F, 1.0F, 5.5F, 0.0F, false);
			armorRightBoot.setTextureOffset(85, 43).addBox(-2.3F, 10.2F, -3.45F, 4.6F, 1.9F, 0.9F, 0.0F, false);
			chevilleD = new ModelRenderer(this);
			chevilleD.setRotationPoint(-2.75F, 8.8F, 0.6F);
			armorRightBoot.addChild(chevilleD);
			setRotationAngle(chevilleD, 0.55F, -0.35F, 0.0F);
			chevilleD.setTextureOffset(72, 35).addBox(0.0F, -3.6F, 0.0F, 0.0F, 3.6F, 3.4F, 0.0F, false);
			armorLeftBoot = new ModelRenderer(this);
			armorLeftBoot.setRotationPoint(1.9F, 12.0F, 0.0F);
			armorLeftBoot.setTextureOffset(13, 14).addBox(-2.55F, 8.0F, -2.55F, 5.1F, 4.1F, 5.1F, 0.0F, true);
			armorLeftBoot.setTextureOffset(49, 35).addBox(-2.75F, 7.6F, -2.75F, 5.5F, 1.0F, 5.5F, 0.0F, true);
			armorLeftBoot.setTextureOffset(85, 43).addBox(-2.3F, 10.2F, -3.45F, 4.6F, 1.9F, 0.9F, 0.0F, true);
			chevilleG = new ModelRenderer(this);
			chevilleG.setRotationPoint(2.75F, 8.8F, 0.6F);
			armorLeftBoot.addChild(chevilleG);
			setRotationAngle(chevilleG, 0.55F, 0.35F, 0.0F);
			chevilleG.setTextureOffset(72, 35).addBox(0.0F, -3.6F, 0.0F, 0.0F, 3.6F, 3.4F, 0.0F, true);
			vide = new ModelRenderer(this);
		}

		/** Les ailes respirent doucement au repos et battent vite en vol. */
		void animer(LivingEntity entity) {
			float t = (System.currentTimeMillis() % 1000000L) / 1000.0F + entity.getEntityId() * 0.37F;
			boolean vole = entity instanceof PlayerEntity && ((PlayerEntity) entity).abilities.isFlying;
			boolean enLAir = !entity.isOnGround();
			float amplitude = vole ? 0.55F : (enLAir ? 0.32F : 0.07F);
			float vitesse = vole ? 11.0F : (enLAir ? 7.0F : 1.8F);
			float a = MathHelper.sin(t * vitesse) * amplitude;
			float b = MathHelper.sin(t * vitesse - 0.5F) * amplitude * 0.85F;
			aileHautD.rotateAngleY = 0.42F + a;
			aileHautG.rotateAngleY = -0.42F - a;
			aileBasD.rotateAngleY = 0.36F + b;
			aileBasG.rotateAngleY = -0.36F - b;
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green,
				float blue, float alpha) {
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
