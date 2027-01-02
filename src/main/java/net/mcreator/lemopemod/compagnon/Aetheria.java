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
import net.minecraft.util.Hand;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureAttribute;

import net.mcreator.lemopemod.item.Pieceempereurdessquelettes2Item;

/**
 * Aetheria, l'Automate Royale : premier compagnon de la guilde (tout le socle est dans {@link Compagnon}).
 *
 * Ce qui lui est propre :
 * - deux rapieres : chaque coup porte deux frappes, la seconde (lame sombre) trouve les jointures et ignore l'armure ;
 * - analyse : une nouvelle cible est scannee par ses iris ; elle brille 10 s et prend 30 % de degats en plus ;
 * - fente : bond sur une cible a 3-7 blocs (toutes les 8 s) ;
 * - trait de mana : contre ce qu'elle ne peut pas atteindre (cible en vol, perchee, hors de portee de chemin)
 *   et contre les creepers, qu'elle abat de loin ;
 * - transfert de mana : soigne son maitre en danger (Regeneration II + Absorption) ;
 * - se repare avec un lingot de cuivre (ou d'or) ; deux tenues (atelier, generale) et une armure de dame de cuivre
 *   qu'on fabrique et qu'on lui donne (plus de vie, de defense et d'attaque).
 * On la reactive avec une piece de l'Empereur des squelettes.
 */
public class Aetheria extends Compagnon {
	private LivingEntity derniereCible;
	private int prochaineFente, fente, prochainTrait, bloquee;

	public Aetheria(EntityType<? extends TameableEntity> type, World world) {
		super(type, world);
	}

	public Aetheria(FMLPlayMessages.SpawnEntity packet, World world) {
		this(net.mcreator.lemopemod.entity.AetheriaEntity.entity, world);
	}

