package net.mcreator.lemopemod.village.client;

import software.bernie.geckolib3.geo.render.built.GeoBone;

import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Matrix3f;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.item.IDyeableArmorItem;
import net.minecraft.item.ArmorItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;

import net.mcreator.lemopemod.village.HabitantEntity;
import net.mcreator.lemopemod.village.Apparence;

import java.util.Map;
import java.util.HashMap;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * L'armure portee par un habitant : chaque piece (celles de Minecraft comme celles du mod) est dessinee sur l'os qui lui correspond, a la
 * taille du corps. Les corps sans jambes (robes, pattes) n'ont ni jambieres ni bottes visibles.
 */
@OnlyIn(Dist.CLIENT)
final class ArmureHabitant {
	private static final EquipmentSlotType[] PIECES = {EquipmentSlotType.FEET, EquipmentSlotType.LEGS, EquipmentSlotType.CHEST, EquipmentSlotType.HEAD};
	private static final BipedModel<HabitantEntity> DESSOUS = new BipedModel<>(0.5F), DESSUS = new BipedModel<>(1.0F);

	/** Ou est un os dans la derniere image dessinee. */
	private static final class Place {
		final Matrix4f m;
		final Matrix3f n;
		final GeoBone os;

		Place(GeoBone os, Matrix4f m, Matrix3f n) {
			this.os = os;
			this.m = m;
			this.n = n;
		}
	}

	private final Map<String, Place> os = new HashMap<>();
	private boolean actif;

	/** Avant de dessiner le corps : faut-il retenir la place des os ? */
	void preparer(HabitantEntity e) {
		os.clear();
		actif = false;
		for (EquipmentSlotType p : PIECES)
			actif |= e.getItemStackFromSlot(p).getItem() instanceof ArmorItem;
	}

	/** Pendant le dessin du corps. */
	void noter(GeoBone b, MatrixStack ms) {
		String n = b.getName();
		if (!actif || !(n.equals("tete") || n.equals("torse") || n.startsWith("bras_") || n.startsWith("cuisse_") || n.startsWith("tibia_") || n.startsWith("pied_")))
			return;
		ms.push();
		ms.translate((b.rotationPointX - b.getPositionX()) / 16, (b.rotationPointY + b.getPositionY()) / 16, (b.rotationPointZ + b.getPositionZ()) / 16);
		ms.rotate(Vector3f.ZP.rotation(b.getRotationZ()));
		ms.rotate(Vector3f.YP.rotation(b.getRotationY()));
		ms.rotate(Vector3f.XP.rotation(b.getRotationX()));
		os.put(n, new Place(b, ms.getLast().getMatrix().copy(), ms.getLast().getNormal().copy()));
		ms.pop();
	}

	/** La tete de chaque corps : sa taille par rapport a celle du joueur, puis de combien la descendre et l'avancer (en pixels). */
	private static float[] tete(Apparence.Corps c) {
		switch (c) {
			case MASQUE :
				return new float[]{0.86F, 1.2F, 0.6F};
			case FELE :
				return new float[]{0.8F, 0, 0.6F};
			case ENCRIER :
				return new float[]{0.95F, 0, 0};
			case VEILLEUR :
				return new float[]{0.82F, 0.5F, 0};
			case PORCIN :
				return new float[]{0.95F, 1, 1.5F};
			case TORTUE_VERTE :
				return new float[]{0.95F, 0, 0};
			case RAT :
			case FENNEC :
				return new float[]{0.68F, 0.5F, 1};
			default :
				return new float[]{0.66F, 0, 0.4F};
		}
	}

