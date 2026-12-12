package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.List;

/**
 * Le Guide de Lemope : un livre qui ouvre l'ecran du guide (net.mcreator.lemopemod.guide.GuideScreen).
 * Chaque joueur le recoit une fois, a sa premiere connexion.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class GuidelemopeItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:guide_lemope")
	public static final Item block = null;

	private static final String TAG_RECU = "lemope_guide_recu";

	public GuidelemopeItem(Lemopemodv2ModElements instance) {
		super(instance, 1130);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new ItemCustom());
	}

	public static class ItemCustom extends Item {
		public ItemCustom() {
			super(new Item.Properties().group(ItemGroup.MISC).maxStackSize(1).rarity(Rarity.UNCOMMON));
			setRegistryName("guide_lemope");
		}

		/** Le guide apparait dans tous les onglets du mod (et dans Divers), pour etre facile a trouver. */
		@Override
		public java.util.Collection<ItemGroup> getCreativeTabs() {
			java.util.List<ItemGroup> tabs = new java.util.ArrayList<>();
			tabs.add(ItemGroup.MISC);
			tabs.add(net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup.tab);
			tabs.add(net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup.tab);
			tabs.add(net.mcreator.lemopemod.itemgroup.MajbiomeItemGroup.tab);
			tabs.add(net.mcreator.lemopemod.itemgroup.PierresMagiquesItemGroup.tab);
			tabs.add(net.mcreator.lemopemod.itemgroup.CreaturesItemGroup.tab);
			tabs.add(net.mcreator.lemopemod.itemgroup.EquipementItemGroup.tab);
			return tabs;
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity entity, Hand hand) {
			ItemStack stack = entity.getHeldItem(hand);
			if (world.isRemote) {
				DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> net.mcreator.lemopemod.guide.GuideScreen.ouvrir());
			}
			return new ActionResult<>(net.minecraft.util.ActionResultType.SUCCESS, stack);
		}

		@Override
		public void addInformation(ItemStack stack, World world, List<ITextComponent> list, ITooltipFlag flag) {
			super.addInformation(stack, world, list, flag);
			list.add(new TranslationTextComponent("item.lemopemodv2.guide_lemope.aide"));
		}
	}

	@Mod.EventBusSubscriber
	public static class DonnerALaPremiereConnexion {
		@SubscribeEvent
		public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
			PlayerEntity player = event.getPlayer();
			if (player == null || player.world.isRemote || block == null)
				return;
			CompoundNBT data = player.getPersistentData();
			CompoundNBT persist = data.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
			if (persist.getBoolean(TAG_RECU))
				return;
			persist.putBoolean(TAG_RECU, true);
			data.put(PlayerEntity.PERSISTED_NBT_TAG, persist);
			ItemStack livre = new ItemStack(block);
			if (!player.inventory.addItemStackToInventory(livre))
				player.dropItem(livre, false);
		}
	}
}
