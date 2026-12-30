package net.mcreator.lemopemod.agriculture.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.agriculture.Agriculture;
import net.mcreator.lemopemod.agriculture.Cocotier;
import net.mcreator.lemopemod.agriculture.Croisements;
import net.mcreator.lemopemod.agriculture.Espece;
import net.mcreator.lemopemod.agriculture.PlanteBlock;
import net.mcreator.lemopemod.agriculture.Recettes;
import net.mcreator.lemopemod.agriculture.Stats;

import java.util.List;
import java.util.ArrayList;
import java.util.function.BiConsumer;

/**
 * Essai des plantes (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=cultures, sur GitHub) : semis des anciennes graines sur tuteur,
 * croisement, pollen, animaux nourris, cocotiers et leur abattage, mandragore, et des captures.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiCultures {
	private EssaiCultures() {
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
	private static int tic = -1, fin = 120, numero;

	private static void a(int apres, Runnable fait) {
		ACTIONS.add(new Action(fin + apres, fait));
	}

	private static void cmds(String... l) {
		IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
		if (s != null)
			for (String c : l)
				EssaiVisuel.cmd(s, c);
	}

	private static void photo(int apres, String nom) {
		String f = String.format("%02d_%s_a", ++numero, nom);
		a(apres, () -> {
			Minecraft mc = Minecraft.getInstance();
			mc.gameSettings.hideGUI = true;
			mc.getToastGui().clear();
			EssaiVisuel.capture(mc, f);
		});
	}

	/** Sur le serveur, avec le joueur. */
	private static void serveur(int apres, BiConsumer<ServerPlayerEntity, ServerWorld> fait) {
		a(apres, () -> {
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> {
				try {
					ServerPlayerEntity p = s.getPlayerList().getPlayers().get(0);
					fait.accept(p, p.getServerWorld());
				} catch (RuntimeException ex) {
					EssaiVisuel.log("ERREUR " + ex);
					ex.printStackTrace();
				}
			});
		});
	}

	/** Un vrai clic droit sur le dessus d'un bloc. */
	private static void clic(ServerPlayerEntity p, ServerWorld w, BlockPos b, ItemStack tenu) {
		p.setHeldItem(Hand.MAIN_HAND, tenu);
		p.interactionManager.func_219441_a(p, w, tenu, Hand.MAIN_HAND,
				new BlockRayTraceResult(new Vector3d(b.getX() + 0.5, b.getY() + 1, b.getZ() + 0.5), Direction.UP, b, false));
	}

	private static String vide(int x0, int y0, int z0, int x1, int y1, int z1, String bloc) {
		return "fill " + x0 + " " + y0 + " " + z0 + " " + x1 + " " + y1 + " " + z1 + " " + bloc;
	}

	private static void preparer() {
		List<Espece> anciennes = new ArrayList<>();
		for (Espece e : Espece.values())
			if (e.ancienne)
				anciennes.add(e);
		// chaque ancienne graine, semee par un vrai clic sur un tuteur, puis poussee jusqu'au bout
		a(0, () -> cmds("tp @a 0.5 102 0.5 0 35", "gamemode survival @a", vide(-8, 99, 2, 8, 99, 8, "minecraft:farmland[moisture=7]")));
		serveur(10, (p, w) -> {
			for (int i = 0; i < anciennes.size(); i++) {
				Espece e = anciennes.get(i);
				BlockPos b = new BlockPos(i % 8 * 2 - 7, 100, 3 + i / 8 * 2);
				w.setBlockState(b, Agriculture.tuteurBlock.getDefaultState(), 3);
				ItemStack g = new ItemStack(e.graine(), 2);
				clic(p, w, b, g);
				EssaiVisuel.log("semis " + e.id + " : " + w.getBlockState(b) + ", reste " + g.getCount());
			}
		});
		photo(30, "semis_tuteur");
		serveur(35, (p, w) -> {
			for (int i = 0; i < anciennes.size(); i++) {
				BlockPos b = new BlockPos(i % 8 * 2 - 7, 100, 3 + i / 8 * 2);
				if (w.getBlockState(b).getBlock() instanceof PlanteBlock)
					w.setBlockState(b, w.getBlockState(b).with(PlanteBlock.STADE, 3), 3);
			}
			BlockPos b = new BlockPos(-7, 100, 3);
			for (int i = 0; i < 12; i++)
				clic(p, w, b, Recettes.pile("pollen_ruche", 1));
			EssaiVisuel.log("12 pollens : " + PlanteBlock.stats(w, b));
			clic(p, w, b, ItemStack.EMPTY);
			EssaiVisuel.log("cueilli : " + w.getBlockState(b));
			w.setBlockState(b, w.getBlockState(b).with(PlanteBlock.STADE, 3), 3);
			BlockPos milieu = b.east();
			w.setBlockState(milieu, Agriculture.tuteurBlock.getDefaultState().with(net.mcreator.lemopemod.agriculture.TuteurBlock.CROISE, true), 3);
			int essais = 0;
			while (essais < 50 && !Croisements.essayer(w, milieu, w.rand))
				essais++;
			EssaiVisuel.log("croisement apres " + essais + " essais : " + w.getBlockState(milieu) + " " + PlanteBlock.stats(w, milieu));
			Espece mais = Espece.parId("mais");
			BlockPos m = new BlockPos(5, 100, 7);
			clic(p, w, m.down(), new ItemStack(mais.graine()));
			for (int i = 0; i < 4; i++)
				clic(p, w, m, new ItemStack(Items.BONE_MEAL));
			EssaiVisuel.log("mais : " + w.getBlockState(m) + " / " + w.getBlockState(m.up()));
			p.setHeldItem(Hand.MAIN_HAND, ItemStack.EMPTY);
		});
		photo(60, "mures");
		fin += 70;
		// pissenlit, buches orientees et ruche
		a(0, () -> cmds("kill @e[type=item]", vide(-8, 100, 2, 8, 101, 8, "minecraft:air"), vide(-8, 99, 2, 8, 99, 8, "minecraft:grass_block"),
				"setblock -2 100 4 lemopemodv2:picenliphase_0", "setblock 0 100 4 lemopemodv2:piceliphase_1", "setblock 2 100 4 lemopemodv2:piceliphase_2",
				"setblock -3 100 6 lemopemodv2:buche_culture[axis=x]", "setblock 3 100 6 lemopemodv2:buche_culture[axis=z]",
				"setblock 0 100 7 lemopemodv2:noixdecocobloc", "tp @a 0.5 100 0.5 0 15"));
		photo(30, "pissenlit_buche");
		fin += 40;
		// animaux
		a(0, () -> cmds(vide(-8, 100, 2, 8, 101, 8, "minecraft:air"), "summon minecraft:chicken 0.5 100 3.5 {NoAI:1b}", "summon minecraft:cow 3.5 100 4.5 {NoAI:1b}",
				"summon lemopemodv2:mouton_verdoyant -2.5 100 4.5 {NoAI:1b}", "summon lemopemodv2:mouton_verdoyant -3.5 100 4.5"));
		serveur(20, (p, w) -> {
			for (AnimalEntity x : w.getEntitiesWithinAABB(AnimalEntity.class, p.getBoundingBox().grow(12))) {
				String nom = x.getType().getRegistryName().getPath();
				p.setHeldItem(Hand.MAIN_HAND, Recettes.pile(nom.equals("chicken") ? "riz" : nom.equals("cow") ? "avoine" : "salade", 2));
				p.interactOn(x, Hand.MAIN_HAND);
				EssaiVisuel.log("nourrir " + nom + " : amoureux " + x.isInLove() + ", reste " + p.getHeldItemMainhand().getCount());
				x.setNoAI(false);
			}
			p.setHeldItem(Hand.MAIN_HAND, ItemStack.EMPTY);
		});
		serveur(200, (p, w) -> {
			for (AnimalEntity x : w.getEntitiesWithinAABB(AnimalEntity.class, p.getBoundingBox().grow(16)))
				if (x.isChild())
					EssaiVisuel.log("petit ne : " + x.getType().getRegistryName());
		});
		photo(205, "animaux");
		fin += 215;
		// un plat en bol mange dans une pile de 5
		serveur(0, (p, w) -> {
			p.setHeldItem(Hand.MAIN_HAND, Recettes.pile("soupe_tomate", 5));
			ItemStack reste = p.getHeldItemMainhand().onItemUseFinish(w, p);
			EssaiVisuel.log("soupe mangee : reste " + reste.getCount() + " " + reste.getItem().getRegistryName() + ", bols "
					+ p.inventory.count(Items.BOWL) + ", pile max " + reste.getMaxStackSize());
			p.setHeldItem(Hand.MAIN_HAND, ItemStack.EMPTY);
		});
		// une ruche en plein travail, avec un tuteur croise et deux plantes mures a cote : vingt cycles
		a(0, () -> cmds("kill @e[type=!player]", vide(-3, 100, 3, 3, 100, 5, "minecraft:poppy"), "setblock 0 99 6 minecraft:farmland[moisture=7]",
				"setblock -1 99 6 minecraft:farmland[moisture=7]", "setblock 1 99 6 minecraft:farmland[moisture=7]", "setblock 0 100 6 lemopemodv2:tuteur[croise=true]",
				"setblock -1 100 6 lemopemodv2:culture_ble[age=3]", "setblock 1 100 6 lemopemodv2:culture_ble[age=3]", "setblock 0 101 4 lemopemodv2:ruche_herboriste"));
		serveur(10, (p, w) -> {
			net.mcreator.lemopemod.agriculture.RucheTE t = (net.mcreator.lemopemod.agriculture.RucheTE) w.getTileEntity(new BlockPos(0, 101, 4));
			net.mcreator.lemopemod.agriculture.Insecte e = net.mcreator.lemopemod.agriculture.Insecte.parId("pres");
			if (e == null)
				e = net.mcreator.lemopemod.agriculture.Insecte.values()[0];
			t.inv.setStackInSlot(0, net.mcreator.lemopemod.agriculture.InsecteItem.creer(net.mcreator.lemopemod.agriculture.Apiculture.reine, e));
			t.inv.setStackInSlot(1, net.mcreator.lemopemod.agriculture.InsecteItem.creer(net.mcreator.lemopemod.agriculture.Apiculture.male, e));
		});
		for (int i = 0; i < 20; i++)
			serveur(40 + i * 20, (p, w) -> ((net.mcreator.lemopemod.agriculture.RucheTE) w.getTileEntity(new BlockPos(0, 101, 4))).progres = 600);
		photo(400, "ruche");
		serveur(440, (p, w) -> {
			net.mcreator.lemopemod.agriculture.RucheTE t = (net.mcreator.lemopemod.agriculture.RucheTE) w.getTileEntity(new BlockPos(0, 101, 4));
			StringBuilder l = new StringBuilder();
			for (int i = 0; i < t.inv.getSlots(); i++)
				if (!t.inv.getStackInSlot(i).isEmpty())
					l.append(t.inv.getStackInSlot(i).getItem().getRegistryName().getPath()).append(" x").append(t.inv.getStackInSlot(i).getCount()).append(", ");
			EssaiVisuel.log("ruche, etat " + t.etat + " : " + l);
			EssaiVisuel.log("ruche, tuteur croise : " + w.getBlockState(new BlockPos(0, 100, 6)));
		});
		a(445, () -> cmds(vide(-3, 100, 2, 3, 102, 7, "minecraft:air")));
		fin += 450;
		// insectariums : papillons, vers a soie, lucioles (la nuit), un vide, et un papillon laisse dans une ruche
		a(0, () -> cmds(vide(-4, 100, 5, 4, 100, 7, "minecraft:poppy"), vide(-4, 101, 6, 4, 102, 6, "minecraft:oak_leaves[persistent=true]"),
				vide(-2, 100, 3, 2, 100, 3, "minecraft:oak_planks"), "setblock -2 101 3 lemopemodv2:insectarium[facing=north]",
				"setblock -1 101 3 lemopemodv2:insectarium[facing=north]", "setblock 0 101 3 lemopemodv2:insectarium[facing=north]",
				"setblock 1 101 3 lemopemodv2:insectarium[facing=north]", "setblock 2 101 3 lemopemodv2:ruche_herboriste", "tp @a 0.5 100.2 0.7 0 5"));
		serveur(10, (p, w) -> {
			String[] qui = {"papillon", "ver_soie", "luciole", null, "papillon"};
			for (int i = 0; i < 5; i++) {
				net.mcreator.lemopemod.agriculture.Insecte e = qui[i] == null ? null : net.mcreator.lemopemod.agriculture.Insecte.parId(qui[i]);
				net.mcreator.lemopemod.agriculture.RucheTE t = (net.mcreator.lemopemod.agriculture.RucheTE) w.getTileEntity(new BlockPos(i - 2, 101, 3));
				if (e == null)
					continue;
				t.inv.setStackInSlot(0, net.mcreator.lemopemod.agriculture.InsecteItem.creer(net.mcreator.lemopemod.agriculture.Apiculture.reine, e));
				t.inv.setStackInSlot(1, net.mcreator.lemopemod.agriculture.InsecteItem.creer(net.mcreator.lemopemod.agriculture.Apiculture.male, e));
			}
		});
		for (int k = 0; k < 6; k++)
			serveur(60 + k * 20, (p, w) -> {
				for (int i = 0; i < 5; i++)
					((net.mcreator.lemopemod.agriculture.RucheTE) w.getTileEntity(new BlockPos(i - 2, 101, 3))).progres = 600;
			});
		photo(70, "insectariums");
		a(100, () -> cmds("time set 18000"));
		photo(170, "insectariums_nuit");
		serveur(200, (p, w) -> {
			for (int i = 0; i < 5; i++) {
				net.mcreator.lemopemod.agriculture.RucheTE t = (net.mcreator.lemopemod.agriculture.RucheTE) w.getTileEntity(new BlockPos(i - 2, 101, 3));
				StringBuilder l = new StringBuilder();
				for (int j = 0; j < t.inv.getSlots(); j++)
					if (!t.inv.getStackInSlot(j).isEmpty())
						l.append(t.inv.getStackInSlot(j).getItem().getRegistryName().getPath()).append(" x").append(t.inv.getStackInSlot(j).getCount()).append(", ");
				EssaiVisuel.log("maison " + w.getBlockState(new BlockPos(i - 2, 101, 3)) + " : "
						+ net.mcreator.lemopemod.agriculture.RucheTE.Etat.values()[t.etat] + " ; " + l);
			}
			String[] tous = {"pres", "bourdon", "papillon", "ver_soie", "luciole"};
			for (int i = 0; i < 10; i++) // l'image d'objet de chaque famille, femelles puis males
				p.inventory.setInventorySlotContents(9 + i % 5 + i / 5 * 9, net.mcreator.lemopemod.agriculture.InsecteItem.creer(
						i < 5 ? net.mcreator.lemopemod.agriculture.Apiculture.reine : net.mcreator.lemopemod.agriculture.Apiculture.male,
						net.mcreator.lemopemod.agriculture.Insecte.parId(tous[i % 5])));
			net.mcreator.lemopemod.ui.LemopeMenu.open(p, new net.minecraft.util.text.StringTextComponent("Insectarium"), new BlockPos(-2, 101, 3),
					net.mcreator.lemopemod.agriculture.Apiculture.RucheMenu::new);
		});
		photo(230, "insectarium_fenetre");
		a(240, () -> {
			Minecraft.getInstance().player.closeScreen();
			cmds("time set 6000", vide(-4, 100, 3, 4, 102, 7, "minecraft:air"));
		});
		fin += 250;
		// cocotiers : quatre pousses, puis on coupe le pied du premier
		a(0, () -> cmds("kill @e[type=!player]", "gamemode creative @a", "tp @a 0.5 102 -12.5 0 -5"));
		serveur(10, (p, w) -> {
			for (int i = 0; i < 4; i++) {
				BlockPos b = new BlockPos(i * 9 - 13, 100, 9);
				EssaiVisuel.log("cocotier " + i + " : " + Cocotier.pousser(w, b, w.rand) + ", pied " + w.getBlockState(b));
			}
		});
		photo(50, "cocotiers");
		a(52, () -> cmds("gamemode survival @a", "tp @a -12.5 100 7.5 0 0"));
		serveur(60, (p, w) -> {
			BlockPos b = new BlockPos(-13, 100, 9);
			p.setHeldItem(Hand.MAIN_HAND, new ItemStack(Items.DIAMOND_AXE));
			p.interactionManager.tryHarvestBlock(b);
		});
		serveur(130, (p, w) -> {
			int bois = 0, feuilles = 0;
			for (BlockPos q : BlockPos.getAllInBoxMutable(-17, 100, 4, -9, 112, 14)) {
				String n = w.getBlockState(q).getBlock().getRegistryName().getPath();
				bois += n.equals("cocotier_log") ? 1 : 0;
				feuilles += n.equals("cocotier_leaves") ? 1 : 0;
			}
			EssaiVisuel.log("cocotier coupe : reste " + bois + " bois et " + feuilles + " feuilles");
		});
		a(135, () -> cmds("tp @a 0.5 102 -12.5 0 -5"));
		photo(160, "cocotier_coupe");
		fin += 170;
		// mandragore : 14 secondes en main, sans protection
		serveur(0, (p, w) -> {
			p.setHealth(20);
			p.setHeldItem(Hand.MAIN_HAND, Recettes.pile("mandragoreitem", 1));
		});
		serveur(160, (p, w) -> EssaiVisuel.log("mandragore, 8 s : vie " + p.getHealth()));
		serveur(290, (p, w) -> {
			EssaiVisuel.log("mandragore, 14 s : vie " + p.getHealth());
			p.setHeldItem(Hand.MAIN_HAND, ItemStack.EMPTY);
		});
		fin += 300;
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			preparer();
		if (tic == 20)
			cmds("gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
					"gamerule doWeatherCycle false", "gamerule naturalRegeneration false", "gamemode creative @a", "time set 6000", "weather clear",
					"fill -30 99 -30 30 99 30 minecraft:grass_block", "tp @a 0.5 100 0.5 0 5");
		for (Action x : ACTIONS)
			if (x.quand == tic)
				x.fait.run();
		if (tic == fin + 20) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
