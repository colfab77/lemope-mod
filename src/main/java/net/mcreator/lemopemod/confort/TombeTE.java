package net.mcreator.lemopemod.confort;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.network.NetworkManager;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.ExperienceOrbEntity;
import net.minecraft.block.BlockState;

import java.util.UUID;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

/** Ce que garde une tombe : le nom du mort, le jour, ses objets (avec la case d'ou ils viennent) et son experience. */
public class TombeTE extends TileEntity {
	/** Un objet et la case de l'inventaire ou il etait (-1 : inconnue). */
	static class Objet {
		final ItemStack pile;
		final int place;

		Objet(ItemStack pile, int place) {
			this.pile = pile;
			this.place = place;
		}
	}

	private UUID mort;
	public String nom = "";
	public long jour;
	private int xp;
	private final List<Objet> objets = new ArrayList<>();

	public TombeTE() {
		super(Tombe.tombeTE);
	}

	void remplir(PlayerEntity p, List<Objet> contenu, int xp) {
		this.mort = p.getUniqueID();
		this.nom = p.getGameProfile().getName();
		this.jour = p.world.getDayTime() / 24000 + 1;
		this.xp = xp;
		this.objets.addAll(contenu);
		markDirty();
		world.notifyBlockUpdate(pos, getBlockState(), getBlockState(), 3);
	}

	public boolean estA(PlayerEntity p) {
		return p.getUniqueID().equals(mort);
	}

	/** Le joueur reprend tout, chaque objet a sa place si elle est libre. Ce qui ne tient pas reste dans la tombe. */
	void rendre(ServerPlayerEntity p) {
		if (xp > 0)
			p.giveExperiencePoints(xp);
		xp = 0;
		// d'abord les places d'origine, pour que rien d'autre ne vienne les occuper
		for (Iterator<Objet> it = objets.iterator(); it.hasNext();) {
			Objet o = it.next();
			if (o.place >= 0 && o.place < p.inventory.getSizeInventory() && p.inventory.getStackInSlot(o.place).isEmpty()) {
				p.inventory.setInventorySlotContents(o.place, o.pile);
				it.remove();
			}
		}
		for (Iterator<Objet> it = objets.iterator(); it.hasNext();) {
			Objet o = it.next();
			// en creatif, un inventaire plein detruirait l'objet
			if (p.isCreative() && p.inventory.getFirstEmptyStack() < 0)
				break;
			p.inventory.addItemStackToInventory(o.pile);
			if (o.pile.isEmpty())
				it.remove();
		}
		p.container.detectAndSendChanges();
		markDirty();
		ServerWorld w = (ServerWorld) world;
		if (!objets.isEmpty()) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Ton inventaire est plein : la tombe garde encore " + objets.size()
					+ (objets.size() > 1 ? " piles." : " pile.")), true);
			return;
		}
		w.spawnParticle(ParticleTypes.SOUL, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 20, 0.3, 0.4, 0.3, 0.03);
		w.playSound(null, pos, SoundEvents.BLOCK_RESPAWN_ANCHOR_DEPLETE, SoundCategory.BLOCKS, 0.6f, 1.3f);
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Tu as repris tes affaires. La tombe s'efface."), true);
		w.removeBlock(pos, false);
	}

	/** La tombe est detruite : tout tombe au sol. */
	void repandre() {
		if (world == null || world.isRemote)
			return;
		for (Objet o : objets)
			InventoryHelper.spawnItemStack(world, pos.getX(), pos.getY(), pos.getZ(), o.pile);
		objets.clear();
		if (xp > 0)
			world.addEntity(new ExperienceOrbEntity(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, xp));
		xp = 0;
	}

	@Override
	public void read(BlockState s, CompoundNBT n) {
		super.read(s, n);
		mort = n.hasUniqueId("mort") ? n.getUniqueId("mort") : null;
		nom = n.getString("nom");
		jour = n.getLong("jour");
		xp = n.getInt("xp");
		objets.clear();
		ListNBT l = n.getList("objets", 10);
		for (int i = 0; i < l.size(); i++) {
			CompoundNBT o = l.getCompound(i);
			ItemStack pile = ItemStack.read(o);
			if (!pile.isEmpty())
				objets.add(new Objet(pile, o.getInt("place")));
		}
	}

	private CompoundNBT inscription(CompoundNBT n) {
		super.write(n);
		if (mort != null)
			n.putUniqueId("mort", mort);
		n.putString("nom", nom);
		n.putLong("jour", jour);
		return n;
	}

	@Override
	public CompoundNBT write(CompoundNBT n) {
		inscription(n);
		n.putInt("xp", xp);
		ListNBT l = new ListNBT();
		for (Objet o : objets) {
			CompoundNBT c = o.pile.write(new CompoundNBT());
			c.putInt("place", o.place);
			l.add(c);
		}
		n.put("objets", l);
		return n;
	}

	/** Les autres joueurs voient l'inscription, pas le contenu. */
	@Override
	public CompoundNBT getUpdateTag() {
		return inscription(new CompoundNBT());
	}

	@Override
	public SUpdateTileEntityPacket getUpdatePacket() {
		return new SUpdateTileEntityPacket(pos, 0, getUpdateTag());
	}

	@Override
	public void onDataPacket(NetworkManager net, SUpdateTileEntityPacket pkt) {
		read(getBlockState(), pkt.getNbtCompound());
	}
}
