package net.mcreator.lemopemod.cuisine;

import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.crafting.ICraftingRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.ui.LemopeMenu;

import java.util.Optional;

/**
 * Fenetre de l'atelier de cuisine : grille 3 x 3 (cases 0 a 8) et le plat (case 9).
 * Le plat se calcule cote serveur a chaque changement de la grille ; le prendre consomme les ingredients
 * (et rend les restes : bols, seaux, fioles...).
 */
public class AtelierMenu extends LemopeMenu {
	public static final int RESULTAT = 9;
	private boolean calcul;

	public AtelierMenu(int id, PlayerInventory inv, PacketBuffer extraData) {
		super(AtelierCuisine.menu, id, inv, extraData, 10, false);
		this.internal = new Grille();
		checkDistanceToPos = true;
		for (int i = 0; i < 9; i++)
			slot(i, 30 + (i % 3) * 18, 17 + (i / 3) * 18);
		custom(RESULTAT, new SlotItemHandler(internal, RESULTAT, 124, 35) {
			@Override
			public boolean isItemValid(ItemStack s) {
				return false;
			}

			@Override
			public ItemStack decrStackSize(int n) {
				return super.decrStackSize(getStack().getCount()); // le plat se prend en entier
			}

			@Override
			public ItemStack onTake(PlayerEntity j, ItemStack s) {
				cuisiner(j);
				return super.onTake(j, s);
			}
		});
		keepOnClose(RESULTAT); // le plat montre n'est pas encore fait : il ne doit pas etre rendu
		playerInventory(inv, 8, 84);
	}

	/** Les cases de la grille : un changement recalcule le plat. */
	private class Grille extends ItemStackHandler {
		Grille() {
			super(10);
		}

		@Override
		protected void onContentsChanged(int slot) {
			if (slot < RESULTAT)
				recalculer();
		}
	}

	private CraftingInventory grille() {
		CraftingInventory c = new CraftingInventory(new Container(null, -1) {
			@Override
			public boolean canInteractWith(PlayerEntity p) {
				return true;
			}
		}, 3, 3);
		for (int i = 0; i < 9; i++)
			c.setInventorySlotContents(i, internal.getStackInSlot(i).copy());
		return c;
	}

	private Optional<ICraftingRecipe> recette(CraftingInventory c) {
		return world.getRecipeManager().getRecipe(AtelierCuisine.TYPE, c, world);
	}

	void recalculer() {
		if (world.isRemote || calcul)
			return;
		calcul = true;
		CraftingInventory c = grille();
		ItemStack plat = recette(c).map(r -> r.getCraftingResult(c)).orElse(ItemStack.EMPTY);
		((ItemStackHandler) internal).setStackInSlot(RESULTAT, plat);
		calcul = false;
	}

	/** Le joueur prend le plat : on retire un de chaque ingredient et on rend les restes. */
	private void cuisiner(PlayerEntity j) {
		if (world.isRemote)
			return;
		ItemStack pasPris = internal.getStackInSlot(RESULTAT).copy(); // maj+clic avec un sac plein : le reste du plat
		if (!pasPris.isEmpty() && !j.inventory.addItemStackToInventory(pasPris))
			j.dropItem(pasPris, false);
		CraftingInventory c = grille();
		Optional<ICraftingRecipe> r = recette(c);
		NonNullList<ItemStack> restes = r.isPresent() ? r.get().getRemainingItems(c) : NonNullList.withSize(9, ItemStack.EMPTY);
		calcul = true;
		for (int i = 0; i < 9; i++) {
			ItemStack s = internal.getStackInSlot(i);
			if (!s.isEmpty()) {
				s = s.copy();
				s.shrink(1);
				((ItemStackHandler) internal).setStackInSlot(i, s);
			}
			ItemStack reste = restes.get(i);
			if (reste.isEmpty())
				continue;
			if (internal.getStackInSlot(i).isEmpty())
				((ItemStackHandler) internal).setStackInSlot(i, reste);
			else if (!j.inventory.addItemStackToInventory(reste))
				j.dropItem(reste, false);
		}
		calcul = false;
		world.playSound(null, j.getPosition(), SoundEvents.BLOCK_WOOD_HIT, SoundCategory.BLOCKS, 0.5F, 1.4F);
		recalculer();
	}
}
