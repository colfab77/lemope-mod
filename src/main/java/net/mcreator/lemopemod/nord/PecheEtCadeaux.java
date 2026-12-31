package net.mcreator.lemopemod.nord;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.tags.FluidTags;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.ItemParticleData;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootParameterSets;
import net.minecraft.loot.LootContext;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.fish.TropicalFishEntity;
import net.minecraft.entity.passive.fish.SalmonEntity;
import net.minecraft.entity.passive.fish.CodEntity;
import net.minecraft.entity.passive.fish.AbstractFishEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.CreatureEntity;

import javax.annotation.Nullable;

import java.util.UUID;
import java.util.List;
import java.util.EnumSet;

/**
 * La vie du pingouin : quand il a faim, il plonge, poursuit un poisson et le mange. Si un joueur l'a nourri, il devient son ami :
 * de temps en temps, il part chercher un poisson, un caillou ou un tresor de la mer (loot_tables/gameplay/cadeau_pinguin.json),
 * le porte dans son bec et le depose a ses pieds.
 */
public class PecheEtCadeaux extends Goal {
	/** Etat envoye aux clients : il mange (animation « mange »). */
	public static final byte MANGE = 61;
	private static final ResourceLocation CADEAUX = new ResourceLocation("lemopemodv2", "gameplay/cadeau_pinguin");
	private static final int PATIENCE = 500;
	private final CreatureEntity m;
	/** On lui a rendu un beau galet : il suit son ami (sauf s'il doit attendre) et fait deux fois plus de cadeaux. */
	private boolean fidele, attend;
	@Nullable
	private UUID ami;
	/** Ticks avant la prochaine faim, et avant le prochain cadeau. */
	private int faim, cadeau = 3600;
	@Nullable
	private AbstractFishEntity proie;
	@Nullable
	private Vector3d but;
	private boolean dansLEau;
	private int temps;

	public PecheEtCadeaux(CreatureEntity m) {
		this.m = m;
		this.faim = 200 + m.getRNG().nextInt(1000);
		this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
	}

	// ------------------------------------------------------------------ amitie
	/** Un joueur vient de lui donner un poisson. */
	public void nourri(PlayerEntity p) {
		if (this.fidele && !p.getUniqueID().equals(this.ami))
			return;
		boolean nouveau = !p.getUniqueID().equals(this.ami);
		this.ami = p.getUniqueID();
		this.cadeau = Math.min(this.cadeau, 300 + this.m.getRNG().nextInt(500));
		this.faim = 2400;
		this.m.enablePersistence();
		((ServerWorld) this.m.world).spawnParticle(ParticleTypes.HEART, this.m.getPosX(), this.m.getPosY() + 2.2, this.m.getPosZ(), 4, 0.4, 0.3, 0.4, 0);
		if (nouveau)
			p.sendStatusMessage(new StringTextComponent(TextFormatting.AQUA + "Le pingouin t'a adopté : reste près de lui, il te rapportera des cadeaux !"), true);
	}

	/** Clic droit, cote serveur : un beau galet en fait un ami fidele ; ensuite, main vide, il attend ou il suit. */
	public boolean clic(PlayerEntity p, Hand main) {
		ItemStack s = p.getHeldItem(main);
		if (s.getItem() == ObjetsPingouin.galet) {
			if (this.fidele && !p.getUniqueID().equals(this.ami)) {
				dire(p, "Ce pingouin a déjà un ami.");
				return true;
			}
			if (!p.abilities.isCreativeMode)
				s.shrink(1);
			nourri(p);
			this.m.playSound(SoundEvents.ENTITY_DOLPHIN_PLAY, 1F, 1.4F);
			dire(p, this.fidele ? "Il range ce galet avec les autres. Un cadeau se prépare…" : "Il garde ton galet : vous êtes amis ! Il te suit. Main vide : il t'attend.");
			this.fidele = true;
			this.attend = false;
			return true;
		}
		if (!this.fidele || !s.isEmpty() || !p.getUniqueID().equals(this.ami))
			return false;
		this.attend = !this.attend;
		this.m.getNavigator().clearPath();
		dire(p, this.attend ? "Il t'attend ici." : "Il te suit.");
		return true;
	}

