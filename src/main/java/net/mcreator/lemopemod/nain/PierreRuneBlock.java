package net.mcreator.lemopemod.nain;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.common.ToolType;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.RegistryKey;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.AbstractFurnaceTileEntity;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.world.IBlockReader;

import java.util.Set;
import java.util.Random;
import java.util.Map;
import java.util.HashSet;
import java.util.HashMap;

/**
 * Pierres runiques posees (blocs) des nains :
 * - garde : aucun monstre n'apparait a 24 blocs, et ceux qui approchent a 10 blocs sont repousses et affaiblis ;
 * - forge : les fours allumes a 4 blocs vont 2 fois plus vite (et brulent leur combustible 2 fois plus vite) ;
 * - beau temps : arrete la pluie et l'orage tant qu'elle est posee dans un endroit charge.
 */
public class PierreRuneBlock extends Block {
	public enum Sorte {
		GARDE("pierre_rune_garde", "Aucun monstre n'apparaît à 24 blocs. Ceux qui approchent sont repoussés."),
		FORGE("pierre_rune_forge", "Les fours allumés à 4 blocs cuisent 2 fois plus vite."),
		BEAU_TEMPS("pierre_rune_beau_temps", "Arrête la pluie et l'orage.");

		public final String id, effet;

		Sorte(String id, String effet) {
			this.id = id;
			this.effet = effet;
		}
	}

	public static final int RAYON_GARDE = 24, RAYON_REPOUSSE = 10, RAYON_FORGE = 4;
	private static final VoxelShape FORME = VoxelShapes.or(Block.makeCuboidShape(2, 0, 2, 14, 3, 14), Block.makeCuboidShape(4, 3, 4, 12, 15, 12));
	/** Pierres de garde connues, par monde (remplies quand elles tiquent, videes quand on les casse). */
	private static final Map<RegistryKey<World>, Set<BlockPos>> GARDES = new HashMap<>();

	public final Sorte sorte;

	public PierreRuneBlock(Sorte sorte) {
		super(Block.Properties.create(Material.ROCK).hardnessAndResistance(3F, 12F).sound(SoundType.STONE).setLightLevel(s -> 7).notSolid()
				.harvestLevel(0).harvestTool(ToolType.PICKAXE).setRequiresTool());
		this.sorte = sorte;
		setRegistryName(sorte.id);
	}

	@Override
	public VoxelShape getShape(BlockState state, IBlockReader w, BlockPos pos, ISelectionContext ctx) {
		return FORME;
	}

	private int delai() {
		return sorte == Sorte.FORGE ? 1 : sorte == Sorte.GARDE ? 20 : 100;
	}

	@Override
	public void onBlockAdded(BlockState state, World w, BlockPos pos, BlockState ancien, boolean moving) {
		super.onBlockAdded(state, w, pos, ancien, moving);
		if (!w.isRemote)
			w.getPendingBlockTicks().scheduleTick(pos, this, 1);
	}

	@Override
	public void onReplaced(BlockState state, World w, BlockPos pos, BlockState nouveau, boolean moving) {
		if (state.getBlock() != nouveau.getBlock() && sorte == Sorte.GARDE && !w.isRemote) {
			Set<BlockPos> s = GARDES.get(w.getDimensionKey());
			if (s != null)
				s.remove(pos);
		}
		super.onReplaced(state, w, pos, nouveau, moving);
	}

	@Override
	public void tick(BlockState state, ServerWorld w, BlockPos pos, Random r) {
		w.getPendingBlockTicks().scheduleTick(pos, this, delai());
		switch (sorte) {
			case GARDE :
				garde(w, pos);
				break;
			case FORGE :
				forge(w, pos);
				break;
			default :
				beauTemps(w, pos);
		}
	}

	private void garde(ServerWorld w, BlockPos pos) {
		GARDES.computeIfAbsent(w.getDimensionKey(), k -> new HashSet<>()).add(pos.toImmutable());
		AxisAlignedBB zone = new AxisAlignedBB(pos).grow(RAYON_REPOUSSE);
		for (LivingEntity e : w.getEntitiesWithinAABB(LivingEntity.class, zone, e -> e instanceof IMob && e.isAlive())) {
			double dx = e.getPosX() - (pos.getX() + 0.5), dz = e.getPosZ() - (pos.getZ() + 0.5);
			double d = Math.max(0.5, Math.sqrt(dx * dx + dz * dz));
			e.setMotion(e.getMotion().add(dx / d * 0.9, 0.25, dz / d * 0.9));
			e.velocityChanged = true;
			e.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 60, 1));
			w.spawnParticle(ParticleTypes.ENCHANTED_HIT, e.getPosX(), e.getPosY() + e.getHeight() / 2, e.getPosZ(), 6, 0.3, 0.3, 0.3, 0.05);
		}
		if (w.rand.nextInt(3) == 0)
			w.spawnParticle(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.3);
	}

	private void forge(ServerWorld w, BlockPos pos) {
		for (BlockPos q : BlockPos.getAllInBoxMutable(pos.add(-RAYON_FORGE, -2, -RAYON_FORGE), pos.add(RAYON_FORGE, 2, RAYON_FORGE))) {
			BlockState s = w.getBlockState(q);
			if (!(s.getBlock() instanceof AbstractFurnaceBlock) || !s.get(AbstractFurnaceBlock.LIT))
				continue;
			TileEntity te = w.getTileEntity(q);
			if (te instanceof AbstractFurnaceTileEntity)
				((ITickableTileEntity) te).tick();
		}
		if (w.rand.nextInt(40) == 0)
			w.spawnParticle(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 3, 0.15, 0.1, 0.15, 0.01);
	}

	private void beauTemps(ServerWorld w, BlockPos pos) {
		if (w.isRaining() || w.isThundering())
			net.mcreator.lemopemod.world.Meteo.beau(w, 6000);
		w.spawnParticle(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 2, 0.2, 0.2, 0.2, 0.01);
	}

	/** Aucun monstre n'apparait (naturellement) pres d'une pierre de garde. */
	public static class Apparitions {
		@SubscribeEvent
		public void apparition(LivingSpawnEvent.CheckSpawn event) {
			if (!(event.getEntityLiving() instanceof IMob))
				return;
			SpawnReason r = event.getSpawnReason();
			if (r != SpawnReason.NATURAL && r != SpawnReason.CHUNK_GENERATION && r != SpawnReason.PATROL && r != SpawnReason.REINFORCEMENT)
				return;
			IWorld iw = event.getWorld();
			if (!(iw instanceof World))
				return;
			Set<BlockPos> s = GARDES.get(((World) iw).getDimensionKey());
			if (s == null || s.isEmpty())
				return;
			double r2 = RAYON_GARDE * RAYON_GARDE;
			for (BlockPos p : s) {
				if (p.distanceSq(event.getX(), event.getY(), event.getZ(), true) <= r2) {
					event.setResult(Event.Result.DENY);
					return;
				}
			}
		}
	}
}
