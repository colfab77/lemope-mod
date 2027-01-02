package net.mcreator.lemopemod.compagnon;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.block.BlockState;
import net.minecraft.item.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.DyeItem;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.OpenDoorGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.AgeableEntity;


import java.util.function.Predicate;

/**
 * Socle de tous les compagnons de la guilde : des PNJ qui se comportent presque comme un second joueur.
 *
 * ETATS
 * - desactive (pas encore de maitre) : a genoux, immobile, ne reagit a rien (bruit metallique si on le frappe) ;
 * - actif : obeit a son ordre ;
 * - hors service (vie a zero) : a genoux, se releve seul au bout de 45 s ou tout de suite si on le repare ;
 * - en voyage : quand le maitre part sur une monture (dragon...), il se « replie » et le suit, puis reapparait
 *   quand le maitre met pied a terre.
 *
 * ATTITUDES (menu du collier Ligavox, ou clic droit main vide pour passer a la suivante)
 * - prudente : reste collee au maitre, ne frappe que ce qui le menace (ou ce qu'il frappe) ;
 * - equilibree (par defaut) : s'adapte a ce que fait le maitre (combat a ses cotes, coupe du bois s'il en coupe...) ;
 * - autonome : travaille seule autour de lui (son activite favorite, apprise en le regardant), chasse les monstres ;
 * - tenir la position : garde un point (12 blocs autour).
 * TACHES : on lui montre quelque chose au Ligavox (arbre, filon, champ, coffre) et elle s'en occupe, puis revient.
 *
 * CERVEAU : voir {@link Cerveau} (IA a notes, cibles, anti-coincement), {@link Actions} et {@link Metier}.
 * PROGRESSION : il gagne de l'experience (combats, travail) et des niveaux : plus de vie et de degats.
 *
 * Une sous-classe donne : son nom, ses repliques, ses objets (recrutement, reparation), ses attributs de base,
 * son pouvoir d'aide, ses tenues, et peut ajouter des attaques ({@link #combat}).
 */
public abstract class Compagnon extends TameableEntity implements IAnimatable {
	// ------------------------------------------------------------------ ordres
	public static final byte PRUDENTE = 0, EQUILIBREE = 1, AUTONOME = 2, TENIR = 3;
	public static final String[] ORDRES = {"Prudente", "Équilibrée", "Autonome", "Tenir la position"};
	public static final String[] AIDE_ORDRES = {"Reste collée à toi, ne frappe que ce qui te menace", "S'adapte à ce que tu fais, combat à tes côtés",
			"Travaille seule autour de toi, chasse les monstres", "Garde ce point, lames au clair"};
	/** Actions du menu (en plus des attitudes 0-3). */
	public static final int VIENS = 20, SAC = 21, TENUE_SUIVANTE = 22, ATTAQUER = 23, ALLER = 24, RETIRER_ARMURE = 25, ANNULER_TACHE = 26, TACHE = 27,
			MONTURE = 28, OUBLIER_MONTURE = 29, APTITUDE = 40;
	/** Missions et reglages (voir {@link Mission} ; une mission se lance avec Mission.ORDRE + ses reglages). */
	public static final int MISSION_PAUSE = 30, MISSION_REPRENDRE = 31, MISSION_ABANDON = 32, PIERRE_PILE = 33, REGLE_PAROLES = 34, REGLE_MARQUEURS = 35,
			REGLE_PIERRE = 36;
	public static final String[] PAROLES = {"muette", "rares", "bavarde"};
	/** Aptitudes : un point par niveau, plus les noyaux d'aptitude (butin des boss). 10 rangs chacune. */
	public static final String[] APTITUDES = {"Vigueur", "Force", "Carapace", "Vivacité"};
	public static final String[] AIDE_APTITUDES = {"+15 points de vie par rang", "+0,5 dégât par rang", "+1,5 défense par rang",
			"frappe et court plus vite"};
	public static final int RANG_MAX = 10;
	/** Distance (blocs) a laquelle elle peut s'eloigner de son maitre en attitude autonome. */
	public static final int RAYON_AUTONOME = 60;
	/** Taches (montrees au Ligavox) : les metiers de la Memoire (BOIS, MINE, CHAMPS) ou un coffre a remplir. */
	public static final int TACHE_COFFRE = 10;
	public static final int NIVEAU_MAX = 30;

