package net.mcreator.lemopemod.rat;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import net.minecraft.util.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

/** L'atout du Belbe bleu : il prend pour lui la moitie des coups portes a son cavalier, et rien ne les bouscule. */
@Mod.EventBusSubscriber
public final class CavalierDuBelbe {
	/** Sans auteur : la moitie deja calculee ne doit pas repasser par les regles des boss. L'armure du Belbe, elle, compte. */
	private static final DamageSource POUR_LE_CAVALIER = new DamageSource("lemope_pour_le_cavalier");

	private CavalierDuBelbe() {
	}

	@SubscribeEvent
	public static void coup(LivingHurtEvent event) {
		Entity monture = event.getEntityLiving().getRidingEntity();
		if (!(event.getEntityLiving() instanceof PlayerEntity) || !(monture instanceof MontureTribu.Libre) || !monture.isAlive()
				|| event.getSource().getTrueSource() == null || event.getSource().canHarmInCreative())
			return;
		float moitie = event.getAmount() * 0.5F;
		event.setAmount(moitie);
		monture.attackEntityFrom(POUR_LE_CAVALIER, moitie);
	}

	@SubscribeEvent
	public static void bousculade(LivingKnockBackEvent event) {
		Entity e = event.getEntityLiving();
		if (e.getRidingEntity() instanceof MontureTribu.Libre || e instanceof MontureTribu.Libre && e.isBeingRidden())
			event.setCanceled(true);
	}
}
