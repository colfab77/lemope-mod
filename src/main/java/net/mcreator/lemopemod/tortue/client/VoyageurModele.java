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

/** Modele de la tenue du voyageur au lotus. Ecrit par outils/voyageur/fabriquer.py : ne pas retoucher a la main. */
@OnlyIn(Dist.CLIENT)
public class VoyageurModele extends EntityModel<Entity> {
	private static VoyageurModele modele;
	private static final Map<EquipmentSlotType, BipedModel<LivingEntity>> PIECES = new EnumMap<>(EquipmentSlotType.class);

	private final ModelRenderer armorHead;
	private final ModelRenderer chapeau;
	private final ModelRenderer chapeau0_0;
	private final ModelRenderer chapeau0_1;
	private final ModelRenderer chapeau0_2;
	private final ModelRenderer chapeau0_3;
	private final ModelRenderer chapeau0_4;
	private final ModelRenderer chapeau0_5;
	private final ModelRenderer chapeau0_6;
	private final ModelRenderer chapeau0_7;
	private final ModelRenderer chapeau1_0;
	private final ModelRenderer chapeau1_1;
	private final ModelRenderer chapeau1_2;
	private final ModelRenderer chapeau1_3;
	private final ModelRenderer chapeau1_4;
	private final ModelRenderer chapeau1_5;
	private final ModelRenderer armorBody;
	private final ModelRenderer cape0;
	private final ModelRenderer cape1;
	private final ModelRenderer cape2;
	private final ModelRenderer cape3;
	private final ModelRenderer cape4;
	private final ModelRenderer cape5;
	private final ModelRenderer cape6;
	private final ModelRenderer armorRightArm;
	private final ModelRenderer armorLeftArm;
	private final ModelRenderer armorBelt;
	private final ModelRenderer pan0;
	private final ModelRenderer pan1;
	private final ModelRenderer pan2;
	private final ModelRenderer pan3;
	private final ModelRenderer armorRightLeg;
	private final ModelRenderer armorLeftLeg;
	private final ModelRenderer armorRightBoot;
	private final ModelRenderer armorLeftBoot;
	private final ModelRenderer vide;

