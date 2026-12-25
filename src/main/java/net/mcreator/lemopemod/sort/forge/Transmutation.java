package net.mcreator.lemopemod.sort.forge;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.state.Property;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.procedures.MananecromancienProcedure;
import net.mcreator.lemopemod.outils.Differe;
import net.mcreator.lemopemod.item.SangtereitemItem;
import net.mcreator.lemopemod.item.Batonnecromancien1Item;
import net.mcreator.lemopemod.entity.SquelettepacifieEntity;
import net.mcreator.lemopemod.entity.LoupssquelettiqueEntity;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.LinkedHashMap;

/**
 * La transmutation : ce qui est vivant (ou clair) devient mort (ou noir).
 * Une seule liste pour le sort du bâton, la Fleur de la mort et le guide des crafts : pour ajouter un bloc,
 * une ligne dans LISTE suffit.
 */
public final class Transmutation {
	private Transmutation() {
	}

	/** Bloc de départ, bloc obtenu. Sans préfixe : un bloc de Minecraft à gauche, un bloc du mod à droite. */
	private static final String[][] LISTE = {{"stone", "blackstone"}, {"cobblestone", "blackcobblestone"}, {"stone_bricks", "blackstonebricks"},
			{"cracked_stone_bricks", "blackcrackedstonebricks"}, {"chiseled_stone_bricks", "blackstonebrickshaut"},
			{"stone_brick_stairs", "black_stones_bricks_stairs"}, {"stone_brick_slab", "black_stones_bricks_slab"},
			{"stone_stairs", "black_stones_stairs"}, {"stone_slab", "black_stones_slab"}, {"iron_bars", "blackironbars"},
			{"oak_log", "blackdeathlog"}, {"spruce_log", "blackdeathlog"}, {"birch_log", "blackdeathlog"}, {"jungle_log", "blackdeathlog"},
			{"acacia_log", "blackdeathlog"}, {"dark_oak_log", "blackdeathlog"}, {"oak_planks", "blackdeathwood_planks"},
			{"spruce_planks", "blackdeathwood_planks"}, {"birch_planks", "blackdeathwood_planks"}, {"jungle_planks", "blackdeathwood_planks"},
			{"acacia_planks", "blackdeathwood_planks"}, {"dark_oak_planks", "blackdeathwood_planks"}, {"sand", "minecraft:soul_sand"},
			{"red_sand", "minecraft:soul_sand"}, {"dirt", "minecraft:soul_soil"}, {"coarse_dirt", "minecraft:soul_soil"}};

	private static Map<Block, Block> blocs;

	/** Toute la liste, dans l'ordre. */
	public static Map<Block, Block> blocs() {
		if (blocs == null) {
			Map<Block, Block> m = new LinkedHashMap<>();
			for (String[] l : LISTE) {
				Block a = bloc("minecraft:" + l[0]), b = bloc(l[1].contains(":") ? l[1] : "lemopemodv2:" + l[1]);
				if (a != Blocks.AIR && b != Blocks.AIR)
					m.put(a, b);
			}
			blocs = m;
		}
		return blocs;
	}

	private static Block bloc(String id) {
		Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
		return b == null ? Blocks.AIR : b;
	}

	/** Ce que devient ce bloc (même orientation), ou null s'il ne se transmute pas. */
	@Nullable
	public static BlockState devient(BlockState s) {
		Block b = blocs().get(s.getBlock());
		return b == null ? null : copier(s, b.getDefaultState());
	}

	/** Recopie les propriétés communes (l'orientation d'une bûche, le sens d'un escalier...). */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static BlockState copier(BlockState de, BlockState vers) {
		for (Map.Entry<Property<?>, Comparable<?>> e : de.getValues().entrySet()) {
			Property cible = vers.getBlock().getStateContainer().getProperty(e.getKey().getName());
			if (cible != null && cible.getAllowedValues().contains(e.getValue()))
				vers = vers.with(cible, (Comparable) e.getValue());
		}
		return vers;
	}

