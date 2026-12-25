package net.mcreator.lemopemod.tortue;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.player.BonemealEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.block.FleuredelotusBlock;

import java.util.Random;

/**
 * Les fleurs du Sanctuaire repoussent :
 * - poudre d'os sur une fleur : une nouvelle fleur pareille pousse a cote, un peu plus d'une fois sur deux ;
 * - poudre d'os sur l'herbe du Sanctuaire : des fleurs du biome sortent avec l'herbe ;
 * - la fleur de lotus, rare, ne prend pas la poudre d'os : elle s'etend lentement toute seule au bord de l'eau.
 */
@Mod.EventBusSubscriber
public final class FleursSanctuaire {
	private static final String[] FAMILLES = {"iris", "hibiscus", "plumbago", "avalvivant", "denteciel", "fleurerose"};
	/** Ce qui sort de l'herbe (les plus belles restent rares). */
	private static final String[] HERBE = {"irisrouge", "irisrose", "irisbleu", "irisjaune", "irisorange", "irisviolette", "irisblanche", "irisverte",
			"irisrouge", "irisrose", "irisbleu", "irisjaune", "hibiscusrouge", "hibiscusbleu", "plumbagobleu", "plumbagoviollet_1"};
	private static final int LOTUS_MAX = 4;

	private FleursSanctuaire() {
	}

	private static boolean renouvelable(Block b) {
		ResourceLocation id = b.getRegistryName();
		if (id == null || !"lemopemodv2".equals(id.getNamespace()) || !(b instanceof net.minecraft.block.BushBlock))
			return false;
		for (String f : FAMILLES)
			if (id.getPath().startsWith(f))
				return true;
		return false;
	}

	/** Pose cette fleur a une place libre autour. */
	private static boolean semer(World w, BlockPos centre, BlockState fleur, int rayon) {
		for (int i = 0; i < 16; i++) {
			BlockPos p = centre.add(w.rand.nextInt(2 * rayon + 1) - rayon, w.rand.nextInt(3) - 1, w.rand.nextInt(2 * rayon + 1) - rayon);
			if (!w.isBlockLoaded(p) || !w.isAirBlock(p) || !fleur.isValidPosition(w, p))
				continue;
			w.setBlockState(p, fleur, 3);
			if (w instanceof ServerWorld)
				((ServerWorld) w).spawnParticle(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0);
			return true;
		}
		return false;
	}

	/** La jardiniere plante une fleur pres d'elle, sauf s'il y en a deja beaucoup. */
	static void jardiner(World w, BlockPos centre) {
		int n = 0;
		for (BlockPos p : BlockPos.getAllInBoxMutable(centre.add(-6, -2, -6), centre.add(6, 2, 6)))
			if (!w.isBlockLoaded(p) || (renouvelable(w.getBlockState(p).getBlock()) && ++n >= 14))
				return;
		Block f = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("lemopemodv2", HERBE[w.rand.nextInt(HERBE.length)]));
		if (f != null && f != Blocks.AIR && VillagesTortues.dansSanctuaire(w, centre))
			semer(w, centre, f.getDefaultState(), 4);
	}

	@SubscribeEvent
	public static void poudreDos(BonemealEvent event) {
		World w = event.getWorld();
		BlockState s = event.getBlock();
		if (s.getBlock() == FleuredelotusBlock.block) {
			if (!w.isRemote && event.getPlayer() != null)
				event.getPlayer().sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE
						+ "Le lotus ne se presse pas : près de l'eau, il s'étend tout seul."), true);
			return;
		}
		if (renouvelable(s.getBlock())) {
			if (!w.isRemote && w.rand.nextFloat() < 0.6F)
				semer(w, event.getPos(), s, 2);
			event.setResult(Event.Result.ALLOW);
			return;
		}
		if (!w.isRemote && s.getBlock() == Blocks.GRASS_BLOCK && w.isAirBlock(event.getPos().up()) && VillagesTortues.dansSanctuaire(w, event.getPos()))
			for (int n = w.rand.nextInt(3); n > 0; n--) {
				Block f = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("lemopemodv2", HERBE[w.rand.nextInt(HERBE.length)]));
				if (f != null && f != Blocks.AIR)
					semer(w, event.getPos().up(), f.getDefaultState(), 3);
			}
	}

	/** Tick aleatoire d'un lotus : environ une nouvelle fleur par heure de jeu, jamais plus de 4 ensemble. */
	public static void lotus(ServerWorld w, BlockPos pos, Random r) {
		if (r.nextInt(50) != 0 || w.getLight(pos) < 9)
			return;
		boolean eau = false;
		int n = 0;
		for (BlockPos p : BlockPos.getAllInBoxMutable(pos.add(-4, -1, -4), pos.add(4, 1, 4))) {
			if (!w.isBlockLoaded(p))
				return;
			if (w.getBlockState(p).getBlock() == FleuredelotusBlock.block)
				n++;
			else if (w.getFluidState(p).isTagged(FluidTags.WATER))
				eau = true;
		}
		if (eau && n < LOTUS_MAX)
			semer(w, pos, FleuredelotusBlock.block.getDefaultState(), 2);
	}
}
