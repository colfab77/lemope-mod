package net.mcreator.lemopemod.confort.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.Slot;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;
import net.minecraft.block.DoorBlock;

import net.mcreator.lemopemod.ui.client.EcranHud;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.confort.TombeBlock;
import net.mcreator.lemopemod.confort.Tombe;

import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

/**
 * Essai du confort (-Dlemope.essai.sorts=confort, sur GitHub) : le joueur meurt au sol, dans la lave et dans le vide, reprend ses affaires,
 * trie des coffres et ouvre une porte double, avec les vrais clics. Chaque verification s'ecrit « CONFORT ... OK » ou « ECHEC ».
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiConfort {
	private EssaiConfort() {
	}

	private static class Action {
		private final int quand;
		private final Runnable fait;

		Action(int quand, Runnable fait) {
			this.quand = quand;
			this.fait = fait;
		}
	}

	private static final List<Action> ACTIONS = new ArrayList<>();
	private static final BlockPos COFFRE = new BlockPos(10, 100, 2), PORTE = new BlockPos(20, 100, 3);
	private static int tic = -1, fin = 60;
	private static String avant = "";

	/** Fait quelque chose, puis attend. */
	private static void a(int attendre, Runnable fait) {
		ACTIONS.add(new Action(fin, fait));
		fin += attendre;
	}

	private static void cmds(int attendre, String... l) {
		a(attendre, () -> {
			for (String c : l)
				EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), c);
		});
	}

	private static void serveur(int attendre, Consumer<ServerPlayerEntity> fait) {
		a(attendre, () -> {
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> fait.accept(s.getPlayerList().getPlayers().get(0)));
		});
	}

	private static void photo(String nom) {
		a(5, () -> {
			Minecraft.getInstance().getToastGui().clear();
			EssaiVisuel.capture(Minecraft.getInstance(), nom + "_a");
		});
	}

	private static void verdict(String quoi, boolean ok, Object detail) {
		EssaiVisuel.log("CONFORT " + quoi + (ok ? " OK " : " ECHEC ") + detail);
	}

	/** Un vrai clic droit du joueur sur un bloc. */
	private static void clic(BlockPos p) {
		Minecraft mc = Minecraft.getInstance();
		mc.playerController.func_217292_a(mc.player, mc.world, Hand.MAIN_HAND, new BlockRayTraceResult(Vector3d.copyCentered(p), Direction.UP, p, false));
	}

	private static String inventaire(ServerPlayerEntity p) {
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < p.inventory.getSizeInventory(); i++) {
			ItemStack s = p.inventory.getStackInSlot(i);
			if (!s.isEmpty())
				b.append(i).append('=').append(s.getItem().getRegistryName().getPath()).append('x').append(s.getCount()).append(' ');
		}
		return b.toString();
	}

	/** Presse un bouton de la fenetre ouverte. */
	private static boolean presser(String nom) {
		Screen e = Minecraft.getInstance().currentScreen;
		if (e != null)
			for (Object w : e.getEventListeners())
				if (w instanceof Button && ((Widget) w).getMessage().getString().equals(nom)) {
					((Button) w).onPress();
					return true;
				}
		return false;
	}

	/** Un clic molette sur la case (colonne, ligne) du coffre ou de l'inventaire ; vrai si le tri l'a pris. */
	private static boolean molette(boolean joueur, int colonne, int ligne) {
		Screen e = Minecraft.getInstance().currentScreen;
		if (!(e instanceof ContainerScreen))
			return false;
		ContainerScreen<?> g = (ContainerScreen<?>) e;
		for (Slot s : g.getContainer().inventorySlots)
			if (s.inventory instanceof PlayerInventory == joueur && s.getSlotIndex() == (joueur ? 9 : 0) + ligne * 9 + colonne)
				return MinecraftForge.EVENT_BUS
						.post(new GuiScreenEvent.MouseClickedEvent.Pre(e, g.getGuiLeft() + s.xPos + 8, g.getGuiTop() + s.yPos + 8, 2));
		return false;
	}

	private static TextFieldWidget champ() {
		Screen e = Minecraft.getInstance().currentScreen;
		if (e != null)
			for (Object w : e.getEventListeners())
				if (w instanceof TextFieldWidget)
					return (TextFieldWidget) w;
		return null;
	}

	private static BlockPos tombe(ServerPlayerEntity p, BlockPos autour) {
		for (BlockPos q : BlockPos.getAllInBoxMutable(autour.add(-12, -12, -12), autour.add(12, 12, 12)))
			if (p.world.getBlockState(q).getBlock() == Tombe.bloc)
				return q.toImmutable();
		return null;
	}

	/** Mourir par une commande, revenir, retrouver sa tombe et la vider. */
	private static void mourir(String nom, BlockPos ou, BlockPos attendue, String... commandes) {
		cmds(90, commandes);
		a(20, () -> Minecraft.getInstance().player.respawnPlayer());
		BlockPos[] t = new BlockPos[1];
		serveur(5, p -> {
			t[0] = tombe(p, ou);
			verdict("tombe " + nom, t[0] != null && (attendue == null || t[0].equals(attendue)), t[0] + ", inventaire vide : " + inventaire(p).isEmpty());
			verdict("boussole " + nom, t[0] != null && t[0].equals(Tombe.Boussole.pos), Tombe.Boussole.monde + " " + Tombe.Boussole.pos);
			if (t[0] != null) { // devant la stele, pour lire l'inscription
				Direction f = p.world.getBlockState(t[0]).get(TombeBlock.FACING);
				p.connection.setPlayerLocation(t[0].getX() + 0.5 + f.getXOffset() * 1.6, t[0].getY(), t[0].getZ() + 0.5 + f.getZOffset() * 1.6,
						f.getOpposite().getHorizontalAngle(), 38);
			}
		});
		a(25, () -> {
		});
		photo("tombe_" + nom);
		a(10, () -> {
			if (t[0] != null)
				clic(t[0]);
		});
		serveur(5, p -> verdict("affaires " + nom, inventaire(p).equals(avant) && t[0] != null && p.world.isAirBlock(t[0]), inventaire(p) + "| avant " + avant
				+ "| niveau " + p.experienceLevel));
		a(1, () -> verdict("boussole eteinte " + nom, Tombe.Boussole.pos == null, Tombe.Boussole.pos));
	}

	private static void preparer() {
		cmds(20, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
				"gamerule doWeatherCycle false", "gamerule keepInventory false", "difficulty peaceful", "time set 6000", "weather clear", "gamemode survival @a",
				"fill -30 99 -30 30 99 30 minecraft:grass_block", "fill -30 100 -30 30 112 30 minecraft:air", "fill -16 96 -4 -8 99 4 minecraft:lava",
				"spawnpoint @a 0 100 0", "tp @a 0.5 100 0.5 0 5", "clear @a");
		cmds(10, "give @a minecraft:diamond_sword", "give @a minecraft:cooked_beef 20", "give @a lemopemodv2:guide_lemope",
				"replaceitem entity @a armor.chest minecraft:iron_chestplate", "replaceitem entity @a armor.head minecraft:golden_helmet",
				"replaceitem entity @a weapon.offhand minecraft:shield", "replaceitem entity @a inventory.20 minecraft:emerald 7", "xp set @a 5 levels");
		serveur(5, p -> avant = inventaire(p));
		BlockPos sol = new BlockPos(0, 100, 0);
		mourir("au_sol", sol, sol, "kill @a");
		cmds(25, "tp @a 0.5 100 0.5 0 5");
		mourir("dans_le_vide", sol, sol, "execute as @a at @s run tp @s ~ -80 ~");
		// au bord du lac de lave, puis dedans
		cmds(25, "tp @a -6.5 100 0.5 90 5");
		mourir("dans_la_lave", new BlockPos(-7, 100, 0), new BlockPos(-7, 100, 0), "tp @a -11.5 98 0.5", "effect give @a minecraft:instant_damage 1 10");
		// les fenetres de coffre
		cmds(5, "clear @a", "effect clear @a", "tp @a 10.5 100 0.5 0 30");
		String[] objets = {"minecraft:oak_planks", "minecraft:cobblestone", "minecraft:oak_planks", "minecraft:apple", "minecraft:cobblestone", "minecraft:iron_sword",
				"minecraft:oak_planks"};
		String[] coffres = {"minecraft:chest", "minecraft:barrel", "minecraft:shulker_box", "lemopemodv2:coffre_fer"};
		for (String c : coffres) {
			List<String> l = new ArrayList<>();
			l.add("setblock 10 100 2 minecraft:air");
			l.add("setblock 10 100 2 " + c);
			if (!c.startsWith("lemope")) // les coffres du mod n'ont pas de cases pour « replaceitem » : on les remplit plus bas
				for (int i = 0; i < objets.length; i++)
					l.add("replaceitem block 10 100 2 container." + (i * 4) + " " + objets[i] + " " + (objets[i].endsWith("sword") ? 1 : 30));
			cmds(15, l.toArray(new String[0]));
			String nom = c.substring(c.indexOf(':') + 1);
			a(15, () -> clic(COFFRE));
			if (c.startsWith("lemope"))
				serveur(10, p -> {
					for (int i = 0; i < 5; i++)
						p.openContainer.getSlot(i * 7).putStack(new ItemStack(i % 2 == 0 ? net.minecraft.item.Items.OAK_PLANKS : net.minecraft.item.Items.COBBLESTONE, 30));
				});
			else
				photo("coffre_" + nom + "_1");
			a(15, () -> {
				Screen e = Minecraft.getInstance().currentScreen;
				verdict("bouton " + nom, nom.equals("barrel") || nom.equals("coffre_fer") ? molette(false, 0, 0) : presser("Trier le coffre"), e == null ? "aucune fenetre" : e.getClass().getSimpleName());
			});
			// la recherche, au vrai clavier : « e » s'ecrit et ne ferme pas le coffre
			a(3, () -> {
				Minecraft mc = Minecraft.getInstance();
				Screen e = mc.currentScreen;
				TextFieldWidget champ = champ();
				if (champ == null)
					return;
				champ.mouseClicked(champ.x + 3, champ.y + 3, 0);
				e.setListener(champ);
				mc.keyboardListener.onKeyEvent(mc.getMainWindow().getHandle(), org.lwjgl.glfw.GLFW.GLFW_KEY_E, 0, 1, 0);
				for (char lettre : "pLAnk".toCharArray())
					e.charTyped(lettre, 0);
				verdict("recherche " + nom, mc.currentScreen == e && champ.getText().equals("pLAnk"), champ.getText());
			});
			photo("coffre_" + nom + "_2");
			serveur(5, p -> {
				StringBuilder b = new StringBuilder();
				for (int i = 0; i < 8; i++) {
					ItemStack s = p.openContainer.getSlot(i).getStack();
					b.append(s.isEmpty() ? "-" : s.getItem().getRegistryName().getPath() + "x" + s.getCount()).append(' ');
				}
				String attendu = c.startsWith("lemope") ? "cobblestonex60 oak_planksx64 oak_planksx26 - - - - - "
						: "applex30 cobblestonex60 iron_swordx1 oak_planksx64 oak_planksx26 - - - ";
				verdict("tri " + nom, b.toString().equals(attendu), b);
			});
			a(10, () -> Minecraft.getInstance().player.closeScreen());
		}
		// les aliments : quatre dates, dont deux depassees (jour 20), puis le tri de l'inventaire par son bouton
		String pain = "minecraft:bread{lemope_date:";
		cmds(130, "clear @a", "time set 486000", "replaceitem entity @a inventory.2 " + pain + "0L} 10", "replaceitem entity @a inventory.5 " + pain + "3L} 10",
				"replaceitem entity @a inventory.9 " + pain + "9L} 10", "replaceitem entity @a inventory.12 " + pain + "15L} 10",
				"replaceitem entity @a inventory.20 " + pain + "18L} 10", "replaceitem entity @a inventory.22 minecraft:bread 10",
				"replaceitem entity @a inventory.25 minecraft:cobblestone 40", "replaceitem entity @a inventory.7 minecraft:cobblestone 40",
				"replaceitem entity @a hotbar.4 minecraft:cobblestone 5");
		serveur(5, p -> verdict("aliments regroupes", inventaire(p).equals("4=cobblestonex5 11=breadx30 16=cobblestonex40 21=breadx10 29=breadx20 34=cobblestonex40 "),
				inventaire(p)));
		a(10, () -> Minecraft.getInstance().displayGuiScreen(new InventoryScreen(Minecraft.getInstance().player)));
		photo("inventaire_1");
		a(15, () -> verdict("bouton inventaire", presser("Trier ton inventaire"), ""));
		photo("inventaire_2");
		serveur(5, p -> verdict("tri inventaire", inventaire(p).equals("4=cobblestonex5 9=breadx30 10=breadx30 11=cobblestonex64 12=cobblestonex16 "), inventaire(p)));
		a(10, () -> Minecraft.getInstance().player.closeScreen());
		// le meme tri au clic molette
		cmds(10, "clear @a", "replaceitem entity @a inventory.7 minecraft:cobblestone 40", "replaceitem entity @a inventory.20 minecraft:cobblestone 40",
				"replaceitem entity @a hotbar.4 minecraft:cobblestone 5");
		a(5, () -> Minecraft.getInstance().displayGuiScreen(new InventoryScreen(Minecraft.getInstance().player)));
		a(15, () -> verdict("molette inventaire", molette(true, 0, 0), ""));
		serveur(5, p -> verdict("tri molette", inventaire(p).equals("4=cobblestonex5 9=cobblestonex64 10=cobblestonex16 "), inventaire(p)));
		a(10, () -> Minecraft.getInstance().player.closeScreen());
		// en creatif, la molette copie l'objet vise et trie sur une case vide
		cmds(15, "time set 6000", "clear @a", "gamemode creative @a", "setblock 10 100 2 minecraft:air", "setblock 10 100 2 minecraft:chest",
				"replaceitem block 10 100 2 container.0 minecraft:apple 3");
		a(15, () -> clic(COFFRE));
		a(5, () -> verdict("molette creatif", !molette(false, 0, 0) && molette(false, 1, 0), "copie sur un objet, tri sur une case vide"));
		a(10, () -> Minecraft.getInstance().player.closeScreen());
		cmds(5, "gamemode survival @a");
		// la page de reglage : deplacer un bouton, en cacher un autre, puis verifier dans un vrai coffre
		a(10, () -> Minecraft.getInstance().displayGuiScreen(new EcranHud(null)));
		photo("reglage_hud");
		a(10, () -> verdict("page des boutons", presser("Boutons des coffres"), Minecraft.getInstance().currentScreen));
		photo("reglage_coffre");
		a(5, () -> {
			Screen e = Minecraft.getInstance().currentScreen;
			int x = (e.width - 176) / 2, y = Math.max(50, (e.height + 50 - 167) / 2);
			e.mouseClicked(x + 164, y + 78, 0); // le tri de l'inventaire, 60 pixels a gauche
			e.mouseDragged(x + 104, y + 78, 0, -60, 0);
			e.mouseReleased(x + 104, y + 78, 0);
			e.mouseClicked(x + 164, y + 11, 1); // le tri du coffre, cache
			verdict("reglage", PlaceBoutons.SAC.dx == -60 && PlaceBoutons.SAC.dy == 0 && !PlaceBoutons.COFFRE.visible(), PlaceBoutons.SAC.dx + " " + PlaceBoutons.SAC.dy);
		});
		photo("reglage_coffre_change");
		a(5, () -> presser("Voir l'inventaire"));
		photo("reglage_inventaire");
		a(10, () -> Minecraft.getInstance().displayGuiScreen(null));
		a(15, () -> clic(COFFRE));
		photo("coffre_regle");
		a(5, () -> {
			verdict("boutons regles", !presser("Trier le coffre") && presser("Trier ton inventaire"), "");
			for (PlaceBoutons b : PlaceBoutons.values())
				b.remettre();
			PlaceBoutons.sauver();
			Minecraft.getInstance().player.closeScreen();
		});
		cmds(5, "clear @a");
		// les portes : deux battants (le second prend les gonds opposes), puis une porte en fer double qui ne doit pas bouger
		for (String bois : new String[]{"minecraft:oak_door", "lemopemodv2:porte_cerisier", "minecraft:iron_door"}) {
			String d = "facing=south,half=";
			cmds(20, "tp @a 21 100 0.5 0 10", "fill 18 100 3 23 102 3 minecraft:stone_bricks", "fill 20 100 3 21 101 3 minecraft:air",
					"setblock 21 100 3 " + bois + "[" + d + "lower,hinge=left]", "setblock 21 101 3 " + bois + "[" + d + "upper,hinge=left]",
					"setblock 20 100 3 " + bois + "[" + d + "lower,hinge=right]", "setblock 20 101 3 " + bois + "[" + d + "upper,hinge=right]");
			String nom = bois.substring(bois.indexOf(':') + 1);
			boolean fer = nom.startsWith("iron");
			for (int k = 0; k < 2; k++) {
				boolean ouvert = k == 0 && !fer;
				BlockPos battant = k == 0 ? PORTE : PORTE.east().up(); // ouvrir par le bas d'un battant, fermer par le haut de l'autre
				a(10, () -> clic(battant));
				serveur(3, p -> {
					StringBuilder b = new StringBuilder();
					boolean ok = true;
					for (BlockPos q : new BlockPos[]{PORTE, PORTE.up(), PORTE.east(), PORTE.east().up()}) {
						boolean o = p.world.getBlockState(q).get(DoorBlock.OPEN);
						b.append(o ? "ouvert " : "ferme ");
						ok &= o == ouvert;
					}
					verdict("porte " + nom + (fer ? " (reste fermee)" : ouvert ? " ouvrir" : " fermer"), ok, b);
				});
				if (ouvert)
					photo("porte_" + nom);
			}
		}
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			preparer();
		for (Action x : ACTIONS)
			if (x.quand == tic)
				x.fait.run();
		if (tic == fin + 20) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