	private static final DataParameter<Byte> ORDRE = EntityDataManager.createKey(Compagnon.class, DataSerializers.BYTE);
	private static final DataParameter<Boolean> ARMEE = EntityDataManager.createKey(Compagnon.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Boolean> HORS_SERVICE = EntityDataManager.createKey(Compagnon.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Boolean> VOYAGE = EntityDataManager.createKey(Compagnon.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Byte> TENUE = EntityDataManager.createKey(Compagnon.class, DataSerializers.BYTE);
	private static final DataParameter<Boolean> ARMURE = EntityDataManager.createKey(Compagnon.class, DataSerializers.BOOLEAN);
	private static final DataParameter<Integer> NIVEAU = EntityDataManager.createKey(Compagnon.class, DataSerializers.VARINT);
	private static final DataParameter<Byte> INTENTION = EntityDataManager.createKey(Compagnon.class, DataSerializers.BYTE);

	/** Identifiants d'animation speciale envoyes au client (setEntityState). */
	protected static final byte ANIM_ANALYSE = 70, ANIM_SALUT = 71, ANIM_FENTE = 72, ANIM_SORT = 73;

	public final Inventory sac = new Inventory(27);
	public final Memoire memoire = new Memoire();
	private final AnimationFactory factory = new AnimationFactory(this);
	private BlockPos poste = null;
	private int xp, finCombat, repos, prochainSoin, prochaineReplique, prochainOubli;
	private boolean iaActive = true, repli;
	/** Ce que le maitre a designe au Ligavox (attaquee en priorite). */
	LivingEntity cibleOrdonnee;
	private int tacheType = -1;
	/** Etape 4, taches en chaine : les taches montrees au Ligavox pendant qu'elle travaille attendent ici (5 au plus). */
	private final java.util.ArrayDeque<long[]> fileTaches = new java.util.ArrayDeque<>();
	private BlockPos tacheLieu, coffre;
	/** Ce que le maitre fait en ce moment (vu par les evenements) : habitude de la Memoire et bloc pose. */
	private int activite = -1;
	private long tActivite, tPose, tTache;
	private Item blocPose;
	/** Aptitudes (rangs) et points a placer. */
	private final int[] aptitudes = new int[APTITUDES.length];
	private int points;
	/** Sa monture (choisie au Ligavox), et les portillons qu'elle a ouverts. */
	private java.util.UUID monture;
	final Terrain.Portillons portillons = new Terrain.Portillons();
	/** Les missions (voir {@link Mission}), la reserve de pierre et les contours de minerais. */
	private Mission mission;
	public final ReservePierre reserve = new ReservePierre();
	private final Marqueurs marqueurs = new Marqueurs();
	private int paroles = 1, finSansPierre;
	private boolean montreMinerais = true, prendPierre = true;
	/** La zone qu'elle garde en marche {troncon x, troncon z, rayon} ; null si aucune. */
	private int[] tenue;
	private LivingEntity ignoree;
	private int finIgnoree, tVieCible;
	private float vieCible;
	/** Les compagnons partis travailler, pour que le Ligavox les retrouve de loin. */
	private static final java.util.Set<Compagnon> AU_LOIN = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

	protected Compagnon(EntityType<? extends TameableEntity> type, World world) {
		super(type, world);
		this.experienceValue = 0;
		this.enablePersistence();
		this.ignoreFrustumCheck = true;
		this.stepHeight = 1.0F;
	}

	@Override
	protected net.minecraft.pathfinding.PathNavigator createNavigator(World w) {
		net.minecraft.pathfinding.GroundPathNavigator n = new net.minecraft.pathfinding.GroundPathNavigator(this, w);
		n.setBreakDoors(true); // ouvre les portes en bois (avec OpenDoorGoal)
		n.setCanSwim(false);
		return n;
	}

	// ====================================================================== a definir par chaque compagnon
	protected abstract String nom();

	/** Une replique pour la situation (null = se taire). Cles : recrue, suivre, tenir, libre, bois, mine, chasse, champs, initiative,
	 * combat, soin, panne, repare, sac, plein, depot, flane, viens, cible, aller, niveau, voyage, retour, inerte, apprend. */
	protected abstract String replique(String cle);

	protected abstract boolean objetRecrutement(ItemStack st);

	protected abstract boolean objetReparation(ItemStack st);

	/** Vie et degats au niveau 0 (le niveau ajoute 10 PV et 0,4 degat par niveau). */
	protected abstract double vieDeBase();

	protected abstract double degatsDeBase();

	/** Pouvoir d'aide au maitre en danger. Appele au plus une fois par minute. */
	protected void aiderMaitre(LivingEntity maitre) {
		maitre.addPotionEffect(new EffectInstance(Effects.REGENERATION, 100, 1));
		jouer(ANIM_SORT);
		dire("soin");
	}

	/** Attaques en plus (a distance, speciales) : appele a chaque tick serveur quand il a une cible. */
	protected void combat(LivingEntity cible) {
	}

	/** Objet donne au maitre au recrutement (le collier de commandement). */
	protected ItemStack cadeauDeRecrutement() {
		return new ItemStack(Ligavox.objet());
	}

	public int nbTenues() {
		return 1;
	}

	// ------------------------------------------------------------------ armure (objet qu'on fabrique et qu'on lui donne)
	/** L'objet armure de ce compagnon (null : il n'en porte pas). */
	protected net.minecraft.item.Item objetArmure() {
		return null;
	}

	/** Bonus quand il porte son armure. */
	protected double armureVie() {
		return 0;
	}

	protected double armureDefense() {
		return 0;
	}

	protected double armureDegats() {
		return 0;
	}

	/** Defense (armure, robustesse) sans armure. */
	protected double defenseDeBase() {
		return 0;
	}

	protected double robustesseDeBase() {
		return 0;
	}

	protected int tenueParDefaut() {
		return 0;
	}

	public String nomTenue(int i) {
		return "tenue " + (i + 1);
	}

	/** Portee (blocs) dans laquelle il cherche des ennemis. */
	public double porteeDeGarde() {
		return 14;
	}

	/** Portee en plus (carre, blocs^2) pour les longues lames. */
	protected double porteeBonus() {
		return 0;
	}

	/** Profil de combat : 0 (prudent) a 1 (DPS : fonce, finit les cibles, assiste le maitre en priorite). */
	protected float agressivite() {
		return 0.6F;
	}

	/** Ticks entre deux coups au corps a corps (de base ; la Vivacite l'accelere). */
	protected int cadence() {
		return 16;
	}

	/** Vitesse de marche de base (la Vivacite l'augmente). */
	protected double vitesseDeBase() {
		return 0.3;
	}

	int cadenceEffective() {
		return Math.max(6, cadence() - this.aptitudes[3] / 2);
	}

	public int aptitude(int i) {
		return this.aptitudes[i];
	}

	public int points() {
		return this.points;
	}

	/** Un noyau d'aptitude : un point de plus a placer. */
	public void gagnerPoint() {
		this.points++;
		this.world.playSound(null, getPosition(), SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.NEUTRAL, 0.8F, 1.4F);
		((ServerWorld) this.world).spawnParticle(ParticleTypes.TOTEM_OF_UNDYING, getPosX(), getPosY() + 1, getPosZ(), 20, 0.3, 0.6, 0.3, 0.2);
		dire("point");
	}

	/** Un outil enchante n'est jamais casse : il reste au sac quand il n'a plus que 10 coups. */
	private static boolean utilisable(ItemStack st) {
		return !st.isEmpty() && !(st.isEnchanted() && st.isDamageable() && st.getMaxDamage() - st.getDamage() <= 10);
	}

	/** Le meilleur outil de son sac pour ce bloc (vide si aucun ne va plus vite que ses mains, ou n'est assez solide). */
	ItemStack outilPour(BlockState s) {
		ItemStack best = ItemStack.EMPTY;
		float v = 1.0F;
		for (int i = 0; i < this.sac.getSizeInventory(); i++) {
			ItemStack st = this.sac.getStackInSlot(i);
			if (utilisable(st) && st.getDestroySpeed(s) > v && (!s.getRequiresTool() || st.canHarvestBlock(s))) {
				v = st.getDestroySpeed(s);
				best = st;
			}
		}
		return best;
	}

	/** Peut-elle recolter ce bloc avec ce qu'elle a (comme un joueur : pas de diamant a la pioche en pierre) ? */
	boolean saitRecolter(BlockState s) {
		return !s.getRequiresTool() || !outilPour(s).isEmpty();
	}

	/** L'outil s'use, comme pour un joueur. */
	void user(ItemStack outil) {
		if (!outil.isEmpty() && outil.isDamageable() && outil.attemptDamageItem(1, this.rand, null)) {
			outil.shrink(1);
			this.world.playSound(null, getPosition(), SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.NEUTRAL, 0.8F, 1.0F);
			dire("outil");
		}
	}

	/** A-t-il une attaque a distance (dans {@link #combat}) ? Alors il peut viser un creeper pres du maitre. */
	protected boolean attaqueADistance() {
		return false;
	}

	/** Actions en plus de celles du socle (voir {@link Actions}). */
	protected void ajouterActions(java.util.List<Cerveau.Action> l) {
	}

	/** Animation en boucle sur un controleur a part (ex. sac lévitant) ; null = aucune. */
	protected String animationFond() {
		return null;
	}

	// ====================================================================== etat synchronise
	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(ORDRE, EQUILIBREE);
		this.dataManager.register(ARMEE, false);
		this.dataManager.register(HORS_SERVICE, false);
		this.dataManager.register(VOYAGE, false);
		this.dataManager.register(TENUE, (byte) tenueParDefaut());
		this.dataManager.register(ARMURE, false);
		this.dataManager.register(NIVEAU, 0);
		this.dataManager.register(INTENTION, (byte) 0);
	}

	public byte ordre() {
		return this.dataManager.get(ORDRE);
	}

	public boolean armee() {
		return this.dataManager.get(ARMEE);
	}

	public boolean horsService() {
		return this.dataManager.get(HORS_SERVICE);
	}

	public boolean enVoyage() {
		return this.dataManager.get(VOYAGE);
	}

	public int niveau() {
		return this.dataManager.get(NIVEAU);
	}

	public boolean armure() {
		return this.dataManager.get(ARMURE);
	}

	public int tenue() {
		return Math.max(0, Math.min(nbTenues() - 1, this.dataManager.get(TENUE)));
	}

	/** Eveillee, en etat de marche, presente : son IA tourne. */
	public boolean actif() {
		return isTamed() && !horsService() && !enVoyage();
	}

	/** A genoux, eteinte (pas de maitre ou hors service). */
	public boolean inerte() {
		return !isTamed() || horsService();
	}

	public BlockPos poste() {
		return this.poste;
	}

	public int xp() {
		return this.xp;
	}

	public int xpPourNiveau() {
		return 40 + 25 * niveau();
	}

	// ====================================================================== intention, taches, ce que fait le maitre
	public int intention() {
		return Math.max(0, Math.min(Cerveau.ICONES.length - 1, this.dataManager.get(INTENTION)));
	}

	void intention(byte i) {
		if (this.dataManager.get(INTENTION) != i)
			this.dataManager.set(INTENTION, i);
	}

	public boolean aUneTache() {
		return this.tacheType >= 0 && this.tacheLieu != null;
	}

	public int tache() {
		return aUneTache() ? this.tacheType : -1;
	}

	public BlockPos lieuTache() {
		return this.tacheLieu;
	}

	public String nomTache() {
		switch (tache()) {
			case Memoire.BOIS :
				return remplirCoffre() ? "couper du bois jusqu'à remplir le coffre" : "couper cet arbre et ceux d'à côté";
			case Memoire.MINE :
				return remplirCoffre() ? "miner jusqu'à remplir le coffre" : "miner ce filon";
			case Memoire.CHAMPS :
				return "récolter ce champ";
			case TACHE_COFFRE :
				return "vider son sac dans ce coffre";
			default :
				return "aucune";
		}
	}

	void finirTache(String cle) {
		this.tacheType = -1;
		this.tacheLieu = null;
		// etape 4 : la tache suivante de la file, s'il y en a une
		long[] suivante = this.fileTaches.pollFirst();
		if (suivante != null) {
			demarrerTache((int) suivante[0], BlockPos.fromLong(suivante[1]));
			dire("suivante");
			return;
		}
		if (cle != null)
			dire(cle);
	}

	private void demarrerTache(int type, BlockPos lieu) {
		this.tacheType = type;
		this.tacheLieu = lieu.toImmutable();
		this.tTache = this.world.getGameTime();
		if (type == TACHE_COFFRE)
			this.coffre = this.tacheLieu;
	}

	/**
	 * « Remplis ce coffre » : un coffre montre au Ligavox (avec de la place) et une tache de bois ou de mine. Elle ne
	 * s'arrete plus a la fin du premier arbre ou filon : elle passe au suivant, jusqu'a ce que le coffre soit plein
	 * (20 minutes au plus).
	 */
	boolean remplirCoffre() {
		int t = tache();
		if ((t != Memoire.BOIS && t != Memoire.MINE) || this.coffre == null || this.tacheLieu == null
				|| this.coffre.distanceSq(this.tacheLieu) > 64 * 64)
			return false;
		net.minecraft.tileentity.TileEntity te = this.world.getTileEntity(this.coffre);
		if (!Actions.rangement(te))
			return false;
		net.minecraft.inventory.IInventory inv = (net.minecraft.inventory.IInventory) te;
		for (int i = 0; i < inv.getSizeInventory(); i++)
			if (inv.getStackInSlot(i).isEmpty())
				return true;
		return false;
	}

	/** La tache continue un peu plus loin (arbre ou filon suivant). */
	void deplacerTache(BlockPos p) {
		this.tacheLieu = p.toImmutable();
		dire(tache() == Memoire.BOIS ? "arbresuivant" : "filonsuivant");
	}

	public int tachesEnAttente() {
		return this.fileTaches.size();
	}

	BlockPos coffre() {
		return this.coffre;
	}

	void memoriserCoffre(BlockPos p) {
		this.coffre = p.toImmutable();
	}

	boolean enRepli() {
		return this.repli;
	}

	void repli(boolean r) {
		this.repli = r;
	}

	/** Le maitre vient de casser un bloc d'un metier (appele par {@link CompagnonEvenements}). */
	void maitreTravaille(int habitude) {
		this.activite = habitude;
		this.tActivite = this.world.getGameTime();
	}

	void maitrePose(Item i) {
		this.blocPose = i;
		this.tPose = this.world.getGameTime();
	}

	/** Le metier que le maitre pratique en ce moment (dans les 45 dernieres secondes), -1 sinon. */
	int activiteRecente() {
		return this.world.getGameTime() - this.tActivite < 900 ? this.activite : -1;
	}

	Item blocPoseRecemment() {
		return this.world.getGameTime() - this.tPose < 200 ? this.blocPose : null;
	}

	/** Ce qu'elle garde dans son sac au lieu de le deposer : torches, outils et armes. */
	static boolean outilDeTravail(ItemStack st) {
		return st.getItem() == Items.TORCH || st.getItem() instanceof net.minecraft.item.TieredItem;
	}

	public boolean sacVide() {
		for (int i = 0; i < this.sac.getSizeInventory(); i++) {
			ItemStack st = this.sac.getStackInSlot(i);
			if (!st.isEmpty() && !outilDeTravail(st))
				return false;
		}
		return true;
	}

	// ====================================================================== missions
	public Mission mission() {
		return this.mission;
	}

	boolean missionActive() {
		return this.mission != null && !this.mission.pause && isTamed();
	}

	/** Son maitre, meme dans une autre dimension : celle de Minecraft ne le reconnait que dans le meme monde. */
	@Override
	public boolean isOwner(LivingEntity e) {
		return e != null && e.getUniqueID().equals(getOwnerId());
	}

	/** Le maitre, ou qu'il soit (getOwner ne le voit que dans la meme dimension) ; null s'il n'est pas connecte. */
	ServerPlayerEntity maitrePartout() {
		return getOwnerId() == null || this.world.getServer() == null ? null : this.world.getServer().getPlayerList().getPlayerByUUID(getOwnerId());
	}

	/** Un de ses compagnons parti travailler loin de lui (-1 : n'importe lequel). */
	static Compagnon auLoin(PlayerEntity p, int id) {
		for (Compagnon c : AU_LOIN)
			if (c.isAlive() && c.isAddedToWorld() && c.isTamed() && p.getUniqueID().equals(c.getOwnerId()) && (id < 0 || c.getEntityId() == id))
				return c;
		return null;
	}

	private void lancer(ServerPlayerEntity joueur, int type, int hauteur, int taille) {
		if (joueur.world != this.world) {
			direMission("missionbloquee", "je suis dans une autre dimension");
			return;
		}
		if (type == Mission.CHUNK && !saitRecolter(net.minecraft.block.Blocks.STONE.getDefaultState()) && !reprendrePioche()) {
			direMission("sansoutil", "");
			return;
		}
		suspendreMission();
		if (enVoyage())
			finVoyage(joueur.getPosX(), joueur.getPosY(), joueur.getPosZ());
		if (isPassenger()) {
			poserMonture(getRidingEntity());
			stopRiding();
		}
		this.fileTaches.clear();
		finirTache(null);
		if (ordre() == TENIR)
			this.dataManager.set(ORDRE, EQUILIBREE);
		this.poste = null;
		setAttackTarget(null);
		getNavigator().clearPath();
		this.mission = Mission.creer(this.world, type, hauteur, taille, joueur.getPosition());
		jouer(ANIM_ANALYSE);
		garderZone();
	}

	/** Toute autre demande met la mission en pause : elle reprendra au bloc exact. */
	private void suspendreMission() {
		if (missionActive())
			this.mission.suspendre(this, "rappelée");
	}

	void finirMission() {
		Mission m = this.mission;
		this.mission = null;
		if (!sacVide() && this.coffre != null)
			expedierAuCoffre();
		// elle te rejoint ; si tu es dans une autre dimension, elle attend au coffre ou au point de depart
		LivingEntity maitre = getOwner();
		String ou = "";
		if (maitre != null) {
			if (getDistanceSq(maitre) > 16 * 16 && !teleporterPres(maitre.getPosition()))
				allerDunTrait(maitre.getPosition());
		} else {
			if (this.coffre == null || !teleporterContre(this.coffre))
				allerDunTrait(m.depart);
			ou = ". Je vous attends en " + getPosition().getX() + ", " + getPosition().getY() + ", " + getPosition().getZ();
		}
		direMission("missionfinie", m.bilan() + ou);
		garderZone();
	}

	/** Une phrase de mission : dans le chat, car le maitre est peut-etre loin. */
	void direMission(String cle, String detail) {
		ServerPlayerEntity p = maitrePartout();
		String r = replique(cle);
		if (p == null || r == null)
			return;
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + nom() + " : " + TextFormatting.WHITE + r
				+ (detail.isEmpty() ? "" : " " + Character.toUpperCase(detail.charAt(0)) + detail.substring(1) + ".")), false);
		p.playSound(SoundEvents.BLOCK_NOTE_BLOCK_CHIME, SoundCategory.NEUTRAL, 0.7F, cle.equals("missionfinie") ? 1.5F : 0.9F);
	}

