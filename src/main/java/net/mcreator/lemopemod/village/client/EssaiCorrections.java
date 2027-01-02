package net.mcreator.lemopemod.village.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.client.Minecraft;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.BedBlock;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.village.Pancarte;
import net.mcreator.lemopemod.village.Habitants;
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

/** Essai visuel (sorts=corrections) : le cortege de depart, les lits de la dimension, les pancartes, les reglages ouverts sur place, Veloria et ses quetes. */
@OnlyIn(Dist.CLIENT)
public final class EssaiCorrections {
	private static final BlockPos HOTEL = new BlockPos(0, 60, 0);
	private static final Map<Integer, Runnable> PLAN = new TreeMap<>();
	private static int tic = -1;

	private EssaiCorrections() {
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

	/** Appuie sur le bouton de la fenetre ouverte qui porte ce texte. */
	private static void bouton(int t, String texte) {
		a(t, () -> {
			net.minecraft.client.gui.screen.Screen s = Minecraft.getInstance().currentScreen;
			if (s instanceof RoyaumeScreen && ((RoyaumeScreen) s).appuyer(texte))
				return;
			if (s != null)
				for (net.minecraft.client.gui.IGuiEventListener x : new java.util.ArrayList<>(s.getEventListeners()))
					if (x instanceof net.minecraft.client.gui.widget.button.Button && ((net.minecraft.client.gui.widget.button.Button) x).getMessage().getString().contains(texte)) {
						EssaiVisuel.log("bouton " + texte + ", actif " + ((net.minecraft.client.gui.widget.button.Button) x).active);
						if (((net.minecraft.client.gui.widget.button.Button) x).active)
							((net.minecraft.client.gui.widget.button.Button) x).onPress();
						return;
					}
			EssaiVisuel.log("ERREUR : pas de bouton " + texte + " dans " + (s == null ? "rien" : s.getClass().getSimpleName()));
		});
	}

	private static BlockPos pancarte(ServerWorld w, Chantier ch) {
		for (TileEntity te : new java.util.ArrayList<>(w.loadedTileEntityList))
			if (te instanceof Pancarte.TE && !te.isRemoved() && te.getPos().distanceSq(ch.devant()) < 60 && te.getPos().withinDistance(ch.devant(), 8))
				return te.getPos();
		return null;
	}

	/** Place le joueur devant la pancarte de ce batiment. */
	private static void devant(int t, Batiment b, double recul) {
		cite(t, (w, c) -> {
			Chantier ch = trouver(c, b);
			BlockPos p = ch == null ? null : pancarte(w, ch);
			if (p == null) {
				EssaiVisuel.log("ERREUR : pas de pancarte " + b.id);
				return;
			}
			net.minecraft.util.Direction f = w.getBlockState(p).get(Pancarte.FACING);
			EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), String.format(java.util.Locale.ROOT, "tp @a %.1f %d %.1f facing %.1f %.1f %.1f", p.getX() + 0.5 + f.getXOffset() * recul + 0.8 * f.getZOffset(), p.getY(),
					p.getZ() + 0.5 + f.getZOffset() * recul + 0.8 * f.getXOffset(), p.getX() + 0.5, p.getY() - 0.7, p.getZ() + 0.5));
		});
	}

	/** Un vrai clic droit du joueur sur ce que rend la fonction. */
	private static void clic(int t, java.util.function.BiFunction<ServerWorld, Territoires.Cite, BlockPos> f) {
		cite(t, (w, c) -> {
			BlockPos p = f.apply(w, c);
			Minecraft mc = Minecraft.getInstance();
			mc.execute(() -> {
				if (p == null)
					EssaiVisuel.log("ERREUR : rien a cliquer");
				else
					mc.playerController.func_217292_a(mc.player, mc.world, net.minecraft.util.Hand.MAIN_HAND,
							new net.minecraft.util.math.BlockRayTraceResult(net.minecraft.util.math.vector.Vector3d.copyCentered(p), net.minecraft.util.Direction.UP, p, false));
			});
		});
	}

	private static void fenetre(int t, String attendue) {
		a(t, () -> {
			Object s = Minecraft.getInstance().currentScreen;
			String n = s == null ? "aucune" : s.getClass().getSimpleName();
			EssaiVisuel.log((n.equals(attendue) ? "fenetre " : "ERREUR : attendu " + attendue + ", fenetre ") + n);
		});
	}

	private static void fermer(int t) {
		a(t, () -> Minecraft.getInstance().displayGuiScreen(null));
	}

	private static void etat(int t, String quand) {
		cite(t, (w, c) -> {
			EssaiVisuel.log("== " + quand + ", heure " + w.getDayTime() % 24000 + ", " + c.habitants.size() + " habitants, " + Habitants.lits(w, c).size() + " lits");
			for (Habitant h : c.habitants)
				EssaiVisuel.log("  " + h.nom + " maison " + h.maison + " poste " + h.poste + " " + h.activite.titre + " : " + h.fait + ", en " + h.pos + (w.getEntityByUuid(h.corps) == null ? " SANS CORPS" : ""));
			for (Chantier ch : c.chantiers) {
				BlockPos p = pancarte(w, ch);
				TileEntity te = p == null ? null : w.getTileEntity(p);
				Map<String, Integer> lits = new TreeMap<>();
				for (BlockPos q : BlockPos.getAllInBoxMutable(ch.coin, ch.coin.add(ch.largeur() - 1, 24, ch.profondeur() - 1)))
					if (w.getBlockState(q).getBlock() instanceof BedBlock)
						lits.merge(w.getBlockState(q).getBlock().getRegistryName().toString(), 1, Integer::sum);
				EssaiVisuel.log("  " + ch.id + " " + ch.bat.id + " niveau " + ch.niveau + (ch.fini ? " fini" : " en chantier") + ", pancarte " + p + (te instanceof Pancarte.TE ? " « " + ((Pancarte.TE) te).titre + " » " + ((Pancarte.TE) te).lignes : " AUCUNE") + ", moities de lits " + lits);
			}
		});
	}

	private static void parler(int t, Class<? extends net.minecraft.entity.Entity> genre) {
		cite(t, (w, c) -> {
			net.minecraft.entity.player.ServerPlayerEntity p = w.getServer().getPlayerList().getPlayers().get(0);
			for (net.minecraft.entity.Entity e : w.getEntitiesWithinAABB(genre, p.getBoundingBox().grow(90))) {
				EssaiVisuel.log(genre.getSimpleName() + " en " + e.getPosition());
				p.connection.setPlayerLocation(e.getPosX() + 2, e.getPosY(), e.getPosZ(), 90, 5);
				net.mcreator.lemopemod.quete.QuetesServeur.parler(p, e);
				return;
			}
			EssaiVisuel.log("ERREUR : pas de " + genre.getSimpleName());
		});
	}

	private static void preparer() {
		cmds(5, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule doWeatherCycle false", "time set 5000", "weather clear",
				"gamemode creative @a", "tp @a 4 60 14 180 10");
		for (int x = -48; x < 48; x += 32)
			for (int z = -48; z < 48; z += 32)
				cmds(20 + (x + 48) / 16, "fill " + x + " 56 " + z + " " + (x + 31) + " 58 " + (z + 31) + " minecraft:dirt", "fill " + x + " 59 " + z + " " + (x + 31) + " 59 " + (z + 31) + " minecraft:grass_block",
						"fill " + x + " 60 " + z + " " + (x + 31) + " 74 " + (z + 31) + " minecraft:air");
		cmds(55, "setblock 0 60 0 lemopemodv2:hotel_de_ville");
		cmds(60, "tp @a 4 60 14 180 10", "execute as @a run guilde cite 0 60 0");
		etat(90, "le cortege");
		cmds(92, "execute at @e[type=lemopemodv2:habitant,limit=1] run tp @a ~4 ~1 ~4 135 10");
		photo(125, "c01_cortege");
		cmds(128, "tp @a 4 60 14 180 10");
		a(130, () -> VillageReseau.ouvrir(HOTEL));
		cite(140, (w, c) -> c.niveau = 3);
		poser(160, Batiment.HOTEL_DE_VILLE, 0, 0, 2);
		vue(165, v -> v.bois(Bois.CHENE, Bois.EPICEA));
		poser(170, Batiment.MAISON_A, -20, 4, 1);
		poser(176, Batiment.MAISON_B, -20, 18, 1);
		poser(182, Batiment.FERMIER, -20, -14, 1);
		poser(188, Batiment.GUILDE, 8, 28, 0);
		poser(194, Batiment.FUMOIR, 24, 2, 3);
		poser(200, Batiment.PECHEUR, 24, -18, 2);
		vue(210, v -> v.regarder(0, 0, 60, 200, 50));
		a(215, () -> EssaiVisuel.log("nuages dans la vue : " + Minecraft.getInstance().gameSettings.cloudOption));
		photo(240, "c02_vue");
		cite(245, (w, c) -> EssaiVisuel.log("aide des habitants au chantier : " + trouver(c, Batiment.HOTEL_DE_VILLE).etape));
		cmds(250, "execute as @a run guilde batir");
		fermer(255);
		a(260, () -> EssaiVisuel.log("nuages apres la vue : " + Minecraft.getInstance().gameSettings.cloudOption));
		for (int i = 0; i < 4; i++)
			cite(270 + i * 25, (w, c) -> c.prochain = 0);
		etat(520, "tout est bati");
		int t = 525;
		for (Batiment b : new Batiment[]{Batiment.HOTEL_DE_VILLE, Batiment.MAISON_A, Batiment.FERMIER, Batiment.FUMOIR, Batiment.GUILDE, Batiment.PECHEUR}) {
			devant(t, b, b == Batiment.HOTEL_DE_VILLE ? 6 : 2.6);
			photo(t + 30, "c1" + b.ordinal() + "_pancarte_" + b.id);
			t += 35;
		}
		// la fenetre, par un vrai clic sur la pancarte
		devant(740, Batiment.FERMIER, 2.6);
		clic(760, (w, c) -> pancarte(w, trouver(c, Batiment.FERMIER)));
		fenetre(785, "RoyaumeScreen");
		photo(790, "c20_fermier");
		bouton(795, "x");
		photo(825, "c21_libere");
		bouton(830, "+");
		a(835, () -> ((RoyaumeScreen) Minecraft.getInstance().currentScreen).choisirLigne(0));
		photo(860, "c22_embauche");
		bouton(865, "Améliorer");
		photo(895, "c23_travaux");
		bouton(900, "Déposer");
		etat(930, "le fermier s'agrandit");
		bouton(935, "D'en haut");
		fenetre(965, "VueScreen");
		photo(970, "c24_vue_dessus");
		fermer(975);
		cmds(980, "execute as @a run guilde batir");
		etat(1120, "le fermier est au niveau 2");
		devant(1125, Batiment.FERMIER, 2.6);
		photo(1155, "c25_niveau2");
		// accroupi, mains vides, dans la maison
		cmds(1158, "clear @a");
		cite(1160, (w, c) -> {
			BlockPos p = trouver(c, Batiment.MAISON_A).devant();
			EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "tp @a " + p.getX() + " " + p.getY() + " " + p.getZ());
		});
		a(1165, () -> Minecraft.getInstance().gameSettings.keyBindSneak.setPressed(true));
		clic(1185, (w, c) -> {
			Chantier ch = trouver(c, Batiment.MAISON_A);
			for (BlockPos q : BlockPos.getAllInBoxMutable(ch.coin.up(), ch.coin.add(ch.largeur() - 1, 3, ch.profondeur() - 1)))
				if (w.getBlockState(q).isSolid() && q.withinDistance(ch.devant(), 5))
					return q.toImmutable();
			return null;
		});
		a(1195, () -> Minecraft.getInstance().gameSettings.keyBindSneak.setPressed(false));
		fenetre(1210, "RoyaumeScreen");
		photo(1215, "c30_maison");
		fermer(1220);
		// une pancarte cassee ne revient qu'apres « Reparer » ; un batiment retire n'en a plus
		cite(1225, (w, c) -> w.destroyBlock(pancarte(w, trouver(c, Batiment.FUMOIR)), true));
		etat(1370, "pancarte du fumoir cassee");
		cite(1375, (w, c) -> {
			for (Batiment b : new Batiment[]{Batiment.FUMOIR, Batiment.PECHEUR}) {
				CompoundNBT n = new CompoundNBT();
				n.putInt("id", trouver(c, b).id);
				Minecraft.getInstance().execute(() -> VillageReseau.demander(b == Batiment.FUMOIR ? VillageReseau.REPARER : VillageReseau.RETIRER, n));
			}
		});
		etat(1530, "fumoir repare, pecheur retire");
		// une ancienne cite : ses lits ordinaires deviennent ceux de la dimension
		cite(1535, (w, c) -> {
			Chantier ch = trouver(c, Batiment.MAISON_B);
			for (BlockPos q : BlockPos.getAllInBoxMutable(ch.coin, ch.coin.add(ch.largeur() - 1, 12, ch.profondeur() - 1))) {
				BlockState s = w.getBlockState(q);
				if (s.getBlock() instanceof BedBlock)
					w.setBlockState(q, Blocks.RED_BED.getDefaultState().with(BedBlock.HORIZONTAL_FACING, s.get(BedBlock.HORIZONTAL_FACING)).with(BedBlock.PART, s.get(BedBlock.PART)), 2 | 16);
			}
			CompoundNBT n = ch.ecrireTout();
			n.remove("litsPoses");
			c.chantiers.set(c.chantiers.indexOf(ch), Chantier.lire(n, c.plans));
		});
		etat(1537, "vieux lits");
		etat(1660, "vieux lits remplaces");
		// Veloria, puis la maitresse de la Grande Guilde
		cmds(1662, "tp @a 8 60 14 0 5");
		parler(1700, net.mcreator.lemopemod.guilde.VeloriaEntity.class);
		fenetre(1730, "DialogueScreen");
		photo(1735, "c40_veloria");
		a(1738, () -> suite());
		photo(1760, "c41_veloria_fin");
		bouton(1765, "Autre quête");
		photo(1790, "c42_autre");
		fermer(1795);
		cmds(1800, "kill @e[type=lemopemodv2:veloria]", "tp @a 4 60 16 180 5", "summon lemopemodv2:maitresse_guilde 4 60 18");
		parler(1830, net.mcreator.lemopemod.guilde.MaitresseGuildeEntity.class);
		photo(1860, "c43_maitresse");
		a(1863, () -> suite());
		photo(1885, "c44_maitresse_fin");
		fermer(1890);
		// la nuit : tout le monde au lit
		cmds(1895, "time set 14500");
		etat(2700, "la nuit");
		cmds(2705, "effect give @a minecraft:night_vision 999 0 true", "gamemode spectator @a", "tp @a 0 62 5 180 15");
		photo(2745, "c50_mairie_nuit");
		cite(2750, (w, c) -> {
			for (Habitant h : c.habitants)
				if (w.getEntityByUuid(h.corps) instanceof net.minecraft.entity.LivingEntity && ((net.minecraft.entity.LivingEntity) w.getEntityByUuid(h.corps)).isSleeping()) {
					EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), "tp @a " + (h.pos.getX() + 2) + " " + (h.pos.getY() + 1) + " " + h.pos.getZ() + " 90 30");
					return;
				}
			EssaiVisuel.log("ERREUR : personne ne dort");
		});
		photo(2790, "c51_au_lit");
	}

	/** Passe les pages d'un dialogue. */
	private static void suite() {
		for (int i = 0; i < 8; i++) {
			net.minecraft.client.gui.screen.Screen s = Minecraft.getInstance().currentScreen;
			net.minecraft.client.gui.widget.button.Button b = null;
			if (s instanceof RoyaumeScreen && ((RoyaumeScreen) s).appuyer(texte))
				return;
			if (s != null)
				for (net.minecraft.client.gui.IGuiEventListener x : s.getEventListeners())
					if (x instanceof net.minecraft.client.gui.widget.button.Button && ((net.minecraft.client.gui.widget.button.Button) x).getMessage().getString().startsWith("Suite"))
						b = (net.minecraft.client.gui.widget.button.Button) x;
			if (b == null)
				return;
			b.onPress();
		}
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
		if (tic == 2830) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
