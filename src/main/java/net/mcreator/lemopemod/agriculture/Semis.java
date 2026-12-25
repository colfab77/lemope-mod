package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.BlockState;

/**
 * Semer les graines qui existaient avant l'agriculture (ble, carotte, salade, menthe...) :
 *  - sur un tuteur simple, elles deviennent une culture a qualites, comme les nouvelles plantes ;
 *  - a plat, une graine de Minecraft amelioree et les anciennes graines du mod aussi ; une graine de Minecraft ordinaire ne change pas ;
 *  - jamais a la place d'un bloc deja la (avant, les anciennes graines du mod le remplacaient).
 */
@Mod.EventBusSubscriber
public final class Semis {
	private Semis() {
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void semer(PlayerInteractEvent.RightClickBlock event) {
		ItemStack graine = event.getItemStack();
		if (graine.isEmpty() || graine.getItem() instanceof GraineItem)
			return;
		Espece e = Espece.parGraine(graine.getItem());
		if (e == null || e.bloc() == null)
			return;
		World w = event.getWorld();
		BlockPos pos = event.getPos();
		BlockState s = w.getBlockState(pos);
		PlayerEntity j = event.getPlayer();
		if (s.getBlock() instanceof TuteurBlock) {
			if (s.get(TuteurBlock.CROISE)) {
				if (!w.isRemote)
					j.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "Ce tuteur est croisé : il attend une pousse entre deux plantes mûres."), true);
				finir(event, ActionResultType.FAIL);
				return;
			}
			poser(event, w, pos, graine, j);
			return;
		}
		boolean sol = s.getBlock() instanceof FarmlandBlock;
		if (e.blocVanille() != null) {
			if (sol && event.getFace() == Direction.UP && w.isAirBlock(pos.up()) && Stats.de(graine).total() > 3)
				poser(event, w, pos, graine, j);
			return;
		}
		// Anciennes graines du mod. La plante du dragon garde son bloc de charbon, les fleurs de lune et d'etoile leur herbe.
		if (sol && event.getFace() == Direction.UP && w.isAirBlock(pos.up()))
			poser(event, w, pos, graine, j);
		else if ((sol || s.isSolid()) && !w.isAirBlock(pos.up()) && !s.hasTileEntity())
			event.setUseItem(net.minecraftforge.eventbus.api.Event.Result.DENY);
	}

	private static void poser(PlayerInteractEvent.RightClickBlock event, World w, BlockPos pos, ItemStack graine, PlayerEntity j) {
		if (!w.isRemote && GraineItem.planter(w, pos, Direction.UP, graine) && !j.abilities.isCreativeMode)
			graine.shrink(1);
		finir(event, ActionResultType.func_233537_a_(w.isRemote));
	}

	private static void finir(PlayerInteractEvent.RightClickBlock event, ActionResultType r) {
		event.setCanceled(true);
		event.setCancellationResult(r);
	}

	/** Les qualites d'une ancienne graine, affichees comme sur les nouvelles. */
	@SubscribeEvent
	public static void infos(ItemTooltipEvent event) {
		ItemStack s = event.getItemStack();
		if (s.isEmpty() || s.getItem() instanceof GraineItem || Espece.parGraine(s.getItem()) == null)
			return;
		if (Stats.de(s).total() > 3)
			GraineItem.qualites(s, event.getToolTip());
		else
			event.getToolTip().add(new StringTextComponent(TextFormatting.DARK_GREEN + "Se sème aussi sur un tuteur."));
	}
}
