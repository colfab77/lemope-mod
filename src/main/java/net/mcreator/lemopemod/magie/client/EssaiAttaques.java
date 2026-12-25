package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import java.util.stream.Collectors;
import java.util.function.Consumer;

/**
 * Essai visuel des coups (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=attaques, sur GitHub) : un mob de chaque
 * famille frappe dans le vide, six images par coup. Sert a verifier que l'attaque n'est pas cachee par le repos.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiAttaques {
	private EssaiAttaques() {
	}

	/** Nom et distance ; un « ! » devant : il se bat pour de vrai contre un golem. */
	private static final String[] MOBS = {"apz:5", "arachnobulbe:5", "igrogne:6", "volf:5", "louplicorn:6", "grandyeti:8", "miniyeti:4", "pinguin:4", "toucan:4",
			"vautour:5", "beezdardar:5", "papillongeantbleu:7", "elementairedefeu:7", "squeletteavecepee:5", "empereurdessquelettes:9", "trexsquelettique:9",
			"rat_soldat:5", "fennec_pirate:5", "noel_garde:5", "arkhangrad_mordred:5", "fenrir:8", "!basilic:9"};
	private static final int DEBUT = 120, PAS = 80, COUP = 40;
	private static final int[] INSTANTS = {38, 44, 47, 50, 54, 60}, COMBAT = {20, 30, 40, 50, 60, 70};
	private static int tic = -1;

	private static void monde(Consumer<ServerWorld> fait) {
		IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
		s.execute(() -> fait.accept(s.getWorld(World.OVERWORLD)));
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		IntegratedServer s = mc.getIntegratedServer();
		if (mc.player == null || mc.world == null || s == null)
			return;
		tic++;
		if (tic == 20)
			for (String c : new String[]{"gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false",
					"gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamemode creative @a", "time set 6000", "weather clear",
					"fill -30 99 -30 30 99 30 minecraft:grass_block"})
				EssaiVisuel.cmd(s, c);
		if (tic < DEBUT)
			return;
		int n = (tic - DEBUT) / PAS, t = (tic - DEBUT) % PAS;
		if (n >= MOBS.length) {
			if (t == 20) {
				EssaiVisuel.log("FIN");
				mc.shutdown();
			}
			return;
		}
		boolean combat = MOBS[n].startsWith("!");
		String[] m = MOBS[n].replace("!", "").split(":");
		if (t == 0) {
			mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
			mc.gameSettings.hideGUI = true;
			monde(w -> w.getEntities().filter(x -> !(x instanceof PlayerEntity)).collect(Collectors.toList()).forEach(Entity::remove));
			EssaiVisuel.cmd(s, "tp @a 0.5 100 0.5 0 5");
		}
		if (t == 3) {
			EssaiVisuel.cmd(s, "summon lemopemodv2:" + m[0] + " 0.5 100 " + m[1] + " {PersistenceRequired:1b,Rotation:[235f,0f]" + (combat ? "" : ",NoAI:1b") + "}");
			if (combat)
				EssaiVisuel.cmd(s, "summon minecraft:iron_golem -3 100 " + m[1] + " {NoAI:1b}");
		}
		if (t == 8 && combat)
			monde(w -> {
				LivingEntity golem = (LivingEntity) w.getEntities().filter(x -> x instanceof net.minecraft.entity.passive.IronGolemEntity).findFirst().orElse(null);
				w.getEntities().filter(x -> x instanceof MobEntity && x != golem).forEach(x -> ((MobEntity) x).setAttackTarget(golem));
			});
		if (t == COUP && !combat)
			monde(w -> w.getEntities().filter(x -> x instanceof MobEntity).forEach(x -> ((MobEntity) x).swingArm(Hand.MAIN_HAND)));
		int[] quand = combat ? COMBAT : INSTANTS;
		for (int i = 0; i < quand.length; i++)
			if (t == quand[i])
				EssaiVisuel.capture(mc, String.format("%02d_%s_%d_%s", n, m[0], i / 3 + 1, "abc".charAt(i % 3)));
	}
}
