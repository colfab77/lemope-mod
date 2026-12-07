package net.mcreator.lemopemod.magie;

import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.TickEvent;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.world.server.ServerWorld;

import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

/**
 * Ce que le joueur sait de la magie élémentaire, gardé même après la mort :
 * écoles ouvertes, sorts appris, mana du grimoire, roue de 10 sorts, recharges, maîtrise de chaque élément,
 * et les effets en cours (ailes, aura, renaissance...).
 *
 * Le mana est lié au Grimoire des Arcanes (séparé du mana du bâton nécromancien) : il faut avoir le grimoire
 * sur soi pour lancer un sort et pour que le mana se recharge. Chaque école ouverte et chaque sort appris
 * agrandit la réserve.
 */
@Mod.EventBusSubscriber
public final class MagieJoueur {
	private static final String CLE = "lemope_magie";
	public static final int ROUE = 10;

	private MagieJoueur() {
	}

	public static CompoundNBT donnees(PlayerEntity p) {
		CompoundNBT persiste = p.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		p.getPersistentData().put(PlayerEntity.PERSISTED_NBT_TAG, persiste);
		CompoundNBT d = persiste.getCompound(CLE);
		persiste.put(CLE, d);
		return d;
	}

	// ------------------------------------------------------------------ savoir

	public static boolean connait(PlayerEntity p, Sort s) {
		byte[] a = donnees(p).getByteArray("appris");
		return s.ordinal() < a.length && a[s.ordinal()] != 0;
	}

	public static int nbAppris(PlayerEntity p) {
		int n = 0;
		for (byte b : donnees(p).getByteArray("appris"))
			if (b != 0)
				n++;
		return n;
	}

	public static boolean ecoleOuverte(PlayerEntity p, Element e) {
		return (donnees(p).getInt("ecoles") & (1 << e.ordinal())) != 0;
	}

	public static int nbEcoles(PlayerEntity p) {
		return Integer.bitCount(donnees(p).getInt("ecoles"));
	}

	/** Ouvre une école (grimoire de l'élément lu). La première école ouverte devient l'élément de cœur. */
	public static boolean ouvrirEcole(ServerPlayerEntity p, Element e) {
		CompoundNBT d = donnees(p);
		if (ecoleOuverte(p, e))
			return false;
		if (d.getInt("ecoles") == 0)
			d.putInt("coeur", e.ordinal() + 1);
		d.putInt("ecoles", d.getInt("ecoles") | (1 << e.ordinal()));
		synchroniser(p);
		return true;
	}

	public static Element coeur(PlayerEntity p) {
		int c = donnees(p).getInt("coeur");
		return c > 0 && c <= Element.values().length ? Element.values()[c - 1] : null;
	}

	/** Les sorts connus d'un rang dans un élément. */
	public static int nbConnus(PlayerEntity p, Element e, int rang) {
		int n = 0;
		for (int i = 0; i < 10; i++) {
			Sort s = Sort.de(e, i);
			if (s.rang() == rang && connait(p, s))
				n++;
		}
		return n;
	}

	/** Pourquoi on ne peut pas encore apprendre ce sort (null = c'est possible). */
	public static String obstacle(PlayerEntity p, Sort s) {
		if (connait(p, s))
			return "Tu connais déjà ce sort.";
		if (!ecoleOuverte(p, s.element))
			return "Lis d'abord le Grimoire " + de(s.element) + " pour ouvrir cette école.";
		int r = s.rang();
		if (r > 0 && nbConnus(p, s.element, r - 1) < 2)
			return "Il faut connaître 2 sorts " + Sort.RANGS[r - 1] + " " + de(s.element) + " avant d'apprendre un sort " + Sort.RANGS[r] + ".";
		return null;
	}

