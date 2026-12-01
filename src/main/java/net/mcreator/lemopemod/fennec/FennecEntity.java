package net.mcreator.lemopemod.fennec;

import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.rat.RatTribuEntity;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Base du clan des fennecs : nomades ruses du desert, entre les terres squelettes et les terres de feu.
 * <ul>
 * <li>Neutres : ils ne cherchent pas la bagarre... sauf si tu portes des richesses pres d'eux (embuscade).</li>
 * <li>Solidaires : frapper un fennec retourne tout le clan autour contre toi (pas les rats).</li>
 * <li>Voleurs : certains arrachent un objet de valeur et s'enfuient ; tue-les pour le recuperer.</li>
 * <li>Longue vue : ils reperent de loin (portee de suivi plus grande que les rats).</li>
 * </ul>
 * Reutilise toute la mecanique de la tribu des rats (variantes 4 pelages x 3 tissus, animations, familiers).
 */
public abstract class FennecEntity extends RatTribuEntity {
	/** Objet vole a un joueur (rendu a la mort). */
	private ItemStack butin = ItemStack.EMPTY;
	private int fuite;
	private int prochaineEmbuscade;

	protected FennecEntity(EntityType<? extends MonsterEntity> type, World world) {
		super(type, world);
		this.experienceValue = 7;
	}

	/** Neutre : n'attaque pas de lui-meme (sauf embuscade, ou si on frappe le clan). */
	@Override
	protected boolean agressif() {
		return false;
	}

	/** Ce metier tend-il des embuscades aux voyageurs charges de richesses ? */
	protected boolean embusqueur() {
		return false;
	}

	/** Ce metier vole-t-il ? */
	protected boolean voleur() {
		return false;
	}

	/** Meme camp : deux fennecs sauvages (les rats ne sont pas de la famille). */
	@Override
	public boolean memeCamp(@Nullable Entity e) {
		if (e instanceof RatTribuEntity && !(e instanceof FennecEntity) && sauvage())
			return false;
		return super.memeCamp(e);
	}

	@Override
	protected void appelerLaTribu(LivingEntity agresseur) {
		if (agresseur instanceof PlayerEntity && (((PlayerEntity) agresseur).isCreative() || agresseur.isSpectator()))
			return;
		for (FennecEntity f : this.world.getEntitiesWithinAABB(FennecEntity.class, this.getBoundingBox().grow(24, 8, 24)))
			if (f != this && f.sauvage() && f.getAttackTarget() == null)
				f.setAttackTarget(agresseur);
	}

	// ------------------------------------------------------------------ richesses et embuscades
	public static boolean precieux(ItemStack s) {
		Item i = s.getItem();
		return i == Items.DIAMOND || i == Items.EMERALD || i == Items.GOLD_INGOT || i == Items.NETHERITE_INGOT || i == Items.GOLD_BLOCK
				|| i == Items.DIAMOND_BLOCK || i == Items.EMERALD_BLOCK || i == Items.ENCHANTED_GOLDEN_APPLE || i == Items.GOLDEN_APPLE
				|| i == FennecsClan.cagePleine;
	}

	public static boolean porteRichesses(PlayerEntity p) {
		int n = 0;
		for (ItemStack s : p.inventory.mainInventory)
			if (!s.isEmpty() && precieux(s))
				n += s.getCount();
		return n >= 8;
	}

	@Override
	public void livingTick() {
		super.livingTick();
		if (this.world.isRemote)
			return;
		if (this.fuite > 0) {
			this.fuite--;
			this.setAttackTarget(null);
			if (this.getNavigator().noPath() && this.ticksExisted % 10 == 0) {
				PlayerEntity p = this.world.getClosestPlayer(this, 24);
				Vector3d loin = p == null ? null : RandomPositionGenerator.findRandomTargetBlockAwayFrom(this, 20, 7, p.getPositionVec());
				if (loin != null)
					this.getNavigator().tryMoveToXYZ(loin.x, loin.y, loin.z, 1.5);
			}
			if (this.ticksExisted % 6 == 0)
				((ServerWorld) this.world).spawnParticle(ParticleTypes.POOF, this.getPosX(), this.getPosY() + 0.2, this.getPosZ(), 1, 0.2, 0.05, 0.2, 0);
		}
		// embuscade : un voyageur charge de richesses passe trop pres
		if (sauvage() && embusqueur() && this.getAttackTarget() == null && this.fuite == 0 && this.ticksExisted % 40 == 0
				&& this.ticksExisted > this.prochaineEmbuscade) {
			PlayerEntity p = this.world.getClosestPlayer(this, 18);
			if (p != null && !p.isCreative() && !p.isSpectator() && porteRichesses(p) && this.canEntityBeSeen(p) && this.rand.nextInt(3) == 0) {
				this.prochaineEmbuscade = this.ticksExisted + 1200;
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Des oreilles pointues dépassent des dunes… " + TextFormatting.RED
						+ "Embuscade des fennecs !"), true);
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FOX_AGGRO, net.minecraft.util.SoundCategory.HOSTILE, 1.4F, 0.8F);
				this.setAttackTarget(p);
				appelerLaTribu(p);
			}
		}
	}

	/** Le voleur arrache une poignee d'objets de valeur a sa victime et file. */
	protected boolean voler(PlayerEntity p) {
		if (!this.butin.isEmpty() || p.isCreative())
			return false;
		List<ItemStack> inv = p.inventory.mainInventory;
		for (int k = 0; k < inv.size(); k++) {
			int i = (k + this.rand.nextInt(inv.size())) % inv.size();
			ItemStack s = inv.get(i);
			if (!s.isEmpty() && precieux(s)) {
				this.butin = s.split(Math.min(s.getCount(), 1 + this.rand.nextInt(4)));
				this.fuite = 240;
				p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Un fennec t'a volé " + this.butin.getCount() + " × "
						+ this.butin.getDisplayName().getString() + " ! " + TextFormatting.GRAY + "Rattrape-le…"), true);
				this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_FOX_EAT, net.minecraft.util.SoundCategory.HOSTILE, 1.2F, 1.4F);
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean attackEntityAsMob(Entity cible) {
		boolean ok = super.attackEntityAsMob(cible);
		if (ok && voleur() && sauvage() && cible instanceof PlayerEntity && this.rand.nextFloat() < 0.35F)
			voler((PlayerEntity) cible);
		return ok;
	}

	@Override
	protected void dropSpecialItems(DamageSource source, int looting, boolean recentlyHit) {
		super.dropSpecialItems(source, looting, recentlyHit);
		if (!this.butin.isEmpty()) {
			this.entityDropItem(this.butin);
			this.butin = ItemStack.EMPTY;
		}
	}

	@Override
	public boolean canDespawn(double distance) {
		return this.butin.isEmpty() && super.canDespawn(distance);
	}

	@Override
	public void writeAdditional(CompoundNBT nbt) {
		super.writeAdditional(nbt);
		if (!this.butin.isEmpty())
			nbt.put("Butin", this.butin.write(new CompoundNBT()));
	}

	@Override
	public void readAdditional(CompoundNBT nbt) {
		super.readAdditional(nbt);
		if (nbt.contains("Butin"))
			this.butin = ItemStack.read(nbt.getCompound("Butin"));
	}

	// ------------------------------------------------------------------ sons de renard
	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ENTITY_FOX_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource ds) {
		return SoundEvents.ENTITY_FOX_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ENTITY_FOX_DEATH;
	}

	@Override
	protected float getSoundPitch() {
		return 1.05F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.15F;
	}
}
