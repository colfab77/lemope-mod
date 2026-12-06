package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import java.util.function.Supplier;

/** Les arbres fruitiers : une pousse, des feuilles qui fleurissent puis portent des fruits, un tronc de bois vanilla. */
public enum Arbre {
	CERISIER("cerisier", "Cerisier", "cerises", () -> Blocks.DARK_OAK_LOG, 5, 2, 4),
	ORANGER("oranger", "Oranger", "orange", () -> Blocks.JUNGLE_LOG, 4, 1, 2),
	CITRONNIER("citronnier", "Citronnier", "citron", () -> Blocks.BIRCH_LOG, 4, 1, 2),
	PECHER("pecher", "Pêcher", "peche", () -> Blocks.OAK_LOG, 4, 1, 2),
	POIRIER("poirier", "Poirier", "poire", () -> Blocks.SPRUCE_LOG, 5, 1, 2);

	public final String id;
	public final String nom;
	public final String fruit;
	public final Supplier<Block> tronc;
	public final int hauteur;
	public final int fruitsMin;
	public final int fruitsMax;
	Block feuilles;
	Block pousse;

	Arbre(String id, String nom, String fruit, Supplier<Block> tronc, int hauteur, int min, int max) {
		this.id = id;
		this.nom = nom;
		this.fruit = fruit;
		this.tronc = tronc;
		this.hauteur = hauteur;
		this.fruitsMin = min;
		this.fruitsMax = max;
	}

	public Block feuilles() {
		return feuilles;
	}

	public Block pousse() {
		return pousse;
	}

	public Item fruit() {
		return ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", fruit));
	}
}
