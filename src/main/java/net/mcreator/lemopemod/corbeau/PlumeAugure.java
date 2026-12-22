package net.mcreator.lemopemod.corbeau;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.ClanCorbeauxItemGroup;

import javax.annotation.Nullable;

import java.util.List;

/** Plume d'augure, prise sur un Fumecorbeau ou un Roi Charognard : la bruler attire tout de suite un raid. */
public class PlumeAugure extends Item {
	PlumeAugure() {
		super(new Item.Properties().group(ClanCorbeauxItemGroup.tab).rarity(Rarity.UNCOMMON));
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity joueur, Hand main) {
		ItemStack st = joueur.getHeldItem(main);
		if (world.isRemote)
			return ActionResult.resultSuccess(st);
		if (RaidCorbeaux.lancer((ServerWorld) world, (ServerPlayerEntity) joueur)) {
			st.shrink(1);
			joueur.getCooldownTracker().setCooldown(this, 200);
		} else
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "La plume fume, mais rien ne vient. " + TextFormatting.WHITE
					+ "Il faut être à l'air libre dans Arcanum Mortem, en survie."), true);
		return ActionResult.resultSuccess(st);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void addInformation(ItemStack st, @Nullable World world, List<ITextComponent> lignes, ITooltipFlag drapeau) {
		lignes.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : attire un raid de corbeaux pillards."));
	}
}
