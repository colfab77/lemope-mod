package net.mcreator.lemopemod.compagnon.client;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.IInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.compagnon.Mission;
import net.mcreator.lemopemod.compagnon.CompagnonModule;
import net.mcreator.lemopemod.compagnon.Compagnon;

import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

/**
 * Essai des missions (sorts=missions). Huit compagnons travaillent en meme temps, chacun sur son terrain : roche, grotte, lave, eau, construction,
 * gravier, foret et champ. Le joueur part a 1 500 blocs : tout doit se finir sans lui. Chaque point s'ecrit « MISSIONS ... OK » ou « ECHEC ».
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiMissions {
	private EssaiMissions() {
	}

	private static final String[] NOMS = {"roche", "grotte", "lave", "eau", "construction", "gravier", "foret", "champ"};
	private static final int X0 = 1600, Z0 = 1600, SOL = 22;
	private static final Compagnon[] ELLES = new Compagnon[NOMS.length];
	private static final int[] AVANT = new int[NOMS.length];
	private static final int[] IMMOBILE = new int[NOMS.length], PIRE = new int[NOMS.length], PART = new int[NOMS.length];
	private static final BlockPos[] PLACE = new BlockPos[NOMS.length];
	private static final List<Object[]> ACTIONS = new ArrayList<>();
	private static int tic = -1, fin = 60, suite = -1;

	private static void a(int attendre, Runnable fait) {
		ACTIONS.add(new Object[]{fin, fait});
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
			s.execute(() -> {
				try {
					fait.accept(s.getPlayerList().getPlayers().get(0));
				} catch (RuntimeException e) {
					verdict("exception", false, e + " " + e.getStackTrace()[0]);
				}
			});
		});
	}

	private static void photo(String nom) {
		a(5, () -> {
			Minecraft.getInstance().getToastGui().clear();
			EssaiVisuel.capture(Minecraft.getInstance(), nom + "_a");
		});
	}

	private static void verdict(String quoi, boolean ok, Object detail) {
		EssaiVisuel.log("MISSIONS " + quoi + (ok ? " OK " : " ECHEC ") + detail);
	}

	/** Le coin du terrain n° i : un troncon sur trois. */
	private static BlockPos coin(int i) {
		return new BlockPos(X0 + i % 4 * 64, 0, Z0 + i / 4 * 64);
	}

	private static int compter(ServerWorld w, int i, Block b) {
		int n = 0;
		for (BlockPos p : BlockPos.getAllInBoxMutable(coin(i).add(-8, 1, -8), coin(i).add(23, SOL + 12, 23)))
			if (w.getBlockState(p).getBlock() == b)
				n++;
		return n;
	}

	private static int dansSac(Compagnon c, Item i) {
		int n = 0;
		for (int k = 0; k < c.sac.getSizeInventory(); k++)
			if (c.sac.getStackInSlot(k).getItem() == i)
				n += c.sac.getStackInSlot(k).getCount();
		return n;
	}

	private static void terrain(ServerPlayerEntity p, int i) {
		ServerWorld w = (ServerWorld) p.world;
		BlockPos o = coin(i);
		java.util.Random r = new java.util.Random(7 + i);
		for (BlockPos q : BlockPos.getAllInBoxMutable(o.add(-8, 1, -8), o.add(23, SOL + 12, 23))) {
			int y = q.getY();
			Block b = y < SOL - 2 ? Blocks.STONE : y < SOL ? Blocks.DIRT : y == SOL ? Blocks.GRASS_BLOCK : Blocks.AIR;
			if (i < 6 && b == Blocks.STONE && y > 4 && r.nextInt(70) == 0)
				b = r.nextInt(3) == 0 ? Blocks.DIAMOND_ORE : Blocks.IRON_ORE;
			if (i == 1 && y >= 7 && y <= 14 && q.distanceSq(o.add(8, 10, 8)) < 6 * 6)
				b = Blocks.AIR;
			if (i == 2 && y >= 5 && y <= 9 && q.getX() - o.getX() > 5 && q.getX() - o.getX() < 11)
				b = Blocks.LAVA;
			if (i == 3 && y >= 8 && y <= 12 && q.getZ() - o.getZ() > 6 && q.getZ() - o.getZ() < 11)
				b = Blocks.WATER;
			if (i == 5 && b == Blocks.STONE && (q.getX() + q.getZ()) % 7 < 3)
				b = Blocks.GRAVEL;
			w.setBlockState(q, b.getDefaultState(), 2);
		}
		if (i == 4) {
			for (BlockPos q : BlockPos.getAllInBoxMutable(o.add(5, 7, 5), o.add(9, 11, 9)))
				w.setBlockState(q, (q.getX() - o.getX() == 5 || q.getX() - o.getX() == 9 || q.getY() == 7 || q.getY() == 11 ? Blocks.OAK_PLANKS : Blocks.AIR).getDefaultState(), 2);
			w.setBlockState(o.add(7, 8, 7), Blocks.CHEST.getDefaultState(), 2);
		}
		if (i == 6)
			for (int k = 0; k < 6; k++) {
				BlockPos t = o.add(2 + k % 3 * 6, SOL + 1, 3 + k / 3 * 7);
				for (BlockPos q : BlockPos.getAllInBoxMutable(t.add(-2, 3, -2), t.add(2, 5, 2)))
					w.setBlockState(q, Blocks.OAK_LEAVES.getDefaultState().with(net.minecraft.block.LeavesBlock.DISTANCE, 2), 2);
				for (int y = 0; y < 5; y++)
					w.setBlockState(t.up(y), Blocks.OAK_LOG.getDefaultState(), 2);
			}
		if (i == 7)
			for (BlockPos q : BlockPos.getAllInBoxMutable(o.add(4, SOL, 4), o.add(12, SOL, 12))) {
				boolean eau = q.getX() == o.getX() + 8 && q.getZ() == o.getZ() + 8;
				w.setBlockState(q, eau ? Blocks.WATER.getDefaultState() : Blocks.FARMLAND.getDefaultState().with(net.minecraft.block.FarmlandBlock.MOISTURE, 7), 2);
				if (!eau)
					w.setBlockState(q.up(), ((net.minecraft.block.CropsBlock) Blocks.WHEAT).withAge(7), 2);
			}
	}

	private static void embaucher(ServerPlayerEntity p, int i) {
		ServerWorld w = (ServerWorld) p.world;
		BlockPos d = coin(i).add(8, SOL + 1, 8);
		Compagnon c = (Compagnon) ForgeRegistries.ENTITIES.getValue(new ResourceLocation("lemopemodv2", "aetheria")).create(w);
		c.setPosition(d.getX() + 1.5, d.getY(), d.getZ() + 0.5);
		c.setTamedBy(p);
		w.addEntity(c);
		ELLES[i] = c;
		c.sac.setInventorySlotContents(0, new ItemStack(Items.DIAMOND_PICKAXE));
		c.sac.setInventorySlotContents(1, new ItemStack(Items.IRON_AXE));
		c.sac.setInventorySlotContents(2, new ItemStack(Items.TORCH, 64));
		if (i == 0)
			c.sac.setInventorySlotContents(0, new ItemStack(Items.IRON_PICKAXE, 1));
		p.setPositionAndUpdate(d.getX() + 0.5, d.getY(), d.getZ() + 0.5);
		if (i == 1) {
			// un coffre a cote : le sac doit y partir a la fin
			w.setBlockState(d.add(6, 0, 6), Blocks.CHEST.getDefaultState());
			c.commander(p, Compagnon.TACHE, Compagnon.TACHE_COFFRE, d.add(6, 0, 6));
		}
		AVANT[i] = compter(w, i, Blocks.IRON_ORE) + compter(w, i, Blocks.DIAMOND_ORE);
		c.commander(p, Mission.ORDRE + (i == 6 ? 100 : i == 7 ? 200 : 10), 0, null);
		verdict("depart " + NOMS[i], c.mission() != null, AVANT[i] + " minerais");
	}

	/** Essai court (sorts=missions2) : deux mines seulement, le joueur dans le Nether, des zombies, et une pioche qui casse. */
	private static final boolean COURT = "missions2".equals(System.getProperty("lemope.essai.sorts", ""));

	private static void court() {
		for (int i = 0; i < 2; i++) {
			final int n = i;
			cmds(60, "tp @a " + (coin(i).getX() + 8) + " 60 " + (coin(i).getZ() + 8));
			serveur(20, p -> terrain(p, n));
			serveur(10, p -> embaucher(p, n));
		}
		a(20, () -> CompagnonModule.demander(-1));
		a(5, () -> cliquer("Missions"));
		a(5, () -> cliquer("Pause"));
		photo("06_pause");
		a(25, () -> Minecraft.getInstance().displayGuiScreen(null));
		// les contours : dans la grotte, avec elle
		cmds(5, "effect give @a minecraft:night_vision 1000 0 true", "gamemode spectator @a", "tp @a " + (coin(1).getX() + 8) + " 9 " + (coin(1).getZ() + 8) + " 30 0");
		serveur(100, p -> {
			ELLES[1].setPositionAndUpdate(coin(1).getX() + 9.5, 7, coin(1).getZ() + 8.5);
			// quelques filons de plus sur les parois, juste pour l'image
			BlockPos m = coin(1).add(8, 9, 8);
			for (BlockPos q : BlockPos.getAllInBoxMutable(m.add(-6, -2, -6), m.add(6, 3, 6)))
				if (p.world.getBlockState(q).getBlock() == Blocks.STONE && Math.floorMod(q.getX() / 2 * 3 + q.getZ() / 2 * 5 + q.getY() / 2 * 7, 11) < 2) {
					AVANT[1]++;
					p.world.setBlockState(q, (q.getY() > 9 ? Blocks.DIAMOND_ORE : Blocks.IRON_ORE).getDefaultState(), 2);
				}
		});
		a(1, () -> verdict("filons montres", MissionClient.filons() > 0, MissionClient.filons()));
		photo("07_contours");
		serveur(5, p -> ELLES[1].commander(p, Compagnon.MISSION_REPRENDRE, 0, null));
		cmds(200, "difficulty normal", "execute in minecraft:the_nether run tp @a 0 90 0");
		serveur(300, p -> {
			verdict("le joueur est dans le Nether", p.world != ELLES[0].world, "");
			for (int i = 0; i < 2; i++)
				for (int k = 0; k < 2; k++) {
					net.minecraft.entity.monster.ZombieEntity z = new net.minecraft.entity.monster.ZombieEntity(net.minecraft.entity.EntityType.ZOMBIE, ELLES[i].world);
					z.setPosition(ELLES[i].getPosX(), ELLES[i].getPosY(), ELLES[i].getPosZ());
					z.enablePersistence();
					z.setAttackTarget(ELLES[i]);
					ELLES[i].world.addEntity(z);
					ZOMBIES.add(z);
				}
		});
		serveur(5, p -> {
			int vivants = 0;
			for (net.minecraft.entity.LivingEntity z : ZOMBIES)
				if (z.isAlive())
					vivants++;
			verdict("elle se defend", vivants == 0, vivants + " zombies restants, vie " + ELLES[0].getHealth() + " " + ELLES[1].getHealth());
		});
	}

	private static final List<net.minecraft.entity.LivingEntity> ZOMBIES = new ArrayList<>();

	/** La pioche a casse : on lui en donne une autre et elle reprend. */
	private static void nouvellePioche(ServerPlayerEntity p) {
		Compagnon c = ELLES[0];
		if (c.mission() == null || !c.fiche().getCompound("mission").getString("motif").contains("pioche"))
			return;
		verdict("pioche cassee : en pause", true, c.fiche().getCompound("mission").getInt("part"));
		c.sac.setInventorySlotContents(0, new ItemStack(Items.DIAMOND_PICKAXE));
		c.commander(p, Compagnon.MISSION_REPRENDRE, 0, null);
		verdict("nouvelle pioche : elle reprend, toi dans " + p.world.getDimensionKey().getLocation(), !c.fiche().getCompound("mission").getBoolean("pause"), "");
	}

	private static void preparer() {
		cmds(20, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
				"gamerule doWeatherCycle false", "gamerule randomTickSpeed 0", "difficulty peaceful", "time set 6000", "weather clear", "gamemode creative @a");
		if (COURT) {
			court();
			return;
		}
		for (int i = 0; i < NOMS.length; i++) {
			final int n = i;
			cmds(60, "tp @a " + (coin(i).getX() + 8) + " 60 " + (coin(i).getZ() + 8));
			serveur(20, p -> terrain(p, n));
			serveur(10, p -> embaucher(p, n));
		}
		a(20, () -> CompagnonModule.demander(-1));
		a(5, () -> cliquer("Missions"));
		photo("01_suivi");
		a(5, () -> cliquer("Abandonner"));
		a(25, () -> cliquer("Miner"));
		photo("02_preparer");
		a(5, () -> cliquer(""));
		photo("03_reglages");
		a(5, () -> Minecraft.getInstance().displayGuiScreen(null));
		// celle du champ vient d'etre arretee par l'essai du menu : elle repart
		serveur(5, p -> ELLES[7].commander(p, Mission.ORDRE + 200, 0, null));
		// le joueur regarde la mine de roche quelques instants, puis s'en va tres loin
		cmds(10, "tp @a " + (coin(0).getX() + 11) + " " + (SOL + 2) + " " + (coin(0).getZ() + 11) + " 135 50", "replaceitem entity @a weapon.mainhand lemopemodv2:ligavox");
		photo("04_chantier");
		cmds(200, "tp @a 0 100 0");
		serveur(5, p -> verdict("le joueur est loin, les zones tournent", p.world.isBlockLoaded(coin(0).add(8, 10, 8)), ""));
		// une relance du jeu : la meme, relue depuis sa sauvegarde
		serveur(5, p -> {
			CompoundNBT t = ELLES[0].writeWithoutTypeId(new CompoundNBT());
			Compagnon copie = (Compagnon) ELLES[0].getType().create(p.world);
			copie.read(t);
			verdict("sauvegarde", copie.mission() != null && copie.fiche().getCompound("mission").getInt("part") == ELLES[0].fiche().getCompound("mission").getInt("part")
					&& copie.reserve.total() == ELLES[0].reserve.total(), copie.fiche().getCompound("mission"));
		});
		// pause puis reprise, de loin
		serveur(60, p -> ELLES[5].commander(p, Compagnon.MISSION_PAUSE, 0, null));
		serveur(5, p -> {
			verdict("en pause de loin", ELLES[5].fiche().getCompound("mission").getBoolean("pause"), "");
			ELLES[5].commander(p, Compagnon.MISSION_REPRENDRE, 0, null);
		});
	}

	private static void cliquer(String mot) {
		if (!(Minecraft.getInstance().currentScreen instanceof CompagnonMenu)) {
			verdict("menu", false, "ferme");
			return;
		}
		((CompagnonMenu) Minecraft.getInstance().currentScreen).essai(mot);
	}

	/** Toutes les 20 images : avance-t-elle ? */
	private static void surveiller() {
		boolean fini = true;
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < ELLES.length; i++) {
			Compagnon c = ELLES[i];
			if (c == null)
				continue;
			boolean active = c.mission() != null && !c.fiche().getCompound("mission").getBoolean("pause");
			fini &= !active;
			int part = c.mission() == null ? 1000 : c.fiche().getCompound("mission").getInt("part");
			sb.append(NOMS[i]).append(' ').append(part / 10).append(active ? "" : "*").append("  ");
			if (active && c.getPosition().equals(PLACE[i]) && part == PART[i])
				PIRE[i] = Math.max(PIRE[i], ++IMMOBILE[i]);
			else
				IMMOBILE[i] = 0;
			PLACE[i] = c.getPosition();
			PART[i] = part;
		}
		if (tic % 600 < 20)
			EssaiVisuel.log("MISSIONS suivi " + sb);
		if (fini && ELLES[0].mission() != null && tic < fin + 16000) {
			fini = false;
			Minecraft.getInstance().getIntegratedServer().execute(() -> nouvellePioche(Minecraft.getInstance().getIntegratedServer().getPlayerList().getPlayers().get(0)));
		}
		if (fini || tic > fin + 16000)
			suite = tic;
	}

	private static void bilan(ServerPlayerEntity p) {
		ServerWorld w = (ServerWorld) ELLES[0].world;
		for (int i = 0; i < ELLES.length; i++) {
			Compagnon c = ELLES[i];
			if (c == null)
				continue;
			if (i < 2)
				verdict("torches " + NOMS[i], compter(w, i, Blocks.TORCH) > 10, compter(w, i, Blocks.TORCH));
			boolean fini = c.mission() == null;
			String etat = (fini ? "finie" : c.fiche().getCompound("mission").toString()) + ", pire arret " + PIRE[i] + " s, pierre " + c.reserve.total();
			if (i < 6) {
				int fer = dansSac(c, Items.IRON_ORE), diamant = dansSac(c, Items.DIAMOND);
				if (i == 1) {
					IInventory k = (IInventory) w.getTileEntity(coin(1).add(14, SOL + 1, 14));
					verdict("sac parti au coffre", fer + diamant == 0 && k.count(Items.IRON_ORE) > 0, k.count(Items.IRON_ORE) + " fers au coffre");
					fer += k.count(Items.IRON_ORE);
					diamant += k.count(Items.DIAMOND);
				}
				int reste = 0, dans = 0;
				for (BlockPos q : BlockPos.getAllInBoxMutable(coin(i).add(1, 5, 1), coin(i).add(14, 11, 14)))
					if (w.getBlockState(q).getBlock() == Blocks.IRON_ORE || w.getBlockState(q).getBlock() == Blocks.DIAMOND_ORE)
						reste++;
				dans = AVANT[i] - compter(w, i, Blocks.IRON_ORE) - compter(w, i, Blocks.DIAMOND_ORE);
				verdict(NOMS[i], fini && PIRE[i] <= 15 && (i == 4 || reste * 10 <= dans + reste), etat + " ; pris " + dans + ", laisses dans la zone " + reste);
				verdict(NOMS[i] + " : rien de perdu", fer + diamant == dans, fer + " fers, " + diamant + " diamants pour " + dans + " minerais casses");
			}
			if (i == 4)
				verdict("construction intacte", compter(w, 4, Blocks.OAK_PLANKS) == 80 && compter(w, 4, Blocks.CHEST) == 1, compter(w, 4, Blocks.OAK_PLANKS) + " planches");
			if (i == 6)
				verdict("foret", fini && compter(w, 6, Blocks.OAK_LOG) == 0 && dansSac(c, Items.OAK_LOG) == 30, etat + " ; " + dansSac(c, Items.OAK_LOG) + " buches, "
						+ compter(w, 6, Blocks.OAK_SAPLING) + " pousses replantees");
			if (i == 7)
				verdict("champ", fini && dansSac(c, Items.WHEAT) == 80, etat + " ; " + dansSac(c, Items.WHEAT) + " bles");
			verdict(NOMS[i] + (COURT ? " : elle attend" : " : elle est revenue"), !fini || COURT && c.getPosY() > SOL || c.getDistanceSq(p) < 24 * 24, c.getPosition());
		}
		verdict("zones rendormies", !net.minecraftforge.common.world.ForgeChunkManager.hasForcedChunks(w), "");
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			preparer();
		for (Object[] x : ACTIONS)
			if ((int) x[0] == tic)
				((Runnable) x[1]).run();
		if (tic > fin && tic % 20 == 0 && suite < 0)
			surveiller();
		if (suite > 0 && tic == suite + 100)
			mc.getIntegratedServer().execute(() -> {
				try {
					bilan(mc.getIntegratedServer().getPlayerList().getPlayers().get(0));
				} catch (RuntimeException x) {
					verdict("exception", false, x + " " + x.getStackTrace()[0]);
				}
			});
		if (suite > 0 && tic == suite + 110) {
			EssaiVisuel.cmd(mc.getIntegratedServer(), "execute in minecraft:overworld run tp @a 0 100 0");
			EssaiVisuel.cmd(mc.getIntegratedServer(), "gamemode spectator @a");
			EssaiVisuel.cmd(mc.getIntegratedServer(), "effect give @a minecraft:night_vision 1000 0 true");
			EssaiVisuel.cmd(mc.getIntegratedServer(), "tp @a " + (coin(0).getX() + 1.5) + " 11 " + (coin(0).getZ() + 3.5) + " -90 10");
		}
		if (suite > 0 && tic == suite + 200)
			EssaiVisuel.capture(mc, "05_galerie_a");
		if (suite > 0 && tic == suite + 220) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
