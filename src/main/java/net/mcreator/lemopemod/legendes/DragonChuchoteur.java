package net.mcreator.lemopemod.legendes;

import net.mcreator.lemopemod.vampire.VampireNoble;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.ItemParticleData;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import javax.annotation.Nullable;

/**
 * Le Chuchoteur des Ombres : le grand-duc geant de Lilispera, monture de la cour d'Arkhangrad. Plumage violet,
 * disque facial lilas, yeux qui luisent, collier-croissant de metal noir. Il ne crache rien : son « souffle » est un
 * hululement qui glace (lenteur, faiblesse) et fait briller ceux qu'il touche (on les voit a travers les murs) ;
 * son coup d'ailes aveugle, et en vol il fond serres en avant sur ceux d'en dessous. Silencieux en vol, il voit la
 * nuit : son cavalier aussi. Il mange de la viande (lapin, poulet) et des araignees... faute d'araignees, leurs yeux.
 */
public class DragonChuchoteur extends DragonFeu {
	private static final RedstoneParticleData ONDE = new RedstoneParticleData(0.74F, 0.62F, 0.95F, 1.1F);

	public DragonChuchoteur(EntityType<? extends DragonChuchoteur> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Chuchoteur des Ombres";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.RABBIT_STEW || s.getItem() == Items.FERMENTED_SPIDER_EYE)
			return 4;
		if (s.getItem() == Items.RABBIT || s.getItem() == Items.SPIDER_EYE)
			return 2;
		if (s.getItem() == Items.CHICKEN || s.getItem() == Items.COD || s.getItem() == Items.MUTTON)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 10;
	}

	@Override
	protected double hauteurSelle() {
		return 1.45;
	}

	@Override
	protected double avantSelle() {
		return 0.0;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return enVol ? new Vector3d(1.8, 2.5, 0) : new Vector3d(1.6, 2.7, 0);
	}

	@Override
	protected double vitesseSol() {
		return 0.9;
	}

	@Override
	protected double vitesseVol() {
		return 1.6;
	}

	@Override
	protected double porteePouvoir() {
		return 14;
	}

	@Override
	protected double porteeJet() {
		return 16;
	}

	@Override
	public boolean isImmuneToFire() {
		return false;
	}

	@Override
	public boolean isOnSameTeam(Entity other) {
		if (!isTamed() && other instanceof VampireNoble)
			return true;
		return super.isOnSameTeam(other);
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (!this.world.isRemote && this.ticksExisted % 100 == 0)
			for (Entity p : this.getPassengers())
				if (p instanceof LivingEntity)
					((LivingEntity) p).addPotionEffect(new EffectInstance(Effects.NIGHT_VISION, 320, 0, false, false));
	}

