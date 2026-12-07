package net.mcreator.lemopemod.magie;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.CauldronBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.AbstractFireBlock;

import java.util.List;

/** Le lancement des sorts. Eau, Air et Terre ici ; Feu, Obscur, Lumière dans Sorts2 ; Plante, Foudre, Glace dans Sorts3. */
public final class Sorts {
	private Sorts() {
	}

	public static boolean lancer(Ctx c) {
		switch (c.s.element) {
			case EAU :
				return eau(c);
			case AIR :
				return air(c);
			case TERRE :
				return terre(c);
			case FEU :
			case OBSCUR :
			case LUMIERE :
				return Sorts2.lancer(c);
			default :
				return Sorts3.lancer(c);
		}
	}

	static EffectInstance fx(net.minecraft.potion.Effect e, int ticks, int niveau) {
		return new EffectInstance(e, ticks, niveau, false, true);
	}

	// =================================================================== EAU

	/** De l'eau à moins de 5 blocs, ou la pluie, ou on est dans l'eau. */
	static boolean eauProche(Ctx c) {
		if (c.p.isInWater() || c.w.isRainingAt(c.p.getPosition().up()))
			return true;
		BlockPos o = c.p.getPosition();
		for (BlockPos b : BlockPos.getAllInBoxMutable(o.add(-5, -3, -5), o.add(5, 2, 5)))
			if (c.w.getFluidState(b).isTagged(FluidTags.WATER) || c.w.getBlockState(b).getBlock() == Blocks.CAULDRON
					&& c.w.getBlockState(b).get(CauldronBlock.LEVEL) > 0)
				return true;
		return false;
	}