	/**
	 * Pendant une mission ou une tache, elle garde sa zone eveillee, comme une petite ancre : elle continue quand son maitre
	 * s'en va. Forge retient ces troncons avec le monde : elle reprend aussi apres un redemarrage.
	 * En pause loin de lui, elle ne garde que son troncon : sinon elle s'endort et le Ligavox ne la trouve plus.
	 */
	private void garderZone() {
		if (!(this.world instanceof ServerWorld))
			return;
		int[] veut = missionActive() ? this.mission.tenir(this)
				: isTamed() && aUneTache() && this.tacheType != TACHE_COFFRE ? new int[]{getPosition().getX() >> 4, getPosition().getZ() >> 4, 1}
				: this.mission != null && maitreLoin() ? new int[]{getPosition().getX() >> 4, getPosition().getZ() >> 4, 0} : null;
		if (veut != null || this.mission != null)
			AU_LOIN.add(this);
		else
			AU_LOIN.remove(this);
		if (java.util.Arrays.equals(veut, this.tenue))
			return;
		int[] avant = this.tenue;
		this.tenue = veut;
		forcer(veut, null, true);
		forcer(avant, veut, false);
	}

	/** Son maitre joue, mais trop loin pour garder lui-meme ce coin eveille. */
	private boolean maitreLoin() {
		ServerPlayerEntity p = maitrePartout();
		return isTamed() && p != null && (p.world != this.world || getDistanceSq(p) > 48 * 48);
	}

	private void forcer(int[] z, int[] sauf, boolean tenir) {
		if (z == null)
			return;
		for (int x = z[0] - z[2]; x <= z[0] + z[2]; x++)
			for (int y = z[1] - z[2]; y <= z[1] + z[2]; y++)
				if (sauf == null || Math.abs(x - sauf[0]) > sauf[2] || Math.abs(y - sauf[1]) > sauf[2])
					net.minecraftforge.common.world.ForgeChunkManager.forceChunk((ServerWorld) this.world, "lemopemodv2", this, x, y, tenir, true);
	}

	@Override
	public void remove() {
		if (this.world instanceof ServerWorld) {
			forcer(this.tenue, null, false);
			this.tenue = null;
			AU_LOIN.remove(this);
		}
		super.remove();
	}

