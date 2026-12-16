package net.mcreator.lemopemod.familier;

import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.capabilities.Capability;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResult;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.container.Slot;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;

import javax.annotation.Nullable;
import javax.annotation.Nonnull;

import java.util.List;

import io.netty.buffer.Unpooled;

/**
 * Sac des liens (retour du 16 decembre 2026) : un sac qui ne prend que des orbes des liens (vides ou habitees),
 * pour emmener toute une ecurie d'une dimension a l'autre en n'occupant qu'une case.
 */
public class SacDesLiens extends Item {
	public static final int PLACES = 9;

	public SacDesLiens() {
		super(new Item.Properties().group(CreaturesItemGroup.tab).maxStackSize(1).rarity(Rarity.UNCOMMON));
		setRegistryName("sac_des_liens");
	}

	static boolean estOrbe(ItemStack s) {
		return !s.isEmpty() && (s.getItem() == Familiers.orbe || s.getItem() == Familiers.orbePleine);
	}

	@Override
	public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
		int n = 0;
		ItemStackHandler h = inventaire(stack);
		if (h != null)
			for (int i = 0; i < h.getSlots(); i++) {
				ItemStack o = h.getStackInSlot(i);
				if (o.getItem() == Familiers.orbePleine) {
					n++;
					CompoundNBT f = o.getChildTag(OrbeDesLiens.TAG);
					if (f != null)
						tooltip.add(new StringTextComponent(TextFormatting.AQUA + "• " + f.getString("Nom")));
				}
			}
		tooltip.add(new StringTextComponent(TextFormatting.GRAY + "" + n + " familier(s) sur " + PLACES + " places."));
		tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit pour l'ouvrir. N'accepte que les orbes des liens."));
	}

	@Nullable
	private static ItemStackHandler inventaire(ItemStack stack) {
		return (ItemStackHandler) stack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).orElse(null);
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		if (joueur instanceof ServerPlayerEntity) {
			BlockPos pos = joueur.getPosition();
			byte m = (byte) (main == Hand.MAIN_HAND ? 0 : 1);
			NetworkHooks.openGui((ServerPlayerEntity) joueur, new INamedContainerProvider() {
				@Override
				public ITextComponent getDisplayName() {
					return new StringTextComponent("Sac des liens");
				}

				@Override
				public Container createMenu(int id, PlayerInventory inv, PlayerEntity p) {
					PacketBuffer b = new PacketBuffer(Unpooled.buffer());
					b.writeBlockPos(pos);
					b.writeByte(m);
					return new Menu(id, inv, b);
				}
			}, buf -> {
				buf.writeBlockPos(pos);
				buf.writeByte(m);
			});
			world.playSound(null, pos, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, SoundCategory.PLAYERS, 0.8F, 1.2F);
		}
		return ActionResult.resultSuccess(s);
	}

	@Override
	public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundNBT compound) {
		return new Contenu();
	}

	// le contenu suit l'objet jusqu'au client (bulle d'aide, fenetre)
	@Override
	public CompoundNBT getShareTag(ItemStack stack) {
		CompoundNBT nbt = super.getShareTag(stack);
		ItemStackHandler h = inventaire(stack);
		if (h != null) {
			if (nbt == null)
				nbt = new CompoundNBT();
			else
				nbt = nbt.copy();
			nbt.put("Inventory", h.serializeNBT());
		}
		return nbt;
	}

	@Override
	public void readShareTag(ItemStack stack, @Nullable CompoundNBT nbt) {
		super.readShareTag(stack, nbt);
		ItemStackHandler h = inventaire(stack);
		if (nbt != null && h != null && nbt.contains("Inventory"))
			h.deserializeNBT(nbt.getCompound("Inventory"));
	}

	private static class Contenu implements ICapabilitySerializable<CompoundNBT> {
		private final ItemStackHandler h = new ItemStackHandler(PLACES) {
			@Override
			public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
				return estOrbe(stack);
			}
		};
		private final LazyOptional<ItemStackHandler> opt = LazyOptional.of(() -> h);

		@Override
		public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
			return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY ? opt.cast() : LazyOptional.empty();
		}

		@Override
		public CompoundNBT serializeNBT() {
			return h.serializeNBT();
		}

		@Override
		public void deserializeNBT(CompoundNBT nbt) {
			h.deserializeNBT(nbt);
		}
	}

	// ---------------------------------------------------------------- fenetre
	public static class Menu extends LemopeMenu {
		/** La case de l'inventaire qui tient le sac : on ne peut pas la bouger tant que le sac est ouvert. */
		private int caseSac = -1;

		public Menu(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(Familiers.menuSac, id, inv, extraData, PLACES, true);
			for (int i = 0; i < PLACES; i++)
				filtered(i, 11 + i * 18, 26, SacDesLiens::estOrbe);
			playerInventory(inv, 11, 70);
			if (inv.getCurrentItem().getItem() instanceof SacDesLiens)
				for (int i = 0; i < inventorySlots.size(); i++) {
					Slot s = inventorySlots.get(i);
					if (s.inventory == inv && s.getSlotIndex() == inv.currentItem)
						caseSac = i;
				}
		}

		@Override
		public ItemStack slotClick(int slotId, int dragType, ClickType type, PlayerEntity player) {
			if (slotId >= 0 && slotId == caseSac)
				return ItemStack.EMPTY;
			if (type == ClickType.SWAP && (dragType == player.inventory.currentItem && caseSac >= 0 || dragType == 40))
				return ItemStack.EMPTY;
			return super.slotClick(slotId, dragType, type, player);
		}

		@Override
		public boolean canInteractWith(PlayerEntity player) {
			return player.getHeldItemMainhand().getItem() instanceof SacDesLiens || player.getHeldItemOffhand().getItem() instanceof SacDesLiens;
		}
	}
}
