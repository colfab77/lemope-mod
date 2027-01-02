package net.mcreator.lemopemod.magie;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectType;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.item.crafting.FurnaceRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.Inventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.block.TNTBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

import java.util.Optional;
import java.util.ArrayList;

/** Feu, Obscur, Lumière. */
public final class Sorts2 {
	private Sorts2() {
	}

	static boolean lancer(Ctx c) {
		switch (c.s.element) {
			case FEU :
				return feu(c);
			case OBSCUR :
				return obscur(c);
			default :
				return lumiere(c);
		}
	}

	/** Un vol libre pendant un moment (Ouragan, Ailes de lumière). Rendu à la fin, même au mode créatif. */
	static void donnerVol(ServerPlayerEntity p, int ticks) {
		if (!p.abilities.allowFlying) {
			MagieJoueur.donnees(p).putBoolean("vol", true);
			p.abilities.allowFlying = true;
		}
		p.abilities.isFlying = true;
		p.sendPlayerAbilities();
		MagieJoueur.etat(p, "vol", ticks);
		MagieJoueur.etat(p, "sans_chute", ticks + 200);
	}

	static boolean mortVivant(LivingEntity e) {
		return e.isEntityUndead() || e.getCreatureAttribute() == CreatureAttribute.UNDEAD;
	}

	// =================================================================== FEU

