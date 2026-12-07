package net.mcreator.lemopemod.magie;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;

import java.util.Random;

/**
 * Les particules des sorts, côté joueur seulement (aucun coût pour le serveur).
 * Le gros du visuel est dessiné par SortRendu (cercles, orbes, colonnes, créatures) : les particules ajoutent la vie autour.
 */
public final class SortsParticules {
	private SortsParticules() {
	}

	private static IParticleData principale(Element e, Random r) {
		switch (e) {
			case EAU :
				return r.nextBoolean() ? ParticleTypes.SPLASH : ParticleTypes.DRIPPING_WATER;
			case AIR :
				return ParticleTypes.CLOUD;
			case TERRE :
				return new BlockParticleData(ParticleTypes.BLOCK, Blocks.DIRT.getDefaultState());
			case FEU :
				return r.nextInt(4) == 0 ? ParticleTypes.SMOKE : ParticleTypes.FLAME;
			case OBSCUR :
				return r.nextBoolean() ? ParticleTypes.SQUID_INK : ParticleTypes.PORTAL;
			case LUMIERE :
				return ParticleTypes.END_ROD;
			case PLANTE :
				return r.nextBoolean() ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.COMPOSTER;
			case FOUDRE :
				return r.nextBoolean() ? ParticleTypes.ENCHANTED_HIT : ParticleTypes.FIREWORK;
			default :
				return r.nextBoolean() ? ParticleTypes.ITEM_SNOWBALL : ParticleTypes.WHITE_ASH;
		}
	}

	private static RedstoneParticleData couleur(Element e, float taille) {
		return new RedstoneParticleData(e.r(), e.g(), e.b(), taille);
	}

