package net.mcreator.lemopemod.equilibre;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.PotionEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.Rarity;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.SpecialRecipe;
import net.minecraft.item.crafting.SpecialRecipeSerializer;
import net.minecraft.potion.Effect;
import net.minecraft.potion.Effects;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;

import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.itemgroup.EquipementItemGroup;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Le masque de clairvoyance : ni cecite, ni nausee. On le porte tel quel, ou on le fond dans n'importe quel casque a l'etabli
 * (casque + masque) : le casque garde sa protection et ses enchantements, et gagne la clairvoyance.
 * Textures : outils/equilibre/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Clairvoyance extends Lemopemodv2ModElements.ModElement {
	private static final String MARQUE = "lemope_clairvoyance";
	private static final SpecialRecipeSerializer<Fusion> FUSION = new SpecialRecipeSerializer<>(Fusion::new);
	private static Item masque;

	public Clairvoyance(Lemopemodv2ModElements instance) {
		super(instance, 9790);
		FUSION.setRegistryName("lemopemodv2", "clairvoyance_fusion");
		FMLJavaModLoadingContext.get().getModEventBus().addGenericListener(IRecipeSerializer.class,
				(RegistryEvent.Register<IRecipeSerializer<?>> e) -> e.getRegistry().register(FUSION));
	}

	@Override
	public void initElements() {
		elements.items.add(() -> masque = new Masque().setRegistryName("masque_clairvoyance"));
	}

	/** Cette pile garde-t-elle la vue de son porteur ? */
	public static boolean protege(ItemStack pile) {
		return !pile.isEmpty() && (pile.getItem() == masque || pile.hasTag() && pile.getTag().getBoolean(MARQUE));
	}

	private static boolean casque(ItemStack pile) {
		return pile.getItem() instanceof ArmorItem && ((ArmorItem) pile.getItem()).getEquipmentSlot() == EquipmentSlotType.HEAD;
	}

	private static class Masque extends ArmorItem {
		Masque() {
			super(MATIERE, EquipmentSlotType.HEAD, new Item.Properties().group(EquipementItemGroup.tab).rarity(Rarity.UNCOMMON));
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World monde, List<ITextComponent> lignes, ITooltipFlag f) {
			super.addInformation(pile, monde, lignes, f);
			lignes.add(new StringTextComponent("§7À l'établi avec un casque : le casque"));
			lignes.add(new StringTextComponent("§7garde tout et gagne la clairvoyance."));
		}
	}

	private static final IArmorMaterial MATIERE = new IArmorMaterial() {
		@Override
		public int getDurability(EquipmentSlotType place) {
			return 330;
		}

		@Override
		public int getDamageReductionAmount(EquipmentSlotType place) {
			return 3;
		}

		@Override
		public int getEnchantability() {
			return 20;
		}

		@Override
		public SoundEvent getSoundEvent() {
			return SoundEvents.ITEM_ARMOR_EQUIP_GOLD;
		}

		@Override
		public Ingredient getRepairMaterial() {
			return Ingredient.fromItems(Items.GOLD_INGOT);
		}

		@Override
		public String getName() {
			return "lemopemodv2:clairvoyance";
		}

		@Override
		public float getToughness() {
			return 1F;
		}

		@Override
		public float getKnockbackResistance() {
			return 0F;
		}
	};

	/** Casque + masque = le meme casque, clairvoyant. */
	public static class Fusion extends SpecialRecipe {
		public Fusion(ResourceLocation id) {
			super(id);
		}

		/** Le casque a ameliorer, ou une pile vide si la grille ne convient pas. */
		private static ItemStack trouver(CraftingInventory grille) {
			ItemStack trouve = ItemStack.EMPTY;
			int masques = 0;
			for (int i = 0; i < grille.getSizeInventory(); i++) {
				ItemStack s = grille.getStackInSlot(i);
				if (s.isEmpty())
					continue;
				if (s.getItem() == masque)
					masques++;
				else if (casque(s) && !protege(s) && trouve.isEmpty())
					trouve = s;
				else
					return ItemStack.EMPTY;
			}
			return masques == 1 ? trouve : ItemStack.EMPTY;
		}

		@Override
		public boolean matches(CraftingInventory grille, World monde) {
			return !trouver(grille).isEmpty();
		}

		@Override
		public ItemStack getCraftingResult(CraftingInventory grille) {
			ItemStack s = trouver(grille).copy();
			if (!s.isEmpty())
				s.getOrCreateTag().putBoolean(MARQUE, true);
			return s;
		}

		@Override
		public boolean canFit(int largeur, int hauteur) {
			return largeur * hauteur >= 2;
		}

		@Override
		public IRecipeSerializer<?> getSerializer() {
			return FUSION;
		}
	}

	@Mod.EventBusSubscriber
	public static class Regles {
		private static boolean trouble(Effect e) {
			return e == Effects.BLINDNESS || e == Effects.NAUSEA;
		}

		@SubscribeEvent
		public static void refuser(PotionEvent.PotionApplicableEvent event) {
			if (trouble(event.getPotionEffect().getPotion()) && protege(event.getEntityLiving().getItemStackFromSlot(EquipmentSlotType.HEAD)))
				event.setResult(Event.Result.DENY);
		}

		/** Mettre le casque en plein brouillard rend la vue tout de suite. */
		@SubscribeEvent
		public static void enfiler(LivingEquipmentChangeEvent event) {
			if (event.getSlot() != EquipmentSlotType.HEAD || !protege(event.getTo()))
				return;
			event.getEntityLiving().removePotionEffect(Effects.BLINDNESS);
			event.getEntityLiving().removePotionEffect(Effects.NAUSEA);
		}
	}
}
