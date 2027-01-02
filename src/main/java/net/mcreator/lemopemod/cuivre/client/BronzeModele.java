package net.mcreator.lemopemod.cuivre.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.entity.model.BipedModel;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.Map;
import java.util.EnumMap;

/** Modele de l'armure en bronze. Ecrit par outils/bronze/fabriquer.py : ne pas retoucher a la main. */
@OnlyIn(Dist.CLIENT)
public class BronzeModele extends EntityModel<Entity> {
	private static BronzeModele modele;
	private static final Map<EquipmentSlotType, BipedModel<LivingEntity>> PIECES = new EnumMap<>(EquipmentSlotType.class);

	private final ModelRenderer armorHead;
	private final ModelRenderer armorBody;
	private final ModelRenderer sangle_av;
	private final ModelRenderer sangle_ar;
	private final ModelRenderer armorRightArm;
	private final ModelRenderer lien;
	private final ModelRenderer armorLeftArm;
	private final ModelRenderer epaule;
	private final ModelRenderer armorBelt;
	private final ModelRenderer lan00;
	private final ModelRenderer lan01;
	private final ModelRenderer lan10;
	private final ModelRenderer lan11;
	private final ModelRenderer lan20;
	private final ModelRenderer lan21;
	private final ModelRenderer lan30;
	private final ModelRenderer lan31;
	private final ModelRenderer armorRightLeg;
	private final ModelRenderer cote0D;
	private final ModelRenderer cote1D;
	private final ModelRenderer armorLeftLeg;
	private final ModelRenderer cote0G;
	private final ModelRenderer cote1G;
	private final ModelRenderer armorRightBoot;
	private final ModelRenderer armorLeftBoot;
	private final ModelRenderer vide;

