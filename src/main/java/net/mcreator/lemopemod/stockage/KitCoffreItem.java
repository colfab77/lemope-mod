package net.mcreator.lemopemod.stockage;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.state.properties.ChestType;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import javax.annotation.Nullable;

import java.util.List;
import java.util.ArrayList;

/** Kit d'amelioration : clic droit sur un coffre pour le transformer en coffre plus grand, sans le vider. */
public class KitCoffreItem extends Item {
	public final Coffre cible;

	public KitCoffreItem(Coffre cible, Item.Properties p) {
		super(p);
		this.cible = cible;
		setRegistryName("kit_" + cible.id);
	}

	private boolean accepte(BlockState s) {
		if (cible == Coffre.CUIVRE)
			return s.getBlock() == Blocks.CHEST && s.get(ChestBlock.TYPE) == ChestType.SINGLE;
		return s.getBlock() instanceof CoffreBlock && ((CoffreBlock) s.getBlock()).coffre.suivant() == cible;
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext ctx) {
		World w = ctx.getWorld();
		BlockPos pos = ctx.getPos();
		BlockState s = w.getBlockState(pos);
		PlayerEntity j = ctx.getPlayer();
		if (!accepte(s)) {
			if (!w.isRemote && j != null)
				j.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Ce kit se pose sur : " + avant()), true);
			return ActionResultType.FAIL;
		}
		if (w.isRemote)
			return ActionResultType.SUCCESS;
		List<ItemStack> contenu = new ArrayList<>();
		TileEntity t = w.getTileEntity(pos);
		Direction face;
		if (t instanceof ChestTileEntity) {
			ChestTileEntity c = (ChestTileEntity) t;
			for (int i = 0; i < c.getSizeInventory(); i++)
				contenu.add(c.removeStackFromSlot(i));
			face = s.get(ChestBlock.FACING);
		} else if (t instanceof CoffreBlock.TE) {
			CoffreBlock.TE c = (CoffreBlock.TE) t;
			for (int i = 0; i < c.inv.getSlots(); i++)
				contenu.add(c.inv.getStackInSlot(i).copy());
			face = s.get(CoffreBlock.FACING);
		} else
			return ActionResultType.FAIL;
		w.removeTileEntity(pos);
		w.setBlockState(pos, Stockage.coffres.get(cible).getDefaultState().with(CoffreBlock.FACING, face), 3);
		TileEntity n = w.getTileEntity(pos);
		if (n instanceof CoffreBlock.TE)
			for (int i = 0; i < contenu.size() && i < ((CoffreBlock.TE) n).inv.getSlots(); i++)
				((CoffreBlock.TE) n).inv.setStackInSlot(i, contenu.get(i));
		if (j != null && !j.abilities.isCreativeMode)
			ctx.getItem().shrink(1);
		w.playSound(null, pos, SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 0.5f, 1.4f);
		return ActionResultType.SUCCESS;
	}

	private String avant() {
		switch (cible) {
			case CUIVRE :
				return "un coffre simple";
			case FER :
				return "un coffre de cuivre";
			case OR :
				return "un coffre de fer";
			default :
				return "un coffre d'or";
		}
	}

	@Override
	public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
		t.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit sur " + avant() + " : il devient " + cible.nom.toLowerCase() + ", sans le vider"));
	}
}