	public static AttributeModifierMap.MutableAttribute attributs() {
		return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MAX_HEALTH, 200).createMutableAttribute(Attributes.ARMOR, 14)
				.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 8).createMutableAttribute(Attributes.ATTACK_DAMAGE, 4)
				.createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.32).createMutableAttribute(Attributes.FOLLOW_RANGE, 32)
				.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.6);
	}

	@Override
	protected String nom() {
		return "Aetheria";
	}

	@Override
	protected double vieDeBase() {
		return 200;
	}

	@Override
	protected double degatsDeBase() {
		return 4;
	}

	@Override
	protected double vitesseDeBase() {
		return 0.32;
	}

	// deux tenues de tissu ; l'armure de dame de cuivre est un objet a fabriquer et a lui donner
	@Override
	public int nbTenues() {
		return 2;
	}

	@Override
	protected int tenueParDefaut() {
		return 0;
	}

	@Override
	public String nomTenue(int i) {
		return i == 0 ? "tenue d'atelier" : "tenue de générale";
	}

	@Override
	protected Item objetArmure() {
		return ArmureCompagnon.dameDeCuivre();
	}

	@Override
	protected double armureVie() {
		return 80;
	}

	@Override
	protected double armureDefense() {
		return 8;
	}

	@Override
	protected double armureDegats() {
		return 2;
	}

	@Override
	protected double defenseDeBase() {
		return 14;
	}

	@Override
	protected double robustesseDeBase() {
		return 8;
	}

	// profil : DPS (elle fonce, assiste son maitre, achève les cibles), frappe vite, a un trait de mana
	@Override
	protected float agressivite() {
		return 1.0F;
	}

	@Override
	protected int cadence() {
		return 11;
	}

	@Override
	protected float chanceParade() {
		return 0.3F;
	}

	@Override
	protected boolean intercepteFleches() {
		return true;
	}

	@Override
	protected boolean attaqueADistance() {
		return true;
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
			{"recrue", "Réactivation terminée. Je suis Aetheria. Vous me semblez... perfectible. Je vous suivrai. Prenez ce Ligavox : il me transmet vos ordres.",
					"Transfert de mana reçu. Systèmes en ligne. Vous serez donc mon nouveau maître. Gardez ce Ligavox sur vous."},
			{"inerte", "Elle ne bouge pas. Son cœur de mana est éteint... une pièce de l'Empereur des squelettes pourrait le ranimer."},
			{"prudente", "Je reste à vos côtés. Rien ne vous touchera.", "Mode escorte. Je ne frappe que ce qui vous menace."},
			{"equilibree", "Je m'adapte à vous. Battez-vous, je frappe ; travaillez, je travaille.",
					"Mode équilibré. Je vous suis et je complète ce que vous faites."},
			{"autonome", "Autonomie accordée. Je travaille autour de vous et j'élimine les nuisibles.",
					"Enfin. Je sais parfaitement quoi faire sans instructions."},
			{"tenir", "Je tiens cette position. Rien ne passe.", "Zone analysée. Je la garde, lames au clair."},
			{"bois", "Cet arbre ? Abattage. Je replanterai, la forêt n'est pas inépuisable.", "Des arbres. Quelle tâche passionnante."},
			{"mine", "Filon repéré. Je l'extrais jusqu'au dernier fragment.", "Extraction en cours. Je range tout dans mon sac."},
			{"coffre", "Ce coffre ? J'y range mon sac. Et je m'en souviendrai.", "Coffre enregistré. Dépôt en cours."},
			{"missionfinie", "Mission terminée. Bilan :", "C'est fait, et bien fait. Bilan :"},
			{"missionbloquee", "Mission en pause."},
			{"sansoutil", "Il me faut une pioche assez solide. Posez-la dans la première ligne de mon sac."},
			{"fini", "Tâche terminée. Je reviens.", "Plus rien à faire ici. Je vous rejoins."},
			{"eclaire", "Il fait noir. Je pose une torche, vous trébuchiez.", "Éclairage installé. Les monstres apprécieront moins."},
			{"donne", "Tenez, vos blocs. J'en avais dans mon sac.", "Vous en manquiez. Je l'avais calculé."},
			{"point", "Noyau absorbé. Un point d'aptitude à répartir dans le Ligavox.", "Énergie intégrée. Choisissez ce que j'améliore."},
			{"outil", "Mon outil vient de casser. Glissez-en un autre dans mon sac.", "Outil hors d'usage. J'en voudrais un meilleur."},
			{"monture", "Cette monture sera la mienne. Je la traiterai mieux que vous.", "Monture enregistrée."},
			{"monte", "En selle.", "Je vous suis, à cheval."},
			{"descend", "Pied à terre.", "Je descends."},
			{"file", "Noté. Je m'en occupe dès que j'ai fini.", "Ajouté à ma liste. Une chose à la fois."},
			{"filepleine", "Cinq tâches en attente, c'est mon maximum. Patience.", "Ma liste est pleine."},
			{"suivante", "Terminé. Je passe à la tâche suivante.", "Suivante sur la liste."},
			{"arbresuivant", "Cet arbre est fini. Le coffre a encore de la place : arbre suivant.", "Suivant. Votre coffre ne se remplira pas tout seul."},
			{"filonsuivant", "Filon épuisé. J'en cherche un autre pour remplir le coffre.", "Plus rien ici. Je continue un peu plus loin."},
			{"fabrique", "Bûches, planches, bâtons : je me fabrique de quoi faire des torches.", "Petit passage à l'établi mental. Torches en préparation."},
			{"chantier", "Je prends le relais. Je finis cette zone, même si vous partez.", "Zone notée. Je ne m'arrête pas avant d'avoir fini."},
			{"chantierfini", "Zone terminée. Rien d'autre d'utile ici.", "Chantier fini. Je reviens près de vous."},
			{"reprend", "Menace réglée. Je reprends où j'en étais.", "Interruption terminée. Retour au travail."},
			{"parade", "Parée. Votre technique est prévisible.", "Bloqué. À mon tour.", "Trop lent."},
			{"fleche", "Flèche interceptée. De rien.", "Je coupe les flèches, vous avancez.", "Personne ne vous tire dessus tant que je suis là."},
			{"alerte", "Attention, derrière vous :", "Menace dans votre dos :", "Je le marque :"},
			{"dos", "Derrière vous. Je m'en occupe.", "Vos arrières sont couverts."},
			{"couvre", "Partez. Je les retiens.", "Fuyez, je couvre votre retraite.", "Par ici, ferraille sur pattes. C'est moi votre adversaire."},
			{"galerie", "Galerie propre, deux de haut. Les minerais des murs sont pour moi.", "Je creuse en lignes droites. Comme une personne sensée."},
			{"pasdebloc", "Plus de blocs pour faire un pont. Donnez-moi de la terre ou de la pierre.", "Je ne peux pas traverser sans blocs."},
			{"repli", "Dommages lourds. Je me replie pour me réparer.", "Intégrité basse. Couvrez-moi dix secondes."},
			{"chasse", "Chasse. J'en laisse toujours deux de chaque espèce : c'est de la gestion.", "Ravitaillement en viande, entendu."},
			{"champs", "Ce champ ? Je récolte ce qui est mûr et je replante.", "Agriculture. Au moins, les carottes ne discutent pas."},
			{"apprend", "J'ai compris votre façon de jouer. Je m'y mets.", "Analyse comportementale terminée. J'adapte ma tâche."},
			{"combat", "Cible analysée. Jointures exposées.", "Menace détectée. Je m'en charge.", "Structure fragile. Ce sera bref."},
			{"cible", "Cible désignée. Elle ne le restera pas longtemps.", "Compris. J'élimine."},
			{"viens", "J'arrive.", "En chemin."},
			{"aller", "J'y vais et je tiens la place.", "Position reçue."},
			{"soin", "Transfert de mana. Cessez de saigner, c'est inefficace.", "Je stabilise vos fonctions vitales. Prudence, désormais."},
			{"panne", "Noyau... instable... mise en veille.", "Dommages critiques. Je dois... me réparer."},
			{"repare", "Systèmes rétablis. Reprenons.", "Noyau stable. Merci pour le métal."},
			{"armure", "Mon armure de dame de cuivre. Ajustement parfait. Vous avez du goût, finalement.",
					"Plaques de cuivre fixées. Défense renforcée. Ne me regardez pas comme ça."},
			{"sac", "Mon sac n'est pas une poubelle. Mais soit.", "Voici mon sac. Rangez-le avec méthode."},
			{"plein", "Mon sac est plein. Videz-le, ou donnez-moi un coffre."},
			{"depot", "Butin rangé dans le coffre.", "Inventaire déposé."},
			{"niveau", "Mes calculs s'affinent. Je deviens plus efficace.", "Amélioration intégrée. Niveau supérieur."},
			{"voyage", "Je me replie dans le Ligavox. Appelez-moi quand vous poserez le pied à terre.",
					"Mode transport. Je vous rejoins à l'atterrissage."},
			{"retour", "Reprise de forme. Où en étions-nous ?", "Me revoilà."},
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
			float d = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.35F;
			if (l.isPotionActive(Effects.GLOWING))
				d *= 1.3F;
			l.attackEntityFrom(new EntityDamageSource("mob", this) {
				{
					setDamageBypassesArmor();
				}
			}, d);
			this.world.playSound(null, getPosition(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.NEUTRAL, 0.6F, 1.5F);
		}
		return ok;
	}

	@Override
	protected void combat(LivingEntity cible) {
		// analyse d'une nouvelle cible
		if (cible != this.derniereCible) {
			this.derniereCible = cible;
			this.bloquee = 0;
			cible.addPotionEffect(new EffectInstance(Effects.GLOWING, 200, 0));
			this.world.playSound(null, getPosition(), SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.NEUTRAL, 0.5F, 1.8F);
		}
		double d = getDistanceSq(cible);
		boolean voit = getEntitySenses().canSee(cible);
		// hors d'atteinte : en vol, perchee, ou chemin impossible depuis 2 s
		if (getNavigator().noPath() && d > 4 * 4)
			this.bloquee++;
		else
			this.bloquee = 0;
		boolean loin = cible instanceof CreeperEntity || cible.getPosY() - getPosY() > 2.5 || !cible.isOnGround() && !cible.isInWater() && d > 9
				|| this.bloquee > 40;
		if (loin && voit && this.ticksExisted >= this.prochainTrait && d < 24 * 24) {
			trait(cible);
			this.prochainTrait = this.ticksExisted + (cible instanceof CreeperEntity ? 20 : 30);
		}
		if (cible instanceof CreeperEntity) {
			// on ne s'approche pas d'un creeper : on recule s'il vient
			if (d < 5 * 5) {
				Vector3d v = getPositionVec().subtract(cible.getPositionVec()).normalize();
				getNavigator().tryMoveToXYZ(getPosX() + v.x * 4, getPosY(), getPosZ() + v.z * 4, 1.3);
			}
			return;
		}
		// fente : bond vers la cible
		if (this.fente == 0 && this.ticksExisted >= this.prochaineFente && this.onGround && d > 3.5 * 3.5 && d < 7 * 7 && voit) {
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
				swingArm(Hand.MAIN_HAND);
				attackEntityAsMob(cible);
				this.fente = 0;
			}
		}
	}

	/** Trait de mana : touche a coup sur ce qu'elle voit, degats magiques. */
	private void trait(LivingEntity cible) {
		jouer(ANIM_SORT);
		getLookController().setLookPositionWithEntity(cible, 30F, 30F);
		Vector3d a = new Vector3d(getPosX(), getPosY() + 1.3, getPosZ());
		Vector3d b = new Vector3d(cible.getPosX(), cible.getPosY() + cible.getHeight() * 0.5, cible.getPosZ());
		Vector3d pas = b.subtract(a);
		int n = (int) Math.min(48, pas.length() * 2);
		ServerWorld sw = (ServerWorld) this.world;
		for (int i = 0; i <= n; i++) {
			Vector3d p = a.add(pas.scale(i / (double) Math.max(1, n)));
			sw.spawnParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0, 0, 0, 0);
		}
		sw.spawnParticle(ParticleTypes.ENCHANTED_HIT, b.x, b.y, b.z, 12, 0.3, 0.3, 0.3, 0.2);
		float deg = (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.7F;
		cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), deg);
		this.world.playSound(null, getPosition(), SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL, SoundCategory.NEUTRAL, 0.6F, 1.6F);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (!this.world.isRemote && getAttackTarget() == null)
			this.fente = 0;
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
		return super.onLivingFall(Math.max(0, distance - 6), mult);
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
