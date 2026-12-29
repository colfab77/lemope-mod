package net.mcreator.lemopemod.deco.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.Direction;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;
import net.minecraft.block.WallBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.deco.BlocsPeuples;

import java.util.function.Consumer;
import java.util.TreeMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * Essai des blocs des biomes (-Dlemope.essai.sorts=blocs, sur GitHub) : tous les blocs en exposition, puis une visite de chaque desert et de chaque
 * biome de neige, avec le compte des blocs de Minecraft qui restent en surface (lignes « BLOCS »).
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiBlocs {
	private static final String[] BIOMES = {"les_terres_de_secheresse", "les_dunes_sans_fin", "le_desertde_braises_blanches", "froidhiver", "givrelame", "montblizard",
			"valleedu_blizzard", "lacde_cristalfige", "leslacsdecraterevolcanique"};
	/** Premier bloc de chaque panneau, dans l'ordre de ListeBlocsBiomes. */
	private static final String[] PANNEAUX = {"sable_rouille", "sable_dunes", "neige_scintillante", "basalte_braise"};
	private static final List<Integer> QUAND = new ArrayList<>();
	private static final List<Consumer<Minecraft>> QUOI = new ArrayList<>();
	private static int tic = -1, fin = 20;
	private static BlockPos ici = BlockPos.ZERO;

	private EssaiBlocs() {
	}

	private static void s(int attendre, Consumer<Minecraft> fait) {
		QUAND.add(fin);
		QUOI.add(fait);
		fin += attendre;
	}

	private static void serveur(int attendre, Consumer<ServerPlayerEntity> fait) {
		s(attendre, mc -> {
			IntegratedServer s = mc.getIntegratedServer();
			s.execute(() -> fait.accept(s.getPlayerList().getPlayers().get(0)));
		});
	}

	private static void photo(String nom) {
		s(4, mc -> {
			mc.gameSettings.hideGUI = true;
			mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
			mc.getToastGui().clear();
			EssaiVisuel.capture(mc, nom + "_a");
		});
	}

	private static void preparer() {
		serveur(60, p -> {
			for (String c : new String[]{"gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule doMobSpawning false", "gamerule sendCommandFeedback false",
					"gamerule announceAdvancements false", "time set 5000", "weather clear", "gamemode spectator @a"})
				p.server.getCommandManager().handleCommand(p.server.getCommandSource(), c);
		});
		// l'exposition : chaque bloc en carre de 2 x 2 au mur, ses variantes devant
		List<String> ids = new ArrayList<>(BlocsPeuples.BLOCS.keySet());
		for (int n = 0; n < PANNEAUX.length; n++) {
			int de = ids.indexOf(PANNEAUX[n]), a = n + 1 < PANNEAUX.length ? ids.indexOf(PANNEAUX[n + 1]) : ids.size();
			final List<String> panneau = ids.subList(de, a);
			serveur(100, p -> exposer(p, panneau));
			photo("a" + n + "_panneau");
		}
		for (int n = 0; n < BIOMES.length; n++) {
			final String id = BIOMES[n];
			serveur(500, p -> visiter(p, id));
			for (int k = 0; k < 3; k++) {
				final int cap = k * 120;
				serveur(50, p -> p.connection.setPlayerLocation(p.getPosX(), p.getPosY(), p.getPosZ(), cap, 22));
				photo("b" + n + "_" + id + "_" + k);
			}
			serveur(20, p -> compter(p, id));
			// il neige : la neige de Minecraft ne doit rien recouvrir
			if ("froidhiver".equals(id)) {
				serveur(400, p -> {
					p.server.getCommandManager().handleCommand(p.server.getCommandSource(), "weather rain");
				});
				serveur(20, p -> {
					p.server.getCommandManager().handleCommand(p.server.getCommandSource(), "weather clear");
					compter(p, id + " apres la neige");
				});
			}
		}
		s(20, mc -> {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		});
	}

	private static void exposer(ServerPlayerEntity p, List<String> ids) {
		ServerWorld w = p.server.getWorld(net.minecraft.world.World.OVERWORLD);
		for (BlockPos q : BlockPos.getAllInBoxMutable(-26, 100, -2, 26, 122, 16))
			w.setBlockState(q, q.getY() == 100 ? Blocks.SMOOTH_STONE.getDefaultState() : Blocks.AIR.getDefaultState(), 2);
		int i = 0;
		BlockPos o = null;
		for (String id : ids) {
			Block b = BlocsPeuples.BLOCS.get(id);
			BlockState e = b.getDefaultState();
			boolean variante = b instanceof StairsBlock || b instanceof SlabBlock || b instanceof WallBlock || b instanceof FenceBlock || b instanceof FenceGateBlock
					|| b instanceof PaneBlock;
			if (!variante) {
				o = new BlockPos(-20 + (i % 9) * 5, 103 + (i / 9) * 5, 12);
				i++;
				for (int x = 0; x < 2; x++)
					for (int y = 0; y < 2; y++)
						if (b instanceof BlocsPeuples.Plante) {
							w.setBlockState(o.add(x, -1, 0), Blocks.DIRT.getDefaultState(), 2);
							w.setBlockState(o.add(x, 0, 0), e, 2);
						} else {
							// le sable tombe : un bloc invisible le porte
							w.setBlockState(o.add(x, -1, 0), Blocks.BARRIER.getDefaultState(), 2);
							w.setBlockState(o.add(x, y, 0), e, 2);
						}
			} else if (o != null) {
				int x = b instanceof StairsBlock ? 2 : b instanceof SlabBlock ? 0 : b instanceof WallBlock ? 1 : b instanceof FenceBlock ? 1 : 3;
				if (b instanceof StairsBlock)
					e = e.with(StairsBlock.FACING, Direction.WEST);
				w.setBlockState(b instanceof SlabBlock || b instanceof WallBlock || b instanceof FenceBlock ? o.add(x, 2, 0) : o.add(x, 0, 0), e, 2);
			}
		}
		p.teleport(w, 0.5, 109, -5, 0, 2);
	}

	private static String biome(ServerWorld w, int x, int z) {
		ResourceLocation r = w.func_241828_r().getRegistry(Registry.BIOME_KEY).getKey(w.getChunkProvider().getChunkGenerator().getBiomeProvider().getNoiseBiome(x >> 2, 16, z >> 2));
		return r == null ? "" : r.getPath();
	}

	/** Le coeur du biome le plus proche : le meme biome a 80 blocs a la ronde. */
	private static void visiter(ServerPlayerEntity p, String id) {
		ServerWorld w = p.server.getWorld(RegistryKey.getOrCreateKey(Registry.WORLD_KEY, new ResourceLocation("lemopemodv2", "arcanum_mortem")));
		for (int r = 0; r < 160; r++)
			for (int i = -r; i <= r; i++)
				for (int j = -r; j <= r; j++) {
					if (Math.max(Math.abs(i), Math.abs(j)) != r)
						continue;
					int x = i * 48, z = j * 48;
					if (!id.equals(biome(w, x, z)) || !id.equals(biome(w, x + 80, z)) || !id.equals(biome(w, x - 80, z)) || !id.equals(biome(w, x, z + 80))
							|| !id.equals(biome(w, x, z - 80)))
						continue;
					w.getChunk(x >> 4, z >> 4);
					ici = new BlockPos(x, w.getHeight(Heightmap.Type.WORLD_SURFACE, x, z), z);
					EssaiVisuel.log("BLOCS visite de " + id + " en " + ici);
					p.teleport(w, x + 0.5, ici.getY() + 13, z + 0.5, 0, 22);
					return;
				}
		EssaiVisuel.log("BLOCS " + id + " ECHEC introuvable");
	}

	/** De 6 blocs sous la surface jusqu'en haut, sur 80 x 80 blocs : quels blocs, et combien sont de Minecraft ? */
	private static void compter(ServerPlayerEntity p, String id) {
		Map<String, Integer> n = new TreeMap<>();
		int total = 0, vanilla = 0;
		for (int x = -40; x < 40; x++)
			for (int z = -40; z < 40; z++) {
				int haut = p.world.getHeight(Heightmap.Type.WORLD_SURFACE, ici.getX() + x, ici.getZ() + z);
				for (int y = haut - 6; y < haut; y++) {
					BlockState s = p.world.getBlockState(new BlockPos(ici.getX() + x, y, ici.getZ() + z));
					if (s.isAir())
						continue;
					total++;
					ResourceLocation r = s.getBlock().getRegistryName();
					if ("minecraft".equals(r.getNamespace()))
						vanilla++;
					n.merge("minecraft".equals(r.getNamespace()) ? r.toString() : r.getPath(), 1, Integer::sum);
				}
			}
		StringBuilder sb = new StringBuilder();
		n.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(22).forEach(e -> sb.append(' ').append(e.getKey()).append('=').append(e.getValue()));
		EssaiVisuel.log("BLOCS " + id + " : " + total + " blocs, de Minecraft " + (total == 0 ? 0 : vanilla * 1000 / total) / 10F + " % ;" + sb);
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (tic < 0)
			preparer();
		tic++;
		for (int i = 0; i < QUAND.size(); i++)
			if (QUAND.get(i) == tic)
				QUOI.get(i).accept(mc);
	}
}
