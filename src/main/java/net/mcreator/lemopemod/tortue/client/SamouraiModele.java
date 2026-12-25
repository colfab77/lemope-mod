package net.mcreator.lemopemod.tortue.client;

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

/** Modele de la tenue du samourai des tortues. Ecrit par outils/samourai/fabriquer.py : ne pas retoucher a la main. */
@OnlyIn(Dist.CLIENT)
public class SamouraiModele extends EntityModel<Entity> {
	private static final float[] CIMIER = {0F, -0.5F, 0.5F, -1F, 1F};
	private static SamouraiModele modele;
	private static final Map<EquipmentSlotType, BipedModel<LivingEntity>> PIECES = new EnumMap<>(EquipmentSlotType.class);

	private final ModelRenderer armorHead;
	private final ModelRenderer nuque;
	private final ModelRenderer joueD;
	private final ModelRenderer joueG;
	private final ModelRenderer cimier0;
	private final ModelRenderer cimier1;
	private final ModelRenderer cimier2;
	private final ModelRenderer cimier3;
	private final ModelRenderer cimier4;
	private final ModelRenderer armorBody;
	private final ModelRenderer armorRightArm;
	private final ModelRenderer sodeD;
	private final ModelRenderer armorLeftArm;
	private final ModelRenderer sodeG;
	private final ModelRenderer armorBelt;
	private final ModelRenderer kusa0;
	private final ModelRenderer kusa1;
	private final ModelRenderer kusa2;
	private final ModelRenderer kusa3;
	private final ModelRenderer armorRightLeg;
	private final ModelRenderer armorLeftLeg;
	private final ModelRenderer armorRightBoot;
	private final ModelRenderer armorLeftBoot;
	private final ModelRenderer vide;

