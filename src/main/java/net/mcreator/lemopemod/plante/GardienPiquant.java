package net.mcreator.lemopemod.plante;

import net.minecraftforge.items.ItemHandlerHelper;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Potions;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.PotionUtils;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.monster.ZombifiedPiglinEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.monster.EndermanEntity;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.block.IGrowable;
import net.minecraft.block.GrassBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.world.ZonesSansMonstres;
import net.mcreator.lemopemod.outils.Cultures;
import net.mcreator.lemopemod.invocation.Invocations;

import javax.annotation.Nullable;

import java.util.UUID;

/**
 * Le cactus gardien, un des trois enfants du Vieux Geant (Enfant), confie au joueur en bouture. Il grandit en quatre tailles (l'eau l'aide), monte la garde autour
 * de l'endroit ou il a ete plante, et porte des fleurs de saguaro quand il est adulte. Les cisailles le remettent en bouture.
 */
public class GardienPiquant extends CactusEntity {
	/** Ticks par taille ; adulte apres trois tailles, soit un jour de jeu sans eau. */
	private static final int TAILLE = 8000;
	public static final int ADULTE = 3 * TAILLE;
	/** Une fleur toutes les 10 minutes, trois au plus sur lui. */
	private static final int FLEUR = 12000, FLEURS_MAX = 3;
	private static final float[] ECHELLES = {0.5F, 0.68F, 0.88F, 1.15F};
	private static final DataParameter<Integer> STADE = EntityDataManager.createKey(GardienPiquant.class, DataSerializers.VARINT);
	private static final DataParameter<Integer> ENFANT = EntityDataManager.createKey(GardienPiquant.class, DataSerializers.VARINT);

	private boolean vitrine;
	/** Prince de lune : le bloc d'air qui brille a sa tete, et le centre de la zone sans monstres. */
	@Nullable
	private BlockPos lueur, zone;
	private int croissance, seve, fleurs;
	@Nullable
	private UUID proprietaire;

	public GardienPiquant(EntityType<? extends GardienPiquant> type, World world) {
		super(type, world, Rang.GARDIEN);
		this.recalculateSize(); // la premiere taille ne declenche aucun changement de donnee
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(STADE, 0);
		this.dataManager.register(ENFANT, 0);
	}

	/** Plante par un joueur : il est a lui, et garde cet endroit. */
	public void planter(PlayerEntity joueur, int croissance, Enfant enfant) {
		this.dataManager.set(ENFANT, enfant.ordinal());
		this.proprietaire = joueur.getUniqueID();
		habiter(this.getPosition());
		grandir(croissance);
		this.setHealth(this.getMaxHealth());
	}

	public Enfant enfant() {
		return Enfant.de(this.vitrine ? this.ticksExisted / 80 : this.dataManager.get(ENFANT));
	}

	/** Pour la page du bestiaire : adulte, et les trois enfants tour a tour. */
	public GardienPiquant enVitrine() {
		this.vitrine = true;
		return adulte();
	}

	/** Pour l'ecran du choix : adulte, et toujours le meme enfant. */
	public GardienPiquant enVitrine(Enfant e) {
		this.dataManager.set(ENFANT, e.ordinal());
		return adulte();
	}

	private GardienPiquant adulte() {
		this.dataManager.set(STADE, ECHELLES.length - 1);
		return this;
	}

	/** S'il meurt, il laisse une bouture neuve de lui-meme (pas celle d'un autre enfant). */
	@Override
	protected void dropSpecialItems(DamageSource source, int butin, boolean parJoueur) {
		super.dropSpecialItems(source, butin, parJoueur);
		entityDropItem(enfant().bouture());
	}

	@Override
	public ITextComponent getName() {
		return hasCustomName() ? super.getName() : enfant().nom();
	}

	public int stade() {
		return this.dataManager.get(STADE);
	}

	public float echelle() {
		return ECHELLES[Math.max(0, Math.min(3, stade()))];
	}

	/** La taille de sa boite suit celle de son modele. */
	@Override
	public float getRenderScale() {
		return echelle();
	}

	@Override
	public void notifyDataManagerChange(DataParameter<?> cle) {
		super.notifyDataManagerChange(cle);
		if (STADE.equals(cle))
			this.recalculateSize();
	}