	private static boolean eau(Ctx c) {
		Vector3d o = c.oeil();
		switch (c.s) {
			case FOUET_EAU : {
				if (!eauProche(c))
					return c.echec("Il faut de l'eau à 5 blocs (ou la pluie) pour le Fouet d'eau.");
				LivingEntity t = c.cible(16);
				if (t == null)
					return c.echec("Vise une créature.");
				Vector3d main = o.add(c.regard().scale(0.6)).add(0, -0.3, 0);
				c.ajouter(SortEntity.RAYON, main, 0.35F, 8).fin(t.getPositionVec().add(0, t.getHeight() / 2, 0)).suivre(t);
				if (c.p.isSneaking()) {
					Vector3d v = c.p.getPositionVec().subtract(t.getPositionVec()).normalize().scale(1.3 * c.f);
					t.setMotion(v.x, 0.45, v.z);
				} else {
					c.repousser(t, c.p.getPositionVec(), 1.6 * c.f, 0.45);
					c.blesser(t, 3 * c.f);
				}
				t.velocityChanged = true;
				t.extinguish();
				c.p.extinguish();
				c.particules(ParticleTypes.SPLASH, t.getPositionVec().add(0, 1, 0), 30, 0.4, 0.5, 0.4, 0.2);
				c.son(SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED, t.getPositionVec(), 0.8F, 1.2F);
				return true;
			}
			case SOURCE_VIVE : {
				BlockRayTraceResult r = c.bloc(8);
				if (r == null)
					return c.echec("Vise un bloc proche.");
				BlockPos b = r.getPos();
				BlockState st = c.w.getBlockState(b);
				boolean fait = false;
				if (st.getBlock() == Blocks.CAULDRON) {
					c.w.setBlockState(b, st.with(CauldronBlock.LEVEL, 3), 3);
					fait = true;
				}
				int rayon = c.f >= 1.3F ? 3 : 2;
				for (BlockPos q : BlockPos.getAllInBoxMutable(b.add(-rayon, -1, -rayon), b.add(rayon, 1, rayon))) {
					BlockState s2 = c.w.getBlockState(q);
					if (s2.getBlock() instanceof FarmlandBlock && s2.hasProperty(FarmlandBlock.MOISTURE)) {
						c.w.setBlockState(q, s2.with(FarmlandBlock.MOISTURE, 7), 2);
						fait = true;
					} else if (s2.getBlock() instanceof AbstractFireBlock) {
						c.w.removeBlock(q, false);
						fait = true;
					} else if (s2.hasProperty(BlockStateProperties.LIT) && s2.getBlock() == Blocks.CAMPFIRE && s2.get(BlockStateProperties.LIT)) {
						c.w.setBlockState(q, s2.with(BlockStateProperties.LIT, false), 3);
						fait = true;
					}
				}
				Vector3d v = r.getHitVec();
				c.ajouter(SortEntity.CERCLE, new Vector3d(b.getX() + 0.5, b.getY() + 1.02, b.getZ() + 0.5), rayon + 0.5F, 30);
				c.particules(ParticleTypes.FALLING_WATER, v.add(0, 2.5, 0), 80, rayon, 0.3, rayon, 0);
				c.particules(ParticleTypes.SPLASH, v.add(0, 1, 0), 40, rayon, 0.2, rayon, 0.1);
				c.son(SoundEvents.WEATHER_RAIN, v, 0.8F, 1.4F);
				if (!fait)
					c.son(SoundEvents.ITEM_BUCKET_EMPTY, v, 0.8F, 1F);
				return true;
			}
			case BULLE_AIR : {
				int t = (int) (1200 * c.f);
				c.p.addPotionEffect(fx(Effects.WATER_BREATHING, t, 0));
				c.p.addPotionEffect(fx(Effects.CONDUIT_POWER, t, 0));
				c.ajouter(SortEntity.BULLE, c.p.getPositionVec(), 1.4F, 60).suivre(c.p);
				c.particules(ParticleTypes.BUBBLE, c.p.getPositionVec().add(0, 1, 0), 40, 0.5, 0.8, 0.5, 0.1);
				c.son(SoundEvents.BLOCK_BUBBLE_COLUMN_UPWARDS_INSIDE, c.p.getPositionVec(), 1F, 1F);
				return true;
			}
			case VAGUE : {
				Vector3d dir = new Vector3d(c.regard().x, 0, c.regard().z).normalize();
				Vector3d depart = c.p.getPositionVec().add(dir.scale(1.5));
				SortEntity e = c.ajouter(SortEntity.NAPPE, depart, 5F * Math.min(1.3F, c.f), 30);
				e.vitesse(dir.scale(0.55));
				e.rotationYaw = c.p.rotationYaw;
				c.son(SoundEvents.ENTITY_GENERIC_SPLASH, depart, 1.2F, 0.6F);
				c.son(SoundEvents.AMBIENT_UNDERWATER_ENTER, depart, 1F, 1F);
				return true;
			}
			case MARCHE_FLOTS : {
				int t = (int) (600 * c.f);
				MagieJoueur.etat(c.p, "flots", t);
				c.p.addPotionEffect(fx(Effects.DOLPHINS_GRACE, t, 0));
				c.ajouter(SortEntity.AURA, c.p.getPositionVec(), 1F, t).suivre(c.p);
				c.son(SoundEvents.ENTITY_DOLPHIN_PLAY, c.p.getPositionVec(), 1F, 1F);
				return true;
			}
			case APPEL_PLUIE : {
				if (c.w.getDimensionType().isUltrawarm() || !c.w.getDimensionType().hasSkyLight())
					return c.echec("Aucun nuage ne peut se former ici.");
				net.minecraft.world.server.ServerWorld monde = c.w.getServer() != null ? c.w.getServer().getWorld(net.minecraft.world.World.OVERWORLD) : null;
				if (monde != null && monde.isRaining()) {
					// il pleut déjà : le sort chasse les nuages (pluie et orage, d'où qu'ils viennent)
					Commandes.meteo(c.w, "weather clear " + (int) (6000 * Math.min(1.5F, c.f)));
					c.ajouter(SortEntity.CERCLE, c.p.getPositionVec().add(0, 0.05, 0), 4F, 60);
					c.particules(ParticleTypes.CLOUD, c.p.getPositionVec().add(0, 4, 0), 120, 5, 1, 5, 0.15);
					c.son(SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL, c.p.getPositionVec(), 1F, 1.4F);
					return true;
				}
				Commandes.meteo(c.w, "weather rain " + (int) (6000 * Math.min(1.5F, c.f)));
				c.ajouter(SortEntity.CERCLE, c.p.getPositionVec().add(0, 0.05, 0), 4F, 80);
				c.ajouter(SortEntity.COLONNE, c.p.getPositionVec(), 1.2F, 80).bloc(Blocks.WATER.getDefaultState());
				c.particules(ParticleTypes.FALLING_WATER, c.p.getPositionVec().add(0, 6, 0), 200, 5, 1, 5, 0);
				c.son(SoundEvents.WEATHER_RAIN_ABOVE, c.p.getPositionVec(), 1.5F, 0.8F);
				c.son(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, c.p.getPositionVec(), 0.4F, 1.6F);
				return true;
			}
			case GEYSER : {
				BlockPos b;
				if (c.p.isSneaking())
					b = c.p.getPosition();
				else {
					BlockRayTraceResult r = c.bloc(24);
					if (r == null)
						return c.echec("Vise le sol.");
					b = r.getPos().up();
				}
				boolean source = c.w.getFluidState(b.down()).isTagged(FluidTags.WATER) || c.w.getFluidState(b).isTagged(FluidTags.WATER);
				float hauteur = (source ? 12 : 6) * c.f;
				Vector3d v = new Vector3d(b.getX() + 0.5, b.getY(), b.getZ() + 0.5);
				SortEntity e = c.ajouter(SortEntity.COLONNE, v, 1.3F, 40);
				e.compteur = (int) hauteur;
				for (LivingEntity m : c.w.getEntitiesWithinAABB(LivingEntity.class, new net.minecraft.util.math.AxisAlignedBB(b).grow(1.8, 2, 1.8))) {
					if (m == c.p) {
						m.setMotion(m.getMotion().x, 0.35 + hauteur * 0.12, m.getMotion().z);
						MagieJoueur.etat(c.p, "sans_chute", 200);
						c.p.addPotionEffect(fx(Effects.SLOW_FALLING, 120, 0));
					} else if (Ctx.ennemi(c.p, m)) {
						m.setMotion(m.getMotion().x, 0.35 + hauteur * 0.12, m.getMotion().z);
						c.blesser(m, 6 * c.f);
					}
					m.velocityChanged = true;
				}
				c.son(SoundEvents.BLOCK_BUBBLE_COLUMN_UPWARDS_AMBIENT, v, 1.5F, 0.6F);
				c.son(SoundEvents.ENTITY_GENERIC_SPLASH, v, 1.5F, 0.5F);
				return true;
			}
			case BULLE_PRISON : {
				LivingEntity t = c.cible(24, x -> Ctx.ennemi(c.p, x));
				if (t == null)
					return c.echec("Vise un monstre.");
				if (t.canBreatheUnderwater())
					return c.echec("Cette créature respire sous l'eau : la bulle ne lui fait rien.");
				int duree = (int) (120 * c.f);
				SortEntity e = c.ajouter(SortEntity.BULLE, t.getPositionVec(), Math.max(1.2F, t.getWidth() * 0.9F + 0.6F), duree);
				e.suivre(t);
				t.addPotionEffect(fx(Effects.SLOWNESS, duree, 6));
				t.addPotionEffect(fx(Effects.LEVITATION, Math.min(duree, 40), 0));
				c.son(SoundEvents.BLOCK_BUBBLE_COLUMN_WHIRLPOOL_INSIDE, t.getPositionVec(), 1F, 1F);
				return true;
			}
			case MAREE_SOIN : {
				float r = 8;
				c.ajouter(SortEntity.CERCLE, c.p.getPositionVec().add(0, 0.05, 0), r, 50);
				for (LivingEntity a : c.allies(c.p.getPositionVec(), r)) {
					a.heal(8 * c.f);
					a.extinguish();
					a.removePotionEffect(Effects.POISON);
					a.removePotionEffect(Effects.WITHER);
					c.particules(ParticleTypes.DRIPPING_WATER, a.getPositionVec().add(0, a.getHeight(), 0), 20, 0.4, 0.2, 0.4, 0);
					c.particules(ParticleTypes.HEART, a.getPositionVec().add(0, a.getHeight() + 0.3, 0), 3, 0.3, 0.2, 0.3, 0);
				}
				c.particules(ParticleTypes.SPLASH, c.p.getPositionVec().add(0, 0.5, 0), 120, r / 2, 0.3, r / 2, 0.2);
				c.son(SoundEvents.ENTITY_DOLPHIN_SPLASH, c.p.getPositionVec(), 1.2F, 0.8F);
				c.son(SoundEvents.BLOCK_CONDUIT_ACTIVATE, c.p.getPositionVec(), 1F, 1.2F);
				return true;
			}
			case GRANDE_MAREE : {
				Vector3d centre = c.p.getPositionVec();
				c.ajouter(SortEntity.CERCLE, centre.add(0, 0.05, 0), 20, 200);
				// 12 vagues partent en étoile
				for (int i = 0; i < 12; i++) {
					double a = i * Math.PI * 2 / 12;
					Vector3d dir = new Vector3d(Math.cos(a), 0, Math.sin(a));
					SortEntity e = c.ajouter(SortEntity.NAPPE, centre.add(dir.scale(2)), 6F, 45);
					e.vitesse(dir.scale(0.5));
					e.rotationYaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
				}
				// l'eau monte un moment autour (rien n'est abîmé : elle se retire)
				BlockPos org = c.p.getPosition();
				int poses = 0;
				for (int dx = -15; dx <= 15 && poses < 500; dx += 3)
					for (int dz = -15; dz <= 15 && poses < 500; dz += 3) {
						if (dx * dx + dz * dz < 16 || dx * dx + dz * dz > 196)
							continue;
						BlockPos b = c.surSol(org.add(dx, 3, dz), 10);
						if (b != null && MagieMonde.poser(c.w, b, Blocks.WATER.getDefaultState(), 300))
							poses++;
					}
				for (LivingEntity m : c.ennemis(centre, 20)) {
					c.blesser(m, 15 * c.f);
					c.repousser(m, centre, 2.2, 0.6);
				}
				c.son(SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE, centre, 1F, 0.6F);
				c.son(SoundEvents.ENTITY_GENERIC_SPLASH, centre, 2F, 0.4F);
				c.son(SoundEvents.BLOCK_CONDUIT_ACTIVATE, centre, 2F, 0.5F);
				return true;
			}
			default :
				return false;
		}
	}

