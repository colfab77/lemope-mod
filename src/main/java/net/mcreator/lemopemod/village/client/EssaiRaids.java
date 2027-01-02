package net.mcreator.lemopemod.village.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.Route;
import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Habitant;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.village.Bois;
import net.mcreator.lemopemod.village.Mission;
import net.mcreator.lemopemod.village.Batiment;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.guilde.Territoires;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.TreeMap;
import java.util.Map;
import java.util.List;

/** Essai visuel (sorts=raids) : les murs et leurs portes, un exercice, puis une vraie attaque des gobelins. */
@OnlyIn(Dist.CLIENT)
public final class EssaiRaids {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiRaids() {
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

	private static void coffre(int t, Batiment b, ItemStack... l) {
		cite(t, (w, c) -> {
			Chantier e = trouver(c, b);
			for (TileEntity te : new java.util.ArrayList<>(w.loadedTileEntityList))
				if (e != null && te instanceof ChestTileEntity && e.couvre(te.getPos().getX(), te.getPos().getZ())) {
					for (int i = 0; i < l.length; i++)
						((ChestTileEntity) te).setInventorySlotContents(i, l[i].copy());
					return;
				}
			EssaiVisuel.log("ERREUR : pas de coffre dans " + b.id);
		});
	}

	private static void etat(int t, String quand) {
		cite(t, (w, c) -> {
			EssaiVisuel.log("== " + quand + ", heure " + w.getDayTime() % 24000 + ", tresor " + c.registre.eco.tresor + ", raid " + c.registre.raids.bilan());
			for (Habitant h : c.habitants)
				if (!quand.equals("pillage"))
					EssaiVisuel.log("  " + h.nom + " poste " + h.poste + " " + h.activite.titre + " : " + h.fait + ", vie " + (int) h.vie + ", en " + h.pos + (h.aventure == null ? "" : ", " + h.aventure.classe));
			StringBuilder g = new StringBuilder();
			for (net.minecraft.entity.Entity e : w.getEntitiesWithinAABB(net.mcreator.lemopemod.gobelin.Gobelin.class, new net.minecraft.util.math.AxisAlignedBB(-90, 40, -90, 90, 100, 90)))
				g.append(e.getType().getRegistryName().getPath()).append(' ').append(e.getPosition().getX()).append(',').append(e.getPosition().getY()).append(',').append(e.getPosition().getZ()).append(" ; ");
			EssaiVisuel.log("  gobelins : " + g);
			if (!quand.equals("pillage"))
				EssaiVisuel.log("  soucis " + c.registre.soucis.keySet() + ", stock " + java.util.Arrays.toString(c.stock));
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
	}

	private static void preparer() {
		cmds(5, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule doWeatherCycle false", "time set 5000", "difficulty normal",
				"weather clear", "gamemode creative @a", "tp @a 4 60 14 180 10");
		for (int x = -112; x < 112; x += 32)
			for (int z = -112; z < 112; z += 32)
				cmds(20 + (x + 112) / 16, "fill " + x + " 56 " + z + " " + (x + 31) + " 58 " + (z + 31) + " minecraft:dirt", "fill " + x + " 59 " + z + " " + (x + 31) + " 59 " + (z + 31) + " minecraft:grass_block",
						"fill " + x + " 60 " + z + " " + (x + 31) + " 74 " + (z + 31) + " minecraft:air");
		cmds(55, "setblock 0 60 0 lemopemodv2:hotel_de_ville");
		cmds(60, "tp @a 4 60 14 180 10", "execute as @a run guilde cite 0 60 0");
		a(85, () -> VillageReseau.ouvrir(HOTEL));
		cite(100, (w, c) -> c.niveau = 3);
		poser(120, Batiment.HOTEL_DE_VILLE, 0, 0, 2);
		vue(125, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		poser(130, Batiment.MAISON_A, -20, 4, 1);
		poser(133, Batiment.MAISON_B, -20, 18, 1);
		poser(136, Batiment.MAISON_B, -20, -12, 1);
		poser(142, Batiment.GUILDE, 8, 26, 0);
		poser(148, Batiment.ENTREPOT, 27, 2, 3);
		poser(154, Batiment.GARDE, 24, -20, 0);
		poser(160, Batiment.TAVERNE, -20, 34, 0);
		cmds(215, "execute as @a run guilde batir");
		cite(230, (w, c) -> {
			c.registre.eco.tresor = 500;
			c.stock[0] = c.stock[1] = 6000;
		});
		for (int i = 0; i < 6; i++)
			cite(240 + i * 21, (w, c) -> c.prochain = 0);
		cite(380, (w, c) -> {
			for (Habitant h : c.habitants)
				if (h == c.habitants.get(0))
					h.voulu = trouver(c, Batiment.GARDE).id;
		});
		coffre(385, Batiment.ENTREPOT, new ItemStack(Items.BREAD, 64), new ItemStack(Items.IRON_INGOT, 32), new ItemStack(Items.OAK_LOG, 64), new ItemStack(Items.DIAMOND, 5));
		coffre(386, Batiment.GUILDE, new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.BOW), new ItemStack(Items.IRON_SWORD));
		for (int i = 0; i < 3; i++) {
			cite(390 + i * 30, (w, c) -> c.registre.aventures.arriver(w, c, trouver(c, Batiment.TAVERNE)));
			cite(400 + i * 30, (w, c) -> {
				if (c.registre.aventures.voyageurs.isEmpty())
					return;
				int id = c.registre.aventures.voyageurs.get(0).id;
				Minecraft.getInstance().execute(() -> AventuresScreen.demander("engager", id, 0));
			});
		}
		// une route vers l'est, puis des murs : palissade au nord, remparts ailleurs
		mur(500, Route.Revetement.PAVES, 36, 14, 60, 14);
		mur(505, Route.Revetement.REMPART, -44, 46, 46, 46);
		mur(510, Route.Revetement.REMPART, 46, 46, 46, -44);
		mur(515, Route.Revetement.PALISSADE, 46, -44, -44, -44);
		mur(520, Route.Revetement.REMPART, -44, -44, -44, 46);
		a(525, () -> VillageReseau.ouvrir(HOTEL));
		vue(560, v -> v.voirDefense(true));
		photo(580, "r01_defense");
		vue(585, v -> {
			v.voirRoutes(true);
			for (int i = 0; i < 4; i++)
				v.revetement(1);
		});
		photo(600, "r02_murs");
		a(610, () -> Minecraft.getInstance().displayGuiScreen(null));
		cite(620, (w, c) -> {
			for (int i = 0; i < 400; i++)
				c.registre.finirMurs(w, c);
			EssaiVisuel.log("murs finis");
		});
		cmds(640, "gamemode spectator @a", "tp @a 62 72 62 135 25");
		photo(680, "r03_coin");
		cmds(685, "tp @a 60 64 14 90 8");
		photo(710, "r04_porte");
		cmds(715, "tp @a 6 66 -62 0 15");
		photo(745, "r05_palissade");
		cmds(750, "tp @a 3 62 -3 0 5");
		etat(1100, "avant l'exercice");
		a(1105, () -> demande("exercice"));
		for (int i = 0; i < 5; i++) {
			suivre(1200 + i * 200);
			photo(1215 + i * 200, "r1" + i + "_exercice");
			etat(1220 + i * 200, "exercice");
		}
		etat(2700, "exercice fini");
		// une vraie attaque
		cite(2705, (w, c) -> {
			c.registre.raids.pourCeSoir(w);
		});
		cmds(2710, "time set 11200");
		a(2760, () -> VillageReseau.ouvrir(HOTEL));
		vue(2790, v -> v.voirDefense(true));
		photo(2805, "r20_annonce");
		a(2810, () -> Minecraft.getInstance().displayGuiScreen(null));
		etat(2815, "annonce");
		cmds(2820, "time set 12700");
		for (int i = 0; i < 6; i++) {
			suivre(2900 + i * 250);
			photo(2915 + i * 250, String.format("r%02d_raid", 30 + i));
			etat(2920 + i * 250, "raid");
		}
		etat(4400, "fin du raid");
		// un second, au stade suivant et sans personne pour defendre : la cite doit etre pillee
		cmds(4405, "time set 5000", "tp @a 3 62 -3 0 5");
		cite(4410, (w, c) -> {
			c.niveau = 4;
			for (Habitant h : c.habitants) {
				if (h.aventure != null)
					h.aventure.repos = Long.MAX_VALUE;
				else if (h.poste == trouver(c, Batiment.GARDE).id)
					h.voulu = -1;
			}
			c.registre.raids.pourCeSoir(w);
		});
		cmds(4460, "time set 11200");
		etat(4520, "seconde annonce");
		cmds(4525, "time set 12700");
		for (int i = 0; i < 20; i++) // increvables : on veut les voir voler et ressortir
			cmds(4540 + i * 100, "effect give @e[type=!player,type=!lemopemodv2:habitant] minecraft:resistance 300 4 true");
		for (int i = 0; i < 13; i++) {
			suivre(4600 + i * 300);
			photo(4615 + i * 300, String.format("r%02d_pillage", 40 + i));
			etat(4620 + i * 300, "pillage");
		}
		cite(5000, (w, c) -> { // la sauvegarde garde tout, meme en plein combat
			CompoundNBT n = new CompoundNBT(), m = new CompoundNBT();
			c.registre.ecrire(n);
			net.mcreator.lemopemod.village.Metiers.Registre r = new net.mcreator.lemopemod.village.Metiers.Registre();
			r.lire(n);
			r.ecrire(m);
			EssaiVisuel.log("sauvegarde identique : " + n.getCompound("raids").equals(m.getCompound("raids")) + " " + n.get("routes").equals(m.get("routes")));
		});
		etat(8600, "fin du pillage");
		cmds(8605, "time set 5000", "tp @a 60 72 -60 45 25");
		photo(9000, "r60_apres");
		etat(9010, "rebati");
		// l'alerte generale : un yeti a une corne entre dans la cite
		cite(9015, (w, c) -> {
			for (Habitant h : c.habitants) {
				if (h.aventure != null)
					h.aventure.repos = 0;
				else if (h.voulu == -1)
					h.voulu = trouver(c, Batiment.GARDE).id;
			}
		});
		cmds(9040, "summon lemopemodv2:yeti_corne 14 60 -14", "gamemode spectator @a", "tp @a 28 68 -26 45 30");
		for (int i = 0; i < 5; i++) {
			photo(9080 + i * 160, "r7" + i + "_alerte");
			cite(9085 + i * 160, (w, c) -> {
				EssaiVisuel.log("ALERTE " + c.registre.alerte.bilan());
				for (Habitant h : c.habitants)
					EssaiVisuel.log("  " + h.nom + " " + h.activite.titre + " : " + h.fait + ", vie " + (int) h.vie + ", en " + h.pos);
			});
		}
	}

	private static void demande(String op) {
		CompoundNBT n = new CompoundNBT();
		n.putString("op", op);
		VillageReseau.demander(VillageReseau.RAID, n);
	}

	/** Chaque gobelin : ou il apparait, quand il grimpe, quand il passe le mur, ou il disparait (murs a 44 et 46 blocs). */
	private static final Map<java.util.UUID, String> VUS = new java.util.HashMap<>();

	private static void surveiller(ServerWorld w) {
		Map<java.util.UUID, String> la = new java.util.HashMap<>();
		for (net.minecraft.entity.Entity e : w.getEntitiesWithinAABB(net.mcreator.lemopemod.gobelin.Gobelin.class, new net.minecraft.util.math.AxisAlignedBB(-130, 40, -130, 130, 120, 130))) {
			BlockPos p = e.getPosition();
			String ou = (p.getX() > -44 && p.getX() < 46 && p.getZ() > -44 && p.getZ() < 46 ? "DEDANS" : "dehors") + (e.getPersistentData().contains("lemope_grimpe") ? " grimpe" : "");
			la.put(e.getUniqueID(), ou);
			String avant = VUS.get(e.getUniqueID());
			if (!ou.equals(avant))
				EssaiVisuel.log((avant == null && ou.startsWith("DEDANS") ? "ERREUR : " : "") + tic + " " + e.getType().getRegistryName().getPath() + " " + (avant == null ? "apparait" : avant + " ->") + " " + ou + " en " + p);
		}
		VUS.forEach((id, ou) -> {
			if (!la.containsKey(id))
				EssaiVisuel.log(tic + " un gobelin s'en va ou meurt, " + ou);
		});
		VUS.clear();
		VUS.putAll(la);
	}

	private static void suivre(int t) {
		cite(t, (w, c) -> {
			List<net.minecraft.entity.LivingEntity> l = c.registre.raids.vus(w);
			if (l.isEmpty()) {
				EssaiVisuel.log("plus de gobelin");
				return;
			}
			net.minecraft.entity.LivingEntity m = l.get(0);
			BlockPos p = m.getPosition();
			double d = Math.max(1, Math.sqrt(p.getX() * p.getX() + p.getZ() * p.getZ()));
			EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f facing %d %d %d", p.getX() + p.getX() / d * 9, p.getY() + 7, p.getZ() + p.getZ() / d * 9, p.getX(), p.getY(), p.getZ()));
		});
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			preparer();
		mc.gameSettings.hideGUI = false;
		if (tic > 1100 && tic % 4 == 0)
			mc.getIntegratedServer().execute(() -> surveiller(mc.getIntegratedServer().func_241755_D_()));
		Runnable r = PLAN.get(tic);
		if (r != null)
			r.run();
		if (tic == 9900) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
