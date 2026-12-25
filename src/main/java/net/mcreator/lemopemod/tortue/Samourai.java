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
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.client.renderer.entity.model.BipedModel;

import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/**
 * La tenue du samourai des tortues (cuivre et lotus) : ses quatre pieces, ses deux ingredients et le lotus geant.
 * Modele, textures, icones et recettes : outils/samourai/fabriquer.py. Pouvoir : {@link AbriLotus} et {@link LotusEntity}.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Samourai extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<LotusEntity> LOTUS = EntityType.Builder.<LotusEntity>create(LotusEntity::new, EntityClassification.MISC).size(1F, 1F)
			.setTrackingRange(64).setUpdateInterval(1).disableSerialization().immuneToFire()
			.setCustomClientFactory((spawn, w) -> new LotusEntity(Samourai.LOTUS, w)).build("lotus_abri");
	static {
		LOTUS.setRegistryName("lotus_abri");
	}
	private static final EquipmentSlotType[] PLACES = {EquipmentSlotType.HEAD, EquipmentSlotType.CHEST, EquipmentSlotType.LEGS, EquipmentSlotType.FEET};
	private static final String[] NOMS = {"helmet", "chestplate", "leggings", "boots"};

	public static Item ecaille, coeur, plastron;

	public Samourai(Lemopemodv2ModElements instance) {
		super(instance, 9471);
	}

	private static Item.Properties p() {
		return new Item.Properties().group(TributdestortuetabsItemGroup.tab);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> LOTUS);
		elements.items.add(() -> ecaille = new Item(p()).setRegistryName("ecaille_cuivre"));
		elements.items.add(() -> coeur = new Item(p().rarity(Rarity.RARE)).setRegistryName("coeur_lotus"));
		for (int i = 0; i < PLACES.length; i++) {
			EquipmentSlotType place = PLACES[i];
			String nom = "samourai_tortue_" + NOMS[i];
			elements.items.add(() -> {
				Item piece = new Piece(place).setRegistryName(nom);
				if (place == EquipmentSlotType.CHEST)
					plastron = piece;
				return piece;
			});
		}
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		net.mcreator.lemopemod.tortue.client.LotusRendu.enregistrer();
	}

	/** Les quatre pieces sont-elles portees ? */
	public static boolean complete(LivingEntity e) {
		for (EquipmentSlotType place : PLACES)
			if (!(e.getItemStackFromSlot(place).getItem() instanceof Piece))
				return false;
		return true;
	}

	/** Protege comme le diamant : de quoi tenir jusque dans la Valse Macabre. Le reste vient de la tenue complete ({@link AbriLotus}). */
	private static final IArmorMaterial CUIVRE = new IArmorMaterial() {
		@Override
		public int getDurability(EquipmentSlotType place) {
			return new int[]{13, 15, 16, 11}[place.getIndex()] * 22;
		}

		@Override
		public int getDamageReductionAmount(EquipmentSlotType place) {
			return new int[]{3, 6, 8, 3}[place.getIndex()];
		}

		@Override
		public int getEnchantability() {
			return 20;
		}

		@Override
		public SoundEvent getSoundEvent() {
			return SoundEvents.ITEM_ARMOR_EQUIP_TURTLE;
		}

		@Override
		public Ingredient getRepairMaterial() {
			return Ingredient.fromItems(ecaille);
		}

		@Override
		public String getName() {
			return "samourai_tortue";
		}

		@Override
		public float getToughness() {
			return 3F;
		}

		@Override
		public float getKnockbackResistance() {
			return 0F;
		}
	};

	public static class Piece extends ArmorItem {
		Piece(EquipmentSlotType place) {
			super(CUIVRE, place, p().rarity(Rarity.RARE));
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		@SuppressWarnings("unchecked")
		public <A extends BipedModel<?>> A getArmorModel(LivingEntity porteur, ItemStack pile, EquipmentSlotType place, A defaut) {
			return (A) net.mcreator.lemopemod.tortue.client.SamouraiModele.pour(place, porteur);
		}

		@Override
		public String getArmorTexture(ItemStack pile, Entity e, EquipmentSlotType place, String type) {
			return "lemopemodv2:textures/entities/samourai_tortue.png";
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World monde, List<ITextComponent> lignes, ITooltipFlag f) {
			lignes.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Tenue complète :"));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Régénération, et la faim revient toute seule."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Les morts-vivants te blessent moins (-20 %)."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Le cimier se ferme quand un mort est proche."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Accroupi sans bouger : le lotus te protège,"));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "puis un jardin interdit aux morts fleurit."));
		}
	}
}
