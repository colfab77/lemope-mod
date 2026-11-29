package net.mcreator.lemopemod.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.item.RobenecromancienItem;
import net.mcreator.lemopemod.item.ArmureroidessqueletteItem;
import net.mcreator.lemopemod.item.ArmureguerriernecomancienItem;
import net.mcreator.lemopemod.item.AmulettemananecromancienItem;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;

/**
 * Mana du necromancien : reserve maximale et recharge, calculees au meme endroit pour le serveur et le HUD.
 *
 * - Reserve : 800 de base, 1250 avec une armure de necromancien complete (robe, guerrier ou roi des squelettes),
 *   +250 si l'amulette de mana est dans l'inventaire.
 * - Recharge par tick : 1 de base, 3 avec l'armure complete ; l'amulette ajoute +1 (sans armure) ou +2 (avec) ;
 *   accroupi, +1 de plus.
 */
public class MananecromancienProcedure {
	public static final int BASE = 800, AVEC_ARMURE = 1250, BONUS_AMULETTE = 250;

	@Mod.EventBusSubscriber
	private static class GlobalTrigger {
		@SubscribeEvent
		public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
			if (event.phase == TickEvent.Phase.END && !event.player.world.isRemote())
				recharger(event.player);
		}
	}

	private static boolean ensemble(PlayerEntity p, Item tete, Item corps, Item jambes, Item pieds) {
		return p.getItemStackFromSlot(EquipmentSlotType.HEAD).getItem() == tete && p.getItemStackFromSlot(EquipmentSlotType.CHEST).getItem() == corps
				&& p.getItemStackFromSlot(EquipmentSlotType.LEGS).getItem() == jambes && p.getItemStackFromSlot(EquipmentSlotType.FEET).getItem() == pieds;
	}

	public static boolean armureComplete(PlayerEntity p) {
		return ensemble(p, RobenecromancienItem.helmet, RobenecromancienItem.body, RobenecromancienItem.legs, RobenecromancienItem.boots)
				|| ensemble(p, ArmureroidessqueletteItem.helmet, ArmureroidessqueletteItem.body, ArmureroidessqueletteItem.legs,
						ArmureroidessqueletteItem.boots)
				|| ensemble(p, ArmureguerriernecomancienItem.helmet, ArmureguerriernecomancienItem.body, ArmureguerriernecomancienItem.legs,
						ArmureguerriernecomancienItem.boots);
	}

	public static boolean amulette(PlayerEntity p) {
		return p.inventory.hasItemStack(new ItemStack(AmulettemananecromancienItem.block));
	}

	/** Reserve maximale de mana de ce joueur. */
	public static int max(PlayerEntity p) {
		return (armureComplete(p) ? AVEC_ARMURE : BASE) + (amulette(p) ? BONUS_AMULETTE : 0);
	}

	/** Ajoute du mana (bouteille...) sans depasser la reserve. */
	public static void ajouter(PlayerEntity p, double quantite) {
		changer(p, Math.min(max(p), p.getPersistentData().getDouble("mana_necromancien") + quantite));
	}

	private static void recharger(PlayerEntity p) {
		boolean armure = armureComplete(p), amu = amulette(p);
		double mana = p.getPersistentData().getDouble("mana_necromancien");
		int max = max(p);
		double gain = (armure ? 3 : 1) + (amu ? (armure ? 2 : 1) : 0) + (p.isSneaking() ? 1 : 0);
		changer(p, Math.min(max, mana + gain));
	}

	private static void changer(PlayerEntity p, double valeur) {
		p.getPersistentData().putDouble("mana_necromancien", valeur);
		Lemopemodv2ModVariables.PlayerVariables v = Lemopemodv2ModVariables.pv(p);
		if (v.mana_necromancien != valeur) {
			v.mana_necromancien = valeur;
			v.syncPlayerVariables(p);
		}
	}
}
