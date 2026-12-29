package net.mcreator.lemopemod.ui;

import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.fml.network.IContainerFactory;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.event.RegistryEvent;

import net.minecraft.world.World;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.Slot;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

import java.util.function.Supplier;
import java.util.function.Predicate;
import java.util.Map;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Set;

import io.netty.buffer.Unpooled;

/**
 * Base commune de toutes les fenetres du mod (cote logique, client et serveur).
 *
 * Remplace les ~400 a 1100 lignes copiees par MCreator dans chaque fenetre :
 * - lecture de la position et liaison a l'inventaire d'un bloc, d'une entite ou de l'objet tenu ;
 * - cases du joueur toujours au meme endroit (inventaire + barre rapide) ;
 * - maj+clic qui respecte les cases interdites ;
 * - objets rendus au joueur a la fermeture quand la fenetre n'a pas d'inventaire propre ;
 * - fermeture automatique si le joueur s'eloigne du bloc ou de l'entite ;
 * - boutons executes uniquement cote serveur (voir {@link LemopeUiNetwork}).
 *
 * Implemente toujours Supplier&lt;Map&lt;Integer, Slot&gt;&gt; pour que les anciennes procedures
 * qui lisent les cases via player.openContainer continuent de fonctionner.
 */
public abstract class LemopeMenu extends Container implements Supplier<Map<Integer, Slot>> {
	public final World world;
	public final PlayerEntity entity;
	public int x, y, z;
	protected IItemHandler internal;
	protected boolean bound = false;
	/** Ce a quoi la fenetre est liee, pour verifier la distance. */
	private TileEntity boundTile = null;
	private Entity boundEntity = null;
	protected final Map<Integer, Slot> customSlots = new HashMap<>();
	private final Set<Integer> keepOnClose = new HashSet<>();
	private int customCount = 0;
	/** Position des cases du joueur, lue par l'ecran pour dessiner le bloc "Inventaire". */
	public int playerInvX = 8, playerInvY = 84;
	/** Si vrai, la fenetre se ferme quand le joueur s'eloigne de x,y,z (tables sans inventaire). */
	protected boolean checkDistanceToPos = false;

	protected LemopeMenu(ContainerType<?> type, int id, PlayerInventory inv, PacketBuffer extraData, int size, boolean allowBinding) {
		super(type, id);
		this.entity = inv.player;
		this.world = inv.player.world;
		this.internal = new ItemStackHandler(size);
		if (extraData != null && extraData.readableBytes() >= 8) {
			BlockPos pos = extraData.readBlockPos();
			this.x = pos.getX();
			this.y = pos.getY();
			this.z = pos.getZ();
			if (allowBinding)
				bind(pos, extraData);
		}
	}

