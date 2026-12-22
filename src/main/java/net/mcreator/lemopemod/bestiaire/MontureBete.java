package net.mcreator.lemopemod.bestiaire;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.Pose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.rat.MontureTribu;

import javax.annotation.Nullable;

/**
 * Montures du bestiaire : celles qui se couvent ou se plantent (araignee, golem) grandissent, l'hippocampe s'apprivoise deja adulte.
 * Croissance de 0 a 1 : sous GERME, c'est encore un oeuf (ou un caillou) ; ensuite la bete grossit jusqu'a sa taille adulte.
 * Elle grandit toute seule, plus vite si on la nourrit.
 */
public abstract class MontureBete extends MontureTribu {
	private static final DataParameter<Float> CROISSANCE = EntityDataManager.createKey(MontureBete.class, DataSerializers.FLOAT);
	/** Part de la croissance passee en oeuf. */
	public static final float GERME = 0.2F;
	private int age;

	protected MontureBete(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(CROISSANCE, 1F);
	}

	// ------------------------------------------------------------------ ce que chaque espece precise
	/** Duree totale de la croissance (ticks) ; 0 = nait adulte. */
	protected abstract int duree();

	/** Taille adulte par rapport au modele. */
	protected abstract float tailleAdulte();

	protected abstract double vieAdulte();

	/** Hauteur et recul du siege (blocs, a l'echelle du modele). */
	protected abstract double siegeHaut();

	protected abstract double siegeRecul();

	/** Ticks de croissance gagnes avec cet aliment ; 0 = il n'en veut pas. */
	protected abstract int aliment(ItemStack s);

	protected abstract String conseilAliment();

	// ------------------------------------------------------------------ croissance
	public float croissance() {
		return this.dataManager.get(CROISSANCE);
	}

	public boolean adulte() {
		return croissance() >= 1F;
	}

	/** Encore dans l'oeuf (ou simple caillou). */
	public boolean enGerme() {
		return croissance() < GERME;
	}

	/** Echelle du modele a dessiner. */
	public float echelle() {
		float c = croissance();
		return c < GERME ? 1F : MathHelper.lerp((c - GERME) / (1F - GERME), 0.22F, tailleAdulte());
	}

	/** Depuis l'objet pose par le joueur : on repart de zero, et la bete est deja a lui. */
	public void naitre(@Nullable PlayerEntity maitre, int robe) {
		this.setVariante(robe);
		this.age = 0;
		grandir(0);
		if (maitre != null)
			apprivoiser(maitre);
		this.enablePersistence();
	}