	/** Un saut de mana jusqu'a une case precise qu'elle vient d'ouvrir. */
	void allerDunTrait(BlockPos p) {
		Cerveau.lueur(this, getPosX(), getPosY(), getPosZ());
		getNavigator().clearPath();
		setMotion(Vector3d.ZERO);
		this.fallDistance = 0;
		setPositionAndUpdate(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
		Cerveau.lueur(this, getPosX(), getPosY(), getPosZ());
		this.world.playSound(null, p, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.NEUTRAL, 0.3F, 1.6F);
	}

	/** Un saut de mana juste a cote d'un bloc ; faux s'il n'y a pas de place. */
	boolean teleporterContre(BlockPos b) {
		for (int dy = 0; dy >= -2; dy--)
			for (net.minecraft.util.Direction d : net.minecraft.util.Direction.Plane.HORIZONTAL)
				if (Cerveau.posable(this, b.offset(d).up(dy))) {
					allerDunTrait(b.offset(d).up(dy));
					return true;
				}
		return false;
	}

	/** Le butin d'un bloc : la roche dans la reserve (le surplus est perdu quand elle est pleine), le reste dans le sac. */
	void empocher(ItemStack st) {
		if (st.isEmpty())
			return;
		if (ReservePierre.deblai(st.getItem()) && !st.hasTag())
			this.reserve.ajouter(st);
		else
			ranger(st, true);
	}

	private net.minecraft.inventory.IInventory leCoffre() {
		return this.coffre != null && Actions.rangement(this.world.getTileEntity(this.coffre))
				? net.minecraft.tileentity.HopperTileEntity.getInventoryAtPosition(this.world, this.coffre) : null;
	}

	/** En mission, le sac part au coffre d'un trait de mana ; faux s'il reste plein. */
	boolean expedierAuCoffre() {
		net.minecraft.inventory.IInventory k = leCoffre();
		if (k == null)
			return false;
		Actions.vider(this, k, false);
		Cerveau.lueur(this, getPosX(), getPosY(), getPosZ());
		Cerveau.lueur(this, this.coffre.getX() + 0.5, this.coffre.getY(), this.coffre.getZ() + 0.5);
		this.world.playSound(null, this.coffre, SoundEvents.BLOCK_CHEST_CLOSE, SoundCategory.NEUTRAL, 0.5F, 1.1F);
		return !sacPlein();
	}

	/** Plus de pioche : elle en reprend une dans son coffre, s'il y en a. */
	boolean reprendrePioche() {
		net.minecraft.inventory.IInventory k = leCoffre();
		if (k == null)
			return false;
		BlockState roche = net.minecraft.block.Blocks.STONE.getDefaultState();
		for (int i = 0; i < k.getSizeInventory(); i++) {
			ItemStack st = k.getStackInSlot(i);
			if (!utilisable(st) || !st.canHarvestBlock(roche))
				continue;
			for (int j = 0; j < this.sac.getSizeInventory(); j++)
				if (this.sac.getStackInSlot(j).isEmpty()) {
					this.sac.setInventorySlotContents(j, k.removeStackFromSlot(i));
					k.markDirty();
					return true;
				}
		}
		return false;
	}

	/** A moins de 8 blocs, elle te debarrasse de ta pierre, jamais de celle de ta barre rapide ni d'un objet renomme. */
	private void prendrePierre(PlayerEntity p) {
		if (!this.prendPierre || this.ticksExisted < this.finSansPierre || p.abilities.isCreativeMode || getDistanceSq(p) > 8 * 8 || p.openContainer != p.container)
			return;
		boolean pris = false;
		for (int i = 9; i < 36; i++) {
			ItemStack st = p.inventory.getStackInSlot(i);
			if (st.isEmpty() || st.hasTag() || !ReservePierre.pierre(st.getItem()))
				continue;
			int n = st.getCount();
			this.reserve.ajouter(st);
			pris |= st.getCount() != n;
			if (st.isEmpty())
				p.inventory.setInventorySlotContents(i, ItemStack.EMPTY);
		}
		if (pris)
			this.world.playSound(null, getPosition(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.NEUTRAL, 0.3F, 0.8F);
	}

	/** Contre un ennemi qu'elle n'arrive pas a blesser (derriere un mur...), elle retourne travailler. */
	private void surveillerCombat(LivingEntity cible) {
		if (cible.getHealth() < this.vieCible || this.ignoree != cible) {
			this.ignoree = cible;
			this.vieCible = cible.getHealth();
			this.tVieCible = this.ticksExisted;
			this.finIgnoree = 0;
		} else if (this.ticksExisted - this.tVieCible > 200) {
			this.finIgnoree = this.ticksExisted + 600;
			setAttackTarget(null);
		}
	}

	boolean ignore(LivingEntity e) {
		return e == this.ignoree && this.ticksExisted < this.finIgnoree;
	}

	/** Teleportation discrete (eclair de mana) a 2-4 blocs d'un point, sur un sol sur. */
	public boolean teleporterPres(BlockPos b) {
		for (int i = 0; i < 16; i++) {
			int dx = this.rand.nextInt(7) - 3, dz = this.rand.nextInt(7) - 3, dy = this.rand.nextInt(3) - 1;
			if (Math.abs(dx) < 2 && Math.abs(dz) < 2)
				continue;
			BlockPos p = b.add(dx, dy, dz);
			if (!Cerveau.posable(this, p))
				continue;
			Cerveau.lueur(this, getPosX(), getPosY(), getPosZ());
			setPositionAndUpdate(p.getX() + 0.5, p.getY(), p.getZ() + 0.5); // charge aussi l'arrivee, si elle vient de loin
			getNavigator().clearPath();
			Cerveau.lueur(this, getPosX(), getPosY(), getPosZ());
			this.world.playSound(null, p, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.NEUTRAL, 0.4F, 1.6F);
			return true;
		}
		return false;
	}

	/** En ordre Tenir, elle ne poursuit pas au-dela de 12 blocs de son poste. */
	public boolean dansSaZone(Entity e) {
		if (ordre() == TENIR && this.poste != null)
			return e.getPosition().distanceSq(this.poste) < 12 * 12;
		// en mission, elle se defend sans poursuivre ; pres de toi, te proteger passe avant
		if (missionActive() && getDistanceSq(e) > 8 * 8) {
			LivingEntity m = getOwner();
			return m != null && getDistanceSq(m) < 16 * 16 && e.getDistanceSq(m) < 12 * 12;
		}
		return true;
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}

	@Override
	public boolean canDespawn(double d) {
		return false;
	}

	@Override
	public AgeableEntity func_241840_a(ServerWorld w, AgeableEntity a) {
		return null;
	}

	@Override
	public boolean isBreedingItem(ItemStack st) {
		return false;
	}

	// ====================================================================== cerveau
	private Cerveau cerveau;

	/** Elle a un chantier en cours (zone a finir) : les monstres de passage ne la distraient pas. */
	boolean engageeAuTravail() {
		return missionActive() || this.cerveau != null && this.cerveau.auTravail();
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new SwimGoal(this));
		this.cerveau = new Cerveau(this);
		this.goalSelector.addGoal(1, this.cerveau);
		this.goalSelector.addGoal(2, new OpenDoorGoal(this, true));
	}

	@Override
	public boolean shouldAttackEntity(LivingEntity cible, LivingEntity maitre) {
		if (cible instanceof PlayerEntity || cible == this)
			return false;
		if (cible instanceof TameableEntity && ((TameableEntity) cible).isTamed())
			return false;
		return true;
	}

	@Override
	public boolean canAttack(LivingEntity cible) {
		LivingEntity m = getOwner();
		if (cible == m || cible instanceof Compagnon && m != null && ((Compagnon) cible).getOwner() == m)
			return false;
		return super.canAttack(cible);
	}

	// ====================================================================== vie de tous les jours
	@Override
	public void livingTick() {
		super.livingTick();
		this.updateArmSwingProgress();
		if (this.world.isRemote)
			return;
		boolean doitPenser = actif() && !isPassenger();
		if (doitPenser != this.iaActive)
			reglerIA(doitPenser);
		if (this.ticksExisted % 20 == 0)
			garderZone();
		if (inerte()) {
			// a genoux, immobile, impossible a pousser
			setMotion(0, Math.min(0, getMotion().y), 0);
			setAttackTarget(null);
			getNavigator().clearPath();
			if (horsService()) {
				if (++this.repos >= 900)
					relever(getMaxHealth() * 0.3F);
				else if (this.repos % 20 == 0)
					((ServerWorld) this.world).spawnParticle(ParticleTypes.SMOKE, getPosX(), getPosY() + 0.8, getPosZ(), 2, 0.2, 0.2, 0.2, 0.01);
			}
			return;
		}
		LivingEntity maitre = getOwner();
		if (this.ticksExisted % 20 == 0)
			Terrain.refermer(this);
		// en mission, elle ne te suit pas quand tu pars sur ta monture
		if (!missionActive()) {
			if (chevaucher(maitre))
				return;
			voyage(maitre);
		}
		if (enVoyage())
			return;
		LivingEntity cible = getAttackTarget();
		if (cible != null && (!cible.isAlive() || getDistanceSq(cible) > 40 * 40 || !dansSaZone(cible) && cible != this.cibleOrdonnee)) {
			setAttackTarget(null);
			cible = null;
		}
		if (cible != null) {
			if (!armee() && !(cible instanceof AnimalEntity))
				dire("combat");
			this.finCombat = this.ticksExisted + 80;
			combat(cible);
			if (missionActive())
				surveillerCombat(cible);
		}
		boolean enCombat = this.ticksExisted < this.finCombat;
		if (armee() != enCombat)
			this.dataManager.set(ARMEE, enCombat);
		if (!enCombat && this.ticksExisted % 40 == 0 && getHealth() < getMaxHealth())
			heal(1.0F + niveau() * 0.1F);
		if (this.ticksExisted >= this.prochainOubli) {
			this.memoire.oublier();
			this.prochainOubli = this.ticksExisted + 1200;
		}
		// une tache qui ne peut plus avancer (sac plein sans coffre) ou qui dure trop (20 min) s'arrete
		if (aUneTache() && this.ticksExisted % 100 == 0) {
			boolean coffreOk = this.coffre != null && Actions.rangement(this.world.getTileEntity(this.coffre));
			if (sacPlein() && !coffreOk)
				finirTache("plein");
			else if (this.world.getGameTime() - this.tTache > 24000)
				finirTache("fini");
		}
		if (this.ticksExisted % 20 == 0)
			this.marqueurs.signaler(this, this.montreMinerais);
		if (maitre == null)
			return;
		if (this.ticksExisted % 40 == 0 && maitre instanceof PlayerEntity)
			prendrePierre((PlayerEntity) maitre);
		// maitre en danger : pouvoir d'aide (plus tot si elle a appris qu'il prend des risques)
		if (this.ticksExisted >= this.prochainSoin && maitre.isAlive() && getDistanceSq(maitre) < 16 * 16
				&& maitre.getHealth() < maitre.getMaxHealth() * this.memoire.seuilSoin()) {
			aiderMaitre(maitre);
			this.memoire.observer(Memoire.DANGER, 2F);
			this.prochainSoin = this.ticksExisted + 1200;
		}
		veille(maitre, enCombat);
		if (this.ticksExisted >= this.prochaineReplique) {
			if (this.prochaineReplique > 0 && !enCombat && getDistanceSq(maitre) < 10 * 10)
				dire("flane");
			this.prochaineReplique = this.ticksExisted + (this.paroles == 2 ? 6000 : 18000) + this.rand.nextInt(6000);
		}
	}

	/** Coupe ou relance tout le cerveau (buts de mouvement, de regard et de cible). */
	private void reglerIA(boolean on) {
		this.iaActive = on;
		for (Goal.Flag f : Goal.Flag.values()) {
			if (on) {
				this.goalSelector.enableFlag(f);
				this.targetSelector.enableFlag(f);
			} else {
				this.goalSelector.disableFlag(f);
				this.targetSelector.disableFlag(f);
			}
		}
	}

	// ====================================================================== monture
	/** Sa monture : celle montree au Ligavox, sinon un cheval selle du maitre, libre, a moins de 24 blocs. */
	private Entity trouverMonture(LivingEntity maitre) {
		if (!(this.world instanceof ServerWorld))
			return null;
		Entity vehicule = maitre.getRidingEntity();
		if (this.monture != null) {
			Entity m = ((ServerWorld) this.world).getEntityByUuid(this.monture);
			if (m != null && m.isAlive() && m != vehicule && m.getPassengers().isEmpty() && getDistanceSq(m) < 48 * 48)
				return m;
		}
		for (net.minecraft.entity.passive.horse.AbstractHorseEntity h : this.world.getEntitiesWithinAABB(
				net.minecraft.entity.passive.horse.AbstractHorseEntity.class, getBoundingBox().grow(24, 8, 24),
				x -> x.isAlive() && x.isTame() && x.isHorseSaddled() && x != vehicule && x.getPassengers().isEmpty()
						&& maitre.getUniqueID().equals(x.getOwnerUniqueId())))
			return h;
		return null;
	}

	/**
	 * Le maitre est en selle : elle monte sa propre monture et le suit en la dirigeant (comme un joueur). Elle descend
	 * quand il descend. Sans monture, ou si la monture n'avance pas, elle se replie dans le Ligavox (voyage).
	 * @return vrai si elle est en selle (le reste de sa vie est en pause)
	 */
	private boolean chevaucher(LivingEntity maitre) {
		Entity v = getRidingEntity();
		if (maitre == null || !maitre.isPassenger()) {
			if (v != null) {
				poserMonture(v);
				stopRiding();
				dire("descend");
			}
			return false;
		}
		if (enVoyage())
			return false;
		if (v == null) {
			Entity m = trouverMonture(maitre);
			if (m == null)
				return false;
			if (getDistanceSq(m) > 3 * 3) {
				teleporterPres(m.getPosition());
				return true;
			}
			if (startRiding(m, true)) {
				dire("monte");
				this.immobileEnSelle = 0;
			}
			return true;
		}
		// une place a cote du maitre (a sa gauche, un peu en retrait), a sa hauteur s'il vole
		Vector3d regard = maitre.getLookVec();
		Vector3d cote = new Vector3d(-regard.z, 0, regard.x).normalize();
		Vector3d place = maitre.getPositionVec().add(cote.scale(-3.0)).add(regard.x * -1.5, 0, regard.z * -1.5);
		double dx = place.x - v.getPosX(), dz = place.z - v.getPosZ();
		double d = Math.sqrt(dx * dx + dz * dz);
		if (d > 64) {
			// trop loin : la monture et elle reviennent pres du maitre (plus de disparition)
			v.setPositionAndUpdate(place.x, maitre.getPosY() + 0.5, place.z);
			return true;
		}
		float yaw = (float) (net.minecraft.util.math.MathHelper.atan2(dz, dx) * (180D / Math.PI)) - 90F;
		Entity vm = maitre.getRidingEntity();
		boolean maitreVole = vm != null && !vm.isOnGround() && !vm.isInWater()
				&& this.world.isAirBlock(vm.getPosition().down()) && this.world.isAirBlock(vm.getPosition().down(2));
		if (maitreVole && !volante(v)) {
			// une monture qui ne vole pas ne suit pas un dragon : elle en descend et se replie dans le Ligavox
			poserMonture(v);
			stopRiding();
			return false;
		}
		if (v instanceof net.minecraft.entity.passive.horse.AbstractHorseEntity && !maitreVole) {
			// un cheval se dirige comme un joueur
			this.rotationYaw = yaw;
			this.rotationYawHead = yaw;
			this.renderYawOffset = yaw;
			this.moveForward = d > 5 ? 1.0F : 0F;
			this.moveStrafing = 0F;
			return true;
		}
		// toute autre monture (dragons, papillons, montures du mod) : elle la mene directement, au sol comme en vol
		menerMonture(v, vm, place, d, yaw, maitreVole);
		return true;
	}

	/**
	 * Retour du 16 decembre : « elle s'assoit sur le dragon, mais des que je m'envole elle disparait ». Les montures du mod
	 * ne savent pas suivre les ordres d'une passagere qui n'est pas un joueur : on deplace donc la monture nous-memes,
	 * a la vitesse du maitre (un peu plus pour rattraper), en volant a sa hauteur s'il vole.
	 */
	private void menerMonture(Entity v, Entity vm, Vector3d place, double d, float yaw, boolean vole) {
		if (v instanceof net.minecraft.entity.MobEntity) {
			((net.minecraft.entity.MobEntity) v).getNavigator().clearPath();
			((net.minecraft.entity.MobEntity) v).setMoveForward(0F);
		}
		double vitesseMaitre = vm == null ? 0.3 : Math.sqrt(Math.pow(vm.getPosX() - vm.prevPosX, 2) + Math.pow(vm.getPosZ() - vm.prevPosZ, 2));
		double vitesse = d < 1.5 ? 0 : Math.min(2.5, Math.max(0.25, vitesseMaitre) + Math.min(1.2, (d - 1.5) * 0.08));
		double vx = d < 0.01 ? 0 : (place.x - v.getPosX()) / d * vitesse;
		double vz = d < 0.01 ? 0 : (place.z - v.getPosZ()) / d * vitesse;
		double vy;
		boolean volait = v.hasNoGravity() && v.getPersistentData().getBoolean("lemope_menee_vol");
		if (v instanceof net.mcreator.lemopemod.legendes.DragonLegendaire) {
			// le dragon a son propre etat de vol (ses animations de vol en dependent, et sans lui il retombe)
			net.mcreator.lemopemod.legendes.DragonLegendaire dr = (net.mcreator.lemopemod.legendes.DragonLegendaire) v;
			if (dr.vole() != vole && (vole || dr.isOnGround() || dr.isInWater()))
				dr.setVole(vole);
		}
		if (vole) {
			if (!volait) {
				v.getPersistentData().putBoolean("lemope_menee_vol", true);
				v.getPersistentData().putBoolean("lemope_gravite_avant", !v.hasNoGravity());
				v.setNoGravity(true);
			}
			double cibleY = (vm != null ? vm.getPosY() : place.y);
			vy = net.minecraft.util.math.MathHelper.clamp((cibleY - v.getPosY()) * 0.25, -0.8, 0.8);
		} else {
			if (volait)
				poserMonture(v);
			vy = v.getMotion().y;
			if (v.collidedHorizontally && v.isOnGround())
				vy = 0.5; // une marche
		}
		v.rotationYaw = yaw;
		v.prevRotationYaw = yaw;
		if (v instanceof LivingEntity) {
			((LivingEntity) v).rotationYawHead = yaw;
			((LivingEntity) v).renderYawOffset = yaw;
		}
		if (v.stepHeight < 1.0F)
			v.stepHeight = 1.0F;
		v.setMotion(vx, vy, vz);
		v.velocityChanged = true;
		v.fallDistance = 0;
		this.rotationYaw = yaw;
		this.rotationYawHead = yaw;
		this.renderYawOffset = yaw;
	}

	/** Une monture qui sait voler : dragons, papillons, vautours, grues, griffons... */
	static boolean volante(Entity v) {
		if (v instanceof net.minecraft.entity.passive.IFlyingAnimal || v instanceof net.minecraft.entity.FlyingEntity)
			return true;
		String n = (v.getType().getRegistryName() == null ? "" : v.getType().getRegistryName().getPath()) + " "
				+ v.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT);
		for (String mot : new String[]{"dragon", "papillon", "vautour", "grue", "griffon", "phenix", "wyvern", "volant", "cigogne", "chouette",
				"aigle", "volf", "toucan", "polarpuffle", "apz", "beezdardar", "vouivre"})
			if (n.contains(mot))
				return true;
		return false;
	}

