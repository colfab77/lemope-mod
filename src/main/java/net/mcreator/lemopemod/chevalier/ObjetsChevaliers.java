package net.mcreator.lemopemod.chevalier;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effect;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.item.Item;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.IItemTier;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.ArmorItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.client.renderer.entity.model.BipedModel;

import net.mcreator.lemopemod.itemgroup.EquipementItemGroup;
import net.mcreator.lemopemod.chevalier.client.RenduPiece;
import net.mcreator.lemopemod.chevalier.client.ModeleArmurePiece;
import net.mcreator.lemopemod.Lemopemodv2Mod;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Ce que le joueur prend aux chevaliers de l'Ordre du Serment Brise : leurs quatre armures, l'ecu du Porte-Serment
 * et Parjure, l'espadon du Chevalier Maudit. (Le fauchard, le marteau et l'epee existaient deja : voir item/.)
 */
@Lemopemodv2ModElements.ModElement.Tag
public class ObjetsChevaliers extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:parjure")
	public static final Item parjure = null;
	@ObjectHolder("lemopemodv2:ecu_serment")
	public static final Item ecu = null;

	private static final EquipmentSlotType[] PLACES = {EquipmentSlotType.HEAD, EquipmentSlotType.CHEST, EquipmentSlotType.LEGS,
			EquipmentSlotType.FEET};
	private static final String[] SUFFIXES = {"helmet", "chestplate", "leggings", "boots"};

	/** Les quatre armures. protection : bottes, jambieres, plastron, casque (l'ordre du jeu). */
	public enum Armure implements IArmorMaterial {
		FAUCHEUR("armure_faucheur", 45, new int[]{2, 5, 6, 3}, 1.0F, 0.0F, "Armure complète : rapidité"),
		BRISEUR("armure_briseur", 55, new int[]{3, 6, 8, 3}, 2.0F, 0.1F, "Armure complète : force"),
		PORTE_SERMENT("armure_porte_serment", 50, new int[]{3, 6, 7, 3}, 1.5F, 0.05F, "Armure complète : résistance"),
		MAUDIT("armure_maudit", 65, new int[]{4, 7, 9, 4}, 3.0F, 0.1F, "Armure complète : force, et qui te frappe se flétrit");

		private static final int[] USURE = {13, 15, 16, 11};
		final String nom, pouvoir;
		private final int solidite;
		private final int[] protection;
		private final float robustesse, recul;

		Armure(String nom, int solidite, int[] protection, float robustesse, float recul, String pouvoir) {
			this.nom = nom;
			this.solidite = solidite;
			this.protection = protection;
			this.robustesse = robustesse;
			this.recul = recul;
			this.pouvoir = pouvoir;
		}

		@Override
		public int getDurability(EquipmentSlotType place) {
			return USURE[place.getIndex()] * this.solidite;
		}

		@Override
		public int getDamageReductionAmount(EquipmentSlotType place) {
			return this.protection[place.getIndex()];
		}

		@Override
		public int getEnchantability() {
			return this == MAUDIT ? 18 : 12;
		}

		@Override
		public SoundEvent getSoundEvent() {
			return SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE;
		}

		@Override
		public Ingredient getRepairMaterial() {
			return Ingredient.fromItems(Items.IRON_INGOT);
		}

		@Override
		public String getName() {
			return "lemopemodv2:" + this.nom;
		}

		@Override
		public float getToughness() {
			return this.robustesse;
		}

		@Override
		public float getKnockbackResistance() {
			return this.recul;
		}
	}

	public ObjetsChevaliers(Lemopemodv2ModElements instance) {
		super(instance, 9655);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new Parjure().setRegistryName("parjure"));
		elements.items.add(() -> new Ecu().setRegistryName("ecu_serment"));
		for (Armure a : Armure.values())
			for (int i = 0; i < 4; i++) {
				final int k = i;
				elements.items.add(() -> new Piece(a, PLACES[k]).setRegistryName(a.nom + "_" + SUFFIXES[k]));
			}
	}

	/** Pour les armes dessinees par RenduPiece. */
	public static Item.Properties enPieces(Item.Properties p) {
		return p.setISTER(() -> RenduPiece::new);
	}

	// ================================================================== les armures
	public static class Piece extends ArmorItem {
		final Armure armure;

		Piece(Armure a, EquipmentSlotType place) {
			super(a, place, new Item.Properties().group(EquipementItemGroup.tab));
			this.armure = a;
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		@SuppressWarnings("unchecked")
		public <A extends BipedModel<?>> A getArmorModel(LivingEntity porteur, ItemStack pile, EquipmentSlotType place, A defaut) {
			return (A) ModeleArmurePiece.pour(this.armure.nom, place, porteur);
		}

		@Override
		public String getArmorTexture(ItemStack pile, Entity e, EquipmentSlotType place, String type) {
			return "lemopemodv2:textures/pieces/" + this.armure.nom + ".png";
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World monde, List<ITextComponent> lignes, ITooltipFlag f) {
			super.addInformation(pile, monde, lignes, f);
			lignes.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + this.armure.pouvoir));
		}
	}

	/** L'armure complete portee, ou null. */
	@Nullable
	public static Armure complete(LivingEntity e) {
		Armure a = null;
		for (EquipmentSlotType place : PLACES) {
			Item i = e.getItemStackFromSlot(place).getItem();
			if (!(i instanceof Piece) || a != null && ((Piece) i).armure != a)
				return null;
			a = ((Piece) i).armure;
		}
		return a;
	}

	// ================================================================== Parjure et l'ecu
	public static class Parjure extends SwordItem {
		private static final IItemTier LAME = new IItemTier() {
			@Override
			public int getMaxUses() {
				return 3000;
			}

			@Override
			public float getEfficiency() {
				return 8F;
			}

			@Override
			public float getAttackDamage() {
				return 9F;
			}

			@Override
			public int getHarvestLevel() {
				return 3;
			}

			@Override
			public int getEnchantability() {
				return 15;
			}

			@Override
			public Ingredient getRepairMaterial() {
				return Ingredient.fromItems(Items.IRON_INGOT);
			}
		};

		Parjure() {
			super(LAME, 4, -3.0F, enPieces(new Item.Properties().group(EquipementItemGroup.tab)));
		}

		@Override
		public boolean hitEntity(ItemStack pile, LivingEntity cible, LivingEntity porteur) {
			cible.addPotionEffect(new EffectInstance(Effects.WITHER, 100, 1));
			return super.hitEntity(pile, cible, porteur);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World monde, List<ITextComponent> lignes, ITooltipFlag f) {
			super.addInformation(pile, monde, lignes, f);
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "" + TextFormatting.ITALIC + "« La lame s'est brisée avec le serment. »"));
			lignes.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Flétrit ceux qu'elle touche"));
		}
	}

	public static class Ecu extends ShieldItem {
		Ecu() {
			super(enPieces(new Item.Properties().maxDamage(1400).group(EquipementItemGroup.tab)));
		}

		@Override
		public String getTranslationKey(ItemStack pile) {
			return this.getTranslationKey();
		}

		@Override
		public boolean isShield(ItemStack pile, @Nullable LivingEntity e) {
			return true;
		}

		@Override
		public boolean getIsRepairable(ItemStack a, ItemStack b) {
			return b.getItem() == Items.IRON_INGOT;
		}
	}

	// ================================================================== les pouvoirs des armures completes
	@Mod.EventBusSubscriber
	public static class Pouvoirs {
		@SubscribeEvent
		public static void tick(TickEvent.PlayerTickEvent event) {
			PlayerEntity p = event.player;
			if (event.phase != TickEvent.Phase.END || p.world.isRemote || p.ticksExisted % 40 != 0)
				return;
			Armure a = complete(p);
			if (a != null)
				p.addPotionEffect(new EffectInstance(effet(a), 90, 0, true, false, true));
		}

		private static Effect effet(Armure a) {
			switch (a) {
				case FAUCHEUR :
					return Effects.SPEED;
				case PORTE_SERMENT :
					return Effects.RESISTANCE;
				default :
					return Effects.STRENGTH;
			}
		}

		/** Armure du Chevalier Maudit : la corruption mord celui qui frappe de pres. */
		@SubscribeEvent
		public static void frappe(LivingHurtEvent event) {
			LivingEntity e = event.getEntityLiving();
			Entity source = event.getSource().getImmediateSource();
			if (e instanceof PlayerEntity && !e.world.isRemote && source instanceof LivingEntity && source != e && complete(e) == Armure.MAUDIT)
				((LivingEntity) source).addPotionEffect(new EffectInstance(Effects.WITHER, 80, 1));
		}
	}

	/** L'ecu se leve quand le joueur se protege (modele ecu_serment_garde). */
	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Client {
		@SubscribeEvent
		public static void proprietes(FMLClientSetupEvent event) {
			event.enqueueWork(() -> {
				IItemPropertyGetter leve = (s, w, e) -> e != null && e.isHandActive() && e.getActiveItemStack() == s ? 1F : 0F;
				try {
					// registerProperty n'est pas public avec ces noms (voir ArcsSylve)
					ObfuscationReflectionHelper.findMethod(ItemModelsProperties.class, "func_239418_a_", Item.class, ResourceLocation.class,
							IItemPropertyGetter.class).invoke(null, ecu, new ResourceLocation("blocking"), leve);
				} catch (Exception ex) {
					Lemopemodv2Mod.LOGGER.warn("Ecu du serment : garde non enregistree", ex);
				}
			});
		}
	}
}