	private void grandir(int ticks) {
		if (duree() <= 0)
			return;
		boolean germe = enGerme(), adulte = adulte();
		this.age = Math.min(duree(), this.age + ticks);
		float c = this.age / (float) duree();
		this.dataManager.set(CROISSANCE, c);
		double avant = this.getMaxHealth();
		double vie = Math.max(8, vieAdulte() * (0.15 + 0.85 * c));
		this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(vie);
		this.setHealth((float) Math.min(vie, this.getHealth() + Math.max(0, vie - avant)));
		if (ticks <= 0)
			return;
		PlayerEntity m = getMaitre();
		if (germe && !enGerme()) {
			particules(ParticleTypes.CLOUD, 25);
			this.world.setEntityState(this, ANIM_CRI);
			if (m != null)
				m.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + texteNaissance()), false);
		} else if (!adulte && adulte()) {
			particules(ParticleTypes.HEART, 15);
			if (m != null)
				m.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + texteAdulte()), false);
		}
	}

	protected String texteNaissance() {
		return "Ton œuf vient d'éclore !";
	}

	/** Clic droit avant la naissance. */
	protected String texteGerme() {
		return "L'œuf n'a pas encore éclos.";
	}

	protected String texteAdulte() {
		return nomFamilier() + " est adulte !";
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (!this.world.isRemote && duree() > 0 && !adulte() && this.ticksExisted % 40 == 0)
			grandir(40);
	}

	/** Un oeuf ne bouge pas. */
	@Override
	protected boolean isMovementBlocked() {
		return super.isMovementBlocked() || enGerme();
	}

	@Override
	public void notifyDataManagerChange(DataParameter<?> cle) {
		if (CROISSANCE.equals(cle))
			this.recalculateSize();
		super.notifyDataManagerChange(cle);
	}

	@Override
	public EntitySize getSize(Pose pose) {
		return enGerme() ? EntitySize.flexible(0.8F, 1.1F) : super.getSize(pose).scale(echelle() / tailleAdulte());
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putInt("Age", this.age);
		nbt.putFloat("Croissance", croissance());
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		this.age = nbt.getInt("Age");
		super.readAdditional(nbt);
		if (nbt.contains("Croissance"))
			this.dataManager.set(CROISSANCE, nbt.getFloat("Croissance"));
	}

	@Override
	public ILivingEntityData onInitialSpawn(IServerWorld monde, DifficultyInstance difficulte, SpawnReason raison, @Nullable ILivingEntityData data,
			@Nullable CompoundNBT tag) {
		ILivingEntityData r = super.onInitialSpawn(monde, difficulte, raison, data, tag);
		this.age = duree(); // oeuf d'apparition ou commande : deja adulte
		setVariante(robeAuHasard());
		return r;
	}

	protected int robeAuHasard() {
		return this.rand.nextInt(nbVariantes());
	}

	// ------------------------------------------------------------------ clics
	protected void dire(PlayerEntity joueur, String texte) {
		joueur.sendStatusMessage(new StringTextComponent(texte), true);
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (adulte() || sauvage() || !isOwner(joueur))
			return super.func_230254_b_(joueur, main);
		if (!this.world.isRemote) {
			ItemStack s = joueur.getHeldItem(main);
			int gain = enGerme() ? 0 : aliment(s);
			if (gain > 0) {
				grandir(gain);
				if (!joueur.abilities.isCreativeMode)
					s.shrink(1);
				particules(ParticleTypes.HAPPY_VILLAGER, 6);
			}
			if (enGerme()) {
				int naissance = Math.max(1, (int) Math.ceil((duree() * GERME - this.age) / 1200F));
				dire(joueur, TextFormatting.AQUA + texteGerme() + " Naissance dans " + naissance + " min." + (aliment(s) > 0
						? TextFormatting.YELLOW + " Garde ça : tu pourras le nourrir une fois né." : TextFormatting.GRAY + " Rien à lui donner avant."));
				return ActionResultType.CONSUME;
			}
			int reste = Math.max(1, (duree() - this.age) / 1200);
			dire(joueur, TextFormatting.AQUA + nomFamilier() + " : " + TextFormatting.WHITE + (int) (croissance() * 100) + " %" + TextFormatting.GRAY + " (encore "
					+ reste + " min, " + conseilAliment() + ")"));
		}
		return ActionResultType.func_233537_a_(this.world.isRemote);
	}

	@Override
	protected boolean accepteCoffre() {
		return false;
	}

	@Override
	protected String animCourse() {
		return "run";
	}

	/** Un compagnon ne disparait pas quand on passe en paisible. */
	@Override
	protected boolean isDespawnPeaceful() {
		return false;
	}

	@Override
	public float getBlockPathWeight(BlockPos pos, IWorldReader monde) {
		return 0F;
	}

	// ------------------------------------------------------------------ cavalier
	@Override
	protected double siege() {
		return siegeHaut() * echelle() - 0.25;
	}

	@Override
	public void updatePassenger(Entity passager) {
		if (!this.isPassenger(passager)) {
			super.updatePassenger(passager);
			return;
		}
		double r = this.renderYawOffset * Math.PI / 180, recul = siegeRecul() * echelle();
		passager.setPosition(this.getPosX() + Math.sin(r) * recul, this.getPosY() + this.getMountedYOffset() + passager.getYOffset(), this.getPosZ() - Math.cos(r) * recul);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(3, 2, 3);
	}

	/** Monte et en l'air : animation de saut. */
	@Override
	protected boolean estEnVol() {
		return this.isBeingRidden() && !this.onGround && !this.isInWater() && Math.abs(this.getMotion().y) > 0.12;
	}

	@Override
	protected String animVol() {
		return "saut";
	}
}
