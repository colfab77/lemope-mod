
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
				return new int[]{13, 15, 16, 11}[slot.getIndex()] * 150;
			}

			@Override
			public int getDamageReductionAmount(EquipmentSlotType slot) {
				return new int[]{4, 8, 10, 5}[slot.getIndex()];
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
				return Ingredient.fromStacks(new ItemStack(GivrelitheitemItem.block));
			}

			@OnlyIn(Dist.CLIENT)
			@Override
			public String getName() {
				return "givrelithearmure_armor";
			}

			@Override
			public float getToughness() {
				return 5f;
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
				ModeleArmureGivrelithe m = ModeleArmureGivrelithe.get();
				armorModel.bipedHead = m.armorHead;
				armorModel.bipedHeadwear = m.vide;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_givrelithe.png";
			}
		}.setRegistryName("givrelithearmure_armor_helmet"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.CHEST, new Item.Properties().group(EquipementItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				ModeleArmureGivrelithe m = ModeleArmureGivrelithe.get();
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
				return "lemopemodv2:textures/entities/texture_armure_givrelithe.png";
			}
		}.setRegistryName("givrelithearmure_armor_chestplate"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.LEGS, new Item.Properties().group(EquipementItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				ModeleArmureGivrelithe m = ModeleArmureGivrelithe.get();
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
				return "lemopemodv2:textures/entities/texture_armure_givrelithe.png";
			}
		}.setRegistryName("givrelithearmure_armor_leggings"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.FEET, new Item.Properties().group(EquipementItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				ModeleArmureGivrelithe m = ModeleArmureGivrelithe.get();
				armorModel.bipedLeftLeg = m.armorLeftBoot;
				armorModel.bipedRightLeg = m.armorRightBoot;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/texture_armure_givrelithe.png";
			}
		}.setRegistryName("givrelithearmure_armor_boots"));
	}


	/**
	 * Modele de l'armure de givrelithe (genere par outils/givrelithe_oricron/fabriquer.py : ne pas retoucher a la main).
	 */
	public static class ModeleArmureGivrelithe extends EntityModel<Entity> {
		private static ModeleArmureGivrelithe unique;
		private final ModelRenderer armorHead;
		private final ModelRenderer joueD;
		private final ModelRenderer joueG;
		private final ModelRenderer corneD;
		private final ModelRenderer corneBD;
		private final ModelRenderer corneCD;
		private final ModelRenderer corneDD;
		private final ModelRenderer corneG;
		private final ModelRenderer corneBG;
		private final ModelRenderer corneCG;
		private final ModelRenderer corneDG;
		private final ModelRenderer eclat1D;
		private final ModelRenderer taille1D;
		private final ModelRenderer eclatCouronne1G;
		private final ModelRenderer taille1G;
		private final ModelRenderer eclat2D;
		private final ModelRenderer taille2D;
		private final ModelRenderer eclatCouronne2G;
		private final ModelRenderer taille2G;
		private final ModelRenderer eclat3M;
		private final ModelRenderer taille3M;
		private final ModelRenderer armorBody;
		private final ModelRenderer pecD;
		private final ModelRenderer pecG;
		private final ModelRenderer coeurM;
		private final ModelRenderer colD;
		private final ModelRenderer colG;
		private final ModelRenderer panD;
		private final ModelRenderer panG;
		private final ModelRenderer nuqueM;
		private final ModelRenderer capeM;
		private final ModelRenderer eclat4D;
		private final ModelRenderer taille4D;
		private final ModelRenderer dos1G;
		private final ModelRenderer taille4G;
		private final ModelRenderer eclat5D;
		private final ModelRenderer taille5D;
		private final ModelRenderer dos2G;
		private final ModelRenderer taille5G;
		private final ModelRenderer armorRightArm;
		private final ModelRenderer epauleHautD;
		private final ModelRenderer eclat6D;
		private final ModelRenderer taille6D;
		private final ModelRenderer eclat7D;
		private final ModelRenderer taille7D;
		private final ModelRenderer eclat8D;
		private final ModelRenderer taille8D;
		private final ModelRenderer epauleBasD;
		private final ModelRenderer eclat9D;
		private final ModelRenderer taille9D;
		private final ModelRenderer eclat10D;
		private final ModelRenderer taille10D;
		private final ModelRenderer armorLeftArm;
		private final ModelRenderer epauleHautG;
		private final ModelRenderer eclat6G;
		private final ModelRenderer taille6G;
		private final ModelRenderer eclat7G;
		private final ModelRenderer taille7G;
		private final ModelRenderer eclat8G;
		private final ModelRenderer taille8G;
		private final ModelRenderer epauleBasG;
		private final ModelRenderer eclat9G;
		private final ModelRenderer taille9G;
		private final ModelRenderer eclat10G;
		private final ModelRenderer taille10G;
		private final ModelRenderer armorBelt;
		private final ModelRenderer pagneM;
		private final ModelRenderer armorRightLeg;
		private final ModelRenderer tassetteD;
		private final ModelRenderer tassetteAvD;
		private final ModelRenderer genouD;
		private final ModelRenderer eclat11D;
		private final ModelRenderer taille11D;
		private final ModelRenderer armorLeftLeg;
		private final ModelRenderer tassetteG;
		private final ModelRenderer tassetteAvG;
		private final ModelRenderer genouG;
		private final ModelRenderer eclat11G;
		private final ModelRenderer taille11G;
		private final ModelRenderer armorRightBoot;
		private final ModelRenderer eclat12D;
		private final ModelRenderer taille12D;
		private final ModelRenderer armorLeftBoot;
		private final ModelRenderer eclat12G;
		private final ModelRenderer taille12G;
		final ModelRenderer vide;

		/** Un seul modele partage : l'armure est dessinee juste apres avoir ete posee. */
		static ModeleArmureGivrelithe get() {
			if (unique == null)
				unique = new ModeleArmureGivrelithe();
			return unique;
		}

		public ModeleArmureGivrelithe() {
			textureWidth = 128;
			textureHeight = 128;
			armorHead = new ModelRenderer(this);
			armorHead.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorHead.setTextureOffset(21, 0).addBox(-4.6F, -8.7F, -4.6F, 9.2F, 3.4F, 9.2F, 0.0F, false);
			armorHead.setTextureOffset(0, 29).addBox(-4.6F, -5.3F, 0.2F, 9.2F, 5.0F, 4.4F, 0.0F, false);
			armorHead.setTextureOffset(0, 68).addBox(-4.3F, -5.4F, -4.35F, 8.6F, 5.0F, 0.4F, 0.0F, false);
			armorHead.setTextureOffset(0, 16).addBox(-4.9F, -6.4F, -5.0F, 9.8F, 1.3F, 9.9F, 0.0F, false);
			armorHead.setTextureOffset(19, 68).addBox(-0.6F, -6.6F, -5.5F, 1.2F, 4.6F, 1.0F, 0.0F, false);
			armorHead.setTextureOffset(29, 29).addBox(-0.7F, -9.5F, -4.2F, 1.4F, 0.9F, 8.6F, 0.0F, false);
			armorHead.setTextureOffset(85, 75).addBox(-0.9F, -7.4F, -5.55F, 1.8F, 1.8F, 0.7F, 0.0F, false);
			joueD = new ModelRenderer(this);
			joueD.setRotationPoint(-4.7F, -5.2F, -4.8F);
			armorHead.addChild(joueD);
			setRotationAngle(joueD, 0.0F, 0.0F, -0.1F);
			joueD.setTextureOffset(0, 60).addBox(-0.2F, 0.0F, 0.0F, 2.5F, 5.4F, 0.9F, 0.0F, false);
			joueD.setTextureOffset(50, 29).addBox(-0.2F, 0.0F, 0.9F, 0.9F, 4.9F, 4.4F, 0.0F, false);
			joueG = new ModelRenderer(this);
			joueG.setRotationPoint(4.7F, -5.2F, -4.8F);
			armorHead.addChild(joueG);
			setRotationAngle(joueG, 0.0F, 0.0F, 0.1F);
			joueG.setTextureOffset(0, 60).addBox(-2.3F, 0.0F, 0.0F, 2.5F, 5.4F, 0.9F, 0.0F, true);
			joueG.setTextureOffset(50, 29).addBox(-0.7F, 0.0F, 0.9F, 0.9F, 4.9F, 4.4F, 0.0F, true);
			corneD = new ModelRenderer(this);
			corneD.setRotationPoint(-4.6F, -6.6F, -0.6F);
			armorHead.addChild(corneD);
			setRotationAngle(corneD, 0.0F, 0.15F, -1.25F);
			corneD.setTextureOffset(8, 60).addBox(-1.4F, -3.2F, -1.4F, 2.8F, 3.6F, 2.8F, 0.0F, false);
			corneBD = new ModelRenderer(this);
			corneBD.setRotationPoint(0.0F, -2.9F, 0.0F);
			corneD.addChild(corneBD);
			setRotationAngle(corneBD, 0.0F, 0.0F, 0.55F);
			corneBD.setTextureOffset(25, 68).addBox(-0.9F, -3.6F, -0.9F, 1.8F, 3.8F, 1.8F, 0.0F, false);
			corneCD = new ModelRenderer(this);
			corneCD.setRotationPoint(0.0F, -3.3F, 0.0F);
			corneBD.addChild(corneCD);
			setRotationAngle(corneCD, 0.0F, 0.0F, 0.5F);
			corneCD.setTextureOffset(34, 68).addBox(-0.55F, -3.8F, -0.55F, 1.1F, 4.0F, 1.1F, 0.0F, false);
			corneDD = new ModelRenderer(this);
			corneDD.setRotationPoint(0.0F, -3.6F, 0.0F);
			corneCD.addChild(corneDD);
			setRotationAngle(corneDD, 0.0F, 0.0F, 0.3F);
			corneDD.setTextureOffset(114, 68).addBox(-0.3F, -2.6F, -0.3F, 0.6F, 2.8F, 0.6F, 0.0F, false);
			corneG = new ModelRenderer(this);
			corneG.setRotationPoint(4.6F, -6.6F, -0.6F);
			armorHead.addChild(corneG);
			setRotationAngle(corneG, 0.0F, -0.15F, 1.25F);
			corneG.setTextureOffset(8, 60).addBox(-1.4F, -3.2F, -1.4F, 2.8F, 3.6F, 2.8F, 0.0F, true);
			corneBG = new ModelRenderer(this);
			corneBG.setRotationPoint(0.0F, -2.9F, 0.0F);
			corneG.addChild(corneBG);
			setRotationAngle(corneBG, 0.0F, 0.0F, -0.55F);
			corneBG.setTextureOffset(25, 68).addBox(-0.9F, -3.6F, -0.9F, 1.8F, 3.8F, 1.8F, 0.0F, true);
			corneCG = new ModelRenderer(this);
			corneCG.setRotationPoint(0.0F, -3.3F, 0.0F);
			corneBG.addChild(corneCG);
			setRotationAngle(corneCG, 0.0F, 0.0F, -0.5F);
			corneCG.setTextureOffset(34, 68).addBox(-0.55F, -3.8F, -0.55F, 1.1F, 4.0F, 1.1F, 0.0F, true);
			corneDG = new ModelRenderer(this);
			corneDG.setRotationPoint(0.0F, -3.6F, 0.0F);
			corneCG.addChild(corneDG);
			setRotationAngle(corneDG, 0.0F, 0.0F, -0.3F);
			corneDG.setTextureOffset(114, 68).addBox(-0.3F, -2.6F, -0.3F, 0.6F, 2.8F, 0.6F, 0.0F, true);
			eclat1D = new ModelRenderer(this);
			eclat1D.setRotationPoint(-1.9F, -8.2F, -4.0F);
			armorHead.addChild(eclat1D);
			setRotationAngle(eclat1D, 0.12F, 0.0F, -0.16F);
			taille1D = new ModelRenderer(this);
			taille1D.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat1D.addChild(taille1D);
			setRotationAngle(taille1D, 0.0F, 0.7854F, 0.0F);
			taille1D.setTextureOffset(91, 75).addBox(-0.6F, -1.71F, -0.6F, 1.2F, 1.71F, 1.2F, 0.0F, false);
			taille1D.setTextureOffset(97, 75).addBox(-0.432F, -2.964F, -0.432F, 0.864F, 1.254F, 0.864F, 0.0F, false);
			taille1D.setTextureOffset(53, 80).addBox(-0.24F, -3.8F, -0.24F, 0.48F, 0.836F, 0.48F, 0.0F, false);
			eclatCouronne1G = new ModelRenderer(this);
			eclatCouronne1G.setRotationPoint(1.9F, -8.2F, -4.0F);
			armorHead.addChild(eclatCouronne1G);
			setRotationAngle(eclatCouronne1G, 0.12F, 0.0F, 0.16F);
			taille1G = new ModelRenderer(this);
			taille1G.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclatCouronne1G.addChild(taille1G);
			setRotationAngle(taille1G, 0.0F, -0.7854F, 0.0F);
			taille1G.setTextureOffset(91, 75).addBox(-0.6F, -1.71F, -0.6F, 1.2F, 1.71F, 1.2F, 0.0F, true);
			taille1G.setTextureOffset(97, 75).addBox(-0.432F, -2.964F, -0.432F, 0.864F, 1.254F, 0.864F, 0.0F, true);
			taille1G.setTextureOffset(53, 80).addBox(-0.24F, -3.8F, -0.24F, 0.48F, 0.836F, 0.48F, 0.0F, true);
			eclat2D = new ModelRenderer(this);
			eclat2D.setRotationPoint(-3.7F, -8.0F, -3.6F);
			armorHead.addChild(eclat2D);
			setRotationAngle(eclat2D, 0.1F, 0.0F, -0.42F);
			taille2D = new ModelRenderer(this);
			taille2D.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat2D.addChild(taille2D);
			setRotationAngle(taille2D, 0.0F, 0.7854F, 0.0F);
			taille2D.setTextureOffset(102, 75).addBox(-0.55F, -1.35F, -0.55F, 1.1F, 1.35F, 1.1F, 0.0F, false);
			taille2D.setTextureOffset(56, 80).addBox(-0.396F, -2.34F, -0.396F, 0.792F, 0.99F, 0.792F, 0.0F, false);
			taille2D.setTextureOffset(61, 80).addBox(-0.22F, -3.0F, -0.22F, 0.44F, 0.66F, 0.44F, 0.0F, false);
			eclatCouronne2G = new ModelRenderer(this);
			eclatCouronne2G.setRotationPoint(3.7F, -8.0F, -3.6F);
			armorHead.addChild(eclatCouronne2G);
			setRotationAngle(eclatCouronne2G, 0.1F, 0.0F, 0.42F);
			taille2G = new ModelRenderer(this);
			taille2G.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclatCouronne2G.addChild(taille2G);
			setRotationAngle(taille2G, 0.0F, -0.7854F, 0.0F);
			taille2G.setTextureOffset(102, 75).addBox(-0.55F, -1.35F, -0.55F, 1.1F, 1.35F, 1.1F, 0.0F, true);
			taille2G.setTextureOffset(56, 80).addBox(-0.396F, -2.34F, -0.396F, 0.792F, 0.99F, 0.792F, 0.0F, true);
			taille2G.setTextureOffset(61, 80).addBox(-0.22F, -3.0F, -0.22F, 0.44F, 0.66F, 0.44F, 0.0F, true);
			eclat3M = new ModelRenderer(this);
			eclat3M.setRotationPoint(0.0F, -8.6F, -4.3F);
			armorHead.addChild(eclat3M);
			setRotationAngle(eclat3M, 0.1F, 0.0F, 0.0F);
			taille3M = new ModelRenderer(this);
			taille3M.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat3M.addChild(taille3M);
			setRotationAngle(taille3M, 0.0F, 0.7854F, 0.0F);
			taille3M.setTextureOffset(118, 68).addBox(-0.75F, -2.43F, -0.75F, 1.5F, 2.43F, 1.5F, 0.0F, false);
			taille3M.setTextureOffset(108, 75).addBox(-0.54F, -4.212F, -0.54F, 1.08F, 1.782F, 1.08F, 0.0F, false);
			taille3M.setTextureOffset(64, 80).addBox(-0.3F, -5.4F, -0.3F, 0.6F, 1.188F, 0.6F, 0.0F, false);
			armorBody = new ModelRenderer(this);
			armorBody.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorBody.setTextureOffset(59, 0).addBox(-4.6F, -0.3F, -2.8F, 9.2F, 7.0F, 5.6F, 0.0F, false);
			armorBody.setTextureOffset(21, 60).addBox(-4.3F, 6.7F, -2.5F, 8.6F, 1.6F, 5.0F, 0.0F, false);
			armorBody.setTextureOffset(50, 60).addBox(-4.1F, 8.3F, -2.4F, 8.2F, 1.5F, 4.8F, 0.0F, false);
			armorBody.setTextureOffset(97, 40).addBox(-3.4F, -1.0F, -3.0F, 6.8F, 1.2F, 6.0F, 0.0F, false);
			pecD = new ModelRenderer(this);
			pecD.setRotationPoint(0.0F, 1.0F, -3.0F);
			armorBody.addChild(pecD);
			setRotationAngle(pecD, 0.0F, 0.2F, 0.1F);
			pecD.setTextureOffset(40, 68).addBox(-4.4F, 0.0F, -0.8F, 4.4F, 4.6F, 1.2F, 0.0F, false);
			pecG = new ModelRenderer(this);
			pecG.setRotationPoint(0.0F, 1.0F, -3.0F);
			armorBody.addChild(pecG);
			setRotationAngle(pecG, 0.0F, -0.2F, -0.1F);
			pecG.setTextureOffset(40, 68).addBox(-0.0F, 0.0F, -0.8F, 4.4F, 4.6F, 1.2F, 0.0F, true);
			coeurM = new ModelRenderer(this);
			coeurM.setRotationPoint(0.0F, 3.4F, -3.9F);
			armorBody.addChild(coeurM);
			setRotationAngle(coeurM, 0.0F, 0.0F, 0.7854F);
			coeurM.setTextureOffset(71, 68).addBox(-1.7F, -1.7F, -0.3F, 3.4F, 3.4F, 0.8F, 0.0F, false);
			coeurM.setTextureOffset(0, 75).addBox(-1.2F, -1.2F, -0.8F, 2.4F, 2.4F, 0.8F, 0.0F, false);
			colD = new ModelRenderer(this);
			colD.setRotationPoint(-2.2F, -0.2F, 0.0F);
			armorBody.addChild(colD);
			setRotationAngle(colD, 0.0F, 0.0F, -0.18F);
			colD.setTextureOffset(41, 16).addBox(-3.2F, -1.9F, -4.1F, 4.0F, 3.4F, 8.6F, 0.0F, false);
			colD.setTextureOffset(81, 68).addBox(-1.6F, -2.5F, -4.5F, 2.6F, 2.6F, 2.4F, 0.0F, false);
			colG = new ModelRenderer(this);
			colG.setRotationPoint(2.2F, -0.2F, 0.0F);
			armorBody.addChild(colG);
			setRotationAngle(colG, 0.0F, 0.0F, 0.18F);
			colG.setTextureOffset(41, 16).addBox(-0.8F, -1.9F, -4.1F, 4.0F, 3.4F, 8.6F, 0.0F, true);
			colG.setTextureOffset(81, 68).addBox(-1.0F, -2.5F, -4.5F, 2.6F, 2.6F, 2.4F, 0.0F, true);
			panD = new ModelRenderer(this);
			panD.setRotationPoint(-3.6F, 0.6F, -3.5F);
			armorBody.addChild(panD);
			setRotationAngle(panD, -0.1F, 0.0F, 0.1F);
			panD.setTextureOffset(92, 68).addBox(-1.6F, 0.0F, 0.0F, 2.8F, 5.0F, 0.0F, 0.0F, false);
			panG = new ModelRenderer(this);
			panG.setRotationPoint(3.6F, 0.6F, -3.5F);
			armorBody.addChild(panG);
			setRotationAngle(panG, -0.1F, 0.0F, -0.1F);
			panG.setTextureOffset(92, 68).addBox(-1.2F, 0.0F, 0.0F, 2.8F, 5.0F, 0.0F, 0.0F, true);
			nuqueM = new ModelRenderer(this);
			nuqueM.setRotationPoint(0.0F, -0.4F, 2.6F);
			armorBody.addChild(nuqueM);
			setRotationAngle(nuqueM, 0.18F, 0.0F, 0.0F);
			nuqueM.setTextureOffset(0, 51).addBox(-5.2F, -1.8F, 0.0F, 10.4F, 5.4F, 1.9F, 0.0F, false);
			capeM = new ModelRenderer(this);
			capeM.setRotationPoint(0.0F, 2.0F, 3.9F);
			armorBody.addChild(capeM);
			setRotationAngle(capeM, 0.1F, 0.0F, 0.0F);
			capeM.setTextureOffset(0, 0).addBox(-4.9F, 0.0F, 0.0F, 9.8F, 15.0F, 0.0F, 0.0F, false);
			eclat4D = new ModelRenderer(this);
			eclat4D.setRotationPoint(-1.9F, 2.4F, 3.4F);
			armorBody.addChild(eclat4D);
			setRotationAngle(eclat4D, -0.75F, 0.0F, -0.45F);
			taille4D = new ModelRenderer(this);
			taille4D.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat4D.addChild(taille4D);
			setRotationAngle(taille4D, 0.0F, 0.7854F, 0.0F);
			taille4D.setTextureOffset(99, 68).addBox(-0.75F, -2.88F, -0.75F, 1.5F, 2.88F, 1.5F, 0.0F, false);
			taille4D.setTextureOffset(8, 75).addBox(-0.54F, -4.992F, -0.54F, 1.08F, 2.112F, 1.08F, 0.0F, false);
			taille4D.setTextureOffset(114, 75).addBox(-0.3F, -6.4F, -0.3F, 0.6F, 1.408F, 0.6F, 0.0F, false);
			dos1G = new ModelRenderer(this);
			dos1G.setRotationPoint(1.9F, 2.4F, 3.4F);
			armorBody.addChild(dos1G);
			setRotationAngle(dos1G, -0.75F, 0.0F, 0.45F);
			taille4G = new ModelRenderer(this);
			taille4G.setRotationPoint(0.0F, 0.0F, 0.0F);
			dos1G.addChild(taille4G);
			setRotationAngle(taille4G, 0.0F, -0.7854F, 0.0F);
			taille4G.setTextureOffset(99, 68).addBox(-0.75F, -2.88F, -0.75F, 1.5F, 2.88F, 1.5F, 0.0F, true);
			taille4G.setTextureOffset(8, 75).addBox(-0.54F, -4.992F, -0.54F, 1.08F, 2.112F, 1.08F, 0.0F, true);
			taille4G.setTextureOffset(114, 75).addBox(-0.3F, -6.4F, -0.3F, 0.6F, 1.408F, 0.6F, 0.0F, true);
			eclat5D = new ModelRenderer(this);
			eclat5D.setRotationPoint(-1.6F, 5.0F, 3.4F);
			armorBody.addChild(eclat5D);
			setRotationAngle(eclat5D, -1.0F, 0.0F, -0.75F);
			taille5D = new ModelRenderer(this);
			taille5D.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat5D.addChild(taille5D);
			setRotationAngle(taille5D, 0.0F, 0.7854F, 0.0F);
			taille5D.setTextureOffset(14, 75).addBox(-0.6F, -2.07F, -0.6F, 1.2F, 2.07F, 1.2F, 0.0F, false);
			taille5D.setTextureOffset(118, 75).addBox(-0.432F, -3.588F, -0.432F, 0.864F, 1.518F, 0.864F, 0.0F, false);
			taille5D.setTextureOffset(68, 80).addBox(-0.24F, -4.6F, -0.24F, 0.48F, 1.012F, 0.48F, 0.0F, false);
			dos2G = new ModelRenderer(this);
			dos2G.setRotationPoint(1.6F, 5.0F, 3.4F);
			armorBody.addChild(dos2G);
			setRotationAngle(dos2G, -1.0F, 0.0F, 0.75F);
			taille5G = new ModelRenderer(this);
			taille5G.setRotationPoint(0.0F, 0.0F, 0.0F);
			dos2G.addChild(taille5G);
			setRotationAngle(taille5G, 0.0F, -0.7854F, 0.0F);
			taille5G.setTextureOffset(14, 75).addBox(-0.6F, -2.07F, -0.6F, 1.2F, 2.07F, 1.2F, 0.0F, true);
			taille5G.setTextureOffset(118, 75).addBox(-0.432F, -3.588F, -0.432F, 0.864F, 1.518F, 0.864F, 0.0F, true);
			taille5G.setTextureOffset(68, 80).addBox(-0.24F, -4.6F, -0.24F, 0.48F, 1.012F, 0.48F, 0.0F, true);
			armorRightArm = new ModelRenderer(this);
			armorRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
			armorRightArm.setTextureOffset(62, 29).addBox(-3.4F, -2.4F, -2.5F, 4.6F, 4.2F, 5.0F, 0.0F, false);
			armorRightArm.setTextureOffset(83, 29).addBox(-3.5F, 4.6F, -2.6F, 5.0F, 4.6F, 5.2F, 0.0F, false);
			armorRightArm.setTextureOffset(77, 60).addBox(-3.8F, 4.1F, -2.9F, 5.6F, 1.0F, 5.8F, 0.0F, false);
			armorRightArm.setTextureOffset(101, 60).addBox(-3.3F, 9.0F, -2.4F, 4.6F, 1.4F, 4.8F, 0.0F, false);
			epauleHautD = new ModelRenderer(this);
			epauleHautD.setRotationPoint(-0.6F, -3.2F, 0.0F);
			armorRightArm.addChild(epauleHautD);
			setRotationAngle(epauleHautD, 0.0F, 0.0F, -0.32F);
			epauleHautD.setTextureOffset(0, 40).addBox(-5.0F, -0.8F, -3.5F, 6.0F, 2.2F, 7.0F, 0.0F, false);
			epauleHautD.setTextureOffset(49, 40).addBox(-5.4F, 1.1F, -3.7F, 6.2F, 0.7F, 7.4F, 0.0F, false);
			eclat6D = new ModelRenderer(this);
			eclat6D.setRotationPoint(-3.6F, -0.5F, -1.6F);
			epauleHautD.addChild(eclat6D);
			setRotationAngle(eclat6D, 0.3F, 0.0F, -0.4F);
			taille6D = new ModelRenderer(this);
			taille6D.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat6D.addChild(taille6D);
			setRotationAngle(taille6D, 0.0F, 0.7854F, 0.0F);
			taille6D.setTextureOffset(106, 68).addBox(-0.85F, -2.52F, -0.85F, 1.7F, 2.52F, 1.7F, 0.0F, false);
			taille6D.setTextureOffset(20, 75).addBox(-0.612F, -4.368F, -0.612F, 1.224F, 1.848F, 1.224F, 0.0F, false);
			taille6D.setTextureOffset(71, 80).addBox(-0.34F, -5.6F, -0.34F, 0.68F, 1.232F, 0.68F, 0.0F, false);
			eclat7D = new ModelRenderer(this);
			eclat7D.setRotationPoint(-2.2F, -0.5F, 0.6F);
			epauleHautD.addChild(eclat7D);
			setRotationAngle(eclat7D, -0.1F, 0.0F, -0.12F);
			taille7D = new ModelRenderer(this);
			taille7D.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat7D.addChild(taille7D);
			setRotationAngle(taille7D, 0.0F, 0.7854F, 0.0F);
			taille7D.setTextureOffset(53, 68).addBox(-1.0F, -3.33F, -1.0F, 2.0F, 3.33F, 2.0F, 0.0F, false);
			taille7D.setTextureOffset(26, 75).addBox(-0.72F, -5.772F, -0.72F, 1.44F, 2.442F, 1.44F, 0.0F, false);
			taille7D.setTextureOffset(123, 75).addBox(-0.4F, -7.4F, -0.4F, 0.8F, 1.628F, 0.8F, 0.0F, false);
			eclat8D = new ModelRenderer(this);
			eclat8D.setRotationPoint(-4.2F, -0.4F, 1.9F);
			epauleHautD.addChild(eclat8D);
			setRotationAngle(eclat8D, -0.35F, 0.0F, -0.62F);
			taille8D = new ModelRenderer(this);
			taille8D.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat8D.addChild(taille8D);
			setRotationAngle(taille8D, 0.0F, 0.7854F, 0.0F);
			taille8D.setTextureOffset(33, 75).addBox(-0.75F, -2.16F, -0.75F, 1.5F, 2.16F, 1.5F, 0.0F, false);
			taille8D.setTextureOffset(0, 80).addBox(-0.54F, -3.744F, -0.54F, 1.08F, 1.584F, 1.08F, 0.0F, false);
			taille8D.setTextureOffset(75, 80).addBox(-0.3F, -4.8F, -0.3F, 0.6F, 1.056F, 0.6F, 0.0F, false);
			epauleBasD = new ModelRenderer(this);
			epauleBasD.setRotationPoint(-2.6F, -0.6F, 0.0F);
			armorRightArm.addChild(epauleBasD);
			setRotationAngle(epauleBasD, 0.0F, 0.0F, -0.14F);
			epauleBasD.setTextureOffset(78, 40).addBox(-2.0F, 0.0F, -3.1F, 2.8F, 2.8F, 6.2F, 0.0F, false);
			epauleBasD.setTextureOffset(26, 51).addBox(-2.3F, 2.5F, -3.3F, 1.2F, 0.6F, 6.6F, 0.0F, false);
			eclat9D = new ModelRenderer(this);
			eclat9D.setRotationPoint(-3.6F, 6.2F, 0.0F);
			armorRightArm.addChild(eclat9D);
			setRotationAngle(eclat9D, 0.0F, 0.0F, -0.42F);
			taille9D = new ModelRenderer(this);
			taille9D.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat9D.addChild(taille9D);
			setRotationAngle(taille9D, 0.0F, 0.7854F, 0.0F);
			taille9D.setTextureOffset(40, 75).addBox(-0.75F, -2.25F, -0.75F, 1.5F, 2.25F, 1.5F, 0.0F, false);
			taille9D.setTextureOffset(6, 80).addBox(-0.54F, -3.9F, -0.54F, 1.08F, 1.65F, 1.08F, 0.0F, false);
			taille9D.setTextureOffset(79, 80).addBox(-0.3F, -5.0F, -0.3F, 0.6F, 1.1F, 0.6F, 0.0F, false);
			eclat10D = new ModelRenderer(this);
			eclat10D.setRotationPoint(-3.6F, 8.2F, 0.0F);
			armorRightArm.addChild(eclat10D);
			setRotationAngle(eclat10D, 0.0F, 0.0F, -0.62F);
			taille10D = new ModelRenderer(this);
			taille10D.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat10D.addChild(taille10D);
			setRotationAngle(taille10D, 0.0F, 0.7854F, 0.0F);
			taille10D.setTextureOffset(12, 80).addBox(-0.6F, -1.62F, -0.6F, 1.2F, 1.62F, 1.2F, 0.0F, false);
			taille10D.setTextureOffset(18, 80).addBox(-0.432F, -2.808F, -0.432F, 0.864F, 1.188F, 0.864F, 0.0F, false);
			taille10D.setTextureOffset(83, 80).addBox(-0.24F, -3.6F, -0.24F, 0.48F, 0.792F, 0.48F, 0.0F, false);
			armorLeftArm = new ModelRenderer(this);
			armorLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
			armorLeftArm.setTextureOffset(62, 29).addBox(-1.2F, -2.4F, -2.5F, 4.6F, 4.2F, 5.0F, 0.0F, true);
			armorLeftArm.setTextureOffset(83, 29).addBox(-1.5F, 4.6F, -2.6F, 5.0F, 4.6F, 5.2F, 0.0F, true);
			armorLeftArm.setTextureOffset(77, 60).addBox(-1.8F, 4.1F, -2.9F, 5.6F, 1.0F, 5.8F, 0.0F, true);
			armorLeftArm.setTextureOffset(101, 60).addBox(-1.3F, 9.0F, -2.4F, 4.6F, 1.4F, 4.8F, 0.0F, true);
			epauleHautG = new ModelRenderer(this);
			epauleHautG.setRotationPoint(0.6F, -3.2F, 0.0F);
			armorLeftArm.addChild(epauleHautG);
			setRotationAngle(epauleHautG, 0.0F, 0.0F, 0.32F);
			epauleHautG.setTextureOffset(0, 40).addBox(-1.0F, -0.8F, -3.5F, 6.0F, 2.2F, 7.0F, 0.0F, true);
			epauleHautG.setTextureOffset(49, 40).addBox(-0.8F, 1.1F, -3.7F, 6.2F, 0.7F, 7.4F, 0.0F, true);
			eclat6G = new ModelRenderer(this);
			eclat6G.setRotationPoint(3.6F, -0.5F, -1.6F);
			epauleHautG.addChild(eclat6G);
			setRotationAngle(eclat6G, 0.3F, 0.0F, 0.4F);
			taille6G = new ModelRenderer(this);
			taille6G.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat6G.addChild(taille6G);
			setRotationAngle(taille6G, 0.0F, -0.7854F, 0.0F);
			taille6G.setTextureOffset(106, 68).addBox(-0.85F, -2.52F, -0.85F, 1.7F, 2.52F, 1.7F, 0.0F, true);
			taille6G.setTextureOffset(20, 75).addBox(-0.612F, -4.368F, -0.612F, 1.224F, 1.848F, 1.224F, 0.0F, true);
			taille6G.setTextureOffset(71, 80).addBox(-0.34F, -5.6F, -0.34F, 0.68F, 1.232F, 0.68F, 0.0F, true);
			eclat7G = new ModelRenderer(this);
			eclat7G.setRotationPoint(2.2F, -0.5F, 0.6F);
			epauleHautG.addChild(eclat7G);
			setRotationAngle(eclat7G, -0.1F, 0.0F, 0.12F);
			taille7G = new ModelRenderer(this);
			taille7G.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat7G.addChild(taille7G);
			setRotationAngle(taille7G, 0.0F, -0.7854F, 0.0F);
			taille7G.setTextureOffset(53, 68).addBox(-1.0F, -3.33F, -1.0F, 2.0F, 3.33F, 2.0F, 0.0F, true);
			taille7G.setTextureOffset(26, 75).addBox(-0.72F, -5.772F, -0.72F, 1.44F, 2.442F, 1.44F, 0.0F, true);
			taille7G.setTextureOffset(123, 75).addBox(-0.4F, -7.4F, -0.4F, 0.8F, 1.628F, 0.8F, 0.0F, true);
			eclat8G = new ModelRenderer(this);
			eclat8G.setRotationPoint(4.2F, -0.4F, 1.9F);
			epauleHautG.addChild(eclat8G);
			setRotationAngle(eclat8G, -0.35F, 0.0F, 0.62F);
			taille8G = new ModelRenderer(this);
			taille8G.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat8G.addChild(taille8G);
			setRotationAngle(taille8G, 0.0F, -0.7854F, 0.0F);
			taille8G.setTextureOffset(33, 75).addBox(-0.75F, -2.16F, -0.75F, 1.5F, 2.16F, 1.5F, 0.0F, true);
			taille8G.setTextureOffset(0, 80).addBox(-0.54F, -3.744F, -0.54F, 1.08F, 1.584F, 1.08F, 0.0F, true);
			taille8G.setTextureOffset(75, 80).addBox(-0.3F, -4.8F, -0.3F, 0.6F, 1.056F, 0.6F, 0.0F, true);
			epauleBasG = new ModelRenderer(this);
			epauleBasG.setRotationPoint(2.6F, -0.6F, 0.0F);
			armorLeftArm.addChild(epauleBasG);
			setRotationAngle(epauleBasG, 0.0F, 0.0F, 0.14F);
			epauleBasG.setTextureOffset(78, 40).addBox(-0.8F, 0.0F, -3.1F, 2.8F, 2.8F, 6.2F, 0.0F, true);
			epauleBasG.setTextureOffset(26, 51).addBox(1.1F, 2.5F, -3.3F, 1.2F, 0.6F, 6.6F, 0.0F, true);
			eclat9G = new ModelRenderer(this);
			eclat9G.setRotationPoint(3.6F, 6.2F, 0.0F);
			armorLeftArm.addChild(eclat9G);
			setRotationAngle(eclat9G, 0.0F, 0.0F, 0.42F);
			taille9G = new ModelRenderer(this);
			taille9G.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat9G.addChild(taille9G);
			setRotationAngle(taille9G, 0.0F, -0.7854F, 0.0F);
			taille9G.setTextureOffset(40, 75).addBox(-0.75F, -2.25F, -0.75F, 1.5F, 2.25F, 1.5F, 0.0F, true);
			taille9G.setTextureOffset(6, 80).addBox(-0.54F, -3.9F, -0.54F, 1.08F, 1.65F, 1.08F, 0.0F, true);
			taille9G.setTextureOffset(79, 80).addBox(-0.3F, -5.0F, -0.3F, 0.6F, 1.1F, 0.6F, 0.0F, true);
			eclat10G = new ModelRenderer(this);
			eclat10G.setRotationPoint(3.6F, 8.2F, 0.0F);
			armorLeftArm.addChild(eclat10G);
			setRotationAngle(eclat10G, 0.0F, 0.0F, 0.62F);
			taille10G = new ModelRenderer(this);
			taille10G.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat10G.addChild(taille10G);
			setRotationAngle(taille10G, 0.0F, -0.7854F, 0.0F);
			taille10G.setTextureOffset(12, 80).addBox(-0.6F, -1.62F, -0.6F, 1.2F, 1.62F, 1.2F, 0.0F, true);
			taille10G.setTextureOffset(18, 80).addBox(-0.432F, -2.808F, -0.432F, 0.864F, 1.188F, 0.864F, 0.0F, true);
			taille10G.setTextureOffset(83, 80).addBox(-0.24F, -3.6F, -0.24F, 0.48F, 0.792F, 0.48F, 0.0F, true);
			armorBelt = new ModelRenderer(this);
			armorBelt.setRotationPoint(0.0F, 0.0F, 0.0F);
			armorBelt.setTextureOffset(43, 51).addBox(-4.7F, 9.5F, -2.8F, 9.4F, 1.9F, 5.6F, 0.0F, false);
			armorBelt.setTextureOffset(47, 75).addBox(-1.4F, 9.1F, -3.5F, 2.8F, 2.7F, 0.8F, 0.0F, false);
			armorBelt.setTextureOffset(86, 80).addBox(-0.8F, 9.7F, -3.8F, 1.6F, 1.5F, 0.5F, 0.0F, false);
			pagneM = new ModelRenderer(this);
			pagneM.setRotationPoint(0.0F, 11.2F, -3.05F);
			armorBelt.addChild(pagneM);
			setRotationAngle(pagneM, -0.06F, 0.0F, 0.0F);
			pagneM.setTextureOffset(74, 51).addBox(-1.9F, 0.0F, 0.0F, 3.8F, 7.2F, 0.0F, 0.0F, false);
			armorRightLeg = new ModelRenderer(this);
			armorRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
			armorRightLeg.setTextureOffset(68, 16).addBox(-2.45F, -0.3F, -2.45F, 4.8F, 5.4F, 4.9F, 0.0F, false);
			armorRightLeg.setTextureOffset(83, 51).addBox(-2.35F, 5.1F, -2.35F, 4.6F, 3.2F, 4.7F, 0.0F, false);
			tassetteD = new ModelRenderer(this);
			tassetteD.setRotationPoint(-2.3F, -1.2F, 0.0F);
			armorRightLeg.addChild(tassetteD);
			setRotationAngle(tassetteD, 0.0F, 0.0F, 0.17F);
			tassetteD.setTextureOffset(89, 16).addBox(-0.7F, 0.0F, -2.9F, 1.1F, 5.2F, 5.8F, 0.0F, false);
			tassetteAvD = new ModelRenderer(this);
			tassetteAvD.setRotationPoint(-0.6F, -0.9F, -2.7F);
			armorRightLeg.addChild(tassetteAvD);
			setRotationAngle(tassetteAvD, -0.1F, 0.0F, 0.05F);
			tassetteAvD.setTextureOffset(62, 68).addBox(-1.9F, 0.0F, -0.7F, 3.0F, 4.6F, 0.9F, 0.0F, false);
			genouD = new ModelRenderer(this);
			genouD.setRotationPoint(0.0F, 5.0F, -2.6F);
			armorRightLeg.addChild(genouD);
			setRotationAngle(genouD, -0.1F, 0.0F, 0.7854F);
			genouD.setTextureOffset(56, 75).addBox(-1.35F, -1.35F, -0.8F, 2.7F, 2.7F, 1.2F, 0.0F, false);
			eclat11D = new ModelRenderer(this);
			eclat11D.setRotationPoint(0.0F, 5.0F, -3.0F);
			armorRightLeg.addChild(eclat11D);
			setRotationAngle(eclat11D, 0.62F, 0.0F, 0.0F);
			taille11D = new ModelRenderer(this);
			taille11D.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat11D.addChild(taille11D);
			setRotationAngle(taille11D, 0.0F, 0.7854F, 0.0F);
			taille11D.setTextureOffset(23, 80).addBox(-0.6F, -1.35F, -0.6F, 1.2F, 1.35F, 1.2F, 0.0F, false);
			taille11D.setTextureOffset(92, 80).addBox(-0.432F, -2.34F, -0.432F, 0.864F, 0.99F, 0.864F, 0.0F, false);
			taille11D.setTextureOffset(97, 80).addBox(-0.24F, -3.0F, -0.24F, 0.48F, 0.66F, 0.48F, 0.0F, false);
			armorLeftLeg = new ModelRenderer(this);
			armorLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
			armorLeftLeg.setTextureOffset(68, 16).addBox(-2.35F, -0.3F, -2.45F, 4.8F, 5.4F, 4.9F, 0.0F, true);
			armorLeftLeg.setTextureOffset(83, 51).addBox(-2.25F, 5.1F, -2.35F, 4.6F, 3.2F, 4.7F, 0.0F, true);
			tassetteG = new ModelRenderer(this);
			tassetteG.setRotationPoint(2.3F, -1.2F, 0.0F);
			armorLeftLeg.addChild(tassetteG);
			setRotationAngle(tassetteG, 0.0F, 0.0F, -0.17F);
			tassetteG.setTextureOffset(89, 16).addBox(-0.4F, 0.0F, -2.9F, 1.1F, 5.2F, 5.8F, 0.0F, true);
			tassetteAvG = new ModelRenderer(this);
			tassetteAvG.setRotationPoint(0.6F, -0.9F, -2.7F);
			armorLeftLeg.addChild(tassetteAvG);
			setRotationAngle(tassetteAvG, -0.1F, 0.0F, -0.05F);
			tassetteAvG.setTextureOffset(62, 68).addBox(-1.1F, 0.0F, -0.7F, 3.0F, 4.6F, 0.9F, 0.0F, true);
			genouG = new ModelRenderer(this);
			genouG.setRotationPoint(0.0F, 5.0F, -2.6F);
			armorLeftLeg.addChild(genouG);
			setRotationAngle(genouG, -0.1F, 0.0F, -0.7854F);
			genouG.setTextureOffset(56, 75).addBox(-1.35F, -1.35F, -0.8F, 2.7F, 2.7F, 1.2F, 0.0F, true);
			eclat11G = new ModelRenderer(this);
			eclat11G.setRotationPoint(0.0F, 5.0F, -3.0F);
			armorLeftLeg.addChild(eclat11G);
			setRotationAngle(eclat11G, 0.62F, 0.0F, 0.0F);
			taille11G = new ModelRenderer(this);
			taille11G.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat11G.addChild(taille11G);
			setRotationAngle(taille11G, 0.0F, -0.7854F, 0.0F);
			taille11G.setTextureOffset(23, 80).addBox(-0.6F, -1.35F, -0.6F, 1.2F, 1.35F, 1.2F, 0.0F, true);
			taille11G.setTextureOffset(92, 80).addBox(-0.432F, -2.34F, -0.432F, 0.864F, 0.99F, 0.864F, 0.0F, true);
			taille11G.setTextureOffset(97, 80).addBox(-0.24F, -3.0F, -0.24F, 0.48F, 0.66F, 0.48F, 0.0F, true);
			armorRightBoot = new ModelRenderer(this);
			armorRightBoot.setRotationPoint(-1.9F, 12.0F, 0.0F);
			armorRightBoot.setTextureOffset(27, 40).addBox(-2.6F, 7.4F, -2.6F, 5.1F, 4.7F, 5.2F, 0.0F, false);
			armorRightBoot.setTextureOffset(103, 51).addBox(-2.9F, 6.6F, -2.9F, 5.7F, 1.7F, 5.8F, 0.0F, false);
			armorRightBoot.setTextureOffset(65, 75).addBox(-2.4F, 10.0F, -4.3F, 4.7F, 2.1F, 1.9F, 0.0F, false);
			armorRightBoot.setTextureOffset(80, 75).addBox(-0.5F, 8.0F, -3.2F, 1.0F, 2.4F, 0.8F, 0.0F, false);
			armorRightBoot.setTextureOffset(29, 80).addBox(-2.1F, 11.0F, -5.4F, 0.9F, 1.1F, 1.3F, 0.0F, false);
			armorRightBoot.setTextureOffset(35, 80).addBox(-0.5F, 11.0F, -5.7F, 0.9F, 1.1F, 1.6F, 0.0F, false);
			armorRightBoot.setTextureOffset(41, 80).addBox(1.1F, 11.0F, -5.4F, 0.9F, 1.1F, 1.3F, 0.0F, false);
			eclat12D = new ModelRenderer(this);
			eclat12D.setRotationPoint(-2.6F, 9.6F, 1.0F);
			armorRightBoot.addChild(eclat12D);
			setRotationAngle(eclat12D, -0.5F, 0.0F, -0.55F);
			taille12D = new ModelRenderer(this);
			taille12D.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat12D.addChild(taille12D);
			setRotationAngle(taille12D, 0.0F, 0.7854F, 0.0F);
			taille12D.setTextureOffset(47, 80).addBox(-0.6F, -1.53F, -0.6F, 1.2F, 1.53F, 1.2F, 0.0F, false);
			taille12D.setTextureOffset(100, 80).addBox(-0.432F, -2.652F, -0.432F, 0.864F, 1.122F, 0.864F, 0.0F, false);
			taille12D.setTextureOffset(105, 80).addBox(-0.24F, -3.4F, -0.24F, 0.48F, 0.748F, 0.48F, 0.0F, false);
			armorLeftBoot = new ModelRenderer(this);
			armorLeftBoot.setRotationPoint(1.9F, 12.0F, 0.0F);
			armorLeftBoot.setTextureOffset(27, 40).addBox(-2.5F, 7.4F, -2.6F, 5.1F, 4.7F, 5.2F, 0.0F, true);
			armorLeftBoot.setTextureOffset(103, 51).addBox(-2.8F, 6.6F, -2.9F, 5.7F, 1.7F, 5.8F, 0.0F, true);
			armorLeftBoot.setTextureOffset(65, 75).addBox(-2.3F, 10.0F, -4.3F, 4.7F, 2.1F, 1.9F, 0.0F, true);
			armorLeftBoot.setTextureOffset(80, 75).addBox(-0.5F, 8.0F, -3.2F, 1.0F, 2.4F, 0.8F, 0.0F, true);
			armorLeftBoot.setTextureOffset(29, 80).addBox(1.2F, 11.0F, -5.4F, 0.9F, 1.1F, 1.3F, 0.0F, true);
			armorLeftBoot.setTextureOffset(35, 80).addBox(-0.4F, 11.0F, -5.7F, 0.9F, 1.1F, 1.6F, 0.0F, true);
			armorLeftBoot.setTextureOffset(41, 80).addBox(-2.0F, 11.0F, -5.4F, 0.9F, 1.1F, 1.3F, 0.0F, true);
			eclat12G = new ModelRenderer(this);
			eclat12G.setRotationPoint(2.6F, 9.6F, 1.0F);
			armorLeftBoot.addChild(eclat12G);
			setRotationAngle(eclat12G, -0.5F, 0.0F, 0.55F);
			taille12G = new ModelRenderer(this);
			taille12G.setRotationPoint(0.0F, 0.0F, 0.0F);
			eclat12G.addChild(taille12G);
			setRotationAngle(taille12G, 0.0F, -0.7854F, 0.0F);
			taille12G.setTextureOffset(47, 80).addBox(-0.6F, -1.53F, -0.6F, 1.2F, 1.53F, 1.2F, 0.0F, true);
			taille12G.setTextureOffset(100, 80).addBox(-0.432F, -2.652F, -0.432F, 0.864F, 1.122F, 0.864F, 0.0F, true);
			taille12G.setTextureOffset(105, 80).addBox(-0.24F, -3.4F, -0.24F, 0.48F, 0.748F, 0.48F, 0.0F, true);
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