	private static boolean feu(Ctx c) {
		switch (c.s) {
			case ETINCELLE : {
				LivingEntity t = c.cible(20);
				if (t != null) {
					t.setFire((int) (3 * c.f));
					c.blesser(t, 2 * c.f);
					c.ajouter(SortEntity.RAYON, c.oeil().add(c.regard().scale(0.5)).add(0, -0.2, 0), 0.12F, 5)
							.fin(t.getPositionVec().add(0, t.getHeight() / 2, 0));
					c.particules(ParticleTypes.FLAME, t.getPositionVec().add(0, t.getHeight() / 2, 0), 15, 0.3, 0.4, 0.3, 0.03);
					c.son(SoundEvents.ITEM_FLINTANDSTEEL_USE, t.getPositionVec(), 1F, 1.2F);
					return true;
				}
				BlockRayTraceResult r = c.bloc(20);
				if (r == null)
					return c.echec("Vise un feu de camp, de la TNT, un portail, ou une créature.");
				BlockPos b = r.getPos();
				BlockState st = c.w.getBlockState(b);
				Vector3d v = r.getHitVec();
				c.ajouter(SortEntity.RAYON, c.oeil().add(c.regard().scale(0.5)).add(0, -0.2, 0), 0.12F, 5).fin(v);
				c.particules(ParticleTypes.FLAME, v, 15, 0.2, 0.2, 0.2, 0.03);
				c.son(SoundEvents.ITEM_FLINTANDSTEEL_USE, v, 1F, 1.2F);
				if ((st.getBlock() == Blocks.CAMPFIRE || st.getBlock() == Blocks.SOUL_CAMPFIRE) && st.hasProperty(BlockStateProperties.LIT)
						&& !st.get(BlockStateProperties.LIT) && !st.get(BlockStateProperties.WATERLOGGED)) {
					c.w.setBlockState(b, st.with(BlockStateProperties.LIT, true), 11);
					return true;
				}
				if (st.getBlock() instanceof TNTBlock) {
					st.catchFire(c.w, b, r.getFace(), c.p);
					c.w.removeBlock(b, false);
					return true;
				}
				BlockPos dessus = b.offset(r.getFace());
				Block sb = st.getBlock();
				if ((sb == Blocks.OBSIDIAN || sb == Blocks.NETHERRACK || sb == Blocks.SOUL_SAND || sb == Blocks.SOUL_SOIL || sb == Blocks.MAGMA_BLOCK)
						&& c.w.isAirBlock(dessus)) {
					c.w.setBlockState(dessus, net.minecraft.block.AbstractFireBlock.getFireForPlacement(c.w, dessus), 11);
					return true;
				}
				return true;
			}
			case TRAIT_FLAMME : {
				SortEntity e = c.ajouter(SortEntity.ORBE, c.oeil().add(c.regard().scale(1)), 0.5F, 60);
				e.vitesse(c.regard().scale(1.4));
				c.son(SoundEvents.ENTITY_BLAZE_SHOOT, c.oeil(), 0.8F, 1.2F);
				return true;
			}
			case CHALEUR : {
				int r = 4, fondus = 0;
				BlockPos o = c.p.getPosition();
				for (BlockPos q : BlockPos.getAllInBoxMutable(o.add(-r, -2, -r), o.add(r, 2, r))) {
					Block b = c.w.getBlockState(q).getBlock();
					if (b == Blocks.SNOW) {
						c.w.removeBlock(q, false);
						fondus++;
					} else if (b == Blocks.ICE || b == Blocks.FROSTED_ICE) {
						c.w.setBlockState(q, Blocks.WATER.getDefaultState(), 3);
						fondus++;
					} else if (b == Blocks.SNOW_BLOCK && !MagieMonde.estTemporaire(c.w, q)) {
						// la neige en bloc d'un sort fond aussi ; celle du monde reste (ce peut être une construction)
					}
				}
				int t = (int) (3600 * c.f);
				MagieJoueur.etat(c.p, "chaleur", t);
				c.p.extinguish();
				c.ajouter(SortEntity.AURA, c.p.getPositionVec(), 1F, t).suivre(c.p);
				c.particules(ParticleTypes.FLAME, c.p.getPositionVec().add(0, 1, 0), 60, 0.6, 0.9, 0.6, 0.06);
				c.particules(ParticleTypes.LAVA, c.p.getPositionVec().add(0, 0.5, 0), 12, 0.6, 0.3, 0.6, 0);
				for (LivingEntity m : c.ennemis(c.p.getPositionVec(), 4)) {
					m.setFire(4);
					c.repousser(m, c.p.getPositionVec(), 0.6, 0.2);
				}
				c.son(SoundEvents.BLOCK_FIRE_AMBIENT, c.p.getPositionVec(), 1.5F, 1F);
				if (fondus > 0)
					c.son(SoundEvents.BLOCK_FIRE_EXTINGUISH, c.p.getPositionVec(), 0.6F, 1.5F);
				return true;
			}
			case MUR_FLAMMES : {
				Vector3d dir = new Vector3d(c.regard().x, 0, c.regard().z).normalize();
				BlockRayTraceResult r = c.bloc(12);
				Vector3d v = r != null && r.getHitVec().distanceTo(c.p.getPositionVec()) > 2 ? r.getHitVec() : c.p.getPositionVec().add(dir.scale(4));
				BlockPos b = c.surSol(new BlockPos(v).up(), 6);
				if (b != null)
					v = new Vector3d(v.x, b.getY(), v.z);
				SortEntity e = c.ajouter(SortEntity.NAPPE, v, 7F, (int) (200 * Math.min(1.3F, c.f)));
				e.rotationYaw = c.p.rotationYaw;
				e.compteur = 1; // reste sur place
				c.son(SoundEvents.ENTITY_BLAZE_SHOOT, v, 1.2F, 0.6F);
				c.son(SoundEvents.BLOCK_FIRE_AMBIENT, v, 2F, 0.8F);
				return true;
			}
			case FORGE_ARDENTE : {
				ItemStack main = c.p.getHeldItemMainhand();
				if (main.isEmpty())
					return c.echec("Tiens en main ce que tu veux cuire.");
				Optional<FurnaceRecipe> rec = c.w.getRecipeManager().getRecipe(IRecipeType.SMELTING, new Inventory(main), c.w);
				if (!rec.isPresent())
					return c.echec("Ça ne se cuit pas.");
				ItemStack res = rec.get().getRecipeOutput().copy();
				int n = Math.min(main.getCount(), (int) (8 * Math.min(1.5F, c.f)));
				main.shrink(n);
				res.setCount(res.getCount() * n);
				if (!c.p.inventory.addItemStackToInventory(res))
					c.p.dropItem(res, false);
				c.p.giveExperiencePoints(Math.max(1, Math.round(rec.get().getExperience() * n)));
				Vector3d m = c.oeil().add(c.regard().scale(0.6));
				c.particules(ParticleTypes.FLAME, m, 30, 0.2, 0.2, 0.2, 0.04);
				c.particules(ParticleTypes.LARGE_SMOKE, m, 8, 0.2, 0.2, 0.2, 0.02);
				c.son(SoundEvents.BLOCK_FURNACE_FIRE_CRACKLE, m, 1.5F, 1F);
				c.son(SoundEvents.ITEM_FIRECHARGE_USE, m, 0.6F, 1.2F);
				return true;
			}
			case PEAU_BRAISE : {
				int t = (int) (600 * c.f);
				c.p.addPotionEffect(Sorts.fx(Effects.FIRE_RESISTANCE, t, 0));
				MagieJoueur.etat(c.p, "braise", t);
				c.ajouter(SortEntity.AURA, c.p.getPositionVec(), 1.2F, t).suivre(c.p);
				c.son(SoundEvents.ENTITY_BLAZE_AMBIENT, c.p.getPositionVec(), 1F, 0.8F);
				return true;
			}
			case SOUFFLE_DRAGON : {
				SortEntity e = c.ajouter(SortEntity.SOUFFLE, c.p.getPositionVec(), 14F * Math.min(1.3F, c.f), 70);
				e.suivre(c.p);
				c.son(SoundEvents.ENTITY_ENDER_DRAGON_SHOOT, c.oeil(), 1F, 1.2F);
				return true;
			}
			case METEORE : {
				BlockRayTraceResult r = c.bloc(48);
				if (r == null)
					return c.echec("Vise le sol, sous le ciel.");
				BlockPos b = r.getPos();
				if (!c.w.canSeeSky(b.up()))
					return c.echec("Il faut viser un endroit à ciel ouvert.");
				meteore(c, new Vector3d(b.getX() + 0.5, b.getY() + 1, b.getZ() + 0.5), 1.3F);
				c.son(SoundEvents.ENTITY_WITHER_SHOOT, c.oeil(), 1F, 0.5F);
				return true;
			}
			case PHENIX : {
				int t = 6000;
				MagieJoueur.etat(c.p, "phenix", t);
				c.ajouter(SortEntity.AILES, c.p.getPositionVec(), 1.8F, 60).suivre(c.p);
				c.particules(ParticleTypes.FLAME, c.p.getPositionVec().add(0, 1, 0), 60, 0.6, 1, 0.6, 0.05);
				c.son(SoundEvents.ENTITY_BLAZE_SHOOT, c.p.getPositionVec(), 1F, 0.6F);
				c.son(SoundEvents.BLOCK_BEACON_POWER_SELECT, c.p.getPositionVec(), 1F, 1.4F);
				c.p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Le phénix veille sur toi pendant 5 minutes."), true);
				return true;
			}
			case COEUR_VOLCAN : {
				Vector3d centre = c.p.getPositionVec();
				c.p.addPotionEffect(Sorts.fx(Effects.FIRE_RESISTANCE, 600, 0));
				SortEntity e = c.ajouter(SortEntity.CERCLE, centre.add(0, 0.05, 0), 15F, 220);
				e.compteur = 0;
				// le sol devient magma un moment, sauf sous le lanceur
				BlockPos o = c.p.getPosition();
				int poses = 0;
				for (int dx = -9; dx <= 9; dx++)
					for (int dz = -9; dz <= 9; dz++) {
						if (dx * dx + dz * dz > 81 || dx * dx + dz * dz < 5 || c.w.rand.nextInt(3) == 0 || poses > 220)
							continue;
						BlockPos q = c.surSol(o.add(dx, 2, dz), 6);
						if (q != null && MagieMonde.poser(c.w, q.down(), Blocks.MAGMA_BLOCK.getDefaultState(), 300 + c.w.rand.nextInt(60), true))
							poses++;
					}
				// 14 météores en 10 secondes, sur les ennemis d'abord
				for (int i = 0; i < 14; i++) {
					MagieMonde.plusTard(10 + i * 14, () -> {
						if (!c.p.isAlive())
							return;
						java.util.List<LivingEntity> l = c.ennemis(centre, 16);
						Vector3d v;
						if (!l.isEmpty() && c.w.rand.nextInt(3) != 0)
							v = l.get(c.w.rand.nextInt(l.size())).getPositionVec();
						else
							v = centre.add((c.w.rand.nextDouble() - 0.5) * 28, 0, (c.w.rand.nextDouble() - 0.5) * 28);
						BlockPos q = c.surSol(new BlockPos(v).up(3), 10);
						if (q != null)
							meteore(c, new Vector3d(q.getX() + 0.5, q.getY(), q.getZ() + 0.5), 1F);
					});
				}
				c.son(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, centre, 1.5F, 0.5F);
				c.son(SoundEvents.BLOCK_LAVA_POP, centre, 2F, 0.5F);
				return true;
			}
			default :
				return false;
		}
	}

