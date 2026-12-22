package net.mcreator.lemopemod.chevalier.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.MathHelper;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.entity.model.BipedModel;

import java.util.Map;
import java.util.HashMap;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Une armure en « pieces » (voir Pieces) portee par un joueur : elle suit la pose du corps, cape et tabards bougent avec la marche. */
@OnlyIn(Dist.CLIENT)
public class ModeleArmurePiece extends BipedModel<LivingEntity> {
	private static final Map<String, ModeleArmurePiece> CACHE = new HashMap<>();
	private final String nom;
	private final EquipmentSlotType place;
	private float course, temps;

	private ModeleArmurePiece(String nom, EquipmentSlotType place) {
		super(1.0F);
		this.nom = nom;
		this.place = place;
	}

	/** Le jeu recopie la pose du porteur dans ce modele juste avant de le dessiner : un seul exemplaire suffit. */
	public static ModeleArmurePiece pour(String nom, EquipmentSlotType place, LivingEntity porteur) {
		ModeleArmurePiece m = CACHE.computeIfAbsent(nom + place.getName(), c -> new ModeleArmurePiece(nom, place));
		m.course = MathHelper.clamp(porteur.limbSwingAmount, 0.0F, 1.0F);
		m.temps = porteur.ticksExisted;
		return m;
	}

	@Override
	public void render(MatrixStack pile, IVertexBuilder b, int lumiere, int voile, float r, float v, float bl, float a) {
		Pieces p = Pieces.get(this.nom);
		switch (this.place) {
			case HEAD :
				partie(p, "armorHead", this.bipedHead, pile, b, lumiere, voile, r, v, bl, a);
				break;
			case CHEST :
				partie(p, "armorBody", this.bipedBody, pile, b, lumiere, voile, r, v, bl, a);
				partie(p, "armorRightArm", this.bipedRightArm, pile, b, lumiere, voile, r, v, bl, a);
				partie(p, "armorLeftArm", this.bipedLeftArm, pile, b, lumiere, voile, r, v, bl, a);
				break;
			case LEGS :
				partie(p, "armorBelt", this.bipedBody, pile, b, lumiere, voile, r, v, bl, a);
				partie(p, "armorRightLeg", this.bipedRightLeg, pile, b, lumiere, voile, r, v, bl, a);
				partie(p, "armorLeftLeg", this.bipedLeftLeg, pile, b, lumiere, voile, r, v, bl, a);
				break;
			case FEET :
				partie(p, "armorRightBoot", this.bipedRightLeg, pile, b, lumiere, voile, r, v, bl, a);
				partie(p, "armorLeftBoot", this.bipedLeftLeg, pile, b, lumiere, voile, r, v, bl, a);
				break;
			default :
				break;
		}
	}

	private void partie(Pieces p, String os, ModelRenderer corps, MatrixStack pile, IVertexBuilder b, int lumiere, int voile, float r, float v, float bl,
			float a) {
		if (!corps.showModel)
			return;
		pile.push();
		if (this.isChild) {
			// memes proportions que les petits mobs du jeu (bebe zombie)
			if (this.place == EquipmentSlotType.HEAD) {
				pile.scale(0.75F, 0.75F, 0.75F);
				pile.translate(0, 1, 0);
			} else {
				pile.scale(0.5F, 0.5F, 0.5F);
				pile.translate(0, 1.5, 0);
			}
		}
		corps.translateRotate(pile);
		pile.scale(1 / 16F, 1 / 16F, 1 / 16F);
		p.dessiner(os, pile, b, lumiere, voile, r, v, bl, a, this::souplesse);
		pile.pop();
	}

	/** Le tabard de devant est pousse par la jambe qui avance ; la cape et le pan arriere se soulevent quand on court. */
	private float souplesse(String os) {
		float vent = MathHelper.sin(this.temps * 0.08F) * 0.025F;
		switch (os) {
			case "tabardAv" :
				return Math.min(0, Math.min(this.bipedRightLeg.rotateAngleX, this.bipedLeftLeg.rotateAngleX)) * 0.9F - vent;
			case "tabardAr" :
				return Math.max(0, Math.max(this.bipedRightLeg.rotateAngleX, this.bipedLeftLeg.rotateAngleX)) * 0.8F + vent;
			case "cape" :
				return this.course * 0.55F + vent + (this.isSneak ? 0.1F : 0);
			default :
				return 0;
		}
	}
}
