package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.entity.DragonroyalmontureEntity;
import net.mcreator.lemopemod.dragon.DragonMenuClient;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Baton du Dompteur : clic droit (sur ton dragon ou dans le vide) ouvre le menu de ton dragon,
 * meme quand il vole loin au-dessus de toi.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class BatondragonItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:batondragon")
	public static final Item block = null;

	public BatondragonItem(Lemopemodv2ModElements instance) {
		super(instance, 1144);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new ItemCustom());
	}

	public static class ItemCustom extends Item {
		public ItemCustom() {
			super(new Item.Properties().group(SquelettetabsItemGroup.tab).maxStackSize(1).rarity(Rarity.RARE));
			setRegistryName("batondragon");
		}

		@Override
		public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
			tooltip.add(new StringTextComponent(TextFormatting.DARK_AQUA + "Clic droit : ouvre le menu de ton dragon (ou de ton rat géant, de ton vautour de guerre)."));
			tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Marche de loin, même s'il vole au-dessus de toi."));
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity joueur, Hand main) {
			if (world.isRemote)
				DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> DragonMenuClient.ouvrirPourLeDragonLePlusProche());
			return ActionResult.resultSuccess(joueur.getHeldItem(main));
		}

		@Override
		public ActionResultType itemInteractionForEntity(ItemStack stack, PlayerEntity joueur, LivingEntity cible, Hand main) {
			if ((cible instanceof DragonroyalmontureEntity.Monture && ((DragonroyalmontureEntity.Monture) cible).isOwner(joueur))
					|| (cible instanceof net.mcreator.lemopemod.dragon.FamilierGerable && ((net.mcreator.lemopemod.dragon.FamilierGerable) cible).estMaitre(joueur))) {
				if (joueur.world.isRemote)
					DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> DragonMenuClient.ouvrirFamilier(cible));
				return ActionResultType.SUCCESS;
			}
			return ActionResultType.PASS;
		}
	}
}