	// =================================================================== AIR

	private static boolean air(Ctx c) {
		switch (c.s) {
			case BOND_VENT : {
				Vector3d l = c.regard();
				c.p.setMotion(l.x * 0.9 * c.f, 0.9 + 0.35 * c.f, l.z * 0.9 * c.f);
				c.p.velocityChanged = true;
				MagieJoueur.etat(c.p, "sans_chute", 160);
				c.ajouter(SortEntity.CERCLE, c.p.getPositionVec().add(0, 0.05, 0), 1.8F, 15);
				c.particules(ParticleTypes.CLOUD, c.p.getPositionVec(), 25, 0.6, 0.1, 0.6, 0.1);
				c.son(SoundEvents.ENTITY_PHANTOM_FLAP, c.p.getPositionVec(), 1F, 1.4F);
				return true;
			}
			case BOURRASQUE : {
				Vector3d o = c.oeil(), dir = c.regard();
				double portee = 9 * Math.min(1.3, c.f);
				SortEntity e = c.ajouter(SortEntity.NAPPE, c.p.getPositionVec().add(dir.scale(1)), 3F, 14);
				e.vitesse(dir.scale(0.9));
				e.rotationYaw = c.p.rotationYaw;
				e.compteur = -1; // seulement le visuel : l'effet est immédiat
				for (Entity x : c.w.getEntitiesWithinAABB(Entity.class, c.p.getBoundingBox().grow(portee))) {
					Vector3d v = x.getPositionVec().add(0, x.getHeight() / 2, 0).subtract(o);
					if (v.length() > portee || v.normalize().dotProduct(dir) < 0.6 || x == c.p)
						continue;
					if (x instanceof ProjectileEntity) {
						x.setMotion(x.getMotion().scale(-0.8).add(dir.scale(0.5)));
						x.velocityChanged = true;
					} else if (x instanceof LivingEntity && Ctx.ennemi(c.p, x)) {
						c.repousser(x, c.p.getPositionVec(), 1.7 * c.f, 0.35);
						c.blesser((LivingEntity) x, 2 * c.f);
					}
				}
				c.particules(ParticleTypes.CLOUD, o.add(dir.scale(2)), 30, 0.6, 0.4, 0.6, 0.25);
				c.son(SoundEvents.ENTITY_ENDER_DRAGON_FLAP, o, 0.8F, 1.6F);
				return true;
			}
			case PLUME : {
				c.p.addPotionEffect(fx(Effects.SLOW_FALLING, (int) (600 * c.f), 0));
				c.particules(ParticleTypes.END_ROD, c.p.getPositionVec().add(0, 1, 0), 12, 0.5, 0.6, 0.5, 0.02);
				c.son(SoundEvents.ENTITY_PARROT_FLY, c.p.getPositionVec(), 1F, 1.2F);
				return true;
			}
			case MANTEAU_VENT : {
				int t = (int) (240 * c.f);
				MagieJoueur.etat(c.p, "manteau", t);
				c.ajouter(SortEntity.AURA, c.p.getPositionVec(), 1.5F, t).suivre(c.p);
				c.son(SoundEvents.ITEM_ELYTRA_FLYING, c.p.getPositionVec(), 0.5F, 1.5F);
				return true;
			}
			case COURSE_ZEPHYR : {
				int t = (int) (600 * c.f);
				c.p.addPotionEffect(fx(Effects.SPEED, t, 1));
				c.p.addPotionEffect(fx(Effects.JUMP_BOOST, t, 0));
				MagieJoueur.etat(c.p, "zephyr", t);
				c.particules(ParticleTypes.CLOUD, c.p.getPositionVec(), 20, 0.5, 0.2, 0.5, 0.15);
				c.son(SoundEvents.ENTITY_HORSE_GALLOP, c.p.getPositionVec(), 0.6F, 1.6F);
				return true;
			}
			case TOURBILLON : {
				Vector3d dir = new Vector3d(c.regard().x, 0, c.regard().z).normalize();
				BlockPos b = c.surSol(c.p.getPosition().add(dir.x * 3, 1, dir.z * 3), 6);
				Vector3d v = b != null ? new Vector3d(b.getX() + 0.5, b.getY(), b.getZ() + 0.5) : c.p.getPositionVec().add(dir.scale(3));
				SortEntity e = c.ajouter(SortEntity.COLONNE, v, 2.2F, (int) (160 * c.f));
				e.vitesse(dir.scale(0.12));
				e.compteur = 7;
				c.son(SoundEvents.ENTITY_ENDER_DRAGON_FLAP, v, 1F, 0.5F);
				return true;
			}
			case AILES_VENT : {
				int t = (int) (600 * c.f);
				MagieJoueur.etat(c.p, "ailes", t);
				MagieJoueur.etat(c.p, "sans_chute", t + 60);
				c.ajouter(SortEntity.AILES, c.p.getPositionVec(), 1.6F, t).suivre(c.p);
				if (c.p.isOnGround()) {
					c.p.setMotion(c.p.getMotion().add(0, 1.0, 0));
					c.p.velocityChanged = true;
				}
				c.son(SoundEvents.ENTITY_PHANTOM_FLAP, c.p.getPositionVec(), 1F, 0.8F);
				return true;
			}
			case VIDE_AIR : {
				LivingEntity t = c.cible(24, x -> Ctx.ennemi(c.p, x));
				if (t == null)
					return c.echec("Vise un monstre.");
				int duree = (int) (120 * c.f);
				SortEntity e = c.ajouter(SortEntity.BULLE, t.getPositionVec(), Math.max(1.2F, t.getWidth() * 0.9F + 0.6F), duree);
				e.suivre(t);
				t.setNoGravity(false);
				t.setMotion(t.getMotion().x, -0.8, t.getMotion().z);
				t.velocityChanged = true;
				t.extinguish();
				t.addPotionEffect(fx(Effects.SLOW_FALLING, 2, 0));
				t.addPotionEffect(fx(Effects.WEAKNESS, duree, 1));
				c.son(SoundEvents.ENTITY_PLAYER_BREATH, t.getPositionVec(), 1F, 0.5F);
				return true;
			}
			case COURANT_ASCENDANT : {
				BlockPos b;
				BlockRayTraceResult r = c.bloc(20);
				b = r == null || c.p.isSneaking() ? c.p.getPosition() : r.getPos().up();
				Vector3d v = new Vector3d(b.getX() + 0.5, b.getY(), b.getZ() + 0.5);
				SortEntity e = c.ajouter(SortEntity.COLONNE, v, 1.6F, (int) (1200 * Math.min(1.3F, c.f)));
				e.compteur = 22;
				c.son(SoundEvents.ENTITY_ENDER_DRAGON_FLAP, v, 1F, 0.7F);
				return true;
			}
			case OURAGAN : {
				int t = (int) (400 * Math.min(1.5F, c.f));
				SortEntity e = c.ajouter(SortEntity.COLONNE, c.p.getPositionVec(), 9F, t);
				e.suivre(c.p);
				e.compteur = 30;
				MagieJoueur.etat(c.p, "ouragan", t);
				Sorts2.donnerVol(c.p, t);
				c.son(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, c.p.getPositionVec(), 1F, 1.6F);
				c.son(SoundEvents.ITEM_ELYTRA_FLYING, c.p.getPositionVec(), 2F, 0.6F);
				return true;
			}
			default :
				return false;
		}
	}

