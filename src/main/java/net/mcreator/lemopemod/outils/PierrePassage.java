package net.mcreator.lemopemod.outils;

import java.util.Map;
import java.util.Iterator;
import java.util.HashMap;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Direction;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.block.BlocpierredepassageBlock;

/**
 * Pierre de passage : ouvre un passage de 1 x 2 sur 9 blocs dans la direction regardee (ou vers le haut / le bas),
 * puis remet EXACTEMENT les memes blocs apres 10 secondes. Ne touche ni a l'air, ni aux liquides, ni a la bedrock,
 * ni aux blocs avec un inventaire (coffres...).
 */
@Mod.EventBusSubscriber
public final class PierrePassage {
	private static final int PROFONDEUR = 9;
	private static final int DUREE = 200; // 10 s
	private static final Map<ServerWorld, Map<BlockPos, Object[]>> OUVERTS = new HashMap<>();

	private PierrePassage() {
	}

	public static void ouvrir(World world, BlockPos clic, Entity joueur) {
		if (!(world instanceof ServerWorld))
			return;
		ServerWorld sw = (ServerWorld) world;
		Direction dir = joueur.rotationPitch < -40 ? Direction.UP : joueur.rotationPitch > 40 ? Direction.DOWN : joueur.getHorizontalFacing();
		boolean vertical = dir.getAxis() == Direction.Axis.Y;
		// passage horizontal : le bloc vise et celui du dessous si on vise a hauteur de tete, sinon celui du dessus
		int dy = clic.getY() >= (int) Math.floor(joueur.getPosY()) + 1 ? -1 : 1;
		Map<BlockPos, Object[]> ouverts = OUVERTS.computeIfAbsent(sw, k -> new HashMap<>());
		long fin = sw.getGameTime() + DUREE;
		for (int i = 0; i < PROFONDEUR; i++) {
			BlockPos p = clic.offset(dir, i);
			creuser(sw, p, ouverts, fin);
			if (!vertical)
				creuser(sw, p.up(dy), ouverts, fin);
		}
		sw.playSound(null, clic, SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.8f, 1.6f);
	}

	private static void creuser(ServerWorld sw, BlockPos p, Map<BlockPos, Object[]> ouverts, long fin) {
		BlockState s = sw.getBlockState(p);
		if (s.isAir() || s.getBlock() == Blocks.BEDROCK || !s.getFluidState().isEmpty() || s.hasTileEntity()
				|| s.getBlock() == BlocpierredepassageBlock.block || s.getBlockHardness(sw, p) < 0)
			return;
		ouverts.put(p.toImmutable(), new Object[]{s, fin});
		sw.setBlockState(p, BlocpierredepassageBlock.block.getDefaultState(), 2);
		sw.spawnParticle(ParticleTypes.PORTAL, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.05);
	}

	/** Le bloc de passage demande s'il doit se refermer : renvoie le bloc d'origine, ou null s'il est encore ouvert. */
	public static BlockState origine(ServerWorld sw, BlockPos p) {
		Map<BlockPos, Object[]> ouverts = OUVERTS.get(sw);
		Object[] o = ouverts == null ? null : ouverts.get(p);
		return o == null ? null : (BlockState) o[0];
	}

	public static boolean connu(ServerWorld sw, BlockPos p) {
		Map<BlockPos, Object[]> ouverts = OUVERTS.get(sw);
		return ouverts != null && ouverts.containsKey(p);
	}

	@SubscribeEvent
	public static void onTick(TickEvent.WorldTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.world instanceof ServerWorld))
			return;
		ServerWorld sw = (ServerWorld) event.world;
		Map<BlockPos, Object[]> ouverts = OUVERTS.get(sw);
		if (ouverts == null || ouverts.isEmpty())
			return;
		long now = sw.getGameTime();
		Iterator<Map.Entry<BlockPos, Object[]>> it = ouverts.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<BlockPos, Object[]> e = it.next();
			if ((long) e.getValue()[1] > now)
				continue;
			BlockPos p = e.getKey();
			if (sw.getBlockState(p).getBlock() == BlocpierredepassageBlock.block)
				sw.setBlockState(p, (BlockState) e.getValue()[0], 3);
			it.remove();
		}
	}
}