	private void bind(BlockPos pos, PacketBuffer extraData) {
		if (extraData.readableBytes() == 1) { // lie a l'objet tenu
			byte hand = extraData.readByte();
			ItemStack stack = hand == 0 ? entity.getHeldItemMainhand() : entity.getHeldItemOffhand();
			stack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).ifPresent(cap -> {
				this.internal = cap;
				this.bound = true;
			});
		} else if (extraData.readableBytes() > 1) { // lie a une entite
			extraData.readByte();
			Entity ent = world.getEntityByID(extraData.readVarInt());
			if (ent != null)
				ent.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).ifPresent(cap -> {
					this.internal = cap;
					this.bound = true;
					this.boundEntity = ent;
				});
		} else { // lie a un bloc
			TileEntity te = world.getTileEntity(pos);
			if (te != null)
				te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).ifPresent(cap -> {
					this.internal = cap;
					this.bound = true;
					this.boundTile = te;
				});
		}
	}

	/** Lie la fenetre a l'inventaire d'un bloc qui ne le montre pas aux entonnoirs (voir utilitaires/EtabliMenu). */
	protected void lier(IItemHandler inventaire, TileEntity te) {
		this.internal = inventaire;
		this.bound = true;
		this.boundTile = te;
	}

	// ---------------------------------------------------------------- cases

	/** Case normale (on pose et on reprend). */
	protected Slot slot(int index, int sx, int sy) {
		return slot(index, sx, sy, null, true);
	}

	/** Case de resultat : on reprend mais on ne pose pas. */
	protected Slot output(int index, int sx, int sy) {
		return slot(index, sx, sy, s -> false, true);
	}

	/** Case d'affichage (modele, recompense montree) : on ne pose pas et on ne reprend pas. */
	protected Slot display(int index, int sx, int sy) {
		return slot(index, sx, sy, s -> false, false);
	}

	/** Case qui n'accepte que certains objets. */
	protected Slot filtered(int index, int sx, int sy, Predicate<ItemStack> accept) {
		return slot(index, sx, sy, accept, true);
	}

	private Slot slot(int index, int sx, int sy, Predicate<ItemStack> accept, boolean canTake) {
		Slot s = this.addSlot(new SlotItemHandler(internal, index, sx, sy) {
			@Override
			public boolean isItemValid(ItemStack stack) {
				return accept == null ? super.isItemValid(stack) : accept.test(stack);
			}

			@Override
			public boolean canTakeStack(PlayerEntity player) {
				return canTake && super.canTakeStack(player);
			}

			/** Minecraft agrandit parfois la pile sur place : sans ceci, le bloc ne saurait pas qu'il doit etre sauvegarde. */
			@Override
			public void onSlotChanged() {
				super.onSlotChanged();
				if (boundTile != null && !world.isRemote)
					boundTile.markDirty();
			}
		});
		customSlots.put(index, s);
		if (!canTake)
			keepOnClose.add(index);
		customCount++;
		return s;
	}

	/** Case speciale fabriquee par la fenetre (ex. resultat d'atelier) : comptee comme case de la machine. */
	protected Slot custom(int index, Slot s) {
		this.addSlot(s);
		customSlots.put(index, s);
		customCount++;
		return s;
	}

	/** Les cases donnees ne sont pas rendues au joueur a la fermeture (affichage, contenu detruit...). */
	protected void keepOnClose(int... indexes) {
		for (int i : indexes)
			keepOnClose.add(i);
	}

	/** Ajoute l'inventaire (3 lignes) et la barre rapide du joueur, avec 4 pixels d'ecart. */
	protected void playerInventory(PlayerInventory inv, int px, int py) {
		this.playerInvX = px;
		this.playerInvY = py;
		for (int row = 0; row < 3; ++row)
			for (int col = 0; col < 9; ++col)
				this.addSlot(new Slot(inv, col + (row + 1) * 9, px + col * 18, py + row * 18));
		for (int col = 0; col < 9; ++col)
			this.addSlot(new Slot(inv, col, px + col * 18, py + 58));
	}

	public int customSlotCount() {
		return customCount;
	}

	public boolean isCustomSlot(Slot s) {
		return s.slotNumber < customCount;
	}

	@Override
	public Map<Integer, Slot> get() {
		return customSlots;
	}

	public ItemStack stackIn(int index) {
		Slot s = customSlots.get(index);
		return s == null ? ItemStack.EMPTY : s.getStack();
	}

	// ---------------------------------------------------------------- regles

	@Override
	public boolean canInteractWith(PlayerEntity player) {
		if (boundTile != null)
			return !boundTile.isRemoved() && player.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) <= 64;
		if (boundEntity != null)
			return boundEntity.isAlive() && player.getDistanceSq(boundEntity) <= 64;
		if (checkDistanceToPos)
			return player.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) <= 64;
		return true;
	}

	/** Vrai pour un simple coffre : la fenetre recoit alors les boutons « Trier » et la recherche (voir confort/Tri). */
	public boolean estCoffre() {
		return false;
	}

	/** Appele uniquement sur le serveur quand le joueur clique un bouton de l'ecran. */
	public void onButton(ServerPlayerEntity player, int buttonId) {
	}

	/** Appele uniquement sur le serveur, a chaque tick, tant que la fenetre est ouverte. */
	public void serverTick(ServerPlayerEntity player) {
	}

	/** Dependances standard pour appeler une ancienne procedure MCreator. */
	protected Map<String, Object> deps(PlayerEntity player) {
		Map<String, Object> m = new HashMap<>();
		m.put("world", player.world);
		m.put("x", x);
		m.put("y", y);
		m.put("z", z);
		m.put("entity", player);
		return m;
	}

	@Override
	public ItemStack transferStackInSlot(PlayerEntity player, int index) {
		Slot slot = this.inventorySlots.get(index);
		if (slot == null || !slot.getHasStack())
			return ItemStack.EMPTY;
		if (index < customCount && !slot.canTakeStack(player))
			return ItemStack.EMPTY;
		ItemStack stack = slot.getStack();
		ItemStack copy = stack.copy();
		int end = this.inventorySlots.size();
		if (index < customCount) {
			if (!this.mergeItemStack(stack, customCount, end, true))
				return ItemStack.EMPTY;
			slot.onSlotChange(stack, copy);
		} else if (!this.mergeItemStack(stack, 0, customCount, false)) {
			// pas de place dans la machine : on passe de l'inventaire a la barre rapide et inversement
			int hotbarStart = customCount + 27;
			if (index < hotbarStart) {
				if (!this.mergeItemStack(stack, hotbarStart, end, false))
					return ItemStack.EMPTY;
			} else if (!this.mergeItemStack(stack, customCount, hotbarStart, false)) {
				return ItemStack.EMPTY;
			}
		}
		if (stack.isEmpty())
			slot.putStack(ItemStack.EMPTY);
		else
			slot.onSlotChanged();
		if (stack.getCount() == copy.getCount())
			return ItemStack.EMPTY;
		slot.onTake(player, stack);
		return copy;
	}

	/** Comme la version de Minecraft, mais respecte isItemValid et la limite de chaque case. */
	@Override
	protected boolean mergeItemStack(ItemStack stack, int start, int end, boolean reverse) {
		boolean moved = false;
		if (stack.isStackable()) {
			for (int i = reverse ? end - 1 : start; !stack.isEmpty() && (reverse ? i >= start : i < end); i += reverse ? -1 : 1) {
				Slot slot = this.inventorySlots.get(i);
				ItemStack existing = slot.getStack();
				if (!existing.isEmpty() && slot.isItemValid(stack) && areItemsAndTagsEqual(stack, existing)) {
					int max = Math.min(slot.getSlotStackLimit(), stack.getMaxStackSize());
					int total = existing.getCount() + stack.getCount();
					if (total <= max) {
						stack.setCount(0);
						existing.setCount(total);
						slot.putStack(existing);
						moved = true;
					} else if (existing.getCount() < max) {
						stack.shrink(max - existing.getCount());
						existing.setCount(max);
						slot.putStack(existing);
						moved = true;
					}
				}
			}
		}
		if (!stack.isEmpty()) {
			for (int i = reverse ? end - 1 : start; reverse ? i >= start : i < end; i += reverse ? -1 : 1) {
				Slot slot = this.inventorySlots.get(i);
				if (slot.getStack().isEmpty() && slot.isItemValid(stack)) {
					int max = Math.min(slot.getSlotStackLimit(), stack.getMaxStackSize());
					slot.putStack(stack.split(Math.min(stack.getCount(), max)));
					slot.onSlotChanged();
					moved = true;
					break;
				}
			}
		}
		return moved;
	}

	@Override
	public void onContainerClosed(PlayerEntity player) {
		super.onContainerClosed(player);
		if (bound || !(player instanceof ServerPlayerEntity))
			return;
		ServerPlayerEntity sp = (ServerPlayerEntity) player;
		for (int i = 0; i < internal.getSlots(); ++i) {
			if (keepOnClose.contains(i))
				continue;
			ItemStack stack = internal.extractItem(i, internal.getStackInSlot(i).getCount(), false);
			if (stack.isEmpty())
				continue;
			if (!sp.isAlive() || sp.hasDisconnected())
				sp.dropItem(stack, false);
			else
				sp.inventory.placeItemBackInInventory(sp.world, stack);
		}
	}

	// ---------------------------------------------------------------- outils

	/** Cree le type de fenetre et l'enregistre sous son ancien nom (compatibilite). */
	public static <T extends Container> ContainerType<T> register(String name, IContainerFactory<T> factory) {
		ContainerType<T> type = new ContainerType<>(factory);
		type.setRegistryName(name);
		FMLJavaModLoadingContext.get().getModEventBus().addGenericListener(ContainerType.class,
				(RegistryEvent.Register<ContainerType<?>> event) -> event.getRegistry().register(type));
		return type;
	}

	/** Ouvre une fenetre liee a une simple position (sans inventaire de bloc). */
	public static void open(ServerPlayerEntity player, ITextComponent title, BlockPos pos, IContainerFactory<?> factory) {
		NetworkHooks.openGui(player, new INamedContainerProvider() {
			@Override
			public ITextComponent getDisplayName() {
				return title;
			}

			@Override
			public Container createMenu(int id, PlayerInventory inventory, PlayerEntity p) {
				return factory.create(id, inventory, new PacketBuffer(Unpooled.buffer()).writeBlockPos(pos));
			}
		}, pos);
	}
}