	/** Un météore qui tombe du ciel sur ce point. */
	static void meteore(Ctx c, Vector3d cible, float taille) {
		Vector3d depart = cible.add(-6 + c.w.rand.nextDouble() * 4, 26, -6 + c.w.rand.nextDouble() * 4);
		SortEntity e = SortEntity.creer(c.w, Sort.METEORE, SortEntity.ORBE, depart.x, depart.y, depart.z, taille, 100).lancePar(c.p, c.f);
		e.vitesse(cible.subtract(depart).normalize().scale(1.1));
		c.w.addEntity(e);
	}

	// =================================================================== OBSCUR

	private static int lumiere(World w, BlockPos p) {
		return w.getLight(p);
	}

	private static boolean obscur(Ctx c) {
		BlockPos ici = c.p.getPosition().up();
		switch (c.s) {
			case VOILE_OMBRE : {
				if (lumiere(c.w, ici) > 7 && MagieJoueur.etat(c.p, "eclipse") <= 0)
					return c.echec("Trop de lumière ici : cherche l'ombre (lumière 7 ou moins).");
				int t = (int) (300 * c.f);
				c.p.addPotionEffect(Sorts.fx(Effects.INVISIBILITY, t, 0));
				MagieJoueur.etat(c.p, "voile", t);
				perdreCible(c, c.p.getPositionVec(), 24);
				c.particules(ParticleTypes.LARGE_SMOKE, c.p.getPositionVec().add(0, 1, 0), 30, 0.4, 0.8, 0.4, 0.02);
				c.particules(ParticleTypes.SQUID_INK, c.p.getPositionVec().add(0, 1, 0), 20, 0.4, 0.8, 0.4, 0.02);
				c.son(SoundEvents.ENTITY_ILLUSIONER_MIRROR_MOVE, c.p.getPositionVec(), 1F, 0.7F);
				return true;
			}
			case SOUFFLE_TORCHE : {
				int r = 8, n = 0;
				BlockPos o = c.p.getPosition();
				for (BlockPos q : BlockPos.getAllInBoxMutable(o.add(-r, -4, -r), o.add(r, 4, r))) {
					BlockState st = c.w.getBlockState(q);
					Block b = st.getBlock();
					if (b == Blocks.TORCH || b == Blocks.WALL_TORCH || b == Blocks.SOUL_TORCH || b == Blocks.SOUL_WALL_TORCH || b == Blocks.LANTERN
							|| b == Blocks.SOUL_LANTERN) {
						if (pousser(c.w, q.toImmutable(), st, Blocks.AIR.getDefaultState(), 600))
							n++;
					} else if ((b == Blocks.CAMPFIRE || b == Blocks.SOUL_CAMPFIRE) && st.get(BlockStateProperties.LIT)) {
						if (pousser(c.w, q.toImmutable(), st, st.with(BlockStateProperties.LIT, false), 600))
							n++;
					}
				}
				c.particules(ParticleTypes.LARGE_SMOKE, c.p.getPositionVec().add(0, 1, 0), 40, r / 2.0, 1, r / 2.0, 0.02);
				c.son(SoundEvents.BLOCK_FIRE_EXTINGUISH, c.p.getPositionVec(), 1F, 0.6F);
				c.p.sendStatusMessage(new StringTextComponent(TextFormatting.DARK_PURPLE + "" + n + " lumière(s) soufflée(s) pour 30 secondes."), true);
				return true;
			}
			case YEUX_NUIT : {
				c.p.addPotionEffect(Sorts.fx(Effects.NIGHT_VISION, (int) (1200 * c.f), 0));
				for (LivingEntity m : c.ennemis(c.p.getPositionVec(), 24 * Math.min(1.3F, c.f)))
					if (net.mcreator.lemopemod.village.Alerte.menace(m))
						m.addPotionEffect(new EffectInstance(Effects.GLOWING, 300, 0, false, false));
				c.particules(ParticleTypes.SQUID_INK, c.oeil(), 10, 0.2, 0.1, 0.2, 0.01);
				c.son(SoundEvents.ENTITY_PHANTOM_AMBIENT, c.p.getPositionVec(), 0.6F, 1.5F);
				return true;
			}
			case PAS_OMBRE : {
				LivingEntity t = c.cible(28);
				if (t == null)
					return c.echec("Vise une créature.");
				if (lumiere(c.w, ici) > 7 && lumiere(c.w, t.getPosition().up()) > 7 && MagieJoueur.etat(c.p, "eclipse") <= 0)
					return c.echec("Il faut que toi ou ta cible soyez dans l'ombre.");
				if (MagieJoueur.etat(c.p, "sanctuaire_bloque") > 0)
					return c.echec("Une lumière sacrée bloque les ombres ici.");
				Vector3d dos = t.getLookVec();
				dos = new Vector3d(dos.x, 0, dos.z);
				if (dos.lengthSquared() < 1e-3)
					dos = c.regard();
				Vector3d arrivee = t.getPositionVec().subtract(dos.normalize().scale(t.getWidth() / 2 + 1.2));
				BlockPos b = new BlockPos(arrivee);
				if (!c.w.isAirBlock(b) || !c.w.isAirBlock(b.up()))
					arrivee = t.getPositionVec().add(c.p.getPositionVec().subtract(t.getPositionVec()).normalize().scale(t.getWidth() / 2 + 1.2));
				c.ajouter(SortEntity.CERCLE, c.p.getPositionVec().add(0, 0.05, 0), 1.2F, 20);
				c.particules(ParticleTypes.LARGE_SMOKE, c.p.getPositionVec().add(0, 1, 0), 30, 0.3, 0.8, 0.3, 0.02);
				c.p.setPositionAndUpdate(arrivee.x, t.getPosY(), arrivee.z);
				Vector3d vers = t.getPositionVec().subtract(c.p.getPositionVec());
				float yaw = (float) Math.toDegrees(Math.atan2(-vers.x, vers.z));
				c.p.connection.setPlayerLocation(c.p.getPosX(), c.p.getPosY(), c.p.getPosZ(), yaw, c.p.rotationPitch);
				c.p.addPotionEffect(Sorts.fx(Effects.STRENGTH, 60, 0));
				c.ajouter(SortEntity.CERCLE, c.p.getPositionVec().add(0, 0.05, 0), 1.2F, 20);
				c.particules(ParticleTypes.SQUID_INK, c.p.getPositionVec().add(0, 1, 0), 30, 0.3, 0.8, 0.3, 0.05);
				c.son(SoundEvents.ENTITY_ENDERMAN_TELEPORT, c.p.getPositionVec(), 1F, 0.5F);
				return true;
			}
			case MAINS_OMBRE : {
				BlockRayTraceResult r = c.bloc(24);
				if (r == null)
					return c.echec("Vise le sol.");
				BlockPos b = r.getPos();
				Vector3d v = new Vector3d(b.getX() + 0.5, b.getY() + 1.02, b.getZ() + 0.5);
				c.ajouter(SortEntity.CERCLE, v, 4F, (int) (120 * c.f));
				c.son(SoundEvents.ENTITY_WITHER_AMBIENT, v, 0.6F, 0.6F);
				c.son(SoundEvents.BLOCK_SOUL_SAND_BREAK, v, 1.5F, 0.5F);
				return true;
			}
			case NUIT_NOIRE : {
				float r = 10 * Math.min(1.3F, c.f);
				c.ajouter(SortEntity.BULLE, c.p.getPositionVec(), r, 25).suivre(c.p);
				for (LivingEntity m : c.ennemis(c.p.getPositionVec(), r)) {
					m.addPotionEffect(Sorts.fx(Effects.BLINDNESS, 160, 0));
					m.addPotionEffect(Sorts.fx(Effects.SLOWNESS, 160, 0));
					if (m instanceof MobEntity) {
						((MobEntity) m).setAttackTarget(null);
						((MobEntity) m).getNavigator().clearPath();
					}
				}
				MagieJoueur.etat(c.p, "nuit_noire", 160);
				c.son(SoundEvents.ENTITY_WITHER_SPAWN, c.p.getPositionVec(), 0.4F, 1.6F);
				return true;
			}
			case DOUBLE_OMBRE : {
				// le double apparaît à côté (pas dans la tête du joueur, sinon on ne voit plus rien)
				double ang = Math.toRadians(c.p.rotationYaw);
				Vector3d v = c.p.getPositionVec().add(-Math.cos(ang) * 1.3, 0, -Math.sin(ang) * 1.3);
				int t = (int) (300 * c.f);
				SortEntity e = c.ajouter(SortEntity.CREATURE, v, 1F, t);
				e.rotationYaw = c.p.rotationYaw;
				e.bloc(Blocks.BLACK_CONCRETE.getDefaultState());
				c.p.addPotionEffect(Sorts.fx(Effects.INVISIBILITY, t, 0));
				MagieJoueur.etat(c.p, "voile", t);
				c.p.addPotionEffect(Sorts.fx(Effects.SPEED, 100, 1));
				c.particules(ParticleTypes.SQUID_INK, v.add(0, 1, 0), 40, 0.4, 0.8, 0.4, 0.05);
				c.son(SoundEvents.ENTITY_ILLUSIONER_PREPARE_MIRROR, v, 1F, 0.8F);
				return true;
			}
			case DRAIN_OMBRE : {
				LivingEntity t = c.cible(20, x -> Ctx.ennemi(c.p, x));
				if (t == null)
					return c.echec("Vise un monstre.");
				SortEntity e = c.ajouter(SortEntity.RAYON, c.p.getPositionVec().add(0, 1.2, 0), 0.35F, 60);
				e.suivre(t);
				e.fin(t.getPositionVec().add(0, t.getHeight() / 2, 0));
				c.son(SoundEvents.ENTITY_EVOKER_PREPARE_ATTACK, t.getPositionVec(), 1F, 0.6F);
				return true;
			}
			case APPEL_NUIT :
			case APPEL_AUBE : {
				if (!c.w.getDimensionType().hasSkyLight())
					return c.echec("Il n'y a pas de ciel ici pour répondre.");
				SortEntity e = c.ajouter(SortEntity.CERCLE, c.p.getPositionVec().add(0, 0.05, 0), 3F, 160);
				e.compteur = 0;
				c.ajouter(SortEntity.COLONNE, c.p.getPositionVec(), 1F, 160);
				c.p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Rituel : reste dans le cercle 8 secondes..."), true);
				c.son(SoundEvents.BLOCK_BEACON_AMBIENT, c.p.getPositionVec(), 1.5F, c.s == Sort.APPEL_NUIT ? 0.5F : 1.5F);
				return true;
			}
			case ECLIPSE : {
				int t = (int) (1200 * Math.min(1.5F, c.f));
				MagieJoueur.etat(c.p, "eclipse", t);
				c.p.addPotionEffect(Sorts.fx(Effects.INVISIBILITY, t, 0));
				c.ajouter(SortEntity.CERCLE, c.p.getPositionVec().add(0, 0.05, 0), 20F, t).suivre(c.p);
				MagieReseau.envoyerCiel(c.p, t);
				perdreCible(c, c.p.getPositionVec(), 64);
				c.son(SoundEvents.ENTITY_WITHER_DEATH, c.p.getPositionVec(), 0.6F, 0.5F);
				c.son(SoundEvents.AMBIENT_CAVE, c.p.getPositionVec(), 2F, 0.5F);
				return true;
			}
			default :
				return false;
		}
	}

