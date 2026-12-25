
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.entity.model.BipedModel;

import net.mcreator.lemopemod.itemgroup.MajbiomeItemGroup;
import net.mcreator.lemopemod.itemgroup.EquipementItemGroup;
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
				return new int[]{13, 15, 16, 11}[slot.getIndex()] * 200;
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
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.HEAD, new Item.Properties().group(EquipementItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				ModeleArmureOricron m = ModeleArmureOricron.get();
				m.animer(living);
				armorModel.bipedHead = m.armorHead;
				armorModel.bipedHeadwear = m.vide;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_oricron.png";
			}
		}.setRegistryName("armure_oricron_helmet"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.CHEST, new Item.Properties().group(EquipementItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				ModeleArmureOricron m = ModeleArmureOricron.get();
				armorModel.bipedBody = m.armorBody;
				armorModel.bipedLeftArm = m.armorLeftArm;
				armorModel.bipedRightArm = m.armorRightArm;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_oricron.png";
			}
		}.setRegistryName("armure_oricron_chestplate"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.LEGS, new Item.Properties().group(EquipementItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				ModeleArmureOricron m = ModeleArmureOricron.get();
				armorModel.bipedBody = m.armorBelt;
				armorModel.bipedLeftLeg = m.armorLeftLeg;
				armorModel.bipedRightLeg = m.armorRightLeg;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_oricron.png";
			}
		}.setRegistryName("armure_oricron_leggings"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.FEET, new Item.Properties().group(EquipementItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				ModeleArmureOricron m = ModeleArmureOricron.get();
				armorModel.bipedLeftLeg = m.armorLeftBoot;
				armorModel.bipedRightLeg = m.armorRightBoot;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_oricron.png";
			}
		}.setRegistryName("armure_oricron_boots"));
	}


	/**
	 * Modele de l'armure d'oricron 1 (genere par outils/oricron_armures/fabriquer.py : ne pas retoucher a la main).
	 */
	public static class ModeleArmureOricron extends EntityModel<Entity> {
		private static ModeleArmureOricron unique;
		private final ModelRenderer armorHead;
		private final ModelRenderer joueD;
		private final ModelRenderer joueG;
		private final ModelRenderer ornementD;
		private final ModelRenderer ornementG;
		private final ModelRenderer tenonD;
		private final ModelRenderer tenonG;
		private final ModelRenderer moyeuD;
		private final ModelRenderer moyeuG;
		private final ModelRenderer sourcil0D;
		private final ModelRenderer sourcil0G;
		private final ModelRenderer sourcil1D;
		private final ModelRenderer sourcil1G;
		private final ModelRenderer sourcil2D;
		private final ModelRenderer sourcil2G;
		private final ModelRenderer plume0M;
		private final ModelRenderer plume1M;
		private final ModelRenderer plume2M;
		private final ModelRenderer plume3M;
		private final ModelRenderer plume4M;
		private final ModelRenderer plume0D;
		private final ModelRenderer plume1D;
		private final ModelRenderer plume2D;
		private final ModelRenderer plume3D;
		private final ModelRenderer plume4D;
		private final ModelRenderer plumeNoire0D;
		private final ModelRenderer plumeNoire1D;
		private final ModelRenderer plumeNoire2D;
		private final ModelRenderer plumeNoire3D;
		private final ModelRenderer plume0G;
		private final ModelRenderer plume1G;
		private final ModelRenderer plume2G;
		private final ModelRenderer plume3G;
		private final ModelRenderer plume4G;
		private final ModelRenderer plumeNoire0G;
		private final ModelRenderer plumeNoire1G;
		private final ModelRenderer plumeNoire2G;
		private final ModelRenderer plumeNoire3G;
		private final ModelRenderer armorBody;
		private final ModelRenderer pecD;
		private final ModelRenderer pecG;
		private final ModelRenderer colD;
		private final ModelRenderer colG;
		private final ModelRenderer dosM;
		private final ModelRenderer croixM;
		private final ModelRenderer joyauM;
		private final ModelRenderer armorRightArm;
		private final ModelRenderer coude0D;
		private final ModelRenderer coude1D;
		private final ModelRenderer coude2D;
		private final ModelRenderer epauleD;
		private final ModelRenderer nervure0D;
		private final ModelRenderer nervure1D;
		private final ModelRenderer nervure2D;
		private final ModelRenderer nervure3D;
		private final ModelRenderer epaule2D;
		private final ModelRenderer epaule3D;
		private final ModelRenderer armorLeftArm;
		private final ModelRenderer coude0G;
		private final ModelRenderer coude1G;
		private final ModelRenderer coude2G;
		private final ModelRenderer epauleG;
		private final ModelRenderer nervure0G;
		private final ModelRenderer nervure1G;
		private final ModelRenderer nervure2G;
		private final ModelRenderer nervure3G;
		private final ModelRenderer epaule2G;
		private final ModelRenderer epaule3G;
		private final ModelRenderer armorBelt;
		private final ModelRenderer boucleD;
		private final ModelRenderer boucleG;
		private final ModelRenderer tabardM;
		private final ModelRenderer tabarddosM;
		private final ModelRenderer armorRightLeg;
		private final ModelRenderer tassHautD;
		private final ModelRenderer tassBasD;
		private final ModelRenderer cuisseD;
		private final ModelRenderer armorLeftLeg;
		private final ModelRenderer tassHautG;
		private final ModelRenderer tassBasG;
		private final ModelRenderer cuisseG;
		private final ModelRenderer armorRightBoot;
		private final ModelRenderer genouD;
		private final ModelRenderer rayon0D;
		private final ModelRenderer rayon1D;
		private final ModelRenderer rayon2D;
		private final ModelRenderer rayon3D;
		private final ModelRenderer eperonD;
		private final ModelRenderer armorLeftBoot;
		private final ModelRenderer genouG;
		private final ModelRenderer rayon0G;
		private final ModelRenderer rayon1G;
		private final ModelRenderer rayon2G;
		private final ModelRenderer rayon3G;
		private final ModelRenderer eperonG;
		final ModelRenderer vide;

		/** Un seul modele partage : l'armure est dessinee juste apres avoir ete posee. */
		static ModeleArmureOricron get() {
			if (unique == null)
				unique = new ModeleArmureOricron();
			return unique;
		}

		public ModeleArmureOricron() {
			textureWidth = 256;
			textureHeight = 128;
			armorHead = new ModelRenderer(this);
			armorHead.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorHead.setTextureOffset(0, 0).addBox(-4.5F, -8.6F, -4.5F, 9.0F, 3.2F, 9.0F, 0.0F, false);
			armorHead.setTextureOffset(190, 0).addBox(-4.5F, -5.4F, 0.0F, 9.0F, 5.2F, 4.5F, 0.0F, false);
			armorHead.setTextureOffset(50, 33).addBox(-4.3F, -5.5F, -4.3F, 8.6F, 5.3F, 0.4F, 0.0F, false);
			armorHead.setTextureOffset(21, 14).addBox(-3.6F, -10.0F, -3.4F, 7.2F, 1.5F, 7.2F, 0.0F, false);
			armorHead.setTextureOffset(0, 25).addBox(-2.5F, -11.2F, -2.3F, 5.0F, 1.3F, 5.0F, 0.0F, false);
			armorHead.setTextureOffset(119, 0).addBox(-4.8F, -6.3F, -4.9F, 9.6F, 0.9F, 9.7F, 0.0F, false);
			armorHead.setTextureOffset(243, 33).addBox(-0.5F, -11.4F, -3.4F, 1.0F, 2.0F, 1.4F, 0.0F, false);
			armorHead.setTextureOffset(21, 25).addBox(-0.5F, -8.7F, -4.95F, 1.0F, 5.6F, 0.8F, 0.0F, false);
			armorHead.setTextureOffset(86, 41).addBox(-1.3F, -8.3F, -5.0F, 2.6F, 1.7F, 0.7F, 0.0F, false);
			armorHead.setTextureOffset(0, 50).addBox(-0.8F, -8.0F, -5.3F, 1.6F, 1.1F, 0.6F, 0.0F, false);
			armorHead.setTextureOffset(69, 33).addBox(-1.0F, -14.2F, -1.0F, 2.0F, 3.1F, 2.0F, 0.0F, false);
			armorHead.setTextureOffset(0, 41).addBox(-1.4F, -13.0F, -1.4F, 2.8F, 0.7F, 2.8F, 0.0F, false);
			armorHead.setTextureOffset(13, 41).addBox(-1.4F, -14.8F, -1.4F, 2.8F, 0.8F, 2.8F, 0.0F, false);
			joueD = new ModelRenderer(this);
			joueD.setRotationPoint(-4.6F, -5.4F, -4.7F);
			armorHead.addChild(joueD);
			setRotationAngle(joueD, 0.0F, 0.0F, -0.07F);
			joueD.setTextureOffset(167, 33).addBox(-0.2F, 0.0F, 0.0F, 2.7F, 3.6F, 0.9F, 0.0F, false);
			joueD.setTextureOffset(26, 41).addBox(0.1F, 3.4F, 0.05F, 1.7F, 2.6F, 0.8F, 0.0F, false);
			joueD.setTextureOffset(218, 0).addBox(-0.2F, 0.0F, 0.9F, 0.8F, 5.6F, 4.2F, 0.0F, false);
			joueG = new ModelRenderer(this);
			joueG.setRotationPoint(4.6F, -5.4F, -4.7F);
			armorHead.addChild(joueG);
			setRotationAngle(joueG, 0.0F, 0.0F, 0.07F);
			joueG.setTextureOffset(167, 33).addBox(-2.5F, 0.0F, 0.0F, 2.7F, 3.6F, 0.9F, 0.0F, true);
			joueG.setTextureOffset(26, 41).addBox(-1.8F, 3.4F, 0.05F, 1.7F, 2.6F, 0.8F, 0.0F, true);
			joueG.setTextureOffset(218, 0).addBox(-0.6F, 0.0F, 0.9F, 0.8F, 5.6F, 4.2F, 0.0F, true);
			ornementD = new ModelRenderer(this);
			ornementD.setRotationPoint(-6.6F, -5.0F, 0.2F);
			armorHead.addChild(ornementD);
			setRotationAngle(ornementD, 0.0F, 0.1F, 0.0F);
			ornementD.setTextureOffset(94, 41).addBox(-10.8F, -17.4F, -0.8F, 7.36F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(113, 41).addBox(-10.8F, -16.48F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(6, 50).addBox(-9.88F, -16.48F, -0.5F, 6.44F, 0.92F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(120, 41).addBox(-3.44F, -16.48F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(130, 41).addBox(-9.88F, -15.56F, -0.8F, 1.84F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(22, 50).addBox(-8.04F, -15.56F, -0.5F, 7.36F, 0.92F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(138, 41).addBox(-0.68F, -15.56F, -0.8F, 1.84F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(146, 41).addBox(-8.04F, -14.64F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(40, 50).addBox(-5.28F, -14.64F, -0.5F, 5.52F, 0.92F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(176, 33).addBox(0.24F, -14.64F, -0.8F, 0.92F, 2.76F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(156, 41).addBox(-5.28F, -13.72F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(55, 50).addBox(-4.36F, -13.72F, -0.5F, 4.6F, 0.92F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(163, 41).addBox(-4.36F, -12.8F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(68, 50).addBox(-3.44F, -12.8F, -0.5F, 3.68F, 0.92F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(170, 41).addBox(-3.44F, -11.88F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(79, 50).addBox(-2.52F, -11.88F, -0.5F, 1.84F, 0.92F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(177, 41).addBox(-0.68F, -11.88F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(184, 41).addBox(-9.88F, -10.96F, -0.8F, 6.44F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(37, 0).addBox(-3.44F, -10.96F, -0.5F, 1.84F, 11.96F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(73, 0).addBox(-1.6F, -10.96F, -0.8F, 0.92F, 10.12F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(202, 41).addBox(-9.88F, -10.04F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(86, 50).addBox(-8.96F, -10.04F, -0.5F, 5.52F, 0.92F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(209, 41).addBox(-8.96F, -9.12F, -0.8F, 4.6F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(101, 50).addBox(-4.36F, -9.12F, -0.5F, 0.92F, 0.92F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(32, 41).addBox(-4.36F, -8.2F, -0.8F, 0.92F, 1.84F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(223, 41).addBox(-8.04F, -6.36F, -0.8F, 3.68F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(39, 41).addBox(-4.36F, -6.36F, -0.5F, 0.92F, 2.76F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(235, 41).addBox(-8.04F, -5.44F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(106, 50).addBox(-7.12F, -5.44F, -0.5F, 2.76F, 0.92F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(242, 41).addBox(-7.12F, -4.52F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(44, 41).addBox(-4.36F, -3.6F, -0.8F, 0.92F, 1.84F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(0, 46).addBox(-7.12F, -1.76F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(10, 46).addBox(-4.36F, -1.76F, -0.5F, 0.92F, 1.84F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(15, 46).addBox(-7.12F, -0.84F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(115, 50).addBox(-6.2F, -0.84F, -0.5F, 1.84F, 0.92F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(183, 33).addBox(-1.6F, -0.84F, -0.5F, 0.92F, 3.68F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(22, 46).addBox(-0.68F, -0.84F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(29, 46).addBox(-6.2F, 0.08F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(51, 41).addBox(-0.68F, 0.08F, -0.5F, 0.92F, 2.76F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(188, 33).addBox(0.24F, 0.08F, -0.8F, 0.92F, 2.76F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(39, 46).addBox(-3.44F, 1.0F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(56, 41).addBox(-2.52F, 1.0F, -0.5F, 0.92F, 2.76F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(46, 46).addBox(-6.2F, 1.92F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(56, 46).addBox(-3.44F, 1.92F, -0.5F, 0.92F, 1.84F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(61, 46).addBox(-8.96F, 2.84F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(122, 50).addBox(-6.2F, 2.84F, -0.5F, 2.76F, 0.92F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(71, 46).addBox(-1.6F, 2.84F, -0.8F, 1.84F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(61, 41).addBox(-9.88F, 3.76F, -0.8F, 0.92F, 1.84F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(131, 50).addBox(-8.96F, 3.76F, -0.5F, 4.6F, 0.92F, 1.0F, 0.0F, false);
			ornementD.setTextureOffset(79, 46).addBox(-4.36F, 3.76F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, false);
			ornementD.setTextureOffset(89, 46).addBox(-8.96F, 4.68F, -0.8F, 4.6F, 0.92F, 1.6F, 0.0F, false);
			ornementG = new ModelRenderer(this);
			ornementG.setRotationPoint(6.6F, -5.0F, 0.2F);
			armorHead.addChild(ornementG);
			setRotationAngle(ornementG, 0.0F, -0.1F, -0.0F);
			ornementG.setTextureOffset(94, 41).addBox(3.44F, -17.4F, -0.8F, 7.36F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(113, 41).addBox(9.88F, -16.48F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(6, 50).addBox(3.44F, -16.48F, -0.5F, 6.44F, 0.92F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(120, 41).addBox(0.68F, -16.48F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(130, 41).addBox(8.04F, -15.56F, -0.8F, 1.84F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(22, 50).addBox(0.68F, -15.56F, -0.5F, 7.36F, 0.92F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(138, 41).addBox(-1.16F, -15.56F, -0.8F, 1.84F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(146, 41).addBox(5.28F, -14.64F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(40, 50).addBox(-0.24F, -14.64F, -0.5F, 5.52F, 0.92F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(176, 33).addBox(-1.16F, -14.64F, -0.8F, 0.92F, 2.76F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(156, 41).addBox(4.36F, -13.72F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(55, 50).addBox(-0.24F, -13.72F, -0.5F, 4.6F, 0.92F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(163, 41).addBox(3.44F, -12.8F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(68, 50).addBox(-0.24F, -12.8F, -0.5F, 3.68F, 0.92F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(170, 41).addBox(2.52F, -11.88F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(79, 50).addBox(0.68F, -11.88F, -0.5F, 1.84F, 0.92F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(177, 41).addBox(-0.24F, -11.88F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(184, 41).addBox(3.44F, -10.96F, -0.8F, 6.44F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(37, 0).addBox(1.6F, -10.96F, -0.5F, 1.84F, 11.96F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(73, 0).addBox(0.68F, -10.96F, -0.8F, 0.92F, 10.12F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(202, 41).addBox(8.96F, -10.04F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(86, 50).addBox(3.44F, -10.04F, -0.5F, 5.52F, 0.92F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(209, 41).addBox(4.36F, -9.12F, -0.8F, 4.6F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(101, 50).addBox(3.44F, -9.12F, -0.5F, 0.92F, 0.92F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(32, 41).addBox(3.44F, -8.2F, -0.8F, 0.92F, 1.84F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(223, 41).addBox(4.36F, -6.36F, -0.8F, 3.68F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(39, 41).addBox(3.44F, -6.36F, -0.5F, 0.92F, 2.76F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(235, 41).addBox(7.12F, -5.44F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(106, 50).addBox(4.36F, -5.44F, -0.5F, 2.76F, 0.92F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(242, 41).addBox(4.36F, -4.52F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(44, 41).addBox(3.44F, -3.6F, -0.8F, 0.92F, 1.84F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(0, 46).addBox(4.36F, -1.76F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(10, 46).addBox(3.44F, -1.76F, -0.5F, 0.92F, 1.84F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(15, 46).addBox(6.2F, -0.84F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(115, 50).addBox(4.36F, -0.84F, -0.5F, 1.84F, 0.92F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(183, 33).addBox(0.68F, -0.84F, -0.5F, 0.92F, 3.68F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(22, 46).addBox(-0.24F, -0.84F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(29, 46).addBox(3.44F, 0.08F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(51, 41).addBox(-0.24F, 0.08F, -0.5F, 0.92F, 2.76F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(188, 33).addBox(-1.16F, 0.08F, -0.8F, 0.92F, 2.76F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(39, 46).addBox(2.52F, 1.0F, -0.8F, 0.92F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(56, 41).addBox(1.6F, 1.0F, -0.5F, 0.92F, 2.76F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(46, 46).addBox(3.44F, 1.92F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(56, 46).addBox(2.52F, 1.92F, -0.5F, 0.92F, 1.84F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(61, 46).addBox(6.2F, 2.84F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(122, 50).addBox(3.44F, 2.84F, -0.5F, 2.76F, 0.92F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(71, 46).addBox(-0.24F, 2.84F, -0.8F, 1.84F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(61, 41).addBox(8.96F, 3.76F, -0.8F, 0.92F, 1.84F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(131, 50).addBox(4.36F, 3.76F, -0.5F, 4.6F, 0.92F, 1.0F, 0.0F, true);
			ornementG.setTextureOffset(79, 46).addBox(1.6F, 3.76F, -0.8F, 2.76F, 0.92F, 1.6F, 0.0F, true);
			ornementG.setTextureOffset(89, 46).addBox(4.36F, 4.68F, -0.8F, 4.6F, 0.92F, 1.6F, 0.0F, true);
			tenonD = new ModelRenderer(this);
			tenonD.setRotationPoint(-4.6F, -5.6F, 0.2F);
			armorHead.addChild(tenonD);
			tenonD.setTextureOffset(103, 46).addBox(-3.2F, -0.6F, -0.7F, 3.2F, 1.2F, 1.4F, 0.0F, false);
			tenonD.setTextureOffset(114, 46).addBox(-3.2F, 2.0F, -0.6F, 3.2F, 0.9F, 1.2F, 0.0F, false);
			tenonG = new ModelRenderer(this);
			tenonG.setRotationPoint(4.6F, -5.6F, 0.2F);
			armorHead.addChild(tenonG);
			tenonG.setTextureOffset(103, 46).addBox(-0.0F, -0.6F, -0.7F, 3.2F, 1.2F, 1.4F, 0.0F, true);
			tenonG.setTextureOffset(114, 46).addBox(-0.0F, 2.0F, -0.6F, 3.2F, 0.9F, 1.2F, 0.0F, true);
			moyeuD = new ModelRenderer(this);
			moyeuD.setRotationPoint(-4.6F, -4.6F, 0.4F);
			armorHead.addChild(moyeuD);
			moyeuD.setTextureOffset(26, 25).addBox(-1.5F, -1.6F, -1.6F, 1.6F, 3.2F, 3.2F, 0.0F, false);
			moyeuD.setTextureOffset(68, 41).addBox(-1.9F, -0.8F, -0.8F, 0.6F, 1.6F, 1.6F, 0.0F, false);
			moyeuG = new ModelRenderer(this);
			moyeuG.setRotationPoint(4.6F, -4.6F, 0.4F);
			armorHead.addChild(moyeuG);
			moyeuG.setTextureOffset(26, 25).addBox(-0.1F, -1.6F, -1.6F, 1.6F, 3.2F, 3.2F, 0.0F, true);
			moyeuG.setTextureOffset(68, 41).addBox(1.3F, -0.8F, -0.8F, 0.6F, 1.6F, 1.6F, 0.0F, true);
			sourcil0D = new ModelRenderer(this);
			sourcil0D.setRotationPoint(-1.0F, -8.5F, -4.75F);
			armorHead.addChild(sourcil0D);
			setRotationAngle(sourcil0D, 0.0F, 0.0F, -0.32F);
			sourcil0D.setTextureOffset(124, 46).addBox(-0.2F, -1.9F, -0.2F, 0.42F, 2.2F, 0.5F, 0.0F, false);
			sourcil0G = new ModelRenderer(this);
			sourcil0G.setRotationPoint(1.0F, -8.5F, -4.75F);
			armorHead.addChild(sourcil0G);
			setRotationAngle(sourcil0G, 0.0F, 0.0F, 0.32F);
			sourcil0G.setTextureOffset(124, 46).addBox(-0.22F, -1.9F, -0.2F, 0.42F, 2.2F, 0.5F, 0.0F, true);
			sourcil1D = new ModelRenderer(this);
			sourcil1D.setRotationPoint(-2.0F, -8.25F, -4.75F);
			armorHead.addChild(sourcil1D);
			setRotationAngle(sourcil1D, 0.0F, 0.0F, -0.52F);
			sourcil1D.setTextureOffset(127, 46).addBox(-0.2F, -1.6F, -0.2F, 0.42F, 1.9F, 0.5F, 0.0F, false);
			sourcil1G = new ModelRenderer(this);
			sourcil1G.setRotationPoint(2.0F, -8.25F, -4.75F);
			armorHead.addChild(sourcil1G);
			setRotationAngle(sourcil1G, 0.0F, 0.0F, 0.52F);
			sourcil1G.setTextureOffset(127, 46).addBox(-0.22F, -1.6F, -0.2F, 0.42F, 1.9F, 0.5F, 0.0F, true);
			sourcil2D = new ModelRenderer(this);
			sourcil2D.setRotationPoint(-3.0F, -8.0F, -4.75F);
			armorHead.addChild(sourcil2D);
			setRotationAngle(sourcil2D, 0.0F, 0.0F, -0.72F);
			sourcil2D.setTextureOffset(130, 46).addBox(-0.2F, -1.3F, -0.2F, 0.42F, 1.6F, 0.5F, 0.0F, false);
			sourcil2G = new ModelRenderer(this);
			sourcil2G.setRotationPoint(3.0F, -8.0F, -4.75F);
			armorHead.addChild(sourcil2G);
			setRotationAngle(sourcil2G, 0.0F, 0.0F, 0.72F);
			sourcil2G.setTextureOffset(130, 46).addBox(-0.22F, -1.3F, -0.2F, 0.42F, 1.6F, 0.5F, 0.0F, true);
			plume0M = new ModelRenderer(this);
			plume0M.setRotationPoint(0.0F, -14.6F, 0.0F);
			armorHead.addChild(plume0M);
			setRotationAngle(plume0M, 1.05F, 0.0F, 0.0F);
			plume0M.setTextureOffset(37, 25).addBox(-1.2F, -1.1F, 0.0F, 2.4F, 2.2F, 4.0F, 0.0F, false);
			plume1M = new ModelRenderer(this);
			plume1M.setRotationPoint(0.0F, 0.0F, 3.65F);
			plume0M.addChild(plume1M);
			setRotationAngle(plume1M, -0.62F, 0.0F, 0.0F);
			plume1M.setTextureOffset(51, 25).addBox(-1.6F, -1.2F, 0.0F, 3.2F, 2.4F, 4.4F, 0.0F, false);
			plume2M = new ModelRenderer(this);
			plume2M.setRotationPoint(0.0F, 0.0F, 4.05F);
			plume1M.addChild(plume2M);
			setRotationAngle(plume2M, -0.72F, 0.0F, 0.0F);
			plume2M.setTextureOffset(146, 14).addBox(-1.5F, -1.1F, 0.0F, 3.0F, 2.2F, 5.0F, 0.0F, false);
			plume3M = new ModelRenderer(this);
			plume3M.setRotationPoint(0.0F, 0.0F, 4.65F);
			plume2M.addChild(plume3M);
			setRotationAngle(plume3M, -0.55F, 0.0F, 0.0F);
			plume3M.setTextureOffset(68, 25).addBox(-1.2F, -0.9F, 0.0F, 2.4F, 1.8F, 5.2F, 0.0F, false);
			plume4M = new ModelRenderer(this);
			plume4M.setRotationPoint(0.0F, 0.0F, 4.85F);
			plume3M.addChild(plume4M);
			setRotationAngle(plume4M, -0.25F, 0.0F, 0.0F);
			plume4M.setTextureOffset(78, 33).addBox(-0.7F, -0.6F, 0.0F, 1.4F, 1.2F, 4.4F, 0.0F, false);
			plume0D = new ModelRenderer(this);
			plume0D.setRotationPoint(-0.7F, -14.4F, 0.2F);
			armorHead.addChild(plume0D);
			setRotationAngle(plume0D, 0.95F, -0.16F, 0.12F);
			plume0D.setTextureOffset(91, 33).addBox(-1.0F, -1.1F, 0.0F, 2.0F, 2.2F, 3.8F, 0.0F, false);
			plume1D = new ModelRenderer(this);
			plume1D.setRotationPoint(0.0F, 0.0F, 3.45F);
			plume0D.addChild(plume1D);
			setRotationAngle(plume1D, -0.66F, 0.0F, 0.0F);
			plume1D.setTextureOffset(85, 25).addBox(-1.3F, -1.15F, 0.0F, 2.6F, 2.3F, 4.2F, 0.0F, false);
			plume2D = new ModelRenderer(this);
			plume2D.setRotationPoint(0.0F, 0.0F, 3.85F);
			plume1D.addChild(plume2D);
			setRotationAngle(plume2D, -0.74F, 0.0F, 0.0F);
			plume2D.setTextureOffset(100, 25).addBox(-1.25F, -1.0F, 0.0F, 2.5F, 2.0F, 4.8F, 0.0F, false);
			plume3D = new ModelRenderer(this);
			plume3D.setRotationPoint(0.0F, 0.0F, 4.45F);
			plume2D.addChild(plume3D);
			setRotationAngle(plume3D, -0.4F, 0.0F, 0.0F);
			plume3D.setTextureOffset(116, 25).addBox(-1.0F, -0.8F, 0.0F, 2.0F, 1.6F, 4.8F, 0.0F, false);
			plume4D = new ModelRenderer(this);
			plume4D.setRotationPoint(0.0F, 0.0F, 4.45F);
			plume3D.addChild(plume4D);
			plume4D.setTextureOffset(195, 33).addBox(-0.55F, -0.5F, 0.0F, 1.1F, 1.0F, 3.6F, 0.0F, false);
			plumeNoire0D = new ModelRenderer(this);
			plumeNoire0D.setRotationPoint(-0.5F, -13.9F, 0.3F);
			armorHead.addChild(plumeNoire0D);
			setRotationAngle(plumeNoire0D, 0.7F, -0.1F, 0.05F);
			plumeNoire0D.setTextureOffset(104, 33).addBox(-1.0F, -0.9F, 0.0F, 2.0F, 1.8F, 3.4F, 0.0F, false);
			plumeNoire1D = new ModelRenderer(this);
			plumeNoire1D.setRotationPoint(0.0F, 0.0F, 3.05F);
			plumeNoire0D.addChild(plumeNoire1D);
			setRotationAngle(plumeNoire1D, -0.62F, 0.0F, 0.0F);
			plumeNoire1D.setTextureOffset(116, 33).addBox(-1.2F, -0.9F, 0.0F, 2.4F, 1.8F, 3.8F, 0.0F, false);
			plumeNoire2D = new ModelRenderer(this);
			plumeNoire2D.setRotationPoint(0.0F, 0.0F, 3.45F);
			plumeNoire1D.addChild(plumeNoire2D);
			setRotationAngle(plumeNoire2D, -0.7F, 0.0F, 0.0F);
			plumeNoire2D.setTextureOffset(130, 33).addBox(-1.1F, -0.8F, 0.0F, 2.2F, 1.6F, 4.2F, 0.0F, false);
			plumeNoire3D = new ModelRenderer(this);
			plumeNoire3D.setRotationPoint(0.0F, 0.0F, 3.85F);
			plumeNoire2D.addChild(plumeNoire3D);
			setRotationAngle(plumeNoire3D, -0.28F, 0.0F, 0.0F);
			plumeNoire3D.setTextureOffset(206, 33).addBox(-0.7F, -0.55F, 0.0F, 1.4F, 1.1F, 3.8F, 0.0F, false);
			plume0G = new ModelRenderer(this);
			plume0G.setRotationPoint(0.7F, -14.4F, 0.2F);
			armorHead.addChild(plume0G);
			setRotationAngle(plume0G, 0.95F, 0.16F, -0.12F);
			plume0G.setTextureOffset(91, 33).addBox(-1.0F, -1.1F, 0.0F, 2.0F, 2.2F, 3.8F, 0.0F, true);
			plume1G = new ModelRenderer(this);
			plume1G.setRotationPoint(0.0F, 0.0F, 3.45F);
			plume0G.addChild(plume1G);
			setRotationAngle(plume1G, -0.66F, 0.0F, 0.0F);
			plume1G.setTextureOffset(85, 25).addBox(-1.3F, -1.15F, 0.0F, 2.6F, 2.3F, 4.2F, 0.0F, true);
			plume2G = new ModelRenderer(this);
			plume2G.setRotationPoint(0.0F, 0.0F, 3.85F);
			plume1G.addChild(plume2G);
			setRotationAngle(plume2G, -0.74F, 0.0F, 0.0F);
			plume2G.setTextureOffset(100, 25).addBox(-1.25F, -1.0F, 0.0F, 2.5F, 2.0F, 4.8F, 0.0F, true);
			plume3G = new ModelRenderer(this);
			plume3G.setRotationPoint(0.0F, 0.0F, 4.45F);
			plume2G.addChild(plume3G);
			setRotationAngle(plume3G, -0.4F, 0.0F, 0.0F);
			plume3G.setTextureOffset(116, 25).addBox(-1.0F, -0.8F, 0.0F, 2.0F, 1.6F, 4.8F, 0.0F, true);
			plume4G = new ModelRenderer(this);
			plume4G.setRotationPoint(0.0F, 0.0F, 4.45F);
			plume3G.addChild(plume4G);
			plume4G.setTextureOffset(195, 33).addBox(-0.55F, -0.5F, 0.0F, 1.1F, 1.0F, 3.6F, 0.0F, true);
			plumeNoire0G = new ModelRenderer(this);
			plumeNoire0G.setRotationPoint(0.5F, -13.9F, 0.3F);
			armorHead.addChild(plumeNoire0G);
			setRotationAngle(plumeNoire0G, 0.7F, 0.1F, -0.05F);
			plumeNoire0G.setTextureOffset(104, 33).addBox(-1.0F, -0.9F, 0.0F, 2.0F, 1.8F, 3.4F, 0.0F, true);
			plumeNoire1G = new ModelRenderer(this);
			plumeNoire1G.setRotationPoint(0.0F, 0.0F, 3.05F);
			plumeNoire0G.addChild(plumeNoire1G);
			setRotationAngle(plumeNoire1G, -0.62F, 0.0F, 0.0F);
			plumeNoire1G.setTextureOffset(116, 33).addBox(-1.2F, -0.9F, 0.0F, 2.4F, 1.8F, 3.8F, 0.0F, true);
			plumeNoire2G = new ModelRenderer(this);
			plumeNoire2G.setRotationPoint(0.0F, 0.0F, 3.45F);
			plumeNoire1G.addChild(plumeNoire2G);
			setRotationAngle(plumeNoire2G, -0.7F, 0.0F, 0.0F);
			plumeNoire2G.setTextureOffset(130, 33).addBox(-1.1F, -0.8F, 0.0F, 2.2F, 1.6F, 4.2F, 0.0F, true);
			plumeNoire3G = new ModelRenderer(this);
			plumeNoire3G.setRotationPoint(0.0F, 0.0F, 3.85F);
			plumeNoire2G.addChild(plumeNoire3G);
			setRotationAngle(plumeNoire3G, -0.28F, 0.0F, 0.0F);
			plumeNoire3G.setTextureOffset(206, 33).addBox(-0.7F, -0.55F, 0.0F, 1.4F, 1.1F, 3.8F, 0.0F, true);
			armorBody = new ModelRenderer(this);
			armorBody.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorBody.setTextureOffset(44, 0).addBox(-4.4F, -0.2F, -2.6F, 8.8F, 7.0F, 5.2F, 0.0F, false);
			armorBody.setTextureOffset(131, 25).addBox(-4.2F, 6.7F, -2.5F, 8.4F, 1.5F, 5.0F, 0.0F, false);
			armorBody.setTextureOffset(163, 14).addBox(-4.1F, 8.1F, -2.4F, 8.2F, 2.6F, 4.8F, 0.0F, false);
			pecD = new ModelRenderer(this);
			pecD.setRotationPoint(-0.3F, 0.7F, -2.6F);
			armorBody.addChild(pecD);
			setRotationAngle(pecD, 0.0F, 0.14F, 0.05F);
			pecD.setTextureOffset(159, 25).addBox(-4.0F, 0.0F, -0.5F, 4.0F, 5.2F, 0.9F, 0.0F, false);
			pecG = new ModelRenderer(this);
			pecG.setRotationPoint(0.3F, 0.7F, -2.6F);
			armorBody.addChild(pecG);
			setRotationAngle(pecG, 0.0F, -0.14F, -0.05F);
			pecG.setTextureOffset(159, 25).addBox(-0.0F, 0.0F, -0.5F, 4.0F, 5.2F, 0.9F, 0.0F, true);
			colD = new ModelRenderer(this);
			colD.setRotationPoint(-2.0F, -0.2F, 0.2F);
			armorBody.addChild(colD);
			setRotationAngle(colD, 0.0F, 0.0F, -0.42F);
			colD.setTextureOffset(51, 14).addBox(-3.9F, -1.0F, -3.7F, 3.9F, 0.9F, 7.2F, 0.0F, false);
			colD.setTextureOffset(229, 0).addBox(-4.3F, -1.7F, -3.9F, 0.8F, 1.8F, 7.6F, 0.0F, false);
			colG = new ModelRenderer(this);
			colG.setRotationPoint(2.0F, -0.2F, 0.2F);
			armorBody.addChild(colG);
			setRotationAngle(colG, 0.0F, 0.0F, 0.42F);
			colG.setTextureOffset(51, 14).addBox(-0.0F, -1.0F, -3.7F, 3.9F, 0.9F, 7.2F, 0.0F, true);
			colG.setTextureOffset(229, 0).addBox(3.5F, -1.7F, -3.9F, 0.8F, 1.8F, 7.6F, 0.0F, true);
			dosM = new ModelRenderer(this);
			dosM.setRotationPoint(0.0F, 0.2F, 2.6F);
			armorBody.addChild(dosM);
			setRotationAngle(dosM, 0.05F, 0.0F, 0.0F);
			dosM.setTextureOffset(170, 25).addBox(-3.9F, 0.0F, 0.0F, 7.8F, 5.2F, 1.0F, 0.0F, false);
			dosM.setTextureOffset(133, 46).addBox(-2.7F, 5.0F, 0.0F, 5.4F, 2.0F, 0.9F, 0.0F, false);
			dosM.setTextureOffset(147, 46).addBox(-1.3F, 6.8F, 0.0F, 2.6F, 1.6F, 0.8F, 0.0F, false);
			dosM.setTextureOffset(144, 50).addBox(-0.6F, 1.0F, 0.8F, 1.2F, 1.2F, 0.7F, 0.0F, false);
			dosM.setTextureOffset(144, 33).addBox(-0.3F, 2.6F, 0.8F, 0.6F, 4.6F, 0.5F, 0.0F, false);
			dosM.setTextureOffset(7, 53).addBox(-1.7F, 3.6F, 0.8F, 3.4F, 0.5F, 0.5F, 0.0F, false);
			dosM.setTextureOffset(16, 53).addBox(-1.2F, 5.0F, 0.8F, 2.4F, 0.5F, 0.5F, 0.0F, false);
			croixM = new ModelRenderer(this);
			croixM.setRotationPoint(0.0F, 0.9F, -3.5F);
			armorBody.addChild(croixM);
			croixM.setTextureOffset(149, 50).addBox(-1.55F, 0.0F, -0.25F, 3.1F, 0.62F, 0.5F, 0.0F, false);
			croixM.setTextureOffset(189, 25).addBox(-0.93F, 0.62F, -0.25F, 1.86F, 6.2F, 0.5F, 0.0F, false);
			croixM.setTextureOffset(155, 46).addBox(-2.79F, 1.86F, -0.25F, 0.62F, 2.48F, 0.5F, 0.0F, false);
			croixM.setTextureOffset(159, 46).addBox(2.17F, 1.86F, -0.25F, 0.62F, 2.48F, 0.5F, 0.0F, false);
			croixM.setTextureOffset(158, 50).addBox(-2.17F, 2.48F, -0.25F, 1.24F, 1.24F, 0.5F, 0.0F, false);
			croixM.setTextureOffset(163, 50).addBox(0.93F, 2.48F, -0.25F, 1.24F, 1.24F, 0.5F, 0.0F, false);
			croixM.setTextureOffset(168, 50).addBox(-1.55F, 6.2F, -0.25F, 0.62F, 0.62F, 0.5F, 0.0F, false);
			croixM.setTextureOffset(172, 50).addBox(0.93F, 6.2F, -0.25F, 0.62F, 0.62F, 0.5F, 0.0F, false);
			joyauM = new ModelRenderer(this);
			joyauM.setRotationPoint(0.0F, 3.1F, -0.3F);
			croixM.addChild(joyauM);
			setRotationAngle(joyauM, 0.0F, 0.0F, 0.7854F);
			joyauM.setTextureOffset(163, 46).addBox(-1.15F, -1.15F, -0.3F, 2.3F, 2.3F, 0.6F, 0.0F, false);
			joyauM.setTextureOffset(170, 46).addBox(-0.75F, -0.75F, -0.6F, 1.5F, 1.5F, 0.6F, 0.0F, false);
			armorRightArm = new ModelRenderer(this);
			armorRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
			armorRightArm.setTextureOffset(80, 0).addBox(-3.25F, -2.3F, -2.3F, 4.4F, 7.0F, 4.6F, 0.0F, false);
			armorRightArm.setTextureOffset(0, 14).addBox(-3.45F, 4.4F, -2.55F, 4.9F, 4.8F, 5.1F, 0.0F, false);
			armorRightArm.setTextureOffset(195, 25).addBox(-3.75F, 3.9F, -2.85F, 5.5F, 0.9F, 5.7F, 0.0F, false);
			armorRightArm.setTextureOffset(219, 25).addBox(-3.65F, 8.5F, -2.75F, 5.3F, 0.7F, 5.5F, 0.0F, false);
			armorRightArm.setTextureOffset(0, 33).addBox(-3.3F, 9.2F, -2.4F, 4.6F, 1.3F, 4.8F, 0.0F, false);
			armorRightArm.setTextureOffset(74, 41).addBox(-3.8F, 5.6F, -0.9F, 0.5F, 1.9F, 1.8F, 0.0F, false);
			armorRightArm.setTextureOffset(176, 50).addBox(-4.0F, 6.05F, -0.45F, 0.4F, 1.0F, 0.9F, 0.0F, false);
			coude0D = new ModelRenderer(this);
			coude0D.setRotationPoint(-3.0F, 5.0F, 2.5F);
			armorRightArm.addChild(coude0D);
			setRotationAngle(coude0D, -1.95F, 0.0F, 0.35F);
			coude0D.setTextureOffset(176, 46).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 1.5F, 1.0F, 0.0F, false);
			coude0D.setTextureOffset(180, 50).addBox(-0.32F, -2.4F, -0.32F, 0.64F, 0.9F, 0.64F, 0.0F, false);
			coude0D.setTextureOffset(23, 53).addBox(-0.16F, -3.0F, -0.16F, 0.32F, 0.6F, 0.32F, 0.0F, false);
			coude1D = new ModelRenderer(this);
			coude1D.setRotationPoint(-3.0F, 6.3F, 2.5F);
			armorRightArm.addChild(coude1D);
			setRotationAngle(coude1D, -1.95F, 0.0F, 0.35F);
			coude1D.setTextureOffset(181, 46).addBox(-0.5F, -1.2F, -0.5F, 1.0F, 1.2F, 1.0F, 0.0F, false);
			coude1D.setTextureOffset(184, 50).addBox(-0.32F, -1.92F, -0.32F, 0.64F, 0.72F, 0.64F, 0.0F, false);
			coude1D.setTextureOffset(26, 53).addBox(-0.16F, -2.4F, -0.16F, 0.32F, 0.48F, 0.32F, 0.0F, false);
			coude2D = new ModelRenderer(this);
			coude2D.setRotationPoint(-3.0F, 7.6F, 2.5F);
			armorRightArm.addChild(coude2D);
			setRotationAngle(coude2D, -1.95F, 0.0F, 0.35F);
			coude2D.setTextureOffset(188, 50).addBox(-0.5F, -0.9F, -0.5F, 1.0F, 0.9F, 1.0F, 0.0F, false);
			coude2D.setTextureOffset(193, 50).addBox(-0.32F, -1.44F, -0.32F, 0.64F, 0.54F, 0.64F, 0.0F, false);
			coude2D.setTextureOffset(29, 53).addBox(-0.16F, -1.8F, -0.16F, 0.32F, 0.36F, 0.32F, 0.0F, false);
			epauleD = new ModelRenderer(this);
			epauleD.setRotationPoint(-0.4F, -2.9F, 0.0F);
			armorRightArm.addChild(epauleD);
			setRotationAngle(epauleD, 0.0F, 0.0F, -0.26F);
			epauleD.setTextureOffset(75, 14).addBox(-4.2F, -0.9F, -3.3F, 5.2F, 2.4F, 6.6F, 0.0F, false);
			epauleD.setTextureOffset(148, 33).addBox(-3.5F, -1.5F, -2.5F, 3.9F, 0.8F, 5.0F, 0.0F, false);
			nervure0D = new ModelRenderer(this);
			nervure0D.setRotationPoint(-4.0F, -0.9F, -2.2F);
			epauleD.addChild(nervure0D);
			setRotationAngle(nervure0D, 0.0F, 0.0F, -0.62F);
			nervure0D.setTextureOffset(186, 46).addBox(-0.35F, -1.475F, -0.3F, 0.7F, 2.4F, 0.6F, 0.0F, false);
			nervure1D = new ModelRenderer(this);
			nervure1D.setRotationPoint(-4.0F, -0.9F, -0.75F);
			epauleD.addChild(nervure1D);
			setRotationAngle(nervure1D, 0.0F, 0.0F, -0.62F);
			nervure1D.setTextureOffset(190, 46).addBox(-0.35F, -1.825F, -0.3F, 0.7F, 2.4F, 0.6F, 0.0F, false);
			nervure2D = new ModelRenderer(this);
			nervure2D.setRotationPoint(-4.0F, -0.9F, 0.7F);
			epauleD.addChild(nervure2D);
			setRotationAngle(nervure2D, 0.0F, 0.0F, -0.62F);
			nervure2D.setTextureOffset(194, 46).addBox(-0.35F, -1.825F, -0.3F, 0.7F, 2.4F, 0.6F, 0.0F, false);
			nervure3D = new ModelRenderer(this);
			nervure3D.setRotationPoint(-4.0F, -0.9F, 2.15F);
			epauleD.addChild(nervure3D);
			setRotationAngle(nervure3D, 0.0F, 0.0F, -0.62F);
			nervure3D.setTextureOffset(198, 46).addBox(-0.35F, -1.475F, -0.3F, 0.7F, 2.4F, 0.6F, 0.0F, false);
			epaule2D = new ModelRenderer(this);
			epaule2D.setRotationPoint(-2.6F, -0.8F, 0.0F);
			armorRightArm.addChild(epaule2D);
			setRotationAngle(epaule2D, 0.0F, 0.0F, -0.1F);
			epaule2D.setTextureOffset(100, 14).addBox(-1.7F, 0.0F, -2.95F, 2.4F, 2.4F, 5.9F, 0.0F, false);
			epaule3D = new ModelRenderer(this);
			epaule3D.setRotationPoint(-2.7F, 1.5F, 0.0F);
			armorRightArm.addChild(epaule3D);
			setRotationAngle(epaule3D, 0.0F, 0.0F, -0.02F);
			epaule3D.setTextureOffset(190, 14).addBox(-1.3F, 0.0F, -2.7F, 1.8F, 1.9F, 5.4F, 0.0F, false);
			armorLeftArm = new ModelRenderer(this);
			armorLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
			armorLeftArm.setTextureOffset(80, 0).addBox(-1.15F, -2.3F, -2.3F, 4.4F, 7.0F, 4.6F, 0.0F, true);
			armorLeftArm.setTextureOffset(0, 14).addBox(-1.45F, 4.4F, -2.55F, 4.9F, 4.8F, 5.1F, 0.0F, true);
			armorLeftArm.setTextureOffset(195, 25).addBox(-1.75F, 3.9F, -2.85F, 5.5F, 0.9F, 5.7F, 0.0F, true);
			armorLeftArm.setTextureOffset(219, 25).addBox(-1.65F, 8.5F, -2.75F, 5.3F, 0.7F, 5.5F, 0.0F, true);
			armorLeftArm.setTextureOffset(0, 33).addBox(-1.3F, 9.2F, -2.4F, 4.6F, 1.3F, 4.8F, 0.0F, true);
			armorLeftArm.setTextureOffset(74, 41).addBox(3.3F, 5.6F, -0.9F, 0.5F, 1.9F, 1.8F, 0.0F, true);
			armorLeftArm.setTextureOffset(176, 50).addBox(3.6F, 6.05F, -0.45F, 0.4F, 1.0F, 0.9F, 0.0F, true);
			coude0G = new ModelRenderer(this);
			coude0G.setRotationPoint(3.0F, 5.0F, 2.5F);
			armorLeftArm.addChild(coude0G);
			setRotationAngle(coude0G, -1.95F, 0.0F, -0.35F);
			coude0G.setTextureOffset(176, 46).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 1.5F, 1.0F, 0.0F, true);
			coude0G.setTextureOffset(180, 50).addBox(-0.32F, -2.4F, -0.32F, 0.64F, 0.9F, 0.64F, 0.0F, true);
			coude0G.setTextureOffset(23, 53).addBox(-0.16F, -3.0F, -0.16F, 0.32F, 0.6F, 0.32F, 0.0F, true);
			coude1G = new ModelRenderer(this);
			coude1G.setRotationPoint(3.0F, 6.3F, 2.5F);
			armorLeftArm.addChild(coude1G);
			setRotationAngle(coude1G, -1.95F, 0.0F, -0.35F);
			coude1G.setTextureOffset(181, 46).addBox(-0.5F, -1.2F, -0.5F, 1.0F, 1.2F, 1.0F, 0.0F, true);
			coude1G.setTextureOffset(184, 50).addBox(-0.32F, -1.92F, -0.32F, 0.64F, 0.72F, 0.64F, 0.0F, true);
			coude1G.setTextureOffset(26, 53).addBox(-0.16F, -2.4F, -0.16F, 0.32F, 0.48F, 0.32F, 0.0F, true);
			coude2G = new ModelRenderer(this);
			coude2G.setRotationPoint(3.0F, 7.6F, 2.5F);
			armorLeftArm.addChild(coude2G);
			setRotationAngle(coude2G, -1.95F, 0.0F, -0.35F);
			coude2G.setTextureOffset(188, 50).addBox(-0.5F, -0.9F, -0.5F, 1.0F, 0.9F, 1.0F, 0.0F, true);
			coude2G.setTextureOffset(193, 50).addBox(-0.32F, -1.44F, -0.32F, 0.64F, 0.54F, 0.64F, 0.0F, true);
			coude2G.setTextureOffset(29, 53).addBox(-0.16F, -1.8F, -0.16F, 0.32F, 0.36F, 0.32F, 0.0F, true);
			epauleG = new ModelRenderer(this);
			epauleG.setRotationPoint(0.4F, -2.9F, 0.0F);
			armorLeftArm.addChild(epauleG);
			setRotationAngle(epauleG, 0.0F, 0.0F, 0.26F);
			epauleG.setTextureOffset(75, 14).addBox(-1.0F, -0.9F, -3.3F, 5.2F, 2.4F, 6.6F, 0.0F, true);
			epauleG.setTextureOffset(148, 33).addBox(-0.4F, -1.5F, -2.5F, 3.9F, 0.8F, 5.0F, 0.0F, true);
			nervure0G = new ModelRenderer(this);
			nervure0G.setRotationPoint(4.0F, -0.9F, -2.2F);
			epauleG.addChild(nervure0G);
			setRotationAngle(nervure0G, 0.0F, 0.0F, 0.62F);
			nervure0G.setTextureOffset(186, 46).addBox(-0.35F, -1.475F, -0.3F, 0.7F, 2.4F, 0.6F, 0.0F, true);
			nervure1G = new ModelRenderer(this);
			nervure1G.setRotationPoint(4.0F, -0.9F, -0.75F);
			epauleG.addChild(nervure1G);
			setRotationAngle(nervure1G, 0.0F, 0.0F, 0.62F);
			nervure1G.setTextureOffset(190, 46).addBox(-0.35F, -1.825F, -0.3F, 0.7F, 2.4F, 0.6F, 0.0F, true);
			nervure2G = new ModelRenderer(this);
			nervure2G.setRotationPoint(4.0F, -0.9F, 0.7F);
			epauleG.addChild(nervure2G);
			setRotationAngle(nervure2G, 0.0F, 0.0F, 0.62F);
			nervure2G.setTextureOffset(194, 46).addBox(-0.35F, -1.825F, -0.3F, 0.7F, 2.4F, 0.6F, 0.0F, true);
			nervure3G = new ModelRenderer(this);
			nervure3G.setRotationPoint(4.0F, -0.9F, 2.15F);
			epauleG.addChild(nervure3G);
			setRotationAngle(nervure3G, 0.0F, 0.0F, 0.62F);
			nervure3G.setTextureOffset(198, 46).addBox(-0.35F, -1.475F, -0.3F, 0.7F, 2.4F, 0.6F, 0.0F, true);
			epaule2G = new ModelRenderer(this);
			epaule2G.setRotationPoint(2.6F, -0.8F, 0.0F);
			armorLeftArm.addChild(epaule2G);
			setRotationAngle(epaule2G, 0.0F, 0.0F, 0.1F);
			epaule2G.setTextureOffset(100, 14).addBox(-0.7F, 0.0F, -2.95F, 2.4F, 2.4F, 5.9F, 0.0F, true);
			epaule3G = new ModelRenderer(this);
			epaule3G.setRotationPoint(2.7F, 1.5F, 0.0F);
			armorLeftArm.addChild(epaule3G);
			setRotationAngle(epaule3G, 0.0F, 0.0F, 0.02F);
			epaule3G.setTextureOffset(190, 14).addBox(-0.5F, 0.0F, -2.7F, 1.8F, 1.9F, 5.4F, 0.0F, true);
			armorBelt = new ModelRenderer(this);
			armorBelt.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorBelt.setTextureOffset(20, 33).addBox(-4.5F, 9.9F, -2.7F, 9.0F, 1.4F, 5.4F, 0.0F, false);
			armorBelt.setTextureOffset(202, 46).addBox(-1.0F, 9.6F, -3.2F, 2.0F, 1.9F, 0.7F, 0.0F, false);
			armorBelt.setTextureOffset(197, 50).addBox(-0.6F, 10.0F, -3.5F, 1.2F, 1.1F, 0.5F, 0.0F, false);
			boucleD = new ModelRenderer(this);
			boucleD.setRotationPoint(-2.7F, 10.6F, -2.9F);
			armorBelt.addChild(boucleD);
			boucleD.setTextureOffset(209, 46).addBox(-0.95F, -0.95F, -0.3F, 1.9F, 1.9F, 0.6F, 0.0F, false);
			boucleD.setTextureOffset(202, 50).addBox(-0.55F, -0.55F, -0.55F, 1.1F, 1.1F, 0.5F, 0.0F, false);
			boucleD.setTextureOffset(207, 50).addBox(-0.2F, 0.9F, -0.2F, 0.4F, 1.6F, 0.3F, 0.0F, false);
			boucleD.setTextureOffset(32, 53).addBox(-0.8F, 1.5F, -0.2F, 1.6F, 0.4F, 0.3F, 0.0F, false);
			boucleD.setTextureOffset(210, 50).addBox(-0.55F, 2.4F, -0.2F, 1.1F, 1.1F, 0.3F, 0.0F, false);
			boucleG = new ModelRenderer(this);
			boucleG.setRotationPoint(2.7F, 10.6F, -2.9F);
			armorBelt.addChild(boucleG);
			boucleG.setTextureOffset(209, 46).addBox(-0.95F, -0.95F, -0.3F, 1.9F, 1.9F, 0.6F, 0.0F, true);
			boucleG.setTextureOffset(202, 50).addBox(-0.55F, -0.55F, -0.55F, 1.1F, 1.1F, 0.5F, 0.0F, true);
			boucleG.setTextureOffset(207, 50).addBox(-0.2F, 0.9F, -0.2F, 0.4F, 1.6F, 0.3F, 0.0F, true);
			boucleG.setTextureOffset(32, 53).addBox(-0.8F, 1.5F, -0.2F, 1.6F, 0.4F, 0.3F, 0.0F, true);
			boucleG.setTextureOffset(210, 50).addBox(-0.55F, 2.4F, -0.2F, 1.1F, 1.1F, 0.3F, 0.0F, true);
			tabardM = new ModelRenderer(this);
			tabardM.setRotationPoint(0.0F, 11.1F, -3.15F);
			armorBelt.addChild(tabardM);
			setRotationAngle(tabardM, -0.08F, 0.0F, 0.0F);
			tabardM.setTextureOffset(159, 0).addBox(-2.1F, 0.0F, 0.0F, 4.2F, 11.0F, 0.0F, 0.0F, false);
			tabarddosM = new ModelRenderer(this);
			tabarddosM.setRotationPoint(0.0F, 11.1F, 2.8F);
			armorBelt.addChild(tabarddosM);
			setRotationAngle(tabarddosM, 0.08F, 0.0F, 0.0F);
			tabarddosM.setTextureOffset(118, 14).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 9.0F, 0.0F, 0.0F, false);
			armorRightLeg = new ModelRenderer(this);
			armorRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			armorRightLeg.setTextureOffset(99, 0).addBox(-2.35F, -0.3F, -2.35F, 4.6F, 7.2F, 4.7F, 0.0F, false);
			tassHautD = new ModelRenderer(this);
			tassHautD.setRotationPoint(-2.2F, -1.0F, 0.0F);
			armorRightLeg.addChild(tassHautD);
			setRotationAngle(tassHautD, 0.0F, 0.0F, 0.2F);
			tassHautD.setTextureOffset(131, 14).addBox(-0.8F, 0.0F, -2.9F, 1.0F, 3.0F, 5.8F, 0.0F, false);
			tassBasD = new ModelRenderer(this);
			tassBasD.setRotationPoint(-0.2F, 2.5F, 0.0F);
			tassHautD.addChild(tassBasD);
			setRotationAngle(tassBasD, 0.0F, 0.0F, -0.06F);
			tassBasD.setTextureOffset(206, 14).addBox(-0.8F, 0.0F, -2.6F, 0.9F, 2.8F, 5.2F, 0.0F, false);
			cuisseD = new ModelRenderer(this);
			cuisseD.setRotationPoint(-0.4F, -0.6F, -2.4F);
			armorRightLeg.addChild(cuisseD);
			setRotationAngle(cuisseD, -0.1F, 0.0F, 0.06F);
			cuisseD.setTextureOffset(218, 33).addBox(-1.9F, 0.0F, -0.8F, 2.9F, 3.4F, 0.9F, 0.0F, false);
			armorLeftLeg = new ModelRenderer(this);
			armorLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			armorLeftLeg.setTextureOffset(99, 0).addBox(-2.25F, -0.3F, -2.35F, 4.6F, 7.2F, 4.7F, 0.0F, true);
			tassHautG = new ModelRenderer(this);
			tassHautG.setRotationPoint(2.2F, -1.0F, 0.0F);
			armorLeftLeg.addChild(tassHautG);
			setRotationAngle(tassHautG, 0.0F, 0.0F, -0.2F);
			tassHautG.setTextureOffset(131, 14).addBox(-0.2F, 0.0F, -2.9F, 1.0F, 3.0F, 5.8F, 0.0F, true);
			tassBasG = new ModelRenderer(this);
			tassBasG.setRotationPoint(0.2F, 2.5F, 0.0F);
			tassHautG.addChild(tassBasG);
			setRotationAngle(tassBasG, 0.0F, 0.0F, 0.06F);
			tassBasG.setTextureOffset(206, 14).addBox(-0.1F, 0.0F, -2.6F, 0.9F, 2.8F, 5.2F, 0.0F, true);
			cuisseG = new ModelRenderer(this);
			cuisseG.setRotationPoint(0.4F, -0.6F, -2.4F);
			armorLeftLeg.addChild(cuisseG);
			setRotationAngle(cuisseG, -0.1F, 0.0F, -0.06F);
			cuisseG.setTextureOffset(218, 33).addBox(-1.0F, 0.0F, -0.8F, 2.9F, 3.4F, 0.9F, 0.0F, true);
			armorRightBoot = new ModelRenderer(this);
			armorRightBoot.setRotationPoint(-1.9F, 12.0F, 0.0F);
			armorRightBoot.setTextureOffset(169, 0).addBox(-2.5F, 7.0F, -2.5F, 4.9F, 5.1F, 5.0F, 0.0F, false);
			armorRightBoot.setTextureOffset(227, 33).addBox(-0.45F, 6.8F, -3.05F, 0.9F, 3.9F, 0.8F, 0.0F, false);
			armorRightBoot.setTextureOffset(214, 50).addBox(-1.6F, 7.9F, -2.85F, 3.2F, 0.55F, 0.5F, 0.0F, false);
			armorRightBoot.setTextureOffset(223, 50).addBox(-1.25F, 9.0F, -2.85F, 2.5F, 0.55F, 0.5F, 0.0F, false);
			armorRightBoot.setTextureOffset(220, 14).addBox(-2.75F, 10.9F, -3.5F, 5.3F, 1.25F, 6.2F, 0.0F, false);
			armorRightBoot.setTextureOffset(215, 46).addBox(-2.0F, 11.0F, -4.7F, 3.8F, 1.15F, 1.4F, 0.0F, false);
			armorRightBoot.setTextureOffset(227, 46).addBox(-1.2F, 11.2F, -5.7F, 2.2F, 0.95F, 1.2F, 0.0F, false);
			armorRightBoot.setTextureOffset(230, 50).addBox(-0.5F, 11.4F, -6.5F, 0.8F, 0.7F, 1.0F, 0.0F, false);
			armorRightBoot.setTextureOffset(80, 41).addBox(-2.95F, 8.0F, -0.9F, 0.6F, 1.8F, 1.8F, 0.0F, false);
			armorRightBoot.setTextureOffset(235, 50).addBox(-3.15F, 8.4F, -0.5F, 0.5F, 1.0F, 1.0F, 0.0F, false);
			genouD = new ModelRenderer(this);
			genouD.setRotationPoint(0.0F, 6.9F, -2.3F);
			armorRightBoot.addChild(genouD);
			setRotationAngle(genouD, -0.12F, 0.0F, 0.0F);
			genouD.setTextureOffset(232, 33).addBox(-1.7F, -1.9F, -1.1F, 3.4F, 3.2F, 1.6F, 0.0F, false);
			genouD.setTextureOffset(235, 46).addBox(-1.0F, -1.3F, -1.5F, 2.0F, 2.0F, 0.6F, 0.0F, false);
			genouD.setTextureOffset(239, 50).addBox(-2.1F, -2.4F, -0.7F, 4.2F, 0.6F, 1.3F, 0.0F, false);
			rayon0D = new ModelRenderer(this);
			rayon0D.setRotationPoint(-1.7F, -2.1F, -0.3F);
			genouD.addChild(rayon0D);
			setRotationAngle(rayon0D, 0.0F, 0.0F, -0.45F);
			rayon0D.setTextureOffset(251, 50).addBox(-0.25F, -1.3F, -0.25F, 0.5F, 1.3F, 0.5F, 0.0F, false);
			rayon1D = new ModelRenderer(this);
			rayon1D.setRotationPoint(-0.6F, -2.1F, -0.3F);
			genouD.addChild(rayon1D);
			setRotationAngle(rayon1D, 0.0F, 0.0F, -0.15F);
			rayon1D.setTextureOffset(242, 46).addBox(-0.25F, -1.7F, -0.25F, 0.5F, 1.7F, 0.5F, 0.0F, false);
			rayon2D = new ModelRenderer(this);
			rayon2D.setRotationPoint(0.6F, -2.1F, -0.3F);
			genouD.addChild(rayon2D);
			setRotationAngle(rayon2D, 0.0F, 0.0F, 0.15F);
			rayon2D.setTextureOffset(245, 46).addBox(-0.25F, -1.7F, -0.25F, 0.5F, 1.7F, 0.5F, 0.0F, false);
			rayon3D = new ModelRenderer(this);
			rayon3D.setRotationPoint(1.7F, -2.1F, -0.3F);
			genouD.addChild(rayon3D);
			setRotationAngle(rayon3D, 0.0F, 0.0F, 0.45F);
			rayon3D.setTextureOffset(0, 53).addBox(-0.25F, -1.3F, -0.25F, 0.5F, 1.3F, 0.5F, 0.0F, false);
			eperonD = new ModelRenderer(this);
			eperonD.setRotationPoint(-0.1F, 10.2F, 2.4F);
			armorRightBoot.addChild(eperonD);
			setRotationAngle(eperonD, -1.75F, 0.0F, 0.0F);
			eperonD.setTextureOffset(248, 46).addBox(-0.55F, -1.5F, -0.55F, 1.1F, 1.5F, 1.1F, 0.0F, false);
			eperonD.setTextureOffset(3, 53).addBox(-0.352F, -2.4F, -0.352F, 0.704F, 0.9F, 0.704F, 0.0F, false);
			eperonD.setTextureOffset(37, 53).addBox(-0.176F, -3.0F, -0.176F, 0.352F, 0.6F, 0.352F, 0.0F, false);
			armorLeftBoot = new ModelRenderer(this);
			armorLeftBoot.setRotationPoint(1.9F, 12.0F, 0.0F);
			armorLeftBoot.setTextureOffset(169, 0).addBox(-2.4F, 7.0F, -2.5F, 4.9F, 5.1F, 5.0F, 0.0F, true);
			armorLeftBoot.setTextureOffset(227, 33).addBox(-0.45F, 6.8F, -3.05F, 0.9F, 3.9F, 0.8F, 0.0F, true);
			armorLeftBoot.setTextureOffset(214, 50).addBox(-1.6F, 7.9F, -2.85F, 3.2F, 0.55F, 0.5F, 0.0F, true);
			armorLeftBoot.setTextureOffset(223, 50).addBox(-1.25F, 9.0F, -2.85F, 2.5F, 0.55F, 0.5F, 0.0F, true);
			armorLeftBoot.setTextureOffset(220, 14).addBox(-2.55F, 10.9F, -3.5F, 5.3F, 1.25F, 6.2F, 0.0F, true);
			armorLeftBoot.setTextureOffset(215, 46).addBox(-1.8F, 11.0F, -4.7F, 3.8F, 1.15F, 1.4F, 0.0F, true);
			armorLeftBoot.setTextureOffset(227, 46).addBox(-1.0F, 11.2F, -5.7F, 2.2F, 0.95F, 1.2F, 0.0F, true);
			armorLeftBoot.setTextureOffset(230, 50).addBox(-0.3F, 11.4F, -6.5F, 0.8F, 0.7F, 1.0F, 0.0F, true);
			armorLeftBoot.setTextureOffset(80, 41).addBox(2.35F, 8.0F, -0.9F, 0.6F, 1.8F, 1.8F, 0.0F, true);
			armorLeftBoot.setTextureOffset(235, 50).addBox(2.65F, 8.4F, -0.5F, 0.5F, 1.0F, 1.0F, 0.0F, true);
			genouG = new ModelRenderer(this);
			genouG.setRotationPoint(0.0F, 6.9F, -2.3F);
			armorLeftBoot.addChild(genouG);
			setRotationAngle(genouG, -0.12F, 0.0F, 0.0F);
			genouG.setTextureOffset(232, 33).addBox(-1.7F, -1.9F, -1.1F, 3.4F, 3.2F, 1.6F, 0.0F, true);
			genouG.setTextureOffset(235, 46).addBox(-1.0F, -1.3F, -1.5F, 2.0F, 2.0F, 0.6F, 0.0F, true);
			genouG.setTextureOffset(239, 50).addBox(-2.1F, -2.4F, -0.7F, 4.2F, 0.6F, 1.3F, 0.0F, true);
			rayon0G = new ModelRenderer(this);
			rayon0G.setRotationPoint(1.7F, -2.1F, -0.3F);
			genouG.addChild(rayon0G);
			setRotationAngle(rayon0G, 0.0F, 0.0F, 0.45F);
			rayon0G.setTextureOffset(251, 50).addBox(-0.25F, -1.3F, -0.25F, 0.5F, 1.3F, 0.5F, 0.0F, true);
			rayon1G = new ModelRenderer(this);
			rayon1G.setRotationPoint(0.6F, -2.1F, -0.3F);
			genouG.addChild(rayon1G);
			setRotationAngle(rayon1G, 0.0F, 0.0F, 0.15F);
			rayon1G.setTextureOffset(242, 46).addBox(-0.25F, -1.7F, -0.25F, 0.5F, 1.7F, 0.5F, 0.0F, true);
			rayon2G = new ModelRenderer(this);
			rayon2G.setRotationPoint(-0.6F, -2.1F, -0.3F);
			genouG.addChild(rayon2G);
			setRotationAngle(rayon2G, 0.0F, 0.0F, -0.15F);
			rayon2G.setTextureOffset(245, 46).addBox(-0.25F, -1.7F, -0.25F, 0.5F, 1.7F, 0.5F, 0.0F, true);
			rayon3G = new ModelRenderer(this);
			rayon3G.setRotationPoint(-1.7F, -2.1F, -0.3F);
			genouG.addChild(rayon3G);
			setRotationAngle(rayon3G, 0.0F, 0.0F, -0.45F);
			rayon3G.setTextureOffset(0, 53).addBox(-0.25F, -1.3F, -0.25F, 0.5F, 1.3F, 0.5F, 0.0F, true);
			eperonG = new ModelRenderer(this);
			eperonG.setRotationPoint(0.1F, 10.2F, 2.4F);
			armorLeftBoot.addChild(eperonG);
			setRotationAngle(eperonG, -1.75F, 0.0F, 0.0F);
			eperonG.setTextureOffset(248, 46).addBox(-0.55F, -1.5F, -0.55F, 1.1F, 1.5F, 1.1F, 0.0F, true);
			eperonG.setTextureOffset(3, 53).addBox(-0.352F, -2.4F, -0.352F, 0.704F, 0.9F, 0.704F, 0.0F, true);
			eperonG.setTextureOffset(37, 53).addBox(-0.176F, -3.0F, -0.176F, 0.352F, 0.6F, 0.352F, 0.0F, true);
			vide = new ModelRenderer(this);
		}

		/** Le plumet se couche quand on court. */
		void animer(LivingEntity entity) {
			float course = MathHelper.clamp(entity.limbSwingAmount, 0.0F, 1.0F);
			plume0M.rotateAngleX = 1.05F + course * 0.35F + MathHelper.sin(entity.ticksExisted * 0.08F) * 0.04F;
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
