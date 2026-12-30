package net.mcreator.lemopemod.village.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.BarrelTileEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Route;
import net.mcreator.lemopemod.village.Habitant;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.village.Bois;
import net.mcreator.lemopemod.village.Batiment;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.guilde.Territoires;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.TreeMap;
import java.util.Map;
import java.util.List;

/** Essai visuel (sorts=filature) : la Filature des Arachnes, son tissage, ses tentures, ses filets pendant un exercice et un raid, et le niveau 2. */
@OnlyIn(Dist.CLIENT)
public final class EssaiFilature {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiFilature() {
	}

	private static void a(int t, Runnable r) {
		PLAN.merge(t, r, (x, y) -> () -> {
			x.run();
			y.run();
		});
	}

	private static void cmds(int t, String... l) {
		a(t, () -> {
			for (String c : l)
				EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), c);
		});
	}

	private static void photo(int t, String nom) {
		a(t, () -> EssaiVisuel.capture(Minecraft.getInstance(), nom + "_a"));
	}

	private static void vue(int t, Consumer<VueScreen> f) {
		a(t, () -> {
			if (Minecraft.getInstance().currentScreen instanceof VueScreen)
				f.accept((VueScreen) Minecraft.getInstance().currentScreen);
			else
				EssaiVisuel.log("ERREUR : pas de vue du dessus");
		});
	}

	private static void cite(int t, BiConsumer<ServerWorld, Territoires.Cite> f) {
		a(t, () -> {
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> Territoires.cites(s).forEach(c -> f.accept(s.func_241755_D_(), c)));
		});
	}

	private static void poser(int t, Batiment b, int x, int z, int tour) {
		vue(t, v -> {
			v.choisir(b);
			v.viser(new BlockPos(x, HOTEL.getY() - 1, z), tour);
		});
		vue(t + 3, v -> {
			if (!v.poser())
				EssaiVisuel.log("ERREUR : " + b.id + " refuse");
		});
	}

	private static Chantier trouver(Territoires.Cite c, Batiment b) {
		for (Chantier ch : c.chantiers)
			if (ch.bat == b)
				return ch;
		return null;
	}

	/** Tous les coffres (ou les tonneaux) de ce batiment. */
	private static List<IInventory> coffres(ServerWorld w, Chantier e, boolean tonneaux) {
		List<IInventory> l = new java.util.ArrayList<>();
		for (TileEntity te : new java.util.ArrayList<>(w.loadedTileEntityList))
			if (te instanceof IInventory && e != null && te instanceof BarrelTileEntity == tonneaux && e.couvre(te.getPos().getX(), te.getPos().getZ()))
				l.add((IInventory) te);
		return l;
	}

	private static void etat(int t, String quand) {
		cite(t, (w, c) -> {
			EssaiVisuel.log("== " + quand + ", heure " + w.getDayTime() % 24000);
			for (Habitant h : c.habitants)
				if (h.peuple.equals("arachne"))
					EssaiVisuel.log("  " + h.nom + " poste " + h.poste + " " + h.activite.titre + " : " + h.fait + ", vie " + h.vie + ", porte " + h.sac);
			CompoundNBT n = new CompoundNBT();
			c.registre.ecrire(n);
			EssaiVisuel.log("  filature " + n.getCompound("filature") + ", raid " + c.registre.raids.bilan());
			for (Batiment b : new Batiment[]{Batiment.ENTREPOT, Batiment.FILATURE, Batiment.BUCHERON})
				for (boolean x : new boolean[]{false, true}) {
					StringBuilder l = new StringBuilder();
					for (IInventory k : coffres(w, trouver(c, b), x))
						for (int i = 0; i < k.getSizeInventory(); i++)
							if (!k.getStackInSlot(i).isEmpty())
								l.append(k.getStackInSlot(i)).append(", ");
					if (l.length() > 0)
						EssaiVisuel.log("  " + b.id + (x ? " tonneaux : " : " coffres : ") + l);
				}
			for (net.minecraft.entity.LivingEntity g : w.getEntitiesWithinAABB(net.mcreator.lemopemod.gobelin.Gobelin.class, new net.minecraft.util.math.AxisAlignedBB(-90, 40, -90, 90, 100, 90)))
				EssaiVisuel.log("  " + g.getType().getRegistryName().getPath() + " en " + g.getPosition() + (w.getBlockState(g.getPosition()).getBlock() == net.minecraft.block.Blocks.COBWEB ? ", dans une toile" : ""));
			EssaiVisuel.log("  soucis " + c.registre.soucis.keySet());
		});
	}

	private static void suivre(int t) {
		cite(t, (w, c) -> {
			for (Habitant h : c.habitants)
				if (h.peuple.equals("arachne") && w.getEntityByUuid(h.corps) != null) {
					EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "execute at " + h.corps + " run tp @a ~-2.6 ~1.4 ~2.2 -130 22");
					return;
				}
			EssaiVisuel.log("pas d'Arachne visible");
		});
	}

	private static void preparer() {
		cmds(5, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule doWeatherCycle false", "time set 1000",
				"weather clear", "gamemode creative @a", "tp @a 4 60 14 180 10");
		for (int x = -80; x < 80; x += 32)
			for (int z = -80; z < 80; z += 32)
				cmds(20 + (x + 80) / 16, "fill " + x + " 56 " + z + " " + (x + 31) + " 58 " + (z + 31) + " minecraft:dirt", "fill " + x + " 59 " + z + " " + (x + 31) + " 59 " + (z + 31) + " minecraft:grass_block",
						"fill " + x + " 60 " + z + " " + (x + 31) + " 74 " + (z + 31) + " minecraft:air");
		cmds(55, "setblock 0 60 0 lemopemodv2:hotel_de_ville");
		cmds(60, "tp @a 4 60 14 180 10", "execute as @a run guilde cite 0 60 0");
		a(85, () -> VillageReseau.ouvrir(HOTEL));
		for (int i = 0; i < 3; i++) // un serveur lent rate parfois la premiere demande
			a(99 + i * 9, () -> {
				if (!(Minecraft.getInstance().currentScreen instanceof VueScreen))
					VillageReseau.ouvrir(HOTEL);
			});
		cite(100, (w, c) -> c.niveau = 2);
		poser(120, Batiment.HOTEL_DE_VILLE, 0, 0, 2);
		vue(125, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		poser(130, Batiment.MAISON_A, -20, 8, 1);
		poser(136, Batiment.MAISON_B, -20, 24, 1);
		poser(142, Batiment.FILATURE, 6, 26, 0);
		poser(148, Batiment.ENTREPOT, 26, -8, 3);
		poser(154, Batiment.BUCHERON, 27, 26, 3);
		poser(160, Batiment.GARDE, 0, -28, 0);
		poser(166, Batiment.MAISON_B, -20, -12, 1);
		cmds(215, "execute as @a run guilde batir");
		cite(230, (w, c) -> {
			for (Chantier ch : c.chantiers)
				if (!ch.fini)
					EssaiVisuel.log("ERREUR : pas fini " + ch.bat.id + " " + ch.etape + "/" + ch.total());
		});
		for (int i = 0; i < 4; i++)
			cite(240 + i * 21, (w, c) -> c.prochain = 0);
		for (int i = 4; i < 6; i++)
			cite(240 + i * 21, (w, c) -> c.prochain = 0);
		cite(375, (w, c) -> {
			for (Habitant h : c.habitants) // un autre que l'Arachne garde la tour
				if (h.poste == trouver(c, Batiment.ENTREPOT).id)
					EssaiVisuel.log("magasinier : " + h.nom);
			for (Habitant h : c.habitants)
				if (!h.peuple.equals("arachne") && h.poste != trouver(c, Batiment.ENTREPOT).id) {
					h.voulu = trouver(c, Batiment.GARDE).id;
					break;
				}
			IInventory e = coffres(w, trouver(c, Batiment.ENTREPOT), false).get(0);
			ItemStack[] l = {new ItemStack(Items.WHITE_WOOL, 40), new ItemStack(Items.OAK_PLANKS, 16), new ItemStack(Items.STRING, 40), new ItemStack(Items.BREAD, 64), new ItemStack(Items.STICK, 4)};
			for (int i = 0; i < l.length; i++)
				e.setInventorySlotContents(i, l[i]);
		});
		vue(380, v -> v.choisir(Batiment.FILATURE));
		photo(395, "f01_carte");
		vue(397, v -> v.choisir(null));
		a(400, () -> FilatureScreen.demander("ouvrir", 0));
		photo(415, "f02_fenetre");
		for (int i = 0; i < 7; i++) {
			int n = i;
			a(416 + i, () -> FilatureScreen.demander("voulu", n));
		}
		photo(432, "f03_commandes");
		a(435, () -> Minecraft.getInstance().displayGuiScreen(null));
		// des murs : palissade au nord, remparts ailleurs
		a(436, () -> VillageReseau.ouvrir(HOTEL));
		mur(445, Route.Revetement.PALISSADE, 46, -44, -44, -44);
		mur(451, Route.Revetement.REMPART, -44, -44, -44, 46);
		mur(457, Route.Revetement.REMPART, -44, 46, 46, 46);
		mur(463, Route.Revetement.REMPART, 46, 46, 46, -44);
		cmds(470, "execute as @a run guilde batir");
		cite(475, (w, c) -> {
			c.stock[0] = c.stock[1] = 6000;
			for (int i = 0; i < 400; i++)
				c.registre.finirMurs(w, c);
		});
		vue(480, v -> v.closeScreen());
		cmds(482, "gamemode spectator @a", "tp @a 22 69 11 45 22");
		photo(520, "f04_filature");
		cmds(525, "tp @a 6.5 61 25 0 20");
		photo(550, "f05_dedans");
		// les trois tentures contre un mur, courtes et longues
		cmds(552, "fill -8 60 70 4 64 70 minecraft:oak_planks", "setblock -7 62 69 lemopemodv2:tenture_veuve[facing=north,part=seul]", "setblock -3 62 69 lemopemodv2:tenture_argiope[facing=north,part=seul]",
				"setblock 1 62 69 lemopemodv2:tenture_fantome[facing=north,part=seul]");
		for (int i = 0; i < 3; i++)
			for (int k = 0; k < 3; k++)
				cmds(554 + k, "setblock " + (-5 + i * 4) + " " + (63 - k) + " 69 lemopemodv2:tenture_" + new String[]{"veuve", "argiope", "fantome"}[i] + "[facing=north]");
		cmds(558, "tp @a -1.5 61 64 0 0");
		photo(585, "f06_tentures");
		for (int i = 0; i < 16; i++) {
			suivre(600 + i * 100);
			photo(606 + i * 100, String.format("f%02d_arachne", 10 + i));
			if (i % 5 == 2) {
				cmds(640 + i * 100, "tp @a 6.5 61 25 0 20");
				photo(660 + i * 100, String.format("f%02d_metier", 10 + i));
			}
			if (i % 4 == 3)
				etat(608 + i * 100, "tissage");
		}
		for (int i = 0; i < 8; i++) {
			suivre(2300 + i * 130);
			photo(2306 + i * 130, "f27_" + i + "_filets");
		}
		a(3355, () -> FilatureScreen.demander("ouvrir", 0));
		photo(3370, "f28_fenetre");
		a(3375, () -> Minecraft.getInstance().displayGuiScreen(null));
		// un exercice, puis un vrai raid
		a(3380, () -> raid("exercice"));
		for (int i = 0; i < 5; i++) {
			gobelin(3500 + i * 160);
			photo(3508 + i * 160, "f3" + i + "_exercice");
			etat(3510 + i * 160, "exercice");
		}
		cite(4300, (w, c) -> c.registre.raids.pourCeSoir(w));
		cmds(4305, "time set 11200", "tp @a 3 63 -3 0 5");
		cmds(4420, "time set 12700", "effect give @a minecraft:night_vision 9999 0 true");
		for (int i = 0; i < 9; i++) {
			gobelin(4540 + i * 150);
			photo(4548 + i * 150, "f4" + i + "_raid");
			etat(4550 + i * 150, "raid");
		}
		etat(6000, "apres le raid");
		cite(6002, (w, c) -> { // une banniere posee, et aucune toile oubliee
			int n = 0;
			for (BlockPos p : BlockPos.getAllInBoxMutable(-75, 59, -75, 75, 66, 75))
				if (w.getBlockState(p).getBlock() == net.minecraft.block.Blocks.COBWEB)
					n++;
			EssaiVisuel.log("toiles qui restent : " + n);
		});
		// niveau 2
		cmds(6005, "gamemode spectator @a", "time set 25000");
		cite(6010, (w, c) -> {
			c.niveau = 3;
			for (Chantier ch : c.chantiers)
				if (ch.bat == Batiment.FILATURE)
					VillageReseau.demander(VillageReseau.AMELIORER, numero(ch.id));
		});
		a(6030, () -> VillageReseau.ouvrir(HOTEL));
		poser(6035, Batiment.MAISON_A, -20, -30, 1);
		cmds(6045, "execute as @a run guilde batir");
		vue(6055, v -> v.closeScreen());
		for (int i = 0; i < 4; i++)
			cite(6070 + i * 21, (w, c) -> c.prochain = 0);
		cmds(6160, "tp @a 25 75 7 45 22");
		photo(6200, "f50_niveau2");
		cmds(6205, "tp @a 6.5 66 26.3 0 25");
		photo(6235, "f51_etage");
		cmds(6240, "tp @a 6.5 61 25 0 20");
		photo(6270, "f52_dedans");
		a(6275, () -> FilatureScreen.demander("ouvrir", 0));
		photo(6290, "f53_fenetre");
		a(6295, () -> FilatureScreen.demander("couleur", 1));
		a(6297, () -> FilatureScreen.demander("motif", 0));
		photo(6310, "f54_couleur");
		a(6315, () -> Minecraft.getInstance().displayGuiScreen(null));
		suivre(6900);
		photo(6906, "f55_arachne");
		etat(7400, "niveau 2, a deux");
	}

	/** Se place pres du gobelin le plus proche de l'hotel, si possible dans une toile. */
	private static void gobelin(int t) {
		cite(t, (w, c) -> {
			net.minecraft.entity.LivingEntity m = null;
			double mieux = 0;
			for (net.minecraft.entity.LivingEntity g : w.getEntitiesWithinAABB(net.mcreator.lemopemod.gobelin.Gobelin.class, new net.minecraft.util.math.AxisAlignedBB(-90, 40, -90, 90, 100, 90))) {
				double d = g.getPosition().distanceSq(HOTEL) - (w.getBlockState(g.getPosition()).getBlock() == net.minecraft.block.Blocks.COBWEB ? 1e6 : 0);
				if (m == null || d < mieux) {
					m = g;
					mieux = d;
				}
			}
			if (m == null)
				EssaiVisuel.log("pas de gobelin");
			else
				EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "execute at " + m.getUniqueID() + " run tp @a ~-3.6 ~2.6 ~3.4 -133 26");
		});
	}

	private static void mur(int t, Route.Revetement sol, int xa, int za, int xb, int zb) {
		a(t, () -> {
			CompoundNBT n = new CompoundNBT();
			n.putInt("xa", xa);
			n.putInt("za", za);
			n.putInt("xb", xb);
			n.putInt("zb", zb);
			n.putInt("largeur", 3);
			n.putString("sol", sol.name());
			VillageReseau.demander(VillageReseau.ROUTE, n);
		});
	}	private static void raid(String op) {
		CompoundNBT n = new CompoundNBT();
		n.putString("op", op);
		VillageReseau.demander(VillageReseau.RAID, n);
	}

	private static CompoundNBT numero(int id) {
		CompoundNBT n = new CompoundNBT();
		n.putInt("id", id);
		return n;
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			preparer();
		mc.gameSettings.hideGUI = false;
		Runnable r = PLAN.get(tic);
		if (r != null)
			r.run();
		if (tic == 7450) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
