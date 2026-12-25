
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
public class ArmureOricron2Item extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:armure_oricron_2_helmet")
	public static final Item helmet = null;
	@ObjectHolder("lemopemodv2:armure_oricron_2_chestplate")
	public static final Item body = null;
	@ObjectHolder("lemopemodv2:armure_oricron_2_leggings")
	public static final Item legs = null;
	@ObjectHolder("lemopemodv2:armure_oricron_2_boots")
	public static final Item boots = null;

	public ArmureOricron2Item(Lemopemodv2ModElements instance) {
		super(instance, 202);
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
				return "armure_oricron_2";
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
				ModeleArmureOricron2 m = ModeleArmureOricron2.get();
				armorModel.bipedHead = m.armorHead;
				armorModel.bipedHeadwear = m.vide;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_oricron_2.png";
			}
		}.setRegistryName("armure_oricron_2_helmet"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.CHEST, new Item.Properties().group(EquipementItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				ModeleArmureOricron2 m = ModeleArmureOricron2.get();
				m.animer(living);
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
				return "lemopemodv2:textures/entities/texture_armure_oricron_2.png";
			}
		}.setRegistryName("armure_oricron_2_chestplate"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.LEGS, new Item.Properties().group(EquipementItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				ModeleArmureOricron2 m = ModeleArmureOricron2.get();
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
				return "lemopemodv2:textures/entities/texture_armure_oricron_2.png";
			}
		}.setRegistryName("armure_oricron_2_leggings"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.FEET, new Item.Properties().group(EquipementItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				ModeleArmureOricron2 m = ModeleArmureOricron2.get();
				armorModel.bipedLeftLeg = m.armorLeftBoot;
				armorModel.bipedRightLeg = m.armorRightBoot;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_oricron_2.png";
			}
		}.setRegistryName("armure_oricron_2_boots"));
	}


	/**
	 * Modele de l'armure d'oricron 2 (genere par outils/oricron_armures/fabriquer.py : ne pas retoucher a la main).
	 */
	public static class ModeleArmureOricron2 extends EntityModel<Entity> {
		private static ModeleArmureOricron2 unique;
		private final ModelRenderer armorHead;
		private final ModelRenderer joueD;
		private final ModelRenderer clouHautD;
		private final ModelRenderer clouBasD;
		private final ModelRenderer joueG;
		private final ModelRenderer clouHautG;
		private final ModelRenderer clouBasG;
		private final ModelRenderer creteM;
		private final ModelRenderer criniere0M;
		private final ModelRenderer criniere1M;
		private final ModelRenderer criniere2M;
		private final ModelRenderer criniere3M;
		private final ModelRenderer criniere4M;
		private final ModelRenderer criniere0D;
		private final ModelRenderer criniere1D;
		private final ModelRenderer criniere2D;
		private final ModelRenderer criniere3D;
		private final ModelRenderer criniereG;
		private final ModelRenderer criniere1G;
		private final ModelRenderer criniere2G;
		private final ModelRenderer criniere3G;
		private final ModelRenderer diademe0D;
		private final ModelRenderer diademe0G;
		private final ModelRenderer diademe1D;
		private final ModelRenderer diademe1G;
		private final ModelRenderer diademe2D;
		private final ModelRenderer diademe2G;
		private final ModelRenderer armorBody;
		private final ModelRenderer pecD;
		private final ModelRenderer pecG;
		private final ModelRenderer gorgeM;
		private final ModelRenderer joyauM;
		private final ModelRenderer colD;
		private final ModelRenderer colG;
		private final ModelRenderer dosM;
		private final ModelRenderer vertebre0M;
		private final ModelRenderer vertebre1M;
		private final ModelRenderer vertebre2M;
		private final ModelRenderer vertebre3M;
		private final ModelRenderer vertebre4M;
		private final ModelRenderer capeM;
		private final ModelRenderer griffe0D;
		private final ModelRenderer griffe0G;
		private final ModelRenderer griffe1D;
		private final ModelRenderer griffe1G;
		private final ModelRenderer griffe2D;
		private final ModelRenderer griffe2G;
		private final ModelRenderer armorRightArm;
		private final ModelRenderer coude0D;
		private final ModelRenderer coude1D;
		private final ModelRenderer coude2D;
		private final ModelRenderer epauleD;
		private final ModelRenderer pointeD;
		private final ModelRenderer epaule2D;
		private final ModelRenderer epaule3D;
		private final ModelRenderer armorLeftArm;
		private final ModelRenderer coude0G;
		private final ModelRenderer coude1G;
		private final ModelRenderer coude2G;
		private final ModelRenderer epauleG;
		private final ModelRenderer pointeG;
		private final ModelRenderer epaule2G;
		private final ModelRenderer epaule3G;
		private final ModelRenderer armorBelt;
		private final ModelRenderer panM;
		private final ModelRenderer rubanD;
		private final ModelRenderer rubanG;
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
		private final ModelRenderer molletD;
		private final ModelRenderer armorLeftBoot;
		private final ModelRenderer genouG;
		private final ModelRenderer rayon0G;
		private final ModelRenderer rayon1G;
		private final ModelRenderer rayon2G;
		private final ModelRenderer rayon3G;
		private final ModelRenderer eperonG;
		private final ModelRenderer molletG;
		final ModelRenderer vide;

		/** Un seul modele partage : l'armure est dessinee juste apres avoir ete posee. */
		static ModeleArmureOricron2 get() {
			if (unique == null)
				unique = new ModeleArmureOricron2();
			return unique;
		}

		public ModeleArmureOricron2() {
			textureWidth = 256;
			textureHeight = 128;
			armorHead = new ModelRenderer(this);
			armorHead.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorHead.setTextureOffset(20, 0).addBox(-4.5F, -8.6F, -4.5F, 9.0F, 3.4F, 9.0F, 0.0F, false);
			armorHead.setTextureOffset(202, 0).addBox(-4.5F, -5.2F, 0.0F, 9.0F, 5.0F, 4.5F, 0.0F, false);
			armorHead.setTextureOffset(80, 38).addBox(-4.3F, -5.4F, -4.3F, 8.6F, 5.2F, 0.4F, 0.0F, false);
			armorHead.setTextureOffset(53, 18).addBox(-3.7F, -9.7F, -3.6F, 7.4F, 1.2F, 7.5F, 0.0F, false);
			armorHead.setTextureOffset(230, 0).addBox(-0.8F, -10.3F, -4.0F, 1.6F, 0.8F, 8.6F, 0.0F, false);
			armorHead.setTextureOffset(38, 29).addBox(-0.8F, -9.4F, 4.0F, 1.6F, 6.0F, 0.9F, 0.0F, false);
			armorHead.setTextureOffset(136, 0).addBox(-4.8F, -6.2F, -4.9F, 9.6F, 0.8F, 9.7F, 0.0F, false);
			armorHead.setTextureOffset(151, 18).addBox(-0.55F, -8.9F, -5.0F, 1.1F, 6.6F, 0.8F, 0.0F, false);
			armorHead.setTextureOffset(125, 46).addBox(-1.2F, -8.6F, -5.1F, 2.4F, 2.0F, 0.7F, 0.0F, false);
			armorHead.setTextureOffset(76, 52).addBox(-0.75F, -8.25F, -5.45F, 1.5F, 1.3F, 0.6F, 0.0F, false);
			armorHead.setTextureOffset(99, 38).addBox(-4.95F, -5.0F, 0.4F, 0.6F, 3.0F, 3.0F, 0.0F, false);
			armorHead.setTextureOffset(108, 38).addBox(4.35F, -5.0F, 0.4F, 0.6F, 3.0F, 3.0F, 0.0F, false);
			armorHead.setTextureOffset(11, 46).addBox(-5.2F, -4.3F, 1.1F, 0.4F, 1.6F, 1.6F, 0.0F, false);
			armorHead.setTextureOffset(16, 46).addBox(4.8F, -4.3F, 1.1F, 0.4F, 1.6F, 1.6F, 0.0F, false);
			joueD = new ModelRenderer(this);
			joueD.setRotationPoint(-4.6F, -5.4F, -4.75F);
			armorHead.addChild(joueD);
			setRotationAngle(joueD, 0.0F, 0.0F, -0.04F);
			joueD.setTextureOffset(21, 46).addBox(-0.2F, 0.0F, 0.0F, 3.3F, 3.0F, 0.9F, 0.0F, false);
			joueD.setTextureOffset(31, 46).addBox(0.0F, 2.9F, 0.0F, 2.7F, 2.4F, 0.85F, 0.0F, false);
			joueD.setTextureOffset(133, 46).addBox(0.5F, 5.2F, 0.0F, 1.7F, 1.5F, 0.8F, 0.0F, false);
			joueD.setTextureOffset(0, 18).addBox(-0.2F, 0.0F, 0.9F, 0.8F, 5.4F, 4.0F, 0.0F, false);
			clouHautD = new ModelRenderer(this);
			clouHautD.setRotationPoint(1.5F, 1.3F, -0.1F);
			joueD.addChild(clouHautD);
			clouHautD.setTextureOffset(86, 52).addBox(-0.45F, -0.45F, -0.3F, 0.9F, 0.9F, 0.5F, 0.0F, false);
			clouBasD = new ModelRenderer(this);
			clouBasD.setRotationPoint(1.35F, 5.0F, -0.1F);
			joueD.addChild(clouBasD);
			clouBasD.setTextureOffset(86, 52).addBox(-0.45F, -0.45F, -0.3F, 0.9F, 0.9F, 0.5F, 0.0F, false);
			joueG = new ModelRenderer(this);
			joueG.setRotationPoint(4.6F, -5.4F, -4.75F);
			armorHead.addChild(joueG);
			setRotationAngle(joueG, 0.0F, 0.0F, 0.04F);
			joueG.setTextureOffset(21, 46).addBox(-3.1F, 0.0F, 0.0F, 3.3F, 3.0F, 0.9F, 0.0F, true);
			joueG.setTextureOffset(31, 46).addBox(-2.7F, 2.9F, 0.0F, 2.7F, 2.4F, 0.85F, 0.0F, true);
			joueG.setTextureOffset(133, 46).addBox(-2.2F, 5.2F, 0.0F, 1.7F, 1.5F, 0.8F, 0.0F, true);
			joueG.setTextureOffset(0, 18).addBox(-0.6F, 0.0F, 0.9F, 0.8F, 5.4F, 4.0F, 0.0F, true);
			clouHautG = new ModelRenderer(this);
			clouHautG.setRotationPoint(-1.5F, 1.3F, -0.1F);
			joueG.addChild(clouHautG);
			clouHautG.setTextureOffset(86, 52).addBox(-0.45F, -0.45F, -0.3F, 0.9F, 0.9F, 0.5F, 0.0F, true);
			clouBasG = new ModelRenderer(this);
			clouBasG.setRotationPoint(-1.35F, 5.0F, -0.1F);
			joueG.addChild(clouBasG);
			clouBasG.setTextureOffset(86, 52).addBox(-0.45F, -0.45F, -0.3F, 0.9F, 0.9F, 0.5F, 0.0F, true);
			creteM = new ModelRenderer(this);
			creteM.setRotationPoint(0.0F, -9.9F, 0.2F);
			armorHead.addChild(creteM);
			setRotationAngle(creteM, -0.1F, 0.0F, 0.0F);
			creteM.setTextureOffset(117, 38).addBox(-0.9F, -12.3F, -1.2F, 1.8F, 0.8F, 4.8F, 0.0F, false);
			creteM.setTextureOffset(139, 46).addBox(-0.9F, -11.5F, -2.8F, 1.8F, 0.8F, 1.6F, 0.0F, false);
			creteM.setTextureOffset(44, 29).addBox(-0.75F, -11.5F, -1.2F, 1.5F, 1.6F, 4.8F, 0.0F, false);
			creteM.setTextureOffset(147, 46).addBox(-0.9F, -11.5F, 3.6F, 1.8F, 1.6F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(154, 46).addBox(-0.9F, -10.7F, -4.4F, 1.8F, 0.8F, 1.6F, 0.0F, false);
			creteM.setTextureOffset(162, 46).addBox(-0.75F, -10.7F, -2.8F, 1.5F, 0.8F, 1.6F, 0.0F, false);
			creteM.setTextureOffset(170, 46).addBox(-0.9F, -9.9F, -3.6F, 1.8F, 0.8F, 1.6F, 0.0F, false);
			creteM.setTextureOffset(132, 38).addBox(-0.75F, -9.9F, -2.0F, 1.5F, 0.8F, 4.8F, 0.0F, false);
			creteM.setTextureOffset(90, 52).addBox(-0.9F, -9.9F, 2.8F, 1.8F, 0.8F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(197, 38).addBox(-0.9F, -9.1F, -2.0F, 1.8F, 4.0F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(86, 0).addBox(-0.75F, -9.1F, -1.2F, 1.5F, 8.8F, 3.2F, 0.0F, false);
			creteM.setTextureOffset(97, 52).addBox(-0.9F, -9.1F, 2.0F, 1.8F, 0.8F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(40, 46).addBox(-0.75F, -8.3F, 2.0F, 1.5F, 2.4F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(104, 52).addBox(-0.9F, -8.3F, 2.8F, 1.8F, 0.8F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(111, 52).addBox(-0.75F, -7.5F, 2.8F, 1.5F, 0.8F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(46, 46).addBox(-0.9F, -7.5F, 3.6F, 1.8F, 0.8F, 2.4F, 0.0F, false);
			creteM.setTextureOffset(56, 46).addBox(-0.9F, -6.7F, 2.8F, 1.8F, 0.8F, 2.4F, 0.0F, false);
			creteM.setTextureOffset(178, 46).addBox(-0.9F, -5.9F, 2.0F, 1.8F, 1.6F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(66, 46).addBox(-0.9F, -5.1F, -2.8F, 1.8F, 3.2F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(146, 38).addBox(-0.75F, -5.1F, -2.0F, 1.5F, 4.8F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(185, 46).addBox(-0.75F, -4.3F, 2.0F, 1.5F, 1.6F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(73, 46).addBox(-0.9F, -4.3F, 2.8F, 1.8F, 0.8F, 3.2F, 0.0F, false);
			creteM.setTextureOffset(84, 46).addBox(-0.9F, -3.5F, 2.8F, 1.8F, 0.8F, 2.4F, 0.0F, false);
			creteM.setTextureOffset(117, 52).addBox(-0.9F, -2.7F, 2.0F, 1.8F, 0.8F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(124, 52).addBox(-0.9F, -1.9F, -3.6F, 1.8F, 0.8F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(191, 46).addBox(-0.75F, -1.9F, -2.8F, 1.5F, 1.6F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(197, 46).addBox(-0.75F, -1.9F, 2.0F, 1.5F, 1.6F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(131, 52).addBox(-0.9F, -1.9F, 2.8F, 1.8F, 0.8F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(203, 46).addBox(-0.9F, -1.1F, -4.4F, 1.8F, 1.6F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(138, 52).addBox(-0.75F, -1.1F, -3.6F, 1.5F, 0.8F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(144, 52).addBox(-0.75F, -1.1F, 2.8F, 1.5F, 0.8F, 0.8F, 0.0F, false);
			creteM.setTextureOffset(94, 46).addBox(-0.9F, -1.1F, 3.6F, 1.8F, 1.6F, 1.6F, 0.0F, false);
			creteM.setTextureOffset(156, 18).addBox(-0.9F, -0.3F, -3.6F, 1.8F, 0.8F, 7.2F, 0.0F, false);
			creteM.setTextureOffset(210, 46).addBox(-0.9F, -0.3F, 5.2F, 1.8F, 0.8F, 1.6F, 0.0F, false);
			criniere0M = new ModelRenderer(this);
			criniere0M.setRotationPoint(0.0F, -11.6F, 4.4F);
			armorHead.addChild(criniere0M);
			setRotationAngle(criniere0M, -0.15F, 0.0F, 0.0F);
			criniere0M.setTextureOffset(152, 38).addBox(-1.3F, -1.1F, 0.0F, 2.6F, 2.2F, 3.4F, 0.0F, false);
			criniere1M = new ModelRenderer(this);
			criniere1M.setRotationPoint(0.0F, 0.0F, 3.05F);
			criniere0M.addChild(criniere1M);
			setRotationAngle(criniere1M, -0.62F, 0.0F, 0.0F);
			criniere1M.setTextureOffset(58, 29).addBox(-1.9F, -1.15F, 0.0F, 3.8F, 2.3F, 4.6F, 0.0F, false);
			criniere2M = new ModelRenderer(this);
			criniere2M.setRotationPoint(0.0F, 0.0F, 4.25F);
			criniere1M.addChild(criniere2M);
			setRotationAngle(criniere2M, -0.42F, 0.0F, 0.0F);
			criniere2M.setTextureOffset(175, 18).addBox(-2.2F, -1.05F, 0.0F, 4.4F, 2.1F, 5.4F, 0.0F, false);
			criniere3M = new ModelRenderer(this);
			criniere3M.setRotationPoint(0.0F, 0.0F, 5.05F);
			criniere2M.addChild(criniere3M);
			setRotationAngle(criniere3M, -0.12F, 0.0F, 0.0F);
			criniere3M.setTextureOffset(76, 29).addBox(-1.8F, -0.8F, 0.0F, 3.6F, 1.6F, 5.2F, 0.0F, false);
			criniere4M = new ModelRenderer(this);
			criniere4M.setRotationPoint(0.0F, 0.0F, 4.85F);
			criniere3M.addChild(criniere4M);
			setRotationAngle(criniere4M, 0.1F, 0.0F, 0.0F);
			criniere4M.setTextureOffset(204, 38).addBox(-1.0F, -0.5F, 0.0F, 2.0F, 1.0F, 3.4F, 0.0F, false);
			criniere0D = new ModelRenderer(this);
			criniere0D.setRotationPoint(-0.8F, -10.8F, 4.4F);
			armorHead.addChild(criniere0D);
			setRotationAngle(criniere0D, -0.35F, -0.28F, 0.1F);
			criniere0D.setTextureOffset(216, 38).addBox(-0.9F, -0.9F, 0.0F, 1.8F, 1.8F, 3.2F, 0.0F, false);
			criniere1D = new ModelRenderer(this);
			criniere1D.setRotationPoint(0.0F, 0.0F, 2.85F);
			criniere0D.addChild(criniere1D);
			setRotationAngle(criniere1D, -0.65F, 0.0F, 0.0F);
			criniere1D.setTextureOffset(95, 29).addBox(-1.1F, -0.9F, 0.0F, 2.2F, 1.8F, 4.4F, 0.0F, false);
			criniere2D = new ModelRenderer(this);
			criniere2D.setRotationPoint(0.0F, 0.0F, 4.05F);
			criniere1D.addChild(criniere2D);
			setRotationAngle(criniere2D, -0.3F, 0.0F, 0.0F);
			criniere2D.setTextureOffset(110, 29).addBox(-1.0F, -0.75F, 0.0F, 2.0F, 1.5F, 5.0F, 0.0F, false);
			criniere3D = new ModelRenderer(this);
			criniere3D.setRotationPoint(0.0F, 0.0F, 4.65F);
			criniere2D.addChild(criniere3D);
			setRotationAngle(criniere3D, -0.05F, 0.0F, 0.0F);
			criniere3D.setTextureOffset(165, 38).addBox(-0.6F, -0.5F, 0.0F, 1.2F, 1.0F, 4.2F, 0.0F, false);
			criniereG = new ModelRenderer(this);
			criniereG.setRotationPoint(0.8F, -10.8F, 4.4F);
			armorHead.addChild(criniereG);
			setRotationAngle(criniereG, -0.35F, 0.28F, -0.1F);
			criniereG.setTextureOffset(216, 38).addBox(-0.9F, -0.9F, 0.0F, 1.8F, 1.8F, 3.2F, 0.0F, true);
			criniere1G = new ModelRenderer(this);
			criniere1G.setRotationPoint(0.0F, 0.0F, 2.85F);
			criniereG.addChild(criniere1G);
			setRotationAngle(criniere1G, -0.65F, 0.0F, 0.0F);
			criniere1G.setTextureOffset(95, 29).addBox(-1.1F, -0.9F, 0.0F, 2.2F, 1.8F, 4.4F, 0.0F, true);
			criniere2G = new ModelRenderer(this);
			criniere2G.setRotationPoint(0.0F, 0.0F, 4.05F);
			criniere1G.addChild(criniere2G);
			setRotationAngle(criniere2G, -0.3F, 0.0F, 0.0F);
			criniere2G.setTextureOffset(110, 29).addBox(-1.0F, -0.75F, 0.0F, 2.0F, 1.5F, 5.0F, 0.0F, true);
			criniere3G = new ModelRenderer(this);
			criniere3G.setRotationPoint(0.0F, 0.0F, 4.65F);
			criniere2G.addChild(criniere3G);
			setRotationAngle(criniere3G, -0.05F, 0.0F, 0.0F);
			criniere3G.setTextureOffset(165, 38).addBox(-0.6F, -0.5F, 0.0F, 1.2F, 1.0F, 4.2F, 0.0F, true);
			diademe0D = new ModelRenderer(this);
			diademe0D.setRotationPoint(-1.3F, -6.2F, -4.9F);
			armorHead.addChild(diademe0D);
			setRotationAngle(diademe0D, 0.0F, 0.0F, -0.18F);
			diademe0D.setTextureOffset(102, 46).addBox(-0.22F, -2.6F, -0.2F, 0.45F, 2.7F, 0.5F, 0.0F, false);
			diademe0G = new ModelRenderer(this);
			diademe0G.setRotationPoint(1.3F, -6.2F, -4.9F);
			armorHead.addChild(diademe0G);
			setRotationAngle(diademe0G, 0.0F, 0.0F, 0.18F);
			diademe0G.setTextureOffset(102, 46).addBox(-0.23F, -2.6F, -0.2F, 0.45F, 2.7F, 0.5F, 0.0F, true);
			diademe1D = new ModelRenderer(this);
			diademe1D.setRotationPoint(-2.3F, -6.2F, -4.9F);
			armorHead.addChild(diademe1D);
			setRotationAngle(diademe1D, 0.0F, 0.0F, -0.35F);
			diademe1D.setTextureOffset(218, 46).addBox(-0.22F, -2.15F, -0.2F, 0.45F, 2.25F, 0.5F, 0.0F, false);
			diademe1G = new ModelRenderer(this);
			diademe1G.setRotationPoint(2.3F, -6.2F, -4.9F);
			armorHead.addChild(diademe1G);
			setRotationAngle(diademe1G, 0.0F, 0.0F, 0.35F);
			diademe1G.setTextureOffset(218, 46).addBox(-0.23F, -2.15F, -0.2F, 0.45F, 2.25F, 0.5F, 0.0F, true);
			diademe2D = new ModelRenderer(this);
			diademe2D.setRotationPoint(-3.3F, -6.2F, -4.9F);
			armorHead.addChild(diademe2D);
			setRotationAngle(diademe2D, 0.0F, 0.0F, -0.52F);
			diademe2D.setTextureOffset(221, 46).addBox(-0.22F, -1.7F, -0.2F, 0.45F, 1.8F, 0.5F, 0.0F, false);
			diademe2G = new ModelRenderer(this);
			diademe2G.setRotationPoint(3.3F, -6.2F, -4.9F);
			armorHead.addChild(diademe2G);
			setRotationAngle(diademe2G, 0.0F, 0.0F, 0.52F);
			diademe2G.setTextureOffset(221, 46).addBox(-0.23F, -1.7F, -0.2F, 0.45F, 1.8F, 0.5F, 0.0F, true);
			armorBody = new ModelRenderer(this);
			armorBody.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorBody.setTextureOffset(57, 0).addBox(-4.4F, -0.2F, -2.6F, 8.8F, 7.0F, 5.2F, 0.0F, false);
			armorBody.setTextureOffset(125, 29).addBox(-4.3F, 6.6F, -2.6F, 8.6F, 1.5F, 5.2F, 0.0F, false);
			armorBody.setTextureOffset(154, 29).addBox(-4.2F, 8.0F, -2.5F, 8.4F, 1.4F, 5.0F, 0.0F, false);
			armorBody.setTextureOffset(182, 29).addBox(-4.1F, 9.3F, -2.4F, 8.2F, 1.3F, 4.8F, 0.0F, false);
			pecD = new ModelRenderer(this);
			pecD.setRotationPoint(-0.1F, 0.4F, -2.7F);
			armorBody.addChild(pecD);
			setRotationAngle(pecD, 0.0F, 0.16F, 0.06F);
			pecD.setTextureOffset(209, 29).addBox(-4.2F, 0.0F, -0.7F, 4.2F, 5.0F, 1.1F, 0.0F, false);
			pecG = new ModelRenderer(this);
			pecG.setRotationPoint(0.1F, 0.4F, -2.7F);
			armorBody.addChild(pecG);
			setRotationAngle(pecG, 0.0F, -0.16F, -0.06F);
			pecG.setTextureOffset(209, 29).addBox(-0.0F, 0.0F, -0.7F, 4.2F, 5.0F, 1.1F, 0.0F, true);
			gorgeM = new ModelRenderer(this);
			gorgeM.setRotationPoint(0.0F, -0.8F, -2.7F);
			armorBody.addChild(gorgeM);
			setRotationAngle(gorgeM, 0.18F, 0.0F, 0.0F);
			gorgeM.setTextureOffset(224, 46).addBox(-3.0F, 0.0F, -0.9F, 6.0F, 1.5F, 1.2F, 0.0F, false);
			gorgeM.setTextureOffset(240, 46).addBox(-2.0F, 1.4F, -0.9F, 4.0F, 1.0F, 1.1F, 0.0F, false);
			joyauM = new ModelRenderer(this);
			joyauM.setRotationPoint(0.0F, 3.0F, -3.7F);
			armorBody.addChild(joyauM);
			setRotationAngle(joyauM, 0.0F, 0.0F, 0.7854F);
			joyauM.setTextureOffset(105, 46).addBox(-1.3F, -1.3F, -0.3F, 2.6F, 2.6F, 0.8F, 0.0F, false);
			joyauM.setTextureOffset(0, 52).addBox(-0.85F, -0.85F, -0.75F, 1.7F, 1.7F, 0.7F, 0.0F, false);
			colD = new ModelRenderer(this);
			colD.setRotationPoint(-2.2F, -0.4F, 0.4F);
			armorBody.addChild(colD);
			setRotationAngle(colD, 0.0F, 0.0F, -0.3F);
			colD.setTextureOffset(11, 18).addBox(-2.6F, -2.2F, -3.4F, 0.9F, 3.0F, 6.8F, 0.0F, false);
			colG = new ModelRenderer(this);
			colG.setRotationPoint(2.2F, -0.4F, 0.4F);
			armorBody.addChild(colG);
			setRotationAngle(colG, 0.0F, 0.0F, 0.3F);
			colG.setTextureOffset(11, 18).addBox(1.7F, -2.2F, -3.4F, 0.9F, 3.0F, 6.8F, 0.0F, true);
			dosM = new ModelRenderer(this);
			dosM.setRotationPoint(0.0F, 0.0F, 2.6F);
			armorBody.addChild(dosM);
			setRotationAngle(dosM, 0.03F, 0.0F, 0.0F);
			dosM.setTextureOffset(177, 38).addBox(-4.0F, 0.0F, 0.0F, 8.0F, 4.0F, 1.2F, 0.0F, false);
			dosM.setTextureOffset(176, 0).addBox(-0.6F, 0.6F, 1.0F, 1.2F, 9.4F, 0.7F, 0.0F, false);
			vertebre0M = new ModelRenderer(this);
			vertebre0M.setRotationPoint(0.0F, 1.4F, 1.5F);
			dosM.addChild(vertebre0M);
			setRotationAngle(vertebre0M, 0.5F, 0.0F, 0.0F);
			vertebre0M.setTextureOffset(150, 52).addBox(-1.1F, -0.4F, -0.2F, 2.2F, 0.8F, 0.9F, 0.0F, false);
			vertebre1M = new ModelRenderer(this);
			vertebre1M.setRotationPoint(0.0F, 3.3F, 1.5F);
			dosM.addChild(vertebre1M);
			setRotationAngle(vertebre1M, 0.5F, 0.0F, 0.0F);
			vertebre1M.setTextureOffset(158, 52).addBox(-0.98F, -0.4F, -0.2F, 1.96F, 0.8F, 0.9F, 0.0F, false);
			vertebre2M = new ModelRenderer(this);
			vertebre2M.setRotationPoint(0.0F, 5.2F, 1.5F);
			dosM.addChild(vertebre2M);
			setRotationAngle(vertebre2M, 0.5F, 0.0F, 0.0F);
			vertebre2M.setTextureOffset(165, 52).addBox(-0.86F, -0.4F, -0.2F, 1.72F, 0.8F, 0.9F, 0.0F, false);
			vertebre3M = new ModelRenderer(this);
			vertebre3M.setRotationPoint(0.0F, 7.1F, 1.5F);
			dosM.addChild(vertebre3M);
			setRotationAngle(vertebre3M, 0.5F, 0.0F, 0.0F);
			vertebre3M.setTextureOffset(172, 52).addBox(-0.74F, -0.4F, -0.2F, 1.48F, 0.8F, 0.9F, 0.0F, false);
			vertebre4M = new ModelRenderer(this);
			vertebre4M.setRotationPoint(0.0F, 9.0F, 1.5F);
			dosM.addChild(vertebre4M);
			setRotationAngle(vertebre4M, 0.5F, 0.0F, 0.0F);
			vertebre4M.setTextureOffset(178, 52).addBox(-0.62F, -0.4F, -0.2F, 1.24F, 0.8F, 0.9F, 0.0F, false);
			capeM = new ModelRenderer(this);
			capeM.setRotationPoint(0.0F, 1.6F, 4.4F);
			armorBody.addChild(capeM);
			setRotationAngle(capeM, 0.1F, 0.0F, 0.0F);
			capeM.setTextureOffset(0, 0).addBox(-4.7F, 0.0F, 0.0F, 9.4F, 17.0F, 0.0F, 0.0F, false);
			griffe0D = new ModelRenderer(this);
			griffe0D.setRotationPoint(-0.4F, 3.2F, -3.7F);
			armorBody.addChild(griffe0D);
			setRotationAngle(griffe0D, 0.0F, 0.1F, 0.75F);
			griffe0D.setTextureOffset(184, 52).addBox(-3.2F, -0.3F, -0.3F, 3.2F, 0.6F, 0.6F, 0.0F, false);
			griffe0G = new ModelRenderer(this);
			griffe0G.setRotationPoint(0.4F, 3.2F, -3.7F);
			armorBody.addChild(griffe0G);
			setRotationAngle(griffe0G, 0.0F, -0.1F, -0.75F);
			griffe0G.setTextureOffset(184, 52).addBox(-0.0F, -0.3F, -0.3F, 3.2F, 0.6F, 0.6F, 0.0F, true);
			griffe1D = new ModelRenderer(this);
			griffe1D.setRotationPoint(-0.7F, 4.4F, -3.7F);
			armorBody.addChild(griffe1D);
			setRotationAngle(griffe1D, 0.0F, 0.1F, 0.55F);
			griffe1D.setTextureOffset(193, 52).addBox(-2.7F, -0.3F, -0.3F, 2.7F, 0.6F, 0.6F, 0.0F, false);
			griffe1G = new ModelRenderer(this);
			griffe1G.setRotationPoint(0.7F, 4.4F, -3.7F);
			armorBody.addChild(griffe1G);
			setRotationAngle(griffe1G, 0.0F, -0.1F, -0.55F);
			griffe1G.setTextureOffset(193, 52).addBox(-0.0F, -0.3F, -0.3F, 2.7F, 0.6F, 0.6F, 0.0F, true);
			griffe2D = new ModelRenderer(this);
			griffe2D.setRotationPoint(-1.0F, 5.6F, -3.7F);
			armorBody.addChild(griffe2D);
			setRotationAngle(griffe2D, 0.0F, 0.1F, 0.35F);
			griffe2D.setTextureOffset(201, 52).addBox(-2.2F, -0.3F, -0.3F, 2.2F, 0.6F, 0.6F, 0.0F, false);
			griffe2G = new ModelRenderer(this);
			griffe2G.setRotationPoint(1.0F, 5.6F, -3.7F);
			armorBody.addChild(griffe2G);
			setRotationAngle(griffe2G, 0.0F, -0.1F, -0.35F);
			griffe2G.setTextureOffset(201, 52).addBox(-0.0F, -0.3F, -0.3F, 2.2F, 0.6F, 0.6F, 0.0F, true);
			armorRightArm = new ModelRenderer(this);
			armorRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
			armorRightArm.setTextureOffset(97, 0).addBox(-3.25F, -2.3F, -2.3F, 4.4F, 7.0F, 4.6F, 0.0F, false);
			armorRightArm.setTextureOffset(28, 18).addBox(-3.45F, 4.4F, -2.55F, 4.9F, 4.8F, 5.1F, 0.0F, false);
			armorRightArm.setTextureOffset(221, 29).addBox(-3.75F, 3.9F, -2.85F, 5.5F, 0.9F, 5.7F, 0.0F, false);
			armorRightArm.setTextureOffset(0, 38).addBox(-3.65F, 8.5F, -2.75F, 5.3F, 0.7F, 5.5F, 0.0F, false);
			armorRightArm.setTextureOffset(23, 38).addBox(-3.3F, 9.2F, -2.4F, 4.6F, 1.3F, 4.8F, 0.0F, false);
			armorRightArm.setTextureOffset(113, 46).addBox(-3.8F, 5.6F, -0.9F, 0.5F, 1.9F, 1.8F, 0.0F, false);
			armorRightArm.setTextureOffset(208, 52).addBox(-4.0F, 6.05F, -0.45F, 0.4F, 1.0F, 0.9F, 0.0F, false);
			coude0D = new ModelRenderer(this);
			coude0D.setRotationPoint(-3.0F, 5.0F, 2.5F);
			armorRightArm.addChild(coude0D);
			setRotationAngle(coude0D, -1.95F, 0.0F, 0.35F);
			coude0D.setTextureOffset(6, 52).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 1.5F, 1.0F, 0.0F, false);
			coude0D.setTextureOffset(212, 52).addBox(-0.32F, -2.4F, -0.32F, 0.64F, 0.9F, 0.64F, 0.0F, false);
			coude0D.setTextureOffset(34, 56).addBox(-0.16F, -3.0F, -0.16F, 0.32F, 0.6F, 0.32F, 0.0F, false);
			coude1D = new ModelRenderer(this);
			coude1D.setRotationPoint(-3.0F, 6.3F, 2.5F);
			armorRightArm.addChild(coude1D);
			setRotationAngle(coude1D, -1.95F, 0.0F, 0.35F);
			coude1D.setTextureOffset(11, 52).addBox(-0.5F, -1.2F, -0.5F, 1.0F, 1.2F, 1.0F, 0.0F, false);
			coude1D.setTextureOffset(216, 52).addBox(-0.32F, -1.92F, -0.32F, 0.64F, 0.72F, 0.64F, 0.0F, false);
			coude1D.setTextureOffset(37, 56).addBox(-0.16F, -2.4F, -0.16F, 0.32F, 0.48F, 0.32F, 0.0F, false);
			coude2D = new ModelRenderer(this);
			coude2D.setRotationPoint(-3.0F, 7.6F, 2.5F);
			armorRightArm.addChild(coude2D);
			setRotationAngle(coude2D, -1.95F, 0.0F, 0.35F);
			coude2D.setTextureOffset(220, 52).addBox(-0.5F, -0.9F, -0.5F, 1.0F, 0.9F, 1.0F, 0.0F, false);
			coude2D.setTextureOffset(225, 52).addBox(-0.32F, -1.44F, -0.32F, 0.64F, 0.54F, 0.64F, 0.0F, false);
			coude2D.setTextureOffset(40, 56).addBox(-0.16F, -1.8F, -0.16F, 0.32F, 0.36F, 0.32F, 0.0F, false);
			epauleD = new ModelRenderer(this);
			epauleD.setRotationPoint(-0.2F, -3.0F, 0.0F);
			armorRightArm.addChild(epauleD);
			setRotationAngle(epauleD, 0.0F, 0.0F, 0.1F);
			epauleD.setTextureOffset(84, 18).addBox(-4.8F, -0.7F, -3.4F, 5.6F, 1.9F, 6.8F, 0.0F, false);
			epauleD.setTextureOffset(43, 38).addBox(-3.6F, -1.4F, -2.6F, 4.0F, 0.9F, 5.2F, 0.0F, false);
			pointeD = new ModelRenderer(this);
			pointeD.setRotationPoint(-4.6F, 0.2F, 0.0F);
			epauleD.addChild(pointeD);
			setRotationAngle(pointeD, 0.0F, 0.0F, 0.42F);
			pointeD.setTextureOffset(63, 38).addBox(-2.4F, -0.7F, -2.7F, 2.6F, 1.3F, 5.4F, 0.0F, false);
			pointeD.setTextureOffset(227, 38).addBox(-3.6F, -0.5F, -1.7F, 1.3F, 0.9F, 3.4F, 0.0F, false);
			pointeD.setTextureOffset(16, 52).addBox(-4.5F, -0.3F, -0.8F, 1.0F, 0.6F, 1.6F, 0.0F, false);
			epaule2D = new ModelRenderer(this);
			epaule2D.setRotationPoint(-2.5F, -1.0F, 0.0F);
			armorRightArm.addChild(epaule2D);
			setRotationAngle(epaule2D, 0.0F, 0.0F, -0.06F);
			epaule2D.setTextureOffset(110, 18).addBox(-1.5F, 0.0F, -3.0F, 2.2F, 2.6F, 6.0F, 0.0F, false);
			epaule3D = new ModelRenderer(this);
			epaule3D.setRotationPoint(-2.5F, 1.4F, 0.0F);
			armorRightArm.addChild(epaule3D);
			epaule3D.setTextureOffset(196, 18).addBox(-1.2F, 0.0F, -2.75F, 1.7F, 2.0F, 5.5F, 0.0F, false);
			armorLeftArm = new ModelRenderer(this);
			armorLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
			armorLeftArm.setTextureOffset(97, 0).addBox(-1.15F, -2.3F, -2.3F, 4.4F, 7.0F, 4.6F, 0.0F, true);
			armorLeftArm.setTextureOffset(28, 18).addBox(-1.45F, 4.4F, -2.55F, 4.9F, 4.8F, 5.1F, 0.0F, true);
			armorLeftArm.setTextureOffset(221, 29).addBox(-1.75F, 3.9F, -2.85F, 5.5F, 0.9F, 5.7F, 0.0F, true);
			armorLeftArm.setTextureOffset(0, 38).addBox(-1.65F, 8.5F, -2.75F, 5.3F, 0.7F, 5.5F, 0.0F, true);
			armorLeftArm.setTextureOffset(23, 38).addBox(-1.3F, 9.2F, -2.4F, 4.6F, 1.3F, 4.8F, 0.0F, true);
			armorLeftArm.setTextureOffset(113, 46).addBox(3.3F, 5.6F, -0.9F, 0.5F, 1.9F, 1.8F, 0.0F, true);
			armorLeftArm.setTextureOffset(208, 52).addBox(3.6F, 6.05F, -0.45F, 0.4F, 1.0F, 0.9F, 0.0F, true);
			coude0G = new ModelRenderer(this);
			coude0G.setRotationPoint(3.0F, 5.0F, 2.5F);
			armorLeftArm.addChild(coude0G);
			setRotationAngle(coude0G, -1.95F, 0.0F, -0.35F);
			coude0G.setTextureOffset(6, 52).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 1.5F, 1.0F, 0.0F, true);
			coude0G.setTextureOffset(212, 52).addBox(-0.32F, -2.4F, -0.32F, 0.64F, 0.9F, 0.64F, 0.0F, true);
			coude0G.setTextureOffset(34, 56).addBox(-0.16F, -3.0F, -0.16F, 0.32F, 0.6F, 0.32F, 0.0F, true);
			coude1G = new ModelRenderer(this);
			coude1G.setRotationPoint(3.0F, 6.3F, 2.5F);
			armorLeftArm.addChild(coude1G);
			setRotationAngle(coude1G, -1.95F, 0.0F, -0.35F);
			coude1G.setTextureOffset(11, 52).addBox(-0.5F, -1.2F, -0.5F, 1.0F, 1.2F, 1.0F, 0.0F, true);
			coude1G.setTextureOffset(216, 52).addBox(-0.32F, -1.92F, -0.32F, 0.64F, 0.72F, 0.64F, 0.0F, true);
			coude1G.setTextureOffset(37, 56).addBox(-0.16F, -2.4F, -0.16F, 0.32F, 0.48F, 0.32F, 0.0F, true);
			coude2G = new ModelRenderer(this);
			coude2G.setRotationPoint(3.0F, 7.6F, 2.5F);
			armorLeftArm.addChild(coude2G);
			setRotationAngle(coude2G, -1.95F, 0.0F, -0.35F);
			coude2G.setTextureOffset(220, 52).addBox(-0.5F, -0.9F, -0.5F, 1.0F, 0.9F, 1.0F, 0.0F, true);
			coude2G.setTextureOffset(225, 52).addBox(-0.32F, -1.44F, -0.32F, 0.64F, 0.54F, 0.64F, 0.0F, true);
			coude2G.setTextureOffset(40, 56).addBox(-0.16F, -1.8F, -0.16F, 0.32F, 0.36F, 0.32F, 0.0F, true);
			epauleG = new ModelRenderer(this);
			epauleG.setRotationPoint(0.2F, -3.0F, 0.0F);
			armorLeftArm.addChild(epauleG);
			setRotationAngle(epauleG, 0.0F, 0.0F, -0.1F);
			epauleG.setTextureOffset(84, 18).addBox(-0.8F, -0.7F, -3.4F, 5.6F, 1.9F, 6.8F, 0.0F, true);
			epauleG.setTextureOffset(43, 38).addBox(-0.4F, -1.4F, -2.6F, 4.0F, 0.9F, 5.2F, 0.0F, true);
			pointeG = new ModelRenderer(this);
			pointeG.setRotationPoint(4.6F, 0.2F, 0.0F);
			epauleG.addChild(pointeG);
			setRotationAngle(pointeG, 0.0F, 0.0F, -0.42F);
			pointeG.setTextureOffset(63, 38).addBox(-0.2F, -0.7F, -2.7F, 2.6F, 1.3F, 5.4F, 0.0F, true);
			pointeG.setTextureOffset(227, 38).addBox(2.3F, -0.5F, -1.7F, 1.3F, 0.9F, 3.4F, 0.0F, true);
			pointeG.setTextureOffset(16, 52).addBox(3.5F, -0.3F, -0.8F, 1.0F, 0.6F, 1.6F, 0.0F, true);
			epaule2G = new ModelRenderer(this);
			epaule2G.setRotationPoint(2.5F, -1.0F, 0.0F);
			armorLeftArm.addChild(epaule2G);
			setRotationAngle(epaule2G, 0.0F, 0.0F, 0.06F);
			epaule2G.setTextureOffset(110, 18).addBox(-0.7F, 0.0F, -3.0F, 2.2F, 2.6F, 6.0F, 0.0F, true);
			epaule3G = new ModelRenderer(this);
			epaule3G.setRotationPoint(2.5F, 1.4F, 0.0F);
			armorLeftArm.addChild(epaule3G);
			epaule3G.setTextureOffset(196, 18).addBox(-0.5F, 0.0F, -2.75F, 1.7F, 2.0F, 5.5F, 0.0F, true);
			armorBelt = new ModelRenderer(this);
			armorBelt.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorBelt.setTextureOffset(212, 18).addBox(-4.6F, 10.3F, -2.8F, 9.2F, 1.5F, 5.6F, 0.0F, false);
			armorBelt.setTextureOffset(23, 52).addBox(-1.6F, 10.0F, -3.4F, 3.2F, 2.1F, 0.8F, 0.0F, false);
			armorBelt.setTextureOffset(229, 52).addBox(-0.8F, 10.4F, -3.75F, 1.6F, 1.3F, 0.5F, 0.0F, false);
			panM = new ModelRenderer(this);
			panM.setRotationPoint(0.0F, 11.8F, -3.2F);
			armorBelt.addChild(panM);
			setRotationAngle(panM, -0.1F, 0.0F, 0.0F);
			panM.setTextureOffset(128, 18).addBox(-1.7F, 0.0F, 0.0F, 3.4F, 8.6F, 0.0F, 0.0F, false);
			rubanD = new ModelRenderer(this);
			rubanD.setRotationPoint(-2.3F, 11.6F, -3.05F);
			armorBelt.addChild(rubanD);
			setRotationAngle(rubanD, -0.06F, 0.0F, 0.06F);
			rubanD.setTextureOffset(49, 18).addBox(-0.6F, 0.0F, 0.0F, 1.2F, 9.4F, 0.0F, 0.0F, false);
			rubanG = new ModelRenderer(this);
			rubanG.setRotationPoint(2.3F, 11.6F, -3.05F);
			armorBelt.addChild(rubanG);
			setRotationAngle(rubanG, -0.06F, 0.0F, -0.06F);
			rubanG.setTextureOffset(49, 18).addBox(-0.6F, 0.0F, 0.0F, 1.2F, 9.4F, 0.0F, 0.0F, true);
			armorRightLeg = new ModelRenderer(this);
			armorRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			armorRightLeg.setTextureOffset(116, 0).addBox(-2.35F, -0.3F, -2.35F, 4.6F, 7.2F, 4.7F, 0.0F, false);
			tassHautD = new ModelRenderer(this);
			tassHautD.setRotationPoint(-2.2F, -1.0F, 0.0F);
			armorRightLeg.addChild(tassHautD);
			setRotationAngle(tassHautD, 0.0F, 0.0F, 0.2F);
			tassHautD.setTextureOffset(136, 18).addBox(-0.8F, 0.0F, -2.9F, 1.0F, 3.0F, 5.8F, 0.0F, false);
			tassBasD = new ModelRenderer(this);
			tassBasD.setRotationPoint(-0.2F, 2.5F, 0.0F);
			tassHautD.addChild(tassBasD);
			setRotationAngle(tassBasD, 0.0F, 0.0F, -0.06F);
			tassBasD.setTextureOffset(0, 29).addBox(-0.8F, 0.0F, -2.6F, 0.9F, 2.8F, 5.2F, 0.0F, false);
			cuisseD = new ModelRenderer(this);
			cuisseD.setRotationPoint(-0.4F, -0.6F, -2.4F);
			armorRightLeg.addChild(cuisseD);
			setRotationAngle(cuisseD, -0.1F, 0.0F, 0.06F);
			cuisseD.setTextureOffset(238, 38).addBox(-1.9F, 0.0F, -0.8F, 2.9F, 3.4F, 0.9F, 0.0F, false);
			armorLeftLeg = new ModelRenderer(this);
			armorLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			armorLeftLeg.setTextureOffset(116, 0).addBox(-2.25F, -0.3F, -2.35F, 4.6F, 7.2F, 4.7F, 0.0F, true);
			tassHautG = new ModelRenderer(this);
			tassHautG.setRotationPoint(2.2F, -1.0F, 0.0F);
			armorLeftLeg.addChild(tassHautG);
			setRotationAngle(tassHautG, 0.0F, 0.0F, -0.2F);
			tassHautG.setTextureOffset(136, 18).addBox(-0.2F, 0.0F, -2.9F, 1.0F, 3.0F, 5.8F, 0.0F, true);
			tassBasG = new ModelRenderer(this);
			tassBasG.setRotationPoint(0.2F, 2.5F, 0.0F);
			tassHautG.addChild(tassBasG);
			setRotationAngle(tassBasG, 0.0F, 0.0F, 0.06F);
			tassBasG.setTextureOffset(0, 29).addBox(-0.1F, 0.0F, -2.6F, 0.9F, 2.8F, 5.2F, 0.0F, true);
			cuisseG = new ModelRenderer(this);
			cuisseG.setRotationPoint(0.4F, -0.6F, -2.4F);
			armorLeftLeg.addChild(cuisseG);
			setRotationAngle(cuisseG, -0.1F, 0.0F, -0.06F);
			cuisseG.setTextureOffset(238, 38).addBox(-1.0F, 0.0F, -0.8F, 2.9F, 3.4F, 0.9F, 0.0F, true);
			armorRightBoot = new ModelRenderer(this);
			armorRightBoot.setRotationPoint(-1.9F, 12.0F, 0.0F);
			armorRightBoot.setTextureOffset(181, 0).addBox(-2.5F, 7.0F, -2.5F, 4.9F, 5.1F, 5.0F, 0.0F, false);
			armorRightBoot.setTextureOffset(247, 38).addBox(-0.45F, 6.8F, -3.05F, 0.9F, 3.9F, 0.8F, 0.0F, false);
			armorRightBoot.setTextureOffset(235, 52).addBox(-1.6F, 7.9F, -2.85F, 3.2F, 0.55F, 0.5F, 0.0F, false);
			armorRightBoot.setTextureOffset(244, 52).addBox(-1.25F, 9.0F, -2.85F, 2.5F, 0.55F, 0.5F, 0.0F, false);
			armorRightBoot.setTextureOffset(14, 29).addBox(-2.75F, 10.9F, -3.5F, 5.3F, 1.25F, 6.2F, 0.0F, false);
			armorRightBoot.setTextureOffset(32, 52).addBox(-2.0F, 11.0F, -4.7F, 3.8F, 1.15F, 1.4F, 0.0F, false);
			armorRightBoot.setTextureOffset(44, 52).addBox(-1.2F, 11.2F, -5.7F, 2.2F, 0.95F, 1.2F, 0.0F, false);
			armorRightBoot.setTextureOffset(251, 52).addBox(-0.5F, 11.4F, -6.5F, 0.8F, 0.7F, 1.0F, 0.0F, false);
			armorRightBoot.setTextureOffset(119, 46).addBox(-2.95F, 8.0F, -0.9F, 0.6F, 1.8F, 1.8F, 0.0F, false);
			armorRightBoot.setTextureOffset(0, 56).addBox(-3.15F, 8.4F, -0.5F, 0.5F, 1.0F, 1.0F, 0.0F, false);
			genouD = new ModelRenderer(this);
			genouD.setRotationPoint(0.0F, 6.9F, -2.3F);
			armorRightBoot.addChild(genouD);
			setRotationAngle(genouD, -0.12F, 0.0F, 0.0F);
			genouD.setTextureOffset(0, 46).addBox(-1.7F, -1.9F, -1.1F, 3.4F, 3.2F, 1.6F, 0.0F, false);
			genouD.setTextureOffset(52, 52).addBox(-1.0F, -1.3F, -1.5F, 2.0F, 2.0F, 0.6F, 0.0F, false);
			genouD.setTextureOffset(4, 56).addBox(-2.1F, -2.4F, -0.7F, 4.2F, 0.6F, 1.3F, 0.0F, false);
			rayon0D = new ModelRenderer(this);
			rayon0D.setRotationPoint(-1.7F, -2.1F, -0.3F);
			genouD.addChild(rayon0D);
			setRotationAngle(rayon0D, 0.0F, 0.0F, -0.45F);
			rayon0D.setTextureOffset(16, 56).addBox(-0.25F, -1.3F, -0.25F, 0.5F, 1.3F, 0.5F, 0.0F, false);
			rayon1D = new ModelRenderer(this);
			rayon1D.setRotationPoint(-0.6F, -2.1F, -0.3F);
			genouD.addChild(rayon1D);
			setRotationAngle(rayon1D, 0.0F, 0.0F, -0.15F);
			rayon1D.setTextureOffset(59, 52).addBox(-0.25F, -1.7F, -0.25F, 0.5F, 1.7F, 0.5F, 0.0F, false);
			rayon2D = new ModelRenderer(this);
			rayon2D.setRotationPoint(0.6F, -2.1F, -0.3F);
			genouD.addChild(rayon2D);
			setRotationAngle(rayon2D, 0.0F, 0.0F, 0.15F);
			rayon2D.setTextureOffset(62, 52).addBox(-0.25F, -1.7F, -0.25F, 0.5F, 1.7F, 0.5F, 0.0F, false);
			rayon3D = new ModelRenderer(this);
			rayon3D.setRotationPoint(1.7F, -2.1F, -0.3F);
			genouD.addChild(rayon3D);
			setRotationAngle(rayon3D, 0.0F, 0.0F, 0.45F);
			rayon3D.setTextureOffset(19, 56).addBox(-0.25F, -1.3F, -0.25F, 0.5F, 1.3F, 0.5F, 0.0F, false);
			eperonD = new ModelRenderer(this);
			eperonD.setRotationPoint(-0.1F, 10.2F, 2.4F);
			armorRightBoot.addChild(eperonD);
			setRotationAngle(eperonD, -1.75F, 0.0F, 0.0F);
			eperonD.setTextureOffset(65, 52).addBox(-0.6F, -1.7F, -0.6F, 1.2F, 1.7F, 1.2F, 0.0F, false);
			eperonD.setTextureOffset(22, 56).addBox(-0.384F, -2.72F, -0.384F, 0.768F, 1.02F, 0.768F, 0.0F, false);
			eperonD.setTextureOffset(27, 56).addBox(-0.192F, -3.4F, -0.192F, 0.384F, 0.68F, 0.384F, 0.0F, false);
			molletD = new ModelRenderer(this);
			molletD.setRotationPoint(-0.1F, 8.2F, 2.4F);
			armorRightBoot.addChild(molletD);
			setRotationAngle(molletD, -1.35F, 0.0F, 0.0F);
			molletD.setTextureOffset(71, 52).addBox(-0.5F, -1.3F, -0.5F, 1.0F, 1.3F, 1.0F, 0.0F, false);
			molletD.setTextureOffset(30, 56).addBox(-0.32F, -2.08F, -0.32F, 0.64F, 0.78F, 0.64F, 0.0F, false);
			molletD.setTextureOffset(43, 56).addBox(-0.16F, -2.6F, -0.16F, 0.32F, 0.52F, 0.32F, 0.0F, false);
			armorLeftBoot = new ModelRenderer(this);
			armorLeftBoot.setRotationPoint(1.9F, 12.0F, 0.0F);
			armorLeftBoot.setTextureOffset(181, 0).addBox(-2.4F, 7.0F, -2.5F, 4.9F, 5.1F, 5.0F, 0.0F, true);
			armorLeftBoot.setTextureOffset(247, 38).addBox(-0.45F, 6.8F, -3.05F, 0.9F, 3.9F, 0.8F, 0.0F, true);
			armorLeftBoot.setTextureOffset(235, 52).addBox(-1.6F, 7.9F, -2.85F, 3.2F, 0.55F, 0.5F, 0.0F, true);
			armorLeftBoot.setTextureOffset(244, 52).addBox(-1.25F, 9.0F, -2.85F, 2.5F, 0.55F, 0.5F, 0.0F, true);
			armorLeftBoot.setTextureOffset(14, 29).addBox(-2.55F, 10.9F, -3.5F, 5.3F, 1.25F, 6.2F, 0.0F, true);
			armorLeftBoot.setTextureOffset(32, 52).addBox(-1.8F, 11.0F, -4.7F, 3.8F, 1.15F, 1.4F, 0.0F, true);
			armorLeftBoot.setTextureOffset(44, 52).addBox(-1.0F, 11.2F, -5.7F, 2.2F, 0.95F, 1.2F, 0.0F, true);
			armorLeftBoot.setTextureOffset(251, 52).addBox(-0.3F, 11.4F, -6.5F, 0.8F, 0.7F, 1.0F, 0.0F, true);
			armorLeftBoot.setTextureOffset(119, 46).addBox(2.35F, 8.0F, -0.9F, 0.6F, 1.8F, 1.8F, 0.0F, true);
			armorLeftBoot.setTextureOffset(0, 56).addBox(2.65F, 8.4F, -0.5F, 0.5F, 1.0F, 1.0F, 0.0F, true);
			genouG = new ModelRenderer(this);
			genouG.setRotationPoint(0.0F, 6.9F, -2.3F);
			armorLeftBoot.addChild(genouG);
			setRotationAngle(genouG, -0.12F, 0.0F, 0.0F);
			genouG.setTextureOffset(0, 46).addBox(-1.7F, -1.9F, -1.1F, 3.4F, 3.2F, 1.6F, 0.0F, true);
			genouG.setTextureOffset(52, 52).addBox(-1.0F, -1.3F, -1.5F, 2.0F, 2.0F, 0.6F, 0.0F, true);
			genouG.setTextureOffset(4, 56).addBox(-2.1F, -2.4F, -0.7F, 4.2F, 0.6F, 1.3F, 0.0F, true);
			rayon0G = new ModelRenderer(this);
			rayon0G.setRotationPoint(1.7F, -2.1F, -0.3F);
			genouG.addChild(rayon0G);
			setRotationAngle(rayon0G, 0.0F, 0.0F, 0.45F);
			rayon0G.setTextureOffset(16, 56).addBox(-0.25F, -1.3F, -0.25F, 0.5F, 1.3F, 0.5F, 0.0F, true);
			rayon1G = new ModelRenderer(this);
			rayon1G.setRotationPoint(0.6F, -2.1F, -0.3F);
			genouG.addChild(rayon1G);
			setRotationAngle(rayon1G, 0.0F, 0.0F, 0.15F);
			rayon1G.setTextureOffset(59, 52).addBox(-0.25F, -1.7F, -0.25F, 0.5F, 1.7F, 0.5F, 0.0F, true);
			rayon2G = new ModelRenderer(this);
			rayon2G.setRotationPoint(-0.6F, -2.1F, -0.3F);
			genouG.addChild(rayon2G);
			setRotationAngle(rayon2G, 0.0F, 0.0F, -0.15F);
			rayon2G.setTextureOffset(62, 52).addBox(-0.25F, -1.7F, -0.25F, 0.5F, 1.7F, 0.5F, 0.0F, true);
			rayon3G = new ModelRenderer(this);
			rayon3G.setRotationPoint(-1.7F, -2.1F, -0.3F);
			genouG.addChild(rayon3G);
			setRotationAngle(rayon3G, 0.0F, 0.0F, -0.45F);
			rayon3G.setTextureOffset(19, 56).addBox(-0.25F, -1.3F, -0.25F, 0.5F, 1.3F, 0.5F, 0.0F, true);
			eperonG = new ModelRenderer(this);
			eperonG.setRotationPoint(0.1F, 10.2F, 2.4F);
			armorLeftBoot.addChild(eperonG);
			setRotationAngle(eperonG, -1.75F, 0.0F, 0.0F);
			eperonG.setTextureOffset(65, 52).addBox(-0.6F, -1.7F, -0.6F, 1.2F, 1.7F, 1.2F, 0.0F, true);
			eperonG.setTextureOffset(22, 56).addBox(-0.384F, -2.72F, -0.384F, 0.768F, 1.02F, 0.768F, 0.0F, true);
			eperonG.setTextureOffset(27, 56).addBox(-0.192F, -3.4F, -0.192F, 0.384F, 0.68F, 0.384F, 0.0F, true);
			molletG = new ModelRenderer(this);
			molletG.setRotationPoint(0.1F, 8.2F, 2.4F);
			armorLeftBoot.addChild(molletG);
			setRotationAngle(molletG, -1.35F, 0.0F, 0.0F);
			molletG.setTextureOffset(71, 52).addBox(-0.5F, -1.3F, -0.5F, 1.0F, 1.3F, 1.0F, 0.0F, true);
			molletG.setTextureOffset(30, 56).addBox(-0.32F, -2.08F, -0.32F, 0.64F, 0.78F, 0.64F, 0.0F, true);
			molletG.setTextureOffset(43, 56).addBox(-0.16F, -2.6F, -0.16F, 0.32F, 0.52F, 0.32F, 0.0F, true);
			vide = new ModelRenderer(this);
		}

		/** La cape se souleve quand on court. */
		void animer(LivingEntity entity) {
			float course = MathHelper.clamp(entity.limbSwingAmount, 0.0F, 1.0F);
			capeM.rotateAngleX = 0.1F + course * 0.6F + MathHelper.sin(entity.ticksExisted * 0.08F) * 0.02F;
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
