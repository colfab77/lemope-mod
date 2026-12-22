package net.mcreator.lemopemod.legendes;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.inventory.Inventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import javax.annotation.Nullable;

/**
 * Le Petit Dragon Lent : trapu, placide, increvable. Ses ailes sont bien trop petites pour voler, mais il porte tout : avec sa selle
 * vient un bat de voyage de 27 cases (touche V en selle, ou accroupi + main vide). Il souffle une vapeur brulante.
 */
public class DragonLent extends DragonPattes {
	private final Inventory sacoches = new Inventory(27);

	public DragonLent(EntityType<? extends DragonLent> type, World world) {
		super(type, world);
		this.stepHeight = 2.1F;
	}

	@Override
	public String nomFamilier() {
		return "Petit Dragon Lent";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.HAY_BLOCK || s.getItem() == Items.PUMPKIN_PIE)
			return 4;
		if (s.getItem() == Items.APPLE || s.getItem() == Items.BREAD || s.getItem() == Items.BAKED_POTATO)
			return 2;
		if (s.getItem() == Items.WHEAT || s.getItem() == Items.CARROT || s.getItem() == Items.POTATO || s.getItem() == Items.BEETROOT || s.getItem() == Items.SUGAR_CANE)
			return 1;
		return 0;
	}

	@Override
	protected int confianceVoulue() {
		return 8;
	}

	@Override
	protected double hauteurSelle() {
		return 1.95;
	}

	@Override
	protected double avantSelle() {
		return 0.0;
	}

	@Override
	protected Vector3d bouche(boolean enVol) {
		return new Vector3d(3.7, 1.7, 0);
	}

	@Override
	public boolean isImmuneToFire() {
		return false;
	}

	/** En l'air, il bat de ses ailes minuscules de toutes ses forces. Cela ne sert a rien. */
	@Override
	@Nullable
	protected String animSpeciale() {
		return !this.onGround && !this.isInWater() && Math.abs(this.getMotion().y) > 0.1 ? "volette" : null;
	}

	/** Court sur pattes : sur une marche, il ne se couche qu'a moitie dans la pente. */
	@Override
	protected float penteCible() {
		return super.penteCible() * 0.45F;
	}

	@Override
	protected double vitesseSol() {
		return 1.15;
	}

	@Override
	protected double saut() {
		return 0.7;
	}

	@Override
	protected double porteePouvoir() {
		return 11;
	}

	@Override
	protected double porteeJet() {
		return 13;
	}

	// ------------------------------------------------------------ sacoches
	private void ouvrir(PlayerEntity joueur) {
		this.playSound(SoundEvents.ENTITY_HORSE_ARMOR, 0.6F, 0.8F);
		joueur.openContainer(new SimpleNamedContainerProvider((id, inv, j) -> ChestContainer.createGeneric9X3(id, inv, this.sacoches),
				new StringTextComponent("Bât de voyage")));
	}

	private void viderSacoches() {
		for (int i = 0; i < this.sacoches.getSizeInventory(); i++) {
			ItemStack s = this.sacoches.removeStackFromSlot(i);
			if (!s.isEmpty())
				this.entityDropItem(s);
		}
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (isTamed() && isOwner(joueur) && joueur.isSneaking() && estSelle()) {
			ItemStack s = joueur.getHeldItem(main);
			if (s.isEmpty() && main == Hand.MAIN_HAND) {
				if (!this.world.isRemote)
					ouvrir(joueur);
				return ActionResultType.func_233537_a_(this.world.isRemote);
			}
			// on lui retire sa selle : le contenu du bat tombe avec
			if (s.getItem() == Items.SHEARS && !this.world.isRemote)
				viderSacoches();
		}
		return super.func_230254_b_(joueur, main);
	}

	@Override
	protected int reposCapacite() {
		return 0;
	}

	@Override
	protected boolean lancerCapacite(PlayerEntity cavalier) {
		ouvrir(cavalier);
		return true;
	}

	@Override
	protected void dropInventory() {
		super.dropInventory();
		viderSacoches();
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		ListNBT l = new ListNBT();
		for (int i = 0; i < this.sacoches.getSizeInventory(); i++) {
			ItemStack s = this.sacoches.getStackInSlot(i);
			if (s.isEmpty())
				continue;
			CompoundNBT c = new CompoundNBT();
			c.putByte("Slot", (byte) i);
			s.write(c);
			l.add(c);
		}
		nbt.put("Sacoches", l);
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		this.sacoches.clear();
		ListNBT l = nbt.getList("Sacoches", 10);
		for (int i = 0; i < l.size(); i++) {
			CompoundNBT c = l.getCompound(i);
			int k = c.getByte("Slot") & 255;
			if (k < this.sacoches.getSizeInventory())
				this.sacoches.setInventorySlotContents(k, ItemStack.read(c));
		}
	}

	// ------------------------------------------------------------ vapeur brulante
	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		sw.spawnParticle(ParticleTypes.CLOUD, p.x, p.y, p.z, 2, r, r, r, 0.02);
		if (((int) (t * 10)) % 27 == 0)
			sw.spawnParticle(ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 1, r, r, r, 0.01);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		if (c.attackEntityFrom(DamageSource.causeMobDamage(this).setFireDamage(), 4))
			c.applyKnockback(0.4F, this.getPosX() - c.getPosX(), this.getPosZ() - c.getPosZ());
	}

	@Override
	protected void effetBlocsJet(Vector3d b, Vector3d dir, double portee) {
		// de la vapeur : rien ne prend feu
	}

	// ------------------------------------------------------------ la masse de la queue
	@Override
	protected boolean frappeTournante() {
		return true;
	}

	@Override
	protected SoundEvent sonFrappe() {
		return SoundEvents.ENTITY_IRON_GOLEM_ATTACK;
	}

	@Override
	protected double porteeFrappe() {
		return 5;
	}

	@Override
	protected void particulesFrappe(ServerWorld sw, Vector3d centre) {
		sw.spawnParticle(ParticleTypes.CLOUD, this.getPosX(), this.getPosY() + 0.3, this.getPosZ(), 40, 2.5, 0.2, 2.5, 0.08);
	}

	@Override
	protected boolean toucheFrappe(LivingEntity c) {
		return c.attackEntityFrom(DamageSource.causeMobDamage(this), 9);
	}

	// ------------------------------------------------------------ sons
	@Override
	public SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_RAVAGER_AMBIENT;
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_RAVAGER_HURT;
	}

	@Override
	public SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_RAVAGER_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 0.7F + (this.rand.nextFloat() - 0.5F) * 0.1F;
	}

	@Override
	protected float getSoundVolume() {
		return 0.9F;
	}
}