	private static void dire(PlayerEntity p, String t) {
		p.sendStatusMessage(new StringTextComponent(TextFormatting.AQUA + t), true);
	}

	/** Un ami fidele suit, sur la glace comme dans l'eau. */
	public class Suivre extends Goal {
		public Suivre() {
			this.setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
		}

		private boolean loin(double d) {
			PlayerEntity p = fidele && !attend ? amiProche() : null;
			return p != null && p.getDistanceSq(m) > d * d;
		}

		@Override
		public boolean shouldExecute() {
			return loin(7);
		}

		@Override
		public boolean shouldContinueExecuting() {
			return loin(3.5);
		}

		@Override
		public void resetTask() {
			m.getNavigator().clearPath();
		}

		@Override
		public void tick() {
			PlayerEntity p = amiProche();
			if (p == null)
				return;
			temps++;
			if (p.getDistanceSq(m) > 24 * 24 && p.isOnGround())
				m.setLocationAndAngles(p.getPosX(), p.getPosY(), p.getPosZ(), m.rotationYaw, m.rotationPitch);
			else
				aller(p.getPositionVec(), 1.5);
		}
	}

	public void ecrire(CompoundNBT nbt) {
		nbt.putBoolean("Fidele", this.fidele);
		nbt.putBoolean("Attend", this.attend);
		if (this.ami != null)
			nbt.putUniqueId("Ami", this.ami);
		nbt.putInt("Cadeau", this.cadeau);
		nbt.putInt("Faim", this.faim);
	}

	public void lire(CompoundNBT nbt) {
		this.fidele = nbt.getBoolean("Fidele");
		this.attend = nbt.getBoolean("Attend");
		if (nbt.hasUniqueId("Ami"))
			this.ami = nbt.getUniqueId("Ami");
		if (nbt.contains("Cadeau"))
			this.cadeau = nbt.getInt("Cadeau");
		if (nbt.contains("Faim"))
			this.faim = nbt.getInt("Faim");
	}

	@Nullable
	private PlayerEntity amiProche() {
		PlayerEntity p = this.ami == null ? null : this.m.world.getPlayerByUuid(this.ami);
		return p != null && p.isAlive() && !p.isSpectator() && p.getDistanceSq(this.m) < 40 * 40 ? p : null;
	}

	private ItemStack bec() {
		return this.m.getHeldItemMainhand();
	}

	/** A appeler a chaque tick (serveur). */
	public void compter() {
		if (this.faim > 0)
			this.faim--;
		if (this.cadeau > 0 && amiProche() != null)
			this.cadeau--;
	}

	// ------------------------------------------------------------------ choix
	@Override
	public boolean shouldExecute() {
		if ((this.m.ticksExisted + this.m.getEntityId()) % 20 != 0)
			return false;
		PlayerEntity p = amiProche();
		if (!bec().isEmpty())
			return p != null;
		boolean offrir = this.cadeau <= 0 && p != null;
		if (this.faim > 0 && !offrir)
			return false;
		this.proie = poisson();
		this.dansLEau = this.proie != null;
		this.but = this.proie != null ? this.proie.getPositionVec() : null;
		if (this.but == null && (!offrir || this.m.getRNG().nextInt(3) > 0)) {
			this.but = eau();
			this.dansLEau = this.but != null;
		}
		if (this.but == null && offrir)
			this.but = RandomPositionGenerator.findRandomTarget(this.m, 9, 4);
		if (this.but == null)
			this.faim = Math.max(this.faim, 200);
		return this.but != null;
	}

