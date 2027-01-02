package net.mcreator.lemopemod.village;

import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.IAnimatable;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.pathfinding.PathNavigator;
import net.minecraft.pathfinding.GroundPathNavigator;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.ItemParticleData;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.OpenDoorGoal;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.block.BedBlock;

import net.mcreator.lemopemod.village.Habitant.Caractere;
import net.mcreator.lemopemod.village.Habitant.Activite;
import net.mcreator.lemopemod.guilde.Territoires;

import java.util.List;
import java.util.ArrayList;

/**
 * Le corps d'un habitant. Toutes les demi-secondes, il choisit le plus urgent : fuir, dormir, manger, puis vivre sa vie.
 * Son allure vient d'{@link Apparence}. En vitrine (oeuf du menu creatif) il n'a pas de cite : il se montre, change de geste au clic
 * droit et de visage au clic droit accroupi, et n'est pas sauvegarde.
 */
public class HabitantEntity extends CreatureEntity implements IAnimatable {
	private static final DataParameter<Integer> VISAGE = EntityDataManager.createKey(HabitantEntity.class, DataSerializers.VARINT);
	private static final DataParameter<String> BULLE = EntityDataManager.createKey(HabitantEntity.class, DataSerializers.STRING);
	private static final DataParameter<Byte> GESTE = EntityDataManager.createKey(HabitantEntity.class, DataSerializers.BYTE);
	/** Les gestes montres au client, en plus de ce qui se voit deja (marcher, dormir). */
	public static final byte AUCUN = 0, COURT = 1, TRAVAILLE = 2, MACHE = 3, PARLE = 4;
	private AnimationFactory factory = new AnimationFactory(this);
	/** Le visage des animations en cours (-1 : aucun). */
	private int anime = -1;
	/** Sans valeur de depart : registerGoals est appele avant les champs. */
	private boolean vitrine;
	private int finGeste;
	/** Travail de nuit : on se couche plus tard d'autant. */
	static final int VEILLEE = 2000;
	/** Le trajet en cours par les routes, et ou il mene. */
	private List<BlockPos> trajet = new ArrayList<>();
	private BlockPos boutTrajet, vers;
	private int etape;

	private Territoires.Cite cite;
	private Habitant h;
	/** Ou il va (null : il reste la), et jusqu'a quand dure ce qu'il fait. */
	private BlockPos but;
	private int fin, finBulle, finRepas, sansRepas, sansTaverne;
	private HabitantEntity ami;
	/** Pour ne jamais rester coince : la distance au dernier controle, et le nombre de controles sans avancer. */
	private double avant = Double.MAX_VALUE;
	private int bloque;
	private Travail travail;

	public HabitantEntity(EntityType<? extends HabitantEntity> type, World world) {
		super(type, world);
		this.experienceValue = 0;
		this.stepHeight = 1.0F;
		enablePersistence();
	}

