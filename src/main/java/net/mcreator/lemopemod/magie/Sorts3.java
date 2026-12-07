package net.mcreator.lemopemod.magie;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.tags.FluidTags;
import net.minecraft.potion.Effects;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BoneMealItem;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.enchantment.FrostWalkerEnchantment;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.block.SaplingBlock;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.block.IGrowable;
import net.minecraft.block.GrassBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.block.AbstractFireBlock;

import net.mcreator.lemopemod.agriculture.PlanteTE;
import net.mcreator.lemopemod.agriculture.Stats;
import net.mcreator.lemopemod.agriculture.Espece;

import java.util.Set;
import java.util.List;
import java.util.HashSet;
import java.util.ArrayList;

/** Plante, Foudre, Glace. */
public final class Sorts3 {
	private Sorts3() {
	}

	static boolean lancer(Ctx c) {
		switch (c.s.element) {
			case PLANTE :
				return plante(c);
			case FOUDRE :
				return foudre(c);
			default :
				return glace(c);
		}
	}

	// =================================================================== PLANTE

	/** Fait pousser d'un stade une plante (sans toucher à l'herbe, qui ferait des fleurs partout). */
	static boolean pousser(World w, BlockPos q) {
		BlockState st = w.getBlockState(q);
		Block b = st.getBlock();
		if (st.isAir() || b instanceof GrassBlock || b == Blocks.GRASS || b == Blocks.TALL_GRASS || b == Blocks.FERN
				|| b == Blocks.LARGE_FERN || b == Blocks.SEAGRASS || b == Blocks.TALL_SEAGRASS || b == Blocks.NETHERRACK || b == Blocks.CRIMSON_NYLIUM
				|| b == Blocks.WARPED_NYLIUM)
			return false;
		// la poudre d'os magique : marche aussi pour les anciennes plantes du mod (elles écoutent la poudre d'os)
		if (BoneMealItem.applyBonemeal(new ItemStack(Items.BONE_MEAL), w, q))
			return true;
		// les plantes qui ne poussent qu'avec le temps : on avance le temps pour elles
		if (w instanceof ServerWorld && st.ticksRandomly() && b instanceof net.minecraft.block.BushBlock && !(b instanceof SaplingBlock)) {
			for (int i = 0; i < 40; i++) {
				w.getBlockState(q).randomTick((ServerWorld) w, q, w.rand);
				if (w.getBlockState(q) != st)
					return true;
			}
		}
		return false;
	}

