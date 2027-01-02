package net.mcreator.lemopemod.equilibre;

import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.CombatRules;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;

import net.mcreator.lemopemod.invocation.Invocations;
import net.mcreator.lemopemod.rat.RatTribuEntity;

import java.util.HashMap;
import java.util.Map;

/**
 * La puissance des boss et des creatures legendaires, reglee a un seul endroit.
 *
 * - Vie : Minecraft plafonne la vie a 1024. Au-dela, la creature encaisse mieux (les degats recus sont divises), ce qui revient au meme.
 * - Coups : tous ses degats (morsure et attaques speciales) sont multiplies.
 * - Percee : une armure enchantee de Minecraft annule plus de 90 % des degats. Une creature d'une etape en fait donc toujours passer une
 *   part, d'autant plus grande que l'armure portee est d'une etape ancienne.
 *
 * Les betes apprivoisees ou invoquees par un joueur gardent leurs valeurs d'origine.
 */
@Mod.EventBusSubscriber
public final class Puissance {
	private static final class Profil {
		final Etape etape;
		/** Lache le materiau de l'etape suivante. */
		final boolean boss;
		/** Vie et coup voulus (absolus), ou facteurs si relatif. 0 = comme avant. */
		final double vie, coup;
		final boolean relatif;

		Profil(Etape etape, boolean boss, double vie, double coup, boolean relatif) {
			this.etape = etape;
			this.boss = boss;
			this.vie = vie;
			this.coup = coup;
			this.relatif = relatif;
		}
	}

	private static final Map<String, Profil> PROFILS = new HashMap<>();

	private static void boss(Etape e, String nom, double vie, double coup) {
		PROFILS.put(nom, new Profil(e, true, vie, coup, false));
	}

	private static void sbire(Etape e, String nom, double vie, double coup) {
		PROFILS.put(nom, new Profil(e, false, vie, coup, false));
	}

	private static void legende(Etape e, double facteurVie, double facteurCoup, String... noms) {
		for (String nom : noms)
			PROFILS.put(nom, new Profil(e, true, facteurVie, facteurCoup, true));
	}

