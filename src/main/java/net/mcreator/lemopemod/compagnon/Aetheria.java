package net.mcreator.lemopemod.compagnon;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.network.FMLPlayMessages;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureAttribute;

import net.mcreator.lemopemod.item.Pieceempereurdessquelettes2Item;

/**
 * Aetheria, l'Automate Royale : premier compagnon de la guilde.
 *
 * En plus de ce que sait faire tout compagnon :
 * - deux rapieres : chaque coup porte deux frappes (Grace de l'Aesthenar, puis la lame sombre de l'Ilrhun qui trouve
 *   les jointures et ignore l'armure) ;
 * - analyse : quand elle prend une nouvelle cible, ses iris la scannent ; la cible brille 10 s et prend 30 % de degats
 *   en plus de sa part ;
 * - fente : si la cible est a 3-7 blocs, elle bondit sur elle (toutes les 8 s) ;
 * - transfert de mana : si son maitre tombe sous 35 % de vie, elle lui donne Regeneration II et Absorption (toutes les 60 s) ;
 * - se repare avec un lingot de cuivre ; deux tenues (atelier, generale) : clic droit avec une teinture.
 * On la recrute (on la « reactive ») avec une piece de l'Empereur des squelettes.
 */
public class Aetheria extends Compagnon {
	private LivingEntity derniereCible;
	private int prochaineFente, fente;

	public Aetheria(EntityType<? extends TameableEntity> type, World world) {
		super(type, world);
	}

	public Aetheria(FMLPlayMessages.SpawnEntity packet, World world) {
		this(net.mcreator.lemopemod.entity.AetheriaEntity.entity, world);
	}