	private BronzeModele() {
		textureWidth = 256;
		textureHeight = 256;
		armorHead = new ModelRenderer(this);
		armorHead.setRotationPoint(0.0F, 0.0F, 0.0F);
		armorHead.setTextureOffset(28, 0).addBox(-4.6F, -8.6F, -4.6F, 9.2F, 3.4F, 9.2F, 0.0F, false);
		armorHead.setTextureOffset(0, 18).addBox(-3.7F, -9.3F, -3.7F, 7.4F, 0.8F, 7.4F, 0.0F, false);
		armorHead.setTextureOffset(121, 0).addBox(-4.8F, -5.6F, -4.9F, 9.6F, 0.9F, 9.7F, 0.0F, false);
		armorHead.setTextureOffset(121, 18).addBox(-4.6F, -4.8F, 1.0F, 9.2F, 4.3F, 3.6F, 0.0F, false);
		armorHead.setTextureOffset(113, 37).addBox(-4.9F, -1.0F, 3.6F, 9.8F, 0.9F, 1.9F, 0.0F, false);
		armorHead.setTextureOffset(64, 37).addBox(-0.6F, -5.2F, -5.2F, 1.2F, 3.2F, 0.8F, 0.0F, false);
		armorHead.setTextureOffset(31, 18).addBox(-4.75F, -4.8F, -4.0F, 1.0F, 3.4F, 5.0F, 0.0F, false);
		armorHead.setTextureOffset(147, 28).addBox(-4.75F, -1.4F, -4.7F, 1.0F, 1.9F, 3.6F, 0.0F, false);
		armorHead.setTextureOffset(162, 37).addBox(-4.85F, -4.3F, -0.6F, 1.1F, 1.0F, 1.0F, 0.0F, false);
		armorHead.setTextureOffset(44, 18).addBox(3.75F, -4.8F, -4.0F, 1.0F, 3.4F, 5.0F, 0.0F, false);
		armorHead.setTextureOffset(158, 28).addBox(3.75F, -1.4F, -4.7F, 1.0F, 1.9F, 3.6F, 0.0F, false);
		armorHead.setTextureOffset(168, 37).addBox(3.75F, -4.3F, -0.6F, 1.1F, 1.0F, 1.0F, 0.0F, false);
		armorHead.setTextureOffset(97, 0).addBox(-0.7F, -10.2F, -4.9F, 1.4F, 1.4F, 10.0F, 0.0F, false);
		armorHead.setTextureOffset(22, 37).addBox(-0.5F, -12.7524F, -5.4F, 1.0F, 2.7524F, 1.32F, 0.0F, false);
		armorHead.setTextureOffset(28, 37).addBox(-0.5F, -13.1862F, -4.1F, 1.0F, 3.1862F, 1.32F, 0.0F, false);
		armorHead.setTextureOffset(34, 37).addBox(-0.5F, -13.4722F, -2.8F, 1.0F, 3.4722F, 1.32F, 0.0F, false);
		armorHead.setTextureOffset(40, 37).addBox(-0.5F, -13.5955F, -1.5F, 1.0F, 3.5955F, 1.32F, 0.0F, false);
		armorHead.setTextureOffset(46, 37).addBox(-0.5F, -13.5499F, -0.2F, 1.0F, 3.5499F, 1.32F, 0.0F, false);
		armorHead.setTextureOffset(52, 37).addBox(-0.5F, -13.3377F, 1.1F, 1.0F, 3.3377F, 1.32F, 0.0F, false);
		armorHead.setTextureOffset(58, 37).addBox(-0.5F, -12.9698F, 2.4F, 1.0F, 2.9698F, 1.32F, 0.0F, false);
		armorHead.setTextureOffset(169, 28).addBox(-0.5F, -12.465F, 3.7F, 1.0F, 4.065F, 1.32F, 0.0F, false);
		armorHead.setTextureOffset(69, 28).addBox(-0.5F, -11.8493F, 5.0F, 1.0F, 5.0493F, 1.32F, 0.0F, false);
		armorBody = new ModelRenderer(this);
		armorBody.setRotationPoint(0.0F, 0.0F, 0.0F);
		armorBody.setTextureOffset(0, 0).addBox(-4.3F, -0.2F, -2.4F, 8.6F, 11.6F, 4.8F, 0.0F, false);
		armorBody.setTextureOffset(66, 0).addBox(-4.6F, 1.2F, -2.8F, 9.2F, 7.4F, 5.6F, 0.0F, false);
		armorBody.setTextureOffset(69, 37).addBox(-4.0F, 1.7F, -3.3F, 3.8F, 3.0F, 0.8F, 0.0F, false);
		armorBody.setTextureOffset(80, 37).addBox(0.2F, 1.7F, -3.3F, 3.8F, 3.0F, 0.8F, 0.0F, false);
		armorBody.setTextureOffset(91, 37).addBox(-2.6F, 5.1F, -3.1F, 2.4F, 2.9F, 0.6F, 0.0F, false);
		armorBody.setTextureOffset(98, 37).addBox(0.2F, 5.1F, -3.1F, 2.4F, 2.9F, 0.6F, 0.0F, false);
		armorBody.setTextureOffset(75, 28).addBox(-4.8F, 8.2F, -3.0F, 9.6F, 0.8F, 6.0F, 0.0F, false);
		armorBody.setTextureOffset(148, 18).addBox(-4.2F, -0.5F, -2.9F, 1.8F, 2.2F, 5.8F, 0.0F, false);
		armorBody.setTextureOffset(165, 18).addBox(2.4F, -0.5F, -2.9F, 1.8F, 2.2F, 5.8F, 0.0F, false);
		armorBody.setTextureOffset(174, 37).addBox(-3.8F, 1.0F, -3.5F, 1.0F, 1.0F, 0.8F, 0.0F, false);
		armorBody.setTextureOffset(179, 37).addBox(2.8F, 1.0F, -3.5F, 1.0F, 1.0F, 0.8F, 0.0F, false);
		sangle_av = new ModelRenderer(this);
		sangle_av.setRotationPoint(3.6F, 0.6F, -3.5F);
		armorBody.addChild(sangle_av);
		setRotationAngle(sangle_av, 0.0F, 0.0F, 0.8F);
		sangle_av.setTextureOffset(161, 0).addBox(-0.8F, 0.0F, -0.2F, 1.6F, 10.2F, 0.5F, 0.0F, false);
		sangle_av.setTextureOffset(138, 37).addBox(-1.1F, 4.6F, -0.4F, 2.2F, 1.8F, 0.5F, 0.0F, false);
		sangle_ar = new ModelRenderer(this);
		sangle_ar.setRotationPoint(3.6F, 0.6F, 2.9F);
		armorBody.addChild(sangle_ar);
		setRotationAngle(sangle_ar, 0.0F, 0.0F, 0.8F);
		sangle_ar.setTextureOffset(167, 0).addBox(-0.8F, 0.0F, -0.2F, 1.6F, 10.2F, 0.5F, 0.0F, false);
		armorRightArm = new ModelRenderer(this);
		armorRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
		armorRightArm.setTextureOffset(57, 18).addBox(-3.3F, -2.2F, -2.3F, 4.6F, 4.4F, 4.6F, 0.0F, false);
		armorRightArm.setTextureOffset(214, 0).addBox(-3.4F, 4.6F, -2.4F, 4.8F, 4.6F, 4.8F, 0.0F, false);
		armorRightArm.setTextureOffset(182, 18).addBox(-3.8F, 5.0F, -1.8F, 0.7F, 3.8F, 3.6F, 0.0F, false);
		armorRightArm.setTextureOffset(175, 28).addBox(-3.5F, 8.8F, -2.5F, 5.0F, 0.7F, 5.0F, 0.0F, false);
		lien = new ModelRenderer(this);
		lien.setRotationPoint(0.0F, 0.0F, 0.0F);
		armorRightArm.addChild(lien);
		lien.setTextureOffset(196, 28).addBox(-3.4F, 1.4F, -2.5F, 5.0F, 1.0F, 5.0F, 0.0F, false);
		armorLeftArm = new ModelRenderer(this);
		armorLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
		armorLeftArm.setTextureOffset(57, 18).addBox(-1.3F, -2.2F, -2.3F, 4.6F, 4.4F, 4.6F, 0.0F, true);
		armorLeftArm.setTextureOffset(214, 0).addBox(-1.4F, 4.6F, -2.4F, 4.8F, 4.6F, 4.8F, 0.0F, true);
		armorLeftArm.setTextureOffset(182, 18).addBox(3.1F, 5.0F, -1.8F, 0.7F, 3.8F, 3.6F, 0.0F, true);
		armorLeftArm.setTextureOffset(175, 28).addBox(-1.5F, 8.8F, -2.5F, 5.0F, 0.7F, 5.0F, 0.0F, true);
		epaule = new ModelRenderer(this);
		epaule.setRotationPoint(1.0F, -2.4F, 0.0F);
		armorLeftArm.addChild(epaule);
		setRotationAngle(epaule, 0.0F, 0.0F, -0.16F);
		epaule.setTextureOffset(77, 18).addBox(-1.7F, -1.1F, -3.1F, 4.6F, 2.4F, 6.2F, 0.0F, false);
		epaule.setTextureOffset(100, 18).addBox(0.3F, 0.6F, -3.3F, 3.2F, 2.0F, 6.6F, 0.0F, false);
		epaule.setTextureOffset(192, 18).addBox(1.0F, 2.3F, -3.0F, 2.8F, 2.0F, 6.0F, 0.0F, false);
		epaule.setTextureOffset(211, 18).addBox(-1.8F, -2.7F, -2.7F, 0.8F, 2.6F, 5.4F, 0.0F, false);
		epaule.setTextureOffset(145, 37).addBox(-0.0F, -1.6F, -0.8F, 1.6F, 0.7F, 1.6F, 0.0F, false);
		armorBelt = new ModelRenderer(this);
		armorBelt.setRotationPoint(0.0F, 0.0F, 0.0F);
		armorBelt.setTextureOffset(0, 28).addBox(-4.7F, 9.0F, -2.9F, 9.4F, 2.0F, 5.8F, 0.0F, false);
		armorBelt.setTextureOffset(105, 37).addBox(-1.3F, 8.8F, -3.5F, 2.6F, 2.4F, 0.8F, 0.0F, false);
		armorBelt.setTextureOffset(184, 37).addBox(-0.6F, 9.5F, -3.7F, 1.2F, 1.0F, 0.4F, 0.0F, false);
		lan00 = new ModelRenderer(this);
		lan00.setRotationPoint(-3.45F, 10.8F, -2.7F);
		armorBelt.addChild(lan00);
		setRotationAngle(lan00, -0.14F, 0.0F, 0.0F);
		lan00.setTextureOffset(217, 28).addBox(-1.05F, 0.0F, -0.2F, 2.1F, 5.2F, 0.45F, 0.0F, false);
		lan01 = new ModelRenderer(this);
		lan01.setRotationPoint(-3.45F, 10.8F, 2.7F);
		armorBelt.addChild(lan01);
		setRotationAngle(lan01, 0.14F, 0.0F, 0.0F);
		lan01.setTextureOffset(224, 28).addBox(-1.05F, 0.0F, -0.2F, 2.1F, 5.2F, 0.45F, 0.0F, false);
		lan10 = new ModelRenderer(this);
		lan10.setRotationPoint(-1.15F, 10.8F, -2.7F);
		armorBelt.addChild(lan10);
		setRotationAngle(lan10, -0.14F, 0.0F, 0.0F);
		lan10.setTextureOffset(108, 28).addBox(-1.05F, 0.0F, -0.2F, 2.1F, 5.8F, 0.45F, 0.0F, false);
		lan11 = new ModelRenderer(this);
		lan11.setRotationPoint(-1.15F, 10.8F, 2.7F);
		armorBelt.addChild(lan11);
		setRotationAngle(lan11, 0.14F, 0.0F, 0.0F);
		lan11.setTextureOffset(115, 28).addBox(-1.05F, 0.0F, -0.2F, 2.1F, 5.8F, 0.45F, 0.0F, false);
		lan20 = new ModelRenderer(this);
		lan20.setRotationPoint(1.15F, 10.8F, -2.7F);
		armorBelt.addChild(lan20);
		setRotationAngle(lan20, -0.14F, 0.0F, 0.0F);
		lan20.setTextureOffset(122, 28).addBox(-1.05F, 0.0F, -0.2F, 2.1F, 5.8F, 0.45F, 0.0F, false);
		lan21 = new ModelRenderer(this);
		lan21.setRotationPoint(1.15F, 10.8F, 2.7F);
		armorBelt.addChild(lan21);
		setRotationAngle(lan21, 0.14F, 0.0F, 0.0F);
		lan21.setTextureOffset(129, 28).addBox(-1.05F, 0.0F, -0.2F, 2.1F, 5.8F, 0.45F, 0.0F, false);
		lan30 = new ModelRenderer(this);
		lan30.setRotationPoint(3.45F, 10.8F, -2.7F);
		armorBelt.addChild(lan30);
		setRotationAngle(lan30, -0.14F, 0.0F, 0.0F);
		lan30.setTextureOffset(231, 28).addBox(-1.05F, 0.0F, -0.2F, 2.1F, 5.2F, 0.45F, 0.0F, false);
		lan31 = new ModelRenderer(this);
		lan31.setRotationPoint(3.45F, 10.8F, 2.7F);
		armorBelt.addChild(lan31);
		setRotationAngle(lan31, 0.14F, 0.0F, 0.0F);
		lan31.setTextureOffset(238, 28).addBox(-1.05F, 0.0F, -0.2F, 2.1F, 5.2F, 0.45F, 0.0F, false);
		armorRightLeg = new ModelRenderer(this);
		armorRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
		armorRightLeg.setTextureOffset(173, 0).addBox(-2.3F, -0.2F, -2.3F, 4.6F, 6.4F, 4.6F, 0.0F, false);
		cote0D = new ModelRenderer(this);
		cote0D.setRotationPoint(-2.4F, -1.0F, -1.2F);
		armorRightLeg.addChild(cote0D);
		setRotationAngle(cote0D, 0.0F, 0.0F, 0.14F);
		cote0D.setTextureOffset(39, 28).addBox(-0.2F, 0.0F, -1.05F, 0.45F, 5.0F, 2.1F, 0.0F, false);
		cote1D = new ModelRenderer(this);
		cote1D.setRotationPoint(-2.4F, -1.0F, 1.2F);
		armorRightLeg.addChild(cote1D);
		setRotationAngle(cote1D, 0.0F, 0.0F, 0.14F);
		cote1D.setTextureOffset(39, 28).addBox(-0.2F, 0.0F, -1.05F, 0.45F, 5.0F, 2.1F, 0.0F, false);
		armorLeftLeg = new ModelRenderer(this);
		armorLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
		armorLeftLeg.setTextureOffset(173, 0).addBox(-2.3F, -0.2F, -2.3F, 4.6F, 6.4F, 4.6F, 0.0F, true);
		cote0G = new ModelRenderer(this);
		cote0G.setRotationPoint(2.4F, -1.0F, -1.2F);
		armorLeftLeg.addChild(cote0G);
		setRotationAngle(cote0G, 0.0F, 0.0F, -0.14F);
		cote0G.setTextureOffset(39, 28).addBox(-0.25F, 0.0F, -1.05F, 0.45F, 5.0F, 2.1F, 0.0F, true);
		cote1G = new ModelRenderer(this);
		cote1G.setRotationPoint(2.4F, -1.0F, 1.2F);
		armorLeftLeg.addChild(cote1G);
		setRotationAngle(cote1G, 0.0F, 0.0F, -0.14F);
		cote1G.setTextureOffset(39, 28).addBox(-0.25F, 0.0F, -1.05F, 0.45F, 5.0F, 2.1F, 0.0F, true);
		armorRightBoot = new ModelRenderer(this);
		armorRightBoot.setRotationPoint(-1.9F, 12.0F, 0.0F);
		armorRightBoot.setTextureOffset(193, 0).addBox(-2.4F, 6.6F, -2.4F, 4.8F, 5.5F, 4.8F, 0.0F, false);
		armorRightBoot.setTextureOffset(46, 28).addBox(-2.5F, 10.9F, -3.4F, 5.0F, 1.3F, 5.9F, 0.0F, false);
		armorRightBoot.setTextureOffset(136, 28).addBox(-1.9F, 5.6F, -3.0F, 3.8F, 5.4F, 0.9F, 0.0F, false);
		armorRightBoot.setTextureOffset(153, 37).addBox(-1.5F, 4.4F, -3.3F, 3.0F, 2.0F, 1.0F, 0.0F, false);
		armorRightBoot.setTextureOffset(0, 37).addBox(-2.6F, 7.2F, -2.6F, 5.2F, 0.7F, 5.2F, 0.0F, false);
		armorLeftBoot = new ModelRenderer(this);
		armorLeftBoot.setRotationPoint(1.9F, 12.0F, 0.0F);
		armorLeftBoot.setTextureOffset(193, 0).addBox(-2.4F, 6.6F, -2.4F, 4.8F, 5.5F, 4.8F, 0.0F, true);
		armorLeftBoot.setTextureOffset(46, 28).addBox(-2.5F, 10.9F, -3.4F, 5.0F, 1.3F, 5.9F, 0.0F, true);
		armorLeftBoot.setTextureOffset(136, 28).addBox(-1.9F, 5.6F, -3.0F, 3.8F, 5.4F, 0.9F, 0.0F, true);
		armorLeftBoot.setTextureOffset(153, 37).addBox(-1.5F, 4.4F, -3.3F, 3.0F, 2.0F, 1.0F, 0.0F, true);
		armorLeftBoot.setTextureOffset(0, 37).addBox(-2.6F, 7.2F, -2.6F, 5.2F, 0.7F, 5.2F, 0.0F, true);
		vide = new ModelRenderer(this);
	}

