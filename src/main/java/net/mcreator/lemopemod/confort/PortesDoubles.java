package net.mcreator.lemopemod.confort;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.state.properties.DoorHingeSide;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.compagnon.Ligavox;

/** Les portes doubles : ouvrir ou fermer un battant a la main fait suivre l'autre. Marche avec toutes les portes en bois, de Minecraft et du mod. */
@Mod.EventBusSubscriber(modid = "lemopemodv2")
public final class PortesDoubles {
	private PortesDoubles() {
	}

	/** L'autre battant : a cote, meme sens, gonds opposes. Null si la porte est seule. */
	private static BlockPos autre(World w, BlockPos pos, BlockState s) {
		Direction f = s.get(DoorBlock.FACING);
		BlockPos q = pos.offset(s.get(DoorBlock.HINGE) == DoorHingeSide.LEFT ? f.rotateY() : f.rotateYCCW());
		BlockState o = w.getBlockState(q);
		return aLaMain(o) && o.get(DoorBlock.FACING) == f && o.get(DoorBlock.HALF) == s.get(DoorBlock.HALF)
				&& o.get(DoorBlock.HINGE) != s.get(DoorBlock.HINGE) ? q : null;
	}

	/** Deux portes cote a cote et dans le meme sens, mais dont les gonds ne vont pas ensemble : l'autre battant, sinon null. */
	private static BlockPos malPosee(World w, BlockPos pos, BlockState s) {
		Direction f = s.get(DoorBlock.FACING);
		for (Direction d : new Direction[]{f.rotateY(), f.rotateYCCW()}) {
			BlockPos q = pos.offset(d);
			BlockState o = w.getBlockState(q);
			if (aLaMain(o) && o.getBlock() == s.getBlock() && o.get(DoorBlock.FACING) == f && o.get(DoorBlock.HALF) == s.get(DoorBlock.HALF) && autre(w, q, o) == null)
				return q;
		}
		return null;
	}

	/** Remet les gonds d'un battant vers l'exterieur, et l'ouvre ou le ferme. */
	private static void regler(World w, BlockPos pos, DoorHingeSide gonds, boolean ouvert) {
		BlockPos bas = w.getBlockState(pos).get(DoorBlock.HALF) == net.minecraft.state.properties.DoubleBlockHalf.LOWER ? pos : pos.down();
		for (BlockPos p : new BlockPos[]{bas, bas.up()}) {
			BlockState s = w.getBlockState(p);
			if (s.getBlock() instanceof DoorBlock)
				w.setBlockState(p, s.with(DoorBlock.HINGE, gonds).with(DoorBlock.OPEN, ouvert), 2 | 16);
		}
	}

	private static boolean aLaMain(BlockState s) {
		return s.getBlock() instanceof DoorBlock && s.getMaterial() != Material.IRON;
	}

	/** Des deux cotes (joueur et serveur), juste avant que Minecraft n'ouvre la porte cliquee : les deux battants bougent au meme instant. */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void clic(PlayerInteractEvent.RightClickBlock e) {
		PlayerEntity p = e.getPlayer();
		World w = e.getWorld();
		BlockState s = w.getBlockState(e.getPos());
		if (e.getHand() != Hand.MAIN_HAND || e.getUseBlock() == Event.Result.DENY || p.isSpectator() || !aLaMain(s))
			return;
		// dans ces deux cas la porte ne s'ouvrira pas : accroupi avec un objet en main, ou le Ligavox qui garde le clic pour lui
		if (p.isSecondaryUseActive() && !(p.getHeldItemMainhand().isEmpty() && p.getHeldItemOffhand().isEmpty())
				|| p.getHeldItemMainhand().getItem() instanceof Ligavox)
			return;
		BlockPos q = autre(w, e.getPos(), s);
		if (q == null) {
			q = malPosee(w, e.getPos(), s);
			if (q == null)
				return;
			boolean ouvre = !s.get(DoorBlock.OPEN), droite = q.equals(e.getPos().offset(s.get(DoorBlock.FACING).rotateY()));
			regler(w, e.getPos(), droite ? DoorHingeSide.LEFT : DoorHingeSide.RIGHT, ouvre);
			regler(w, q, droite ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT, ouvre);
			w.playEvent(p, ouvre ? 1006 : 1012, e.getPos(), 0);
			e.setCancellationResult(net.minecraft.util.ActionResultType.func_233537_a_(w.isRemote));
			e.setCanceled(true);
			return;
		}
		BlockState o = w.getBlockState(q);
		boolean ouvrir = !s.get(DoorBlock.OPEN);
		if (o.get(DoorBlock.OPEN) != ouvrir)
			w.setBlockState(q, o.with(DoorBlock.OPEN, ouvrir), 10);
	}
}