	private VoyageurModele() {
		textureWidth = 256;
		textureHeight = 256;
		armorHead = new ModelRenderer(this);
		armorHead.setRotationPoint(0.0F, 0.0F, 0.0F);
		armorHead.setTextureOffset(0, 0).addBox(-4.048F, -7.0F, -8.8F, 8.096F, 0.6F, 17.6F, 0.0F, false);
		armorHead.setTextureOffset(118, 0).addBox(-6.512F, -6.988F, -7.568F, 13.024F, 0.576F, 15.136F, 0.0F, false);
		armorHead.setTextureOffset(44, 20).addBox(-8.096F, -6.976F, -5.456F, 16.192F, 0.552F, 10.912F, 0.0F, false);
		armorHead.setTextureOffset(186, 34).addBox(-8.8F, -6.964F, -2.992F, 17.6F, 0.528F, 5.984F, 0.0F, false);
		armorHead.setTextureOffset(176, 0).addBox(-3.036F, -8.2F, -6.6F, 6.072F, 1.3F, 13.2F, 0.0F, false);
		armorHead.setTextureOffset(0, 20).addBox(-4.884F, -8.188F, -5.676F, 9.768F, 1.276F, 11.352F, 0.0F, false);
		armorHead.setTextureOffset(209, 20).addBox(-6.072F, -8.176F, -4.092F, 12.144F, 1.252F, 8.184F, 0.0F, false);
		armorHead.setTextureOffset(61, 45).addBox(-6.6F, -8.164F, -2.244F, 13.2F, 1.228F, 4.488F, 0.0F, false);
		armorHead.setTextureOffset(161, 20).addBox(-2.07F, -9.4F, -4.5F, 4.14F, 1.3F, 9.0F, 0.0F, false);
		armorHead.setTextureOffset(0, 34).addBox(-3.33F, -9.388F, -3.87F, 6.66F, 1.276F, 7.74F, 0.0F, false);
		armorHead.setTextureOffset(0, 45).addBox(-4.14F, -9.376F, -2.79F, 8.28F, 1.252F, 5.58F, 0.0F, false);
		armorHead.setTextureOffset(161, 45).addBox(-4.5F, -9.364F, -1.53F, 9.0F, 1.228F, 3.06F, 0.0F, false);
		armorHead.setTextureOffset(98, 45).addBox(-1.104F, -10.5F, -2.4F, 2.208F, 1.2F, 4.8F, 0.0F, false);
		armorHead.setTextureOffset(114, 45).addBox(-1.776F, -10.488F, -2.064F, 3.552F, 1.176F, 4.128F, 0.0F, false);
		armorHead.setTextureOffset(187, 45).addBox(-2.208F, -10.476F, -1.488F, 4.416F, 1.152F, 2.976F, 0.0F, false);
		armorHead.setTextureOffset(203, 45).addBox(-2.4F, -10.464F, -0.816F, 4.8F, 1.128F, 1.632F, 0.0F, false);
		armorHead.setTextureOffset(100, 20).addBox(-4.4F, -2.2F, -4.5F, 8.8F, 2.3F, 9.0F, 0.0F, false);
		armorHead.setTextureOffset(131, 45).addBox(-4.4F, -7.0F, -4.4F, 0.7F, 5.0F, 0.7F, 0.0F, false);
		armorHead.setTextureOffset(135, 45).addBox(3.7F, -7.0F, -4.4F, 0.7F, 5.0F, 0.7F, 0.0F, false);
		chapeau = new ModelRenderer(this);
		chapeau.setRotationPoint(0.0F, -10.3F, 0.0F);
		armorHead.addChild(chapeau);
		chapeau.setTextureOffset(55, 53).addBox(-0.525F, -0.675F, -0.525F, 1.05F, 0.675F, 1.05F, 0.0F, false);
		chapeau0_0 = new ModelRenderer(this);
		chapeau0_0.setRotationPoint(-0.0F, 0.0F, -0.2888F);
		chapeau.addChild(chapeau0_0);
		setRotationAngle(chapeau0_0, 0.54F, 0.0F, 0.0F);
		chapeau0_0.setTextureOffset(217, 45).addBox(-0.7875F, -2.55F, -0.1F, 1.575F, 2.55F, 0.2F, 0.0F, false);
		chapeau0_1 = new ModelRenderer(this);
		chapeau0_1.setRotationPoint(-0.2042F, 0.0F, -0.2042F);
		chapeau.addChild(chapeau0_1);
		setRotationAngle(chapeau0_1, 0.54F, 0.7854F, 0.0F);
		chapeau0_1.setTextureOffset(222, 45).addBox(-0.7875F, -2.55F, -0.1F, 1.575F, 2.55F, 0.2F, 0.0F, false);
		chapeau0_2 = new ModelRenderer(this);
		chapeau0_2.setRotationPoint(-0.2888F, 0.0F, -0.0F);
		chapeau.addChild(chapeau0_2);
		setRotationAngle(chapeau0_2, 0.54F, 1.5708F, 0.0F);
		chapeau0_2.setTextureOffset(227, 45).addBox(-0.7875F, -2.55F, -0.1F, 1.575F, 2.55F, 0.2F, 0.0F, false);
		chapeau0_3 = new ModelRenderer(this);
		chapeau0_3.setRotationPoint(-0.2042F, 0.0F, 0.2042F);
		chapeau.addChild(chapeau0_3);
		setRotationAngle(chapeau0_3, 0.54F, 2.3562F, 0.0F);
		chapeau0_3.setTextureOffset(232, 45).addBox(-0.7875F, -2.55F, -0.1F, 1.575F, 2.55F, 0.2F, 0.0F, false);
		chapeau0_4 = new ModelRenderer(this);
		chapeau0_4.setRotationPoint(-0.0F, 0.0F, 0.2888F);
		chapeau.addChild(chapeau0_4);
		setRotationAngle(chapeau0_4, 0.54F, 3.1416F, 0.0F);
		chapeau0_4.setTextureOffset(237, 45).addBox(-0.7875F, -2.55F, -0.1F, 1.575F, 2.55F, 0.2F, 0.0F, false);
		chapeau0_5 = new ModelRenderer(this);
		chapeau0_5.setRotationPoint(0.2042F, 0.0F, 0.2042F);
		chapeau.addChild(chapeau0_5);
		setRotationAngle(chapeau0_5, 0.54F, 3.927F, 0.0F);
		chapeau0_5.setTextureOffset(242, 45).addBox(-0.7875F, -2.55F, -0.1F, 1.575F, 2.55F, 0.2F, 0.0F, false);
		chapeau0_6 = new ModelRenderer(this);
		chapeau0_6.setRotationPoint(0.2888F, 0.0F, 0.0F);
		chapeau.addChild(chapeau0_6);
		setRotationAngle(chapeau0_6, 0.54F, 4.7124F, 0.0F);
		chapeau0_6.setTextureOffset(247, 45).addBox(-0.7875F, -2.55F, -0.1F, 1.575F, 2.55F, 0.2F, 0.0F, false);
		chapeau0_7 = new ModelRenderer(this);
		chapeau0_7.setRotationPoint(0.2042F, 0.0F, -0.2042F);
		chapeau.addChild(chapeau0_7);
		setRotationAngle(chapeau0_7, 0.54F, 5.4978F, 0.0F);
		chapeau0_7.setTextureOffset(0, 53).addBox(-0.7875F, -2.55F, -0.1F, 1.575F, 2.55F, 0.2F, 0.0F, false);
		chapeau1_0 = new ModelRenderer(this);
		chapeau1_0.setRotationPoint(-0.1444F, 0.0F, -0.2501F);
		chapeau.addChild(chapeau1_0);
		setRotationAngle(chapeau1_0, 0.332F, 0.5236F, 0.0F);
		chapeau1_0.setTextureOffset(5, 53).addBox(-0.7125F, -2.325F, -0.1F, 1.425F, 2.325F, 0.2F, 0.0F, false);
		chapeau1_1 = new ModelRenderer(this);
		chapeau1_1.setRotationPoint(-0.2888F, 0.0F, -0.0F);
		chapeau.addChild(chapeau1_1);
		setRotationAngle(chapeau1_1, 0.332F, 1.5708F, 0.0F);
		chapeau1_1.setTextureOffset(10, 53).addBox(-0.7125F, -2.325F, -0.1F, 1.425F, 2.325F, 0.2F, 0.0F, false);
		chapeau1_2 = new ModelRenderer(this);
		chapeau1_2.setRotationPoint(-0.1444F, 0.0F, 0.2501F);
		chapeau.addChild(chapeau1_2);
		setRotationAngle(chapeau1_2, 0.332F, 2.618F, 0.0F);
		chapeau1_2.setTextureOffset(15, 53).addBox(-0.7125F, -2.325F, -0.1F, 1.425F, 2.325F, 0.2F, 0.0F, false);
		chapeau1_3 = new ModelRenderer(this);
		chapeau1_3.setRotationPoint(0.1444F, 0.0F, 0.2501F);
		chapeau.addChild(chapeau1_3);
		setRotationAngle(chapeau1_3, 0.332F, 3.6652F, 0.0F);
		chapeau1_3.setTextureOffset(20, 53).addBox(-0.7125F, -2.325F, -0.1F, 1.425F, 2.325F, 0.2F, 0.0F, false);
		chapeau1_4 = new ModelRenderer(this);
		chapeau1_4.setRotationPoint(0.2888F, 0.0F, 0.0F);
		chapeau.addChild(chapeau1_4);
		setRotationAngle(chapeau1_4, 0.332F, 4.7124F, 0.0F);
		chapeau1_4.setTextureOffset(25, 53).addBox(-0.7125F, -2.325F, -0.1F, 1.425F, 2.325F, 0.2F, 0.0F, false);
		chapeau1_5 = new ModelRenderer(this);
		chapeau1_5.setRotationPoint(0.1444F, 0.0F, -0.2501F);
		chapeau.addChild(chapeau1_5);
		setRotationAngle(chapeau1_5, 0.332F, 5.7596F, 0.0F);
		chapeau1_5.setTextureOffset(30, 53).addBox(-0.7125F, -2.325F, -0.1F, 1.425F, 2.325F, 0.2F, 0.0F, false);
		armorBody = new ModelRenderer(this);
		armorBody.setRotationPoint(0.0F, 0.0F, 0.0F);
		armorBody.setTextureOffset(65, 0).addBox(-4.4F, -0.2F, -2.5F, 8.8F, 11.4F, 5.0F, 0.0F, false);
		armorBody.setTextureOffset(29, 45).addBox(-3.6F, 1.8F, -3.1F, 7.2F, 5.6F, 0.8F, 0.0F, false);
		armorBody.setTextureOffset(46, 45).addBox(-3.2F, 1.8F, 2.3F, 6.4F, 5.6F, 0.6F, 0.0F, false);
		cape0 = new ModelRenderer(this);
		cape0.setRotationPoint(-4.0569F, -0.4F, 2.7F);
		armorBody.addChild(cape0);
		setRotationAngle(cape0, -0.4482F, 1.8326F, 0.0F);
		cape0.setTextureOffset(137, 20).addBox(-2.5F, 0.0F, -0.12F, 5.0F, 11.0706F, 0.24F, 0.0F, false);
		cape1 = new ModelRenderer(this);
		cape1.setRotationPoint(-3.2174F, -0.4F, 2.8F);
		armorBody.addChild(cape1);
		setRotationAngle(cape1, -0.3714F, 2.2689F, 0.0F);
		cape1.setTextureOffset(216, 0).addBox(-2.5F, 0.0F, -0.14F, 5.0F, 14.1423F, 0.24F, 0.0F, false);
		cape2 = new ModelRenderer(this);
		cape2.setRotationPoint(-1.775F, -0.4F, 2.7F);
		armorBody.addChild(cape2);
		setRotationAngle(cape2, -0.3187F, 2.7053F, 0.0F);
		cape2.setTextureOffset(94, 0).addBox(-2.5F, 0.0F, -0.12F, 5.0F, 16.2505F, 0.24F, 0.0F, false);
		cape3 = new ModelRenderer(this);
		cape3.setRotationPoint(-0.0F, -0.4F, 2.8F);
		armorBody.addChild(cape3);
		setRotationAngle(cape3, -0.3F, 3.1416F, 0.0F);
		cape3.setTextureOffset(53, 0).addBox(-2.5F, 0.0F, -0.14F, 5.0F, 17.0F, 0.24F, 0.0F, false);
		cape4 = new ModelRenderer(this);
		cape4.setRotationPoint(1.775F, -0.4F, 2.7F);
		armorBody.addChild(cape4);
		setRotationAngle(cape4, -0.3187F, 3.5779F, 0.0F);
		cape4.setTextureOffset(106, 0).addBox(-2.5F, 0.0F, -0.12F, 5.0F, 16.2505F, 0.24F, 0.0F, false);
		cape5 = new ModelRenderer(this);
		cape5.setRotationPoint(3.2174F, -0.4F, 2.8F);
		armorBody.addChild(cape5);
		setRotationAngle(cape5, -0.3714F, 4.0143F, 0.0F);
		cape5.setTextureOffset(228, 0).addBox(-2.5F, 0.0F, -0.14F, 5.0F, 14.1423F, 0.24F, 0.0F, false);
		cape6 = new ModelRenderer(this);
		cape6.setRotationPoint(4.0569F, -0.4F, 2.7F);
		armorBody.addChild(cape6);
		setRotationAngle(cape6, -0.4482F, 4.4506F, 0.0F);
		cape6.setTextureOffset(149, 20).addBox(-2.5F, 0.0F, -0.12F, 5.0F, 11.0706F, 0.24F, 0.0F, false);
		armorRightArm = new ModelRenderer(this);
		armorRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
		armorRightArm.setTextureOffset(189, 20).addBox(-3.3F, -2.2F, -2.3F, 4.6F, 6.2F, 4.6F, 0.0F, false);
		armorRightArm.setTextureOffset(50, 34).addBox(-3.5F, 5.2F, -2.5F, 4.9F, 4.0F, 5.0F, 0.0F, false);
		armorRightArm.setTextureOffset(139, 45).addBox(-3.6F, 9.0F, -2.6F, 5.1F, 0.7F, 5.2F, 0.0F, false);
		armorLeftArm = new ModelRenderer(this);
		armorLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
		armorLeftArm.setTextureOffset(189, 20).addBox(-1.3F, -2.2F, -2.3F, 4.6F, 6.2F, 4.6F, 0.0F, true);
		armorLeftArm.setTextureOffset(50, 34).addBox(-1.4F, 5.2F, -2.5F, 4.9F, 4.0F, 5.0F, 0.0F, true);
		armorLeftArm.setTextureOffset(139, 45).addBox(-1.5F, 9.0F, -2.6F, 5.1F, 0.7F, 5.2F, 0.0F, true);
		armorBelt = new ModelRenderer(this);
		armorBelt.setRotationPoint(0.0F, 0.0F, 0.0F);
		armorBelt.setTextureOffset(90, 34).addBox(-4.6F, 8.6F, -2.8F, 9.2F, 2.4F, 5.6F, 0.0F, false);
		armorBelt.setTextureOffset(35, 53).addBox(-1.1F, 8.7F, -3.4F, 2.2F, 2.2F, 0.8F, 0.0F, false);
		pan0 = new ModelRenderer(this);
		pan0.setRotationPoint(-2.7F, 10.8F, -2.6F);
		armorBelt.addChild(pan0);
		setRotationAngle(pan0, -0.12F, 0.0F, 0.0F);
		pan0.setTextureOffset(154, 34).addBox(-2.1F, 0.0F, -0.2F, 4.2F, 6.8F, 0.4F, 0.0F, false);
		pan0.setTextureOffset(82, 53).addBox(-1.3F, 6.8F, -0.2F, 2.6F, 1.2F, 0.4F, 0.0F, false);
		pan1 = new ModelRenderer(this);
		pan1.setRotationPoint(2.7F, 10.8F, -2.6F);
		armorBelt.addChild(pan1);
		setRotationAngle(pan1, -0.12F, 0.0F, 0.0F);
		pan1.setTextureOffset(154, 34).addBox(-2.1F, 0.0F, -0.2F, 4.2F, 6.8F, 0.4F, 0.0F, false);
		pan1.setTextureOffset(82, 53).addBox(-1.3F, 6.8F, -0.2F, 2.6F, 1.2F, 0.4F, 0.0F, false);
		pan2 = new ModelRenderer(this);
		pan2.setRotationPoint(-2.4F, 10.8F, 2.6F);
		armorBelt.addChild(pan2);
		setRotationAngle(pan2, 0.12F, 0.0F, 0.0F);
		pan2.setTextureOffset(154, 34).addBox(-2.1F, 0.0F, -0.2F, 4.2F, 6.8F, 0.4F, 0.0F, false);
		pan2.setTextureOffset(82, 53).addBox(-1.3F, 6.8F, -0.2F, 2.6F, 1.2F, 0.4F, 0.0F, false);
		pan3 = new ModelRenderer(this);
		pan3.setRotationPoint(2.4F, 10.8F, 2.6F);
		armorBelt.addChild(pan3);
		setRotationAngle(pan3, 0.12F, 0.0F, 0.0F);
		pan3.setTextureOffset(154, 34).addBox(-2.1F, 0.0F, -0.2F, 4.2F, 6.8F, 0.4F, 0.0F, false);
		pan3.setTextureOffset(82, 53).addBox(-1.3F, 6.8F, -0.2F, 2.6F, 1.2F, 0.4F, 0.0F, false);
		armorRightLeg = new ModelRenderer(this);
		armorRightLeg.setRotationPoint(-1.9F, 12.0F, 0.0F);
		armorRightLeg.setTextureOffset(30, 34).addBox(-2.3F, -0.2F, -2.3F, 4.6F, 5.0F, 4.6F, 0.0F, false);
		armorRightLeg.setTextureOffset(71, 34).addBox(-2.2F, 4.8F, -2.2F, 4.4F, 4.0F, 4.4F, 0.0F, false);
		armorLeftLeg = new ModelRenderer(this);
		armorLeftLeg.setRotationPoint(1.9F, 12.0F, 0.0F);
		armorLeftLeg.setTextureOffset(30, 34).addBox(-2.3F, -0.2F, -2.3F, 4.6F, 5.0F, 4.6F, 0.0F, true);
		armorLeftLeg.setTextureOffset(71, 34).addBox(-2.2F, 4.8F, -2.2F, 4.4F, 4.0F, 4.4F, 0.0F, true);
		armorRightBoot = new ModelRenderer(this);
		armorRightBoot.setRotationPoint(-1.9F, 12.0F, 0.0F);
		armorRightBoot.setTextureOffset(165, 34).addBox(-2.5F, 9.2F, -2.5F, 5.0F, 2.9F, 5.0F, 0.0F, false);
		armorRightBoot.setTextureOffset(42, 53).addBox(-2.3F, 10.7F, -3.5F, 4.6F, 1.4F, 1.1F, 0.0F, false);
		armorLeftBoot = new ModelRenderer(this);
		armorLeftBoot.setRotationPoint(1.9F, 12.0F, 0.0F);
		armorLeftBoot.setTextureOffset(165, 34).addBox(-2.5F, 9.2F, -2.5F, 5.0F, 2.9F, 5.0F, 0.0F, true);
		armorLeftBoot.setTextureOffset(42, 53).addBox(-2.3F, 10.7F, -3.5F, 4.6F, 1.4F, 1.1F, 0.0F, true);
		vide = new ModelRenderer(this);
	}

