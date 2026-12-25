package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.item.MandragoreitemItem;
import net.mcreator.lemopemod.item.CasquelaineverdoyanteItem;

/**
 * Le cri de la mandragore portee dans l'inventaire, sans casque de laine verdoyante ni casque de cuir : un cri toutes les 5 secondes, de plus
 * en plus fort, puis des degats apres 10 secondes (elle fait tres mal, mais ne tue pas : il reste toujours un coeur).
 * Avant, le cri se relancait a chaque instant, par-dessus lui-meme.
 */
@Mod.EventBusSubscriber
public final class Mandragore {
	private static final String CLE = "lemope_cri_mandragore";
	private static final int PAS = 10, CRI = 100, DELAI = 200, ENTRE_DEGATS = 40;

	private Mandragore() {
	}

	@SubscribeEvent
	public static void crier(TickEvent.PlayerTickEvent event) {
		PlayerEntity j = event.player;
		if (event.phase != TickEvent.Phase.END || j.world.isRemote || j.ticksExisted % PAS != 0)
			return;
		int t = j.getPersistentData().getInt(CLE);
		if (!j.isAlive() || j.abilities.isCreativeMode || j.isSpectator() || protege(j) || !porte(j)) {
			if (t != 0)
				j.getPersistentData().remove(CLE);
			return;
		}
		if (t == 0)
			j.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "La mandragore hurle ! Pose-la, ou mets un casque de laine verdoyante ou de cuir."),
					true);
		if (t % CRI == 0) {
			SoundEvent cri = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("lemopemodv2", "hurlement_mendragore"));
			if (cri != null)
				j.world.playSound(null, j.getPosition(), cri, SoundCategory.NEUTRAL, Math.min(1f, 0.4f + t / 500f), 0.9f + j.world.rand.nextFloat() * 0.2f);
		}
		if (t >= DELAI && (t - DELAI) % ENTRE_DEGATS == 0) {
			if (t == DELAI)
				j.addPotionEffect(new EffectInstance(Effects.NAUSEA, 160, 0));
			if (j.getHealth() > 2f)
				j.attackEntityFrom(DamageSource.MAGIC, Math.min(1f, j.getHealth() - 2f));
		}
		j.getPersistentData().putInt(CLE, t + PAS);
	}

	private static boolean protege(PlayerEntity j) {
		return j.getItemStackFromSlot(EquipmentSlotType.HEAD).getItem() == Items.LEATHER_HELMET || CasquelaineverdoyanteItem.porte(j);
	}

	private static boolean porte(PlayerEntity j) {
		for (ItemStack s : j.inventory.mainInventory)
			if (s.getItem() == MandragoreitemItem.block)
				return true;
		return j.getHeldItemOffhand().getItem() == MandragoreitemItem.block;
	}
}
