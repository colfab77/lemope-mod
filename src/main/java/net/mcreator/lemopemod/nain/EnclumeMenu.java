package net.mcreator.lemopemod.nain;

import net.minecraftforge.items.ItemHandlerHelper;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.IntArray;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;

import net.mcreator.lemopemod.ui.LemopeMenu;

import java.util.List;

/**
 * Fenetre de l'enclume runique. Les objets poses sont rendus a la fermeture.
 * Cases : 0 objet a graver, 1 rune, 2 renfort (2 lingots de ferrocendre ou de mithril).
 * Boutons : 0 retirer la derniere rune, 1 renforcer, 10 a 12 = un coup de marteau (rate, bon, parfait).
 * Trois coups pour graver une rune : 0-2 points = niveau I, 3-5 = II, 6 (trois coups parfaits) = III.
 */
public class EnclumeMenu extends LemopeMenu {
	public static final int OBJET = 0, RUNE = 1, RENFORT = 2;
	public static final int COUPS = 3;
	public static final int B_RETIRER = 0, B_RENFORCER = 1, B_FRAPPE = 10;
	/** 0 : coups donnes, 1 : points, 2 : dernier coup (-1 aucun, 0 rate, 1 bon, 2 parfait) */
	public final IntArray data = new IntArray(3);

	public EnclumeMenu(int id, PlayerInventory inv, PacketBuffer extraData) {
		super(Runes.enclumeMenu, id, inv, extraData, 3, false);
		checkDistanceToPos = true;
		filtered(OBJET, 26, 30, s -> Runes.categorie(s) != null);
		filtered(RUNE, 80, 30, s -> s.getItem() instanceof Runes.RuneItem);
		filtered(RENFORT, 134, 30, EnclumeMenu::renfort);
		playerInventory(inv, 8, 130);
		data.set(2, -1);
		trackIntArray(data);
	}

	static boolean renfort(ItemStack s) {
		Item i = s.getItem();
		return i != null && (i == MineraisNains.Minerai.FERROCENDRE.lingot || i == MineraisNains.Minerai.MITHRIL.lingot);
	}

	/** Metal qu'apporte le renfort pose (2 ferrocendre, 3 mithril, 0 rien). */
	public static int metalRenfort(ItemStack s) {
		if (s.isEmpty())
			return 0;
		return s.getItem() == MineraisNains.Minerai.MITHRIL.lingot ? 3 : s.getItem() == MineraisNains.Minerai.FERROCENDRE.lingot ? 2 : 0;
	}

	private void dire(ServerPlayerEntity p, TextFormatting c, String s) {
		p.sendStatusMessage(new StringTextComponent(c + s), true);
	}

	private void remettre() {
		data.set(0, 0);
		data.set(1, 0);
	}

	private void son(ServerPlayerEntity p, net.minecraft.util.SoundEvent s, float volume, float hauteur) {
		p.world.playSound(null, new BlockPos(x, y, z), s, SoundCategory.BLOCKS, volume, hauteur);
	}

	private void etincelles(ServerPlayerEntity p, int n, boolean feu) {
		if (p.world instanceof ServerWorld)
			((ServerWorld) p.world).spawnParticle(feu ? ParticleTypes.LAVA : ParticleTypes.CRIT, x + 0.5, y + 1.05, z + 0.5, n, 0.25, 0.05, 0.25, 0.1);
	}

	@Override
	public void onButton(ServerPlayerEntity p, int b) {
		ItemStack objet = stackIn(OBJET);
		if (b == B_RETIRER) {
			remettre();
			List<Runes.Gravure> l = Runes.gravures(objet);
			if (l.isEmpty()) {
				dire(p, TextFormatting.YELLOW, "Pas de rune à retirer.");
				return;
			}
			Runes.Gravure g = l.remove(l.size() - 1);
			Runes.ecrire(objet, l);
			ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(g.rune.item));
			son(p, SoundEvents.BLOCK_GRINDSTONE_USE, 0.8F, 1.0F);
			dire(p, TextFormatting.GRAY, "Rune " + g.rune.nom + " retirée (elle revient, son niveau est perdu).");
			customSlots.get(OBJET).onSlotChanged();
			return;
		}
		if (b == B_RENFORCER) {
			remettre();
			ItemStack r = stackIn(RENFORT);
			int m = metalRenfort(r);
			if (Runes.categorie(objet) == null || m == 0) {
				dire(p, TextFormatting.YELLOW, "Pose l'objet et 2 lingots de ferrocendre (2 runes) ou de mithril (3 runes).");
				return;
			}
			if (Runes.metal(objet) >= m) {
				dire(p, TextFormatting.YELLOW, "Cet objet est déjà renforcé au " + Runes.nomMetal(Runes.metal(objet)) + ".");
				return;
			}
			if (r.getCount() < 2) {
				dire(p, TextFormatting.YELLOW, "Il faut 2 lingots pour renforcer.");
				return;
			}
			r.shrink(2);
			Runes.setMetal(objet, m);
			customSlots.get(RENFORT).onSlotChanged();
			customSlots.get(OBJET).onSlotChanged();
			son(p, SoundEvents.BLOCK_ANVIL_USE, 1F, 0.7F);
			etincelles(p, 20, true);
			dire(p, TextFormatting.GOLD, "Objet renforcé au " + Runes.nomMetal(m) + " : " + m + " emplacements de runes.");
			return;
		}
		if (b >= B_FRAPPE && b <= B_FRAPPE + 2) {
			ItemStack rune = stackIn(RUNE);
			String refus = Runes.refus(objet, rune);
			if (refus != null) {
				remettre();
				dire(p, TextFormatting.YELLOW, refus);
				return;
			}
			int q = b - B_FRAPPE;
			data.set(0, data.get(0) + 1);
			data.set(1, data.get(1) + q);
			data.set(2, q);
			son(p, SoundEvents.BLOCK_ANVIL_LAND, q == 0 ? 0.4F : 0.7F, q == 2 ? 1.5F : q == 1 ? 1.15F : 0.7F);
			etincelles(p, q == 2 ? 14 : q == 1 ? 6 : 2, false);
			if (data.get(0) < COUPS)
				return;
			int points = data.get(1);
			int niveau = points >= 6 ? 3 : points >= 3 ? 2 : 1;
			Runes.Rune r = ((Runes.RuneItem) rune.getItem()).rune;
			List<Runes.Gravure> l = Runes.gravures(objet);
			l.add(new Runes.Gravure(r, niveau));
			Runes.ecrire(objet, l);
			rune.shrink(1);
			customSlots.get(RUNE).onSlotChanged();
			customSlots.get(OBJET).onSlotChanged();
			remettre();
			son(p, SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, 1F, 0.8F + 0.15F * niveau);
			etincelles(p, 25, true);
			dire(p, r.couleur, "Rune " + r.nom + " gravée, niveau " + Runes.romain(niveau)
					+ (niveau == 3 ? " : frappe parfaite !" : niveau == 2 ? " : belle frappe." : " : frappe maladroite."));
		}
	}
}