	@Nullable
	private AbstractFishEntity poisson() {
		List<AbstractFishEntity> l = this.m.world.getEntitiesWithinAABB(AbstractFishEntity.class, this.m.getBoundingBox().grow(16, 8, 16),
				f -> f.isAlive() && f.isInWater() && !f.isNoDespawnRequired() && !f.hasCustomName()
						&& (f instanceof CodEntity || f instanceof SalmonEntity || f instanceof TropicalFishEntity));
		AbstractFishEntity mieux = null;
		for (AbstractFishEntity f : l)
			if (mieux == null || f.getDistanceSq(this.m) < mieux.getDistanceSq(this.m))
				mieux = f;
		return mieux;
	}

	/** Un endroit ou plonger, a une dizaine de blocs. */
	@Nullable
	private Vector3d eau() {
		BlockPos o = this.m.getPosition();
		for (int i = 0; i < 40; i++) {
			BlockPos b = o.add(this.m.getRNG().nextInt(25) - 12, this.m.getRNG().nextInt(7) - 5, this.m.getRNG().nextInt(25) - 12);
			if (this.m.world.isBlockLoaded(b) && this.m.world.getFluidState(b).isTagged(FluidTags.WATER)
					&& this.m.world.getFluidState(b.up()).isTagged(FluidTags.WATER))
				return Vector3d.copyCentered(b);
		}
		return null;
	}

	@Override
	public void startExecuting() {
		this.temps = 0;
	}

	@Override
	public boolean shouldContinueExecuting() {
		if (this.temps > PATIENCE)
			return false;
		return !bec().isEmpty() ? amiProche() != null : this.but != null && (this.proie == null || this.proie.isAlive());
	}

	@Override
	public void resetTask() {
		this.m.getNavigator().clearPath();
		if (this.but != null || !bec().isEmpty())
			this.faim = Math.max(this.faim, 300); // rate : il reessaiera un peu plus tard
		if (this.temps > PATIENCE && !bec().isEmpty())
			manger(bec().copy()); // son ami est hors d'atteinte
		this.proie = null;
		this.but = null;
	}

	// ------------------------------------------------------------------ action
	@Override
	public void tick() {
		this.temps++;
		if (!bec().isEmpty()) {
			rapporter();
			return;
		}
		if (this.proie != null)
			this.but = this.proie.getPositionVec().add(0, this.proie.getHeight() / 2, 0);
		if (this.but == null)
			return;
		aller(this.but, this.proie != null ? 1.6 : 1.2);
		Vector3d d = this.but.subtract(this.m.getPositionVec());
		if (d.x * d.x + d.z * d.z < 1.5 * 1.5 && d.y > -1.5 && d.y < 2.5)
			attraper();
	}

	private void aller(Vector3d v, double allure) {
		this.m.getLookController().setLookPosition(v.x, v.y, v.z, 20F, 40F);
		double dx = v.x - this.m.getPosX(), dy = v.y - this.m.getPosY(), dz = v.z - this.m.getPosZ();
		if (!this.m.isInWater()) {
			// la berge : le chemin s'arrete au bord, il finit en se jetant a l'eau
			if (dx * dx + dz * dz < 5 * 5)
				this.m.getMoveHelper().setMoveTo(v.x, v.y, v.z, allure);
			else if (this.temps % 10 == 1)
				this.m.getNavigator().tryMoveToXYZ(v.x, v.y, v.z, allure);
			return;
		}
		this.m.getNavigator().clearPath();
		double l = Math.max(0.1, MathHelper.sqrt(dx * dx + dy * dy + dz * dz)), pousse = 0.035 * allure;
		Vector3d e = this.m.getMotion().add(dx / l * pousse, dy / l * pousse + 0.005, dz / l * pousse);
		if (this.m.collidedHorizontally)
			e = new Vector3d(e.x, dy > -0.5 ? 0.32 : -0.15, e.z); // il saute hors de l'eau, ou passe sous l'obstacle
		this.m.setMotion(e);
		float cap = (float) (MathHelper.atan2(dz, dx) * (180D / Math.PI)) - 90F;
		this.m.rotationYaw += MathHelper.clamp(MathHelper.wrapDegrees(cap - this.m.rotationYaw), -14F, 14F);
		this.m.renderYawOffset = this.m.rotationYaw;
	}