	/** Le modele d'une piece ; la pose du porteur y est recopiee par le jeu juste avant le dessin. */
	public static BipedModel<LivingEntity> pour(EquipmentSlotType place) {
		if (modele == null)
			modele = new BronzeModele();
		return PIECES.computeIfAbsent(place, modele::habiller);
	}

	private BipedModel<LivingEntity> habiller(EquipmentSlotType place) {
		BipedModel<LivingEntity> b = new BipedModel<>(1);
		b.bipedHeadwear = vide;
		if (place == EquipmentSlotType.HEAD)
			b.bipedHead = armorHead;
		else if (place == EquipmentSlotType.CHEST) {
			b.bipedBody = armorBody;
			b.bipedRightArm = armorRightArm;
			b.bipedLeftArm = armorLeftArm;
		} else if (place == EquipmentSlotType.LEGS) {
			b.bipedBody = armorBelt;
			b.bipedRightLeg = armorRightLeg;
			b.bipedLeftLeg = armorLeftLeg;
		} else {
			b.bipedRightLeg = armorRightBoot;
			b.bipedLeftLeg = armorLeftBoot;
		}
		return b;
	}

	@Override
	public void render(MatrixStack ms, IVertexBuilder b, int lumiere, int voile, float r, float v, float bl, float a) {
	}

	@Override
	public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
	}

	private static void setRotationAngle(ModelRenderer m, float x, float y, float z) {
		m.rotateAngleX = x;
		m.rotateAngleY = y;
		m.rotateAngleZ = z;
	}
}
