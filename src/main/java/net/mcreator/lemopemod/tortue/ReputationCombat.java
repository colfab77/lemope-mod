package net.mcreator.lemopemod.tortue;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2ModVariables;

/** Tuer une tortue fait perdre de la reputation ; tuer un Tribulon (ou un Glacies) en fait gagner. */
@Mod.EventBusSubscriber
public final class ReputationCombat {
	public static final int PERTE_TORTUE = 50;
	public static final int GAIN_TRIBULON = 10;

	private ReputationCombat() {
	}

	/** Toutes les 5 secondes : donne les recompenses de rang qui auraient ete manquees. */
	@SubscribeEvent
	public static void onTick(net.minecraftforge.event.TickEvent.PlayerTickEvent event) {
		if (event.phase == net.minecraftforge.event.TickEvent.Phase.END && !event.player.world.isRemote() && event.player.ticksExisted % 100 == 0)
			ReputationTortue.rattraper(event.player);
	}

	@SubscribeEvent
	public static void onDeath(LivingDeathEvent event) {
		Entity tueur = event.getSource().getTrueSource();
		if (!(tueur instanceof ServerPlayerEntity))
			return;
		ResourceLocation id = event.getEntity().getType().getRegistryName();
		if (id == null || !"lemopemodv2".equals(id.getNamespace()))
			return;
		String nom = id.getPath();
		ServerPlayerEntity joueur = (ServerPlayerEntity) tueur;
		if (nom.contains("tribulon") || nom.contains("glacies")) {
			if (Lemopemodv2ModVariables.pv(joueur).afiliation_tortue) {
				ReputationTortue.ajouterPoints(joueur, GAIN_TRIBULON);
				joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "+" + GAIN_TRIBULON + " réputation : la tribu te remercie."), true);
			}
		} else if (nom.contains("tortue")) {
			Lemopemodv2ModVariables.PlayerVariables vars = Lemopemodv2ModVariables.pv(joueur);
			if (!vars.afiliation_tortue)
				return;
			vars.nv_tortue = Math.max(0, vars.nv_tortue - PERTE_TORTUE);
			joueur.getPersistentData().putDouble("nv_tortue", vars.nv_tortue);
			vars.syncPlayerVariables(joueur);
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "-" + PERTE_TORTUE + " réputation : les tortues n'oublieront pas."), true);
		}
	}
}
