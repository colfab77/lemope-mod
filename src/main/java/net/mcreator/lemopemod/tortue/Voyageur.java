package net.mcreator.lemopemod.tortue;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.ArmorItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.UUID;
import java.util.List;

import com.google.common.collect.Multimap;
import com.google.common.collect.ImmutableMultimap;

/**
 * La tenue du voyageur au lotus : legere, faite pour explorer. Chaque piece a son pouvoir, meme seule ({@link PasDuVoyageur}) :
 * chapeau (petale eclaireur), cape (planer), jambieres (enjamber), bottes (feuilles sur l'eau). Les quatre : discretion.
 * Chaque piece donne aussi un peu de vitesse ; les quatre valent une potion de Rapidite I.
 * Modele, textures, icones et recettes : outils/voyageur/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Voyageur extends Lemopemodv2ModElements.ModElement {
	private static final EquipmentSlotType[] PLACES = {EquipmentSlotType.HEAD, EquipmentSlotType.CHEST, EquipmentSlotType.LEGS, EquipmentSlotType.FEET};
	private static final String[] NOMS = {"helmet", "chestplate", "leggings", "boots"};

	public static Item chapeau;
	public static Block feuille;

	public Voyageur(Lemopemodv2ModElements instance) {
		super(instance, 9473);
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> feuille = new FeuilleVoyageuse().setRegistryName("feuille_voyageuse"));
		for (int i = 0; i < PLACES.length; i++) {
			EquipmentSlotType place = PLACES[i];
			String nom = "voyageur_tortue_" + NOMS[i];
			elements.items.add(() -> {
				Item piece = new Piece(place).setRegistryName(nom);
				if (place == EquipmentSlotType.HEAD)
					chapeau = piece;
				return piece;
			});
		}
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		RenderTypeLookup.setRenderLayer(feuille, RenderType.getCutout());
	}

	public static boolean porte(LivingEntity e, EquipmentSlotType place) {
		return e.getItemStackFromSlot(place).getItem() instanceof Piece;
	}

	/** Les quatre pieces sont-elles portees ? */
	public static boolean complete(LivingEntity e) {
		for (EquipmentSlotType place : PLACES)
			if (!porte(e, place))
				return false;
		return true;
	}

	/** Entre le cuir et le fer : on voyage, on ne se bat pas. */
	private static final IArmorMaterial PETALES = new IArmorMaterial() {
		@Override
		public int getDurability(EquipmentSlotType place) {
			return new int[]{13, 15, 16, 11}[place.getIndex()] * 18;
		}

		@Override
		public int getDamageReductionAmount(EquipmentSlotType place) {
			return new int[]{2, 4, 5, 2}[place.getIndex()];
		}

		@Override
		public int getEnchantability() {
			return 22;
		}

		@Override
		public SoundEvent getSoundEvent() {
			return SoundEvents.ITEM_ARMOR_EQUIP_LEATHER;
		}

		@Override
		public Ingredient getRepairMaterial() {
			return Ingredient.fromItems(Samourai.ecaille);
		}

		@Override
		public String getName() {
			return "voyageur_tortue";
		}

		@Override
		public float getToughness() {
			return 0F;
		}

		@Override
		public float getKnockbackResistance() {
			return 0F;
		}
	};

	/** Vitesse de marche gagnee par piece : 5 %, donc 20 % avec les quatre. */
	private static final double PAS_LEGER = 0.05;

	public static class Piece extends ArmorItem {
		private final Multimap<Attribute, AttributeModifier> bonus;

		Piece(EquipmentSlotType place) {
			super(PETALES, place, new Item.Properties().group(TributdestortuetabsItemGroup.tab).rarity(Rarity.RARE));
			// un identifiant par piece : sinon elles se remplaceraient au lieu de s'ajouter
			UUID id = new UUID(0x4C4F545553L, 9473L + place.getIndex());
			bonus = ImmutableMultimap.<Attribute, AttributeModifier>builder().putAll(super.getAttributeModifiers(place))
					.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(id, "Voyageur au lotus", PAS_LEGER, AttributeModifier.Operation.MULTIPLY_BASE)).build();
		}

		@Override
		public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlotType place) {
			return place == getEquipmentSlot() ? bonus : super.getAttributeModifiers(place);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		@SuppressWarnings("unchecked")
		public <A extends BipedModel<?>> A getArmorModel(LivingEntity porteur, ItemStack pile, EquipmentSlotType place, A defaut) {
			return (A) net.mcreator.lemopemod.tortue.client.VoyageurModele.pour(place, porteur);
		}

		@Override
		public String getArmorTexture(ItemStack pile, Entity e, EquipmentSlotType place, String type) {
			return "lemopemodv2:textures/entities/voyageur_tortue.png";
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World monde, List<ITextComponent> lignes, ITooltipFlag f) {
			for (String l : pouvoir(getEquipmentSlot()))
				lignes.add(new StringTextComponent(TextFormatting.GRAY + l));
			lignes.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Tenue complète : " + TextFormatting.GRAY + "les monstres te voient de moins loin."));
		}

		private static String[] pouvoir(EquipmentSlotType place) {
			switch (place) {
				case HEAD :
					return new String[]{"Accroupi, regarde le ciel : un pétale s'envole", "vers une terre que tu ne connais pas."};
				case CHEST :
					return new String[]{"Garde Espace en tombant : la cape s'ouvre", "et tu planes jusqu'au sol."};
				case LEGS :
					return new String[]{"Tu montes un bloc sans sauter,", "et tu n'abîmes plus les cultures."};
				default :
					return new String[]{"Des feuilles de lotus poussent sur l'eau", "sous tes pas. Accroupi : tu plonges."};
			}
		}
	}
}