	/** La monture qu'elle menait en vol retrouve sa gravite (a l'atterrissage, ou quand elle en descend). */
	private static void poserMonture(Entity v) {
		if (v instanceof net.mcreator.lemopemod.legendes.DragonLegendaire)
			((net.mcreator.lemopemod.legendes.DragonLegendaire) v).setVole(false);
		if (v == null || !v.getPersistentData().getBoolean("lemope_menee_vol"))
			return;
		v.getPersistentData().remove("lemope_menee_vol");
		if (v.getPersistentData().getBoolean("lemope_gravite_avant"))
			v.setNoGravity(false);
		v.getPersistentData().remove("lemope_gravite_avant");
	}

	private int immobileEnSelle;
	private Vector3d ancienneSelle = Vector3d.ZERO;

	@Override
	public double getYOffset() {
		return isPassenger() ? -0.45 : super.getYOffset();
	}

	private int horsSelle;

	/** Le maitre part sur une monture : elle se replie (invisible, intouchable) et le suit ; elle revient quand il descend. */
	private void voyage(LivingEntity maitre) {
		boolean doit = maitre != null && maitre.isPassenger() && !isPassenger() && (enVoyage() || getDistanceSq(maitre) > 8 * 8);
		if (doit && !enVoyage()) {
			this.dataManager.set(VOYAGE, true);
			setAttackTarget(null);
			getNavigator().clearPath();
			setNoGravity(true);
			this.noClip = true;
			dire("voyage");
			((ServerWorld) this.world).spawnParticle(ParticleTypes.END_ROD, getPosX(), getPosY() + 1, getPosZ(), 20, 0.3, 0.6, 0.3, 0.05);
		}
		if (enVoyage()) {
			if (maitre == null || !maitre.isAlive()) {
				finVoyage(getPosX(), getPosY(), getPosZ());
				return;
			}
			setPosition(maitre.getPosX(), maitre.getPosY(), maitre.getPosZ());
			setMotion(Vector3d.ZERO);
			this.horsSelle = maitre.isPassenger() ? 0 : this.horsSelle + 1;
			// descendu dans l'eau, en vol plane ou en creatif : elle revient quand meme apres 2 secondes
			if (!maitre.isPassenger() && (maitre.isOnGround() || this.horsSelle > 40)) {
				Vector3d v = maitre.getLookVec();
				finVoyage(maitre.getPosX() - v.x * 1.5, maitre.getPosY(), maitre.getPosZ() - v.z * 1.5);
			}
		}
	}

	private void finVoyage(double x, double y, double z) {
		this.dataManager.set(VOYAGE, false);
		setNoGravity(false);
		this.noClip = false;
		setPosition(x, y, z);
		dire("retour");
		((ServerWorld) this.world).spawnParticle(ParticleTypes.END_ROD, x, y + 1, z, 20, 0.3, 0.6, 0.3, 0.05);
	}

	// ====================================================================== sac et butin
	/** Range un objet dans le sac ; ce qui ne rentre pas tombe par terre (si jeter) ou est rendu. */
	public ItemStack ranger(ItemStack st, boolean jeter) {
		// le butin va dans le sac, hors de sa reserve (sauf pour completer une pile deja dans la reserve)
		for (int i = 0; i < RESERVE && !st.isEmpty(); i++) {
			ItemStack r = this.sac.getStackInSlot(i);
			if (!r.isEmpty() && ItemStack.areItemsEqual(r, st) && ItemStack.areItemStackTagsEqual(r, st) && r.getCount() < r.getMaxStackSize()) {
				int n = Math.min(st.getCount(), r.getMaxStackSize() - r.getCount());
				r.grow(n);
				st.shrink(n);
			}
		}
		for (int i = RESERVE; i < this.sac.getSizeInventory() && !st.isEmpty(); i++) {
			ItemStack r = this.sac.getStackInSlot(i);
			if (r.isEmpty()) {
				this.sac.setInventorySlotContents(i, st.copy());
				st.setCount(0);
			} else if (ItemStack.areItemsEqual(r, st) && ItemStack.areItemStackTagsEqual(r, st) && r.getCount() < r.getMaxStackSize()) {
				int n = Math.min(st.getCount(), r.getMaxStackSize() - r.getCount());
				r.grow(n);
				st.shrink(n);
			}
		}
		this.sac.markDirty();
		ItemStack reste = st;
		if (jeter && !reste.isEmpty()) {
			this.world.addEntity(new ItemEntity(this.world, getPosX(), getPosY() + 0.5, getPosZ(), reste));
			return ItemStack.EMPTY;
		}
		return reste;
	}

	/** Prend un objet du sac (1 exemplaire) qui verifie le test ; vide si rien. */
	public ItemStack prendreDuSac(Predicate<ItemStack> test) {
		for (int i = 0; i < this.sac.getSizeInventory(); i++) {
			ItemStack st = this.sac.getStackInSlot(i);
			if (!st.isEmpty() && test.test(st))
				return this.sac.decrStackSize(i, 1);
		}
		return ItemStack.EMPTY;
	}

	public float remplissage() {
		int n = 0;
		for (int i = RESERVE; i < this.sac.getSizeInventory(); i++)
			if (!this.sac.getStackInSlot(i).isEmpty())
				n++;
		return n / (float) (this.sac.getSizeInventory() - RESERVE);
	}

	public boolean sacPlein() {
		return remplissage() >= 1F;
	}

	/**
	 * Sa reserve (retour du 22 decembre : « quand je lui donne des outils, elle me les rend ») : la premiere ligne du
	 * sac (9 cases) est a elle. Ce que tu y mets (outils, torches, blocs...) n'est jamais rendu ni range au coffre.
	 */
	public static final int RESERVE = 9;

	public static boolean dansReserve(int slot) {
		return slot < RESERVE;
	}

	// ====================================================================== progression
	public void gagnerXp(int n) {
		if (niveau() >= NIVEAU_MAX || n <= 0)
			return;
		this.xp += n;
		while (this.xp >= xpPourNiveau() && niveau() < NIVEAU_MAX) {
			this.xp -= xpPourNiveau();
			this.dataManager.set(NIVEAU, niveau() + 1);
			this.points++;
			appliquerNiveau();
			heal(getMaxHealth());
			dire("niveau");
			this.world.playSound(null, getPosition(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.NEUTRAL, 0.7F, 1.3F);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.TOTEM_OF_UNDYING, getPosX(), getPosY() + 1, getPosZ(), 30, 0.4, 0.8, 0.4, 0.2);
		}
	}

	protected void appliquerNiveau() {
		boolean a = armure();
		getAttribute(Attributes.MAX_HEALTH).setBaseValue(vieDeBase() + 5 * niveau() + 15 * this.aptitudes[0] + (a ? armureVie() : 0));
		getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(degatsDeBase() + 0.5 * this.aptitudes[1] + (a ? armureDegats() : 0));
		getAttribute(Attributes.ARMOR).setBaseValue(defenseDeBase() + 1.5 * this.aptitudes[2] + (a ? armureDefense() : 0));
		getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(vitesseDeBase() * (1 + 0.03 * this.aptitudes[3]));
		getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(robustesseDeBase() + (a ? armureDefense() * 0.5 : 0));
		if (getHealth() > getMaxHealth())
			setHealth(getMaxHealth());
	}

