package net.mcreator.lemopemod.pratique.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.inventory.IInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.Minecraft;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.pratique.TenueLaine;
import net.mcreator.lemopemod.portail.PortailArcanum;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.block.BlocportailarcanummortemBlock;

import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

/**
 * Essai des objets pratiques (-Dlemope.essai.sorts=pratique, sur GitHub) : cle du portail, alambic, corde, torches, lits et casque, avec les
 * vrais clics. Chaque verification s'ecrit « PRATIQUE ... OK » ou « ECHEC ».
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiPratique {
	private EssaiPratique() {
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
	private static int tic = -1, fin = 60;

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
		EssaiVisuel.log("PRATIQUE " + quoi + (ok ? " OK " : " ECHEC ") + detail);
	}

	/** Un vrai clic droit sur un bloc, avec l'objet tenu. */
	private static void clic(int attendre, BlockPos p) {
		a(attendre, () -> {
			Minecraft mc = Minecraft.getInstance();
			mc.playerController.func_217292_a(mc.player, mc.world, Hand.MAIN_HAND, new BlockRayTraceResult(Vector3d.copyCentered(p), Direction.UP, p, false));
		});
	}

	private static void touche(int attendre, boolean appuyee) {
		a(attendre, () -> KeyBinding.setKeyBindState(Minecraft.getInstance().gameSettings.keyBindUseItem.getKey(), appuyee));
	}

	private static void vue(int attendre, PointOfView v) {
		a(attendre, () -> Minecraft.getInstance().gameSettings.setPointOfView(v));
	}

	private static boolean portail(World w, int x, int z) {
		return w.getBlockState(new BlockPos(x, 101, z)).getBlock() == BlocportailarcanummortemBlock.block
				&& w.getBlockState(new BlockPos(x, 102, z)).getBlock() == BlocportailarcanummortemBlock.block;
	}

	/** -Dlemope.essai.sorts=tenue : la tenue de berger seulement. */
	public static boolean tenue;

	private static void bouton(int attendre, KeyBinding k, boolean appuye) {
		a(attendre, () -> KeyBinding.setKeyBindState(k.getKey(), appuye));
	}

	private static void preparerTenue() {
		net.minecraft.client.GameSettings g = Minecraft.getInstance().gameSettings;
		cmds(20, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
				"gamerule doWeatherCycle false", "difficulty normal", "time set 6000", "weather clear", "gamemode survival @a",
				"fill -10 99 -30 10 99 60 minecraft:grass_block", "fill -10 100 -30 10 106 60 minecraft:air", "kill @e[type=!minecraft:player]", "clear @a",
				"tp @a 0.5 100 0.5 0 5", "replaceitem entity @a armor.head lemopemodv2:casque_laine_verdoyante_helmet",
				"replaceitem entity @a armor.chest lemopemodv2:tenue_laine_chestplate", "replaceitem entity @a armor.legs lemopemodv2:tenue_laine_leggings",
				"replaceitem entity @a armor.feet lemopemodv2:tenue_laine_boots");
		vue(15, PointOfView.THIRD_PERSON_FRONT);
		photo("01_courte");
		cmds(15, "replaceitem entity @a armor.chest lemopemodv2:tenue_laine_chestplate{toison:5}");
		photo("02_pleine");
		vue(15, PointOfView.THIRD_PERSON_BACK);
		photo("03_pleine_dos");
		// marcher dans l'herbe
		cmds(10, "tp @a 0.5 100 -28.5 0 5", "replaceitem entity @a armor.chest lemopemodv2:tenue_laine_chestplate");
		bouton(330, g.keyBindForward, true);
		photo("04_marche");
		bouton(10, g.keyBindForward, false);
		serveur(5, p -> verdict("la toison pousse", TenueLaine.toison(p) == 1, TenueLaine.toison(p) + " en " + p.getPosition()));
		// les coups
		cmds(10, "tp @a 0.5 100 0.5 0 5", "replaceitem entity @a armor.chest lemopemodv2:tenue_laine_chestplate{toison:3}", "effect give @a minecraft:instant_health 1 5");
		serveur(30, p -> {
			float vie = p.getHealth();
			p.attackEntityFrom(net.minecraft.util.DamageSource.FALL, 8);
			verdict("une couche absorbe", p.getHealth() == vie && TenueLaine.toison(p) == 2, p.getHealth() + " / " + vie + ", couches " + TenueLaine.toison(p));
		});
		serveur(40, p -> {
			p.attackEntityFrom(net.minecraft.util.DamageSource.IN_FIRE, 1);
			verdict("le feu brule tout", TenueLaine.toison(p) == 0, TenueLaine.toison(p));
		});
		// se tondre
		cmds(10, "replaceitem entity @a armor.chest lemopemodv2:tenue_laine_chestplate{toison:4}", "replaceitem entity @a weapon.mainhand minecraft:shears");
		bouton(8, g.keyBindSneak, true);
		touche(3, true);
		touche(40, false);
		bouton(20, g.keyBindSneak, false);
		serveur(5, p -> verdict("se tondre", TenueLaine.toison(p) == 0
				&& p.inventory.hasItemStack(new net.minecraft.item.ItemStack(net.mcreator.lemopemod.block.LaineverdoyanteBlock.block)), inventaire(p)));
		// le berger
		cmds(100, "clear @a minecraft:shears", "summon lemopemodv2:mouton_verdoyant 0 100 11", "summon lemopemodv2:mouton_verdoyant 3 100 11");
		serveur(5, p -> verdict("les moutons suivent", p.world.getEntitiesWithinAABB(net.mcreator.lemopemod.entity.MoutonVerdoyantEntity.CustomEntity.class,
				p.getBoundingBox().grow(5.5)).size() == 2, ""));
		vue(5, PointOfView.THIRD_PERSON_FRONT);
		photo("05_troupeau");
		// le faux mouton : un zombie le poursuit, puis l'oublie
		cmds(5, "time set 18000", "kill @e[type=lemopemodv2:mouton_verdoyant]", "effect give @a minecraft:night_vision 600", "summon minecraft:zombie 0 100 14 {Attributes:[{Name:\"generic.movement_speed\",Base:0.0}]}");
		a(60, () -> {
		});
		serveur(5, p -> verdict("le zombie voit le joueur", vise(p), ""));
		bouton(60, g.keyBindSneak, true);
		serveur(20, p -> verdict("le zombie oublie le mouton", TenueLaine.mouton(p) && !vise(p), TenueLaine.mouton(p)));
		photo("06_mouton");
		vue(10, PointOfView.THIRD_PERSON_BACK);
		photo("07_mouton_dos");
		bouton(5, g.keyBindSneak, false);
		bouton(25, g.keyBindForward, true);
		photo("07b_mouton_marche");
		bouton(10, g.keyBindForward, false);
		serveur(5, p -> verdict("il reste mouton en marchant", TenueLaine.mouton(p) && !vise(p) && p.getHeight() < 1.4F, p.getHeight()));
		bouton(5, g.keyBindSneak, true);
		bouton(60, g.keyBindSneak, false);
		serveur(5, p -> verdict("il le revoit apres", !TenueLaine.mouton(p) && vise(p) && p.getHeight() > 1.7F, p.getHeight()));
		cmds(10, "kill @e[type=minecraft:zombie]", "time set 6000", "effect clear @a", "give @a lemopemodv2:tenue_laine_chestplate", "give @a lemopemodv2:tenue_laine_leggings",
				"give @a lemopemodv2:tenue_laine_boots");
		photo("08_icones");
	}

	private static String inventaire(ServerPlayerEntity p) {
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < 36; i++)
			if (!p.inventory.getStackInSlot(i).isEmpty())
				b.append(p.inventory.getStackInSlot(i)).append(' ');
		return b.toString();
	}

	private static boolean vise(ServerPlayerEntity p) {
		for (net.minecraft.entity.monster.ZombieEntity z : p.world.getEntitiesWithinAABB(net.minecraft.entity.monster.ZombieEntity.class, p.getBoundingBox().grow(30)))
			if (z.getAttackTarget() == p)
				return true;
		return false;
	}

	private static void preparer() {
		cmds(20, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle true",
				"gamerule doWeatherCycle false", "difficulty peaceful", "time set 6000", "weather clear", "gamemode survival @a",
				"fill -30 99 -30 30 99 30 minecraft:grass_block", "fill -30 100 -30 30 112 30 minecraft:air", "tp @a 0.5 100 0.5 0 10", "clear @a");
		// --- la cle : deux cadres, un dans chaque sens
		String o = " lemopemodv2:blockortie";
		cmds(10, "setblock 0 100 5" + o, "setblock -1 101 5" + o, "setblock 1 101 5" + o, "setblock -1 102 5" + o, "setblock 1 102 5" + o, "setblock 0 103 5" + o,
				"setblock 4 100 4" + o, "setblock 4 101 3" + o, "setblock 4 101 5" + o, "setblock 4 102 3" + o, "setblock 4 102 5" + o,
				"replaceitem entity @a weapon.mainhand lemopemodv2:coopperingot");
		clic(10, new BlockPos(0, 100, 5));
		serveur(5, p -> verdict("le cuivre n'ouvre plus", !portail(p.world, 0, 5), ""));
		cmds(10, "replaceitem entity @a weapon.mainhand lemopemodv2:cle_arcanum");
		clic(10, new BlockPos(4, 100, 4));
		serveur(5, p -> verdict("cadre incomplet", !portail(p.world, 4, 4), ""));
		photo("01_cadre_incomplet");
		cmds(10, "setblock 4 103 4" + o);
		clic(10, new BlockPos(4, 102, 5));
		clic(15, new BlockPos(0, 100, 5));
		serveur(5, p -> verdict("portails ouverts", portail(p.world, 0, 5) && portail(p.world, 4, 4), ""));
		photo("02_portails");
		// --- l'alambic, sans bouton
		cmds(15, "fill -6 100 -6 6 104 6 minecraft:air", "setblock 0 99 3 minecraft:campfire", "setblock 0 100 3 lemopemodv2:alambic",
				"replaceitem block 0 100 3 container.0 lemopemodv2:riz 3", "replaceitem block 0 100 3 container.1 minecraft:glass_bottle 3",
				"replaceitem entity @a weapon.mainhand minecraft:air");
		clic(100, new BlockPos(0, 100, 3));
		photo("03_alambic");
		a(400, () -> {
		});
		serveur(5, p -> {
			TileEntity t = p.world.getTileEntity(new BlockPos(0, 100, 3));
			String s = t instanceof IInventory ? ((IInventory) t).getStackInSlot(0) + " " + ((IInventory) t).getStackInSlot(1) + " " + ((IInventory) t).getStackInSlot(2) : "?";
			verdict("alambic tout seul", t instanceof IInventory && ((IInventory) t).getStackInSlot(2).getCount() == 2, s);
		});
		a(10, () -> Minecraft.getInstance().player.closeScreen());
		// --- la corde : une galerie fermee, loin de l'entree
		cmds(40, "setblock 0 100 3 minecraft:air", "fill 8 100 8 28 104 12 minecraft:stone", "fill 9 100 10 27 101 10 minecraft:air", "tp @a -5.5 100 -5.5 -90 10");
		cmds(30, "tp @a 18.5 100 10.5 -90 10", "replaceitem entity @a weapon.mainhand lemopemodv2:corde_remontee");
		touche(40, true);
		photo("04_corde");
		touche(5, true);
		a(35, () -> {
		});
		touche(5, false);
		serveur(5, p -> verdict("corde", p.getDistanceSq(-5.5, 100, -5.5) < 2 && p.getHeldItemMainhand().getDamage() == 1, p.getPosition() + " usure " + p.getHeldItemMainhand().getDamage()));
		// un coup coupe la remontee
		cmds(230, "tp @a 18.5 100 10.5 -90 10");
		touche(20, true);
		serveur(5, p -> p.attackEntityFrom(net.minecraft.util.DamageSource.GENERIC, 2));
		touche(60, false);
		serveur(5, p -> verdict("corde coupee par un coup", p.getPosition().getX() == 18, p.getPosition()));
		// --- le poseur de torches
		cmds(10, "tp @a 9.5 100 10.5 -90 10", "replaceitem entity @a weapon.mainhand lemopemodv2:poseur_torches", "give @a minecraft:torch 64");
		a(5, () -> Minecraft.getInstance().player.setSneaking(true));
		a(10, () -> KeyBinding.setKeyBindState(Minecraft.getInstance().gameSettings.keyBindSneak.getKey(), true));
		touche(2, true);
		touche(3, false);
		a(10, () -> KeyBinding.setKeyBindState(Minecraft.getInstance().gameSettings.keyBindSneak.getKey(), false));
		serveur(5, p -> verdict("torches rangees", p.getHeldItemMainhand().hasTag() && p.getHeldItemMainhand().getTag().getInt("torches") == 64
				&& !p.inventory.hasItemStack(new net.minecraft.item.ItemStack(Blocks.TORCH)), p.getHeldItemMainhand().getTag()));
		touche(2, true);
		touche(20, false);
		for (int x = 11; x < 28; x += 2)
			cmds(14, "tp @a " + x + ".5 100 10.5 -90 10");
		serveur(5, p -> {
			int n = 0;
			for (BlockPos q : BlockPos.getAllInBoxMutable(new BlockPos(9, 100, 10), new BlockPos(27, 101, 10)))
				if (p.world.getBlockState(q).getBlock() == Blocks.WALL_TORCH || p.world.getBlockState(q).getBlock() == Blocks.TORCH)
					n++;
			verdict("torches posees", n >= 2 && n <= 4 && p.getHeldItemMainhand().getTag().getInt("torches") == 64 - n, n + " " + p.getHeldItemMainhand().getTag());
		});
		cmds(15, "tp @a 26.5 100 10.5 90 5");
		photo("05_torches");
		// --- les lits, dans la dimension
		String d = "execute in lemopemodv2:arcanum_mortem run ";
		cmds(150, "gamemode creative @a", "effect give @a minecraft:slow_falling 60", d + "tp @a 1872 201 3760 0 20", d + "forceload add 1860 3750 1880 3780");
		cmds(40, d + "fill 1864 199 3752 1880 199 3768 minecraft:grass_block", d + "fill 1864 200 3752 1880 206 3768 minecraft:air", d + "tp @a 1872.5 200 3759.5 0 25",
				"clear @a", "gamemode survival @a", "effect clear @a");
		String[] lits = {"minecraft:red_bed", "lemopemodv2:lit_verdoyant", "lemopemodv2:lit_abominotouffe"};
		for (int i = 0; i < 3; i++)
			cmds(5, d + "setblock " + (1870 + i * 2) + " 200 3762 " + lits[i] + "[part=foot,facing=south]", d + "setblock " + (1870 + i * 2) + " 200 3763 " + lits[i] + "[part=head,facing=south]");
		a(20, () -> {
		});
		photo("06_lits");
		cmds(10, d + "tp @a 1872.5 200 3766.5 180 30");
		photo("07_lits_dos");
		cmds(20, d + "tp @a 1872.5 200 3761.5 0 25", "time set 14000");
		clic(10, new BlockPos(1870, 200, 3762));
		serveur(5, p -> verdict("lit ordinaire refuse", p.world.getDimensionKey() == PortailArcanum.ARCANUM && !p.isSleeping(), p.world.getDimensionKey()));
		photo("08_lit_refuse");
		clic(30, new BlockPos(1872, 200, 3762));
		serveur(5, p -> verdict("dort dans le lit verdoyant", p.isSleeping(), ""));
		vue(5, PointOfView.THIRD_PERSON_BACK);
		photo("09_dort");
		vue(130, PointOfView.FIRST_PERSON);
		serveur(5, p -> verdict("la nuit est passee", !p.isSleeping() && p.server.getWorld(World.OVERWORLD).getDayTime() % 24000 < 2000,
				p.server.getWorld(World.OVERWORLD).getDayTime() % 24000 + " retour " + p.func_241140_K_()));
		// --- le casque
		cmds(20, "time set 6000", d + "fill 1864 200 3752 1880 206 3768 minecraft:air", d + "tp @a 1872.5 200 3760.5 0 5",
				"replaceitem entity @a armor.head lemopemodv2:casque_laine_verdoyante_helmet", "replaceitem entity @a hotbar.0 lemopemodv2:cle_arcanum",
				"replaceitem entity @a hotbar.1 lemopemodv2:corde_remontee", "replaceitem entity @a hotbar.2 lemopemodv2:poseur_torches{actif:1b,torches:200}",
				"replaceitem entity @a hotbar.3 lemopemodv2:poseur_torches", "replaceitem entity @a hotbar.4 lemopemodv2:lit_verdoyant",
				"replaceitem entity @a hotbar.5 lemopemodv2:lit_abominotouffe", "replaceitem entity @a hotbar.6 lemopemodv2:casque_laine_verdoyante_helmet");
		vue(15, PointOfView.THIRD_PERSON_FRONT);
		photo("10_casque_face");
		vue(15, PointOfView.THIRD_PERSON_BACK);
		photo("11_casque_dos");
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			if (tenue)
				preparerTenue();
			else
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