	/** Il a rejoint sa proie, le fond de l'eau ou l'endroit ou il a vu briller quelque chose. */
	private void attraper() {
		PlayerEntity p = amiProche();
		boolean offrir = p != null && this.cadeau <= 0;
		ItemStack prise;
		if (this.proie != null) {
			prise = new ItemStack(this.proie instanceof SalmonEntity ? Items.SALMON : this.proie instanceof CodEntity ? Items.COD : Items.TROPICAL_FISH);
			this.m.playSound(SoundEvents.ENTITY_COD_FLOP, 1F, 1F);
			this.proie.remove();
		} else if (offrir)
			prise = butin();
		else
			prise = new ItemStack(this.m.getRNG().nextBoolean() ? Items.COD : Items.SALMON);
		this.proie = null;
		this.but = null;
		if (this.dansLEau)
			((ServerWorld) this.m.world).spawnParticle(ParticleTypes.BUBBLE, this.m.getPosX(), this.m.getPosY() + 0.6, this.m.getPosZ(), 20, 0.4, 0.4, 0.4, 0.05);
		if (offrir && !prise.isEmpty()) {
			this.m.setHeldItem(Hand.MAIN_HAND, prise);
			this.temps = 0;
		} else
			manger(prise);
	}

	private ItemStack butin() {
		ServerWorld w = (ServerWorld) this.m.world;
		LootTable t = w.getServer().getLootTableManager().getLootTableFromLocation(CADEAUX);
		List<ItemStack> l = t.generate(new LootContext.Builder(w).withRandom(this.m.getRNG()).build(LootParameterSets.EMPTY));
		return l.isEmpty() ? ItemStack.EMPTY : l.get(0);
	}

	private void manger(ItemStack s) {
		this.m.setHeldItem(Hand.MAIN_HAND, ItemStack.EMPTY);
		this.faim = 2400 + this.m.getRNG().nextInt(2400);
		if (!s.isFood())
			return;
		this.m.world.setEntityState(this.m, MANGE);
		this.m.heal(4);
		this.m.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1F, 1.2F);
		double r = Math.toRadians(this.m.renderYawOffset);
		((ServerWorld) this.m.world).spawnParticle(new ItemParticleData(ParticleTypes.ITEM, s), this.m.getPosX() - Math.sin(r) * 0.6,
				this.m.getPosY() + (this.m.isInWater() ? 0.6 : 1.5), this.m.getPosZ() + Math.cos(r) * 0.6, 12, 0.1, 0.1, 0.1, 0.05);
	}

	private void rapporter() {
		PlayerEntity p = amiProche();
		if (p == null)
			return;
		aller(p.getPositionVec(), 1.4);
		if (p.getDistanceSq(this.m) > 2.8 * 2.8)
			return;
		ItemEntity o = new ItemEntity(this.m.world, this.m.getPosX(), this.m.getPosY() + 1.2, this.m.getPosZ(), bec().copy());
		o.setMotion(p.getPositionVec().subtract(this.m.getPositionVec()).scale(0.12).add(0, 0.15, 0));
		o.setPickupDelay(15);
		this.m.world.addEntity(o);
		this.m.setHeldItem(Hand.MAIN_HAND, ItemStack.EMPTY);
		this.m.playSound(SoundEvents.ENTITY_DOLPHIN_PLAY, 1F, 1.4F);
		((ServerWorld) this.m.world).spawnParticle(ParticleTypes.HEART, this.m.getPosX(), this.m.getPosY() + 2.2, this.m.getPosZ(), 3, 0.3, 0.2, 0.3, 0);
		this.cadeau = (3600 + this.m.getRNG().nextInt(3600)) / (this.fidele ? 2 : 1);
	}
}