	public static AttributeModifierMap.MutableAttribute attributs() {
		return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MAX_HEALTH, 80).createMutableAttribute(Attributes.ARMOR, 8)
				.createMutableAttribute(Attributes.ATTACK_DAMAGE, 6).createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.32)
				.createMutableAttribute(Attributes.FOLLOW_RANGE, 24).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.4);
	}

	@Override
	protected String nom() {
		return "Aetheria";
	}

	@Override
	public int nbTenues() {
		return 2;
	}

	@Override
	protected String animationFond() {
		return "sac_flotte";
	}

	@Override
	protected double porteeBonus() {
		return 2.0;
	}

	@Override
	protected boolean objetRecrutement(ItemStack st) {
		return st.getItem() == Pieceempereurdessquelettes2Item.block;
	}

	@Override
	protected boolean objetReparation(ItemStack st) {
		Item cuivre = ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", "coopperingot"));
		return !st.isEmpty() && (st.getItem() == cuivre || st.getItem() == Items.GOLD_INGOT);
	}

	private static final String[][] REPLIQUES = {
			{"recrue", "Réactivation terminée. Je suis Aetheria. Vous me semblez... perfectible. Je vous suivrai.",
					"Transfert de mana reçu. Systèmes en ligne. Vous serez donc mon nouveau maître."},
			{"suivre", "Je vous suis. Tâchez de ne pas tomber dans un trou.", "Bien. Je reste à deux pas derrière vous."},
			{"tenir", "Je tiens cette position. Rien ne passe.", "Zone analysée. Je la garde."},
			{"libre", "Bien. Je vais inspecter les environs.", "Temps libre accordé. J'en ferai un usage rationnel."},
			{"combat", "Cible analysée. Jointures exposées.", "Menace détectée. Je m'en charge.", "Structure fragile. Ce sera bref."},
			{"soin", "Transfert de mana. Cessez de saigner, c'est inefficace.", "Je stabilise vos fonctions vitales. Prudence, désormais."},
			{"panne", "Noyau... instable... mise en veille.", "Dommages critiques. Je dois... me réparer."},
			{"repare", "Systèmes rétablis. Reprenons.", "Noyau stable. Merci pour le métal."},
			{"sac", "Mon sac n'est pas une poubelle. Mais soit.", "Voici mon sac. Rangez-le avec méthode."},
			{"plein", "Mon sac est plein. Je ne ramasse plus rien."},
			{"flane", "Ce terrain manque cruellement d'ingénierie.", "Votre équipement est... perfectible. Comme vous.",
					"J'ai calculé quatorze façons de mieux faire ce que vous faites.", "Le cuivre est un métal noble. On l'oublie trop souvent.",
					"Je ne m'ennuie pas. Je calcule."}};

	@Override
	protected String replique(String cle) {
		for (String[] r : REPLIQUES)
			if (r[0].equals(cle))
				return r[1 + this.rand.nextInt(r.length - 1)];
		return null;
	}

	// ------------------------------------------------------------------ combat
	@Override
	public boolean attackEntityAsMob(Entity cible) {
		boolean ok = super.attackEntityAsMob(cible);
		if (ok && cible instanceof LivingEntity && cible.isAlive()) {
			LivingEntity l = (LivingEntity) cible;
			// seconde lame : frappe aussitot, trouve les jointures (ignore l'armure)
			l.hurtResistantTime = 0;
			float d = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5F;
			if (l.isPotionActive(Effects.GLOWING))
				d *= 1.3F;
			l.attackEntityFrom(new net.minecraft.util.EntityDamageSource("mob", this) {
				{
					setDamageBypassesArmor();
				}
			}, d);
			this.world.playSound(null, getPosition(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.NEUTRAL, 0.6F, 1.5F);
		}
		return ok;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || horsService())
			return;
		LivingEntity cible = getAttackTarget();
		if (cible == null || !cible.isAlive()) {
			this.fente = 0;
			return;
		}
		// analyse d'une nouvelle cible
		if (cible != this.derniereCible) {
			this.derniereCible = cible;
			cible.addPotionEffect(new EffectInstance(Effects.GLOWING, 200, 0));
			this.world.playSound(null, getPosition(), SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.NEUTRAL, 0.5F, 1.8F);
		}
		double d = getDistanceSq(cible);
		// fente : bond vers la cible
		if (this.fente == 0 && this.ticksExisted >= this.prochaineFente && this.onGround && d > 3.5 * 3.5 && d < 7 * 7 && canEntityBeSeen(cible)) {
			Vector3d v = new Vector3d(cible.getPosX() - getPosX(), 0, cible.getPosZ() - getPosZ()).normalize();
			setMotion(v.x * 1.15, 0.32, v.z * 1.15);
			this.velocityChanged = true;
			this.fente = 12;
			this.prochaineFente = this.ticksExisted + 160;
			jouer(ANIM_FENTE);
			this.world.playSound(null, getPosition(), SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, SoundCategory.NEUTRAL, 0.7F, 1.4F);
		}
		if (this.fente > 0) {
			this.fente--;
			if (d < 2.4 * 2.4) {
				swingArm(net.minecraft.util.Hand.MAIN_HAND);
				attackEntityAsMob(cible);
				this.fente = 0;
			}
		}
	}

	@Override
	protected void aiderMaitre(LivingEntity maitre) {
		maitre.addPotionEffect(new EffectInstance(Effects.REGENERATION, 100, 1));
		maitre.addPotionEffect(new EffectInstance(Effects.ABSORPTION, 600, 0));
		jouer(ANIM_SORT);
		dire("soin");
		((ServerWorld) this.world).spawnParticle(ParticleTypes.ENCHANT, maitre.getPosX(), maitre.getPosY() + 1.0, maitre.getPosZ(), 30, 0.4, 0.6, 0.4, 0.6);
		this.world.playSound(null, maitre.getPosition(), SoundEvents.BLOCK_BEACON_AMBIENT, SoundCategory.NEUTRAL, 1.0F, 1.6F);
	}

	// ------------------------------------------------------------------ automate
	@Override
	public CreatureAttribute getCreatureAttribute() {
		return CreatureAttribute.UNDEFINED;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean onLivingFall(float distance, float mult) {
		return super.onLivingFall(Math.max(0, distance - 4), mult);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.BLOCK_CHAIN_HIT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.BLOCK_BEACON_DEACTIVATE;
	}
}
