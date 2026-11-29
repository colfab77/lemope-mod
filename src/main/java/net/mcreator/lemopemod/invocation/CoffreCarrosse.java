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

	/** Le sac d'une créature (carrosse, squelette fermier...), ouvert ou non. */
	public static CoffreCarrosse de(Entity e) {
		// une seule instance par créature : la fenêtre ouverte et le travail du fermier partagent le même sac
		return OUVERTS.computeIfAbsent(e, CoffreCarrosse::new);
	}

	private static final java.util.Map<Entity, CoffreCarrosse> OUVERTS = new java.util.WeakHashMap<>();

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

	public void sauver() {
		NonNullList<ItemStack> liste = NonNullList.withSize(27, ItemStack.EMPTY);
		for (int i = 0; i < 27; i++)
			liste.set(i, getStackInSlot(i));
		CompoundNBT tag = new CompoundNBT();
		ItemStackHelper.saveAllItems(tag, liste, true);
		carrosse.getPersistentData().put(CLE, tag);
	}

	public static void ouvrir(PlayerEntity joueur, Entity carrosse) {
		ouvrir(joueur, carrosse, "Coffre du carrosse");
	}

	public static void ouvrir(PlayerEntity joueur, Entity carrosse, String titre) {
		CoffreCarrosse coffre = de(carrosse);
		joueur.openContainer(new SimpleNamedContainerProvider((id, inv, p) -> ChestContainer.createGeneric9X3(id, inv, coffre),
				new StringTextComponent(titre)));
		carrosse.world.playSound(null, carrosse.getPosition(), SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.NEUTRAL, 0.8f, 0.9f);
	}

	/** La créature quitte le monde (chunk déchargé...) : on sauve et on libère la mémoire. */
	public static void oublier(Entity e) {
		CoffreCarrosse c = OUVERTS.remove(e);
		if (c != null)
			c.sauver();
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
		OUVERTS.remove(carrosse);
	}
}