	// =================================================================== TERRE

	/** Les blocs d'un mur de largeur l et hauteur h, devant le point v, face au regard. */
	static int mur(Ctx c, Vector3d v, Vector3d dir, int l, int h, BlockState matiere, int ticks) {
		Vector3d cote = new Vector3d(-dir.z, 0, dir.x).normalize();
		int poses = 0;
		for (int i = -l / 2; i <= l / 2; i++) {
			Vector3d q = v.add(cote.scale(i));
			BlockPos base = c.surSol(new BlockPos(q.x, v.y + 1, q.z), 6);
			if (base == null)
				continue;
			for (int y = 0; y < h; y++) {
				final BlockPos b = base.up(y);
				final int d = y * 2 + Math.abs(i);
				MagieMonde.plusTard(1 + d, () -> {
					if (MagieMonde.poser(c.w, b, matiere, ticks - d)) {
						c.w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, matiere), b.getX() + 0.5, b.getY() + 0.2, b.getZ() + 0.5, 6, 0.3, 0.1,
								0.3, 0.1);
						// ce qui se trouvait là est poussé dessus
						for (Entity x : c.w.getEntitiesWithinAABB(LivingEntity.class, new net.minecraft.util.math.AxisAlignedBB(b)))
							x.setPositionAndUpdate(x.getPosX(), b.getY() + 1.05, x.getPosZ());
					}
				});
				poses++;
			}
		}
		return poses;
	}

	private static boolean terre(Ctx c) {
		switch (c.s) {
			case MURAILLE : {
				Vector3d dir = new Vector3d(c.regard().x, 0, c.regard().z).normalize();
				BlockRayTraceResult r = c.bloc(10);
				Vector3d v = r != null && r.getHitVec().distanceTo(c.p.getPositionVec()) > 2 ? r.getHitVec() : c.p.getPositionVec().add(dir.scale(3));
				BlockState m = c.matiere(new BlockPos(v).down());
				int l = c.f >= 1.3F ? 7 : 5, h = c.f >= 1.15F ? 4 : 3;
				if (mur(c, v, dir, l, h, m, 200) == 0)
					return c.echec("Pas de place pour un mur ici.");
				c.son(SoundEvents.BLOCK_STONE_BREAK, v, 1.2F, 0.5F);
				c.son(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, v, 1F, 0.5F);
				return true;
			}
			case SILLONS : {
				BlockRayTraceResult r = c.bloc(8);
				BlockPos centre = r != null ? r.getPos() : c.p.getPosition().down();
				int n = 0, rayon = c.f >= 1.3F ? 3 : 2;
				for (BlockPos q : BlockPos.getAllInBoxMutable(centre.add(-rayon, -1, -rayon), centre.add(rayon, 1, rayon))) {
					BlockState st = c.w.getBlockState(q);
					if ((st.getBlock() == Blocks.GRASS_BLOCK || st.getBlock() == Blocks.DIRT || st.getBlock() == Blocks.GRASS_PATH
							|| st.getBlock() == Blocks.COARSE_DIRT) && c.w.isAirBlock(q.up())) {
						c.w.setBlockState(q, Blocks.FARMLAND.getDefaultState(), 3);
						c.w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, st), q.getX() + 0.5, q.getY() + 1, q.getZ() + 0.5, 4, 0.3, 0.05, 0.3,
								0.05);
						n++;
					}
				}
				if (n == 0)
					return c.echec("Vise de la terre ou de l'herbe.");
				c.son(SoundEvents.ITEM_HOE_TILL, new Vector3d(centre.getX(), centre.getY(), centre.getZ()), 1F, 0.8F);
				return true;
			}
			case SENS_PIERRE : {
				int r = c.f >= 1.3F ? 14 : 10;
				BlockPos o = c.p.getPosition();
				java.util.List<BlockPos> trouves = new java.util.ArrayList<>();
				for (BlockPos q : BlockPos.getAllInBoxMutable(o.add(-r, -r, -r), o.add(r, r, r))) {
					if (trouves.size() >= 300)
						break;
					BlockState st = c.w.getBlockState(q);
					if (st.isIn(net.minecraftforge.common.Tags.Blocks.ORES) || estMinerai(st))
						trouves.add(q.toImmutable());
				}
				MagieReseau.envoyerReperes(c.p, trouves, (int) (400 * c.f));
				c.ajouter(SortEntity.CERCLE, c.p.getPositionVec().add(0, 0.05, 0), 3F, 30);
				c.son(SoundEvents.BLOCK_BEACON_ACTIVATE, c.p.getPositionVec(), 0.6F, 0.5F);
				c.p.sendStatusMessage(new net.minecraft.util.text.StringTextComponent(net.minecraft.util.text.TextFormatting.GOLD + "" + trouves.size()
						+ " minerais sentis autour de toi."), true);
				return true;
			}
			case POING_ROCHE : {
				Vector3d o = c.oeil().add(c.regard().scale(1.2));
				BlockState m = c.matiere(c.p.getPosition().down());
				SortEntity e = c.ajouter(SortEntity.ORBE, o, 0.8F, 60);
				e.bloc(m);
				e.vitesse(c.regard().scale(1.3));
				c.w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, m), c.p.getPosX(), c.p.getPosY() + 0.1, c.p.getPosZ(), 20, 0.5, 0.1, 0.5,
						0.2);
				c.son(SoundEvents.BLOCK_STONE_BREAK, o, 1F, 0.6F);
				return true;
			}
			case PILIER : {
				int h = (int) Math.min(12, 6 + 4 * c.f);
				BlockPos pied = c.p.getPosition();
				BlockState m = c.matiere(pied.down());
				int libres = 0;
				while (libres < h && c.w.isAirBlock(pied.up(libres + 2)))
					libres++;
				if (libres == 0)
					return c.echec("Pas de place au-dessus de toi.");
				final int n = libres;
				for (int i = 0; i < n; i++) {
					final int k = i;
					MagieMonde.plusTard(1 + i * 2, () -> {
						if (!c.p.isAlive())
							return;
						c.p.setPositionAndUpdate(pied.getX() + 0.5, pied.getY() + k + 1.05, pied.getZ() + 0.5);
						MagieMonde.poser(c.w, pied.up(k), m, 600 - k * 2);
						c.w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, m), pied.getX() + 0.5, pied.getY() + k + 1, pied.getZ() + 0.5, 8,
								0.5, 0.1, 0.5, 0.1);
					});
				}
				MagieJoueur.etat(c.p, "sans_chute", 700);
				c.son(SoundEvents.BLOCK_GRAVEL_BREAK, c.p.getPositionVec(), 1.2F, 0.5F);
				return true;
			}
			case SABLES_MOUVANTS : {
				BlockRayTraceResult r = c.bloc(24);
				if (r == null)
					return c.echec("Vise le sol.");
				BlockPos b = r.getPos();
				boolean sable = c.w.getBlockState(b).isIn(net.minecraft.tags.BlockTags.SAND);
				Vector3d v = new Vector3d(b.getX() + 0.5, b.getY() + 1.02, b.getZ() + 0.5);
				SortEntity e = c.ajouter(SortEntity.CERCLE, v, 4F, (int) ((sable ? 320 : 160) * c.f));
				e.bloc(Blocks.SAND.getDefaultState());
				c.son(SoundEvents.BLOCK_SAND_BREAK, v, 1.5F, 0.4F);
				return true;
			}
			case PEAU_PIERRE : {
				int t = (int) (400 * c.f);
				c.p.addPotionEffect(fx(Effects.RESISTANCE, t, 2));
				c.p.addPotionEffect(fx(Effects.SLOWNESS, t, 0));
				MagieJoueur.etat(c.p, "pierre", t);
				c.ajouter(SortEntity.AURA, c.p.getPositionVec(), 1.2F, t).suivre(c.p).bloc(c.matiere(c.p.getPosition().down()));
				c.son(SoundEvents.ENTITY_IRON_GOLEM_REPAIR, c.p.getPositionVec(), 1F, 0.6F);
				return true;
			}
			case SEISME : {
				Vector3d centre = c.p.getPositionVec();
				float r = 12 * Math.min(1.3F, c.f);
				BlockState mat = c.matiere(c.p.getPosition().down());
				SortEntity e = c.ajouter(SortEntity.CERCLE, centre.add(0, 0.05, 0), r, 30);
				e.bloc(mat);
				e.compteur = 1; // onde qui s'agrandit
				// une onde de terre qui soulève le sol en anneau, de plus en plus loin
				BlockPos o = c.p.getPosition();
				for (int d = 2; d <= (int) r; d++) {
					final int rayon = d;
					MagieMonde.plusTard(d, () -> {
						int n = Math.max(8, (int) (rayon * 6.3));
						for (int i = 0; i < n; i++) {
							double a = i * Math.PI * 2 / n;
							BlockPos q = c.surSol(o.add(Math.round(Math.cos(a) * rayon), 2, Math.round(Math.sin(a) * rayon)), 6);
							if (q == null)
								continue;
							BlockState sol = c.w.getBlockState(q.down());
							BlockState bosse = Ctx.matiereSure(sol) ? sol : c.matiere(q.down());
							if (MagieMonde.poser(c.w, q, bosse, 6 + c.w.rand.nextInt(4)))
								c.w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, bosse), q.getX() + 0.5, q.getY() + 0.9, q.getZ() + 0.5, 3, 0.3, 0.1,
										0.3, 0.15);
						}
						if (rayon % 3 == 0)
							c.son(SoundEvents.BLOCK_GRAVEL_BREAK, new Vector3d(o.getX(), o.getY(), o.getZ()), 1.5F, 0.4F);
					});
				}
				for (LivingEntity m : c.ennemis(centre, r)) {
					final LivingEntity cible = m;
					int d = (int) m.getDistance(c.p);
					MagieMonde.plusTard(Math.max(1, d), () -> {
						if (!cible.isAlive())
							return;
						cible.setMotion(cible.getMotion().add(0, 0.9, 0));
						cible.velocityChanged = true;
						c.blesser(cible, 9 * c.f);
						cible.addPotionEffect(fx(Effects.SLOWNESS, 100, 2));
						cible.addPotionEffect(fx(Effects.NAUSEA, 100, 0));
						c.w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, c.w.getBlockState(cible.getPosition().down())), cible.getPosX(),
								cible.getPosY(), cible.getPosZ(), 25, 0.5, 0.1, 0.5, 0.2);
					});
				}
				MagieReseau.envoyerSecousse(c.w, centre, 24, 30, 1F);
				c.son(SoundEvents.ENTITY_GENERIC_EXPLODE, centre, 1.5F, 0.4F);
				c.son(SoundEvents.ENTITY_RAVAGER_ROAR, centre, 1F, 0.5F);
				return true;
			}
			case GARDIEN_TERRE : {
				BlockRayTraceResult r = c.bloc(16);
				Vector3d v = r != null ? r.getHitVec() : c.p.getPositionVec().add(c.regard().scale(3));
				BlockPos b = c.surSol(new BlockPos(v).up(), 6);
				if (b == null)
					return c.echec("Pas de place pour le golem.");
				SortEntity e = c.ajouter(SortEntity.CREATURE, new Vector3d(b.getX() + 0.5, b.getY(), b.getZ() + 0.5), 1F, (int) (1200 * c.f));
				e.bloc(c.matiere(b.down()));
				e.rotationYaw = c.p.rotationYaw + 180;
				c.son(SoundEvents.ENTITY_IRON_GOLEM_REPAIR, v, 1.5F, 0.5F);
				c.son(SoundEvents.BLOCK_STONE_BREAK, v, 1.5F, 0.4F);
				return true;
			}
			case TITAN : {
				Vector3d v = c.p.getPositionVec().add(new Vector3d(c.regard().x, 0, c.regard().z).normalize().scale(5));
				BlockPos b = c.surSol(new BlockPos(v).up(2), 10);
				if (b == null)
					b = new BlockPos(v);
				SortEntity e = c.ajouter(SortEntity.CREATURE, new Vector3d(b.getX() + 0.5, b.getY(), b.getZ() + 0.5), 2.7F, (int) (600 * Math.min(1.5F, c.f)));
				e.bloc(c.matiere(b.down()));
				e.rotationYaw = c.p.rotationYaw + 180;
				c.ajouter(SortEntity.CERCLE, new Vector3d(b.getX() + 0.5, b.getY() + 0.05, b.getZ() + 0.5), 6F, 60);
				c.son(SoundEvents.ENTITY_WITHER_SPAWN, v, 1F, 0.5F);
				c.son(SoundEvents.ENTITY_GENERIC_EXPLODE, v, 1.5F, 0.5F);
				return true;
			}
			default :
				return false;
		}
	}

	static boolean estMinerai(BlockState st) {
		net.minecraft.util.ResourceLocation n = st.getBlock().getRegistryName();
		if (n == null)
			return false;
		String p = n.getPath();
		return p.endsWith("_ore") || p.contains("minerai") || p.equals("ancient_debris") || p.startsWith("ore_");
	}

	static Direction face(Vector3d v) {
		return Direction.getFacingFromVector(v.x, v.y, v.z);
	}

	static List<LivingEntity> rien() {
		return java.util.Collections.emptyList();
	}

	static ServerWorld sw(Entity e) {
		return (ServerWorld) e.world;
	}
}
