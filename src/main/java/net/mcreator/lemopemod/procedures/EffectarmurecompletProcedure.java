package net.mcreator.lemopemod.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effect;
import net.minecraft.item.Item;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.potion.EffectNecromancienPotionEffect;
import net.mcreator.lemopemod.potion.EffectGuerrierNecromancienPotionEffect;
import net.mcreator.lemopemod.potion.EffectArmureSquelettiquePotionEffect;
import net.mcreator.lemopemod.potion.EffectArmureSqueletteDeBasePotionEffect;
import net.mcreator.lemopemod.potion.EffectArmureRoiSquelettePotionEffect;
import net.mcreator.lemopemod.item.RobenecromancienItem;
import net.mcreator.lemopemod.item.ArmuresquelettiquedebaseItem;
import net.mcreator.lemopemod.item.ArmuresqueletteItem;
import net.mcreator.lemopemod.item.ArmureroidessqueletteItem;
import net.mcreator.lemopemod.item.ArmureguerriernecomancienItem;

/**
 * Effets d'armure complete (squelettes, necromancien).
 * Ancienne version MCreator : tournait a chaque tick, des deux cotes (client et serveur), avec 5 blocs recopies.
 * Maintenant : cote serveur seulement, deux fois par seconde. Meme resultat en jeu.
 */
public class EffectarmurecompletProcedure {
	@Mod.EventBusSubscriber
	private static class GlobalTrigger {
		@SubscribeEvent
		public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
			if (event.phase != TickEvent.Phase.END || event.player.world.isRemote() || event.player.ticksExisted % 10 != 0)
				return;
			verifier(event.player);
		}
	}

	private static void verifier(PlayerEntity p) {
		ensemble(p, EffectArmureRoiSquelettePotionEffect.potion, true, ArmureroidessqueletteItem.helmet, ArmureroidessqueletteItem.body,
				ArmureroidessqueletteItem.legs, ArmureroidessqueletteItem.boots);
		ensemble(p, EffectNecromancienPotionEffect.potion, false, RobenecromancienItem.helmet, RobenecromancienItem.body,
				RobenecromancienItem.legs, RobenecromancienItem.boots);
		ensemble(p, EffectGuerrierNecromancienPotionEffect.potion, true, ArmureguerriernecomancienItem.helmet,
				ArmureguerriernecomancienItem.body, ArmureguerriernecomancienItem.legs, ArmureguerriernecomancienItem.boots);
		ensemble(p, EffectArmureSquelettiquePotionEffect.potion, true, ArmuresqueletteItem.helmet, ArmuresqueletteItem.body,
				ArmuresqueletteItem.legs, ArmuresqueletteItem.boots);
		ensemble(p, EffectArmureSqueletteDeBasePotionEffect.potion, true, ArmuresquelettiquedebaseItem.helmet,
				ArmuresquelettiquedebaseItem.body, ArmuresquelettiquedebaseItem.legs, ArmuresquelettiquedebaseItem.boots);
	}

	private static void ensemble(PlayerEntity p, Effect effet, boolean ambiant, Item tete, Item corps, Item jambes, Item pieds) {
		boolean complet = p.getItemStackFromSlot(EquipmentSlotType.HEAD).getItem() == tete
				&& p.getItemStackFromSlot(EquipmentSlotType.CHEST).getItem() == corps
				&& p.getItemStackFromSlot(EquipmentSlotType.LEGS).getItem() == jambes
				&& p.getItemStackFromSlot(EquipmentSlotType.FEET).getItem() == pieds;
		EffectInstance actuel = p.getActivePotionEffect(effet);
		if (complet) {
			if (actuel == null || actuel.getAmplifier() <= 0)
				p.addPotionEffect(new EffectInstance(effet, 66666, 1, ambiant, false));
		} else if (actuel != null) {
			p.removePotionEffect(effet);
		}
	}
}
