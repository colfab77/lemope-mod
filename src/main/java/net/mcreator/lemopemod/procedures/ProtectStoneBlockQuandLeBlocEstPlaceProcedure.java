package net.mcreator.lemopemod.procedures;

import java.util.Map;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.outils.BlocsTemporaires;

/**
 * Les fissures et la disparition des blocs de protection sont gerees par outils.BlocsTemporaires.
 * Ici, seulement une securite : un bloc de protection oublie (serveur relance) disparait tout seul.
 */
public class ProtectStoneBlockQuandLeBlocEstPlaceProcedure {
	public static void executeProcedure(Map<String, Object> dependencies) {
		if (!(dependencies.get("world") instanceof ServerWorld))
			return;
		ServerWorld sw = (ServerWorld) dependencies.get("world");
		BlockPos pos = new BlockPos(((Number) dependencies.get("x")).intValue(), ((Number) dependencies.get("y")).intValue(),
				((Number) dependencies.get("z")).intValue());
		Block b = sw.getBlockState(pos).getBlock();
		if (BlocsTemporaires.connu(sw, pos))
			sw.getPendingBlockTicks().scheduleTick(pos, b, 300);
		else if (b.getRegistryName() != null && b.getRegistryName().getPath().startsWith("protect_stone"))
			sw.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
	}
}
