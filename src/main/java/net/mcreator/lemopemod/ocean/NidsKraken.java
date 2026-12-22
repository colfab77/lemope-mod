package net.mcreator.lemopemod.ocean;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.storage.WorldSavedData;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.Difficulty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.SpawnReason;

import net.mcreator.lemopemod.LemopeBossMMO;

import java.util.List;
import java.util.ArrayList;

/**
 * Un seul kraken par fosse, pour toujours : il s'installe la premiere fois qu'un joueur arrive au-dessus de la fosse.
 * Le monde retient chaque nid, donc un kraken vaincu ne revient pas.
 */
@Mod.EventBusSubscriber
public class NidsKraken extends WorldSavedData {
	private static final String NOM = "lemope_nids_kraken";
	private static final int ECART = 700, FOND = 24;
	private final List<BlockPos> nids = new ArrayList<>();

	public NidsKraken() {
		super(NOM);
	}

	@SubscribeEvent
	public static void onJoueur(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.player.world.isRemote || event.player.ticksExisted % 60 != 0 || event.player.isSpectator())
			return;
		if (event.player.world.getDifficulty() != Difficulty.PEACEFUL && Ocean.dansFosse(event.player.world, event.player.getPosition()))
			installer((ServerWorld) event.player.world, event.player.getPosition(), (ServerPlayerEntity) event.player);
	}

	/** Cherche un fond assez large et assez profond autour de ce point, et y pose le kraken. */
	private static void installer(ServerWorld w, BlockPos ici, ServerPlayerEntity joueur) {
		NidsKraken memoire = w.getSavedData().getOrCreate(NidsKraken::new, NOM);
		for (BlockPos n : memoire.nids) {
			double dx = n.getX() - ici.getX(), dz = n.getZ() - ici.getZ();
			if (dx * dx + dz * dz < (double) ECART * ECART)
				return;
		}
		for (int essai = 0; essai < 20; essai++) {
			double a = w.rand.nextDouble() * Math.PI * 2, d = 24 + w.rand.nextInt(28);
			BlockPos fond = fond(w, ici.getX() + (int) (Math.cos(a) * d), ici.getZ() + (int) (Math.sin(a) * d));
			if (fond == null)
				continue;
			KrakenEntity k = Ocean.kraken.create(w);
			if (k == null)
				return;
			k.setLocationAndAngles(fond.getX() + 0.5, fond.getY() + 1, fond.getZ() + 0.5, w.rand.nextFloat() * 360F, 0);
			k.onInitialSpawn(w, w.getDifficultyForLocation(fond), SpawnReason.EVENT, null, null);
			w.addEntity(k);
			memoire.nids.add(fond);
			memoire.markDirty();
			LemopeBossMMO.notif(joueur, "§3La fosse", "§7Quelque chose d'immense remue au fond…");
			return;
		}
	}

	private static BlockPos fond(World w, int x, int z) {
		int haut = 0;
		for (int[] c : new int[][]{{0, 0}, {5, 0}, {-5, 0}, {0, 5}, {0, -5}, {11, 0}, {-11, 0}, {0, 11}, {0, -11}, {8, 8}, {-8, 8}, {8, -8}, {-8, -8}}) {
			BlockPos p = new BlockPos(x + c[0], 60, z + c[1]);
			if (!w.isBlockLoaded(p) || !Ocean.dansFosse(w, p))
				return null;
			haut = Math.max(haut, w.getHeight(Heightmap.Type.OCEAN_FLOOR, p.getX(), p.getZ()));
		}
		return haut > 0 && haut <= 63 - FOND ? new BlockPos(x, haut, z) : null;
	}

	@Override
	public void read(CompoundNBT nbt) {
		this.nids.clear();
		for (long l : nbt.getLongArray("nids"))
			this.nids.add(BlockPos.fromLong(l));
	}

	@Override
	public CompoundNBT write(CompoundNBT nbt) {
		nbt.putLongArray("nids", this.nids.stream().mapToLong(BlockPos::toLong).toArray());
		return nbt;
	}
}
