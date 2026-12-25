package net.mcreator.lemopemod.pratique;

import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.world.LightType;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Le poseur de torches : dans le sac et en marche, il pose une torche des qu'il fait trop sombre sous terre, sur le mur si possible.
 * Il range jusqu'a 512 torches, puis se sert dans le sac du joueur.
 */
public class PoseurTorches extends Item {
	public static final int MAX = 512;
	/** On eclaire a partir de ce niveau de lumiere aux pieds ; au-dessus de 7, aucun monstre n'apparait. */
	private static final int SOMBRE = 6;
	private static final String ACTIF = "actif", TORCHES = "torches";

	public PoseurTorches(Properties p) {
		super(p);
	}

	public static boolean actif(ItemStack s) {
		return s.hasTag() && s.getTag().getBoolean(ACTIF);
	}

	public static int torches(ItemStack s) {
		return s.hasTag() ? s.getTag().getInt(TORCHES) : 0;
	}

	private static void torches(ItemStack s, int n) {
		s.getOrCreateTag().putInt(TORCHES, n);
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity p, Hand main) {
		ItemStack s = p.getHeldItem(main);
		if (w.isRemote)
			return ActionResult.resultSuccess(s);
		if (p.isSneaking()) {
			ranger(s, p);
			return ActionResult.resultSuccess(s);
		}
		boolean a = !actif(s);
		s.getOrCreateTag().putBoolean(ACTIF, a);
		w.playSound(null, p.getPosition(), a ? SoundEvents.ITEM_FLINTANDSTEEL_USE : SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, 0.4F, 1.2F);
		Pratique.dire(p, a ? TextFormatting.GOLD : TextFormatting.GRAY,
				a ? "Poseur de torches en marche (" + torches(s) + " torches dedans)." : "Poseur de torches arrêté.");
		return ActionResult.resultSuccess(s);
	}

	/** Accroupi : range toutes les torches du sac ; s'il n'y en a pas, en rend une pile. */
	private static void ranger(ItemStack s, PlayerEntity p) {
		int avant = torches(s), n = avant;
		for (int i = 0; i < p.inventory.getSizeInventory() && n < MAX; i++) {
			ItemStack t = p.inventory.getStackInSlot(i);
			if (t.getItem() == Items.TORCH && !t.hasTag()) {
				int k = Math.min(MAX - n, t.getCount());
				p.inventory.decrStackSize(i, k);
				n += k;
			}
		}
		if (n == avant && n > 0) {
			int k = Math.min(64, n);
			n -= k;
			torches(s, n);
			ItemStack rendu = new ItemStack(Items.TORCH, k);
			if (!p.inventory.addItemStackToInventory(rendu))
				p.dropItem(rendu, false);
		} else
			torches(s, n);
		Pratique.dire(p, TextFormatting.GOLD, n == 0 && avant == 0 ? "Aucune torche à ranger." : n + " torches sur " + MAX + ".");
	}

	@Override
	public void inventoryTick(ItemStack s, World w, Entity e, int slot, boolean enMain) {
		if (w.isRemote || !(e instanceof ServerPlayerEntity) || e.ticksExisted % 10 != 0 || !actif(s))
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) e;
		BlockPos pieds = p.getPosition();
		if (!p.isAlive() || p.isSpectator() || !p.isAllowEdit() || !p.isOnGround() || w.getLightFor(LightType.SKY, pieds) > 7
				|| w.getLightFor(LightType.BLOCK, pieds) > SOMBRE)
			return;
		int reserve = torches(s), sac = -1;
		if (reserve <= 0 && !p.abilities.isCreativeMode) {
			for (int i = 0; i < p.inventory.getSizeInventory() && sac < 0; i++)
				if (p.inventory.getStackInSlot(i).getItem() == Items.TORCH)
					sac = i;
			if (sac < 0) {
				s.getTag().putBoolean(ACTIF, false);
				Pratique.dire(p, TextFormatting.RED, "Plus de torches : le poseur s'arrête.");
				return;
			}
		}
		if (!poser(w, p, pieds) || p.abilities.isCreativeMode)
			return;
		if (sac >= 0)
			p.inventory.decrStackSize(sac, 1);
		else
			torches(s, reserve - 1);
	}

	/** Sur un mur a hauteur de tete (pas celui qu'on creuse), sinon a nos pieds. */
	private static boolean poser(World w, ServerPlayerEntity p, BlockPos pieds) {
		Direction devant = p.getHorizontalFacing();
		for (Direction mur : new Direction[]{devant.rotateYCCW(), devant.rotateY(), devant.getOpposite()})
			if (poser(w, p, pieds.up(), Blocks.WALL_TORCH.getDefaultState().with(WallTorchBlock.HORIZONTAL_FACING, mur.getOpposite()), mur.getOpposite()))
				return true;
		return poser(w, p, pieds, Blocks.TORCH.getDefaultState(), Direction.UP);
	}

	private static boolean poser(World w, ServerPlayerEntity p, BlockPos q, BlockState torche, Direction face) {
		if (!w.isAirBlock(q) || !torche.isValidPosition(w, q) || !w.isBlockModifiable(p, q))
			return false;
		// les zones protegees (Grande Guilde, territoires) peuvent refuser, comme pour une torche posee a la main
		BlockSnapshot avant = BlockSnapshot.create(w.getDimensionKey(), w, q);
		w.setBlockState(q, torche, 3);
		if (ForgeEventFactory.onBlockPlace(p, avant, face)) {
			avant.restore(true, false);
			return false;
		}
		w.playSound(null, q, SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 0.7F, 1F);
		return true;
	}

	/** Le compte de torches change souvent : la main ne doit pas sursauter a chaque fois. */
	@Override
	public boolean shouldCauseReequipAnimation(ItemStack avant, ItemStack apres, boolean autreCase) {
		return autreCase || avant.getItem() != apres.getItem();
	}

	@Override
	public boolean showDurabilityBar(ItemStack s) {
		return torches(s) > 0;
	}

	@Override
	public double getDurabilityForDisplay(ItemStack s) {
		return 1 - torches(s) / (double) MAX;
	}

	@Override
	public int getRGBDurabilityForDisplay(ItemStack s) {
		return 0xFFB84D;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> l, ITooltipFlag f) {
		l.add(new StringTextComponent((actif(s) ? TextFormatting.GOLD + "En marche" : TextFormatting.GRAY + "Arrêté") + TextFormatting.GRAY + " : "
				+ torches(s) + " torches sur " + MAX));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : marche ou arrêt."));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Accroupi + clic droit : ranger les torches du sac"));
		l.add(new StringTextComponent(TextFormatting.GRAY + "(ou en reprendre une pile)."));
		l.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Sous terre, il éclaire tout seul les coins sombres."));
	}
}
