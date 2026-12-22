package net.mcreator.lemopemod.legendes;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import javax.annotation.Nullable;
import java.util.List;

/**
 * Le Dragonnet d'epaule : de la taille d'un perroquet. Une fois apprivoise, un clic main vide et il saute sur l'epaule de son maitre
 * (touche V pour qu'il redescende). De la-haut il crache des etincelles sur ceux qui s'en prennent a son maitre, feule quand un
 * monstre l'a repere, et amortit ses chutes. Trop petit pour une selle.
 */
@Mod.EventBusSubscriber(modid = "lemopemodv2")
public class Dragonnet extends DragonPattes {
	private static final DataParameter<Boolean> EPAULE = EntityDataManager.createKey(Dragonnet.class, DataSerializers.BOOLEAN);
	private static final RedstoneParticleData AMETHYSTE = new RedstoneParticleData(0.75F, 0.45F, 1.0F, 0.8F);
	private int etincelle, alerte;

	public Dragonnet(EntityType<? extends Dragonnet> type, World world) {
		super(type, world);
		this.stepHeight = 1.0F;
	}

	@Override
	protected void registerData() {
		super.registerData();
		this.dataManager.register(EPAULE, false);
	}

	@Override
	public String nomFamilier() {
		return "Dragonnet d'épaule";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.EMERALD || s.getItem() == Items.CAKE)
			return 4;
		if (s.getItem() == Items.COOKIE || s.getItem() == Items.GLOWSTONE_DUST || s.getItem() == Items.HONEYCOMB)
			return 2;
		if (s.getItem() == Items.SWEET_BERRIES || s.getItem() == Items.SPIDER_EYE || s.getItem() == Items.MELON_SLICE)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 6;
	}

	@Override
	protected double hauteurSelle() {
		return 0.3;
	}

	@Override
	protected double avantSelle() {
		return 0.0;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return new Vector3d(0.45, 0.35, 0);
	}

	@Override
	public boolean isImmuneToFire() {
		return false;
	}

	@Override
	protected boolean peutVoler() {
		return true;
	}

	@Override
	protected boolean suitPente() {
		return false;
	}

	@Override
	protected boolean accepteSelle() {
		return false;
	}

	/** Meme bebe, il reste visible. */
	@Override
	public float taille() {
		return 0.55F + 0.45F * croissance();
	}

	@Override
	protected double porteePouvoir() {
		return 9;
	}

	@Override
	protected double porteeJet() {
		return 9;
	}

	// ------------------------------------------------------------ sur l'epaule
	public boolean surEpaule() {
		return this.dataManager.get(EPAULE);
	}

	/** Point de l'epaule droite, pour une orientation du corps donnee (degres). */
	public static Vector3d epaule(LivingEntity maitre, float yaw) {
		float a = yaw * ((float) Math.PI / 180F);
		return new Vector3d(-MathHelper.cos(a) * 0.37, maitre.isSneaking() ? 1.17 : 1.42, -MathHelper.sin(a) * 0.37);
	}

	/** Celui qui est sur l'epaule de ce joueur, ou null. */
	@Nullable
	public static Dragonnet surEpauleDe(PlayerEntity j) {
		List<Dragonnet> l = j.world.getEntitiesWithinAABB(Dragonnet.class, j.getBoundingBox().grow(4), d -> d.surEpaule() && d.isOwner(j));
		return l.isEmpty() ? null : l.get(0);
	}

	public void descendre() {
		if (!surEpaule())
			return;
		this.dataManager.set(EPAULE, false);
		this.noClip = false;
		this.setNoGravity(false);
		LivingEntity m = this.getOwner();
		if (m != null) {
			this.setPositionAndUpdate(m.getPosX(), m.getPosY() + 0.2, m.getPosZ());
			this.setMotion(m.getLookVec().x * 0.3, 0.25, m.getLookVec().z * 0.3);
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (!surEpaule())
			return;
		this.noClip = true;
		this.fallDistance = 0;
		LivingEntity m = this.getOwner();
		// pas encore la (le monde se charge) : il attend sans bouger
		if (m == null)
			return;
		if (!this.world.isRemote && (!m.isAlive() || m.isSpectator())) {
			descendre();
			return;
		}
		Vector3d p = m.getPositionVec().add(epaule(m, m.renderYawOffset));
		this.setPosition(p.x, p.y, p.z);
		this.setMotion(Vector3d.ZERO);
		this.rotationYaw = this.renderYawOffset = m.renderYawOffset;
		this.rotationYawHead = m.rotationYawHead;
		this.rotationPitch = m.rotationPitch * 0.5F;
		if (!this.world.isRemote && m instanceof PlayerEntity)
			veiller((PlayerEntity) m);
	}

	/** Cote client, sa place est calculee depuis celle de son maitre : on ignore celle que le serveur envoie. */
	@Override
	@OnlyIn(Dist.CLIENT)
	public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch, int pas, boolean teleporte) {
		if (!surEpaule() || this.getOwner() == null)
			super.setPositionAndRotationDirect(x, y, z, yaw, pitch, pas, teleporte);
	}

	@Override
	public void travel(Vector3d mouvement) {
		if (!surEpaule())
			super.travel(mouvement);
	}

	@Override
	@Nullable
	protected String animSpeciale() {
		return surEpaule() ? "perche" : null;
	}

	/** Ce qu'il fait depuis l'epaule de son maitre. */
	private void veiller(PlayerEntity m) {
		if (m.fallDistance > 4 && m.getMotion().y < -0.5 && !m.isElytraFlying() && !m.abilities.isFlying) {
			m.addPotionEffect(new EffectInstance(Effects.SLOW_FALLING, 40, 0, false, false));
			this.playSound(SoundEvents.ENTITY_ENDER_DRAGON_FLAP, 0.4F, 1.8F);
		}
		if (this.etincelle > 0)
			this.etincelle--;
		if (this.alerte > 0)
			this.alerte--;
		if (getCombat() != PASSIF && this.etincelle == 0 && this.ticksExisted % 5 == 0) {
			LivingEntity c = m.getRevengeTarget();
			if (!cibleValable(c))
				c = m.getLastAttackedEntity();
			if (cibleValable(c)) {
				this.etincelle = 30;
				action(0);
				ServerWorld sw = (ServerWorld) this.world;
				Vector3d a = this.getPositionVec().add(0, 0.35, 0), b = c.getPositionVec().add(0, c.getHeight() * 0.6, 0);
				double L = a.distanceTo(b);
				for (double t = 0.4; t < L; t += 0.35) {
					Vector3d p = a.add(b.subtract(a).scale(t / L));
					sw.spawnParticle(AMETHYSTE, p.x, p.y, p.z, 1, 0.04, 0.04, 0.04, 0.0);
				}
				sw.spawnParticle(ParticleTypes.WITCH, b.x, b.y, b.z, 6, 0.2, 0.2, 0.2, 0.0);
				c.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, m), 3);
				this.playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 0.35F, 1.9F);
			}
		}
		if (this.alerte == 0 && this.ticksExisted % 20 == 0)
			for (MonsterEntity e : this.world.getEntitiesWithinAABB(MonsterEntity.class, m.getBoundingBox().grow(14)))
				if (e.getAttackTarget() == m) {
					this.alerte = 300;
					this.playSound(SoundEvents.ENTITY_CAT_HISS, 0.8F, 1.6F);
					break;
				}
	}

	private boolean cibleValable(@Nullable LivingEntity c) {
		return c != null && c.isAlive() && !estAmi(c) && !(c instanceof PlayerEntity) && this.getDistance(c) < 12 && this.canEntityBeSeen(c);
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (isTamed() && isOwner(joueur) && main == Hand.MAIN_HAND && !joueur.isSneaking() && joueur.getHeldItem(main).isEmpty()) {
			if (!this.world.isRemote) {
				if (surEpauleDe(joueur) != null) {
					dire(joueur, "Un dragonnet est déjà sur ton épaule.");
				} else {
					setVole(false);
					this.getNavigator().clearPath();
					this.setAttackTarget(null);
					this.dataManager.set(EPAULE, true);
					this.playSound(SoundEvents.ENTITY_PARROT_FLY, 1.0F, 1.2F);
					dire(joueur, TextFormatting.LIGHT_PURPLE + "Il saute sur ton épaule. " + TextFormatting.WHITE + "(touche V pour qu'il redescende)");
				}
			}
			return ActionResultType.func_233537_a_(this.world.isRemote);
		}
		return super.func_230254_b_(joueur, main);
	}

	/** Le Baton du Dompteur (rappel, ordres) le fait d'abord descendre. */
	@Override
	public void ordre(PlayerEntity joueur, int action) {
		descendre();
		super.ordre(joueur, action);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		return (!surEpaule() || source.canHarmInCreative()) && super.attackEntityFrom(source, amount);
	}

	@Override
	public boolean canBeCollidedWith() {
		return !surEpaule() && super.canBeCollidedWith();
	}

	@Override
	public boolean canBePushed() {
		return !surEpaule() && super.canBePushed();
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		nbt.putBoolean("SurEpaule", surEpaule());
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.dataManager.set(EPAULE, nbt.getBoolean("SurEpaule"));
	}

	/** Son maitre change de dimension : il part avec lui. */
	@SubscribeEvent
	public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
		PlayerEntity j = e.getPlayer();
		if (j.world.isRemote || j.getServer() == null)
			return;
		RegistryKey<World> avant = e.getFrom();
		ServerWorld ancien = j.getServer().getWorld(avant);
		if (ancien == null || ancien == j.world)
			return;
		for (net.minecraft.entity.Entity x : ancien.getEntities(DragonsLegendaires.dragonnet, d -> d.isAlive() && ((Dragonnet) d).surEpaule() && ((Dragonnet) d).isOwner(j))) {
			Dragonnet n = DragonsLegendaires.dragonnet.create(j.world);
			if (n == null)
				continue;
			n.copyDataFromOld(x);
			x.remove();
			n.setLocationAndAngles(j.getPosX(), j.getPosY() + 1.4, j.getPosZ(), j.rotationYaw, 0);
			((ServerWorld) j.world).addFromAnotherDimension(n);
		}
	}

	// ------------------------------------------------------------ etincelles d'amethyste
	@Override
	protected boolean frappeSeul() {
		return false;
	}

	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(AMETHYSTE, p.x, p.y, p.z, 1, r * 0.4, r * 0.4, r * 0.4, 0.0);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		c.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 2);
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// des etincelles froides
	}

	@Override
	protected void particulesPluie(ServerWorld sw, Vector3d c) {
		sw.spawnParticle(AMETHYSTE, c.x, c.y - 2, c.z, 30, 1.5, 1.5, 1.5, 0.0);
	}

	@Override
	protected void touchePluie(LivingEntity e) {
		e.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 3);
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		if (this.rand.nextInt(6) == 0)
			sw.spawnParticle(AMETHYSTE, b.x, b.y, b.z, 1, 0.1, 0.1, 0.1, 0.0);
	}

	@Override
	protected int reposCapacite() {
		return 0;
	}

	@Override
	protected boolean lancerCapacite(PlayerEntity cavalier) {
		return false;
	}

	// ------------------------------------------------------------ sons
	@Override
	public SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_PARROT_AMBIENT;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_PARROT_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_PARROT_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.8F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 0.6F;
	}
}
