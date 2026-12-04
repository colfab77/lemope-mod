package net.mcreator.lemopemod.legendes;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.particles.RedstoneParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

/**
 * Le Dragon de Sable : seigneur dore des deserts, long corps serpentin tachete de noir, quatre ailes frangees,
 * cornes de belier rouge sang. Il a les pouvoirs du Dragon des Dunes (sable qui aveugle, onde, tornade),
 * mais son souffle est un rayon d'or brulant comme le soleil du desert. Ses quatre ailes geantes en X lui
 * permettent de planer sur l'air chaud du desert. Il adore l'or.
 */
public class DragonDore extends DragonSable {
	private static final RedstoneParticleData OR = new RedstoneParticleData(1.0F, 0.78F, 0.2F, 1.3F);

	public DragonDore(EntityType<? extends DragonDore> type, World world) {
		super(type, world);
	}

	@Override
	public String nomFamilier() {
		return "Dragon de Sable";
	}

	@Override
	protected int nourriture(ItemStack s) {
		if (s.getItem() == Items.GOLD_BLOCK || s.getItem() == Items.GOLDEN_APPLE || s.getItem() == Items.ENCHANTED_GOLDEN_APPLE)
			return 4;
		if (s.getItem() == Items.GOLD_INGOT || s.getItem() == Items.GOLDEN_CARROT || s.getItem() == Items.GLISTERING_MELON_SLICE)
			return 2;
		if (s.getItem() == Items.GOLD_NUGGET || s.getItem() == Items.RABBIT || s.getItem() == Items.COOKED_RABBIT)
			return 1;
		return 0;
	}

	/** Ses ailes geantes depassent largement de sa boite : on l'affiche meme quand seul le bout des ailes est a l'ecran. */
	@Override
	@OnlyIn(Dist.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return this.getBoundingBox().grow(16, 4, 16);
	}

	/**
	 * Il ne se pose jamais : ses ailes geantes le portent sur l'air chaud du desert. Sauf quand son maitre lui dit
	 * de rester ici (couche, baguette ou Baton du Dompteur) : il descend se poser au sol pour qu'on puisse monter dessus.
	 */
	@Override
	protected boolean volPermanent() {
		return !(isTamed() && getMode() == RESTER && !this.isBeingRidden());
	}

	@Override
	protected double vitesseVol() {
		return 1.55;
	}

	@Override
	protected void particulesJet(ServerWorld sw, Vector3d p, double r, double t) {
		// rayon d'or : un trait de lumiere serre, entoure de sable
		sw.spawnParticle(OR, p.x, p.y, p.z, 4, r * 0.4, r * 0.4, r * 0.4, 0.0);
		sw.spawnParticle(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, r * 0.2, r * 0.2, r * 0.2, 0.0);
		if (((int) (t * 10)) % 3 == 0)
			super.particulesJet(sw, p, r, t);
	}

	@Override
	protected void toucheJet(LivingEntity c) {
		super.toucheJet(c);
		c.setFire(3);
	}

	@Override
	protected void haleine(ServerWorld sw, Vector3d b) {
		sw.spawnParticle(OR, b.x, b.y, b.z, 1, 0.2, 0.1, 0.2, 0.0);
	}
}
