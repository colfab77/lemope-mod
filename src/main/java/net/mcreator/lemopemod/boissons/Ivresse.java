package net.mcreator.lemopemod.boissons;

import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.potion.Potions;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;

/**
 * L'ivresse (decision du 7 decembre : un vrai malus). Chaque verre ajoute 1 niveau ; il redescend de 1 toutes les 2 minutes,
 * et l'eau ou le pain le font baisser. 1-2 : rien (le petit bonus de la boisson reste). 3 : nausee courte. 4 : nausee et lenteur.
 * 5 et plus : « ivre » (nausee, lenteur, faiblesse, la visee tremble). Au reveil apres une soiree a 3 ou plus : gueule de bois.
 */
public class Ivresse {
	private static final String CLE = "lemope_ivresse", VEILLE = "lemope_ivresse_max";
	private static final String[] AUTRES = {"lemopemodv2:bierre"}; // le sake est un AlcoolItem depuis le 13 decembre

	private static CompoundNBT d(PlayerEntity j) {
		return j.getPersistentData();
	}

	public static int niveau(PlayerEntity j) {
		return d(j).getInt(CLE);
	}

	private static void regler(PlayerEntity j, int n) {
		d(j).putInt(CLE, Math.max(0, n));
		if (n > d(j).getInt(VEILLE))
			d(j).putInt(VEILLE, n);
	}

	public static void boire(PlayerEntity j) {
		int n = niveau(j) + 1;
		regler(j, n);
		if (n == 3) {
			j.addPotionEffect(new EffectInstance(Effects.NAUSEA, 200, 0));
			j.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "La tête te tourne un peu..."), true);
		} else if (n == 4) {
			j.addPotionEffect(new EffectInstance(Effects.NAUSEA, 300, 0));
			j.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 600, 0));
			j.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Tu titubes. Encore un verre et tu seras ivre."), true);
		} else if (n >= 5) {
			j.addPotionEffect(new EffectInstance(Effects.NAUSEA, 600, 0));
			j.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 1200, 1));
			j.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 1200, 0));
			j.addPotionEffect(new EffectInstance(Effects.MINING_FATIGUE, 1200, 0));
			j.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Tu es ivre ! (bois de l'eau, mange du pain, ou va dormir)"), true);
		}
	}

	/** L'ivresse redescend avec le temps ; ivre, la visee tremble. */
	@SubscribeEvent
	public void tick(TickEvent.PlayerTickEvent e) {
		PlayerEntity j = e.player;
		if (e.phase != TickEvent.Phase.END || j.world.isRemote)
			return;
		int n = niveau(j);
		if (n <= 0)
			return;
		if (j.ticksExisted % 2400 == 0)
			regler(j, n - 1);
		if (n >= 5 && j.ticksExisted % 20 == 0) {
			j.rotationYaw += (j.getRNG().nextFloat() - 0.5f) * 8f;
			j.rotationPitch += (j.getRNG().nextFloat() - 0.5f) * 4f;
			if (j instanceof net.minecraft.entity.player.ServerPlayerEntity)
				((net.minecraft.entity.player.ServerPlayerEntity) j).connection.setPlayerLocation(j.getPosX(), j.getPosY(), j.getPosZ(), j.rotationYaw,
						j.rotationPitch);
		}
	}

	/** L'eau et le pain font redescendre ; la vieille biere du mod compte aussi comme alcool. */
	@SubscribeEvent
	public void manger(LivingEntityUseItemEvent.Finish e) {
		LivingEntity l = e.getEntityLiving();
		if (!(l instanceof PlayerEntity) || l.world.isRemote)
			return;
		PlayerEntity j = (PlayerEntity) l;
		ItemStack s = e.getItem();
		if (s.getItem() == Items.BREAD || s.getItem() == Items.POTION && PotionUtils.getPotionFromItem(s) == Potions.WATER) {
			if (niveau(j) > 0) {
				regler(j, niveau(j) - 1);
				j.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Ça va un peu mieux."), true);
			}
			return;
		}
		ResourceLocation id = s.getItem().getRegistryName();
		if (id != null)
			for (String a : AUTRES)
				if (a.equals(id.toString()))
					boire(j);
	}

	/** Gueule de bois au reveil. */
	@SubscribeEvent
	public void reveil(PlayerWakeUpEvent e) {
		PlayerEntity j = e.getPlayer();
		if (j.world.isRemote)
			return;
		int veille = d(j).getInt(VEILLE);
		d(j).putInt(CLE, 0);
		d(j).putInt(VEILLE, 0);
		if (veille >= 3) {
			j.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 2400, 0));
			j.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 1200, 0));
			j.addPotionEffect(new EffectInstance(Effects.HUNGER, 600, 0));
			j.sendStatusMessage(new StringTextComponent(TextFormatting.DARK_RED + "Gueule de bois... La soirée a été rude."), false);
		}
	}
}
