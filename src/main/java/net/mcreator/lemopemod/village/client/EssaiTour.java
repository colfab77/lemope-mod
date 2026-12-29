package net.mcreator.lemopemod.village.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageReseau;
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

/** Essai visuel (sorts=tour) : la Tour-lanterne, son Veilleur, les reverberes poses, allumes puis eteints, et l'alerte du niveau 2. */
@OnlyIn(Dist.CLIENT)
public final class EssaiTour {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiTour() {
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

	private static void etat(int t, String quand) {
		cite(t, (w, c) -> {
			int allumes = 0, sol = 0;
			List<BlockPos> l = c.registre.rues.liste();
			for (BlockPos p : l) {
				allumes += w.getBlockState(p).getLightValue(w, p) > 0 ? 1 : 0;
				sol += p.getY() == 62 ? 1 : 0;
			}
			EssaiVisuel.log("== " + quand + ", heure " + w.getDayTime() % 24000 + " : " + l.size() + " reverberes, " + allumes + " allumes, " + sol + " a la bonne hauteur " + l);
			for (Habitant h : c.habitants)
				EssaiVisuel.log("  " + h.nom + " peuple [" + h.peuple + "] poste " + h.poste + " " + h.activite.titre + " : " + h.fait + ", porte " + h.sac + ", en " + h.pos);
			EssaiVisuel.log("  monstres " + w.getEntitiesWithinAABB(net.minecraft.entity.monster.MonsterEntity.class, new AxisAlignedBB(-46, 58, -46, 46, 80, 46)).size() + " ; soucis " + c.registre.soucis.keySet());
		});
	}

	private static void suivre(int t) {
		cite(t, (w, c) -> {
			for (Habitant h : c.habitants)
				for (Chantier x : c.chantiers)
					if (x.id == h.poste && x.bat == Batiment.TOUR_LANTERNE) {
						EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "execute at " + h.corps + " run tp @a ~3 ~1 ~3 135 10");
						return;
					}
			EssaiVisuel.log("ERREUR : pas de Veilleur");
		});
	}

	private static void naturels(int t) {
		cite(t, (w, c) -> {
			// l'evenement que le jeu envoie avant chaque apparition naturelle
			net.minecraft.entity.monster.ZombieEntity z = net.minecraft.entity.EntityType.ZOMBIE.create(w);
			for (int[] p : new int[][]{{10, 10}, {46, 46}, {120, 0}}) {
				z.setPosition(p[0], 60, p[1]);
				net.minecraftforge.eventbus.api.Event.Result r = net.minecraftforge.event.ForgeEventFactory.canEntitySpawn(z, w, p[0], 60, p[1], null, net.minecraft.entity.SpawnReason.NATURAL);
				EssaiVisuel.log("apparition naturelle en " + p[0] + " " + p[1] + " : " + r);
			}
		});
	}