	public static String de(Element e) {
		switch (e) {
			case EAU :
			case AIR :
			case OBSCUR :
				return "de l'" + e.nom;
			case LUMIERE :
			case PLANTE :
			case FOUDRE :
			case GLACE :
			case TERRE :
				return "de la " + e.nom;
			default :
				return "du " + e.nom;
		}
	}

	public static void apprendre(ServerPlayerEntity p, Sort s) {
		CompoundNBT d = donnees(p);
		byte[] a = d.getByteArray("appris");
		if (a.length != Sort.TOUS.length) {
			byte[] b = new byte[Sort.TOUS.length];
			System.arraycopy(a, 0, b, 0, Math.min(a.length, b.length));
			a = b;
		}
		a[s.ordinal()] = 1;
		d.putByteArray("appris", a);
		// rangé tout seul dans la première case libre de la roue
		int[] roue = roue(p);
		boolean range = false;
		for (int i : roue)
			range |= i == s.ordinal();
		for (int i = 0; i < ROUE && !range; i++)
			if (roue[i] < 0) {
				roue[i] = s.ordinal();
				range = true;
			}
		d.putIntArray("roue", roue);
		synchroniser(p);
	}

	public static void toutOublier(ServerPlayerEntity p) {
		CompoundNBT persiste = p.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		persiste.remove(CLE);
		synchroniser(p);
	}

	// ------------------------------------------------------------------ roue

	public static int[] roue(PlayerEntity p) {
		int[] r = donnees(p).getIntArray("roue");
		if (r.length != ROUE) {
			// une ancienne roue (8 cases) garde ses sorts, les nouvelles cases sont vides
			int[] n = new int[ROUE];
			java.util.Arrays.fill(n, -1);
			System.arraycopy(r, 0, n, 0, Math.min(r.length, ROUE));
			r = n;
		}
		return r;
	}

	public static int actif(PlayerEntity p) {
		return Math.floorMod(donnees(p).getInt("actif"), ROUE);
	}

	public static void choisir(ServerPlayerEntity p, int case_) {
		donnees(p).putInt("actif", Math.floorMod(case_, ROUE));
		Sort s = Sort.de(roue(p)[actif(p)]);
		if (s != null)
			p.sendStatusMessage(new StringTextComponent(couleur(s.element) + "✦ " + s.nom + TextFormatting.GRAY + "  (" + s.element.nom + ", "
					+ Sort.RANGS[s.rang()] + ")"), true);
		synchroniser(p);
	}

	public static void assigner(ServerPlayerEntity p, int case_, int sort) {
		if (case_ < 0 || case_ >= ROUE)
			return;
		int[] r = roue(p);
		Sort s = Sort.de(sort);
		if (s != null && !connait(p, s))
			return;
		for (int i = 0; i < ROUE; i++)
			if (r[i] == sort)
				r[i] = -1;
		r[case_] = s == null ? -1 : sort;
		donnees(p).putIntArray("roue", r);
		synchroniser(p);
	}

	public static TextFormatting couleur(Element e) {
		switch (e) {
			case EAU :
				return TextFormatting.BLUE;
			case AIR :
				return TextFormatting.WHITE;
			case TERRE :
				return TextFormatting.GOLD;
			case FEU :
				return TextFormatting.RED;
			case OBSCUR :
				return TextFormatting.DARK_PURPLE;
			case LUMIERE :
				return TextFormatting.YELLOW;
			case PLANTE :
				return TextFormatting.GREEN;
			case FOUDRE :
				return TextFormatting.AQUA;
			default :
				return TextFormatting.DARK_AQUA;
		}
	}

	// ------------------------------------------------------------------ mana

	public static float manaMax(PlayerEntity p) {
		return 100 + 40 * nbEcoles(p) + 4 * nbAppris(p);
	}

	public static float mana(PlayerEntity p) {
		CompoundNBT d = donnees(p);
		if (!d.contains("mana"))
			return manaMax(p);
		return d.getFloat("mana");
	}

