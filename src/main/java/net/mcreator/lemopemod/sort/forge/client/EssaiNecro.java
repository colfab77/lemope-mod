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
		if (t >= 150)
			transmutation(mc, s, t - 150);
		if (t == 580) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}

	/** La Fleur de la mort, la transmutation, le bâton vu de dehors et la vague de la Reine des Os. */
	private static void transmutation(Minecraft mc, IntegratedServer s, int t) {
		if (t == 0) {
			mc.displayGuiScreen(null);
			mc.gameSettings.hideGUI = true;
			for (String c : new String[]{"kill @e[type=!minecraft:player]", "fill -8 100 -2 8 104 14 minecraft:air", "time set 6000", "tp @a 0 100 0 0 30",
					"fill -4 100 2 -2 100 4 minecraft:stone_bricks", "setblock -4 100 2 minecraft:oak_log", "setblock -2 100 4 minecraft:cobblestone",
					"setblock -3 100 3 lemopemodv2:fleursdelamort", "setblock 0 100 2 lemopemodv2:fleursdelamort",
					"fill 2 99 3 7 99 9 minecraft:stone", "fill 3 100 7 6 101 7 minecraft:oak_planks", "setblock 1 100 3 minecraft:spruce_log[axis=x]"})
				EssaiVisuel.cmd(s, c);
		}
		if (t == 12)
			EssaiVisuel.capture(mc, "q1_fleur_a");
		if (t == 60)
			EssaiVisuel.capture(mc, "q1_fleur_b");
		if (t == 62)
			joueur(s, p -> {
				net.mcreator.lemopemod.Lemopemodv2ModVariables.pv(p).spawn_necomancien2 = 17;
				p.getPersistentData().putDouble("mana_necromancien", 800);
				p.connection.setPlayerLocation(4.5, 100, 2.5, 0, 35);
			});
		if (t == 72)
			joueur(s, p -> {
				p.getHeldItemMainhand().useItemRightClick(p.world, p, net.minecraft.util.Hand.MAIN_HAND);
				EssaiVisuel.log("vague : mana " + (int) p.getPersistentData().getDouble("mana_necromancien"));
			});
		if (t == 76)
			EssaiVisuel.capture(mc, "q2_vague_a");
		if (t == 100)
			EssaiVisuel.capture(mc, "q2_vague_b");
		if (t == 102)
			joueur(s, p -> {
				int noirs = 0;
				for (net.minecraft.util.math.BlockPos q : net.minecraft.util.math.BlockPos.getAllInBoxMutable(-4, 99, 2, 7, 101, 9)) {
					String id = String.valueOf(p.world.getBlockState(q).getBlock().getRegistryName());
					if (id.startsWith("lemopemodv2:black"))
						noirs++;
				}
				EssaiVisuel.log("blocs noircis : " + noirs);
				// accroupi : un seul bloc, puis un loup et un zombie
				p.world.setBlockState(new net.minecraft.util.math.BlockPos(9, 100, 3), net.minecraft.block.Blocks.BIRCH_LOG.getDefaultState());
				p.connection.setPlayerLocation(9.5, 100, 1.5, 0, 40);
				p.getPersistentData().putDouble("mana_necromancien", 800);
				p.getCooldownTracker().removeCooldown(p.getHeldItemMainhand().getItem());
			});
		if (t == 110)
			joueur(s, p -> {
				p.setSneaking(true);
				p.getHeldItemMainhand().useItemRightClick(p.world, p, net.minecraft.util.Hand.MAIN_HAND);
				p.setSneaking(false);
				EssaiVisuel.log("accroupi : " + p.world.getBlockState(new net.minecraft.util.math.BlockPos(9, 100, 3)) + " mana "
						+ (int) p.getPersistentData().getDouble("mana_necromancien"));
			});
		if (t == 112)
			for (String c : new String[]{"tp @a 0 100 -10 180 5", "summon minecraft:wolf 0 100 -15 {NoAI:1b}"})
				EssaiVisuel.cmd(s, c);
		if (t == 130)
			joueur(s, p -> {
				p.getCooldownTracker().removeCooldown(p.getHeldItemMainhand().getItem());
				p.getPersistentData().putDouble("mana_necromancien", 800);
				p.getHeldItemMainhand().useItemRightClick(p.world, p, net.minecraft.util.Hand.MAIN_HAND);
			});
		if (t == 150)
			joueur(s, p -> {
				for (net.minecraft.entity.LivingEntity x : p.world.getEntitiesWithinAABB(net.minecraft.entity.LivingEntity.class, p.getBoundingBox().grow(12)))
					if (x != p)
						EssaiVisuel.log("transmuté : " + x.getType().getRegistryName() + " à moi "
								+ (x instanceof net.minecraft.entity.passive.TameableEntity && ((net.minecraft.entity.passive.TameableEntity) x).isOwner(p)));
			});
		// le bâton, vu de dehors et de l'intérieur
		if (t == 155) {
			EssaiVisuel.cmd(s, "kill @e[type=!minecraft:player]");
			EssaiVisuel.cmd(s, "tp @a 0 100 -10 180 0");
			mc.gameSettings.setPointOfView(PointOfView.THIRD_PERSON_FRONT);
		}
		if (t == 175)
			EssaiVisuel.capture(mc, "q3_baton_a");
		if (t == 176)
			mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
		if (t == 185)
			EssaiVisuel.capture(mc, "q3_baton_b");
		if (t == 186)
			mc.displayGuiScreen(new net.minecraft.client.gui.screen.inventory.InventoryScreen(mc.player));
		if (t == 196)
			EssaiVisuel.capture(mc, "q3_baton_c");
		// la Reine des Os
		if (t == 200) {
			mc.displayGuiScreen(null);
			for (String c : new String[]{"tp @a 0 100 -10 180 15", "replaceitem entity @a weapon.mainhand lemopemodv2:epeesqueletiquelegendaire",
					"summon minecraft:zombie 0 100 -14 {NoAI:1b,Health:20f}", "summon minecraft:zombie 0 100 -18 {NoAI:1b,Health:20f}"})
				EssaiVisuel.cmd(s, c);
		}
		if (t == 230)
			joueur(s, p -> {
				p.setHealth(8);
				EssaiVisuel.log("reine : " + p.getHeldItemMainhand().useItemRightClick(p.world, p, net.minecraft.util.Hand.MAIN_HAND).getType());
			});
		if (t == 236)
			EssaiVisuel.capture(mc, "q4_reine_a");
		if (t == 242)
			EssaiVisuel.capture(mc, "q4_reine_b");
		if (t == 262)
			joueur(s, p -> EssaiVisuel.log("reine : vie du joueur " + p.getHealth() + ", zombies restants "
					+ p.world.getEntitiesWithinAABB(net.minecraft.entity.monster.ZombieEntity.class, p.getBoundingBox().grow(20)).size()));
		// les invocations libres : à 20 blocs il reste, à 32 il revient à pied, à 58 il est téléporté
		if (t == 264)
			for (String c : new String[]{"kill @e[type=!minecraft:player]", "fill -3 99 24 3 99 42 minecraft:grass_block", "tp @a 0 100 -20 0 5",
					"summon lemopemodv2:minisquelettephase_1 0 100 0", "summon lemopemodv2:minisquelettephase_2 0 100 12",
					"summon lemopemodv2:minisquelettephase_3 0 100 38"})
				EssaiVisuel.cmd(s, c);
		if (t == 268)
			joueur(s, p -> soldats(p).forEach(x -> x.setTamedBy(p)));
		if (t == 267 || t == 275 || t == 310 || t == 410)
			joueur(s, p -> {
				StringBuilder b = new StringBuilder("suivre " + t + " :");
				soldats(p).forEach(x -> b.append(" ").append(x.getType().getRegistryName().getPath()).append("=").append((int) x.getDistance(p)));
				EssaiVisuel.log(b.toString());
			});
	}

	private static java.util.List<net.minecraft.entity.passive.TameableEntity> soldats(ServerPlayerEntity p) {
		return p.world.getEntitiesWithinAABB(net.minecraft.entity.passive.TameableEntity.class, p.getBoundingBox().grow(80));
	}
}