	private static void preparer() {
		cmds(5, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule doWeatherCycle false", "time set 1000",
				"weather clear", "gamemode creative @a", "tp @a 4 60 14 180 10");
		cmds(30, "fill -46 55 -46 0 58 0 minecraft:dirt", "fill 1 55 -46 46 58 0 minecraft:dirt", "fill -46 55 1 0 58 46 minecraft:dirt", "fill 1 55 1 46 58 46 minecraft:dirt",
				"fill -46 59 -46 46 59 46 minecraft:grass_block", "fill -46 60 -46 0 70 0 minecraft:air", "fill 1 60 -46 46 70 0 minecraft:air", "fill -46 60 1 0 70 46 minecraft:air",
				"fill 1 60 1 46 70 46 minecraft:air", "setblock 0 60 0 lemopemodv2:hotel_de_ville");
		cmds(60, "tp @a 4 60 14 180 10", "execute as @a run guilde cite 0 60 0");
		a(85, () -> VillageReseau.ouvrir(HOTEL));
		cite(100, (w, c) -> c.niveau = 2);
		poser(120, Batiment.HOTEL_DE_VILLE, 0, 0, 2);
		vue(125, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		poser(130, Batiment.MAISON_A, -20, 8, 1);
		poser(136, Batiment.MAISON_B, -20, 24, 1);
		poser(142, Batiment.TOUR_LANTERNE, 0, 24, 0);
		poser(148, Batiment.FERMIER, -20, -26, 1);
		poser(154, Batiment.ENTREPOT, 24, -8, 3);
		a(212, () -> { // une route de terre : les reverberes doivent la border
			CompoundNBT n = new CompoundNBT();
			n.putInt("xa", -10);
			n.putInt("za", -34);
			n.putInt("xb", -10);
			n.putInt("zb", 34);
			n.putInt("largeur", 3);
			n.putString("sol", "TERRE");
			VillageReseau.demander(VillageReseau.ROUTE, n);
		});
		cmds(215, "execute as @a run guilde batir");
		cite(230, (w, c) -> {
			for (Chantier ch : c.chantiers)
				if (!ch.fini)
					EssaiVisuel.log("ERREUR : pas fini " + ch.bat.id + " " + ch.etape + "/" + ch.total());
		});
		vue(235, v -> v.choisir(Batiment.TOUR_LANTERNE));
		photo(250, "l01_carte");
		naturels(255);
		for (int i = 0; i < 5; i++)
			cite(270 + i * 21, (w, c) -> c.prochain = 0);
		etat(400, "arrivees, sans charbon");
		a(410, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(412, "gamemode spectator @a", "time set 9100");
		cmds(415, "tp @a 14 76 44 150 10");
		photo(440, "l02_tour_jour");
		cmds(445, "tp @a 1.5 76.2 25.5 0 10");
		photo(470, "l03_chambre");
		cmds(475, "tp @a 3 61.5 22.5 60 10");
		photo(500, "l04_dedans");
		naturels(505);
		etat(1000, "sans charbon");
		cite(1005, (w, c) -> {
			Chantier e = trouver(c, Batiment.TOUR_LANTERNE);
			for (TileEntity te : new java.util.ArrayList<>(w.loadedTileEntityList))
				if (te instanceof ChestTileEntity && e.couvre(te.getPos().getX(), te.getPos().getZ())) {
					((ChestTileEntity) te).setInventorySlotContents(0, new ItemStack(Items.OAK_LOG, 64));
					((ChestTileEntity) te).setInventorySlotContents(1, new ItemStack(Items.CHARCOAL, 64));
					((ChestTileEntity) te).setInventorySlotContents(2, new ItemStack(Items.BREAD, 40));
					EssaiVisuel.log("coffre rempli");
				}
		});
		for (int i = 0; i < 4; i++) {
			suivre(1500 + i * 300);
			photo(1512 + i * 300, "l1" + i + "_pose");
		}
		etat(3300, "apres-midi");
		cite(3310, (w, c) -> { // le joueur en retire un : il ne doit pas revenir au meme endroit
			List<BlockPos> l = c.registre.rues.liste();
			if (!l.isEmpty()) {
				EssaiVisuel.log("retire " + l.get(0));
				w.destroyBlock(l.get(0), false);
				w.destroyBlock(l.get(0).down(), false);
				w.destroyBlock(l.get(0).down(2), false);
			}
		});
		cmds(3320, "time set 11600");
		suivre(3400);
		photo(3412, "l20_allume");
		cmds(3420, "tp @a 14 84 40 150 35");
		photo(3445, "l21_soir");
		cmds(5000, "time set 14500");
		etat(5005, "nuit");
		cmds(5010, "tp @a 14 84 40 150 35");
		photo(5040, "l22_nuit");
		suivre(5045);
		photo(5057, "l23_ronde");
		cmds(5060, "tp @a -13 61.5 0 -20 0");
		photo(5085, "l24_rue");
		// le niveau 2 : alerte
		cite(5100, (w, c) -> {
			for (Chantier ch : c.chantiers)
				if (ch.bat == Batiment.TOUR_LANTERNE)
					VillageReseau.demander(VillageReseau.AMELIORER, numero(ch.id));
		});
		cmds(5130, "execute as @a run guilde batir");
		cmds(5160, "tp @a 16 84 48 150 12");
		photo(5190, "l30_niveau2");
		cmds(5195, "tp @a 0.5 87 21.5 0 25");
		photo(5220, "l31_chambre2");
		cmds(5222, "tp @a -22 66 -30 -20 12");
		photo(5224 + 12, "l33_route");
		cmds(5240, "summon minecraft:zombie 12 60 -20 {PersistenceRequired:1b}", "tp @a 14 62 -12 160 5");
		photo(5260, "l32_alerte");
		etat(5265, "alerte");
		cmds(5270, "kill @e[type=minecraft:zombie]", "time set 22900");
		etat(7400, "aube");
		cmds(7405, "time set 2000");
		etat(7900, "jour");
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
		if (tic == 7920) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