	public static void tick(SortEntity s) {
		World w = s.world;
		Random r = w.rand;
		Sort sort = s.sort();
		Element el = sort.element;
		double x = s.getPosX(), y = s.getPosY(), z = s.getPosZ();
		float t = s.taille();
		int age = s.ticksExisted;
		switch (s.forme()) {
			case SortEntity.ORBE : {
				Vector3d m = s.getMotion();
				if (sort == Sort.LUEUR) {
					if (age % 3 == 0)
						w.addParticle(ParticleTypes.END_ROD, x + (r.nextDouble() - 0.5) * 0.3, y, z + (r.nextDouble() - 0.5) * 0.3, 0, -0.01, 0);
					break;
				}
				if (sort == Sort.METEORE || sort == Sort.COEUR_VOLCAN) {
					for (int i = 0; i < 6; i++)
						w.addParticle(i % 2 == 0 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, x - m.x * r.nextDouble(), y - m.y * r.nextDouble(),
								z - m.z * r.nextDouble(), (r.nextDouble() - 0.5) * 0.1, 0.05, (r.nextDouble() - 0.5) * 0.1);
					w.addParticle(ParticleTypes.LAVA, x, y, z, 0, 0, 0);
					break;
				}
				w.addParticle(principale(el, r), x - m.x * 0.5, y - m.y * 0.5, z - m.z * 0.5, 0, 0, 0);
				w.addParticle(couleur(el, 1.2F), x, y, z, 0, 0, 0);
				if (sort == Sort.BOULE_FOUDRE && age % 2 == 0)
					for (int i = 0; i < 3; i++)
						w.addParticle(ParticleTypes.FIREWORK, x, y, z, (r.nextDouble() - 0.5) * 0.4, (r.nextDouble() - 0.5) * 0.4, (r.nextDouble() - 0.5) * 0.4);
				break;
			}
			case SortEntity.CERCLE : {
				if (age % 3 != 0)
					break;
				double a = r.nextDouble() * Math.PI * 2, d = t * (0.3 + r.nextDouble() * 0.7);
				double px = x + Math.cos(a) * d, pz = z + Math.sin(a) * d;
				switch (sort) {
					case SABLES_MOUVANTS :
						w.addParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.SAND.getDefaultState()), px, y + 0.1, pz, 0, 0.1, 0);
						break;
					case MAINS_OMBRE :
					case ECLIPSE :
						w.addParticle(ParticleTypes.LARGE_SMOKE, px, y + 0.1, pz, 0, 0.06, 0);
						w.addParticle(ParticleTypes.SQUID_INK, px, y + 0.3, pz, 0, 0.04, 0);
						break;
					case SPORES :
						w.addParticle(ParticleTypes.CRIMSON_SPORE, px, y + 0.3, pz, 0, 0.02, 0);
						w.addParticle(ParticleTypes.WARPED_SPORE, px, y + 0.6, pz, 0, 0.02, 0);
						break;
					case BLIZZARD :
					case ERE_GLACIAIRE :
						for (int i = 0; i < 6; i++)
							w.addParticle(ParticleTypes.ITEM_SNOWBALL, x + (r.nextDouble() - 0.5) * t * 2, y + 4 + r.nextDouble() * 3,
									z + (r.nextDouble() - 0.5) * t * 2, 0.2, -0.3, 0.1);
						w.addParticle(ParticleTypes.CLOUD, px, y + 1, pz, 0.15, 0, 0.05);
						break;
					case COEUR_VOLCAN :
						w.addParticle(ParticleTypes.LAVA, px, y + 0.2, pz, 0, 0, 0);
						w.addParticle(ParticleTypes.LARGE_SMOKE, px, y + 0.5, pz, 0, 0.05, 0);
						break;
					case SANCTUAIRE :
						w.addParticle(ParticleTypes.END_ROD, px, y + 0.2, pz, 0, 0.05, 0);
						break;
					default :
						w.addParticle(couleur(el, 1F), px, y + 0.15, pz, 0, 0, 0);
						if (r.nextInt(3) == 0)
							w.addParticle(principale(el, r), px, y + 0.2, pz, 0, 0.03, 0);
				}
				break;
			}
			case SortEntity.COLONNE : {
				double h = Math.max(4, s.compteur);
				int n = sort == Sort.OURAGAN ? 6 : 2;
				for (int i = 0; i < n; i++) {
					double hy = r.nextDouble() * h;
					double ray = t * (sort == Sort.TOURBILLON || sort == Sort.OURAGAN ? 0.3 + hy / h * 0.9 : 0.8);
					double a = age * 0.4 + r.nextDouble() * Math.PI * 2;
					IParticleData p = sort == Sort.GEYSER || sort == Sort.APPEL_PLUIE ? ParticleTypes.SPLASH
							: sort == Sort.JUGEMENT || sort == Sort.SANCTUAIRE || sort == Sort.APPEL_AUBE ? ParticleTypes.END_ROD
									: sort == Sort.APPEL_NUIT ? ParticleTypes.SQUID_INK : principale(el, r);
					w.addParticle(p, x + Math.cos(a) * ray, y + hy, z + Math.sin(a) * ray, -Math.sin(a) * 0.2, 0.15, Math.cos(a) * 0.2);
				}
				if (sort == Sort.TOURBILLON && w.getBiome(s.getPosition()).getCategory() == net.minecraft.world.biome.Biome.Category.DESERT)
					w.addParticle(new BlockParticleData(ParticleTypes.BLOCK, Blocks.SAND.getDefaultState()), x, y + r.nextDouble() * 4, z, 0, 0.3, 0);
				break;
			}
			case SortEntity.NAPPE : {
				double l = t / 2;
				Vector3d dir = Vector3d.fromPitchYaw(0, s.rotationYaw);
				Vector3d cote = new Vector3d(-dir.z, 0, dir.x);
				for (int i = 0; i < 4; i++) {
					double k = (r.nextDouble() - 0.5) * 2 * l;
					double px = x + cote.x * k, pz = z + cote.z * k, py = y + r.nextDouble() * 2;
					if (sort == Sort.MUR_FLAMMES)
						w.addParticle(r.nextInt(3) == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME, px, y + r.nextDouble() * 0.5, pz, 0, 0.12, 0);
					else if (sort == Sort.MUR_RONCES)
						w.addParticle(ParticleTypes.COMPOSTER, px, py, pz, 0, 0, 0);
					else if (sort == Sort.BOURRASQUE)
						w.addParticle(ParticleTypes.CLOUD, px, py, pz, dir.x * 0.3, 0, dir.z * 0.3);
					else
						w.addParticle(ParticleTypes.SPLASH, px, py + 0.5, pz, dir.x * 0.3, 0.1, dir.z * 0.3);
				}
				break;
			}
			case SortEntity.BULLE : {
				if (age % 2 != 0)
					break;
				double a = r.nextDouble() * Math.PI * 2, b = (r.nextDouble() - 0.5) * Math.PI;
				double px = x + Math.cos(a) * Math.cos(b) * t, py = y + Math.sin(b) * t, pz = z + Math.sin(a) * Math.cos(b) * t;
				if (sort == Sort.BULLE_PRISON || sort == Sort.BULLE_AIR)
					w.addParticle(ParticleTypes.BUBBLE_POP, px, py, pz, 0, 0.02, 0);
				else if (sort == Sort.VIDE_AIR)
					w.addParticle(ParticleTypes.CLOUD, px, py, pz, (x - px) * 0.1, (y - py) * 0.1, (z - pz) * 0.1);
				else if (sort == Sort.LIANES)
					w.addParticle(ParticleTypes.HAPPY_VILLAGER, px, py, pz, 0, 0, 0);
				else
					w.addParticle(principale(el, r), px, py, pz, 0, 0, 0);
				break;
			}
			case SortEntity.AURA : {
				if (age % 3 != 0)
					break;
				double a = age * 0.3;
				IParticleData p = sort == Sort.PEAU_BRAISE ? ParticleTypes.FLAME
						: sort == Sort.MANTEAU_VENT || sort == Sort.COURSE_ZEPHYR ? ParticleTypes.CLOUD
								: sort == Sort.CHAMP_STATIQUE || sort == Sort.SURVOLTE ? ParticleTypes.ENCHANTED_HIT
										: sort == Sort.EGIDE ? ParticleTypes.END_ROD : couleur(el, 0.9F);
				w.addParticle(p, x + Math.cos(a) * t, y + 0.2 + r.nextDouble() * 1.6, z + Math.sin(a) * t, 0, 0.01, 0);
				break;
			}
			case SortEntity.AILES : {
				if (age % 2 == 0) {
					Entity porteur = s.suivi();
					double yaw = Math.toRadians(porteur != null ? porteur.rotationYaw : 0);
					double bx = Math.sin(yaw) * 0.4, bz = -Math.cos(yaw) * 0.4;
					IParticleData p = sort == Sort.PHENIX ? ParticleTypes.FLAME : sort == Sort.AILES_VENT ? ParticleTypes.CLOUD : ParticleTypes.END_ROD;
					w.addParticle(p, x + bx + (r.nextDouble() - 0.5) * 2, y + 1.3 + r.nextDouble() * 0.6, z + bz + (r.nextDouble() - 0.5) * 2, 0, -0.02, 0);
				}
				break;
			}
			case SortEntity.SOUFFLE : {
				Entity porteur = s.suivi();
				if (porteur == null || s.compteur < 0 && age > 12)
					break;
				Vector3d o = porteur.getEyePosition(1F), dir = porteur.getLookVec();
				int n = sort == Sort.SOUFFLE_DRAGON ? 10 : 14;
				for (int i = 0; i < n; i++) {
					double v = sort == Sort.SOUFFLE_DRAGON ? 1.0 + r.nextDouble() * 0.9 : 0.6 + r.nextDouble() * 0.6;
					Vector3d d = dir.add((r.nextDouble() - 0.5) * 0.35, (r.nextDouble() - 0.5) * 0.35, (r.nextDouble() - 0.5) * 0.35).normalize().scale(v);
					IParticleData p = sort == Sort.SOUFFLE_DRAGON ? (r.nextInt(5) == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME)
							: (r.nextBoolean() ? ParticleTypes.ITEM_SNOWBALL : ParticleTypes.CLOUD);
					w.addParticle(p, o.x + dir.x * 0.8, o.y + dir.y * 0.8 - 0.2, o.z + dir.z * 0.8, d.x, d.y, d.z);
				}
				break;
			}
			case SortEntity.CREATURE : {
				if (age < 20)
					w.addParticle(new BlockParticleData(ParticleTypes.BLOCK, s.bloc()), x + (r.nextDouble() - 0.5) * 2 * t, y + 0.1,
							z + (r.nextDouble() - 0.5) * 2 * t, 0, 0.2, 0);
				if (sort == Sort.DOUBLE_OMBRE && age % 2 == 0)
					w.addParticle(ParticleTypes.LARGE_SMOKE, x + (r.nextDouble() - 0.5) * 0.6, y + r.nextDouble() * 1.8, z + (r.nextDouble() - 0.5) * 0.6, 0,
							0.02, 0);
				if (sort == Sort.SENTINELLE_GIVRE && age % 4 == 0)
					w.addParticle(ParticleTypes.ITEM_SNOWBALL, x, y + 2.5, z, 0, 0.05, 0);
				if (sort == Sort.EVEIL_FORET && age % 6 == 0)
					w.addParticle(ParticleTypes.COMPOSTER, x + (r.nextDouble() - 0.5) * 3, y + 4 + r.nextDouble() * 2, z + (r.nextDouble() - 0.5) * 3, 0,
							-0.05, 0);
				break;
			}
			default :
				break;
		}
	}
}