	void adopter(Territoires.Cite c, Habitant h) {
		this.cite = c;
		this.h = h;
		setCustomName(new StringTextComponent(h.nom));
		dataManager.set(VISAGE, h.visage);
		if (h.garde != null && h.vie > 20) // sinon un garde revient toujours blesse
			getAttribute(net.minecraft.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(h.garde.vie());
		setHealth(h.vie);
		for (net.minecraft.inventory.EquipmentSlotType s : net.minecraft.inventory.EquipmentSlotType.values())
			setDropChance(s, 0);
	}

	@Override
	protected void registerData() {
		super.registerData();
		dataManager.register(VISAGE, 0);
		dataManager.register(BULLE, "");
		dataManager.register(GESTE, AUCUN);
	}

	public Apparence apparence() {
		return Apparence.de(dataManager.get(VISAGE));
	}

	private void geste(byte g) {
		if (dataManager.get(GESTE) != g)
			dataManager.set(GESTE, g);
	}

	public String bulle() {
		return dataManager.get(BULLE);
	}

	@Override
	protected PathNavigator createNavigator(World w) {
		GroundPathNavigator n = new GroundPathNavigator(this, w);
		n.setBreakDoors(true); // ouvre les portes, avec OpenDoorGoal
		n.setCanSwim(true);
		return n;
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new SwimGoal(this));
		goalSelector.addGoal(1, new OpenDoorGoal(this, true));
		goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 0.42) {
			@Override
			public boolean shouldExecute() {
				return vitrine && dataManager.get(GESTE) == AUCUN && super.shouldExecute();
			}
		});
	}

	@Override
	protected boolean isMovementBlocked() {
		return super.isMovementBlocked() || isSleeping();
	}

	// ---------------------------------------------------------------- la vie

	@Override
	public void livingTick() {
		super.livingTick();
		if (world.isRemote || !isAlive())
			return;
		if (h == null) { // un corps sans personne (commande /summon)
			if (vitrine)
				poser();
			else if (ticksExisted > 20)
				remove();
			return;
		}
		if (ticksExisted % 20 == 0 && (Territoires.citeDe(world.getServer(), cite.proprietaire) != cite || !cite.habitants.contains(h) && !cite.registre.aventures.voyageurs.contains(h))) {
			if (travail != null)
				travail.quitter();
			remove(); // l'hotel de ville n'est plus la
			return;
		}
		h.pos = new BlockPos(getPosX(), getPosY() + 0.1, getPosZ()); // un chemin de terre est un peu plus bas qu'un bloc
		h.vie = getHealth();
		if (finBulle > 0 && ticksExisted >= finBulle) {
			finBulle = 0;
			dataManager.set(BULLE, "");
		}
		if (ticksExisted % 5 == 0)
			Routes.allure(cite, this, 1);
		if (ticksExisted % 100 == 0 && h.faim > 20)
			heal(1);
		if (finRepas > 0)
			macher();
		else if (ticksExisted % 10 == getEntityId() % 10)
			decider();
		if (h.activite == Activite.TRAVAILLE && travail != null && finRepas == 0 && ticksExisted % 5 == 0)
			travail.tic();
		boolean aide = h.activite == Activite.CHANTIER && but == null && h.poste == 0;
		if (aide && ticksExisted % 20 == 0) // sans metier, il donne un coup de main
			for (Chantier x : cite.chantiers)
				if (!x.fini && x.devant().distanceSq(getPosition()) < 40) {
					x.aide = Metiers.tic((ServerWorld) world) + 30;
					x.aides = Math.max(1, x.aides);
				}
		geste(h.activite == Activite.FUIT ? COURT : finRepas > 0 ? MACHE : aide || h.activite == Activite.CHANTIER && h.caractere == Caractere.BATISSEUR && but == null ? TRAVAILLE : h.activite == Activite.TRAVAILLE && travail != null && travail.agit() ? TRAVAILLE : AUCUN);
		if (ami != null && ami.isAlive() && h.activite == Activite.BAVARDE && getDistanceSq(ami) < 12)
			getLookController().setLookPositionWithEntity(ami, 20, 20);
	}

	// ---------------------------------------------------------------- en vitrine

	/** La fin du geste et de la bulle. */
	private void poser() {
		if (finGeste > 0 && ticksExisted >= finGeste) {
			finGeste = 0;
			geste(AUCUN);
			dataManager.set(BULLE, "");
		}
	}

	/** Un oeuf : personne de la cite, seulement un modele a regarder. */
	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld w, DifficultyInstance difficulte, SpawnReason raison, ILivingEntityData data, CompoundNBT tag) {
		if (h == null && raison == SpawnReason.SPAWN_EGG) {
			vitrine = true;
			dataManager.set(VISAGE, rand.nextInt(Apparence.nombre()));
		}
		return super.onInitialSpawn(w, difficulte, raison, data, tag);
	}

	/** Pour /summon : {Vitrine:1b,Visage:3}. */
	@Override
	public void readAdditional(CompoundNBT t) {
		super.readAdditional(t);
		if (t.getBoolean("Vitrine")) {
			vitrine = true;
			dataManager.set(VISAGE, t.getInt("Visage"));
			if (t.contains("Geste")) {
				geste(t.getByte("Geste"));
				finGeste = Integer.MAX_VALUE;
			}
		}
	}

	private void montrer(PlayerEntity p) {
		if (p.isSneaking()) {
			dataManager.set(VISAGE, apparence().ordinal() + 1);
			dataManager.set(BULLE, apparence().titre);
		} else {
			byte g = dataManager.get(GESTE);
			geste(g == PARLE ? MACHE : g == MACHE ? TRAVAILLE : PARLE);
			dataManager.set(BULLE, apparence().titre);
		}
		getNavigator().clearPath();
		getLookController().setLookPositionWithEntity(p, 30, 30);
		finGeste = ticksExisted + 100;
	}

	// ---------------------------------------------------------------- les animations

	private PlayState animer(AnimationEvent<HabitantEntity> event) {
		byte g = dataManager.get(GESTE);
		String a = isSleeping() ? "dort" : event.isMoving() ? g == COURT ? "course" : "marche" : g == MACHE ? "mange" : g == TRAVAILLE ? "travaille" : g == PARLE || !bulle().isEmpty() ? "parle" : "repos";
		event.getController().setAnimation(new AnimationBuilder().addAnimation(a, EDefaultLoopTypes.LOOP));
		return PlayState.CONTINUE;
	}

	@Override
	public void registerControllers(AnimationData data) {
		data.addAnimationController(new AnimationController<>(this, "mouvement", 5, this::animer));
	}

	@Override
	public AnimationFactory getFactory() {
		return factory;
	}

	/** Un autre visage a d'autres os : GeckoLib plante s'il continue l'animation de l'ancien corps, donc on repart de zero. */
	public void accorderAnimations() {
		int n = apparence().ordinal();
		if (n != anime) {
			anime = n;
			factory = new AnimationFactory(this);
		}
	}

	/** Se retrouve juste a cote de cet endroit, au plus a cette distance. Faux s'il n'y a pas de place. */
	boolean sauterPres(BlockPos ou, int r) {
		BlockPos mieux = null;
		for (int dy = 1; dy >= -3; dy--)
			for (int dx = -r; dx <= r; dx++)
				for (int dz = -r; dz <= r; dz++) {
					BlockPos p = ou.add(dx, dy, dz);
					if ((mieux == null || p.distanceSq(ou) < mieux.distanceSq(ou)) && world.getBlockState(p).getCollisionShape(world, p).isEmpty()
							&& world.getBlockState(p.up()).getCollisionShape(world, p.up()).isEmpty() && world.getFluidState(p).isEmpty()
							&& !world.getBlockState(p.down()).getCollisionShape(world, p.down()).isEmpty())
						mieux = p;
				}
		if (mieux == null)
			return false;
		((ServerWorld) world).spawnParticle(ParticleTypes.POOF, getPosX(), getPosY() + 1, getPosZ(), 12, 0.3, 0.6, 0.3, 0.01);
		double sol = world.getBlockState(mieux.down()).getCollisionShape(world, mieux.down()).getEnd(net.minecraft.util.Direction.Axis.Y);
		setPositionAndUpdate(mieux.getX() + 0.5, mieux.getY() - 1 + sol, mieux.getZ() + 0.5);
		getNavigator().clearPath();
		return true;
	}

	/** A-t-il du travail maintenant ? Prepare son metier, ou en change. */
	private boolean travaille(boolean nuit) {
		Chantier ch = Metiers.poste(cite, h);
		if (travail != null && (travail.ch != ch || travail instanceof TravailVolontaire)) {
			travail.quitter();
			travail = null;
			for (net.minecraft.inventory.EquipmentSlotType s : net.minecraft.inventory.EquipmentSlotType.values())
				setItemStackToSlot(s, ItemStack.EMPTY);
			getAttribute(net.minecraft.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(20);
			setHealth(Math.min(getHealth(), 20));
		}
		if (ch == null)
			return false;
		if (travail == null)
			travail = Metier.de(ch.bat).travail(this, h, cite, ch);
		return Terrain.charge(world, ch) && travail.auTravail(heure(), nuit);
	}

	private boolean garde() {
		Chantier ch = Metiers.poste(cite, h);
		return ch != null && ch.bat == Batiment.GARDE;
	}

	private boolean veilleur() {
		Chantier ch = Metiers.poste(cite, h);
		return ch != null && ch.bat == Batiment.TOUR_LANTERNE;
	}

	private long heure() {
		return world.getDayTime() % 24000;
	}

	/** Chacun a ses heures. */
	private boolean nuit() {
		if (garde())
			return TravailGarde.dort(h, heure());
		if (Metiers.poste(cite, h) != null && Metiers.poste(cite, h).bat == Batiment.TAVERNE)
			return TravailTavernier.dort(heure());
		if (veilleur())
			return TravailVeilleur.dort(heure());
		long t = heure(), tard = cite.registre.eco.actif(Economie.Decret.NUIT) || Economie.fete(world, cite) ? VEILLEE : 0;
		long coucher = (h.caractere == Caractere.COUCHE_TARD ? 15000 : 12800 + h.id % 5 * 150) + tard, lever = h.caractere == Caractere.LEVE_TOT ? 22300 : 23300 + h.id % 5 * 120;
		return t >= coucher && t < lever;
	}

	/** Seulement un modele a regarder ? */
	boolean enVitrine() {
		return h == null;
	}

	/** Fait-il partie de ceux qui se battent ? */
	boolean defend() {
		return h != null && cite != null && Raids.defend(cite, h, world.getGameTime());
	}

	/** Pendant un raid : les uns se battent, les autres se cachent. Vrai si c'est regle. */
	private boolean raid() {
		if (!cite.registre.guerre() || h.aventure != null && h.aventure.mission != 0)
			return false;
		if (Raids.defend(cite, h, world.getGameTime())) {
			if (isSleeping())
				wakeUp();
			if (travaille(false)) {
				if (h.activite != Activite.TRAVAILLE) {
					commencer(Activite.TRAVAILLE, null, 0);
					dire(rand.nextBoolean() ? "Aux armes !" : "Pour la cité !", 60);
				}
				return true;
			}
		}
		if (Alerte.volontaire(cite, h, world.getGameTime()) && !cite.chantiers.isEmpty()) {
			if (isSleeping())
				wakeUp();
			if (!(travail instanceof TravailVolontaire)) {
				if (travail != null)
					travail.quitter();
				travail = new TravailVolontaire(this, h, cite, cite.chantiers.get(0));
				h.activite = Activite.TRAVAILLE;
				dire("Je viens vous aider !", 60);
			}
			return true;
		}
		if (isSleeping())
			return true;
		if (h.activite != Activite.FUIT || ticksExisted >= fin) {
			if (h.activite != Activite.FUIT)
				dire(rand.nextBoolean() && cite.registre.raids.combat() ? "Les gobelins !" : "Tous à l'abri !", 60);
			BlockPos lit = Habitants.lit(cite, h);
			commencer(Activite.FUIT, lit != null && !cite.registre.alerte.expose(lit) ? lit : cite.pos, 600);
		}
		marcher(0.75);
		return true;
	}

	private void decider() {
		if (h.soins > 0) {
			seRemettre();
			return;
		}
		if (raid())
			return;
		LivingEntity danger = danger();
		if (danger != null) {
			if (isSleeping())
				wakeUp();
			if (h.activite != Activite.FUIT) {
				BlockPos abri = Habitants.lit(cite, h);
				commencer(Activite.FUIT, abri != null && abri.distanceSq(danger.getPosition()) > 36 ? abri : cite.pos, 200);
				dire("Au secours !", 60);
			}
			marcher(0.75);
			return;
		}
		if (h.activite == Activite.FUIT && ticksExisted < fin) {
			marcher(0.75);
			return;
		}
		if (h.aventure != null && h.aventure.mission != 0) {
			partir();
			return;
		}
		if (h.aventure != null && h.aventure.jours > 0) {
			visiter();
			return;
		}
		BlockPos lit = Habitants.lit(cite, h);
		boolean nuit = nuit();
		if (isSleeping()) {
			h.activite = Activite.DORT;
			if (!nuit || lit == null) {
				wakeUp();
				h.aDormi = true;
				commencer(Activite.MAISON, null, 60 + rand.nextInt(100));
				if (rand.nextInt(3) == 0)
					dire("Bien dormi !", 50);
			}
			return;
		}
		if (h.activite == Activite.ARRIVE) {
			if (but == null)
				commencer(Activite.ARRIVE, cite.pos, 2400);
			if (marcher(0.5) || nuit || ticksExisted >= fin) {
				dire("Quelle belle cité !", 80);
				commencer(Activite.PLACE, null, 120);
			}
			return;
		}
		// la faim passe avant le sommeil seulement quand elle est forte
		boolean faim = h.faim < 25 || !nuit && h.faim < (h.caractere == Caractere.GOURMAND ? 75 : 60);
		if (faim && h.activite != Activite.REPAS && ticksExisted >= sansRepas) {
			BlockPos c = Habitants.repas((ServerWorld) world, cite, h);
			if (c != null)
				commencer(Activite.REPAS, c, 2400);
			else {
				sansRepas = ticksExisted + 400;
				if (h.faim < 40) {
					commencer(Activite.FAIM, null, 80);
					dire("J'ai faim, et il n'y a rien à manger...", 80);
				}
			}
		}
		if (h.activite == Activite.REPAS) {
			if (marcher(0.5))
				manger();
			else if (ticksExisted >= fin)
				commencer(Activite.PLACE, null, 40);
			return;
		}
		if (nuit) {
			if (lit == null) {
				if (h.activite != Activite.VEILLE)
					commencer(Activite.VEILLE, cite.pos, 0);
				marcher(0.45);
				return;
			}
			if (h.activite != Activite.RENTRE)
				commencer(Activite.RENTRE, lit, 0);
			marcher(0.5);
			if (getDistanceSq(lit.getX() + 0.5, lit.getY(), lit.getZ() + 0.5) < 6.3 && world.getBlockState(lit).getBlock() instanceof BedBlock) {
				getNavigator().clearPath();
				startSleeping(lit);
				h.activite = Activite.DORT;
			}
			return;
		}
		boolean fete = Economie.fete(world, cite);
		if (!(fete && !garde()) && (h.activite != Activite.MAISON || ticksExisted >= fin))
			if (travaille(nuit)) {
				if (h.activite != Activite.TRAVAILLE)
					commencer(Activite.TRAVAILLE, null, 0);
				return;
			}
		if (h.activite == Activite.TRAVAILLE)
			fin = 0; // sa journee est finie
		boolean arrive = marcher(0.42);
		if (h.activite == Activite.BAVARDE && ami != null && (!ami.isAlive() || ami.isSleeping()))
			fin = 0;
		if (h.activite == Activite.TAVERNE && arrive && h.soiree != Economie.jour(world)) {
			diner();
			return;
		}
		if (h.activite == Activite.BAVARDE && arrive && rand.nextInt(6) == 0)
			dire(fete ? FETE[rand.nextInt(FETE.length)] : BAVARDAGES[rand.nextInt(BAVARDAGES.length)], 50);
		if (ticksExisted >= fin)
			choisir();
	}

	// ---------------------------------------------------------------- a l'infirmerie

	Habitant habitant() {
		return h;
	}

	/** Assomme : on le porte dans ce lit, ou devant l'infirmerie s'il n'y a plus de lit. */
	void tomber(BlockPos lit, BlockPos devant) {
		if (isSleeping())
			wakeUp();
		if (travail != null)
			travail.quitter();
		setHeldItem(Hand.MAIN_HAND, ItemStack.EMPTY);
		clearActivePotions();
		extinguish();
		fallDistance = 0;
		finRepas = 0;
		setHealth(1);
		h.activite = Activite.SOINS;
		but = null;
		getNavigator().clearPath();
		setPositionAndUpdate(devant.getX() + 0.5, devant.getY(), devant.getZ() + 0.5);
		if (lit != null && world.isBlockLoaded(lit) && world.getBlockState(lit).getBlock() instanceof BedBlock)
			startSleeping(lit);
	}

	/** Gueri. */
	void relever() {
		if (isSleeping())
			wakeUp();
		setHealth(getMaxHealth());
		commencer(Activite.PLACE, null, 60);
		dire("Me voilà sur pied !", 80);
	}

	private void seRemettre() {
		BlockPos lit = Infirmerie.lit(cite, h);
		if (isSleeping()) {
			if (lit != null && lit.equals(getBedPosition().orElse(null))) {
				h.activite = Activite.SOINS;
				return;
			}
			wakeUp();
		}
		Chantier ch = Habitants.trouver(cite, Batiment.INFIRMERIE);
		BlockPos ou = lit != null ? lit : ch == null ? null : ch.devant();
		if (ou == null)
			return;
		double d = getDistanceSq(ou.getX() + 0.5, ou.getY(), ou.getZ() + 0.5);
		if (lit != null && d < 6.3 && world.getBlockState(lit).getBlock() instanceof BedBlock) {
			getNavigator().clearPath();
			but = null;
			startSleeping(lit);
			h.activite = Activite.SOINS;
			return;
		}
		if (d < 9)
			return;
		if (h.activite != Activite.SOINS || !ou.equals(but))
			commencer(Activite.SOINS, ou, 0);
		marcher(0.4);
	}

	/** Il quitte la cite pour une mission : son corps disparait au bord du territoire. */
	private void partir() {
		if (isSleeping())
			wakeUp();
		if (h.activite != Activite.VOYAGE) {
			BlockPos p = null;
			for (int i = 0; i < 16 && p == null; i++)
				p = Habitants.frontiere((ServerWorld) world, cite);
			commencer(Activite.VOYAGE, p, 1200);
			setHeldItem(Hand.MAIN_HAND, TravailAventurier.enMain(h.aventure));
			h.fait = "";
			dire(DEPART[rand.nextInt(DEPART.length)], 80);
		}
		if (marcher(0.6) || ticksExisted >= fin)
			remove();
	}

	/** De passage : il attend a la taverne, jour et nuit. */
	private void visiter() {
		Chantier t = Habitants.trouver(cite, Batiment.TAVERNE);
		if (t == null)
			return;
		if (h.activite != Activite.TAVERNE)
			commencer(Activite.TAVERNE, Aventures.place((ServerWorld) world, t, false, rand), 3000);
		if (!marcher(0.5))
			return;
		if (rand.nextInt(60) == 0)
			dire(PASSAGE[rand.nextInt(PASSAGE.length)], 70);
		if (ticksExisted >= fin)
			commencer(Activite.TAVERNE, Aventures.place((ServerWorld) world, t, false, rand), 900 + rand.nextInt(900));
	}

	/** Arrive a table : on lui sert un plat, une fois par soir. */
	private void diner() {
		Chantier t = Habitants.trouver(cite, Batiment.TAVERNE);
		h.soiree = Economie.jour(world);
		ItemStack s = t == null ? ItemStack.EMPTY : Aventures.servir((ServerWorld) world, cite, t);
		if (s.isEmpty()) {
			h.soiree = -100;
			sansTaverne = ticksExisted + 6000;
			dire("Il n'y a plus rien à manger ?", 60);
			commencer(Activite.PLACE, null, 100);
			return;
		}
		h.humeur(h.caractere == Caractere.GOURMAND || h.caractere == Caractere.BAVARD ? 9 : 6);
		dire(DINER[rand.nextInt(DINER.length)], 60);
		avaler(s);
	}

	private static final String[] DEPART = {"En route !", "À nous l'aventure !", "On revient vite.", "Gardez-nous une part !"};
	private static final String[] PASSAGE = {"Je cherche une guilde.", "On m'a parlé de cette cité.", "J'ai marché trois jours pour venir ici.", "Le plat du jour est fameux !", "Il paraît qu'il y a un kraken, au large."};
	private static final String[] DINER = {"À la tienne !", "Ça sent bon, ici !", "La journée est finie !", "Comme d'habitude, s'il te plaît !"};
	private static final String[] FETE = {"Vive la cité !", "On danse ?", "Quelle belle fête !", "Encore un feu d'artifice !", "À la tienne !"};
	private static final String[] BAVARDAGES = {"Tu as vu ce toit ?", "Il paraît qu'on va agrandir.", "Quel temps !", "Haha !", "Et toi, ça va ?", "J'ai rêvé d'un dragon.", "On mange quoi ce soir ?",
			"Il faudrait plus de fleurs.", "Tu viens d'où, toi ?", "J'aime bien cette place."};

	private LivingEntity danger() {
		if (ticksExisted % 20 >= 10 && h.activite != Activite.FUIT)
			return null;
		double r = h.caractere == Caractere.BRAVE ? 3.5 : h.caractere == Caractere.CRAINTIF ? 13 : 8;
		boolean brave = garde();
		LivingEntity mieux = null;
		for (LivingEntity e : world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(getPosition()).grow(r, 4, r), v -> v instanceof IMob && v.isAlive()))
			if (!(brave && TravailGarde.proie(e)) && (mieux == null || getDistanceSq(e) < getDistanceSq(mieux)) && canEntityBeSeen(e))
				mieux = e;
		return mieux;
	}

	/** Rien d'urgent : il choisit selon son caractere. */
	private void choisir() {
		ami = null;
		if (Economie.fete(world, cite)) { // tout le monde sur la place
			if (rand.nextInt(3) == 0)
				dire(FETE[rand.nextInt(FETE.length)], 60);
			commencer(Activite.PLACE, autour(cite.pos, 6, 13), 120 + rand.nextInt(160));
			return;
		}
		Chantier taverne = ticksExisted >= sansTaverne && heure() > 9000 && heure() < 14500 ? Habitants.trouver(cite, Batiment.TAVERNE) : null;
		if (taverne != null && world.isBlockLoaded(taverne.devant()) && rand.nextInt(100) < (h.caractere == Caractere.SOLITAIRE ? 25 : h.caractere == Caractere.BAVARD || h.caractere == Caractere.GOURMAND ? 90 : 65)) {
			commencer(Activite.TAVERNE, Aventures.place((ServerWorld) world, taverne, false, rand), 700 + rand.nextInt(500));
			return;
		}
		List<Chantier> ouverts = new ArrayList<>(), finis = new ArrayList<>();
		for (Chantier c : cite.chantiers)
			(c.fini ? finis : ouverts).add(c);
		Caractere k = h.caractere;
		int chantier = ouverts.isEmpty() ? 0 : Habitants.trouver(cite, Batiment.HOTEL_DE_VILLE) == null ? 60 : k == Caractere.BATISSEUR ? 8 : 2, bavarde = k == Caractere.BAVARD ? 8 : k == Caractere.SOLITAIRE ? 0 : 3,
				flane = k == Caractere.CURIEUX || k == Caractere.REVEUR ? 7 : 4, place = k == Caractere.SOLITAIRE ? 0 : 3, maison = Habitants.maison(cite, h) == null ? 0 : k == Caractere.SOLITAIRE ? 4 : 1;
		if (heure() > 9000)
			place += 5; // le soir, on se retrouve sur la place
		int n = rand.nextInt(chantier + bavarde + flane + place + maison);
		if ((n -= chantier) < 0) {
			BlockPos d = ouverts.get(rand.nextInt(ouverts.size())).devant(), la = autour(d, 0, 3);
			commencer(Activite.CHANTIER, la == null ? d : la, 500 + rand.nextInt(400));
			return;
		}
		if ((n -= bavarde) < 0) {
			List<HabitantEntity> l = world.getEntitiesWithinAABB(HabitantEntity.class, getBoundingBox().grow(40, 10, 40),
					o -> o != this && o.h != null && o.cite == cite && o.libre());
			if (!l.isEmpty()) {
				HabitantEntity o = l.get(rand.nextInt(l.size()));
				int duree = 400 + rand.nextInt(300);
				commencer(Activite.BAVARDE, o.getPosition(), duree);
				o.commencer(Activite.BAVARDE, null, duree);
				ami = o;
				o.ami = this;
				return;
			}
		}
		if ((n -= maison) < 0 && maison > 0) {
			BlockPos lit = Habitants.lit(cite, h);
			if (lit != null) {
				commencer(Activite.MAISON, lit, 500 + rand.nextInt(500));
				return;
			}
		}
		if (n - place < 0) {
			commencer(Activite.PLACE, autour(cite.pos, 5, 9), 400 + rand.nextInt(400));
			return;
		}
		if (!finis.isEmpty() && rand.nextBoolean())
			commencer(Activite.FLANE, autour(finis.get(rand.nextInt(finis.size())).devant(), 0, 3), 300 + rand.nextInt(300));
		else
			commencer(Activite.FLANE, autour(cite.pos, 8, cite.registre.eco.actif(Economie.Decret.PORTES) ? 20 : k == Caractere.CURIEUX ? cite.rayon() - 4 : 24), 400 + rand.nextInt(300));
	}

	/** Peut-on lui proposer de bavarder ? */
	private boolean libre() {
		return !isSleeping() && finRepas == 0 && h.caractere != Caractere.SOLITAIRE && (h.activite == Activite.PLACE || h.activite == Activite.FLANE || h.activite == Activite.CHANTIER);
	}

	/** Un endroit ou se tenir, entre r0 et r1 blocs de la ; null : il reste ou il est. */
	private BlockPos autour(BlockPos c, int r0, int r1) {
		for (int i = 0; i < 12; i++) {
			double a = rand.nextDouble() * Math.PI * 2, r = r0 + rand.nextDouble() * Math.max(1, r1 - r0);
			int x = c.getX() + (int) Math.round(Math.cos(a) * r), z = c.getZ() + (int) Math.round(Math.sin(a) * r);
			if (!world.isBlockLoaded(new BlockPos(x, 64, z)) || cite.chantiers.stream().anyMatch(ch -> ch.couvre(x, z)))
				continue;
			BlockPos p = new BlockPos(x, Terrain.sol(world, x, z) + 1, z);
			if (world.getFluidState(p.down()).isEmpty() && Math.abs(p.getY() - c.getY()) < 12)
				return p;
		}
		return null;
	}

	private void commencer(Activite a, BlockPos ou, int duree) {
		if (h.activite == Activite.TRAVAILLE && a != Activite.TRAVAILLE && travail != null) {
			travail.quitter();
			setHeldItem(Hand.MAIN_HAND, ItemStack.EMPTY);
		}
		h.activite = a;
		but = ou;
		fin = ticksExisted + duree;
		bloque = 0;
		avant = Double.MAX_VALUE;
		getNavigator().clearPath();
	}

	/** Avance vers le but. Vrai quand il y est. */
	private boolean marcher(double vitesse) {
		if (but == null)
			return true;
		double d = getDistanceSq(but.getX() + 0.5, but.getY(), but.getZ() + 0.5);
		boolean bloc = h.activite == Activite.REPAS || but.equals(cite.pos) || h.activite == Activite.MAISON || h.activite == Activite.RENTRE || h.activite == Activite.SOINS || h.activite == Activite.FUIT && cite.registre.guerre();
		double pres = h.activite == Activite.BAVARDE ? 5 : but.equals(cite.pos) ? 30 : bloc ? 6.3 : 2.5;
		if (d < pres && (!bloc || Math.abs(but.getY() - getPosY()) < 2.6)) {
			getNavigator().clearPath();
			but = null;
			return true;
		}
		int etapeAvant = etape;
		BlockPos q = etape(but);
		if (getNavigator().noPath() || !q.equals(vers))
			getNavigator().tryMoveToXYZ(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, vitesse);
		vers = q;
		if (etape != etapeAvant) { // il avance le long d'une route, meme si elle fait un detour
			bloque = 0;
			avant = Double.MAX_VALUE;
		}
		if (ticksExisted % 60 < 10) {
			if (d > avant - 1)
				bloque++;
			else
				bloque = 0;
			avant = d;
			if (bloque >= 4) {
				bloque = 0;
				avant = Double.MAX_VALUE;
				if (!bloc) { // une simple envie : il change d'idee
					but = null;
					fin = 0;
					return false;
				}
				debloquer();
			}
		}
		return false;
	}

	/** Le prochain endroit vers lequel marcher : un bout de route si elle arrange, sinon le but lui-meme. */
	BlockPos etape(BlockPos p) {
		if (boutTrajet == null || boutTrajet.distanceSq(p) > 9 || etape < trajet.size() && getDistanceSq(trajet.get(etape).getX() + 0.5, getPosY(), trajet.get(etape).getZ() + 0.5) > 900) {
			boutTrajet = p.toImmutable();
			etape = 0;
			trajet = Routes.chemin(cite, getPosition(), p);
		}
		while (etape < trajet.size() && getDistanceSq(trajet.get(etape).getX() + 0.5, getPosY(), trajet.get(etape).getZ() + 0.5) < 9)
			etape++;
		if (etape < trajet.size())
			return trajet.get(etape);
		trajet = new ArrayList<>();
		if (getDistanceSq(p.getX() + 0.5, p.getY(), p.getZ() + 0.5) < 9)
			boutTrajet = null; // arrive : le prochain voyage se calcule de nouveau
		return p;
	}

	/** Combien de tics de travail il fait en cinq : content et bien nourri, il va plus vite. */
	int rythme() {
		return 5 + (h.moral >= 80 ? 1 : h.moral < 30 ? -1 : 0) + (cite.registre.eco.actif(Economie.Decret.RATION) ? 1 : 0);
	}

	/** Coince depuis une dizaine de secondes alors qu'il doit vraiment y aller : il se retrouve a cote de son but, jamais plante devant un mur. */
	private void debloquer() {
		for (int dy = 0; dy >= -2; dy--)
			for (int i = 0; i < 25; i++) {
				BlockPos p = but.add(i % 5 - 2, dy, i / 5 - 2);
				if (world.getBlockState(p).getCollisionShape(world, p).isEmpty() && world.getBlockState(p.up()).getCollisionShape(world, p.up()).isEmpty()
						&& world.getBlockState(p.down()).isSolidSide(world, p.down(), net.minecraft.util.Direction.UP)) {
					((ServerWorld) world).spawnParticle(ParticleTypes.POOF, getPosX(), getPosY() + 1, getPosZ(), 12, 0.3, 0.6, 0.3, 0.01);
					setPositionAndUpdate(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
					getNavigator().clearPath();
					return;
				}
			}
	}

	// ---------------------------------------------------------------- repas

	private void manger() {
		BlockPos c = Habitants.repas((ServerWorld) world, cite, h);
		ItemStack s = c == null || getDistanceSq(c.getX() + 0.5, c.getY(), c.getZ() + 0.5) > 30 ? ItemStack.EMPTY : Habitants.servir((ServerWorld) world, c, h);
		if (s.isEmpty()) {
			commencer(Activite.PLACE, null, 20);
			return;
		}
		avaler(s);
	}

	private void avaler(ItemStack s) {
		commencer(Activite.MANGE, null, 0);
		setHeldItem(Hand.MAIN_HAND, s);
		finRepas = ticksExisted + 50;
	}

	private void macher() {
		ItemStack s = getHeldItemMainhand();
		if (ticksExisted % 6 == 0 && !s.isEmpty()) {
			playSound(SoundEvents.ENTITY_GENERIC_EAT, 0.5F, 0.9F + rand.nextFloat() * 0.2F);
			((ServerWorld) world).spawnParticle(new ItemParticleData(ParticleTypes.ITEM, s), getPosX(), getPosYEye() - 0.2, getPosZ(), 4, 0.15, 0.1, 0.15, 0.03);
		}
		if (ticksExisted < finRepas)
			return;
		finRepas = 0;
		if (s.getItem().getFood() != null)
			h.nourrir(12 * s.getItem().getFood().getHealing());
		if (s.getItem() instanceof net.minecraft.item.SoupItem)
			entityDropItem(new ItemStack(net.minecraft.item.Items.BOWL));
		setHeldItem(Hand.MAIN_HAND, ItemStack.EMPTY);
		h.aMange = true;
		h.humeur(h.caractere == Caractere.GOURMAND ? 4 : 2);
		boolean diner = h.soiree == Economie.jour(world) && heure() > 9000;
		commencer(diner ? Activite.TAVERNE : Activite.PLACE, null, diner ? 500 + rand.nextInt(500) : 40);
	}

	// ---------------------------------------------------------------- avec le joueur

	void dire(String m, int duree) {
		dataManager.set(BULLE, m);
		finBulle = ticksExisted + duree;
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity p, Hand main) {
		if (main != Hand.MAIN_HAND)
			return ActionResultType.PASS;
		if (!world.isRemote && h == null && vitrine)
			montrer(p);
		if (!world.isRemote && h != null) {
			ItemStack s = p.getHeldItem(main);
			if (isSleeping())
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + h.nom + (h.soins > 0 ? " se remet : encore " + Infirmerie.minutes(cite, h) + " min environ." : " dort.")), true);
			else if (Gardes.tendre((net.minecraft.entity.player.ServerPlayerEntity) p, cite, h, s))
				dire("Merci, j'en prendrai soin !", 60);
			else if (finRepas == 0 && h.faim < 85 && Habitants.mangeable(s)) {
				ItemStack part = s.copy();
				part.setCount(1);
				if (!p.abilities.isCreativeMode)
					s.shrink(1);
				h.humeur(3);
				dire("Oh, merci !", 50);
				avaler(part);
			} else if ((h.aventure != null || metier() == Metier.TAVERNIER) && Aventures.ouvrir((net.minecraft.entity.player.ServerPlayerEntity) p, cite, h.aventure != null && h.aventure.jours == 0 ? 2 : 0)) {
				getLookController().setLookPositionWithEntity(p, 30, 30);
				dire(h.aventure == null ? "Il y a du monde, ce soir." : h.aventure.jours > 0 ? "Tu cherches quelqu'un pour ta guilde ?" : "Une mission pour nous ?", 60);
			} else if (metier() == Metier.GARDE && s.isEmpty() && !cite.registre.guerre() && Gardes.ouvrir((net.minecraft.entity.player.ServerPlayerEntity) p, cite, h.id)) {
				getLookController().setLookPositionWithEntity(p, 30, 30);
				dire("Rien à signaler !", 60);
			} else if (metier() == Metier.CARAVANIER && Caravane.ouvrir((net.minecraft.entity.player.ServerPlayerEntity) p, cite)) {
				getLookController().setLookPositionWithEntity(p, 30, 30);
				dire("Qu'est-ce qu'on vend ?", 60);
			} else if (metier() == Metier.RECUPERATEUR && Atelier.ouvrir((net.minecraft.entity.player.ServerPlayerEntity) p, cite)) {
				getLookController().setLookPositionWithEntity(p, 30, 30);
				dire("Qu'est-ce que je te fabrique ?", 60);
			} else if (metier() == Metier.COURSIER && Relais.ouvrir((net.minecraft.entity.player.ServerPlayerEntity) p, cite)) {
				getLookController().setLookPositionWithEntity(p, 30, 30);
				dire("Où est-ce qu'on t'emmène ?", 60);
			} else if (metier() == Metier.BIBLIOTHECAIRE && Bibliotheque.ouvrir((net.minecraft.entity.player.ServerPlayerEntity) p, cite)) {
				getLookController().setLookPositionWithEntity(p, 30, 30);
				dire("Que veux-tu savoir ?", 60);
			} else if (metier() == Metier.ALCHIMISTE && Laboratoire.ouvrir((net.minecraft.entity.player.ServerPlayerEntity) p, cite)) {
				getLookController().setLookPositionWithEntity(p, 30, 30);
				dire("De quoi as-tu besoin ?", 60);
			} else if (metier() == Metier.TISSEUSE && Filature.ouvrir((net.minecraft.entity.player.ServerPlayerEntity) p, cite)) {
				getLookController().setLookPositionWithEntity(p, 30, 30);
				dire("Qu'est-ce que je tisse ?", 60);
			} else if (metier() == Metier.FUMEUR && Fumoir.ouvrir((net.minecraft.entity.player.ServerPlayerEntity) p, cite)) {
				getLookController().setLookPositionWithEntity(p, 30, 30);
				dire("Qu'est-ce qu'on fume ?", 60);
			} else {
				getLookController().setLookPositionWithEntity(p, 30, 30);
				dire(parole(p), 80);
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + h.nom + TextFormatting.GRAY + " · " + h.caractere.titre + " · " + (metier() == null ? "" : metier().titre + " · ") + TextFormatting.WHITE + (h.activite == Activite.TRAVAILLE && !h.fait.isEmpty() ? h.fait : h.activite.titre)
						+ TextFormatting.GRAY + " · Ventre " + Math.round(h.faim) + " % · Moral " + Math.round(h.moral) + " %" + TextFormatting.GOLD + " · " + Economie.Rang.de(h.rang).titre), true);
			}
		}
		return ActionResultType.func_233537_a_(world.isRemote);
	}

	private Metier metier() {
		Chantier ch = Metiers.poste(cite, h);
		return ch == null ? null : Metier.de(ch.bat);
	}

	private String parole(PlayerEntity p) {
		if (Metiers.brasDroit(cite) == h && !cite.registre.conseil.isEmpty() && h.faim >= 30)
			return "Mon conseil : " + cite.registre.conseil;
		if (h.faim < 30)
			return "J'ai très faim. Mets à manger dans l'entrepôt, s'il te plaît.";
		if (h.maison == 0)
			return Metier.dortAuPoste(cite, h) ? "Je dors à mon poste. Un vrai lit, ce serait mieux !" : "Je n'ai pas de lit. Tu construis une maison ?";
		if (h.manques != 0 && rand.nextBoolean())
			for (Economie.Besoin b : Economie.Besoin.values())
				if ((h.manques >> b.ordinal() & 1) != 0)
					return "J'aimerais bien " + b.titre + ".";
		if (h.moral < 35)
			return "Ce n'est pas facile en ce moment...";
		String[] l;
		switch (h.caractere) {
			case LEVE_TOT :
				l = new String[]{"Le matin, la cité est à moi !", "Debout avant le soleil, comme toujours."};
				break;
			case COUCHE_TARD :
				l = new String[]{"La nuit, on voit mieux les étoiles.", "Déjà debout ? Moi, à peine."};
				break;
			case GOURMAND :
				l = new String[]{"Il ne manque qu'une boulangerie.", "Tu sens cette odeur ? Moi non plus, hélas."};
				break;
			case BAVARD :
				l = new String[]{"Ah, " + p.getName().getString() + " ! J'ai mille choses à te dire !", "Tu connais la dernière ?"};
				break;
			case SOLITAIRE :
				l = new String[]{"Bonjour. ... Voilà.", "J'aime quand c'est calme."};
				break;
			case CURIEUX :
				l = new String[]{"Il y a quoi, derrière la frontière ?", "J'ai fait tout le tour de la cité !"};
				break;
			case CRAINTIF :
				l = new String[]{"Tu es sûr qu'il n'y a pas de monstres ?", "Un mur autour, ce serait bien."};
				break;
			case BRAVE :
				l = new String[]{"Un monstre ? Où ça ?", "Donne-moi une épée et je garde la porte."};
				break;
			case BATISSEUR :
				l = new String[]{"C'est quoi, le prochain chantier ?", "Regarde-moi cette charpente !"};
				break;
			default :
				l = new String[]{"Ce nuage ressemble à un dragon.", "Hein ? Pardon, je rêvais."};
		}
		return l[rand.nextInt(l.length)];
	}

	// ---------------------------------------------------------------- coups et mort

	@Override
	public boolean attackEntityFrom(DamageSource source, float n) {
		if (source.getTrueSource() instanceof PlayerEntity && !((PlayerEntity) source.getTrueSource()).isCreative())
			return false; // un coup parti trop vite ne doit pas tuer un habitant
		if (h != null && h.soins > 0 && source != DamageSource.OUT_OF_WORLD)
			return false; // on ne frappe pas quelqu'un a terre
		if (source == DamageSource.IN_WALL && !world.isRemote && cite != null) { // pris dans un bloc : il se degage, il n'etouffe jamais
			if (!sauterPres(getPosition(), 5))
				setPositionAndUpdate(cite.pos.getX() + 0.5, cite.pos.getY() + 1, cite.pos.getZ() + 0.5);
			return false;
		}
		return super.attackEntityFrom(source, n);
	}

	@Override
	public void onDeath(DamageSource source) {
		if (!world.isRemote && h != null && Infirmerie.assommer((ServerWorld) world, cite, this, h, source))
			return;
		String cause = getCombatTracker().getDeathMessage().getString();
		super.onDeath(source);
		if (!world.isRemote && h != null)
			Habitants.mort((ServerWorld) world, cite, h, cause);
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	public boolean canBeLeashedTo(PlayerEntity p) {
		return false;
	}
}