	/** Transmute un bloc avec sa fumée. Renvoie false si ce bloc ne change pas. */
	public static boolean transmuter(ServerWorld w, BlockPos pos) {
		BlockState apres = devient(w.getBlockState(pos));
		if (apres == null)
			return false;
		w.setBlockState(pos, apres, 3);
		fumee(w, pos);
		return true;
	}

	private static void fumee(ServerWorld w, BlockPos pos) {
		w.spawnParticle(ParticleTypes.WITCH, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 6, 0.35, 0.35, 0.35, 0);
		w.spawnParticle(ParticleTypes.SOUL, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 1, 0.2, 0, 0.2, 0.02);
	}

	private static boolean permis(ServerPlayerEntity p, BlockPos pos) {
		return p.abilities.allowEdit && p.world.isBlockModifiable(p, pos);
	}

	// ================================================================ le sort

	private static final int RAYON = 2, MANA_BLOC = 40, MANA_CRANE = 300;

	/** L'orbe touche un bloc : une vague noire part du point visé. Rend le nombre de blocs qui vont changer. */
	static int vague(ServerPlayerEntity p, BlockPos centre) {
		ServerWorld w = p.getServerWorld();
		int n = 0;
		for (BlockPos q : BlockPos.getAllInBoxMutable(centre.add(-RAYON, -RAYON, -RAYON), centre.add(RAYON, RAYON, RAYON))) {
			double d = Math.sqrt(q.distanceSq(centre));
			if (d > RAYON + 0.3 || devient(w.getBlockState(q)) == null || !permis(p, q))
				continue;
			BlockPos pos = q.toImmutable();
			n++;
			Differe.plusTard(w, 1 + (int) (d * 4), () -> transmuter(w, pos));
		}
		if (n > 0)
			w.playSound(null, centre, SoundEvents.PARTICLE_SOUL_ESCAPE, SoundCategory.PLAYERS, 2F, 0.6F);
		return n;
	}

	/** Accroupi : un seul bloc, celui qu'on vise. Le mana ne part que si le bloc change. */
	static void precis(ServerPlayerEntity p) {
		ServerWorld w = p.getServerWorld();
		Vector3d oeil = p.getEyePosition(1F);
		BlockRayTraceResult r = w.rayTraceBlocks(new RayTraceContext(oeil, oeil.add(p.getLookVec().scale(5)), RayTraceContext.BlockMode.OUTLINE,
				RayTraceContext.FluidMode.NONE, p));
		if (r.getType() != RayTraceResult.Type.BLOCK) {
			SortsNecro.dire(p, TextFormatting.GRAY + "Vise un bloc, à moins de 5 blocs.");
			return;
		}
		BlockPos pos = r.getPos();
		Block b = w.getBlockState(pos).getBlock();
		boolean crane = b == Blocks.PLAYER_HEAD || b == Blocks.PLAYER_WALL_HEAD || b == Blocks.SKELETON_SKULL || b == Blocks.SKELETON_WALL_SKULL;
		if (!crane && devient(w.getBlockState(pos)) == null || !permis(p, pos)) {
			SortsNecro.dire(p, TextFormatting.GRAY + "Ce bloc ne se transmute pas. La liste est dans le guide des crafts (touche K).");
			return;
		}
		int mana = crane ? MANA_CRANE : MANA_BLOC;
		if (!p.abilities.isCreativeMode) {
			int reserve = (int) p.getPersistentData().getDouble("mana_necromancien");
			if (reserve < mana) {
				SortsNecro.dire(p, TextFormatting.RED + "Pas assez de mana (" + reserve + "/" + mana + ").");
				return;
			}
			MananecromancienProcedure.ajouter(p, -mana);
		}
		if (crane)
			crane(p, w, pos, b);
		else
			transmuter(w, pos);
		w.playSound(null, pos, SoundEvents.PARTICLE_SOUL_ESCAPE, SoundCategory.PLAYERS, 1.5F, 0.9F);
		p.getCooldownTracker().setCooldown(Batonnecromancien1Item.block, 8);
	}

