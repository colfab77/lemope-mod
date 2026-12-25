package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.ArmorItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.chevalier.client.ModeleArmurePiece;
import net.mcreator.lemopemod.block.LaineverdoyanteBlock;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Casque en laine de Mouton verdoyant : il etouffe tous les sons du jeu et protege du hurlement de la mandragore.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class CasquelaineverdoyanteItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:casque_laine_verdoyante_helmet")
	public static final Item helmet = null;

	public CasquelaineverdoyanteItem(Lemopemodv2ModElements instance) {
		super(instance, 9120);
	}

	@Override
	public void initElements() {
		IArmorMaterial materiau = new IArmorMaterial() {
			@Override
			public int getDurability(EquipmentSlotType slot) {
				return 140;
			}

			@Override
			public int getDamageReductionAmount(EquipmentSlotType slot) {
				return 1;
			}

			@Override
			public int getEnchantability() {
				return 12;
			}

			@Override
			public net.minecraft.util.SoundEvent getSoundEvent() {
				return net.minecraft.util.SoundEvents.ITEM_ARMOR_EQUIP_LEATHER;
			}

			@Override
			public Ingredient getRepairMaterial() {
				return Ingredient.fromItems(LaineverdoyanteBlock.block);
			}

			@OnlyIn(Dist.CLIENT)
			@Override
			public String getName() {
				return "lemopemodv2:casque_laine_verdoyante";
			}

			@Override
			public float getToughness() {
				return 0f;
			}

			@Override
			public float getKnockbackResistance() {
				return 0f;
			}
		};
		elements.items.add(() -> new ArmorItem(materiau, EquipmentSlotType.HEAD, new Item.Properties().group(TributdestortuetabsItemGroup.tab)) {
			/** Un bonnet de laine a cornes, dessine par outils/pratique/fabriquer.py. */
			@Override
			@OnlyIn(Dist.CLIENT)
			@SuppressWarnings("unchecked")
			public <A extends BipedModel<?>> A getArmorModel(LivingEntity porteur, ItemStack pile, EquipmentSlotType place, A defaut) {
				return (A) ModeleArmurePiece.pour("casque_laine_verdoyante", place, porteur);
			}

			@Override
			public String getArmorTexture(ItemStack pile, Entity e, EquipmentSlotType place, String type) {
				return "lemopemodv2:textures/pieces/casque_laine_verdoyante.png";
			}

			@Override
			public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
				tooltip.add(new StringTextComponent(TextFormatting.GREEN + "Tissé dans la laine du Mouton verdoyant"));
				tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Protège du hurlement de la mandragore"));
				tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Étouffe tous les sons du jeu, sauf avec la tenue de berger"));
			}
		}.setRegistryName("casque_laine_verdoyante_helmet"));
	}

	/** Le joueur porte-t-il ce casque ? (sert aussi a la mandragore) */
	public static boolean porte(Entity e) {
		return e instanceof PlayerEntity && helmet != null && ((PlayerEntity) e).getItemStackFromSlot(EquipmentSlotType.HEAD).getItem() == helmet;
	}

	/** Casque sur la tete : plus aucun son du monde (les menus restent audibles). */
	@Mod.EventBusSubscriber(value = Dist.CLIENT)
	public static class Silence {
		@SubscribeEvent
		public static void son(PlaySoundEvent event) {
			if (event.getSound() == null || helmet == null)
				return;
			PlayerEntity joueur = Minecraft.getInstance().player;
			if (joueur == null || !porte(joueur) || net.mcreator.lemopemod.pratique.TenueLaine.complete(joueur)) // la tenue entiere laisse entendre
				return;
			SoundCategory c = event.getSound().getCategory();
			if (c != SoundCategory.MASTER)
				event.setResultSound(null);
		}
	}
}