	private void grandir(int ticks) {
		int avant = stade();
		this.croissance = Math.min(ADULTE, this.croissance + ticks);
		this.dataManager.set(STADE, this.croissance / TAILLE);
		float part = this.getHealth() / this.getMaxHealth();
		this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.rang.vie * force() * (enfant() == Enfant.LAINE ? 4 / 3.0 : 1));
		this.setHealth(part * this.getMaxHealth());
		if (stade() > avant && this.ticksExisted > 0) {
			this.playSound(SoundEvents.BLOCK_BAMBOO_PLACE, 1F, 0.8F);
			joie(20);
		}
	}

	/** Un quart de sa force par taille. */
	private float force() {
		return 0.25F * (stade() + 1);
	}

	@Override
	protected float coup() {
		return super.coup() * force() * (enfant() == Enfant.CORAIL ? 1.5F : 1);
	}

	@Override
	protected void touche(LivingEntity cible) {
		if (enfant() == Enfant.LUNE)
			cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60, 1));
	}

	// ------------------------------------------------------------------ pouvoirs
	/** Jusqu'ou porte son pouvoir : rien pour une pousse, puis 4, 8 et 12 blocs. */
	public int rayon() {
		return 4 * stade();
	}

	boolean eclaire() {
		return this.isAlive() && enfant() == Enfant.LUNE && stade() > 0;
	}

	private void pouvoir() {
		if (enfant() == Enfant.LUNE) {
			if (this.ticksExisted % 10 == 0)
				eclairer();
			if (this.ticksExisted % 40 == 0)
				proteger();
		} else if (rayon() == 0)
			return;
		else if (enfant() == Enfant.CORAIL) {
			if (this.ticksExisted % 20 == 0)
				cultiver((ServerWorld) this.world);
		} else if (this.ticksExisted % 60 == 0)
			soigner();
	}

	/** Un coeur toutes les 3 secondes pour un adulte : joueurs, betes apprivoisees et cactus. */
	private void soigner() {
		for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().grow(rayon(), 5, rayon()), e -> e != this && e.isAlive()
				&& e.getHealth() < e.getMaxHealth()
				&& (e instanceof PlayerEntity || e instanceof CactusEntity || e instanceof TameableEntity && ((TameableEntity) e).isTamed()))) {
			e.heal(0.5F * (stade() + 1));
			((ServerWorld) this.world).spawnParticle(ParticleTypes.HEART, e.getPosX(), e.getPosY() + e.getHeight() + 0.2, e.getPosZ(), 1, 0.2, 0.1, 0.2, 0);
		}
	}

	/** Une lueur suit sa tete, la nuit et a l'abri du soleil. */
	private void eclairer() {
		BlockPos p = new BlockPos(this.getPosX(), this.getPosYEye(), this.getPosZ());
		boolean allume = eclaire() && !(this.world.isDaytime() && this.world.canSeeSky(p));
		if (allume && p.equals(this.lueur) && this.world.getBlockState(p).getBlock() == PlantesVivantes.lueur)
			return;
		eteindre();
		if (allume && this.world.getBlockState(p).getBlock() == Blocks.AIR) {
			this.world.setBlockState(p, PlantesVivantes.lueur.getDefaultState(), 3);
			this.lueur = p;
		}
	}

	private void eteindre() {
		if (this.lueur != null && this.world.getBlockState(this.lueur).getBlock() == PlantesVivantes.lueur)
			this.world.setBlockState(this.lueur, Blocks.AIR.getDefaultState(), 3);
		this.lueur = null;
	}

	/** Les monstres n'apparaissent plus autour de son poste. */
	private void proteger() {
		BlockPos p = this.getMaximumHomeDistance() > 0 ? this.getHomePosition() : this.getPosition();
		if (this.zone != null && !this.zone.equals(p))
			ZonesSansMonstres.retirer(this.world, this.zone);
		this.zone = rayon() > 0 ? p : null;
		if (this.zone != null)
			ZonesSansMonstres.declarer(this.world, p, rayon());
	}

	@Override
	public void onRemovedFromWorld() {
		if (this.zone != null && !this.world.isRemote)
			ZonesSansMonstres.retirer(this.world, this.zone);
		this.zone = null;
		super.onRemovedFromWorld();
	}

	/** Autant de pousses que le jeu en donne deja dans cette zone : les cultures vont deux fois plus vite. La terre reste humide. */
	private void cultiver(ServerWorld w) {
		int r = rayon(), l = 2 * r + 1, n = Math.max(1, l * l * 5 * 20 * 3 / 4096);
		for (int i = 0; i < n; i++) {
			BlockPos p = this.getPosition().add(this.rand.nextInt(l) - r, this.rand.nextInt(5) - 2, this.rand.nextInt(l) - r);
			if (!w.isBlockLoaded(p))
				continue;
			BlockState b = w.getBlockState(p);
			if (b.getBlock() instanceof FarmlandBlock) {
				if (b.get(FarmlandBlock.MOISTURE) < 7)
					w.setBlockState(p, b.with(FarmlandBlock.MOISTURE, 7), 2);
			} else if (b.ticksRandomly() && (Cultures.estCulture(b) || b.getBlock() instanceof IGrowable && !(b.getBlock() instanceof GrassBlock))) {
				b.randomTick(w, p, this.rand);
				w.spawnParticle(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 2, 0.3, 0.2, 0.3, 0);
			}
		}
	}

	/** Une infante a cote : la terre labouree ne se tasse plus sous les pas. */
	static boolean cultureGardee(World w, BlockPos p) {
		return !w.getEntitiesWithinAABB(GardienPiquant.class, new AxisAlignedBB(p).grow(12, 5, 12),
				g -> g.enfant() == Enfant.CORAIL && g.getDistanceSq(p.getX() + 0.5, g.getPosY(), p.getZ() + 0.5) <= (g.rayon() + 0.5) * (g.rayon() + 0.5)).isEmpty();
	}

	private void joie(int n) {
		if (this.world instanceof ServerWorld)
			((ServerWorld) this.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, this.getPosX(), this.getPosY() + this.getHeight() * 0.8, this.getPosZ(), n,
					this.getWidth() * 0.6, 0.3, this.getWidth() * 0.6, 0);
	}

	/**
	 * Les monstres ordinaires, et toute creature du mod qui s'en prend a un joueur : beaucoup de peuples paisibles sont des « monstres » pour le jeu.
	 * Pas les creepers (ils feraient sauter la maison), ni les invocations et les betes d'un joueur.
	 */
	static boolean menace(LivingEntity e) {
		if (!(e instanceof IMob) || !(e instanceof MobEntity) || e instanceof CactusEntity || e instanceof CreeperEntity)
			return false;
		if (e.getPersistentData().hasUniqueId(Invocations.MAITRE) || e instanceof TameableEntity && ((TameableEntity) e).isTamed())
			return false;
		if (((MobEntity) e).getAttackTarget() instanceof PlayerEntity)
			return true;
		return "minecraft".equals(e.getType().getRegistryName().getNamespace()) && !(e instanceof EndermanEntity) && !(e instanceof ZombifiedPiglinEntity);
	}

	private boolean aLui(PlayerEntity joueur) {
		return this.proprietaire == null || this.proprietaire.equals(joueur.getUniqueID());
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote || !this.isAlive())
			return;
		if (this.ticksExisted % 20 == 0) {
			if (this.croissance < ADULTE)
				grandir(20);
			else if (this.fleurs < FLEURS_MAX && (this.seve += 20) >= FLEUR) {
				this.seve = 0;
				this.fleurs++;
			}
		}
		pouvoir();
		if (this.ticksExisted % 60 == 0 && this.fleurs > 0)
			joie(3); // il y a quelque chose a cueillir
		// apres un combat, il rentre a son poste
		if (this.ticksExisted % 100 == 0 && this.getAttackTarget() == null && !this.isWithinHomeDistanceCurrentPosition()) {
			BlockPos p = this.getHomePosition();
			this.getNavigator().tryMoveToXYZ(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 1.0);
		}
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float degats) {
		// son jardinier ne peut pas le blesser par megarde
		if (this.proprietaire != null && source.getTrueSource() instanceof PlayerEntity && aLui((PlayerEntity) source.getTrueSource()))
			return false;
		return super.attackEntityFrom(source, degats);
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (main != Hand.MAIN_HAND)
			return ActionResultType.PASS;
		if (this.world.isRemote)
			return ActionResultType.SUCCESS;
		ItemStack s = joueur.getHeldItem(main);
		boolean seau = s.getItem() == Items.WATER_BUCKET;
		if (seau || s.getItem() == Items.POTION && PotionUtils.getPotionFromItem(s) == Potions.WATER)
			arroser(joueur, s, seau);
		else if (s.getItem() == Items.SHEARS && aLui(joueur))
			couper(joueur, s);
		else if (this.fleurs > 0) {
			ItemHandlerHelper.giveItemToPlayer(joueur, new ItemStack(ClanPiquants.fleur, this.fleurs));
			this.fleurs = 0;
			this.world.setEntityState(this, JOIE);
		} else if (this.croissance < ADULTE)
			dire(joueur, enfant().il + " grandit : " + this.croissance * 100 / ADULTE + " %. L'eau l'aide à pousser.");
		else
			dire(joueur, enfant().role + ", " + rayon() + " blocs autour. Prochaine fleur dans " + ((FLEUR - this.seve) / 1200 + 1) + " min.");
		return ActionResultType.CONSUME;
	}

	private void arroser(PlayerEntity joueur, ItemStack s, boolean seau) {
		if (this.croissance >= ADULTE && this.getHealth() >= this.getMaxHealth()) {
			dire(joueur, enfant().il + " n'a pas soif.");
			return;
		}
		if (!joueur.abilities.isCreativeMode) {
			s.shrink(1);
			ItemHandlerHelper.giveItemToPlayer(joueur, new ItemStack(seau ? Items.BUCKET : Items.GLASS_BOTTLE));
		}
		this.playSound(SoundEvents.ENTITY_GENERIC_DRINK, 1F, 1.2F);
		joie(8);
		this.world.setEntityState(this, JOIE);
		this.heal(seau ? 40 : 15);
		if (this.croissance < ADULTE) {
			grandir(seau ? 6000 : 2000);
			dire(joueur, this.croissance < ADULTE ? enfant().il + " grandit : " + this.croissance * 100 / ADULTE + " %." : enfant().il + " est adulte et monte la garde !");
		}
	}

	/** Cisailles : il redevient une bouture, qui se souvient de sa taille. */
	private void couper(PlayerEntity joueur, ItemStack cisailles) {
		ItemStack b = enfant().bouture();
		if (this.croissance >= TAILLE)
			b.getOrCreateTag().putInt("Croissance", this.croissance);
		if (this.fleurs > 0)
			ItemHandlerHelper.giveItemToPlayer(joueur, new ItemStack(ClanPiquants.fleur, this.fleurs));
		cisailles.damageItem(1, joueur, j -> j.sendBreakAnimation(Hand.MAIN_HAND));
		this.playSound(SoundEvents.ENTITY_SHEEP_SHEAR, 1F, 1F);
		joie(12);
		eteindre();
		this.remove();
		ItemHandlerHelper.giveItemToPlayer(joueur, b);
	}

	private static void dire(PlayerEntity joueur, String texte) {
		joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + texte), true);
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld monde, DifficultyInstance difficulte, SpawnReason raison, @Nullable ILivingEntityData donnees,
			@Nullable CompoundNBT nbt) {
		if (raison == SpawnReason.SPAWN_EGG || raison == SpawnReason.DISPENSER) {
			this.dataManager.set(ENFANT, this.rand.nextInt(Enfant.values().length)); // l'oeuf du mode creatif le donne adulte, au hasard des trois
			grandir(ADULTE);
		}
		return super.onInitialSpawn(monde, difficulte, raison, donnees, nbt);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Croissance", this.croissance);
		nbt.putInt("Enfant", enfant().ordinal());
		nbt.putInt("Seve", this.seve);
		nbt.putInt("Fleurs", this.fleurs);
		if (this.proprietaire != null)
			nbt.putUniqueId("Proprietaire", this.proprietaire);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(ENFANT, nbt.getInt("Enfant"));
		this.croissance = 0;
		grandir(nbt.getInt("Croissance"));
		this.seve = nbt.getInt("Seve");
		this.fleurs = nbt.getInt("Fleurs");
		this.proprietaire = nbt.hasUniqueId("Proprietaire") ? nbt.getUniqueId("Proprietaire") : null;
	}
}
