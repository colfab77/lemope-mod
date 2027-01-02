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
import net.minecraft.item.Item;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Habitant;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.village.Bois;
import net.mcreator.lemopemod.village.Apparence;
import net.mcreator.lemopemod.village.Batiment;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.guilde.Territoires;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.TreeMap;
import java.util.Map;
import java.util.List;

/** Essai visuel (sorts=gardes) : les armures sur chaque peuple, la fenetre des gardes, l'infirmerie, puis deux vraies attaques de force 27. */
@OnlyIn(Dist.CLIENT)
public final class EssaiGardes {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static final String M = "lemopemodv2:";
	private static int tic = -1;

	private EssaiGardes() {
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
				if (h.garde != null || h.soins > 0 || !quand.startsWith("raid"))
					EssaiVisuel.log("  " + h.nom + " poste " + h.poste + " " + h.activite.titre + " : " + h.fait + ", vie " + (int) h.vie + (h.soins > 0 ? ", SOINS " + h.soins + " lit " + h.litSoin : "") + ", en " + h.pos
							+ (h.garde == null ? "" : ", garde niv " + h.garde.niveau + " xp " + h.garde.xp + " vie max " + h.garde.vie() + " frappe " + h.garde.degats(2) + " armure " + h.garde.armure(2)));
		});
	}

	private static String objet(String id) {
		return id.isEmpty() ? "{}" : "{id:\"" + id + "\",Count:1b}";
	}

	/** Un mannequin de ce peuple, avec cette armure (prefixe des quatre pieces) et cette arme. */
	private static String mannequin(Apparence a, double x, double z, int lacet, String armure, String arme) {
		return "summon lemopemodv2:habitant " + x + " 100 " + z + " {NoAI:1b,Vitrine:1b,Visage:" + a.ordinal() + ",Rotation:[" + lacet + "f,0f],ArmorItems:[" + objet(armure + "_boots") + "," + objet(armure + "_leggings") + ","
				+ objet(armure + "_chestplate") + "," + objet(armure + "_helmet") + "],HandItems:[" + objet(arme) + ",{}]}";
	}

	/** Chaque peuple en armure, de face puis de trois quarts. */
	private static void galerie() {
		Apparence[] qui = {Apparence.CORNU_FORET, Apparence.MASQUE_SPORES, Apparence.FELE_NEIGE, Apparence.ARACHNE_VEUVE, Apparence.ENCRIER_POURPRE, Apparence.VEILLEUR_AMBRE, Apparence.LIEVRE_GARENNE, Apparence.RAT_1,
				Apparence.FENNEC_1, Apparence.PORCIN_1, Apparence.TORTUE_VERTE_LOTUS};
		String[] tenues = {"iron", "leather", M + "armure_oricron", M + "samourai_tortue", "diamond", M + "givrelithearmure_armor", M + "armure_porte_serment"};
		for (int k = 0; k < 9; k++) {
			String[] l = new String[4];
			for (int i = 0; i < 4; i++) {
				int q = k < 6 ? k / 2 * 4 + i : i * 3;
				int lacet = k < 6 && k % 2 == 1 ? 235 : 190;
				l[i] = q >= qui.length ? "say" : mannequin(qui[q], 3.35 - i * 1.9, 4.6, lacet, k < 6 ? tenues[0] : tenues[1 + (k - 6) * 2 + i % 2], k == 7 ? "minecraft:bow" : "minecraft:iron_sword");
			}
			cmds(40 + k * 40, "kill @e[type=lemopemodv2:habitant]");
			cmds(44 + k * 40, l);
			photo(70 + k * 40, "g0" + k + "_tenues");
		}
		cmds(405, "kill @e[type=lemopemodv2:habitant]");
	}

	private static void preparer() {
		cmds(5, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule doWeatherCycle false", "time set 5000", "difficulty normal",
				"weather clear", "gamemode creative @a", "tp @a 0.5 110 0.5 0 5");
		cmds(15, "fill -15 99 -10 15 99 30 minecraft:grass_block", "tp @a 0.5 100 0.5 0 5");
		galerie();
		cmds(410, "fill -15 99 -10 15 99 30 minecraft:air", "tp @a 4 60 14 180 10");
		for (int x = -80; x < 80; x += 32)
			for (int z = -80; z < 80; z += 32)
				cmds(420 + (x + 80) / 16, "fill " + x + " 56 " + z + " " + (x + 31) + " 58 " + (z + 31) + " minecraft:dirt", "fill " + x + " 59 " + z + " " + (x + 31) + " 59 " + (z + 31) + " minecraft:grass_block",
						"fill " + x + " 60 " + z + " " + (x + 31) + " 74 " + (z + 31) + " minecraft:air");
		cmds(455, "setblock 0 60 0 lemopemodv2:hotel_de_ville");
		cmds(460, "tp @a 4 60 14 180 10", "execute as @a run guilde cite 0 60 0");
		a(485, () -> VillageReseau.ouvrir(HOTEL));
		cite(500, (w, c) -> c.niveau = 4);
		poser(520, Batiment.HOTEL_DE_VILLE, 0, 0, 2);
		vue(525, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		poser(530, Batiment.MAISON_A, -20, 4, 1);
		poser(533, Batiment.MAISON_B, -20, 18, 1);
		poser(536, Batiment.MAISON_B, -20, -12, 1);
		poser(542, Batiment.INFIRMERIE, 8, 26, 0);
		poser(548, Batiment.ENTREPOT, 27, 2, 3);
		poser(554, Batiment.GARDE, 24, -20, 0);
		poser(560, Batiment.GARDE, 28, 28, 0);
		cmds(615, "execute as @a run guilde batir");
		cite(625, (w, c) -> {
			c.stock[0] = c.stock[1] = 6000;
			for (Chantier ch : c.chantiers)
				if (ch.bat == Batiment.GARDE) {
					CompoundNBT n = new CompoundNBT();
					n.putInt("id", ch.id);
					VillageReseau.demander(VillageReseau.AMELIORER, n);
				}
		});
		cmds(640, "execute as @a run guilde batir");
		cite(645, (w, c) -> c.registre.eco.tresor = 500);
		for (int i = 0; i < 8; i++)
			cite(650 + i * 21, (w, c) -> c.prochain = 0);
		cite(830, (w, c) -> {
			int i = 0;
			for (Chantier ch : c.chantiers)
				for (int k = 0; ch.bat == Batiment.GARDE && k < 2 && i < c.habitants.size(); k++)
					c.habitants.get(i++).voulu = ch.id;
			if (i < c.habitants.size())
				c.habitants.get(i).voulu = trouver(c, Batiment.INFIRMERIE).id;
			EssaiVisuel.log(c.habitants.size() + " habitants, tours au niveau " + trouver(c, Batiment.GARDE).niveau);
		});
		coffre(835, Batiment.ENTREPOT, new ItemStack(Items.BREAD, 64), new ItemStack(Items.IRON_INGOT, 32), new ItemStack(Items.GOLDEN_APPLE, 3), new ItemStack(Items.HONEY_BOTTLE, 4), new ItemStack(Items.DIAMOND_SWORD),
				new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.IRON_LEGGINGS));
		a(840, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(845, "give @a lemopemodv2:armure_oricron_chestplate", "give @a lemopemodv2:samourai_tortue_helmet", "give @a minecraft:bow", "give @a minecraft:diamond_helmet", "give @a minecraft:leather_helmet");
		cmds(1000, "gamemode spectator @a", "tp @a 8 66 8 0 15");
		photo(1040, "g10_infirmerie");
		etat(1045, "en place");
		a(1046, RoyaumeScreen::demander);
		menu(1062, m -> m.voir(RoyaumeScreen.Page.DEFENSE));
		photo(1066, "g08_defense");
		menu(1068, m -> EssaiVisuel.log(m.appuyer("Équiper") ? "clic Equiper" : "ERREUR : pas de bouton dans " + m.noms()));
		photo(1078, "g11_fenetre");
		a(1080, () -> ecran(s -> s.essai(1)));
		photo(1084, "g12_casque");
		a(1086, () -> ecran(s -> s.closeScreen()));
		cite(1087, (w, c) -> {
			String nom = c.habitants.get(0).nom;
			Minecraft.getInstance().execute(() -> menu(1105, m -> m.appuyer(nom)));
		});
		menu(1100, m -> m.voir(RoyaumeScreen.Page.HABITANTS));
		photo(1110, "g09_fiche");
		a(1112, () -> Minecraft.getInstance().displayGuiScreen(null));
		suivreGarde(1115, 0);
		photo(1121, "g13_garde");
		// premiere attaque : gardes debutants, sans rien de donne
		attaque(1130, "raid A, gardes debutants");
		// les memes, mieux equipes et aguerris
		cmds(4600, "time set 5000", "kill @e[type=!minecraft:player,type=!lemopemodv2:habitant]");
		cite(4605, (w, c) -> {
			for (Habitant h : c.habitants)
				if (h.soins > 0) {
					net.minecraft.entity.Entity e = w.getEntityByUuid(h.corps);
					if (e != null)
						EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f facing %.1f %.1f %.1f", 8.5, 61.2, 26.5, e.getPosX(), e.getPosY(), e.getPosZ()));
				}
		});
		photo(4620, "g30_lit");
		cmds(4625, "tp @a 8 62 24 0 20");
		photo(4645, "g31_infirmerie");
		etat(4650, "apres le raid A");
		cite(4655, (w, c) -> {
			for (Habitant h : c.habitants)
				if (h.soins > 30)
					h.soins = 30;
		});
		etat(5360, "remis sur pied");
		cite(5365, (w, c) -> {
			Item[] fer = {Items.IRON_SWORD, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS};
			for (Habitant h : c.habitants)
				if (h.garde != null) {
					h.garde.niveau = Math.max(8, h.garde.niveau);
					for (int i = 0; i < fer.length; i++)
						h.garde.tenue[i] = new ItemStack(fer[i]);
					net.minecraft.entity.Entity e = w.getEntityByUuid(h.corps);
					if (e instanceof net.minecraft.entity.LivingEntity)
						((net.minecraft.entity.LivingEntity) e).heal(100);
				}
		});
		attaque(5380, "raid B, niveau 8 en fer");
	}

	private static void attaque(int t, String nom) {
		cite(t, (w, c) -> {
			c.registre.raids.gagnes = 10;
			c.registre.raids.pourCeSoir(w);
			for (Habitant h : c.habitants) {
				net.minecraft.entity.Entity e = w.getEntityByUuid(h.corps);
				if (e instanceof net.minecraft.entity.LivingEntity)
					((net.minecraft.entity.LivingEntity) e).heal(100);
			}
		});
		cmds(t + 5, "time set 11200");
		etat(t + 80, nom);
		cmds(t + 90, "time set 12700");
		for (int i = 0; i < 16; i++) {
			suivre(t + 190 + i * 200);
			if (i % 3 == 0)
				photo(t + 200 + i * 200, "g" + (t < 2000 ? 2 : 4) + i + "_raid");
			etat(t + 202 + i * 200, "raid");
		}
	}

	private static void menu(int t, Consumer<RoyaumeScreen> f) {
		a(t, () -> {
			if (Minecraft.getInstance().currentScreen instanceof RoyaumeScreen)
				f.accept((RoyaumeScreen) Minecraft.getInstance().currentScreen);
			else
				EssaiVisuel.log("ERREUR : pas de menu du royaume, mais " + Minecraft.getInstance().currentScreen);
		});
	}

	private static void ecran(Consumer<GardesScreen> f) {
		if (Minecraft.getInstance().currentScreen instanceof GardesScreen)
			f.accept((GardesScreen) Minecraft.getInstance().currentScreen);
		else
			EssaiVisuel.log("ERREUR : pas de fenetre des gardes");
	}

	private static void suivreGarde(int t, int n) {
		cite(t, (w, c) -> {
			net.minecraft.entity.Entity e = w.getEntityByUuid(c.habitants.get(n).corps);
			if (e != null)
				EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), String.format(java.util.Locale.ROOT, "tp @a %.1f %.1f %.1f facing %.1f %.1f %.1f", e.getPosX() + 2.5, e.getPosY() + 1.2, e.getPosZ() + 3, e.getPosX(), e.getPosY() + 0.6, e.getPosZ()));
		});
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
		Runnable r = PLAN.get(tic);
		if (r != null)
			r.run();
		if (tic == 8900) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