	void dessiner(HabitantEntity e, MatrixStack ms, IRenderTypeBuffer buf, int lumiere) {
		if (!actif || os.isEmpty())
			return;
		for (EquipmentSlotType p : PIECES)
			piece(e, p, ms, buf, lumiere);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private void piece(HabitantEntity e, EquipmentSlotType p, MatrixStack ms, IRenderTypeBuffer buf, int lumiere) {
		ItemStack s = e.getItemStackFromSlot(p);
		if (!(s.getItem() instanceof ArmorItem))
			return;
		BipedModel base = p == EquipmentSlotType.LEGS ? DESSOUS : DESSUS;
		BipedModel m = ForgeHooksClient.getArmorModel(e, s, p, base);
		if (m == null)
			m = base;
		float r = 1, v = 1, b = 1;
		if (s.getItem() instanceof IDyeableArmorItem) {
			int c = ((IDyeableArmorItem) s.getItem()).getColor(s);
			r = (c >> 16 & 255) / 255F;
			v = (c >> 8 & 255) / 255F;
			b = (c & 255) / 255F;
			parties(e, p, m, ms, tissu(e, s, p, null, buf), lumiere, r, v, b);
			parties(e, p, m, ms, tissu(e, s, p, "overlay", buf), lumiere, 1, 1, 1);
			return;
		}
		parties(e, p, m, ms, tissu(e, s, p, null, buf), lumiere, r, v, b);
	}

	private static IVertexBuilder tissu(HabitantEntity e, ItemStack s, EquipmentSlotType p, String type, IRenderTypeBuffer buf) {
		String nom = ((ArmorItem) s.getItem()).getArmorMaterial().getName(), domaine = "minecraft";
		int i = nom.indexOf(':');
		if (i >= 0) {
			domaine = nom.substring(0, i);
			nom = nom.substring(i + 1);
		}
		String t = String.format("%s:textures/models/armor/%s_layer_%d%s.png", domaine, nom, p == EquipmentSlotType.LEGS ? 2 : 1, type == null ? "" : "_" + type);
		return ItemRenderer.getArmorVertexBuilder(buf, RenderType.getArmorCutoutNoCull(new ResourceLocation(ForgeHooksClient.getArmorTexture(e, s, t, p, type))), false, s.hasEffect());
	}

	@SuppressWarnings("rawtypes")
	private void parties(HabitantEntity e, EquipmentSlotType p, BipedModel m, MatrixStack ms, IVertexBuilder b, int lumiere, float r, float v, float bl) {
		Place tete = os.get("tete"), torse = os.get("torse"), bg = os.get("bras_r"), bd = os.get("bras_l");
		if (tete == null || torse == null || bd == null || bg == null)
			return;
		// la carrure, mesuree entre les deux epaules
		float epaule = Math.abs(bd.os.rotationPointX), large = Math.min(e.apparence().corps == Apparence.Corps.FELE ? 1.25F : 2, Math.max(0.5F, 1.65F * epaule / 8)), haut = (tete.os.rotationPointY - torse.os.rotationPointY) / 11.5F;
		if (p == EquipmentSlotType.HEAD) {
			float[] t = tete(e.apparence().corps);
			for (ModelRenderer x : new ModelRenderer[]{m.bipedHead, m.bipedHeadwear})
				partie(tete, x, 0, -t[1], -t[2], t[0], t[0], t[0], ms, b, lumiere, r, v, bl);
			return;
		}
		if (p != EquipmentSlotType.FEET)
			partie(torse, m.bipedBody, 0, 12 * haut, -0.5F, large, haut, large * 1.3F, ms, b, lumiere, r, v, bl);
		if (p == EquipmentSlotType.CHEST) {
			float g = Math.min(1.1F, 0.35F + 0.09F * epaule), l = Math.min(1, (bd.os.rotationPointY - bas("avbras_l", bd, 4.6F)) * 1.6F / 9);
			for (Place x : new Place[]{bd, bg}) { // GeckoLib range x a l'envers : l'os est a droite du corps si x est positif
				boolean droite = x.os.rotationPointX > 0;
				partie(x, droite ? m.bipedRightArm : m.bipedLeftArm, droite ? -g : g, 0, 0, g, l, g, ms, b, lumiere, r, v, bl);
			}
			return;
		}
		for (String c : new String[]{"_l", "_r"}) {
			Place cuisse = os.get("cuisse" + c), pied = os.get("pied" + c), tibia = os.get("tibia" + c);
			if (cuisse == null)
				continue;
			boolean droite = cuisse.os.rotationPointX > 0;
			ModelRenderer j = droite ? m.bipedRightLeg : m.bipedLeftLeg;
			float g = Math.max(0.55F, Math.min(1, 0.3F + 0.09F * epaule));
			if (p == EquipmentSlotType.LEGS) {
				Place genou = tibia != null ? tibia : pied;
				float l = (cuisse.os.rotationPointY - (genou == null ? 0 : genou.os.rotationPointY)) / 9;
				partie(cuisse, j, 0, 0.5F, 0, g, l, g, ms, b, lumiere, r, v, bl);
			} else {
				Place bas = pied != null ? pied : tibia != null ? tibia : cuisse;
				float l = 0.6F; // une botte monte au quart de la jambe ; sa semelle touche le sol
				partie(bas, j, 0, 12 * l - bas.os.rotationPointY, pied != null ? -1 : 0, g, l, g * 1.1F, ms, b, lumiere, r, v, bl);
			}
		}
	}

	/** La hauteur d'un os voisin que l'on n'a pas retenu. */
	private static float bas(String nom, Place p, float sinon) {
		for (GeoBone x : p.os.childBones)
			if (x.getName().equals(nom))
				return x.rotationPointY;
		return p.os.rotationPointY - sinon;
	}

	/** Dessine un morceau du modele a cet os, decale (en pixels, y vers le haut) et mis a l'echelle. */
	private static void partie(Place p, ModelRenderer x, float dx, float dy, float dz, float sx, float sy, float sz, MatrixStack ms, IVertexBuilder b, int lumiere, float r, float v, float bl) {
		if (x == null)
			return;
		float px = x.rotationPointX, py = x.rotationPointY, pz = x.rotationPointZ, ax = x.rotateAngleX, ay = x.rotateAngleY, az = x.rotateAngleZ;
		boolean vu = x.showModel;
		x.setRotationPoint(0, 0, 0);
		x.rotateAngleX = x.rotateAngleY = x.rotateAngleZ = 0;
		x.showModel = true;
		ms.push();
		ms.getLast().getMatrix().setIdentity();
		ms.getLast().getMatrix().mul(p.m);
		ms.getLast().getNormal().setIdentity();
		ms.getLast().getNormal().mul(p.n);
		ms.translate(dx / 16, dy / 16, dz / 16);
		ms.rotate(Vector3f.ZP.rotationDegrees(180)); // les modeles de Minecraft ont la tete en bas
		ms.scale(sx, sy, sz);
		x.render(ms, b, lumiere, OverlayTexture.NO_OVERLAY, r, v, bl, 1);
		ms.pop();
		x.setRotationPoint(px, py, pz);
		x.rotateAngleX = ax;
		x.rotateAngleY = ay;
		x.rotateAngleZ = az;
		x.showModel = vu;
	}
}