	public static void mana(PlayerEntity p, float m) {
		donnees(p).putFloat("mana", Math.max(0, Math.min(manaMax(p), m)));
	}

	/** Le mana se recharge seulement avec le Grimoire des Arcanes sur soi. */
	public static float regen(PlayerEntity p) {
		return 1.5F + 0.05F * nbAppris(p);
	}

	public static boolean aLeGrimoire(PlayerEntity p) {
		Item g = MagieObjets.grimoireArcanes;
		if (g == null)
			return false;
		if (p.getHeldItemOffhand().getItem() == g)
			return true;
		for (ItemStack s : p.inventory.mainInventory)
			if (s.getItem() == g)
				return true;
		return false;
	}

	// ------------------------------------------------------------------ affinités

	/** Réduction de mana liée à ce qu'est le joueur : maîtrise (usage), peuple, élément de cœur. Max 35 %. */
	public static float reduction(PlayerEntity p, Element e) {
		return Math.min(0.35F, maitrise(p, e) + peuple(p, e) + (coeur(p) == e ? 0.1F : 0F));
	}

	/** La maîtrise monte en lançant les sorts de l'élément : 1 % tous les 10 sorts, jusqu'à 20 %. */
	public static float maitrise(PlayerEntity p, Element e) {
		int[] m = donnees(p).getIntArray("maitrise");
		int n = e.ordinal() < m.length ? m[e.ordinal()] : 0;
		return Math.min(0.2F, n / 1000F);
	}

	/** Les peuples qui t'ont accepté t'apprennent leur élément : bonus de 15 %. */
	public static float peuple(PlayerEntity p, Element e) {
		switch (e) {
			case EAU :
				return Lemopemodv2ModVariables.pv(p).afiliation_tortue ? 0.15F : 0F;
			case GLACE :
				return net.mcreator.lemopemod.kobold.KoboldEntity.porteLeCoeur(p) ? 0.15F : 0F;
			case OBSCUR : {
				ItemStack torse = p.getItemStackFromSlot(EquipmentSlotType.CHEST);
				net.minecraft.util.ResourceLocation n = torse.getItem().getRegistryName();
				return n != null && "lemopemodv2".equals(n.getNamespace()) && n.getPath().contains("necro") ? 0.15F : 0F;
			}
			default :
				return 0F;
		}
	}

	public static String peupleTexte(Element e) {
		switch (e) {
			case EAU :
				return "membre de la Tribu de Jade";
			case GLACE :
				return "porter le Cœur du Grand Yéti (les kobolds te servent)";
			case OBSCUR :
				return "porter une robe ou armure de nécromancien";
			default :
				return "(peuple à venir)";
		}
	}

	private static void ajouterMaitrise(PlayerEntity p, Element e) {
		CompoundNBT d = donnees(p);
		int[] m = d.getIntArray("maitrise");
		if (m.length != Element.values().length) {
			int[] n = new int[Element.values().length];
			System.arraycopy(m, 0, n, 0, Math.min(m.length, n.length));
			m = n;
		}
		m[e.ordinal()]++;
		d.putIntArray("maitrise", m);
	}

	public static int cout(PlayerEntity p, Sort s) {
		if (s.element == Element.OBSCUR && etat(p, "eclipse") > 0)
			return 0;
		return Math.max(1, Math.round(s.mana * (1 - reduction(p, s.element))));
	}

	// ------------------------------------------------------------------ effets en cours

	/** Ticks restants d'un effet en cours (0 = aucun). */
	public static int etat(PlayerEntity p, String nom) {
		long fin = donnees(p).getCompound("etats").getLong(nom);
		long t = p.world.getGameTime();
		return fin > t ? (int) (fin - t) : 0;
	}

