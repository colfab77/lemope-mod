package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.player.BonemealEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.IServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Rotation;
import net.minecraft.util.ResourceLocation;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.block.PoussepalmierBlock;

import java.util.Random;

/**
 * Le cocotier : 4 arbres (structures palmier1 a palmier4, dessinees par outils/cocotier/fabriquer.py), poses par la generation du monde et par
 * la pousse. Le pied du tronc est au centre, en (5, 0, 5) : on verifie le sol sous le tronc et l'arbre tourne autour de lui
 * (avant, on verifiait le sol sous le coin de la structure : le tronc pouvait flotter ou etre enterre).
 */
@Mod.EventBusSubscriber
public final class Cocotier {
	private static final BlockPos PIED = new BlockPos(5, 0, 5);

	private Cocotier() {
	}

	private static boolean poser(IServerWorld w, BlockPos pied, int numero, Random r) {
		Template t = w.getWorld().getStructureTemplateManager().getTemplateDefaulted(new ResourceLocation("lemopemodv2", "palmier" + numero));
		if (t == null)
			return false;
		t.func_237144_a_(w, pied.subtract(PIED), new PlacementSettings().setRotation(Rotation.values()[r.nextInt(4)]).setCenterOffset(PIED).setRandom(r)
				.setChunk(null).setIgnoreEntities(true), r);
		return true;
	}

	/** Generation du monde : un cocotier sur l'herbe ou le sable de cette colonne. */
	public static void generer(ISeedReader w, int x, int z, int numero, Random r) {
		BlockPos pied = new BlockPos(x, w.getHeight(Heightmap.Type.OCEAN_FLOOR_WG, x, z), z);
		Block sol = w.getBlockState(pied.down()).getBlock();
		if ((sol == Blocks.GRASS_BLOCK || sol == Blocks.SAND) && libre(w, pied, true))
			poser(w, pied, numero, r);
	}

	/** Il faut 9 blocs de haut, et de la place pour les palmes. */
	private static boolean libre(ISeedReader w, BlockPos pied, boolean avecPied) {
		for (int y = avecPied ? 0 : 1; y < 9; y++)
			for (int dx = -1; dx <= 1; dx++)
				for (int dz = -1; dz <= 1; dz++)
					if ((dx == 0 && dz == 0 || y > 2) && !w.getBlockState(pied.add(dx, y, dz)).getMaterial().isReplaceable())
						return false;
		return true;
	}

	/** La pousse devient un arbre s'il y a la place. */
	public static boolean pousser(ServerWorld w, BlockPos p, Random r) {
		return libre(w, p, false) && poser(w, p, 1 + r.nextInt(4), r);
	}

	/** Poudre d'os sur la pousse : un peu moins d'une chance sur deux, comme les autres arbres. */
	@SubscribeEvent
	public static void poudreDos(BonemealEvent event) {
		if (event.getBlock().getBlock() != PoussepalmierBlock.block || !(event.getWorld() instanceof ServerWorld))
			return;
		ServerWorld w = (ServerWorld) event.getWorld();
		if (w.rand.nextFloat() < 0.45f)
			pousser(w, event.getPos(), w.rand);
		event.setResult(Event.Result.ALLOW);
	}
}
