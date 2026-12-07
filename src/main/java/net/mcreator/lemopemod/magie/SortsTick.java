package net.mcreator.lemopemod.magie;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.potion.Effects;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.enchantment.FrostWalkerEnchantment;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.block.AbstractFireBlock;

import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

/**
 * Ce que font les sorts pendant qu'ils durent : projectiles qui touchent, zones qui blessent, créatures qui combattent,
 * auras qui protègent, et les effets portés par le joueur (marche sur l'eau, vol, pas gelé, éclipse...).
 */
@Mod.EventBusSubscriber
public final class SortsTick {
	private SortsTick() {
	}

	private static Ctx ctx(SortEntity e) {
		return e.lanceur == null ? null : new Ctx(e.lanceur, e.sort(), e.puissance);
	}

	public static void tick(SortEntity e) {
		Ctx c = ctx(e);
		if (c == null) {
			// sans lanceur (rechargement), le sort s'éteint
			e.remove();
			return;
		}
		switch (e.forme()) {
			case SortEntity.ORBE :
				orbe(e, c);
				break;
			case SortEntity.CERCLE :
				cercle(e, c);
				break;
			case SortEntity.COLONNE :
				colonne(e, c);
				break;
			case SortEntity.RAYON :
				rayon(e, c);
				break;
			case SortEntity.CREATURE :
				creature(e, c);
				break;
			case SortEntity.NAPPE :
				nappe(e, c);
				break;
			case SortEntity.BULLE :
				bulle(e, c);
				break;
			case SortEntity.AURA :
				aura(e, c);
				break;
			case SortEntity.SOUFFLE :
				souffle(e, c);
				break;
			default :
				break;
		}
	}

	// ------------------------------------------------------------------ projectiles

	private static void orbe(SortEntity e, Ctx c) {
		Sort s = e.sort();
		ServerWorld w = c.w;
		if (s == Sort.LUEUR) {
			lueur(e, c);
			return;
		}
		Vector3d m = e.getMotion();
		Vector3d ici = e.getPositionVec(), avant = ici.subtract(m);
		// la boule de foudre électrise autour d'elle
		if (s == Sort.BOULE_FOUDRE && e.ticksExisted % 5 == 0)
			for (LivingEntity x : c.ennemis(ici, 4.5)) {
				Sorts3.eclairVisuel(c, ici, x.getPositionVec().add(0, x.getHeight() / 2, 0));
				Sorts3.choc(c, x, 3);
			}
		// un monstre touché ?
		if (s != Sort.BOULE_FOUDRE && s != Sort.METEORE) {
			double r = Math.max(0.5, e.taille() * 0.8);
			AxisAlignedBB zone = new AxisAlignedBB(avant, ici).grow(r);
			for (LivingEntity x : w.getEntitiesWithinAABB(LivingEntity.class, zone, x -> Ctx.ennemi(c.p, x))) {
				impact(e, c, ici, x);
				return;
			}
		}
		// un bloc touché ?
		BlockRayTraceResult r = w.rayTraceBlocks(new RayTraceContext(avant, ici, RayTraceContext.BlockMode.COLLIDER,
				s == Sort.METEORE ? RayTraceContext.FluidMode.ANY : RayTraceContext.FluidMode.NONE, e));
		if (r.getType() == RayTraceResult.Type.BLOCK) {
			impact(e, c, r.getHitVec(), null);
			return;
		}
		if (s == Sort.METEORE)
			e.setMotion(m.add(0, -0.02, 0));
		else if (s == Sort.STALACTITES)
			e.setMotion(m.add(0, -0.05, 0));
	}