	static {
		// ---- les tortues (premier pays) : on y arrive en fer
		boss(Etape.TORTUES, "papillongeantboss", 500, 12);
		sbire(Etape.TORTUES, "igrogne", 140, 9);
		sbire(Etape.TORTUES, "beezdardar", 110, 8);

		// ---- Valse Macabre : la lignee des squelettes et les vampires sont la reference, leurs chiffres ne changent pas
		for (String nom : new String[]{"chevalierboss", "geantsquelette", "trexsquelettique", "dragonsquelette", "dragonsqueletteroyal",
				"reinedessquelettes", "empereurdessquelettes", "exsangue_premier_ne", "seigneur_maitre"})
			boss(Etape.VALSE, nom, 0, 0);
		boss(Etape.VALSE, "matriarche", 900, 17);
		boss(Etape.VALSE, "gobelin_roi", 900, 18);
		boss(Etape.VALSE, "champignon_chef", 950, 18);
		boss(Etape.VALSE, "feuille_reine", 900, 17);
		boss(Etape.VALSE, "pillard_roi", 500, 18);
		boss(Etape.VALSE, "noel_pere", 900, 18);
		boss(Etape.VALSE, "noel_fouettard", 500, 15);
		boss(Etape.VALSE, "serpent_plumes", 800, 20);
		sbire(Etape.VALSE, "loup_garou", 420, 20);
		sbire(Etape.VALSE, "mimique", 180, 16);

		// ---- Neiges
		boss(Etape.NEIGE, "grandyeti", 1200, 22);
		boss(Etape.NEIGE, "fenrir", 1600, 26);
		boss(Etape.NEIGE, "geant_jarl", 1500, 28);
		boss(Etape.NEIGE, "volf", 900, 22);
		boss(Etape.NEIGE, "serpent_glace", 900, 24);
		boss(Etape.NEIGE, "serpent_collerette", 1100, 26);
		sbire(Etape.NEIGE, "geant_guerriere", 700, 22);
		sbire(Etape.NEIGE, "geant_berserker", 800, 25);
		sbire(Etape.NEIGE, "troll_deux_tetes", 650, 23);
		sbire(Etape.NEIGE, "yeti_corne", 450, 20);
		sbire(Etape.NEIGE, "decharne", 480, 20);
		// les pandas : ils n'attaquent pas les premiers, mais qui les provoque doit le regretter
		sbire(Etape.NEIGE, "panda_sentinelle", 130, 17);
		sbire(Etape.NEIGE, "panda_lutteur", 260, 20);
		sbire(Etape.NEIGE, "panda_maitre_the", 110, 14);
		sbire(Etape.NEIGE, "panda_eclaireuse", 80, 11);
		sbire(Etape.NEIGE, "panda_general", 480, 24);
		sbire(Etape.NEIGE, "tigre_blanc", 260, 20);
		sbire(Etape.NEIGE, "tigre_feu", 380, 23);

		// ---- Deserts
		boss(Etape.DESERT, "taureau_celeste", 1900, 32);
		boss(Etape.DESERT, "golem_ancien", 1500, 28);
		boss(Etape.DESERT, "sphinx_scorpion", 2200, 34);
		boss(Etape.DESERT, "egypte_hierophante", 1100, 22);
		boss(Etape.DESERT, "hydre_du_marais", 1700, 30);
		boss(Etape.DESERT, "ver_des_sables", 1200, 28);
		boss(Etape.DESERT, "serpent_sonnette", 1200, 28);
		boss(Etape.DESERT, "basilic", 1600, 32);
		boss(Etape.DESERT, "minotaure", 1300, 30);
		sbire(Etape.DESERT, "egypte_gardien", 300, 24);
		sbire(Etape.DESERT, "egypte_garde", 160, 18);
		sbire(Etape.DESERT, "egypte_pretresse", 110, 15);
		sbire(Etape.DESERT, "egypte_soldat", 70, 13);
		// les lezards : le peuple de l'hydre du marais, donc de la meme etape qu'elle
		sbire(Etape.DESERT, "lezard_eclaireur", 75, 11);
		sbire(Etape.DESERT, "lezard_jaguar", 130, 17);
		sbire(Etape.DESERT, "lezard_aigle", 110, 16);
		sbire(Etape.DESERT, "lezard_gardien", 300, 24);
		sbire(Etape.DESERT, "lezard_pretre", 110, 14);
		sbire(Etape.DESERT, "lezard_empereur", 480, 25);
		sbire(Etape.DESERT, "lezard_de_guerre", 160, 16);
		sbire(Etape.DESERT, "crapaud_tonnerre", 240, 19);
		// les grenouilles : leur peuple frere, au meme niveau
		sbire(Etape.DESERT, "grenouille_sauteur", 90, 12);
		sbire(Etape.DESERT, "grenouille_lame", 120, 16);
		sbire(Etape.DESERT, "grenouille_chevalier", 170, 18);
		sbire(Etape.DESERT, "grenouille_rempart", 340, 24);
		sbire(Etape.DESERT, "grenouille_chamane", 120, 14);
		sbire(Etape.DESERT, "grenouille_reine", 480, 25);
		sbire(Etape.DESERT, "libellule_des_brumes", 160, 16);

		// ---- Legendes : rares, un palier a elles seules (sauvages seulement)
		boss(Etape.SOMMET, "kraken", 2600, 36);
		legende(Etape.VALSE, 1.3, 1.2, "phenix"); // deja dur : il vole et demande un arc
		legende(Etape.VALSE, 3, 1.8, "chuchoteur_ombres", "dragon_sombrevol", "dragon_nuit", "dragon_jungle");
		legende(Etape.NEIGE, 4, 1.8, "dragon_glace", "dragon_eau", "dragon_lent", "dragon_fleur", "dragon_nocturn");
		legende(Etape.DESERT, 4.5, 1.9, "dragon_terre", "dragon_sable", "dragon_simoun", "tarasque", "dragon_vouivre", "dragon_wyverne");
		legende(Etape.SOMMET, 5.5, 2, "dragon_feu", "dragon_acier", "dragon_dore", "dragon_long", "dragon_lumiere");
	}