	/** Les monstres autour oublient le joueur. */
	static void perdreCible(Ctx c, Vector3d v, double r) {
		for (MobEntity m : c.w.getEntitiesWithinAABB(MobEntity.class, new net.minecraft.util.math.AxisAlignedBB(v, v).grow(r)))
			if (m.getAttackTarget() == c.p) {
				m.setAttackTarget(null);
				m.setRevengeTarget(null);
			}
	}

	/** Un bloc changé un moment (torche soufflée) : on passe par les blocs temporaires dans l'autre sens. */
	private static boolean pousser(World w, BlockPos p, BlockState avant, BlockState apres, int ticks) {
		if (MagieMonde.estTemporaire(w, p))
			return false;
		// la torche soufflée est retirée, et remise à l'identique après le délai
		w.setBlockState(p, apres, 2);
		MagieMonde.plusTard(ticks, () -> {
			BlockState ici = w.getBlockState(p);
			if (ici == apres || ici.isAir() && apres.isAir())
				w.setBlockState(p, avant, 3);
		});
		return true;
	}

	// =================================================================== LUMIERE

	private static boolean lumiere(Ctx c) {
		switch (c.s) {
			case APPEL_AUBE :
				return obscur(c);
			case LUEUR : {
				int t = (int) (6000 * Math.min(1.3F, c.f));
				SortEntity e = c.ajouter(SortEntity.ORBE, c.p.getPositionVec().add(0, 2.4, 0), 0.35F, t);
				if (!c.p.isSneaking())
					e.suivre(c.p);
				e.compteur = c.p.isSneaking() ? 1 : 0;
				c.son(SoundEvents.BLOCK_BEACON_POWER_SELECT, c.p.getPositionVec(), 1F, 1.6F);
				return true;
			}
			case SOIN_MINEUR : {
				LivingEntity t = c.cible(16, x -> Ctx.allie(c.p, x) && x != c.p);
				if (t == null)
					t = c.p;
				t.heal(4 * c.f);
				c.ajouter(SortEntity.CERCLE, t.getPositionVec().add(0, 0.05, 0), 1.2F, 25);
				c.particules(ParticleTypes.HAPPY_VILLAGER, t.getPositionVec().add(0, 1, 0), 15, 0.4, 0.6, 0.4, 0);
				c.particules(ParticleTypes.END_ROD, t.getPositionVec().add(0, 1, 0), 10, 0.3, 0.6, 0.3, 0.02);
				c.son(SoundEvents.BLOCK_BEACON_POWER_SELECT, t.getPositionVec(), 0.6F, 1.8F);
				return true;
			}
			case ECLAT_AVEUGLANT : {
				Vector3d v = c.p.getPositionVec();
				c.particules(ParticleTypes.FLASH, v.add(0, 1.2, 0), 1, 0, 0, 0, 0);
				c.ajouter(SortEntity.BULLE, v, 6F, 8).suivre(c.p);
				for (LivingEntity m : c.ennemis(v, 7 * Math.min(1.3F, c.f))) {
					m.addPotionEffect(Sorts.fx(Effects.BLINDNESS, 100, 0));
					m.addPotionEffect(Sorts.fx(Effects.WEAKNESS, 100, 0));
					if (m instanceof MobEntity) {
						MobEntity mob = (MobEntity) m;
						mob.setAttackTarget(null);
						Vector3d fuite = m.getPositionVec().add(m.getPositionVec().subtract(v).normalize().scale(8));
						mob.getNavigator().tryMoveToXYZ(fuite.x, fuite.y, fuite.z, 1.4);
					}
					if (mortVivant(m))
						m.setFire(3);
				}
				c.son(SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, v, 1F, 1.6F);
				return true;
			}
			case LANCE_SOLAIRE : {
				Vector3d depart = c.oeil().add(c.regard().scale(0.6)).add(0, -0.25, 0);
				LivingEntity t = c.cible(28, x -> Ctx.ennemi(c.p, x));
				Vector3d bout = t != null ? t.getPositionVec().add(0, t.getHeight() / 2, 0) : c.point(28);
				c.ajouter(SortEntity.RAYON, depart, 0.3F, 10).fin(bout);
				if (t != null) {
					boolean mv = mortVivant(t);
					c.blesser(t, 7 * c.f * (mv ? 2 : 1));
					if (mv)
						t.setFire(4);
				}
				c.particules(ParticleTypes.END_ROD, bout, 20, 0.2, 0.2, 0.2, 0.1);
				c.son(SoundEvents.BLOCK_BEACON_DEACTIVATE, depart, 1F, 2F);
				return true;
			}
			case PURIFICATION : {
				Vector3d v = c.p.getPositionVec();
				c.ajouter(SortEntity.CERCLE, v.add(0, 0.05, 0), 6F, 30);
				for (LivingEntity a : c.allies(v, 6)) {
					for (EffectInstance i : new ArrayList<>(a.getActivePotionEffects()))
						if (i.getPotion().getEffectType() == EffectType.HARMFUL)
							a.removePotionEffect(i.getPotion());
					c.particules(ParticleTypes.END_ROD, a.getPositionVec().add(0, 1, 0), 10, 0.3, 0.6, 0.3, 0.03);
				}
				for (LivingEntity m : c.ennemis(v, 6))
					if (mortVivant(m)) {
						c.blesser(m, 6 * c.f);
						m.setFire(3);
					}
				c.son(SoundEvents.BLOCK_BEACON_ACTIVATE, v, 1F, 1.6F);
				return true;
			}
			case EGIDE : {
				int t = (int) (400 * c.f);
				c.p.addPotionEffect(Sorts.fx(Effects.ABSORPTION, t, 2));
				c.ajouter(SortEntity.AURA, c.p.getPositionVec(), 1.3F, t).suivre(c.p);
				c.son(SoundEvents.ITEM_ARMOR_EQUIP_GOLD, c.p.getPositionVec(), 1F, 0.8F);
				c.son(SoundEvents.BLOCK_BEACON_POWER_SELECT, c.p.getPositionVec(), 1F, 1.2F);
				return true;
			}
			case SANCTUAIRE : {
				Vector3d v = c.p.getPositionVec();
				SortEntity e = c.ajouter(SortEntity.CERCLE, v.add(0, 0.05, 0), 6F, (int) (300 * c.f));
				e.compteur = 0;
				c.ajouter(SortEntity.COLONNE, v, 6F, (int) (300 * c.f)).compteur = 0;
				c.son(SoundEvents.BLOCK_BEACON_ACTIVATE, v, 1.5F, 1F);
				return true;
			}
			case AILES_LUMIERE : {
				int t = (int) (240 * Math.min(1.3F, c.f));
				donnerVol(c.p, t);
				c.ajouter(SortEntity.AILES, c.p.getPositionVec(), 2F, t).suivre(c.p);
				c.son(SoundEvents.BLOCK_BEACON_POWER_SELECT, c.p.getPositionVec(), 1F, 1.6F);
				c.son(SoundEvents.ENTITY_PHANTOM_FLAP, c.p.getPositionVec(), 1F, 1.4F);
				return true;
			}
			case JUGEMENT : {
				if (!c.w.isDaytime() || !c.w.canSeeSky(c.p.getPosition().up()))
					return c.echec("Le Jugement solaire se lance de jour, sous le ciel.");
				BlockRayTraceResult r = c.bloc(32);
				Vector3d v = r != null ? r.getHitVec() : c.p.getPositionVec();
				SortEntity e = c.ajouter(SortEntity.COLONNE, v, 5F, 70);
				e.compteur = 0;
				c.ajouter(SortEntity.CERCLE, v.add(0, 0.05, 0), 20F, 70);
				MagieMonde.plusTard(20, () -> {
					for (LivingEntity m : c.ennemis(v, 20)) {
						boolean mv = mortVivant(m);
						c.blesser(m, (mv ? 30 : 12) * c.f);
						m.setFire(mv ? 8 : 3);
					}
					for (LivingEntity a : c.allies(v, 20)) {
						a.heal(14);
						a.addPotionEffect(Sorts.fx(Effects.REGENERATION, 200, 1));
					}
					c.w.spawnParticle(ParticleTypes.FLASH, v.x, v.y + 1, v.z, 3, 1, 1, 1, 0);
					c.w.playSound(null, v.x, v.y, v.z, SoundEvents.ENTITY_GENERIC_EXPLODE, net.minecraft.util.SoundCategory.PLAYERS, 2F, 1.4F);
				});
				c.son(SoundEvents.BLOCK_BEACON_ACTIVATE, v, 2F, 0.6F);
				c.son(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, v, 0.8F, 1.4F);
				return true;
			}
			default :
				return false;
		}
	}
}