	private static void impact(SortEntity e, Ctx c, Vector3d v, LivingEntity t) {
		ServerWorld w = c.w;
		Sort s = e.sort();
		float f = e.puissance;
		switch (s) {
			case TRAIT_FLAMME :
				if (t != null) {
					c.blesser(t, 6 * f);
					t.setFire(4);
				}
				w.spawnParticle(ParticleTypes.FLAME, v.x, v.y, v.z, 25, 0.3, 0.3, 0.3, 0.06);
				w.spawnParticle(ParticleTypes.LARGE_SMOKE, v.x, v.y, v.z, 5, 0.2, 0.2, 0.2, 0.02);
				w.playSound(null, v.x, v.y, v.z, SoundEvents.ENTITY_GENERIC_BURN, SoundCategory.PLAYERS, 0.8F, 1.2F);
				break;
			case POING_ROCHE :
				if (t != null) {
					c.blesser(t, 8 * f);
					c.repousser(t, v.subtract(e.getMotion()), 1.4, 0.35);
				}
				for (LivingEntity x : c.ennemis(v, 2.2))
					if (x != t) {
						c.blesser(x, 4 * f);
						c.repousser(x, v, 0.8, 0.25);
					}
				w.spawnParticle(ParticleTypes.EXPLOSION, v.x, v.y, v.z, 1, 0, 0, 0, 0);
				w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, e.bloc()), v.x, v.y, v.z, 30, 0.4, 0.4, 0.4, 0.15);
				w.playSound(null, v.x, v.y, v.z, SoundEvents.BLOCK_STONE_BREAK, SoundCategory.PLAYERS, 1.2F, 0.6F);
				break;
			case ECLAT_GIVRE :
			case SENTINELLE_GIVRE :
			case STALACTITES :
				if (t != null) {
					c.blesser(t, (s == Sort.STALACTITES ? 6 : s == Sort.SENTINELLE_GIVRE ? 4 : 5) * f);
					t.addPotionEffect(Sorts.fx(Effects.SLOWNESS, 60, 1));
				}
				if (s == Sort.STALACTITES)
					for (LivingEntity x : c.ennemis(v, 1.8))
						if (x != t) {
							c.blesser(x, 3 * f);
							x.addPotionEffect(Sorts.fx(Effects.SLOWNESS, 60, 1));
						}
				w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.PACKED_ICE.getDefaultState()), v.x, v.y, v.z, 15, 0.2, 0.2, 0.2, 0.1);
				w.spawnParticle(ParticleTypes.ITEM_SNOWBALL, v.x, v.y, v.z, 10, 0.2, 0.2, 0.2, 0.05);
				w.playSound(null, v.x, v.y, v.z, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 0.6F, 1.4F);
				break;
			case METEORE :
			case COEUR_VOLCAN : {
				float r = 3.5F + e.taille();
				for (LivingEntity x : c.ennemis(v, r)) {
					c.blesser(x, 14 * f * (s == Sort.COEUR_VOLCAN ? 0.8F : 1F));
					x.setFire(5);
					c.repousser(x, v, 1.2, 0.5);
				}
				w.spawnParticle(ParticleTypes.EXPLOSION_EMITTER, v.x, v.y, v.z, 1, 0, 0, 0, 0);
				MagieReseau.envoyerSecousse(w, v, 40, 25, e.taille() > 1.2F ? 1.3F : 0.6F);
				w.spawnParticle(ParticleTypes.FLAME, v.x, v.y + 0.5, v.z, 80, 1.5, 0.6, 1.5, 0.15);
				w.spawnParticle(ParticleTypes.LAVA, v.x, v.y + 0.5, v.z, 20, 1, 0.5, 1, 0.1);
				w.playSound(null, v.x, v.y, v.z, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 2F, 0.7F);
				// un petit cratère qui se rebouche
				BlockPos b = new BlockPos(v);
				int ray = e.taille() > 1.2F ? 2 : 1;
				for (BlockPos q : BlockPos.getAllInBoxMutable(b.add(-ray, -ray, -ray), b.add(ray, 0, ray)))
					if (q.distanceSq(b) <= ray * ray + 1 && MagieMonde.solNaturel(w, q) && w.rand.nextInt(4) != 0)
						MagieMonde.poser(w, q.toImmutable(), Blocks.AIR.getDefaultState(), 400 + w.rand.nextInt(100), true);
				break;
			}
			default :
				break;
		}
		e.remove();
	}

	/** Le feu follet : il suit son maître (ou reste sur place) et éclaire vraiment le monde. */
	private static void lueur(SortEntity e, Ctx c) {
		Entity s = e.suivi();
		if (s != null) {
			double a = e.ticksExisted * 0.05;
			e.setPosition(s.getPosX() + Math.cos(a) * 0.9, s.getPosY() + s.getHeight() + 0.5 + Math.sin(e.ticksExisted * 0.1) * 0.15,
					s.getPosZ() + Math.sin(a) * 0.9);
		}
		if (e.ticksExisted % 5 == 0 && MagieObjets.lueurBloc != null) {
			BlockPos b = e.getPosition();
			if (!MagieMonde.libre(c.w, b))
				b = b.up();
			MagieMonde.poser(c.w, b, MagieObjets.lueurBloc.getDefaultState(), 12);
		}
	}

	// ------------------------------------------------------------------ zones au sol

	private static void cercle(SortEntity e, Ctx c) {
		Sort s = e.sort();
		Vector3d v = e.getPositionVec();
		float r = e.taille();
		Entity suivi = e.suivi();
		if (suivi != null)
			e.setPosition(suivi.getPosX(), suivi.getPosY() + 0.05, suivi.getPosZ());
		int t = e.ticksExisted;
		switch (s) {
			case SABLES_MOUVANTS : {
				// les créatures s'enfoncent dans le sol, et étouffent si la tête passe dessous
				double sol = v.y - 0.02;
				boolean fin = t >= e.vie() - 3;
				for (LivingEntity x : c.ennemis(v, r)) {
					if (fin) {
						if (x.getPosY() < sol)
							x.setPositionAndUpdate(x.getPosX(), sol + 0.05, x.getPosZ());
						continue;
					}
					double profond = Math.min(x.getHeight() + 0.3, 1.6 + 0.4 * e.puissance);
					double y = Math.max(sol - profond, x.getPosY() - 0.06);
					x.setMotion(0, 0, 0);
					x.setPositionAndUpdate(x.getPosX() + (v.x - x.getPosX()) * 0.01, y, x.getPosZ() + (v.z - x.getPosZ()) * 0.01);
					x.addPotionEffect(Sorts.fx(Effects.SLOWNESS, 30, 5));
					x.fallDistance = 0;
					if (t % 20 == 0) {
						c.blesser(x, 2F * e.puissance);
						c.w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.SAND.getDefaultState()), x.getPosX(), sol + 0.1, x.getPosZ(), 15,
								x.getWidth() / 2, 0.05, x.getWidth() / 2, 0.1);
					}
				}
				if (t % 3 == 0)
					c.w.spawnParticle(new BlockParticleData(ParticleTypes.FALLING_DUST, Blocks.SAND.getDefaultState()), v.x, sol + 0.2, v.z, 6, r * 0.5, 0.05,
							r * 0.5, 0);
				if (t % 30 == 0)
					c.w.playSound(null, v.x, v.y, v.z, SoundEvents.BLOCK_SAND_BREAK, SoundCategory.PLAYERS, 1.2F, 0.5F);
				break;
			}
			case MAINS_OMBRE :
				if (t % 10 == 0)
					for (LivingEntity x : c.ennemis(v, r)) {
						int lum = c.w.getLight(x.getPosition().up());
						x.addPotionEffect(Sorts.fx(Effects.SLOWNESS, 25, 4));
						x.setMotion(0, Math.min(0, x.getMotion().y), 0);
						x.velocityChanged = true;
						if (t % 20 == 0)
							c.blesser(x, e.puissance * (1 + Math.max(0, 7 - lum) / 7F) * 1.5F);
					}
				break;
			case SPORES :
				if (t % 20 == 0)
					for (LivingEntity x : c.ennemis(v, r)) {
						x.addPotionEffect(Sorts.fx(Effects.POISON, 80, 0));
						x.addPotionEffect(Sorts.fx(Effects.SLOWNESS, 40, 1));
					}
				break;
			case SANCTUAIRE :
				if (t % 20 == 0) {
					for (LivingEntity x : c.allies(v, r))
						x.heal(1.5F * e.puissance);
					for (LivingEntity x : c.ennemis(v, r))
						if (Sorts2.mortVivant(x)) {
							c.blesser(x, 3 * e.puissance);
							x.setFire(2);
						}
					for (PlayerEntity p : c.w.getEntitiesWithinAABB(PlayerEntity.class, new AxisAlignedBB(v, v).grow(r)))
						MagieJoueur.etat(p, "sanctuaire_bloque", 30);
				}
				break;
			case BLIZZARD :
				if (t % 10 == 0)
					for (LivingEntity x : c.ennemis(v, r)) {
						x.addPotionEffect(Sorts.fx(Effects.SLOWNESS, 30, 2));
						if (t % 20 == 0) {
							x.addPotionEffect(Sorts.fx(Effects.BLINDNESS, 40, 0));
							c.blesser(x, 1.5F * e.puissance);
						}
					}
				if (t % 4 == 0) {
					// la neige se pose un moment
					BlockPos q = c.surSol(new BlockPos(v.x + (c.w.rand.nextDouble() - 0.5) * r * 2, v.y + 3, v.z + (c.w.rand.nextDouble() - 0.5) * r * 2), 8);
					if (q != null && c.w.getBlockState(q.down()).isSolid())
						MagieMonde.poser(c.w, q, Blocks.SNOW.getDefaultState(), 200);
				}
				break;
			case ERE_GLACIAIRE :
				if (t % 20 == 0)
					for (LivingEntity x : c.ennemis(v, 24)) {
						x.addPotionEffect(Sorts.fx(Effects.SLOWNESS, 40, 1));
						if (t % 40 == 0)
							c.blesser(x, 1F * e.puissance);
					}
				break;
			case ECLIPSE :
				if (t % 10 == 0)
					Sorts2.perdreCible(c, v, 64);
				break;
			case APPEL_NUIT :
			case APPEL_AUBE :
				if (e.compteur != 0)
					break;
				if (c.p.getPositionVec().distanceTo(v) > 3.5) {
					c.p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Rituel brisé : tu es sorti du cercle."), true);
					e.compteur = 2;
					e.remove();
					break;
				}
				if (t >= e.vie() - 2) {
					e.compteur = 1;
					ServerWorld monde = c.w.getServer().getWorld(World.OVERWORLD);
					if (monde != null) {
						long now = monde.getDayTime(), jour = now - Math.floorMod(now, 24000L);
						long cible = s == Sort.APPEL_NUIT ? jour + 13000 : jour + 24000;
						if (s == Sort.APPEL_NUIT && Math.floorMod(now, 24000L) >= 13000)
							cible = jour + 24000 + 13000;
						monde.setDayTime(cible);
					}
					c.son(s == Sort.APPEL_NUIT ? SoundEvents.ENTITY_WITHER_AMBIENT : SoundEvents.BLOCK_BEACON_POWER_SELECT, v, 1.5F,
							s == Sort.APPEL_NUIT ? 0.5F : 1.4F);
					c.p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + (s == Sort.APPEL_NUIT ? "La nuit tombe." : "Le jour se lève.")),
							true);
				}
				break;
			default :
				break;
		}
	}

	// ------------------------------------------------------------------ colonnes et tourbillons

	private static void colonne(SortEntity e, Ctx c) {
		Sort s = e.sort();
		Entity suivi = e.suivi();
		if (suivi != null)
			e.setPosition(suivi.getPosX(), suivi.getPosY(), suivi.getPosZ());
		Vector3d v = e.getPositionVec();
		int t = e.ticksExisted;
		switch (s) {
			case TOURBILLON : {
				if (t % 10 == 0) {
					BlockPos q = c.surSol(new BlockPos(v).up(2), 8);
					if (q != null)
						e.setPosition(v.x, q.getY(), v.z);
				}
				boolean desert = c.w.getBiome(e.getPosition()).getCategory() == Biome.Category.DESERT;
				for (LivingEntity x : c.ennemis(v.add(0, 1.5, 0), 4)) {
					if (x.getWidth() > 1.6F)
						continue;
					Vector3d vers = v.subtract(x.getPositionVec());
					x.setMotion(vers.x * 0.15, 0.12, vers.z * 0.15);
					x.velocityChanged = true;
					if (t % 20 == 0) {
						c.blesser(x, 1.5F * e.puissance);
						if (desert)
							x.addPotionEffect(Sorts.fx(Effects.BLINDNESS, 40, 0));
					}
				}
				// les objets au sol reviennent au lanceur
				for (ItemEntity it : c.w.getEntitiesWithinAABB(ItemEntity.class, new AxisAlignedBB(v, v).grow(e.compteur, 3, e.compteur))) {
					it.setPosition(c.p.getPosX(), c.p.getPosY() + 0.5, c.p.getPosZ());
					it.setNoPickupDelay();
				}
				break;
			}
			case COURANT_ASCENDANT : {
				AxisAlignedBB zone = new AxisAlignedBB(v.x - 1.6, v.y - 1, v.z - 1.6, v.x + 1.6, v.y + e.compteur, v.z + 1.6);
				for (LivingEntity x : c.w.getEntitiesWithinAABB(LivingEntity.class, zone)) {
					x.addPotionEffect(new net.minecraft.potion.EffectInstance(Effects.LEVITATION, 8, 5, false, false));
					x.addPotionEffect(new net.minecraft.potion.EffectInstance(Effects.SLOW_FALLING, 80, 0, false, false));
					if (x instanceof PlayerEntity)
						MagieJoueur.etat((PlayerEntity) x, "sans_chute", 100);
				}
				break;
			}
			case GEYSER : {
				if (t < 20) {
					AxisAlignedBB zone = new AxisAlignedBB(v.x - 1.4, v.y - 0.5, v.z - 1.4, v.x + 1.4, v.y + e.compteur, v.z + 1.4);
					for (LivingEntity x : c.w.getEntitiesWithinAABB(LivingEntity.class, zone, x -> Ctx.ennemi(c.p, x) || x == c.p)) {
						x.setMotion(x.getMotion().x, Math.max(x.getMotion().y, 0.6), x.getMotion().z);
						x.velocityChanged = true;
					}
				}
				break;
			}
			case OURAGAN : {
				if (t % 5 == 0)
					for (LivingEntity x : c.ennemis(v, e.taille() + 3)) {
						x.addPotionEffect(new net.minecraft.potion.EffectInstance(Effects.LEVITATION, 10, 1, false, false));
						Vector3d vers = v.subtract(x.getPositionVec());
						Vector3d tourne = new Vector3d(-vers.z, 0, vers.x).normalize().scale(0.5);
						x.setMotion(tourne.x + vers.x * 0.03, x.getMotion().y, tourne.z + vers.z * 0.03);
						x.velocityChanged = true;
						if (t % 20 == 0)
							c.blesser(x, 2 * e.puissance);
					}
				for (ProjectileEntity pr : c.w.getEntitiesWithinAABB(ProjectileEntity.class, new AxisAlignedBB(v, v).grow(e.taille() + 2)))
					if (pr.func_234616_v_() != c.p) {
						c.w.spawnParticle(ParticleTypes.CLOUD, pr.getPosX(), pr.getPosY(), pr.getPosZ(), 4, 0.1, 0.1, 0.1, 0.05);
						pr.remove();
					}
				break;
			}
			default :
				break;
		}
	}

	// ------------------------------------------------------------------ rayons

	private static void rayon(SortEntity e, Ctx c) {
		Entity t = e.suivi();
		if (t != null && t.isAlive())
			e.fin(t.getPositionVec().add(0, t.getHeight() / 2, 0));
		if (e.sort() == Sort.FOUET_EAU || e.sort() == Sort.DRAIN_OMBRE)
			e.setPosition(c.p.getPosX(), c.p.getPosY() + 1.2, c.p.getPosZ());
		if (e.sort() != Sort.DRAIN_OMBRE)
			return;
		if (!(t instanceof LivingEntity) || !t.isAlive() || t.getDistance(c.p) > 24) {
			e.remove();
			return;
		}
		if (e.ticksExisted % 10 == 0) {
			int lum = c.w.getLight(t.getPosition().up());
			float d = 2.5F * e.puissance * (lum == 0 ? 2 : 1);
			c.blesser((LivingEntity) t, d);
			c.p.heal(d * 0.8F);
			c.w.spawnParticle(ParticleTypes.DAMAGE_INDICATOR, t.getPosX(), t.getPosY() + t.getHeight(), t.getPosZ(), 3, 0.3, 0.2, 0.3, 0.1);
		}
	}

	// ------------------------------------------------------------------ nappes (vague, mur de flammes, ronces)

	private static void nappe(SortEntity e, Ctx c) {
		Sort s = e.sort();
		if (e.compteur < 0)
			return;
		Vector3d v = e.getPositionVec();
		float yaw = e.rotationYaw;
		Vector3d dir = Vector3d.fromPitchYaw(0, yaw);
		Vector3d cote = new Vector3d(-dir.z, 0, dir.x);
		double l = e.taille() / 2;
		AxisAlignedBB zone = new AxisAlignedBB(v.add(cote.scale(l)).add(dir.scale(-0.8)), v.add(cote.scale(-l)).add(dir.scale(0.8)).add(0, 2.5, 0));
		int t = e.ticksExisted;
		switch (s) {
			case VAGUE :
			case GRANDE_MAREE : {
				Vector3d m = e.getMotion();
				for (Entity x : c.w.getEntitiesWithinAABB(Entity.class, zone, x -> x instanceof ItemEntity || Ctx.ennemi(c.p, x))) {
					x.setMotion(m.x * 1.4, 0.25, m.z * 1.4);
					x.velocityChanged = true;
					x.extinguish();
					if (x instanceof LivingEntity && s == Sort.VAGUE && e.touches.add(x.getEntityId()))
						c.blesser((LivingEntity) x, 4 * e.puissance);
				}
				for (BlockPos q : BlockPos.getAllInBoxMutable(new BlockPos(zone.minX, zone.minY - 1, zone.minZ), new BlockPos(zone.maxX, zone.maxY, zone.maxZ))) {
					BlockState st = c.w.getBlockState(q);
					if (st.getBlock() instanceof AbstractFireBlock)
						c.w.removeBlock(q, false);
					else if (c.w.getFluidState(q).isTagged(FluidTags.LAVA))
						c.w.setBlockState(q, c.w.getFluidState(q).isSource() ? Blocks.OBSIDIAN.getDefaultState() : Blocks.COBBLESTONE.getDefaultState(), 3);
				}
				// la vague suit le sol
				if (t % 4 == 0) {
					BlockPos q = c.surSol(new BlockPos(v).up(2), 6);
					if (q != null)
						e.setPosition(v.x, q.getY(), v.z);
				}
				break;
			}
			case MUR_FLAMMES :
				if (t % 5 == 0)
					for (LivingEntity x : c.w.getEntitiesWithinAABB(LivingEntity.class, zone, x -> Ctx.ennemi(c.p, x))) {
						x.setFire(5);
						c.blesser(x, 2 * e.puissance);
					}
				break;
			case MUR_RONCES :
				if (t % 10 == 0)
					for (LivingEntity x : c.w.getEntitiesWithinAABB(LivingEntity.class, zone, x -> Ctx.ennemi(c.p, x))) {
						x.addPotionEffect(Sorts.fx(Effects.SLOWNESS, 30, 3));
						c.blesser(x, 1.5F * e.puissance);
					}
				break;
			default :
				break;
		}
	}

	// ------------------------------------------------------------------ bulles (prison, vide d'air, lianes)

	private static void bulle(SortEntity e, Ctx c) {
		Entity t = e.suivi();
		if (!(t instanceof LivingEntity))
			return;
		LivingEntity x = (LivingEntity) t;
		switch (e.sort()) {
			case BULLE_PRISON :
				x.setMotion(0, 0.03, 0);
				x.velocityChanged = true;
				x.setAir(0);
				if (e.ticksExisted % 20 == 0)
					x.attackEntityFrom(DamageSource.causeIndirectMagicDamage(c.p, c.p), 2.5F * e.puissance);
				break;
			case VIDE_AIR :
				x.setMotion(x.getMotion().x * 0.5, Math.min(x.getMotion().y, -0.35), x.getMotion().z * 0.5);
				x.velocityChanged = true;
				if (e.ticksExisted % 20 == 0)
					x.attackEntityFrom(DamageSource.causeIndirectMagicDamage(c.p, c.p), 2.5F * e.puissance);
				break;
			case LIANES :
				x.setMotion(0, Math.min(0, x.getMotion().y), 0);
				x.velocityChanged = true;
				break;
			default :
				break;
		}
	}

	// ------------------------------------------------------------------ auras

	private static void aura(SortEntity e, Ctx c) {
		Entity porteur = e.suivi();
		if (porteur == null)
			return;
		Vector3d v = porteur.getPositionVec();
		switch (e.sort()) {
			case MANTEAU_VENT :
				for (ProjectileEntity pr : c.w.getEntitiesWithinAABB(ProjectileEntity.class, porteur.getBoundingBox().grow(4))) {
					if (pr.func_234616_v_() == porteur || pr.getPersistentData().getBoolean("lemope_devie"))
						continue;
					Vector3d m = pr.getMotion();
					Vector3d vers = v.add(0, 1, 0).subtract(pr.getPositionVec());
					if (m.dotProduct(vers) > 0) {
						Vector3d cote = new Vector3d(-vers.z, 0.3, vers.x).normalize();
						pr.setMotion(m.scale(-0.4).add(cote.scale(m.length() * 0.8)));
						pr.velocityChanged = true;
						pr.getPersistentData().putBoolean("lemope_devie", true);
						c.w.spawnParticle(ParticleTypes.CLOUD, pr.getPosX(), pr.getPosY(), pr.getPosZ(), 5, 0.1, 0.1, 0.1, 0.05);
					}
				}
				break;
			case CHAMP_STATIQUE :
				if (e.ticksExisted % 15 == 0) {
					boolean eau = porteur.isInWater();
					for (LivingEntity x : c.ennemis(v, eau ? 10 : 6.5)) {
						Sorts3.eclairVisuel(c, v.add(0, 1, 0), x.getPositionVec().add(0, x.getHeight() / 2, 0));
						Sorts3.choc(c, x, (x.isInWater() ? 5 : 3));
						c.repousser(x, v, 0.7, 0.2);
					}
				}
				break;
			default :
				break;
		}
	}

	// ------------------------------------------------------------------ souffles

	private static void souffle(SortEntity e, Ctx c) {
		if (e.compteur < 0 || e.sort() != Sort.SOUFFLE_DRAGON || e.ticksExisted % 4 != 0)
			return;
		Vector3d o = c.oeil(), dir = c.regard();
		double portee = e.taille();
		for (LivingEntity x : c.w.getEntitiesWithinAABB(LivingEntity.class, c.p.getBoundingBox().grow(portee), x -> Ctx.ennemi(c.p, x))) {
			Vector3d v = x.getPositionVec().add(0, x.getHeight() / 2, 0).subtract(o);
			if (v.length() > portee || v.normalize().dotProduct(dir) < 0.72)
				continue;
			x.setFire(6);
			c.blesser(x, 4F * e.puissance);
			x.setMotion(x.getMotion().add(dir.x * 0.15, 0.03, dir.z * 0.15));
			x.velocityChanged = true;
		}
		if (e.ticksExisted % 12 == 0)
			c.son(SoundEvents.BLOCK_FIRE_AMBIENT, o, 1.5F, 0.6F);
	}

	// ------------------------------------------------------------------ créatures (golem, titan, ent, plante, sentinelle, double)

	private static void creature(SortEntity e, Ctx c) {
		Sort s = e.sort();
		int t = e.ticksExisted;
		Vector3d v = e.getPositionVec();
		if (s == Sort.ERE_GLACIAIRE) {
			if (t == 15)
				e.frapper();
			return;
		}
		if (s == Sort.DOUBLE_OMBRE) {
			if (t % 10 == 0)
				for (MobEntity m : c.w.getEntitiesWithinAABB(MobEntity.class, e.getBoundingBox().grow(20))) {
					if (!Ctx.ennemi(c.p, m))
						continue;
					if (m.getAttackTarget() == c.p)
						m.setAttackTarget(null);
					m.getNavigator().tryMoveToXYZ(v.x, v.y, v.z, 1.2);
					m.getLookController().setLookPosition(v.x, v.y + 1, v.z);
				}
			if (t % 20 == 0)
				c.w.spawnParticle(ParticleTypes.SQUID_INK, v.x, v.y + 1, v.z, 6, 0.3, 0.6, 0.3, 0.01);
			return;
		}
		// rester posé sur le sol
		if (t % 5 == 0 && s != Sort.PLANTE_CARNIVORE && s != Sort.SENTINELLE_GIVRE) {
			BlockPos b = new BlockPos(v);
			if (MagieMonde.libre(c.w, b) && MagieMonde.libre(c.w, b.down()))
				e.setPosition(v.x, v.y - 1, v.z);
			else if (!MagieMonde.libre(c.w, b))
				e.setPosition(v.x, v.y + 1, v.z);
		}
		double portee, allonge, vitesse;
		int cadence;
		float degats;
		switch (s) {
			case TITAN :
				portee = 24;
				allonge = 5.5;
				vitesse = 0.16;
				cadence = 40;
				degats = 16;
				break;
			case EVEIL_FORET :
				portee = 20;
				allonge = 4;
				vitesse = 0.14;
				cadence = 30;
				degats = 12;
				break;
			case PLANTE_CARNIVORE :
				portee = 6;
				allonge = 6;
				vitesse = 0;
				cadence = 24;
				degats = 8;
				break;
			case SENTINELLE_GIVRE :
				portee = 18;
				allonge = 18;
				vitesse = 0;
				cadence = 20;
				degats = 0;
				break;
			default : // gardien de terre
				portee = 16;
				allonge = 2.8;
				vitesse = 0.13;
				cadence = 30;
				degats = 10;
				break;
		}
		LivingEntity cible = null;
		double mieux = portee * portee;
		for (LivingEntity x : c.ennemis(v, portee)) {
			double d = x.getDistanceSq(v);
			if (d < mieux) {
				mieux = d;
				cible = x;
			}
		}
		Vector3d but = cible != null ? cible.getPositionVec() : (c.p.getPositionVec().distanceTo(v) > 7 ? c.p.getPositionVec() : null);
		if (but != null) {
			Vector3d vers = but.subtract(v);
			e.rotationYaw = (float) Math.toDegrees(Math.atan2(-vers.x, vers.z));
			double d = Math.sqrt(vers.x * vers.x + vers.z * vers.z);
			if (vitesse > 0 && d > allonge * 0.8) {
				Vector3d pas = new Vector3d(vers.x, 0, vers.z).normalize().scale(Math.min(vitesse, d));
				BlockPos devant = new BlockPos(v.add(pas.scale(4)));
				// une marche d'un bloc se monte
				if (!MagieMonde.libre(c.w, devant) && MagieMonde.libre(c.w, devant.up()) && MagieMonde.libre(c.w, devant.up(2)))
					e.setPosition(v.x, v.y + 1, v.z);
				e.setPosition(e.getPosX() + pas.x, e.getPosY(), e.getPosZ() + pas.z);
			}
		}
		if (cible == null || t % cadence != 0 || Math.sqrt(mieux) > allonge + cible.getWidth() / 2)
			return;
		e.frapper();
		switch (s) {
			case SENTINELLE_GIVRE : {
				Vector3d depart = v.add(0, 2.2, 0);
				Vector3d vise = cible.getPositionVec().add(0, cible.getHeight() / 2, 0);
				SortEntity eclat = SortEntity.creer(c.w, Sort.SENTINELLE_GIVRE, SortEntity.ORBE, depart.x, depart.y, depart.z, 0.4F, 40).lancePar(c.p,
						e.puissance);
				eclat.bloc(Blocks.PACKED_ICE.getDefaultState());
				eclat.vitesse(vise.subtract(depart).normalize().scale(1.3));
				c.w.addEntity(eclat);
				c.son(SoundEvents.ENTITY_SNOW_GOLEM_SHOOT, depart, 1F, 0.8F);
				break;
			}
			case TITAN : {
				Vector3d coup = cible.getPositionVec();
				MagieMonde.plusTard(8, () -> {
					for (LivingEntity x : c.ennemis(coup, 4.5)) {
						c.blesser(x, degats * e.puissance);
						c.repousser(x, coup, 1.4, 0.8);
					}
					c.w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, e.bloc()), coup.x, coup.y + 0.2, coup.z, 60, 2, 0.2, 2, 0.3);
					c.w.spawnParticle(ParticleTypes.EXPLOSION, coup.x, coup.y + 0.5, coup.z, 3, 1, 0.2, 1, 0);
					MagieReseau.envoyerSecousse(c.w, coup, 24, 12, 0.7F);
					c.son(SoundEvents.ENTITY_GENERIC_EXPLODE, coup, 1.5F, 0.5F);
				});
				c.son(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, v, 2F, 0.4F);
				break;
			}
			case PLANTE_CARNIVORE : {
				c.blesser(cible, degats * e.puissance);
				Vector3d vers = v.subtract(cible.getPositionVec()).normalize().scale(0.5);
				cible.setMotion(vers.x, 0.2, vers.z);
				cible.velocityChanged = true;
				c.son(SoundEvents.ENTITY_EVOKER_FANGS_ATTACK, cible.getPositionVec(), 1F, 0.8F);
				break;
			}
			default : {
				final LivingEntity frappe = cible;
				MagieMonde.plusTard(6, () -> {
					if (!frappe.isAlive())
						return;
					c.blesser(frappe, degats * e.puissance);
					c.repousser(frappe, v, 1.0, 0.45);
					c.w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, e.bloc()), frappe.getPosX(), frappe.getPosY() + 1, frappe.getPosZ(), 20,
							0.4, 0.4, 0.4, 0.15);
				});
				c.son(SoundEvents.ENTITY_IRON_GOLEM_ATTACK, v, 1F, s == Sort.EVEIL_FORET ? 0.6F : 0.8F);
				break;
			}
		}
	}

	// ------------------------------------------------------------------ effets portés par le joueur

	public static void joueur(ServerPlayerEntity p) {
		World w = p.world;
		// chaleur intérieure : ce qui approche prend feu, la neige fond sous les pas
		if (MagieJoueur.etat(p, "chaleur") > 0 && p.ticksExisted % 20 == 0) {
			for (LivingEntity x : w.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(3), x -> Ctx.ennemi(p, x)))
				if (!x.isImmuneToFire())
					x.setFire(3);
			BlockPos pied = p.getPosition();
			for (BlockPos q : BlockPos.getAllInBoxMutable(pied.add(-2, -1, -2), pied.add(2, 1, 2)))
				if (w.getBlockState(q).getBlock() == Blocks.SNOW && !MagieMonde.estTemporaire(w, q))
					w.removeBlock(q, false);
		}
		// marche sur l'eau : un sol invisible se pose sous les pieds, sur l'eau seulement
		if (MagieJoueur.etat(p, "flots") > 0 && !p.isSneaking() && !p.areEyesInFluid(FluidTags.WATER)) {
			BlockPos sous = new BlockPos(p.getPosX(), p.getPosY() - 0.2, p.getPosZ());
			for (int dx = -1; dx <= 1; dx++)
				for (int dz = -1; dz <= 1; dz++) {
					BlockPos q = sous.add(dx, 0, dz);
					if (w.getFluidState(q).isTagged(FluidTags.WATER) && !w.getFluidState(q.up()).isTagged(FluidTags.WATER) && w.isAirBlock(q.up()))
						MagieMonde.poser(w, q, Blocks.BARRIER.getDefaultState(), 12);
				}
			if (p.ticksExisted % 4 == 0 && w.getBlockState(sous).getBlock() == Blocks.BARRIER)
				((ServerWorld) w).spawnParticle(ParticleTypes.SPLASH, p.getPosX(), p.getPosY() + 0.05, p.getPosZ(), 3, 0.3, 0, 0.3, 0);
		}
		if (MagieJoueur.etat(p, "pas_gele") > 0 && p.ticksExisted % 2 == 0)
			FrostWalkerEnchantment.freezeNearby(p, w, p.getPosition(), 2);
		// fin d'un vol de sort
		net.minecraft.nbt.CompoundNBT d = MagieJoueur.donnees(p);
		if (d.getCompound("etats").contains("vol") && MagieJoueur.etat(p, "vol") <= 0) {
			MagieJoueur.etat(p, "vol", 0);
			if (d.getBoolean("vol") && !p.abilities.isCreativeMode && !p.isSpectator()) {
				p.abilities.allowFlying = false;
				p.abilities.isFlying = false;
				p.sendPlayerAbilities();
				p.addPotionEffect(Sorts.fx(Effects.SLOW_FALLING, 200, 0));
			}
			d.remove("vol");
		}
		if (MagieJoueur.etat(p, "eclipse") > 0 && p.ticksExisted % 10 == 0)
			for (MobEntity m : w.getEntitiesWithinAABB(MobEntity.class, p.getBoundingBox().grow(64)))
				if (m.getAttackTarget() == p)
					m.setAttackTarget(null);
	}

	// ------------------------------------------------------------------ champs bénis, créatures figées

	private static final List<Object[]> BENIS = new ArrayList<>();

	public static void benir(World w, BlockPos centre, int r, int ticks) {
		BENIS.add(new Object[]{w, centre.toImmutable(), r, w.getGameTime() + ticks});
	}

	@SubscribeEvent
	public static void onServeur(TickEvent.WorldTickEvent e) {
		if (e.phase != TickEvent.Phase.END || e.world.isRemote || BENIS.isEmpty() || e.world.getGameTime() % 40 != 0)
			return;
		Iterator<Object[]> it = BENIS.iterator();
		while (it.hasNext()) {
			Object[] z = it.next();
			if (z[0] != e.world)
				continue;
			if ((Long) z[3] < e.world.getGameTime()) {
				it.remove();
				continue;
			}
			BlockPos c = (BlockPos) z[1];
			int r = (Integer) z[2];
			if (!e.world.isBlockLoaded(c))
				continue;
			ServerWorld w = (ServerWorld) e.world;
			for (BlockPos q : BlockPos.getAllInBoxMutable(c.add(-r, -2, -r), c.add(r, 2, r))) {
				BlockState st = w.getBlockState(q);
				Block b = st.getBlock();
				if ((b instanceof CropsBlock || b instanceof net.mcreator.lemopemod.agriculture.PlanteBlock || b == Blocks.SWEET_BERRY_BUSH)
						&& st.ticksRandomly() && w.rand.nextInt(3) == 0) {
					st.randomTick(w, q.toImmutable(), w.rand);
					if (w.rand.nextInt(4) == 0)
						w.spawnParticle(ParticleTypes.HAPPY_VILLAGER, q.getX() + 0.5, q.getY() + 0.5, q.getZ() + 0.5, 1, 0.2, 0.2, 0.2, 0);
				}
			}
		}
	}

	@SubscribeEvent
	public static void onVivant(LivingEvent.LivingUpdateEvent e) {
		LivingEntity x = e.getEntityLiving();
		if (x.world.isRemote || !x.getPersistentData().contains("lemope_fige"))
			return;
		if (x.world.getGameTime() >= x.getPersistentData().getLong("lemope_fige")) {
			if (x instanceof MobEntity)
				((MobEntity) x).setNoAI(x.getPersistentData().getBoolean("lemope_fige_avant"));
			x.getPersistentData().remove("lemope_fige");
			x.getPersistentData().remove("lemope_fige_avant");
		}
	}
}