	private Puissance() {
	}

	private static String nom(Entity e) {
		ResourceLocation id = e.getType().getRegistryName();
		return id == null || !"lemopemodv2".equals(id.getNamespace()) ? "" : id.getPath();
	}

	private static boolean apprivoise(Entity e) {
		return e instanceof TameableEntity && ((TameableEntity) e).isTamed() || e instanceof RatTribuEntity && !((RatTribuEntity) e).sauvage();
	}

	private static Profil profil(Entity e) {
		if (!(e instanceof LivingEntity))
			return null;
		Profil p = PROFILS.get(nom(e));
		return p == null || apprivoise(e) || Invocations.estAmi(e) ? null : p;
	}

	private static double solidite(Profil p, LivingEntity e) {
		if (p.vie <= 0)
			return 1;
		double f = p.relatif ? p.vie : p.vie / Math.max(1, e.getMaxHealth());
		return Math.max(1, f * p.etape.corrigerVie());
	}

	private static double force(Profil p, LivingEntity e) {
		if (p.coup <= 0)
			return 1;
		double f = p.coup;
		if (!p.relatif) {
			if (e.getAttribute(Attributes.ATTACK_DAMAGE) == null)
				return 1;
			f = p.coup / Math.max(1, e.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue());
		}
		return Math.max(1, f * p.etape.corrigerCoup());
	}

	/** Par combien ses degats sont multiplies (1 = comme a l'origine). */
	public static double facteurCoup(LivingEntity e) {
		Profil p = profil(e);
		return p == null ? 1 : force(p, e);
	}

	/** La vraie vie d'une creature : celle de Minecraft (1024 au plus) et ce qu'elle encaisse en plus. Pour le bestiaire. */
	public static double vie(LivingEntity e) {
		Profil p = profil(e);
		return e.getMaxHealth() * (p == null ? 1 : solidite(p, e));
	}

	/** Les degats de sa morsure, une fois regles (0 : elle n'attaque pas). Pour le bestiaire. */
	public static double coup(LivingEntity e) {
		if (e.getAttribute(Attributes.ATTACK_DAMAGE) == null)
			return 0;
		Profil p = profil(e);
		return e.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() * (p == null ? 1 : force(p, e));
	}

	// ------------------------------------------------------------------ armures
	/** Le niveau d'une piece d'armure : 2 = armure du deuxieme pays, 3 = du troisieme... Un demi-point = la meilleure de son pays. */
	public static double niveau(ItemStack pile) {
		Item i = pile.getItem();
		if (!(i instanceof ArmorItem))
			return 0;
		ResourceLocation id = i.getRegistryName();
		if (id != null && "lemopemodv2".equals(id.getNamespace())) {
			String n = id.getPath();
			if (n.startsWith("armure_oricron")) // materiau legendaire de la fin du jeu
				return Etape.SOMMET.rang();
			if (n.startsWith("givrelithearmure"))
				return Etape.NEIGE.rang() + 0.5;
			if (n.startsWith("armureroidessquelette") || n.startsWith("armureguerriernecomancien"))
				return Etape.VALSE.rang() + 0.5;
			if (n.startsWith("armuresquelette_") || n.startsWith("robenecromancien") || n.startsWith("tetedragon") || n.startsWith("armure_maudit")
					|| n.startsWith("armure_briseur") || n.startsWith("armure_porte_serment") || n.startsWith("armure_faucheur"))
				return Etape.VALSE.rang();
			if (n.startsWith("armurepapillon") || n.startsWith("samourai_tortue") || n.startsWith("voyageur_tortue")) // faites pour leur pouvoir, pas pour se battre
				return Etape.TORTUES.rang();
		}
		// Minecraft et autres mods : selon la robustesse (diamant 2, netherite 3)
		float r = ((ArmorItem) i).getArmorMaterial().getToughness();
		return r >= 8 ? 4 : r >= 5 ? 3 : r >= 3 ? 2 : r >= 2 ? 1.5 : 1;
	}

	public static double niveauPorte(LivingEntity e) {
		double total = 0;
		for (EquipmentSlotType place : EquipmentSlotType.values())
			if (place.getSlotType() == EquipmentSlotType.Group.ARMOR)
				total += niveau(e.getItemStackFromSlot(place));
		return total / 4;
	}