	private SamouraiModele() {
		textureWidth = 256;
		textureHeight = 128;
		armorHead = new ModelRenderer(this);
		armorHead.setRotationPoint(0.0F, 0.0F, 0.0F);
		armorHead.setTextureOffset(48, 0).addBox(-4.6F, -8.8F, -4.6F, 9.2F, 3.4F, 9.2F, 0.0F, false);
		armorHead.setTextureOffset(48, 16).addBox(-3.6F, -9.8F, -3.6F, 7.2F, 1.1F, 7.2F, 0.0F, false);
		armorHead.setTextureOffset(56, 27).addBox(-2.2F, -10.5F, -2.2F, 4.4F, 0.8F, 4.4F, 0.0F, false);
		armorHead.setTextureOffset(0, 35).addBox(-4.9F, -5.9F, -5.9F, 9.8F, 0.9F, 2.4F, 0.0F, false);
		armorHead.setTextureOffset(158, 27).addBox(-3.4F, -2.9F, -4.9F, 6.8F, 3.1F, 1.0F, 0.0F, false);
		armorHead.setTextureOffset(117, 35).addBox(-1.6F, -2.4F, -5.3F, 3.2F, 0.7F, 0.6F, 0.0F, false);
		armorHead.setTextureOffset(76, 35).addBox(-0.9F, -7.2F, -5.9F, 1.8F, 1.6F, 0.7F, 0.0F, false);
		nuque = new ModelRenderer(this);
		nuque.setRotationPoint(0.0F, -5.6F, 3.6F);
		armorHead.addChild(nuque);
		setRotationAngle(nuque, 0.5F, 0.0F, 0.0F);
		nuque.setTextureOffset(75, 27).addBox(-5.4F, 0.0F, 0.0F, 10.8F, 5.0F, 0.7F, 0.0F, false);
		joueD = new ModelRenderer(this);
		joueD.setRotationPoint(-4.3F, -5.6F, 0.0F);
		armorHead.addChild(joueD);
		setRotationAngle(joueD, 0.0F, 0.0F, 0.48F);
		joueD.setTextureOffset(135, 0).addBox(-0.35F, 0.0F, -2.6F, 0.7F, 4.8F, 6.4F, 0.0F, false);
		joueG = new ModelRenderer(this);
		joueG.setRotationPoint(4.3F, -5.6F, 0.0F);
		armorHead.addChild(joueG);
		setRotationAngle(joueG, 0.0F, 0.0F, -0.48F);
		joueG.setTextureOffset(135, 0).addBox(-0.35F, 0.0F, -2.6F, 0.7F, 4.8F, 6.4F, 0.0F, false);
		cimier0 = new ModelRenderer(this);
		cimier0.setRotationPoint(0.0F, -6.6F, -5.46F);
		armorHead.addChild(cimier0);
		cimier0.setTextureOffset(99, 27).addBox(-1.35F, -5.4F, -0.12F, 2.7F, 5.4F, 0.24F, 0.0F, false);
		cimier1 = new ModelRenderer(this);
		cimier1.setRotationPoint(-0.3356F, -6.6F, -5.38F);
		armorHead.addChild(cimier1);
		setRotationAngle(cimier1, 0.0F, 0.0F, -0.5F);
		cimier1.setTextureOffset(106, 27).addBox(-1.35F, -5.0F, -0.12F, 2.7F, 5.0F, 0.24F, 0.0F, false);
		cimier2 = new ModelRenderer(this);
		cimier2.setRotationPoint(0.3356F, -6.6F, -5.38F);
		armorHead.addChild(cimier2);
		setRotationAngle(cimier2, 0.0F, 0.0F, 0.5F);
		cimier2.setTextureOffset(113, 27).addBox(-1.35F, -5.0F, -0.12F, 2.7F, 5.0F, 0.24F, 0.0F, false);
		cimier3 = new ModelRenderer(this);
		cimier3.setRotationPoint(-0.589F, -6.6F, -5.3F);
		armorHead.addChild(cimier3);
		setRotationAngle(cimier3, 0.0F, 0.0F, -1.0F);
		cimier3.setTextureOffset(175, 27).addBox(-1.35F, -4.4F, -0.12F, 2.7F, 4.4F, 0.24F, 0.0F, false);
		cimier4 = new ModelRenderer(this);
		cimier4.setRotationPoint(0.589F, -6.6F, -5.3F);
		armorHead.addChild(cimier4);
		setRotationAngle(cimier4, 0.0F, 0.0F, 1.0F);
		cimier4.setTextureOffset(182, 27).addBox(-1.35F, -4.4F, -0.12F, 2.7F, 4.4F, 0.24F, 0.0F, false);
		armorBody = new ModelRenderer(this);
		armorBody.setRotationPoint(0.0F, 0.0F, 0.0F);
		armorBody.setTextureOffset(110, 16).addBox(-4.6F, -0.3F, -2.8F, 9.2F, 2.2F, 5.4F, 0.0F, false);
		armorBody.setTextureOffset(17, 0).addBox(-4.7F, 1.8F, -3.0F, 9.4F, 7.6F, 5.6F, 0.0F, false);
		armorBody.setTextureOffset(26, 35).addBox(-3.9F, -0.4F, -3.1F, 1.5F, 2.8F, 0.8F, 0.0F, false);
		armorBody.setTextureOffset(32, 35).addBox(2.4F, -0.4F, -3.1F, 1.5F, 2.8F, 0.8F, 0.0F, false);
		armorBody.setTextureOffset(86, 0).addBox(-2.346F, -0.7F, 2.5F, 4.692F, 11.4F, 0.9F, 0.0F, false);
		armorBody.setTextureOffset(182, 0).addBox(-3.774F, 0.098F, 2.512F, 7.548F, 9.804F, 0.876F, 0.0F, false);
		armorBody.setTextureOffset(141, 16).addBox(-4.692F, 1.466F, 2.524F, 9.384F, 7.068F, 0.852F, 0.0F, false);
		armorBody.setTextureOffset(189, 27).addBox(-5.1F, 3.062F, 2.536F, 10.2F, 3.876F, 0.828F, 0.0F, false);
		armorBody.setTextureOffset(151, 0).addBox(-2.1017F, -0.1647F, 3.2F, 4.2033F, 10.3295F, 0.75F, 0.0F, false);
		armorBody.setTextureOffset(232, 0).addBox(-3.3809F, 0.5583F, 3.212F, 6.7618F, 8.8834F, 0.726F, 0.0F, false);
		armorBody.setTextureOffset(163, 16).addBox(-4.2033F, 1.7979F, 3.224F, 8.4066F, 6.4043F, 0.702F, 0.0F, false);
		armorBody.setTextureOffset(213, 27).addBox(-4.5688F, 3.244F, 3.236F, 9.1376F, 3.512F, 0.678F, 0.0F, false);
		armorBody.setTextureOffset(200, 0).addBox(-1.9831F, 0.1265F, 3.9F, 3.9663F, 9.747F, 0.75F, 0.0F, false);
		armorBody.setTextureOffset(0, 16).addBox(-3.1903F, 0.8088F, 3.912F, 6.3806F, 8.3825F, 0.726F, 0.0F, false);
		armorBody.setTextureOffset(234, 16).addBox(-3.9663F, 1.9784F, 3.924F, 7.9326F, 6.0432F, 0.702F, 0.0F, false);
		armorBody.setTextureOffset(38, 35).addBox(-4.3112F, 3.343F, 3.936F, 8.6224F, 3.314F, 0.678F, 0.0F, false);
		armorBody.setTextureOffset(16, 16).addBox(-1.7218F, 0.7686F, 4.6F, 3.4437F, 8.4627F, 0.75F, 0.0F, false);
		armorBody.setTextureOffset(78, 16).addBox(-2.7699F, 1.361F, 4.612F, 5.5398F, 7.278F, 0.726F, 0.0F, false);
		armorBody.setTextureOffset(120, 27).addBox(-3.4437F, 2.3766F, 4.624F, 6.8874F, 5.2469F, 0.702F, 0.0F, false);
		armorBody.setTextureOffset(58, 35).addBox(-3.7431F, 3.5613F, 4.636F, 7.4863F, 2.8773F, 0.678F, 0.0F, false);
		armorBody.setTextureOffset(0, 27).addBox(-1.2299F, 1.9777F, 5.3F, 2.4597F, 6.0446F, 0.75F, 0.0F, false);
		armorBody.setTextureOffset(137, 27).addBox(-1.9785F, 2.4008F, 5.312F, 3.9569F, 5.1984F, 0.726F, 0.0F, false);
		armorBody.setTextureOffset(234, 27).addBox(-2.4597F, 3.1262F, 5.324F, 4.9194F, 3.7477F, 0.702F, 0.0F, false);
		armorBody.setTextureOffset(82, 35).addBox(-2.6736F, 3.9724F, 5.336F, 5.3472F, 2.0552F, 0.678F, 0.0F, false);
		armorRightArm = new ModelRenderer(this);
		armorRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
		armorRightArm.setTextureOffset(162, 0).addBox(-3.3F, -2.2F, -2.3F, 4.6F, 7.2F, 4.6F, 0.0F, false);
		armorRightArm.setTextureOffset(26, 16).addBox(-3.6F, 4.6F, -2.6F, 5.0F, 4.8F, 5.2F, 0.0F, false);
		sodeD = new ModelRenderer(this);
		sodeD.setRotationPoint(-3.3F, -2.8F, 0.0F);
		armorRightArm.addChild(sodeD);
		setRotationAngle(sodeD, 0.0F, 0.0F, 0.24F);
		sodeD.setTextureOffset(92, 16).addBox(-0.8F, 0.0F, -3.6F, 0.9F, 1.0F, 7.2F, 0.0F, false);
		sodeD.setTextureOffset(0, 0).addBox(-0.7F, 0.9F, -3.5F, 0.8F, 7.6F, 7.0F, 0.0F, false);
		sodeD.setTextureOffset(183, 16).addBox(-0.8F, 8.4F, -3.6F, 0.9F, 0.7F, 7.2F, 0.0F, false);
		armorLeftArm = new ModelRenderer(this);
		armorLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
		armorLeftArm.setTextureOffset(162, 0).addBox(-1.3F, -2.2F, -2.3F, 4.6F, 7.2F, 4.6F, 0.0F, true);
		armorLeftArm.setTextureOffset(26, 16).addBox(-1.4F, 4.6F, -2.6F, 5.0F, 4.8F, 5.2F, 0.0F, true);
		sodeG = new ModelRenderer(this);
		sodeG.setRotationPoint(3.3F, -2.8F, 0.0F);
		armorLeftArm.addChild(sodeG);
		setRotationAngle(sodeG, 0.0F, 0.0F, -0.24F);
		sodeG.setTextureOffset(92, 16).addBox(-0.1F, 0.0F, -3.6F, 0.9F, 1.0F, 7.2F, 0.0F, true);
		sodeG.setTextureOffset(0, 0).addBox(-0.1F, 0.9F, -3.5F, 0.8F, 7.6F, 7.0F, 0.0F, true);
		sodeG.setTextureOffset(183, 16).addBox(-0.1F, 8.4F, -3.6F, 0.9F, 0.7F, 7.2F, 0.0F, true);
		armorBelt = new ModelRenderer(this);
		armorBelt.setRotationPoint(0.0F, 0.0F, 0.0F);
		armorBelt.setTextureOffset(201, 16).addBox(-4.9F, 9.2F, -3.2F, 9.8F, 1.7F, 6.0F, 0.0F, false);
		armorBelt.setTextureOffset(96, 35).addBox(-1.2F, 9.0F, -3.8F, 2.4F, 2.1F, 0.8F, 0.0F, false);
		kusa0 = new ModelRenderer(this);
		kusa0.setRotationPoint(-2.6F, 10.8F, -2.9F);
		armorBelt.addChild(kusa0);
		setRotationAngle(kusa0, -0.16F, 0.0F, 0.0F);
		kusa0.setTextureOffset(44, 27).addBox(-2.3F, 0.0F, -0.3F, 4.6F, 6.0F, 0.6F, 0.0F, false);
		kusa0.setTextureOffset(162, 35).addBox(-2.4F, 6.0F, -0.35F, 4.8F, 0.6F, 0.7F, 0.0F, false);
		kusa1 = new ModelRenderer(this);
		kusa1.setRotationPoint(2.6F, 10.8F, -2.9F);
		armorBelt.addChild(kusa1);
		setRotationAngle(kusa1, -0.16F, 0.0F, 0.0F);
		kusa1.setTextureOffset(44, 27).addBox(-2.3F, 0.0F, -0.3F, 4.6F, 6.0F, 0.6F, 0.0F, false);
		kusa1.setTextureOffset(162, 35).addBox(-2.4F, 6.0F, -0.35F, 4.8F, 0.6F, 0.7F, 0.0F, false);
		kusa2 = new ModelRenderer(this);
		kusa2.setRotationPoint(-2.6F, 10.8F, 2.9F);
		armorBelt.addChild(kusa2);
		setRotationAngle(kusa2, 0.16F, 0.0F, 0.0F);
		kusa2.setTextureOffset(44, 27).addBox(-2.3F, 0.0F, -0.3F, 4.6F, 6.0F, 0.6F, 0.0F, false);
		kusa2.setTextureOffset(162, 35).addBox(-2.4F, 6.0F, -0.35F, 4.8F, 0.6F, 0.7F, 0.0F, false);
		kusa3 = new ModelRenderer(this);
		kusa3.setRotationPoint(2.6F, 10.8F, 2.9F);
		armorBelt.addChild(kusa3);
		setRotationAngle(kusa3, 0.16F, 0.0F, 0.0F);
		kusa3.setTextureOffset(44, 27).addBox(-2.3F, 0.0F, -0.3F, 4.6F, 6.0F, 0.6F, 0.0F, false);
		kusa3.setTextureOffset(162, 35).addBox(-2.4F, 6.0F, -0.35F, 4.8F, 0.6F, 0.7F, 0.0F, false);
		armorRightLeg = new ModelRenderer(this);
		armorRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
		armorRightLeg.setTextureOffset(99, 0).addBox(-2.3F, -0.2F, -2.3F, 4.6F, 7.6F, 4.6F, 0.0F, false);
		armorLeftLeg = new ModelRenderer(this);
		armorLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
		armorLeftLeg.setTextureOffset(99, 0).addBox(-2.3F, -0.2F, -2.3F, 4.6F, 7.6F, 4.6F, 0.0F, true);
		armorRightBoot = new ModelRenderer(this);
		armorRightBoot.setRotationPoint(-1.9F, 12.0F, 0.0F);
		armorRightBoot.setTextureOffset(211, 0).addBox(-2.5F, 7.0F, -2.5F, 5.0F, 5.1F, 5.0F, 0.0F, false);
		armorRightBoot.setTextureOffset(148, 27).addBox(-1.8F, 5.8F, -3.1F, 3.6F, 4.9F, 0.8F, 0.0F, false);
		armorRightBoot.setTextureOffset(104, 35).addBox(-2.4F, 10.8F, -3.4F, 4.8F, 1.3F, 1.0F, 0.0F, false);
		armorLeftBoot = new ModelRenderer(this);
		armorLeftBoot.setRotationPoint(1.9F, 12.0F, 0.0F);
		armorLeftBoot.setTextureOffset(211, 0).addBox(-2.5F, 7.0F, -2.5F, 5.0F, 5.1F, 5.0F, 0.0F, true);
		armorLeftBoot.setTextureOffset(148, 27).addBox(-1.8F, 5.8F, -3.1F, 3.6F, 4.9F, 0.8F, 0.0F, true);
		armorLeftBoot.setTextureOffset(104, 35).addBox(-2.4F, 10.8F, -3.4F, 4.8F, 1.3F, 1.0F, 0.0F, true);
		vide = new ModelRenderer(this);
	}

	/** Le modele d'une piece ; la pose du porteur y est recopiee par le jeu juste avant le dessin. */
	public static BipedModel<LivingEntity> pour(EquipmentSlotType place, LivingEntity porteur) {
		if (modele == null)
			modele = new SamouraiModele();
		if (place == EquipmentSlotType.HEAD)
			modele.cimier(FleurQuiVeille.ouverture(porteur));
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

	/** Les petales du casque : en eventail quand tout va bien, serres en bouton quand un mort approche. */
	private void cimier(float ouvert) {
		ModelRenderer[] petales = {cimier0, cimier1, cimier2, cimier3, cimier4};
		for (int i = 0; i < petales.length; i++)
			petales[i].rotateAngleZ = CIMIER[i] * (0.14F + 0.86F * ouvert);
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
