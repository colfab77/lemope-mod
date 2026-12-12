package net.mcreator.lemopemod.elfe;

import net.minecraftforge.items.ItemStackHandler;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.LemopeMenu;

import java.util.List;
import java.util.ArrayList;

/**
 * Fenetre de l'autel de la Sylve. Case 0 : l'arc. Cases 1 a 3 : les encoches, qui montrent les glyphes graves dans l'arc.
 * Poser un glyphe dans une encoche le grave ; le reprendre le retire de l'arc (il revient). Sans arc, les encoches sont fermees.
 * Seul l'arc est rendu a la fermeture : les glyphes des encoches sont dans l'arc.
 */
public class AutelMenu extends LemopeMenu {
	public static final int ARC = 0;
	public static final int[] ENCOCHES = {1, 2, 3};

	public AutelMenu(int id, PlayerInventory inv, PacketBuffer extraData) {
		super(AutelSylve.menu, id, inv, extraData, 4, false);
		this.internal = new Encoches();
		checkDistanceToPos = true;
		filtered(ARC, 80, 46, s -> s.getItem() instanceof ArcsSylve.ArcSylveItem);
		filtered(1, 80, 16, this::glyphePosable);
		filtered(2, 44, 46, this::glyphePosable);
		filtered(3, 116, 46, this::glyphePosable);
		keepOnClose(1, 2, 3);
		playerInventory(inv, 8, 96);
	}

	public boolean aUnArc() {
		return internal.getStackInSlot(ARC).getItem() instanceof ArcsSylve.ArcSylveItem;
	}

	private boolean glyphePosable(ItemStack s) {
		return s.getItem() instanceof ArcsSylve.GlypheItem && aUnArc();
	}

	/** Les cases de l'autel : tiennent l'arc et ses encoches a jour l'un par rapport a l'autre. */
	private class Encoches extends ItemStackHandler {
		private boolean occupe = false;

		Encoches() {
			super(4);
		}

		@Override
		public int getSlotLimit(int slot) {
			return 1;
		}

		@Override
		protected void onContentsChanged(int slot) {
			if (occupe)
				return;
			occupe = true;
			try {
				if (slot == ARC)
					remplir();
				else
					graver();
			} finally {
				occupe = false;
			}
		}

		/** Un arc arrive (ou part) : les encoches montrent ses glyphes (ou se vident). */
		private void remplir() {
			for (int i : ENCOCHES)
				setStackInSlot(i, ItemStack.EMPTY);
			ItemStack arc = getStackInSlot(ARC);
			if (!(arc.getItem() instanceof ArcsSylve.ArcSylveItem))
				return;
			List<ArcsSylve.Glyphe> l = ArcsSylve.glyphes(arc);
			for (int k = 0; k < l.size() && k < ENCOCHES.length; k++)
				if (l.get(k).item != null)
					setStackInSlot(ENCOCHES[k], new ItemStack(l.get(k).item));
		}

		/** Une encoche a change : on reecrit les glyphes de l'arc. */
		private void graver() {
			ItemStack arc = getStackInSlot(ARC);
			if (!(arc.getItem() instanceof ArcsSylve.ArcSylveItem))
				return;
			int avant = ArcsSylve.glyphes(arc).size();
			List<ArcsSylve.Glyphe> l = new ArrayList<>();
			for (int i : ENCOCHES) {
				ItemStack s = getStackInSlot(i);
				if (s.getItem() instanceof ArcsSylve.GlypheItem)
					l.add(((ArcsSylve.GlypheItem) s.getItem()).glyphe);
			}
			ArcsSylve.ecrire(arc, l);
			if (world.isRemote || l.size() == avant)
				return;
			BlockPos p = new BlockPos(x, y, z);
			if (l.size() > avant) {
				world.playSound(null, p, SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.BLOCKS, 1F, 1.4F);
				if (world instanceof ServerWorld)
					((ServerWorld) world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, x + 0.5, y + 1.0, z + 0.5, 14, 0.35, 0.2, 0.35, 0);
			} else
				world.playSound(null, p, SoundEvents.BLOCK_GRINDSTONE_USE, SoundCategory.BLOCKS, 0.6F, 1.6F);
		}
	}
}