	/** Part des degats qui passe toujours, selon le retard de l'armure sur la creature. */
	private static double percee(double retard) {
		return retard <= -1 ? 0.06 : retard <= 0 ? 0.13 + 0.07 * retard : Math.min(0.42, 0.13 + 0.1 * retard);
	}

	// ------------------------------------------------------------------ combat
	private static boolean absolu(DamageSource s) {
		return s == DamageSource.OUT_OF_WORLD || s.canHarmInCreative();
	}

	/** Avant les autres regles des boss (mi-vie, fureur...), qui lisent ainsi les vrais degats. */
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void regler(LivingHurtEvent event) {
		LivingEntity victime = event.getEntityLiving();
		DamageSource source = event.getSource();
		if (victime.world.isRemote || absolu(source))
			return;
		double d = event.getAmount();
		Entity qui = source.getTrueSource();
		Profil attaquant = qui == null || qui == victime ? null : profil(qui);
		if (attaquant != null) {
			double f = force(attaquant, (LivingEntity) qui);
			// les compagnons du joueur n'ont pas ses armures : ils ne prennent que la moitie de la hausse
			if (apprivoise(victime))
				f = (1 + f) / 2;
			d *= f;
		}
		Profil defenseur = profil(victime);
		if (defenseur != null)
			d /= solidite(defenseur, victime);
		event.setAmount((float) d);
	}

	/** Le coup en cours : ce qui doit encore passer apres l'armure. */
	private static LivingEntity perce;
	private static float reste;

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void percer(LivingHurtEvent event) {
		LivingEntity victime = event.getEntityLiving();
		if (victime.world.isRemote)
			return;
		perce = null;
		if (!(victime instanceof PlayerEntity))
			return;
		DamageSource source = event.getSource();
		Entity qui = source.getTrueSource();
		Profil p = qui == null || absolu(source) ? null : profil(qui);
		if (p == null)
			return;
		float brut = event.getAmount(), passe = brut;
		if (!source.isUnblockable())
			passe = CombatRules.getDamageAfterAbsorb(passe, victime.getTotalArmorValue(), (float) victime.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
		if (!source.isDamageAbsolute()) {
			int k = EnchantmentHelper.getEnchantmentModifierDamage(victime.getArmorInventoryList(), source);
			if (k > 0)
				passe = CombatRules.getDamageAfterMagicAbsorb(passe, k);
		}
		float manque = (float) (brut * percee(p.etape.rang() - niveauPorte(victime))) - passe;
		if (manque <= 0)
			return;
		EffectInstance resistance = victime.getActivePotionEffect(Effects.RESISTANCE);
		if (resistance != null)
			manque *= Math.max(0, 1 - 0.2F * (resistance.getAmplifier() + 1));
		perce = victime;
		reste = manque;
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void apresArmure(LivingDamageEvent event) {
		LivingEntity victime = event.getEntityLiving();
		if (perce == null || victime != perce)
			return;
		perce = null;
		// les coeurs jaunes de la pomme d'or encaissent d'abord
		float jaune = Math.min(reste, victime.getAbsorptionAmount());
		if (jaune > 0)
			victime.setAbsorptionAmount(victime.getAbsorptionAmount() - jaune);
		event.setAmount(event.getAmount() + reste - jaune);
	}

	// ------------------------------------------------------------------ butin
	/** Un boss vaincu par un joueur donne de quoi preparer l'etape suivante. */
	@SubscribeEvent
	public static void butin(LivingDropsEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || !event.isRecentlyHit())
			return;
		Profil p = profil(e);
		if (p == null || !p.boss)
			return;
		String id = p.etape.suivante().materiau;
		Item i = id == null ? null : ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
		if (i == null)
			return;
		int nombre = 2 + e.getRNG().nextInt(3) + (p.etape == p.etape.suivante() ? 3 : 0);
		event.getDrops().add(new ItemEntity(e.world, e.getPosX(), e.getPosY() + 0.5, e.getPosZ(), new ItemStack(i, nombre)));
	}
}
