package net.mcreator.lemopemod.pratique;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import net.minecraft.world.IBlockReader;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.Block;
import net.minecraft.block.BedBlock;

import net.mcreator.lemopemod.portail.PortailArcanum;

/**
 * Les lits en laine de mouton verdoyant ou d'Abominotouffe : les seuls ou l'on peut dormir en Arcanum Mortem (ils marchent aussi ailleurs).
 * L'heure, commune aux dimensions, est avancee par world/Meteo.java.
 */
public class LitLaine extends BedBlock {
	public LitLaine(String id) {
		super(DyeColor.WHITE, Block.Properties.create(Material.WOOL).sound(SoundType.WOOD).hardnessAndResistance(0.2F).notSolid());
		setRegistryName(id);
	}

	// Minecraft dessine ses lits avec une « tile entity » ; les notres sont de simples modeles
	@Override
	public BlockRenderType getRenderType(BlockState s) {
		return BlockRenderType.MODEL;
	}

	@Override
	public boolean hasTileEntity(BlockState s) {
		return false;
	}

	@Override
	public TileEntity createTileEntity(BlockState s, IBlockReader w) {
		return null;
	}

	@Override
	public TileEntity createNewTileEntity(IBlockReader w) {
		return null;
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2")
	public static class LitsOrdinaires {
		/** En Arcanum Mortem, un lit ordinaire ne sert ni a dormir ni a fixer son point de retour. */
		@SubscribeEvent
		public static void clic(PlayerInteractEvent.RightClickBlock e) {
			PlayerEntity p = e.getPlayer();
			Block b = e.getWorld().getBlockState(e.getPos()).getBlock();
			if (!(b instanceof BedBlock) || b instanceof LitLaine || e.getWorld().getDimensionKey() != PortailArcanum.ARCANUM
					|| p.isSecondaryUseActive() && !(p.getHeldItemMainhand().isEmpty() && p.getHeldItemOffhand().isEmpty()))
				return; // accroupi avec un objet en main : on pose un bloc contre le lit, comme d'habitude
			e.setCanceled(true);
			e.setCancellationResult(ActionResultType.SUCCESS);
			if (e.getHand() == Hand.MAIN_HAND)
				Pratique.dire(p, TextFormatting.DARK_PURPLE, "Les morts murmurent sous ce lit. Seule la laine d'ici les fait taire (mouton verdoyant ou Abominotouffe).");
		}
	}
}