	public static void etat(PlayerEntity p, String nom, int ticks) {
		CompoundNBT d = donnees(p);
		CompoundNBT e = d.getCompound("etats");
		if (ticks <= 0)
			e.remove(nom);
		else
			e.putLong(nom, p.world.getGameTime() + ticks);
		d.put("etats", e);
		if (p instanceof ServerPlayerEntity)
			synchroniser((ServerPlayerEntity) p);
	}

	public static int recharge(PlayerEntity p, Sort s) {
		long fin = donnees(p).getCompound("recharges").getLong(String.valueOf(s.ordinal()));
		long t = p.world.getGameTime();
		// les anciennes longues recharges (avant le passage au mana seul) ne bloquent plus
		return fin > t ? (int) Math.min(fin - t, s.recharge) : 0;
	}

	// ------------------------------------------------------------------ lancer

	public static void lancerActif(ServerPlayerEntity p) {
		Sort s = Sort.de(roue(p)[actif(p)]);
		if (s == null) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Aucun sort dans cette case : ouvre la roue (Z) et le grimoire."), true);
			return;
		}
		lancer(p, s);
	}

	public static boolean lancer(ServerPlayerEntity p, Sort s) {
		if (!connait(p, s) || p.isSpectator())
			return false;
		boolean createur = p.abilities.isCreativeMode;
		if (!aLeGrimoire(p)) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Il te faut ton Grimoire des Arcanes sur toi : c'est lui qui garde ton mana."), true);
			return false;
		}
		int rc = recharge(p, s);
		if (rc > 0)
			return false; // ½ s entre deux lancers du même sort, sans message
		float f = s.element.puissance(p);
		if (f <= 0) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "La magie " + de(s.element) + " ne répond pas ici."), true);
			return false;
		}
		int cout = cout(p, s);
		if (!createur && mana(p) < cout) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Pas assez de mana (" + cout + " nécessaires)."), true);
			return false;
		}
		ItemStack reactif = ItemStack.EMPTY;
		if (s.reactif > 0 && !createur) {
			Item besoin = s.reactif == 1 ? MagieObjets.item(s.element.essence) : MagieObjets.item(s.element.cristal);
			for (ItemStack it : p.inventory.mainInventory)
				if (besoin != null && it.getItem() == besoin) {
					reactif = it;
					break;
				}
			if (reactif.isEmpty()) {
				p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Il te faut " + s.reactifTexte() + " pour ce sort."), true);
				return false;
			}
		}
		Ctx c = new Ctx(p, s, f);
		boolean ok;
		try {
			ok = Sorts.lancer(c);
		} catch (Exception ex) {
			org.apache.logging.log4j.LogManager.getLogger("lemope").error("Sort " + s.name() + " en erreur", ex);
			ok = false;
		}
		if (!ok) {
			if (c.raison != null)
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + c.raison), true);
			return false;
		}
		if (!createur) {
			mana(p, mana(p) - cout);
			if (!reactif.isEmpty())
				reactif.shrink(1);
		}
		CompoundNBT d = donnees(p);
		CompoundNBT r = d.getCompound("recharges");
		r.putLong(String.valueOf(s.ordinal()), p.world.getGameTime() + s.recharge);
		d.put("recharges", r);
		ajouterMaitrise(p, s.element);
		p.swingArm(net.minecraft.util.Hand.MAIN_HAND);
		flourish(p, s, f);
		synchroniser(p);
		return true;
	}

	/** Le geste du lanceur : un cercle runique s'ouvre à ses pieds, sa main crépite ; les grands sorts font trembler le sol. */
	private static void flourish(ServerPlayerEntity p, Sort s, float f) {
		net.minecraft.world.server.ServerWorld w = p.getServerWorld();
		int rang = s.rang();
		SortEntity e = SortEntity.creer(w, Sort.de(s.element, 0), SortEntity.CERCLE, p.getPosX(), p.getPosY() + 0.04, p.getPosZ(), 1.1F + rang * 0.6F,
				14 + rang * 6).lancePar(p, f);
		w.addEntity(e);
		net.minecraft.util.math.vector.Vector3d main = p.getEyePosition(1F).add(p.getLookVec().scale(0.7)).add(0, -0.3, 0);
		net.minecraft.particles.IParticleData part;
		switch (s.element) {
			case EAU :
				part = net.minecraft.particles.ParticleTypes.SPLASH;
				break;
			case AIR :
				part = net.minecraft.particles.ParticleTypes.CLOUD;
				break;
			case FEU :
				part = net.minecraft.particles.ParticleTypes.FLAME;
				break;
			case OBSCUR :
				part = net.minecraft.particles.ParticleTypes.SMOKE;
				break;
			case LUMIERE :
				part = net.minecraft.particles.ParticleTypes.END_ROD;
				break;
			case PLANTE :
				part = net.minecraft.particles.ParticleTypes.HAPPY_VILLAGER;
				break;
			case GLACE :
				part = net.minecraft.particles.ParticleTypes.ITEM_SNOWBALL;
				break;
			default :
				part = net.minecraft.particles.ParticleTypes.ENCHANTED_HIT;
				break;
		}
		w.spawnParticle(part, main.x, main.y, main.z, 6 + rang * 6, 0.15, 0.15, 0.15, 0.04);
		w.spawnParticle(net.minecraft.particles.ParticleTypes.ENCHANT, p.getPosX(), p.getPosY() + 0.3, p.getPosZ(), 10 + rang * 15, 0.6, 0.2, 0.6, 0.6);
		if (rang >= 2)
			MagieReseau.envoyerSecousse(w, p.getPositionVec(), rang == 3 ? 48 : 16, rang == 3 ? 40 : 12, rang == 3 ? 1.2F : 0.35F);
		if (rang == 3) {
			w.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), net.minecraft.util.SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL,
					net.minecraft.util.SoundCategory.PLAYERS, 2F, 0.5F);
			w.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), net.minecraft.util.SoundEvents.BLOCK_END_PORTAL_SPAWN,
					net.minecraft.util.SoundCategory.PLAYERS, 0.6F, 1.4F);
		} else
			w.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), net.minecraft.util.SoundEvents.ENTITY_EVOKER_CAST_SPELL,
					net.minecraft.util.SoundCategory.PLAYERS, 0.35F, 1.4F + w.rand.nextFloat() * 0.3F);
	}

	// ------------------------------------------------------------------ synchro

	public static void synchroniser(ServerPlayerEntity p) {
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), MagieReseau.Etat.de(p));
	}

	// ------------------------------------------------------------------ événements

	@SubscribeEvent
	public static void onTick(TickEvent.PlayerTickEvent e) {
		if (e.phase != TickEvent.Phase.END || e.player.world.isRemote || !(e.player instanceof ServerPlayerEntity))
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) e.player;
		CompoundNBT d = donnees(p);
		if (d.getInt("ecoles") == 0)
			return;
		SortsTick.joueur(p);
		if (p.ticksExisted % 20 == 0) {
			float m = mana(p), max = manaMax(p);
			if (m < max && aLeGrimoire(p)) {
				mana(p, m + regen(p));
				synchroniser(p);
			} else if (p.ticksExisted % 100 == 0)
				synchroniser(p);
		}
	}

	@SubscribeEvent
	public static void onConnexion(PlayerEvent.PlayerLoggedInEvent e) {
		if (e.getPlayer() instanceof ServerPlayerEntity) {
			ServerPlayerEntity p = (ServerPlayerEntity) e.getPlayer();
			// un vol de sort ne survit pas à une déconnexion
			if (donnees(p).getBoolean("vol") && !p.abilities.isCreativeMode && !p.isSpectator()) {
				p.abilities.allowFlying = false;
				p.abilities.isFlying = false;
				p.sendPlayerAbilities();
				donnees(p).remove("vol");
			}
			synchroniser(p);
		}
	}

	@SubscribeEvent
	public static void onRenaissance(PlayerEvent.PlayerRespawnEvent e) {
		if (e.getPlayer() instanceof ServerPlayerEntity)
			synchroniser((ServerPlayerEntity) e.getPlayer());
	}

	@SubscribeEvent
	public static void onChangeMonde(PlayerEvent.PlayerChangedDimensionEvent e) {
		if (e.getPlayer() instanceof ServerPlayerEntity)
			synchroniser((ServerPlayerEntity) e.getPlayer());
	}

	/** Bond du vent, Plume, Geyser... : pas de dégâts de chute. */
	@SubscribeEvent
	public static void onChute(LivingFallEvent e) {
		if (e.getEntityLiving() instanceof PlayerEntity && etat((PlayerEntity) e.getEntityLiving(), "sans_chute") > 0)
			e.setDamageMultiplier(0);
	}

	/** Peau de braise, Armure de givre, Champ statique : on blesse celui qui frappe. */
	@SubscribeEvent
	public static void onBlesse(LivingHurtEvent e) {
		if (!(e.getEntityLiving() instanceof ServerPlayerEntity))
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) e.getEntityLiving();
		Entity src = e.getSource().getTrueSource();
		if (src instanceof LivingEntity && src != p) {
			LivingEntity a = (LivingEntity) src;
			if (etat(p, "braise") > 0)
				a.setFire(4);
			if (etat(p, "armure_givre") > 0) {
				a.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 2));
				if (p.world instanceof ServerWorld)
					((ServerWorld) p.world).spawnParticle(ParticleTypes.ITEM_SNOWBALL, a.getPosX(), a.getPosY() + 1, a.getPosZ(), 12, 0.3, 0.5, 0.3, 0.05);
			}
		}
		if (etat(p, "braise") > 0 && e.getSource().isFireDamage())
			e.setCanceled(true);
	}

	/** Voile d'ombre : attaquer brise l'invisibilité. */
	@SubscribeEvent
	public static void onAttaque(LivingAttackEvent e) {
		Entity src = e.getSource().getTrueSource();
		if (src instanceof ServerPlayerEntity && etat((PlayerEntity) src, "voile") > 0) {
			PlayerEntity p = (PlayerEntity) src;
			etat(p, "voile", 0);
			p.removePotionEffect(Effects.INVISIBILITY);
		}
	}

	/** Renaissance du phénix. */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void onMort(LivingDeathEvent e) {
		if (!(e.getEntityLiving() instanceof ServerPlayerEntity))
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) e.getEntityLiving();
		if (etat(p, "phenix") <= 0 || e.getSource() == DamageSource.OUT_OF_WORLD)
			return;
		e.setCanceled(true);
		etat(p, "phenix", 0);
		p.setHealth(p.getMaxHealth() / 2);
		p.extinguish();
		p.clearActivePotions();
		p.addPotionEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 200, 0));
		p.addPotionEffect(new EffectInstance(Effects.REGENERATION, 100, 1));
		ServerWorld w = (ServerWorld) p.world;
		w.spawnParticle(ParticleTypes.FLAME, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 120, 0.8, 1.2, 0.8, 0.12);
		w.spawnParticle(ParticleTypes.LAVA, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 20, 0.6, 0.6, 0.6, 0.1);
		w.playSound(null, p.getPosition(), SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 1F, 0.8F);
		w.playSound(null, p.getPosition(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 1F, 0.6F);
		w.addEntity(SortEntity.creer(w, Sort.PHENIX, SortEntity.AILES, p.getPosX(), p.getPosY(), p.getPosZ(), 2.2F, 60).suivre(p));
		for (LivingEntity m : w.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(5), x -> Ctx.ennemi(p, x))) {
			m.setFire(6);
			m.attackEntityFrom(DamageSource.causeIndirectMagicDamage(p, p), 8);
		}
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Tu renais de tes cendres !"), true);
	}
}