	private static boolean plante(Ctx c) {
		switch (c.s) {
			case CROISSANCE : {
				BlockRayTraceResult r = c.blocVise(10);
				BlockPos centre = r != null ? r.getPos() : c.p.getPosition();
				int rayon = c.f >= 1.2F ? 3 : 2, n = 0;
				for (BlockPos q : BlockPos.getAllInBoxMutable(centre.add(-rayon, -1, -rayon), centre.add(rayon, 2, rayon)))
					if (pousser(c.w, q.toImmutable())) {
						n++;
						c.particules(ParticleTypes.HAPPY_VILLAGER, new Vector3d(q.getX() + 0.5, q.getY() + 0.6, q.getZ() + 0.5), 4, 0.3, 0.3, 0.3, 0);
					}
				if (n == 0)
					return c.echec("Aucune culture à faire pousser ici.");
				c.ajouter(SortEntity.CERCLE, new Vector3d(centre.getX() + 0.5, centre.getY() + 1.02, centre.getZ() + 0.5), rayon + 0.5F, 25);
				c.son(SoundEvents.BLOCK_GRASS_PLACE, new Vector3d(centre.getX(), centre.getY(), centre.getZ()), 1F, 0.8F);
				return true;
			}
			case LIANES : {
				LivingEntity t = c.cible(20, x -> Ctx.ennemi(c.p, x));
				if (t == null)
					return c.echec("Vise un monstre.");
				boolean herbe = c.w.getBlockState(t.getPosition().down()).getBlock() == Blocks.GRASS_BLOCK;
				int d = (int) (100 * c.f * (herbe ? 2 : 1));
				t.addPotionEffect(Sorts.fx(Effects.SLOWNESS, d, 6));
				t.addPotionEffect(Sorts.fx(Effects.WEAKNESS, d, 0));
				t.setMotion(0, Math.min(0, t.getMotion().y), 0);
				t.velocityChanged = true;
				SortEntity e = c.ajouter(SortEntity.BULLE, t.getPositionVec(), Math.max(0.9F, t.getWidth() * 0.8F + 0.4F), d);
				e.suivre(t);
				e.bloc(Blocks.VINE.getDefaultState());
				c.son(SoundEvents.BLOCK_GRASS_BREAK, t.getPositionVec(), 1.2F, 0.6F);
				c.son(SoundEvents.BLOCK_VINE_STEP, t.getPositionVec(), 1.2F, 0.8F);
				return true;
			}
			case FLORAISON : {
				BlockPos o = c.p.getPosition();
				int r = (int) (4 * Math.min(1.3F, c.f)), n = 0;
				Block[] fleurs = {Blocks.DANDELION, Blocks.POPPY, Blocks.BLUE_ORCHID, Blocks.ALLIUM, Blocks.AZURE_BLUET, Blocks.OXEYE_DAISY,
						Blocks.CORNFLOWER, Blocks.LILY_OF_THE_VALLEY, Blocks.GRASS, Blocks.GRASS, Blocks.GRASS, Blocks.FERN};
				for (BlockPos q : BlockPos.getAllInBoxMutable(o.add(-r, -2, -r), o.add(r, 2, r))) {
					if (c.w.getBlockState(q).getBlock() != Blocks.GRASS_BLOCK || !c.w.isAirBlock(q.up()) || c.w.rand.nextInt(3) != 0)
						continue;
					Block f = fleurs[c.w.rand.nextInt(fleurs.length)];
					c.w.setBlockState(q.up(), f.getDefaultState(), 3);
					c.particules(ParticleTypes.HAPPY_VILLAGER, new Vector3d(q.getX() + 0.5, q.getY() + 1.3, q.getZ() + 0.5), 2, 0.2, 0.2, 0.2, 0);
					n++;
				}
				// une chance de graines du mod (celles de base)
				List<Espece> base = new ArrayList<>();
				for (Espece e : Espece.values())
					if (e.palier == 1 && e.graine() != null)
						base.add(e);
				int graines = c.w.rand.nextFloat() < 0.35F * c.f ? 1 + c.w.rand.nextInt(2) : 0;
				for (int i = 0; i < graines && !base.isEmpty(); i++)
					Block.spawnAsEntity(c.w, o.up(), new ItemStack(base.get(c.w.rand.nextInt(base.size())).graine()));
				if (n == 0 && graines == 0)
					return c.echec("Il faut de l'herbe autour de toi.");
				c.ajouter(SortEntity.CERCLE, c.p.getPositionVec().add(0, 0.05, 0), r + 0.5F, 30);
				c.son(SoundEvents.BLOCK_GRASS_PLACE, c.p.getPositionVec(), 1.2F, 1.2F);
				return true;
			}
			case SEVE_SOIN : {
				int t = (int) (200 * c.f);
				c.p.addPotionEffect(Sorts.fx(Effects.REGENERATION, t, 1));
				c.p.getFoodStats().addStats(4, 0.6F);
				c.ajouter(SortEntity.AURA, c.p.getPositionVec(), 1F, t).suivre(c.p);
				c.particules(ParticleTypes.HAPPY_VILLAGER, c.p.getPositionVec().add(0, 1, 0), 20, 0.4, 0.6, 0.4, 0);
				c.son(SoundEvents.BLOCK_GRASS_PLACE, c.p.getPositionVec(), 1F, 1F);
				return true;
			}
			case POUSSE_ARBRE : {
				BlockRayTraceResult r = c.blocVise(12, x -> x.getBlock() instanceof SaplingBlock || x.getBlock() instanceof IGrowable
						&& x.getBlock().getRegistryName() != null && x.getBlock().getRegistryName().getPath().startsWith("pousse_"));
				if (r == null)
					return c.echec("Vise une pousse d'arbre.");
				BlockPos b = r.getPos();
				Block avant = c.w.getBlockState(b).getBlock();
				if (!(avant instanceof SaplingBlock) && !(avant instanceof IGrowable && avant.getRegistryName() != null
						&& avant.getRegistryName().getPath().startsWith("pousse_")))
					return c.echec("Vise une pousse d'arbre.");
				for (int i = 0; i < 40 && c.w.getBlockState(b).getBlock() == avant; i++) {
					BlockState pousse = c.w.getBlockState(b);
					if (pousse.getBlock() instanceof SaplingBlock)
						((SaplingBlock) pousse.getBlock()).placeTree(c.w, b, pousse, c.w.rand);
					else
						BoneMealItem.applyBonemeal(new ItemStack(Items.BONE_MEAL), c.w, b);
				}
				if (c.w.getBlockState(b).getBlock() == avant)
					return c.echec("L'arbre n'a pas la place de pousser ici.");
				c.ajouter(SortEntity.CERCLE, new Vector3d(b.getX() + 0.5, b.getY() + 0.05, b.getZ() + 0.5), 2.5F, 30);
				c.particules(ParticleTypes.HAPPY_VILLAGER, new Vector3d(b.getX() + 0.5, b.getY() + 2, b.getZ() + 0.5), 40, 1.5, 2, 1.5, 0);
				c.son(SoundEvents.BLOCK_WOOD_PLACE, new Vector3d(b.getX(), b.getY(), b.getZ()), 1.5F, 0.5F);
				return true;
			}
			case SPORES : {
				BlockRayTraceResult r = c.bloc(24);
				if (r == null)
					return c.echec("Vise le sol.");
				BlockPos b = r.getPos();
				Vector3d v = new Vector3d(b.getX() + 0.5, b.getY() + 1.02, b.getZ() + 0.5);
				c.ajouter(SortEntity.CERCLE, v, 4F, (int) (120 * c.f));
				for (int i = 0; i < 9; i++) {
					BlockPos q = c.surSol(b.add(c.w.rand.nextInt(7) - 3, 2, c.w.rand.nextInt(7) - 3), 6);
					if (q != null && c.w.getBlockState(q.down()).isSolid())
						MagieMonde.poser(c.w, q, (c.w.rand.nextBoolean() ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM).getDefaultState(), 200);
				}
				c.son(SoundEvents.BLOCK_FUNGUS_PLACE, v, 1.5F, 0.6F);
				return true;
			}
			case MUR_RONCES : {
				Vector3d dir = new Vector3d(c.regard().x, 0, c.regard().z).normalize();
				BlockRayTraceResult r = c.bloc(12);
				Vector3d v = r != null && r.getHitVec().distanceTo(c.p.getPositionVec()) > 2 ? r.getHitVec() : c.p.getPositionVec().add(dir.scale(4));
				Vector3d cote = new Vector3d(-dir.z, 0, dir.x);
				int n = 0;
				for (int rang = 0; rang < 2; rang++)
					for (int i = -6; i <= 6; i++) {
						Vector3d q = v.add(cote.scale(i)).add(dir.scale(rang));
						BlockPos b = c.surSol(new BlockPos(q.x, v.y + 1, q.z), 6);
						if (b == null)
							continue;
						final BlockPos bb = b;
						final int retard = Math.abs(i) + rang * 2;
						MagieMonde.plusTard(1 + retard, () -> {
							BlockState sol = c.w.getBlockState(bb.down());
							BlockState ronce = sol.getBlock() == Blocks.GRASS_BLOCK || sol.getBlock() == Blocks.DIRT || sol.getBlock() == Blocks.PODZOL
									|| sol.getBlock() == Blocks.COARSE_DIRT || sol.getBlock() == Blocks.FARMLAND
											? Blocks.SWEET_BERRY_BUSH.getDefaultState().with(SweetBerryBushBlock.AGE, 3)
											: Blocks.OAK_LEAVES.getDefaultState().with(net.minecraft.block.LeavesBlock.PERSISTENT, true);
							int duree = (int) (300 * c.f) - retard;
							if (MagieMonde.poser(c.w, bb, ronce, duree)) {
								MagieMonde.poser(c.w, bb.up(), Blocks.OAK_LEAVES.getDefaultState().with(net.minecraft.block.LeavesBlock.PERSISTENT, true), duree);
								c.w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.OAK_LEAVES.getDefaultState()), bb.getX() + 0.5, bb.getY() + 0.5,
										bb.getZ() + 0.5, 8, 0.3, 0.4, 0.3, 0.1);
							}
						});
						n++;
					}
				SortEntity e = c.ajouter(SortEntity.NAPPE, v.add(dir.scale(0.5)), 13F, (int) (300 * c.f));
				e.rotationYaw = c.p.rotationYaw;
				e.compteur = 1;
				if (n == 0)
					c.son(SoundEvents.BLOCK_SWEET_BERRY_BUSH_PLACE, v, 1F, 0.6F);
				c.son(SoundEvents.BLOCK_SWEET_BERRY_BUSH_PLACE, v, 1.5F, 0.8F);
				return true;
			}
			case BENEDICTION : {
				BlockPos o = c.p.getPosition();
				int n = 0;
				for (BlockPos q : BlockPos.getAllInBoxMutable(o.add(-7, -2, -7), o.add(7, 2, 7))) {
					net.minecraft.tileentity.TileEntity te = c.w.getTileEntity(q);
					if (te instanceof PlanteTE) {
						PlanteTE pt = (PlanteTE) te;
						pt.stats = new Stats(pt.stats.vigueur, Math.min(Stats.MAX, pt.stats.recolte + 1), pt.stats.resistance);
						pt.markDirty();
						n++;
					}
				}
				SortsTick.benir(c.w, o, 7, 36000);
				c.ajouter(SortEntity.CERCLE, c.p.getPositionVec().add(0, 0.05, 0), 7.5F, 80);
				c.particules(ParticleTypes.HAPPY_VILLAGER, c.p.getPositionVec().add(0, 1, 0), 120, 6, 0.5, 6, 0);
				c.son(SoundEvents.BLOCK_BEACON_POWER_SELECT, c.p.getPositionVec(), 1F, 1.2F);
				c.son(SoundEvents.BLOCK_GRASS_PLACE, c.p.getPositionVec(), 1.5F, 0.6F);
				c.p.sendStatusMessage(new net.minecraft.util.text.StringTextComponent(net.minecraft.util.text.TextFormatting.GREEN
						+ "Ce champ est béni pour 30 minutes (" + n + " plantes du mod +1 en récolte)."), true);
				return true;
			}
			case PLANTE_CARNIVORE : {
				BlockRayTraceResult r = c.bloc(16);
				Vector3d v = r != null ? r.getHitVec() : c.p.getPositionVec().add(c.regard().scale(3));
				BlockPos b = c.surSol(new BlockPos(v).up(), 6);
				if (b == null)
					return c.echec("Pas de place pour la plante.");
				SortEntity e = c.ajouter(SortEntity.CREATURE, new Vector3d(b.getX() + 0.5, b.getY(), b.getZ() + 0.5), 1F, (int) (1200 * c.f));
				e.bloc(Blocks.OAK_LEAVES.getDefaultState());
				e.rotationYaw = c.p.rotationYaw + 180;
				c.son(SoundEvents.BLOCK_GRASS_PLACE, v, 1.5F, 0.4F);
				c.son(SoundEvents.ENTITY_RAVAGER_ROAR, v, 0.6F, 1.6F);
				return true;
			}
			case EVEIL_FORET : {
				Vector3d v = c.p.getPositionVec().add(new Vector3d(c.regard().x, 0, c.regard().z).normalize().scale(4));
				BlockPos b = c.surSol(new BlockPos(v).up(2), 10);
				if (b == null)
					b = new BlockPos(v);
				SortEntity e = c.ajouter(SortEntity.CREATURE, new Vector3d(b.getX() + 0.5, b.getY(), b.getZ() + 0.5), 2F, (int) (800 * Math.min(1.5F, c.f)));
				e.bloc(Blocks.OAK_LOG.getDefaultState());
				e.rotationYaw = c.p.rotationYaw + 180;
				BlockPos o = c.p.getPosition();
				Block[] fleurs = {Blocks.DANDELION, Blocks.POPPY, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.GRASS, Blocks.GRASS, Blocks.FERN};
				for (BlockPos q : BlockPos.getAllInBoxMutable(o.add(-10, -3, -10), o.add(10, 3, 10)))
					if (c.w.getBlockState(q).getBlock() == Blocks.GRASS_BLOCK && c.w.isAirBlock(q.up()) && c.w.rand.nextInt(3) == 0)
						c.w.setBlockState(q.up(), fleurs[c.w.rand.nextInt(fleurs.length)].getDefaultState(), 3);
				c.ajouter(SortEntity.CERCLE, new Vector3d(b.getX() + 0.5, b.getY() + 0.05, b.getZ() + 0.5), 10F, 80);
				c.son(SoundEvents.ENTITY_RAVAGER_ROAR, v, 1F, 0.4F);
				c.son(SoundEvents.BLOCK_WOOD_BREAK, v, 2F, 0.4F);
				return true;
			}
			default :
				return false;
		}
	}

	// =================================================================== FOUDRE

	static void eclairVisuel(Ctx c, Vector3d a, Vector3d b) {
		SortEntity e = SortEntity.creer(c.w, Sort.TRAIT_ECLAIR, SortEntity.RAYON, a.x, a.y, a.z, 0.25F, 7).lancePar(c.p, c.f);
		e.fin(b);
		c.w.addEntity(e);
	}

	static float choc(Ctx c, LivingEntity t, float base) {
		float d = base * c.f * (t.isWet() ? 2 : 1);
		c.blesser(t, d);
		c.particules(ParticleTypes.ENCHANTED_HIT, t.getPositionVec().add(0, t.getHeight() / 2, 0), 12, 0.3, 0.4, 0.3, 0.3);
		return d;
	}

	private static boolean foudre(Ctx c) {
		Vector3d main = c.oeil().add(c.regard().scale(0.6)).add(0, -0.25, 0);
		if (c.p.isInWater() && c.s != Sort.COURANT && c.s != Sort.SURVOLTE) {
			// la foudre dans l'eau : le lanceur prend aussi le choc
			c.p.attackEntityFrom(net.minecraft.util.DamageSource.MAGIC, 2);
		}
		switch (c.s) {
			case DECHARGE : {
				LivingEntity t = c.cible(6);
				if (t == null)
					return c.echec("La décharge se donne de près : approche-toi.");
				choc(c, t, 7);
				t.addPotionEffect(Sorts.fx(Effects.SLOWNESS, 50, 4));
				c.repousser(t, c.p.getPositionVec(), 0.9, 0.25);
				eclairVisuel(c, main, t.getPositionVec().add(0, t.getHeight() / 2, 0));
				// l'arc saute sur deux créatures proches
				int sauts = 0;
				for (LivingEntity x : c.ennemis(t.getPositionVec(), 4)) {
					if (x == t || sauts >= 2)
						continue;
					eclairVisuel(c, t.getPositionVec().add(0, t.getHeight() / 2, 0), x.getPositionVec().add(0, x.getHeight() / 2, 0));
					choc(c, x, 3);
					sauts++;
				}
				c.particules(ParticleTypes.CRIT, t.getPositionVec().add(0, t.getHeight() / 2, 0), 25, 0.4, 0.5, 0.4, 0.4);
				c.son(SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, t.getPositionVec(), 0.5F, 2F);
				c.son(SoundEvents.ENTITY_GUARDIAN_ATTACK, t.getPositionVec(), 0.6F, 2F);
				return true;
			}
			case COURANT : {
				BlockRayTraceResult r = c.blocVise(24, x -> x.getBlock() instanceof net.minecraft.block.LeverBlock
						|| x.getBlock() instanceof net.minecraft.block.AbstractButtonBlock || x.getBlock() instanceof net.minecraft.block.DoorBlock
						|| x.getBlock() instanceof net.minecraft.block.TrapDoorBlock || x.getBlock() instanceof net.minecraft.block.FenceGateBlock
						|| x.getBlock() instanceof net.minecraft.block.NoteBlock || x.getBlock() instanceof net.minecraft.block.BellBlock);
				if (r == null)
					return c.echec("Vise un levier, un bouton, une porte ou une trappe.");
				BlockState st = c.w.getBlockState(r.getPos());
				Block b = st.getBlock();
				boolean ok = b instanceof net.minecraft.block.LeverBlock || b instanceof net.minecraft.block.AbstractButtonBlock
						|| b instanceof net.minecraft.block.DoorBlock || b instanceof net.minecraft.block.TrapDoorBlock
						|| b instanceof net.minecraft.block.FenceGateBlock || b instanceof net.minecraft.block.NoteBlock
						|| b instanceof net.minecraft.block.BellBlock;
				if (!ok)
					return c.echec("Vise un levier, un bouton, une porte ou une trappe.");
				net.minecraft.util.ActionResultType res = st.onBlockActivated(c.w, c.p, Hand.MAIN_HAND, r);
				if (!res.isSuccessOrConsume() && st.hasProperty(BlockStateProperties.OPEN)) {
					// portes et trappes en fer : le courant les ouvre quand même
					boolean ouvert = !st.get(BlockStateProperties.OPEN);
					if (b instanceof net.minecraft.block.DoorBlock)
						((net.minecraft.block.DoorBlock) b).openDoor(c.w, st, r.getPos(), ouvert);
					else
						c.w.setBlockState(r.getPos(), st.with(BlockStateProperties.OPEN, ouvert), 10);
					c.w.playEvent(null, ouvert ? 1005 : 1011, r.getPos(), 0);
				}
				eclairVisuel(c, main, r.getHitVec());
				c.son(SoundEvents.BLOCK_REDSTONE_TORCH_BURNOUT, r.getHitVec(), 0.5F, 1.8F);
				return true;
			}
			case TRAIT_ECLAIR : {
				LivingEntity t = c.cible(24, x -> Ctx.ennemi(c.p, x));
				Vector3d bout = t != null ? t.getPositionVec().add(0, t.getHeight() / 2, 0) : c.point(24);
				eclairVisuel(c, main, bout);
				if (t != null)
					choc(c, t, 6);
				c.son(SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, bout, 0.8F, 1.6F);
				return true;
			}
			case SURVOLTE : {
				int t = (int) (400 * (c.w.isThundering() ? 2 : 1) * Math.min(1.2F, c.f));
				c.p.addPotionEffect(Sorts.fx(Effects.SPEED, t, 1));
				c.p.addPotionEffect(Sorts.fx(Effects.HASTE, t, 1));
				c.ajouter(SortEntity.AURA, c.p.getPositionVec(), 1.1F, t).suivre(c.p);
				c.son(SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, c.p.getPositionVec(), 0.6F, 2F);
				return true;
			}
			case CHAINE_ECLAIRS : {
				LivingEntity t = c.cible(22, x -> Ctx.ennemi(c.p, x));
				if (t == null)
					return c.echec("Vise un monstre.");
				int max = c.w.isThundering() ? 8 : 4;
				Set<Integer> touches = new HashSet<>();
				chaine(c, main, t, touches, max);
				return true;
			}
			case CHAMP_STATIQUE : {
				int t = (int) (300 * Math.min(1.3F, c.f));
				MagieJoueur.etat(c.p, "statique", t);
				c.ajouter(SortEntity.AURA, c.p.getPositionVec(), 2F, t).suivre(c.p);
				c.son(SoundEvents.BLOCK_BEACON_AMBIENT, c.p.getPositionVec(), 1.5F, 2F);
				return true;
			}
			case ECLAIR_APPELE : {
				BlockRayTraceResult r = c.bloc(48);
				LivingEntity t = c.cible(48);
				Vector3d v = t != null ? t.getPositionVec() : r != null ? r.getHitVec() : null;
				if (v == null)
					return c.echec("Vise un endroit ou une créature.");
				BlockPos b = new BlockPos(v);
				if (!c.w.canSeeSky(b.up()) && !c.w.canSeeSky(b))
					return c.echec("La foudre ne tombe qu'à ciel ouvert.");
				LightningBoltEntity bolt = EntityType.LIGHTNING_BOLT.create(c.w);
				if (bolt == null)
					return false;
				bolt.moveForced(v.x, v.y, v.z);
				bolt.getPersistentData().putBoolean("lemope_sort", true);
				c.w.addEntity(bolt);
				// pas d'incendie : on éteint les flammes de l'éclair juste après
				MagieMonde.plusTard(4, () -> {
					for (BlockPos q : BlockPos.getAllInBoxMutable(b.add(-2, -2, -2), b.add(2, 3, 2)))
						if (c.w.getBlockState(q).getBlock() instanceof AbstractFireBlock)
							c.w.removeBlock(q, false);
				});
				return true;
			}
			case BOULE_FOUDRE : {
				SortEntity e = c.ajouter(SortEntity.ORBE, c.oeil().add(c.regard().scale(1.5)), 1.1F, (int) (140 * c.f));
				e.vitesse(c.regard().scale(0.32));
				c.son(SoundEvents.BLOCK_BEACON_ACTIVATE, c.oeil(), 1F, 2F);
				return true;
			}
			case PAS_ECLAIR : {
				Vector3d dir = c.regard();
				Vector3d depart = c.p.getPositionVec();
				double max = 15 * Math.min(1.3, c.f);
				double d = 0;
				for (double s = 0.5; s <= max; s += 0.5) {
					BlockPos q = new BlockPos(depart.add(dir.scale(s)));
					if (!c.w.getBlockState(q).getCollisionShape(c.w, q).isEmpty() || !c.w.getBlockState(q.up()).getCollisionShape(c.w, q.up()).isEmpty())
						break;
					d = s;
				}
				if (d < 2)
					return c.echec("Pas de place devant toi.");
				Vector3d arrivee = depart.add(dir.scale(d));
				AxisAlignedBB chemin = new AxisAlignedBB(depart, arrivee).grow(1.2);
				for (LivingEntity m : c.w.getEntitiesWithinAABB(LivingEntity.class, chemin, x -> Ctx.ennemi(c.p, x)))
					choc(c, m, 6);
				eclairVisuel(c, depart.add(0, 1, 0), arrivee.add(0, 1, 0));
				c.p.setPositionAndUpdate(arrivee.x, arrivee.y, arrivee.z);
				c.p.fallDistance = 0;
				MagieJoueur.etat(c.p, "sans_chute", 60);
				c.son(SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, arrivee, 1F, 1.4F);
				return true;
			}
			case COLERE_DIEU_DRAGON : {
				if (c.w.getDimensionType().hasSkyLight() && !c.w.getDimensionType().isUltrawarm())
					Commandes.meteo(c.w, "weather thunder 2400");
				Vector3d centre = c.p.getPositionVec();
				c.ajouter(SortEntity.CERCLE, centre.add(0, 0.05, 0), 24F, 120);
				for (int i = 0; i < 12; i++)
					MagieMonde.plusTard(15 + i * 8, () -> {
						if (!c.p.isAlive())
							return;
						List<LivingEntity> l = c.ennemis(centre, 24);
						Vector3d v = !l.isEmpty() ? l.get(c.w.rand.nextInt(l.size())).getPositionVec()
								: centre.add((c.w.rand.nextDouble() - 0.5) * 30, 0, (c.w.rand.nextDouble() - 0.5) * 30);
						LightningBoltEntity bolt = EntityType.LIGHTNING_BOLT.create(c.w);
						if (bolt != null) {
							bolt.moveForced(v.x, v.y, v.z);
							bolt.setEffectOnly(true);
							bolt.getPersistentData().putBoolean("lemope_sort", true);
							c.w.addEntity(bolt);
						}
						for (LivingEntity m : c.w.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(v, v).grow(2.5), x -> Ctx.ennemi(c.p, x))) {
							c.blesser(m, 12 * c.f);
							m.setFire(3);
						}
					});
				c.son(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, centre, 1.5F, 0.8F);
				c.son(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, centre, 2F, 0.6F);
				return true;
			}
			default :
				return false;
		}
	}

	/** Un saut de la chaîne d'éclairs, puis le suivant 3 ticks plus tard. */
	private static void chaine(Ctx c, Vector3d depuis, LivingEntity t, Set<Integer> touches, int reste) {
		touches.add(t.getEntityId());
		Vector3d centre = t.getPositionVec().add(0, t.getHeight() / 2, 0);
		eclairVisuel(c, depuis, centre);
		choc(c, t, 6);
		c.son(SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, centre, 0.6F, 1.8F);
		if (reste <= 1)
			return;
		MagieMonde.plusTard(3, () -> {
			LivingEntity suivant = null;
			double mieux = 64;
			for (LivingEntity m : c.ennemis(centre, 7)) {
				double d = m.getDistanceSq(centre);
				if (!touches.contains(m.getEntityId()) && d < mieux) {
					mieux = d;
					suivant = m;
				}
			}
			if (suivant != null)
				chaine(c, centre, suivant, touches, reste - 1);
		});
	}

	// =================================================================== GLACE

	/** Une coque de glace autour d'une créature (Prison de givre, Souffle glacial). */
	static void coque(Ctx c, LivingEntity t, int ticks) {
		AxisAlignedBB bb = t.getBoundingBox();
		BlockPos a = new BlockPos(bb.minX - 1, bb.minY, bb.minZ - 1), b = new BlockPos(bb.maxX + 1, bb.maxY + 1, bb.maxZ + 1);
		BlockState glace = Blocks.PACKED_ICE.getDefaultState();
		for (BlockPos q : BlockPos.getAllInBoxMutable(a, b)) {
			boolean bord = q.getX() == a.getX() || q.getX() == b.getX() || q.getZ() == a.getZ() || q.getZ() == b.getZ() || q.getY() == b.getY();
			if (bord)
				MagieMonde.poser(c.w, q.toImmutable(), glace, ticks);
		}
		t.addPotionEffect(Sorts.fx(Effects.SLOWNESS, ticks, 9));
		t.addPotionEffect(Sorts.fx(Effects.MINING_FATIGUE, ticks, 2));
		if (t instanceof MobEntity && !t.getPersistentData().contains("lemope_fige")) {
			t.getPersistentData().putBoolean("lemope_fige_avant", ((MobEntity) t).isAIDisabled());
			((MobEntity) t).setNoAI(true);
			t.getPersistentData().putLong("lemope_fige", c.w.getGameTime() + ticks);
		}
		t.setMotion(0, 0, 0);
		t.velocityChanged = true;
		c.particules(ParticleTypes.ITEM_SNOWBALL, t.getPositionVec().add(0, t.getHeight() / 2, 0), 30, 0.5, 0.6, 0.5, 0.1);
		c.son(SoundEvents.BLOCK_GLASS_PLACE, t.getPositionVec(), 1F, 0.6F);
	}

	private static boolean glace(Ctx c) {
		switch (c.s) {
			case ECLAT_GIVRE : {
				SortEntity e = c.ajouter(SortEntity.ORBE, c.oeil().add(c.regard().scale(1)), 0.45F, 60);
				e.vitesse(c.regard().scale(1.5));
				e.bloc(Blocks.PACKED_ICE.getDefaultState());
				c.son(SoundEvents.ENTITY_SNOWBALL_THROW, c.oeil(), 1F, 0.6F);
				c.son(SoundEvents.BLOCK_GLASS_BREAK, c.oeil(), 0.4F, 1.8F);
				return true;
			}
			case PAS_GELE : {
				int t = (int) (600 * c.f);
				MagieJoueur.etat(c.p, "pas_gele", t);
				FrostWalkerEnchantment.freezeNearby(c.p, c.w, c.p.getPosition(), 2);
				c.ajouter(SortEntity.AURA, c.p.getPositionVec(), 1F, 40).suivre(c.p);
				c.son(SoundEvents.BLOCK_GLASS_PLACE, c.p.getPositionVec(), 1F, 1.5F);
				return true;
			}
			case PATINOIRE : {
				BlockRayTraceResult r = c.bloc(20);
				if (r == null)
					return c.echec("Vise le sol.");
				BlockPos b = r.getPos();
				int n = 0, ray = c.f >= 1.3F ? 4 : 3;
				for (BlockPos q : BlockPos.getAllInBoxMutable(b.add(-ray, -1, -ray), b.add(ray, 1, ray))) {
					if (q.distanceSq(b) > ray * ray + 1 || !c.w.isAirBlock(q.up()))
						continue;
					if (c.w.getFluidState(q).isTagged(FluidTags.WATER) && c.w.getFluidState(q).isSource()) {
						if (MagieMonde.poser(c.w, q.toImmutable(), Blocks.ICE.getDefaultState(), 200, true) || pose(c, q, Blocks.ICE))
							n++;
					} else if (MagieMonde.poser(c.w, q.toImmutable(), Blocks.PACKED_ICE.getDefaultState(), (int) (200 * c.f), true))
						n++;
				}
				if (n == 0)
					return c.echec("Vise un sol de terre, d'herbe, de pierre ou de sable.");
				for (LivingEntity m : c.ennemis(new Vector3d(b.getX(), b.getY() + 1, b.getZ()), ray + 1))
					m.addPotionEffect(Sorts.fx(Effects.SLOWNESS, 100, 1));
				c.son(SoundEvents.BLOCK_GLASS_PLACE, new Vector3d(b.getX(), b.getY(), b.getZ()), 1.5F, 0.6F);
				return true;
			}
			case PRISON_GIVRE : {
				LivingEntity t = c.cible(22, x -> Ctx.ennemi(c.p, x));
				if (t == null)
					return c.echec("Vise un monstre.");
				if (t.getWidth() > 2.5F || t.getHeight() > 4F)
					return c.echec("Cette créature est trop grande pour la prison.");
				int d = (int) (100 * c.f * (t.isWet() ? 2 : 1));
				coque(c, t, d);
				c.blesser(t, 4);
				return true;
			}
			case STALACTITES : {
				BlockRayTraceResult r = c.bloc(32);
				if (r == null)
					return c.echec("Vise le sol.");
				BlockPos b = r.getPos();
				boolean grotte = !c.w.canSeeSky(b.up());
				int n = (int) ((grotte ? 12 : 8) * c.f);
				c.ajouter(SortEntity.CERCLE, new Vector3d(b.getX() + 0.5, b.getY() + 1.02, b.getZ() + 0.5), 4F, 40);
				for (int i = 0; i < n; i++) {
					final int k = i;
					MagieMonde.plusTard(2 + i * 2, () -> {
						Vector3d cible = new Vector3d(b.getX() + 0.5 + (c.w.rand.nextDouble() - 0.5) * 8, b.getY() + 1, b.getZ() + 0.5
								+ (c.w.rand.nextDouble() - 0.5) * 8);
						double h = 10;
						for (int y = 1; y < 10; y++)
							if (!c.w.isAirBlock(new BlockPos(cible.x, cible.y + y, cible.z))) {
								h = y - 0.5;
								break;
							}
						SortEntity e = SortEntity.creer(c.w, Sort.STALACTITES, SortEntity.ORBE, cible.x, cible.y + h, cible.z, 0.5F, 40).lancePar(c.p,
								c.f);
						e.bloc(Blocks.PACKED_ICE.getDefaultState());
						e.vitesse(new Vector3d(0, -0.9, 0));
						e.compteur = k;
						c.w.addEntity(e);
					});
				}
				c.son(SoundEvents.BLOCK_GLASS_BREAK, new Vector3d(b.getX(), b.getY() + 6, b.getZ()), 1.5F, 0.5F);
				return true;
			}
			case ARMURE_GIVRE : {
				int t = (int) (600 * c.f);
				c.p.addPotionEffect(Sorts.fx(Effects.ABSORPTION, t, 1));
				MagieJoueur.etat(c.p, "armure_givre", t);
				c.ajouter(SortEntity.AURA, c.p.getPositionVec(), 1.2F, t).suivre(c.p).bloc(Blocks.PACKED_ICE.getDefaultState());
				c.son(SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, c.p.getPositionVec(), 1F, 0.6F);
				c.son(SoundEvents.BLOCK_GLASS_PLACE, c.p.getPositionVec(), 1F, 1.2F);
				return true;
			}
			case BLIZZARD : {
				BlockRayTraceResult r = c.bloc(32);
				Vector3d v = r != null ? r.getHitVec() : c.p.getPositionVec();
				SortEntity e = c.ajouter(SortEntity.CERCLE, v.add(0, 0.05, 0), 8F, (int) (160 * c.f));
				e.compteur = 0;
				c.ajouter(SortEntity.COLONNE, v, 8F, (int) (160 * c.f)).compteur = 0;
				c.son(SoundEvents.WEATHER_RAIN_ABOVE, v, 2F, 0.4F);
				c.son(SoundEvents.ENTITY_POLAR_BEAR_WARNING, v, 0.8F, 0.6F);
				return true;
			}
			case SENTINELLE_GIVRE : {
				BlockRayTraceResult r = c.bloc(16);
				Vector3d v = r != null ? r.getHitVec() : c.p.getPositionVec().add(c.regard().scale(3));
				BlockPos b = c.surSol(new BlockPos(v).up(), 6);
				if (b == null)
					return c.echec("Pas de place pour la sentinelle.");
				SortEntity e = c.ajouter(SortEntity.CREATURE, new Vector3d(b.getX() + 0.5, b.getY(), b.getZ() + 0.5), 1F, (int) (1200 * c.f));
				e.bloc(Blocks.SNOW_BLOCK.getDefaultState());
				e.rotationYaw = c.p.rotationYaw + 180;
				c.son(SoundEvents.ENTITY_SNOW_GOLEM_AMBIENT, v, 1.5F, 0.6F);
				c.son(SoundEvents.BLOCK_SNOW_PLACE, v, 1.5F, 0.6F);
				return true;
			}
			case SOUFFLE_GLACIAL : {
				Vector3d o = c.oeil(), dir = c.regard();
				double portee = 9 * Math.min(1.3, c.f);
				SortEntity e = c.ajouter(SortEntity.SOUFFLE, c.p.getPositionVec(), (float) portee, 25);
				e.suivre(c.p);
				e.compteur = -1;
				// l'eau gèle (glace qui fond toute seule), la lave devient obsidienne
				for (double s = 1; s <= portee; s += 1) {
					Vector3d q = o.add(dir.scale(s));
					double ray = s * 0.35;
					BlockPos qb = new BlockPos(q);
					for (BlockPos x : BlockPos.getAllInBoxMutable(qb.add(-ray, -ray - 1, -ray), qb.add(ray, ray, ray))) {
						if (c.w.getFluidState(x).isTagged(FluidTags.WATER) && c.w.getFluidState(x).isSource() && c.w.isAirBlock(x.up()))
							c.w.setBlockState(x, Blocks.FROSTED_ICE.getDefaultState(), 3);
						else if (c.w.getFluidState(x).isTagged(FluidTags.LAVA))
							c.w.setBlockState(x, c.w.getFluidState(x).isSource() ? Blocks.OBSIDIAN.getDefaultState() : Blocks.COBBLESTONE.getDefaultState(), 3);
					}
				}
				for (LivingEntity m : c.w.getEntitiesWithinAABB(LivingEntity.class, c.p.getBoundingBox().grow(portee), x -> Ctx.ennemi(c.p, x))) {
					Vector3d v = m.getPositionVec().add(0, m.getHeight() / 2, 0).subtract(o);
					if (v.length() > portee || v.normalize().dotProduct(dir) < 0.75)
						continue;
					c.blesser(m, 8 * c.f);
					if (m.getWidth() <= 2.5F && m.getHeight() <= 4F)
						coque(c, m, (int) (80 * c.f));
					else
						m.addPotionEffect(Sorts.fx(Effects.SLOWNESS, 100, 3));
				}
				c.son(SoundEvents.ENTITY_ENDER_DRAGON_SHOOT, o, 1F, 0.6F);
				c.son(SoundEvents.BLOCK_GLASS_BREAK, o, 1F, 0.5F);
				return true;
			}
			case ERE_GLACIAIRE : {
				Vector3d centre = c.p.getPositionVec();
				int t = (int) (1200 * Math.min(1.5F, c.f));
				SortEntity e = c.ajouter(SortEntity.CERCLE, centre.add(0, 0.05, 0), 32F, t);
				e.compteur = 0;
				c.ajouter(SortEntity.COLONNE, centre, 30F, t).compteur = 0;
				BlockPos o = c.p.getPosition();
				int poses = 0;
				for (int dx = -24; dx <= 24 && poses < 900; dx++)
					for (int dz = -24; dz <= 24 && poses < 900; dz++) {
						if (dx * dx + dz * dz > 576)
							continue;
						BlockPos q = c.surSol(o.add(dx, 4, dz), 10);
						if (q == null)
							continue;
						if (c.w.getFluidState(q.down()).isTagged(FluidTags.WATER)) {
							if (MagieMonde.poser(c.w, q.down(), Blocks.ICE.getDefaultState(), t, true) || pose(c, q.down(), Blocks.ICE))
								poses++;
						} else if (c.w.getBlockState(q.down()).isSolid() && MagieMonde.poser(c.w, q, Blocks.SNOW.getDefaultState(), t + c.w.rand.nextInt(100)))
							poses++;
					}
				// l'esprit du Grand Yéti frappe le sol
				MagieMonde.plusTard(30, () -> {
					SortEntity y = SortEntity.creer(c.w, Sort.ERE_GLACIAIRE, SortEntity.CREATURE, centre.x, centre.y, centre.z, 2.4F, 60).lancePar(c.p, c.f);
					y.bloc(Blocks.SNOW_BLOCK.getDefaultState());
					y.rotationYaw = c.p.rotationYaw;
					c.w.addEntity(y);
				});
				MagieMonde.plusTard(45, () -> {
					for (LivingEntity m : c.ennemis(centre, 10)) {
						c.blesser(m, 15 * c.f);
						c.repousser(m, centre, 1.8, 0.7);
						m.addPotionEffect(Sorts.fx(Effects.SLOWNESS, 200, 3));
					}
					c.w.spawnParticle(ParticleTypes.EXPLOSION_EMITTER, centre.x, centre.y + 0.5, centre.z, 1, 0, 0, 0, 0);
					c.w.spawnParticle(ParticleTypes.ITEM_SNOWBALL, centre.x, centre.y + 1, centre.z, 200, 6, 1, 6, 0.3);
					c.w.playSound(null, centre.x, centre.y, centre.z, SoundEvents.ENTITY_RAVAGER_ROAR, net.minecraft.util.SoundCategory.PLAYERS, 2F, 0.4F);
					c.w.playSound(null, centre.x, centre.y, centre.z, SoundEvents.ENTITY_GENERIC_EXPLODE, net.minecraft.util.SoundCategory.PLAYERS, 2F, 0.6F);
				});
				c.son(SoundEvents.ENTITY_POLAR_BEAR_WARNING, centre, 2F, 0.4F);
				c.son(SoundEvents.WEATHER_RAIN_ABOVE, centre, 2F, 0.3F);
				return true;
			}
			default :
				return false;
		}
	}

	/** La glace sur une source d'eau (l'eau d'origine reviendra : la glace temporaire redevient de l'eau). */
	private static boolean pose(Ctx c, BlockPos q, Block b) {
		return false;
	}
}
