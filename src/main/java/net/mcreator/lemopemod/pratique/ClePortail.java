package net.mcreator.lemopemod.pratique;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.item.CoopperingotItem;
import net.mcreator.lemopemod.block.BlocportailarcanummortemBlock;
import net.mcreator.lemopemod.block.BlockortieBlock;

import javax.annotation.Nullable;

import java.util.List;

/**
 * La cle du portail d'Arcanum Mortem. Elle demande du cuivre, de l'etain et du fer : qui sait la forger est pret a partir.
 * Clic droit sur n'importe quel bloc du cadre d'ortie. Elle ne s'use pas.
 */
public class ClePortail extends Item {
	/** Le cadre, vu de face, a partir du bloc du bas : decalage de cote, puis hauteur. */
	private static final int[][] CADRE = {{0, 0}, {-1, 1}, {1, 1}, {-1, 2}, {1, 2}, {0, 3}};

	public ClePortail(Properties p) {
		super(p.rarity(Rarity.RARE).isImmuneToFire());
	}

	private static boolean ortie(World w, BlockPos p) {
		return w.getBlockState(p).getBlock() == BlockortieBlock.block;
	}

	/** Le bloc du bas du cadre complet auquel ce bloc appartient, dans ce sens, ou null. */
	private static BlockPos bas(World w, BlockPos clic, Direction.Axis axe) {
		Direction cote = Direction.getFacingFromAxis(Direction.AxisDirection.POSITIVE, axe);
		for (int[] c : CADRE) {
			BlockPos bas = clic.offset(cote, -c[0]).down(c[1]);
			boolean complet = true;
			for (int[] d : CADRE)
				complet &= ortie(w, bas.offset(cote, d[0]).up(d[1]));
			if (complet)
				return bas;
		}
		return null;
	}

	private static boolean portail(World w, BlockPos p) {
		return w.getBlockState(p).getBlock() == BlocportailarcanummortemBlock.block;
	}

	private static boolean libre(World w, BlockPos p) {
		return portail(w, p) || w.getBlockState(p).getMaterial().isReplaceable();
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext ctx) {
		World w = ctx.getWorld();
		PlayerEntity j = ctx.getPlayer();
		if (j == null || !ortie(w, ctx.getPos()))
			return ActionResultType.PASS;
		if (w.isRemote)
			return ActionResultType.SUCCESS;
		boolean gene = false;
		for (Direction.Axis axe : new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}) {
			BlockPos bas = bas(w, ctx.getPos(), axe);
			if (bas == null)
				continue;
			if (portail(w, bas.up()) && portail(w, bas.up(2))) {
				Pratique.dire(j, TextFormatting.GRAY, "Ce portail est déjà ouvert.");
				return ActionResultType.SUCCESS;
			}
			if (!libre(w, bas.up()) || !libre(w, bas.up(2))) {
				gene = true;
				continue;
			}
			ouvrir((ServerWorld) w, bas, axe);
			Pratique.dire(j, TextFormatting.DARK_GREEN, "Le passage s'ouvre. Arcanum Mortem n'épargne personne : pars bien équipé.");
			return ActionResultType.SUCCESS;
		}
		Pratique.dire(j, TextFormatting.RED, gene ? "Il y a quelque chose au milieu du cadre."
				: "Le cadre n'est pas complet : 1 bloc d'ortie en bas, 2 de chaque côté, 1 en haut.");
		return ActionResultType.SUCCESS;
	}

	private static void ouvrir(ServerWorld w, BlockPos bas, Direction.Axis axe) {
		BlockState s = BlocportailarcanummortemBlock.block.getDefaultState().with(BlocportailarcanummortemBlock.CustomBlock.FACING,
				axe == Direction.Axis.X ? Direction.NORTH : Direction.EAST);
		w.setBlockState(bas.up(), s, 3);
		w.setBlockState(bas.up(2), s, 3);
		w.playSound(null, bas.up(), SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.BLOCKS, 0.5F, 1.3F);
		w.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, bas.getX() + 0.5, bas.getY() + 2, bas.getZ() + 0.5, 60, 0.5, 0.9, 0.5, 0.04);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> l, ITooltipFlag f) {
		l.add(new StringTextComponent(TextFormatting.GRAY + "Ouvre le portail d'Arcanum Mortem :"));
		l.add(new StringTextComponent(TextFormatting.GRAY + "clic droit sur un cadre de 6 blocs d'ortie."));
		l.add(new StringTextComponent(TextFormatting.DARK_GREEN + "Ne s'use pas."));
		l.add(new StringTextComponent(TextFormatting.DARK_RED + "Une armure de fer est le minimum pour y survivre."));
	}

	/** Le lingot de cuivre ouvrait le portail jusqu'au 25 decembre : on explique le changement a qui essaie encore. */
	@Mod.EventBusSubscriber(modid = "lemopemodv2")
	public static class AncienneMethode {
		@SubscribeEvent
		public static void clic(PlayerInteractEvent.RightClickBlock e) {
			if (e.getHand() == Hand.MAIN_HAND && e.getItemStack().getItem() == CoopperingotItem.block && ortie(e.getWorld(), e.getPos()))
				Pratique.dire(e.getPlayer(), TextFormatting.GOLD, "Le cuivre seul ne suffit plus : il faut forger la clé d'Arcanum.");
		}
	}
}