	// ------------------------------------------------------------ hululement glacant
	private static SoundEvent son(String nom, SoundEvent sinon) {
		SoundEvent s = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("lemopemodv2", nom));
		return s == null ? sinon : s;
	}

	/** Deux notes graves, pas un rugissement. */
	@Override
	protected void sonElan() {
		this.playSound(son("chouette_hululement", SoundEvents.ENTITY_PHANTOM_AMBIENT), 3.0F, 1.0F);
	}

	/** Pas de souffle : le cri part en anneaux qui s'elargissent, d'ou qu'il soit pousse. */
	@Override
	protected void jet() {
		ServerWorld sw = (ServerWorld) this.world;
		Vector3d dir = viser(cibleSeul());
		Vector3d b = positionBouche(vole());
		double portee = porteeJet();
		Vector3d cote = Math.abs(dir.y) > 0.95 ? new Vector3d(1, 0, 0) : dir.crossProduct(new Vector3d(0, 1, 0)).normalize();
		Vector3d haut = cote.crossProduct(dir).normalize();
		// trois anneaux en route en meme temps
		for (int k = 0; k < 3; k++) {
			double t = 1 + ((38 - this.souffleReste) * 0.9 + k * portee / 3) % portee;
			double r = 0.4 + t * 0.17;
			int n = 10 + (int) (r * 5);
			for (int i = 0; i < n; i++) {
				double a = Math.PI * 2 * i / n;
				Vector3d p = b.add(dir.scale(t)).add(cote.scale(Math.cos(a) * r)).add(haut.scale(Math.sin(a) * r));
				sw.spawnParticle(ONDE, p.x, p.y, p.z, 1, 0, 0, 0, 0);
			}
		}
		if (this.souffleReste == 18)
			sonElan();
		if (this.souffleReste % 4 != 0)
			return;
		for (LivingEntity c : this.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(b, b.add(dir.scale(portee))).grow(5))) {
			if (c == this || estAmi(c) || this.isPassenger(c))
				continue;
			Vector3d vers = c.getPositionVec().add(0, c.getHeight() / 2, 0).subtract(b);
			double t = vers.dotProduct(dir);
			if (t >= 0 && t <= portee && vers.subtract(dir.scale(t)).length() < 1.4 + t * 0.17 + c.getWidth() / 2)
				toucheJet(c);
		}
	}

	/** Une chouette perd des plumes, elle ne crache pas de fumee. */
	private static void plumes(ServerWorld sw, Vector3d c, int n, double large) {
		sw.spawnParticle(new ItemParticleData(ParticleTypes.ITEM, new ItemStack(Items.FEATHER)), c.x, c.y + 0.6, c.z, n, large, 0.6, large, 0.06);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this), 3)) {
			c.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 1));
			c.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 80, 0));
			c.addPotionEffect(new EffectInstance(Effects.GLOWING, 200, 0));
		}
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
	}

	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		plumes(sw, centre, 50, 2.5);
		sw.spawnParticle(ParticleTypes.CLOUD, centre.x, centre.y - 0.6, centre.z, 24, 2.5, 0.1, 2.5, 0.12);
	}

	/** Vol de chouette : presque sans bruit. */
	@Override
	protected SoundEvent sonFrappe() {
		return SoundEvents.ENTITY_PHANTOM_FLAP;
	}

	/** En vol, elle fond serres en avant. */
	@Override
	protected void pouvoirVol(@Nullable LivingEntity cible) {
		this.recharge[2] = 50;
		action(4);
		Vector3d c = this.getPositionVec();
		particulesPluie((ServerWorld) this.world, c);
		for (LivingEntity e : this.world.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(c.x - 5, c.y - 20, c.z - 5, c.x + 5, c.y, c.z + 5)))
			if (e != this && !estAmi(e) && !this.isPassenger(e))
				touchePluie(e);
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		if (!c.attackEntityFrom(DamageSource.causeMobDamage(this), 6))
			return false;
		c.addPotionEffect(new EffectInstance(Effects.BLINDNESS, 60, 0));
		return true;
	}

	@Override
	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		plumes(sw, c.add(0, -1, 0), 30, 1.8);
		this.world.playSound(null, c.x, c.y, c.z, SoundEvents.ENTITY_PHANTOM_SWOOP, this.getSoundCategory(), 2.0F, 1.3F);
	}

	@Override
	protected void touchePluie(LivingEntity e) {
		if (e.attackEntityFrom(DamageSource.causeMobDamage(this), 7))
			e.addPotionEffect(new EffectInstance(Effects.GLOWING, 200, 0));
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
	}

	@Override
	public SoundEvent getAmbientSound() {
		return son("chouette_hululement", SoundEvents.ENTITY_PHANTOM_AMBIENT);
	}

	@Override
	protected float getSoundPitch() {
		return 1.0F + (this.rand.nextFloat() - 0.5F) * 0.15F;
	}

	@Override
	protected float getSoundVolume() {
		return 0.8F;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return son("chouette_cri", SoundEvents.ENTITY_PARROT_HURT);
	}

	@Override
	public SoundEvent getDeathSound() {
		return son("chouette_cri", SoundEvents.ENTITY_PHANTOM_DEATH);
	}
}
