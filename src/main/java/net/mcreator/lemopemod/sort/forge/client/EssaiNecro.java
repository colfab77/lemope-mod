package net.mcreator.lemopemod.sort.forge.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.sort.forge.SortsNecro;
import net.mcreator.lemopemod.sort.forge.Recette;
import net.mcreator.lemopemod.sort.forge.GlypheNecro;
import net.mcreator.lemopemod.sort.forge.ForgeObjets;
import net.mcreator.lemopemod.sort.forge.ForgeGui;
import net.mcreator.lemopemod.sort.client.RoueSortsScreen;
import net.mcreator.lemopemod.sort.RoueSorts;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;

import java.util.function.Consumer;

/**
 * Essai visuel de la forge de nécromancie (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=necro, sur GitHub) :
 * lance des sorts sur des créatures, puis ouvre l'autel, la forge et la roue. Trois captures par sort.
 * Les effets sont aussi écrits dans le journal (vie des cibles, squelettes levés, mana dépensé).
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiNecro {
	private EssaiNecro() {
	}

	private static final GlypheNecro[][] SORTS = {{GlypheNecro.ORBE, GlypheNecro.OS}, {GlypheNecro.ORBE, GlypheNecro.SANG, GlypheNecro.FOURCHE},
			{GlypheNecro.ORBE, GlypheNecro.CHAINES}, {GlypheNecro.TOUCHER, GlypheNecro.SANG, GlypheNecro.PUISSANCE},
			{GlypheNecro.CERCLE, GlypheNecro.OS, GlypheNecro.SANG}, {GlypheNecro.CERCLE, GlypheNecro.MALEDICTION, GlypheNecro.AME, GlypheNecro.ETENDUE},
			{GlypheNecro.CERCLE, GlypheNecro.RELEVE, GlypheNecro.CHAINES, GlypheNecro.PUISSANCE}, {GlypheNecro.SOI, GlypheNecro.OS, GlypheNecro.AME},
			{GlypheNecro.SOI, GlypheNecro.CHAINES, GlypheNecro.MALEDICTION},
			{GlypheNecro.ORBE, GlypheNecro.OS, GlypheNecro.RELEVE, GlypheNecro.ECHO}};
	/** Les captures, en ticks après le lancer. */
	private static final int[][] INSTANTS = {{2, 7, 12}, {2, 7, 14}, {3, 12, 30}, {2, 5, 10}, {8, 13, 34}, {8, 13, 34}, {14, 32, 50}, {6, 20, 40},
			{4, 14, 40}, {3, 24, 45}};
	private static final int DEPART = 60, PAS = 90;
	private static int tic = -1;

	private static void joueur(IntegratedServer s, Consumer<ServerPlayerEntity> c) {
		s.execute(() -> c.accept(s.getPlayerList().getPlayers().get(0)));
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
			for (String c : new String[]{"gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule sendCommandFeedback false",
					"gamerule announceAdvancements false", "time set 6000", "weather clear", "gamemode survival @a", "effect give @a minecraft:resistance 9999 10 true",
					"fill -24 99 -24 24 99 24 minecraft:grass_block", "fill -24 100 -24 24 107 24 minecraft:air", "tp @a 0 100 0 0 12",
					"replaceitem entity @a weapon.mainhand lemopemodv2:batonnecromancien_1", "execute as @a run necro glyphes"})
				EssaiVisuel.cmd(s, c);
		int n = tic < DEPART ? -1 : (tic - DEPART) / PAS, t = (tic - DEPART) % PAS;
		if (n >= 0 && n < SORTS.length)
			sort(mc, s, n, t);
		else if (n >= SORTS.length)
			ecrans(mc, s, tic - DEPART - SORTS.length * PAS);
	}

	private static void sort(Minecraft mc, IntegratedServer s, int n, int t) {
		boolean soi = SORTS[n][0] == GlypheNecro.SOI;
		if (t == 0) {
			mc.gameSettings.hideGUI = true;
			mc.gameSettings.setPointOfView(soi ? PointOfView.THIRD_PERSON_BACK : PointOfView.FIRST_PERSON);
			String casque = "ArmorItems:[{},{},{},{id:\"minecraft:iron_helmet\",Count:1b}],PersistenceRequired:1b,NoAI:1b" + (n == 9 ? ",Health:6f" : "");
			// la moitié des essais de nuit : un sort doit se lire dans les deux cas
			for (String c : new String[]{"kill @e[type=!minecraft:player]", "effect clear @a minecraft:invisibility", "time set " + (n % 2 == 0 ? 6000 : 18000),
					"tp @a 0 100 0 0 " + (SORTS[n][0] == GlypheNecro.CERCLE ? 22 : 10), "summon minecraft:zombie 0 100 " + (SORTS[n][0] == GlypheNecro.TOUCHER ? 3 : 6) + " {" + casque + "}",
					"summon minecraft:zombie 2 100 7 {" + casque + "}", "summon minecraft:husk -2 100 5 {" + casque + "}"})
				EssaiVisuel.cmd(s, c);
		}
		if (t == 25)
			joueur(s, p -> {
				p.getPersistentData().putDouble("mana_necromancien", 800);
				p.setHealth(8);
				Recette r = new Recette(Recette.masque(SORTS[n]), "");
				boolean ok = SortsNecro.lancer(p, r, Recette.mana(r.glyphes));
				EssaiVisuel.log("sort " + n + " " + r.nom + " lance=" + ok + " mana=" + Recette.mana(r.glyphes));
			});
		for (int i = 0; i < 3; i++)
			if (t == 25 + INSTANTS[n][i])
				EssaiVisuel.capture(mc, String.format("n%02d_%s_%s", n, Recette.nomAuto(Recette.masque(SORTS[n])).replaceAll("[^A-Za-z]", ""), "abc".substring(i, i + 1)));
		if (t == 80)
			joueur(s, p -> {
				StringBuilder b = new StringBuilder("bilan " + n + " joueur " + p.getHealth() + "/" + p.getMaxHealth() + " mana "
						+ (int) p.getPersistentData().getDouble("mana_necromancien") + " :");
				for (net.minecraft.entity.LivingEntity x : p.world.getEntitiesWithinAABB(net.minecraft.entity.LivingEntity.class, p.getBoundingBox().grow(20)))
					if (x != p)
						b.append(" ").append(x.getType().getRegistryName().getPath()).append("=").append(x.getHealth());
				EssaiVisuel.log(b.toString());
			});
	}

	private static void ecrans(Minecraft mc, IntegratedServer s, int t) {
		int grande = Recette.masque(GlypheNecro.CERCLE, GlypheNecro.OS, GlypheNecro.SANG, GlypheNecro.PUISSANCE, GlypheNecro.ETENDUE);
		mc.getToastGui().clear();
		if (t == 0) {
			mc.gameSettings.hideGUI = false;
			mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
			EssaiVisuel.cmd(s, "kill @e[type=!minecraft:player]");
			EssaiVisuel.cmd(s, "time set 6000");
			EssaiVisuel.cmd(s, "setblock 0 100 3 lemopemodv2:autelnecromancien");
			EssaiVisuel.cmd(s, "give @a lemopemodv2:livrenecromancievierge 3");
			joueur(s, p -> ForgeGui.ouvrir(p, new net.minecraft.util.math.BlockPos(0, 100, 3)));
		}
		if (t == 20)
			EssaiVisuel.capture(mc, "p1_forge_vide_a");
		if (t == 22 && mc.currentScreen instanceof ForgeScreen) {
			((ForgeScreen) mc.currentScreen).montrer(grande, "Moisson rouge");
			joueur(s, p -> p.openContainer.getSlot(0).putStack(new ItemStack(net.mcreator.lemopemod.item.LivrenecromancieviergeItem.block)));
		}
		if (t == 40) {
			EssaiVisuel.capture(mc, "p2_forge_formule_a");
			ForgeObjets.envoyer(mc.player.openContainer.windowId, grande, "Moisson rouge");
		}
		if (t == 60) {
			EssaiVisuel.capture(mc, "p3_forge_resultat_a");
			joueur(s, p -> {
				ItemStack livre = p.openContainer.getSlot(0).getStack();
				Recette r = ForgeObjets.recette(livre);
				EssaiVisuel.log("forge : " + (r == null ? "RIEN" : r.nom + " " + Recette.liste(r.glyphes)));
				ItemStack[] l = {livre.copy(), ItemStack.EMPTY, new ItemStack(net.mcreator.lemopemod.item.LivresortmaledictionnecromancienItem.block), ItemStack.EMPTY};
				RoueSorts.lier(p, l);
				p.closeScreen();
			});
		}
		if (t == 80)
			mc.displayGuiScreen(new RoueSortsScreen() {
				@Override
				public void tick() {
					// la touche n'est pas enfoncée pendant l'essai : la roue doit rester ouverte
				}
			});
		if (t == 90) {
			EssaiVisuel.capture(mc, "p4_roue_a");
			mc.displayGuiScreen(null);
		}
		if (t == 95)
			joueur(s, p -> {
				// le vrai clic droit du bâton, avec le sort forgé de la roue
				p.rotationPitch = 22;
				p.getPersistentData().putDouble("mana_necromancien", 800);
				ItemStack baton = p.getHeldItemMainhand();
				EssaiVisuel.log("baton en main : " + baton + ", clic = " + baton.useItemRightClick(p.world, p, net.minecraft.util.Hand.MAIN_HAND).getType());
			});
		if (t == 110)
			EssaiVisuel.capture(mc, "p5_baton_hud_a");
		if (t == 111)
			joueur(s, p -> {
				// un ancien livre (malédiction, emplacement 3), après la recharge
				EssaiVisuel.log("mana après le sort forgé : " + (int) p.getPersistentData().getDouble("mana_necromancien") + ", recharge "
						+ p.getCooldownTracker().hasCooldown(p.getHeldItemMainhand().getItem()));
				RoueSorts.tourner(p, RoueSorts.CHOIX + 2);
				p.getPersistentData().putDouble("mana_necromancien", 800);
				p.getHeldItemMainhand().useItemRightClick(p.world, p, net.minecraft.util.Hand.MAIN_HAND);
				EssaiVisuel.log("mana après l'ancien livre : " + (int) p.getPersistentData().getDouble("mana_necromancien"));
			});
		if (t == 112)
			joueur(s, p -> {
				net.minecraft.util.math.BlockPos q = new net.minecraft.util.math.BlockPos(0, 100, 3);
				p.world.getBlockState(q).onBlockActivated(p.world, p, net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.util.math.BlockRayTraceResult(
						new net.minecraft.util.math.vector.Vector3d(0.5, 101, 3.5), net.minecraft.util.Direction.UP, q, false));
			});
		if (t == 130)
			EssaiVisuel.capture(mc, "p6_autel_a");
		if (t == 150) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
