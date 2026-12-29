package net.mcreator.lemopemod.village;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.MoutonverdoyantTonduEntity;
import net.mcreator.lemopemod.entity.MoutonVerdoyantEntity;
import net.mcreator.lemopemod.entity.AbominotouffepetEntity;
import net.mcreator.lemopemod.entity.AbominotouffebEntity;
import net.mcreator.lemopemod.entity.AbominotouffeaEntity;

/** Les animaux qu'on peut mettre dans un enclos. L'identifiant est sauvegarde dans la zone. */
public enum Betail {
	MOUTON("Moutons"), VACHE("Vaches"), COCHON("Cochons"), POULE("Poules"), LAPIN("Lapins"), VERDOYANT("Moutons verdoyants"), ABOMINOTOUFFE("Abominotouffes");

	public final String titre;

	Betail(String titre) {
		this.titre = titre;
	}

	public static Betail de(String s) {
		for (Betail b : values())
			if (b.name().equals(s))
				return b;
		return MOUTON;
	}

	/** Celui qu'on achete, ou null : ceux du mod se ramenent, ils ne se vendent pas. */
	EntityType<?> aVendre() {
		switch (this) {
			case MOUTON :
				return EntityType.SHEEP;
			case VACHE :
				return EntityType.COW;
			case COCHON :
				return EntityType.PIG;
			case POULE :
				return EntityType.CHICKEN;
			case LAPIN :
				return EntityType.RABBIT;
			default :
				return null;
		}
	}

	boolean est(Entity e) {
		EntityType<?> t = e.getType();
		if (this == VERDOYANT)
			return t == MoutonVerdoyantEntity.entity || t == MoutonverdoyantTonduEntity.entity;
		if (this == ABOMINOTOUFFE)
			return t == AbominotouffebEntity.entity || t == AbominotouffeaEntity.entity || t == AbominotouffepetEntity.entity;
		return t == aVendre();
	}
}
