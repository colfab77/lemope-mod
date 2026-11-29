package net.mcreator.lemopemod.invocation;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.NonNullList;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.inventory.Inventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

/**
 * Le coffre du carrosse : 27 cases, gardées dans les données de la créature (rien ne se perd à la sauvegarde).
 * Si le carrosse meurt, son contenu tombe par terre.
 */
public class CoffreCarrosse extends Inventory {
	private static final String CLE = "lemope_coffre";
	private final Entity carrosse;

	private CoffreCarrosse(Entity carrosse) {
		super(27);
		this.carrosse = carrosse;
		NonNullList<ItemStack> liste = NonNullList.withSize(27, ItemStack.EMPTY);
		ItemStackHelper.loadAllItems(carrosse.getPersistentData().getCompound(CLE), liste);
		for (int i = 0; i < 27; i++)
			setInventorySlotContents(i, liste.get(i));
	}

	@Override
	public void markDirty() {
		super.markDirty();
		sauver();
	}

	@Override
	public void closeInventory(PlayerEntity joueur) {
		super.closeInventory(joueur);
		sauver();
		carrosse.world.playSound(null, carrosse.getPosition(), SoundEvents.BLOCK_CHEST_CLOSE, SoundCategory.NEUTRAL, 0.8f, 0.9f);
	}

	@Override
	public boolean isUsableByPlayer(PlayerEntity joueur) {
		return carrosse.isAlive() && joueur.getDistanceSq(carrosse) < 8 * 8;
	}

	private void sauver() {
		NonNullList<ItemStack> liste = NonNullList.withSize(27, ItemStack.EMPTY);
		for (int i = 0; i < 27; i++)
			liste.set(i, getStackInSlot(i));
		CompoundNBT tag = new CompoundNBT();
		ItemStackHelper.saveAllItems(tag, liste, true);
		carrosse.getPersistentData().put(CLE, tag);
	}

	public static void ouvrir(PlayerEntity joueur, Entity carrosse) {
		CoffreCarrosse coffre = new CoffreCarrosse(carrosse);
		joueur.openContainer(new SimpleNamedContainerProvider((id, inv, p) -> ChestContainer.createGeneric9X3(id, inv, coffre),
				new StringTextComponent("Coffre du carrosse")));
		carrosse.world.playSound(null, carrosse.getPosition(), SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.NEUTRAL, 0.8f, 0.9f);
	}

	/** Fait tomber le contenu (appelé à la mort du carrosse). */
	public static void vider(Entity carrosse) {
		if (!carrosse.getPersistentData().contains(CLE))
			return;
		NonNullList<ItemStack> liste = NonNullList.withSize(27, ItemStack.EMPTY);
		ItemStackHelper.loadAllItems(carrosse.getPersistentData().getCompound(CLE), liste);
		for (ItemStack it : liste)
			if (!it.isEmpty())
				carrosse.entityDropItem(it);
		carrosse.getPersistentData().remove(CLE);
	}
}