	private void equiper(PlayerEntity joueur, ItemStack st) {
		if (armure()) {
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + nom() + " : " + TextFormatting.WHITE + "Je la porte déjà."), true);
			return;
		}
		if (!joueur.abilities.isCreativeMode)
			st.shrink(1);
		this.dataManager.set(ARMURE, true);
		appliquerNiveau();
		heal((float) armureVie());
		this.world.playSound(null, getPosition(), SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE, SoundCategory.NEUTRAL, 1.0F, 1.1F);
		((ServerWorld) this.world).spawnParticle(ParticleTypes.ENCHANT, getPosX(), getPosY() + 1, getPosZ(), 40, 0.3, 0.8, 0.3, 0.5);
		jouer(ANIM_SALUT);
		dire("armure");
	}

	// ====================================================================== degats : hors service au lieu de mourir
	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (source == DamageSource.OUT_OF_WORLD)
			return super.attackEntityFrom(source, amount);
		if (this.world.isRemote)
			return false;
		if (inerte() || enVoyage()) {
			// rien ne se passe : un bruit de metal creux
			if (source.getTrueSource() instanceof PlayerEntity)
				this.world.playSound(null, getPosition(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.NEUTRAL, 0.25F, 1.9F);
			return false;
		}
		if (isInvulnerableTo(source))
			return false;
		Entity auteur = source.getTrueSource();
		if (auteur != null && auteur == getOwner())
			return false;
		if (parer(source, auteur))
			return false;
		// carcasse solide : un seul coup ne lui prend jamais plus de 15 % de sa vie (souffles de dragon, boss)
		amount = Math.min(amount, getMaxHealth() * 0.15F);
		if (source.isFireDamage())
			amount *= 0.5F;
		if (amount >= getHealth()) {
			tomber(true);
			return false;
		}
		return super.attackEntityFrom(source, amount);
	}

	@Override
	public boolean canBePushed() {
		return !inerte() && !enVoyage() && super.canBePushed();
	}

	@Override
	public void applyEntityCollision(Entity e) {
		if (!inerte() && !enVoyage())
			super.applyEntityCollision(e);
	}

	/**
	 * Retour du 22 decembre : « une entite invisible et intuable me pousse ». Repliee (voyage), elle suit le maitre a sa
	 * place exacte ; cote client, son propre tick la faisait encore pousser le joueur. Repliee ou a genoux : aucune
	 * collision, dans un sens comme dans l'autre.
	 */
	@Override
	protected void collideWithNearbyEntities() {
		if (!inerte() && !enVoyage())
			super.collideWithNearbyEntities();
	}

	@Override
	protected void collideWithEntity(Entity e) {
		if (!inerte() && !enVoyage())
			super.collideWithEntity(e);
	}

	@Override
	public boolean canBeCollidedWith() {
		return !enVoyage() && super.canBeCollidedWith();
	}

	private void tomber(boolean bruit) {
		setHealth(1.0F);
		this.dataManager.set(HORS_SERVICE, true);
		this.dataManager.set(ARMEE, false);
		this.repos = 0;
		setAttackTarget(null);
		getNavigator().clearPath();
		reglerIA(false);
		if (!bruit)
			return;
		if (missionActive())
			this.mission.chute(this);
		dire("panne");
		this.world.playSound(null, getPosition(), SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.NEUTRAL, 0.8F, 1.3F);
		this.world.playSound(null, getPosition(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.NEUTRAL, 0.5F, 0.8F);
	}

	private void relever(float vie) {
		this.dataManager.set(HORS_SERVICE, false);
		setHealth(Math.max(vie, 1.0F));
		dire("repare");
		jouer(ANIM_SALUT);
		this.world.playSound(null, getPosition(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.NEUTRAL, 0.8F, 1.4F);
	}

	// ====================================================================== interactions directes
	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		ItemStack st = joueur.getHeldItem(main);
		boolean client = this.world.isRemote;
		if (!isTamed()) {
			if (objetRecrutement(st)) {
				if (!client)
					recruter(joueur, st);
				return ActionResultType.func_233537_a_(client);
			}
			if (!client) {
				this.world.playSound(null, getPosition(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.NEUTRAL, 0.25F, 1.9F);
				String r = replique("inerte");
				if (r != null)
					joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + r), true);
			}
			return ActionResultType.func_233537_a_(client);
		}
		if (!isOwner(joueur))
			return ActionResultType.PASS;
		if (objetReparation(st) && (horsService() || getHealth() < getMaxHealth())) {
			if (!client) {
				if (!joueur.abilities.isCreativeMode)
					st.shrink(1);
				if (horsService())
					relever(getMaxHealth() * 0.5F);
				else
					heal(getMaxHealth() * 0.25F);
				((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, getPosX(), getPosY() + 1.2, getPosZ(), 8, 0.3, 0.5, 0.3, 0);
			}
			return ActionResultType.func_233537_a_(client);
		}
		if (horsService()) {
			if (!client)
				this.world.playSound(null, getPosition(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.NEUTRAL, 0.25F, 1.9F);
			return ActionResultType.func_233537_a_(client);
		}
		if (objetArmure() != null && st.getItem() == objetArmure()) {
			if (!client)
				equiper(joueur, st);
			return ActionResultType.func_233537_a_(client);
		}
		// tout le reste passe par le collier Ligavox (menu, ordres) : un clic sur elle ne fait plus rien
		return ActionResultType.PASS;
	}

	private void recruter(PlayerEntity joueur, ItemStack st) {
		if (!joueur.abilities.isCreativeMode)
			st.shrink(1);
		setTamedBy(joueur);
		this.dataManager.set(ORDRE, EQUILIBREE);
		appliquerNiveau();
		setHealth(getMaxHealth());
		this.world.setEntityState(this, (byte) 7);
		this.world.playSound(null, getPosition(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.NEUTRAL, 1.0F, 1.2F);
		jouer(ANIM_SALUT);
		dire("recrue");
		ItemStack cadeau = cadeauDeRecrutement();
		if (!cadeau.isEmpty() && !joueur.inventory.addItemStackToInventory(cadeau))
			joueur.dropItem(cadeau, false);
	}

	/**
	 * Point d'entree de tous les ordres (clic, menu du Ligavox, reseau). Verifie que le joueur est bien son maitre.
	 *
	 * @param action une attitude (0-3) ou une action (VIENS, SAC, TENUE_SUIVANTE, ATTAQUER, ALLER, TACHE...)
	 * @param cible  pour ATTAQUER : id de l'entite visee ; pour TACHE : le type de tache
	 * @param lieu   pour ALLER et TACHE : le bloc vise
	 */
	public void commander(ServerPlayerEntity joueur, int action, int cible, BlockPos lieu) {
		if (!isTamed() || !isOwner(joueur) || horsService() || !isAddedToWorld())
			return;
		if (action >= APTITUDE && action < APTITUDE + APTITUDES.length) {
			int i = action - APTITUDE;
			if (this.points > 0 && this.aptitudes[i] < RANG_MAX) {
				this.points--;
				this.aptitudes[i]++;
				appliquerNiveau();
				this.world.playSound(null, getPosition(), SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.NEUTRAL, 0.7F, 1.3F);
				((ServerWorld) this.world).spawnParticle(ParticleTypes.ENCHANT, getPosX(), getPosY() + 1, getPosZ(), 30, 0.3, 0.8, 0.3, 0.5);
			}
			return;
		}
		if (action >= 0 && action < ORDRES.length) {
			byte o = (byte) action;
			this.dataManager.set(ORDRE, o);
			setAttackTarget(null);
			this.cibleOrdonnee = null;
			getNavigator().clearPath();
			finirTache(null);
			this.poste = o == TENIR ? getPosition() : null;
			dire(new String[]{"prudente", "equilibree", "autonome", "tenir"}[o]);
			if (o == TENIR)
				suspendreMission();
			if (o == TENIR || o == AUTONOME)
				jouer(ANIM_ANALYSE);
			return;
		}
		if (action >= Mission.ORDRE && action < Mission.ORDRE + 300) {
			int r = action - Mission.ORDRE;
			if (r / 10 % 10 < Mission.HAUTEURS.length && r % 10 < 3)
				lancer(joueur, r / 100, r / 10 % 10, r % 10);
			return;
		}
		if (action == VIENS || action == ALLER || action == TACHE || action == ATTAQUER && !missionActive())
			suspendreMission();
		switch (action) {
			case MISSION_PAUSE :
				suspendreMission();
				garderZone();
				break;
			case MISSION_REPRENDRE :
				if (this.mission != null) {
					this.fileTaches.clear();
					finirTache(null);
					if (ordre() == TENIR)
						this.dataManager.set(ORDRE, EQUILIBREE);
					this.poste = null;
					if (enVoyage())
						finVoyage(getPosX(), getPosY(), getPosZ());
					this.mission.reprendre();
					garderZone();
				}
				break;
			case MISSION_ABANDON :
				suspendreMission();
				this.mission = null;
				garderZone();
				break;
			case PIERRE_PILE : {
				ItemStack pile = this.reserve.pile();
				if (!pile.isEmpty()) {
					this.finSansPierre = this.ticksExisted + 6000; // tu viens de la demander : elle ne la reprend pas tout de suite
					if (!joueur.inventory.addItemStackToInventory(pile))
						joueur.dropItem(pile, false);
				}
				break;
			}
			case REGLE_PAROLES :
				this.paroles = (this.paroles + 1) % PAROLES.length;
				break;
			case REGLE_MARQUEURS :
				this.montreMinerais = !this.montreMinerais;
				break;
			case REGLE_PIERRE :
				this.prendPierre = !this.prendPierre;
				this.finSansPierre = 0;
				break;
			case VIENS :
				if (joueur.world != this.world) {
					direMission("missionbloquee", "je suis dans une autre dimension, près de " + getPosition().getX() + ", " + getPosition().getY() + ", " + getPosition().getZ());
					break;
				}
				if (ordre() == TENIR)
					this.dataManager.set(ORDRE, EQUILIBREE);
				this.poste = null;
				finirTache(null);
				setAttackTarget(null);
				this.cibleOrdonnee = null;
				if (getDistanceSq(joueur) > 20 * 20 && !enVoyage()) {
					Vector3d v = joueur.getLookVec();
					setPositionAndUpdate(joueur.getPosX() - v.x * 2, joueur.getPosY(), joueur.getPosZ() - v.z * 2);
				} else
					getNavigator().tryMoveToEntityLiving(joueur, 1.3);
				dire("viens");
				break;
			case SAC :
				joueur.openContainer(new SimpleNamedContainerProvider((id, inv, p) -> new net.mcreator.lemopemod.confort.Tri.SacMenu(ContainerType.GENERIC_9X3, id, inv, this.sac, 3, 9),
						new StringTextComponent("Sac de " + nom() + " (1re ligne : sa réserve, elle la garde)")));
				this.world.playSound(null, getPosition(), SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, SoundCategory.NEUTRAL, 0.8F, 1.2F);
				dire("sac");
				break;
			case TENUE_SUIVANTE :
				if (nbTenues() > 1) {
					int t = (tenue() + 1) % nbTenues();
					this.dataManager.set(TENUE, (byte) t);
					this.world.playSound(null, getPosition(), SoundEvents.ITEM_ARMOR_EQUIP_IRON, SoundCategory.NEUTRAL, 0.8F, 1.1F);
					((ServerWorld) this.world).spawnParticle(ParticleTypes.ENCHANT, getPosX(), getPosY() + 1, getPosZ(), 30, 0.3, 0.8, 0.3, 0.5);
					joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + nom() + " : " + TextFormatting.WHITE + nomTenue(t)), true);
				}
				break;
			case RETIRER_ARMURE :
				if (armure() && objetArmure() != null) {
					this.dataManager.set(ARMURE, false);
					appliquerNiveau();
					ItemStack a = new ItemStack(objetArmure());
					if (!joueur.inventory.addItemStackToInventory(a))
						joueur.dropItem(a, false);
					this.world.playSound(null, getPosition(), SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, SoundCategory.NEUTRAL, 1.0F, 0.9F);
				}
				break;
			case ATTAQUER : {
				Entity e = this.world.getEntityByID(cible);
				if (e instanceof LivingEntity && e != joueur && e != this && e.isAlive() && canAttack((LivingEntity) e)) {
					this.cibleOrdonnee = (LivingEntity) e;
					setAttackTarget((LivingEntity) e);
					dire("cible");
				}
				break;
			}
			case ALLER :
				if (lieu != null) {
					this.dataManager.set(ORDRE, TENIR);
					this.poste = lieu;
					finirTache(null);
					setAttackTarget(null);
					getNavigator().tryMoveToXYZ(lieu.getX() + 0.5, lieu.getY(), lieu.getZ() + 0.5, 1.15);
					dire("aller");
				}
				break;
			case MONTURE : {
				Entity e = this.world.getEntityByID(cible);
				if (e != null && e.isAlive()) {
					this.monture = e.getUniqueID();
					jouer(ANIM_ANALYSE);
					dire("monture");
				}
				break;
			}
			case OUBLIER_MONTURE :
				this.monture = null;
				break;
			case ANNULER_TACHE :
				this.fileTaches.clear();
				if (aUneTache()) {
					finirTache(null);
					getNavigator().clearPath();
					dire("viens");
				}
				break;
			case TACHE :
				if (lieu != null && (cible == Memoire.BOIS || cible == Memoire.MINE || cible == Memoire.CHAMPS || cible == TACHE_COFFRE)) {
					if (cible == TACHE_COFFRE && sacVide()) {
						// sac vide : elle retient juste ce coffre pour plus tard
						this.coffre = lieu.toImmutable();
						dire("coffre");
						break;
					}
					if (cible == Memoire.MINE && !saitRecolter(this.world.getBlockState(lieu)) && !(reprendrePioche() && saitRecolter(this.world.getBlockState(lieu)))) {
						direMission("sansoutil", "");
						break;
					}
					if (aUneTache() && !lieu.equals(this.tacheLieu)) {
						// elle travaille deja : la nouvelle tache attend son tour (taches en chaine)
						if (this.fileTaches.size() < 5) {
							this.fileTaches.addLast(new long[]{cible, lieu.toLong()});
							jouer(ANIM_ANALYSE);
							dire("file");
						} else
							dire("filepleine");
						break;
					}
					demarrerTache(cible, lieu);
					if (ordre() == TENIR) {
						this.dataManager.set(ORDRE, EQUILIBREE);
						this.poste = null;
					}
					setAttackTarget(null);
					getNavigator().clearPath();
					jouer(ANIM_ANALYSE);
					dire(cible == Memoire.BOIS ? "bois" : cible == Memoire.MINE ? "mine" : cible == Memoire.CHAMPS ? "champs" : "coffre");
				}
				break;
			default :
				break;
		}
	}

	/** Tout ce que montre le menu du Ligavox (envoye au joueur). */
	public CompoundNBT fiche() {
		CompoundNBT d = new CompoundNBT();
		d.putString("nom", getDisplayName().getString());
		d.putInt("ordre", ordre());
		d.putInt("vie", (int) getHealth());
		d.putInt("vieMax", (int) getMaxHealth());
		d.putInt("niveau", niveau());
		if (niveau() < NIVEAU_MAX) {
			d.putInt("xp", this.xp);
			d.putInt("xpMax", xpPourNiveau());
		}
		d.putInt("intention", intention());
		if (aUneTache()) {
			d.putString("tache", nomTache());
			d.putInt("attente", this.fileTaches.size());
		}
		d.putInt("sac", Math.round(remplissage() * 100));
		d.putInt("tenues", nbTenues());
		d.putString("tenue", armure() ? "armure" : nomTenue(tenue()));
		d.putBoolean("armure", armure());
		d.putString("observe", this.memoire.resume());
		d.putInt("points", this.points);
		d.putIntArray("aptitudes", this.aptitudes);
		if (this.mission != null)
			d.put("mission", this.mission.fiche());
		d.putInt("pierre", this.reserve.total());
		d.putInt("paroles", this.paroles);
		d.putBoolean("marqueurs", this.montreMinerais);
		d.putBoolean("prendPierre", this.prendPierre);
		ItemStack pioche = outilPour(net.minecraft.block.Blocks.STONE.getDefaultState());
		if (!pioche.isEmpty())
			d.putString("pioche", pioche.getDisplayName().getString() + (pioche.isDamageable() ? " (" + (pioche.getMaxDamage() - pioche.getDamage()) + " coups)" : ""));
		d.putBoolean("coffre", this.coffre != null);
		return d;
	}

	/** Le maitre vient de faire quelque chose (appele par {@link CompagnonEvenements}). */
	public void observer(int habitude, float n) {
		int avant = this.memoire.favori();
		this.memoire.observer(habitude, n);
		if (ordre() == AUTONOME && this.memoire.favori() != avant && this.memoire.favori() >= 0)
			dire("apprend");
	}

	// ====================================================================== veille (atouts de machine)
	private int prochaineAlerte;

	/**
	 * Ce qu'un joueur ne voit pas, elle le voit : un monstre qui arrive dans le dos du maitre (elle le marque en
	 * surbrillance et le dit). Les minerais, eux, n'ont qu'un contour ({@link Marqueurs}), sans un mot.
	 */
	private void veille(LivingEntity maitre, boolean enCombat) {
		if (horsService() || enVoyage() || !(maitre instanceof PlayerEntity))
			return;
		intercepter(maitre);
		if (this.ticksExisted >= this.prochaineAlerte && this.ticksExisted % 10 == 0 && getDistanceSq(maitre) < 32 * 32) {
			for (MobEntity m : this.world.getEntitiesWithinAABB(MobEntity.class, maitre.getBoundingBox().grow(12, 5, 12),
					x -> x.isAlive() && !x.isPotionActive(Effects.GLOWING) && (x instanceof CreeperEntity || x.getAttackTarget() == maitre)
							&& !Cerveau.aLui(x, maitre) && x.getDistanceSq(maitre) < 10 * 10 && Cerveau.derriere(maitre, x))) {
				m.addPotionEffect(new EffectInstance(Effects.GLOWING, 160, 0));
				this.world.playSound(null, maitre.getPosition(), SoundEvents.BLOCK_NOTE_BLOCK_BELL, SoundCategory.NEUTRAL, 0.8F, 1.6F);
				direAvec("alerte", m.getDisplayName().getString() + " (" + (int) Math.sqrt(m.getDistanceSq(maitre)) + " blocs)");
				this.prochaineAlerte = this.ticksExisted + 200;
				break;
			}
		}
	}

	// ====================================================================== parade et interception
	private int prochaineParade, prochaineRiposte, prochaineInterception, prochaineRepliqueParade;

	/** Chance de parer un coup porte de face (0 = jamais). Aetheria : ses deux lames. */
	protected float chanceParade() {
		return 0F;
	}

	/** Sait-elle couper les fleches tirees sur son maitre ? */
	protected boolean intercepteFleches() {
		return false;
	}

	/**
	 * Parade : un coup ou un projectile qui arrive de face peut etre pare (aucun degat, etincelles, bruit de bouclier),
	 * puis elle riposte aussitot si l'agresseur est au contact. Pas plus d'une parade par seconde et demie, pour
	 * qu'elle reste battable. La Vivacite augmente la chance.
	 */
	private boolean parer(DamageSource source, @javax.annotation.Nullable Entity auteur) {
		float chance = chanceParade();
		if (chance <= 0 || auteur == null || this.ticksExisted < this.prochaineParade || isPassenger() || source.isExplosion() || source.isFireDamage()
				|| source.isMagicDamage() || source.isUnblockable())
			return false;
		Entity direct = source.getImmediateSource() != null ? source.getImmediateSource() : auteur;
		Vector3d regard = getLookVec();
		Vector3d vers = direct.getPositionVec().subtract(getPositionVec());
		vers = new Vector3d(vers.x, 0, vers.z);
		if (vers.lengthSquared() < 0.01 || new Vector3d(regard.x, 0, regard.z).normalize().dotProduct(vers.normalize()) < 0.2)
			return false; // dans le dos : pas de parade
		if (this.rand.nextFloat() >= chance + 0.02F * this.aptitudes[3])
			return false;
		this.prochaineParade = this.ticksExisted + 30;
		swingArm(Hand.MAIN_HAND);
		this.world.playSound(null, getPosition(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.NEUTRAL, 0.9F, 1.3F);
		this.world.playSound(null, getPosition(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.NEUTRAL, 0.2F, 2.0F);
		Vector3d e = getPositionVec().add(vers.normalize().scale(0.6)).add(0, 1.2, 0);
		((ServerWorld) this.world).spawnParticle(ParticleTypes.CRIT, e.x, e.y, e.z, 14, 0.2, 0.2, 0.2, 0.4);
		if (this.ticksExisted >= this.prochaineRepliqueParade) {
			dire("parade");
			this.prochaineRepliqueParade = this.ticksExisted + 400;
		}
		if (auteur instanceof LivingEntity && auteur == direct && getDistanceSq(auteur) < 3.2 * 3.2 && this.ticksExisted >= this.prochaineRiposte
				&& auteur != getOwner()) {
			this.prochaineRiposte = this.ticksExisted + 20;
			getLookController().setLookPositionWithEntity(auteur, 60F, 60F);
			attackEntityAsMob(auteur);
		}
		return true;
	}

	/** Une fleche (ou un autre projectile) file vers le maitre, a portee de ses lames : elle la coupe en vol. */
	private void intercepter(LivingEntity maitre) {
		if (!intercepteFleches() || this.ticksExisted < this.prochaineInterception || isPassenger() || getDistanceSq(maitre) > 7 * 7)
			return;
		for (net.minecraft.entity.projectile.ProjectileEntity t : this.world.getEntitiesWithinAABB(net.minecraft.entity.projectile.ProjectileEntity.class,
				getBoundingBox().grow(4.5, 3, 4.5), x -> x.isAlive() && x.func_234616_v_() != maitre && x.func_234616_v_() != this
						&& !Cerveau.aLui(x.func_234616_v_() instanceof LivingEntity ? (LivingEntity) x.func_234616_v_() : null, maitre))) {
			Vector3d m = t.getMotion();
			if (m.lengthSquared() < 0.09)
				continue; // plantee ou au repos
			Vector3d vers = maitre.getPositionVec().add(0, maitre.getHeight() * 0.5, 0).subtract(t.getPositionVec());
			if (vers.lengthSquared() > 9 * 9 || m.normalize().dotProduct(vers.normalize()) < 0.85)
				continue; // ne va pas vers le maitre
			((ServerWorld) this.world).spawnParticle(ParticleTypes.CRIT, t.getPosX(), t.getPosY(), t.getPosZ(), 12, 0.15, 0.15, 0.15, 0.3);
			((ServerWorld) this.world).spawnParticle(ParticleTypes.END_ROD, t.getPosX(), t.getPosY(), t.getPosZ(), 4, 0.1, 0.1, 0.1, 0.05);
			this.world.playSound(null, t.getPosition(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.NEUTRAL, 0.8F, 1.7F);
			t.remove();
			swingArm(Hand.MAIN_HAND);
			getLookController().setLookPosition(t.getPosX(), t.getPosY(), t.getPosZ(), 60F, 60F);
			this.prochaineInterception = this.ticksExisted + 8;
			if (this.ticksExisted >= this.prochaineRepliqueParade) {
				dire("fleche");
				this.prochaineRepliqueParade = this.ticksExisted + 400;
			}
			return;
		}
	}

	/** Une replique suivie d'un detail (nom, distance...). */
	protected void direAvec(String cle, String detail) {
		if (this.world.isRemote)
			return;
		String r = parle(cle) ? replique(cle) : null;
		LivingEntity m = getOwner();
		if (r != null && m instanceof PlayerEntity)
			((PlayerEntity) m).sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + nom() + " : " + TextFormatting.WHITE + r + " "
					+ TextFormatting.AQUA + detail), true);
	}

	/** Ce qu'elle dit toujours : un danger, et la reponse a un ordre que tu viens de donner. */
	private static final java.util.Set<String> TOUJOURS = new java.util.HashSet<>(java.util.Arrays.asList("alerte", "panne", "recrue", "inerte", "prudente",
			"equilibree", "autonome", "tenir", "bois", "mine", "champs", "coffre", "file", "filepleine", "viens", "aller", "cible", "monture", "point", "armure"));
	/** Ce qui te concerne : une fois toutes les 30 secondes au plus. Tout le reste se lit sur l'icone au-dessus de sa tete. */
	private static final java.util.Set<String> UTILES = new java.util.HashSet<>(java.util.Arrays.asList("plein", "outil", "fini", "niveau"));
	private final java.util.Map<String, Integer> dits = new java.util.HashMap<>();

	private boolean parle(String cle) {
		if (this.paroles == 2 || TOUJOURS.contains(cle) || "flane".equals(cle) && this.paroles == 1)
			return true;
		if (!UTILES.contains(cle) || this.dits.containsKey(cle) && this.ticksExisted - this.dits.get(cle) < 600)
			return false;
		this.dits.put(cle, this.ticksExisted);
		return true;
	}

	/** Envoie une replique au maitre (barre d'action), si elle en vaut la peine. */
	protected void dire(String cle) {
		if (this.world.isRemote)
			return;
		String r = parle(cle) ? replique(cle) : null;
		LivingEntity m = getOwner();
		if (r != null && m instanceof PlayerEntity)
			((PlayerEntity) m).sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + nom() + " : " + TextFormatting.WHITE + r), true);
	}

	// ====================================================================== sauvegarde
	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putByte("Ordre", ordre());
		nbt.putBoolean("HorsService", horsService());
		nbt.putByte("Tenue", (byte) tenue());
		nbt.putBoolean("Armure", armure());
		nbt.putInt("Cerveau", 3);
		if (this.mission != null)
			nbt.put("Mission", this.mission.ecrire());
		if (this.tenue != null)
			nbt.putIntArray("Zone", this.tenue);
		nbt.put("Pierre", this.reserve.ecrire());
		nbt.putInt("Paroles", this.paroles);
		nbt.putBoolean("SansMarqueurs", !this.montreMinerais);
		nbt.putBoolean("LaissePierre", !this.prendPierre);
		nbt.putIntArray("Aptitudes", this.aptitudes);
		nbt.putInt("Points", this.points);
		if (this.monture != null)
			nbt.putUniqueId("Monture", this.monture);
		if (aUneTache()) {
			nbt.putInt("TacheType", this.tacheType);
			nbt.putLong("TacheLieu", this.tacheLieu.toLong());
		}
		ListNBT file = new ListNBT();
		for (long[] t : this.fileTaches) {
			CompoundNBT e = new CompoundNBT();
			e.putInt("Type", (int) t[0]);
			e.putLong("Lieu", t[1]);
			file.add(e);
		}
		nbt.put("FileTaches", file);
		if (this.coffre != null)
			nbt.putLong("Coffre", this.coffre.toLong());
		nbt.putInt("Niveau", niveau());
		nbt.putInt("Xp", this.xp);
		nbt.put("Memoire", this.memoire.ecrire());
		if (this.poste != null) {
			nbt.putInt("PosteX", this.poste.getX());
			nbt.putInt("PosteY", this.poste.getY());
			nbt.putInt("PosteZ", this.poste.getZ());
		}
		ListNBT l = new ListNBT();
		for (int i = 0; i < this.sac.getSizeInventory(); i++) {
			ItemStack st = this.sac.getStackInSlot(i);
			if (!st.isEmpty()) {
				CompoundNBT t = new CompoundNBT();
				t.putByte("Slot", (byte) i);
				st.write(t);
				l.add(t);
			}
		}
		nbt.put("Sac", l);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		byte o = nbt.getByte("Ordre");
		if (nbt.getInt("Cerveau") < 2) {
			// ancien cerveau (8 ordres) : suivre, tenir, libre, 4 metiers, initiative
			byte[] conv = {EQUILIBREE, TENIR, AUTONOME, AUTONOME, AUTONOME, AUTONOME, AUTONOME, EQUILIBREE};
			o = o >= 0 && o < conv.length ? conv[o] : EQUILIBREE;
		}
		this.dataManager.set(ORDRE, (byte) Math.max(0, Math.min(ORDRES.length - 1, o)));
		this.mission = nbt.contains("Mission") ? Mission.lire(nbt.getCompound("Mission")) : null;
		this.tenue = nbt.getIntArray("Zone").length == 3 ? nbt.getIntArray("Zone") : null;
		this.reserve.lire(nbt.getList("Pierre", 10));
		this.paroles = nbt.contains("Paroles") ? Math.max(0, Math.min(2, nbt.getInt("Paroles"))) : 1;
		this.montreMinerais = !nbt.getBoolean("SansMarqueurs");
		this.prendPierre = !nbt.getBoolean("LaissePierre");
		if (nbt.contains("TacheType")) {
			this.tacheType = nbt.getInt("TacheType");
			this.tacheLieu = BlockPos.fromLong(nbt.getLong("TacheLieu"));
			this.tTache = this.world.getGameTime();
		}
		if (nbt.contains("Coffre"))
			this.coffre = BlockPos.fromLong(nbt.getLong("Coffre"));
		this.fileTaches.clear();
		ListNBT file = nbt.getList("FileTaches", 10);
		for (int i = 0; i < file.size(); i++)
			this.fileTaches.addLast(new long[]{file.getCompound(i).getInt("Type"), file.getCompound(i).getLong("Lieu")});
		if (nbt.contains("Tenue"))
			this.dataManager.set(TENUE, nbt.getByte("Tenue"));
		if (nbt.contains("Armure"))
			this.dataManager.set(ARMURE, nbt.getBoolean("Armure"));
		else if (nbt.getByte("Tenue") >= nbTenues() && objetArmure() != null) {
			// mondes de la version precedente : l'armure etait une « tenue » ; elle la garde
			this.dataManager.set(ARMURE, true);
			this.dataManager.set(TENUE, (byte) 0);
		}
		this.dataManager.set(NIVEAU, Math.min(NIVEAU_MAX, nbt.getInt("Niveau")));
		int[] apt = nbt.getIntArray("Aptitudes");
		for (int i = 0; i < apt.length && i < this.aptitudes.length; i++)
			this.aptitudes[i] = Math.max(0, Math.min(RANG_MAX, apt[i]));
		this.points = nbt.getInt("Points");
		if (nbt.getInt("Cerveau") < 3)
			this.points += niveau(); // anciens mondes : un point par niveau deja gagne
		if (nbt.hasUniqueId("Monture"))
			this.monture = nbt.getUniqueId("Monture");
		this.xp = nbt.getInt("Xp");
		this.memoire.lire(nbt.getCompound("Memoire"));
		if (nbt.contains("PosteX"))
			this.poste = new BlockPos(nbt.getInt("PosteX"), nbt.getInt("PosteY"), nbt.getInt("PosteZ"));
		ListNBT l = nbt.getList("Sac", 10);
		for (int i = 0; i < l.size(); i++) {
			CompoundNBT t = l.getCompound(i);
			int k = t.getByte("Slot") & 255;
			if (k < this.sac.getSizeInventory())
				this.sac.setInventorySlotContents(k, ItemStack.read(t));
		}
		appliquerNiveau();
		if (nbt.getBoolean("HorsService"))
			tomber(false);
	}

	@Override
	protected void dropInventory() {
		super.dropInventory();
		if (armure() && objetArmure() != null)
			entityDropItem(new ItemStack(objetArmure()));
		InventoryHelper.dropInventoryItems(this.world, this, this.sac);
	}

	// ====================================================================== animations
	private String speciale = "";
	private String joue = "";
	private int specialeFin;
	private boolean frappe;
	private long debutFrappe;

	/** Joue une animation speciale (cote serveur : envoyee aux clients). */
	protected void jouer(byte id) {
		if (!this.world.isRemote)
			this.world.setEntityState(this, id);
	}

	protected String nomAnimation(byte id) {
		return id == ANIM_ANALYSE ? "analyse" : id == ANIM_SALUT ? "salut" : id == ANIM_FENTE ? "fente" : id == ANIM_SORT ? "sort" : null;
	}

	protected int dureeAnimation(byte id) {
		return id == ANIM_ANALYSE ? 48 : id == ANIM_SALUT ? 32 : id == ANIM_FENTE ? 14 : 24;
	}

	@Override
	public void handleStatusUpdate(byte id) {
		String n = nomAnimation(id);
		if (n != null) {
			this.speciale = n;
			this.joue = "";
			this.specialeFin = this.ticksExisted + dureeAnimation(id);
		} else
			super.handleStatusUpdate(id);
	}

	/** Armes en main : en combat, ou de faction a son poste. */
	public boolean armesSorties() {
		return !inerte() && (armee() || isTamed() && ordre() == TENIR);
	}

	private <E extends IAnimatable> PlayState mouvement(AnimationEvent<E> event) {
		AnimationController<?> c = event.getController();
		if (inerte() || this.dead) {
			c.setAnimation(new AnimationBuilder().addAnimation("veille", EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}
		if (isPassenger()) {
			c.setAnimation(new AnimationBuilder().addAnimation("monte", EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}
		if (event.isMoving()) {
			c.setAnimation(new AnimationBuilder().addAnimation(armee() ? "run" : "walk", EDefaultLoopTypes.LOOP));
			return PlayState.CONTINUE;
		}
		String repos = armee() ? "garde" : ordre() == TENIR ? "faction" : "idle";
		c.setAnimation(new AnimationBuilder().addAnimation(repos, EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState attaque(AnimationEvent<E> event) {
		if (inerte() || this.ticksExisted < this.specialeFin)
			return PlayState.STOP;
		if (getSwingProgress(event.getPartialTick()) > 0f && !this.frappe) {
			this.frappe = true;
			this.debutFrappe = this.world.getGameTime();
			event.getController().markNeedsReload();
			event.getController().setAnimation(new AnimationBuilder().addAnimation("attack", EDefaultLoopTypes.PLAY_ONCE));
		}
		if (this.frappe && this.debutFrappe + 16L <= this.world.getGameTime())
			this.frappe = false;
		return this.frappe ? PlayState.CONTINUE : PlayState.STOP;
	}

	private <E extends IAnimatable> PlayState special(AnimationEvent<E> event) {
		if (inerte() || this.ticksExisted >= this.specialeFin) {
			this.joue = "";
			event.getController().markNeedsReload();
			return PlayState.STOP;
		}
		if (!this.speciale.equals(this.joue)) {
			this.joue = this.speciale;
			event.getController().markNeedsReload();
		}
		event.getController().setAnimation(new AnimationBuilder().addAnimation(this.speciale, EDefaultLoopTypes.PLAY_ONCE));
		return PlayState.CONTINUE;
	}

	private <E extends IAnimatable> PlayState fond(AnimationEvent<E> event) {
		String n = animationFond();
		if (n == null || inerte())
			return PlayState.STOP;
		event.getController().setAnimation(new AnimationBuilder().addAnimation(n, EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 6, this::mouvement));
		data.addAnimationController(new AnimationController<>(this, net.mcreator.lemopemod.outils.OrdreAnimations.ATTAQUE, 2, this::attaque));
		data.addAnimationController(new AnimationController<>(this, "special", 2, this::special));
		data.addAnimationController(new AnimationController<>(this, "fond", 0, this::fond));
	}

	@Override
	public AnimationFactory getFactory() {
		return this.factory;
	}
}