	/** Une tête de joueur devient un crâne ; un crâne peut devenir un crâne de Wither (1 sur 10) ou de cristal (1 sur 25). */
	private static void crane(ServerPlayerEntity p, ServerWorld w, BlockPos pos, Block b) {
		boolean mur = b == Blocks.PLAYER_WALL_HEAD || b == Blocks.SKELETON_WALL_SKULL;
		Block apres;
		if (b == Blocks.PLAYER_HEAD || b == Blocks.PLAYER_WALL_HEAD)
			apres = mur ? Blocks.SKELETON_WALL_SKULL : Blocks.SKELETON_SKULL;
		else if (w.rand.nextInt(25) == 0)
			apres = bloc("lemopemodv2:cranedecrystalnecromancien");
		else if (w.rand.nextInt(10) == 0)
			apres = mur ? Blocks.WITHER_SKELETON_WALL_SKULL : Blocks.WITHER_SKELETON_SKULL;
		else {
			SortsNecro.dire(p, TextFormatting.GRAY + "Le crâne résiste... essaie encore.");
			fumee(w, pos);
			return;
		}
		w.setBlockState(pos, copier(w.getBlockState(pos), apres.getDefaultState()), 3);
		fumee(w, pos);
	}

	// ================================================================ les créatures

	/** La créature que celle-ci devient, ou null. Une bête apprivoisée ne se transmute jamais. */
	@Nullable
	private static EntityType<?> devient(LivingEntity x) {
		if (!x.isAlive() || x instanceof TameableEntity && ((TameableEntity) x).isTamed()
				|| x instanceof AbstractHorseEntity && ((AbstractHorseEntity) x).isTame())
			return null;
		EntityType<?> t = x.getType();
		if (t == EntityType.HORSE || t == EntityType.DONKEY || t == EntityType.MULE)
			return EntityType.SKELETON_HORSE;
		if (t == EntityType.WOLF)
			return LoupssquelettiqueEntity.entity;
		if (t == EntityType.VILLAGER || t == EntityType.ZOMBIE || t == EntityType.HUSK || t == EntityType.DROWNED || t == EntityType.ZOMBIE_VILLAGER)
			return SquelettepacifieEntity.entity;
		return null;
	}

	static boolean transmutable(LivingEntity x) {
		return devient(x) != null;
	}

	/** Change la créature en mort-vivant, au service du lanceur quand elle peut avoir un maître. */
	static void transmuter(ServerPlayerEntity p, LivingEntity x) {
		EntityType<?> t = devient(x);
		ServerWorld w = p.getServerWorld();
		Entity e = t == null ? null : t.create(w);
		if (e == null)
			return;
		e.setLocationAndAngles(x.getPosX(), x.getPosY(), x.getPosZ(), x.rotationYaw, 0);
		if (e instanceof MobEntity) {
			((MobEntity) e).onInitialSpawn(w, w.getDifficultyForLocation(x.getPosition()), SpawnReason.CONVERSION, null, null);
			((MobEntity) e).enablePersistence();
		}
		if (x.hasCustomName())
			e.setCustomName(x.getCustomName());
		x.remove();
		w.addEntity(e);
		if (e instanceof AbstractHorseEntity)
			((AbstractHorseEntity) e).setTamedBy(p);
		else if (e instanceof TameableEntity)
			((TameableEntity) e).setTamedBy(p);
		w.spawnParticle(ParticleTypes.SOUL, x.getPosX(), x.getPosY() + x.getHeight() / 2, x.getPosZ(), 20, 0.4, 0.5, 0.4, 0.04);
		if (w.rand.nextInt(10) == 0)
			Block.spawnAsEntity((World) w, x.getPosition(), new ItemStack(SangtereitemItem.block));
	}
}