	/** Le modele d'une piece ; la pose du porteur y est recopiee par le jeu juste avant le dessin. */
	public static BipedModel<LivingEntity> pour(EquipmentSlotType place, LivingEntity porteur) {
		if (modele == null)
			modele = new VoyageurModele();
		if (place == EquipmentSlotType.CHEST)
			modele.cape(CapeDePetales.ouverture(porteur), porteur.limbSwingAmount, porteur.ticksExisted);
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

	/** La cape tombe, se souleve quand on marche, et s'ouvre en corolle quand on plane. */
	private void cape(float ouvert, float marche, int tic) {
		ModelRenderer[] petales = {cape0, cape1, cape2, cape3, cape4, cape5, cape6};
		for (int i = 0; i < petales.length; i++) {
			float dos = Math.max(0, -(float) Math.cos(Math.toRadians(105 + i * 25)));
			float souffle = (float) Math.sin(tic * (0.07F + 0.25F * ouvert) + i * 0.9F) * (0.02F + 0.05F * ouvert);
			float tombe = -(0.5F - 0.2F * dos) - 0.55F * Math.min(1, marche) * (0.4F + 0.6F * dos);
			petales[i].rotateAngleX = tombe * (1 - ouvert) - 1.4F * ouvert + souffle;
		}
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
