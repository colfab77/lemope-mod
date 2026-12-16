package net.mcreator.lemopemod.compagnon;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.Tags;

import net.minecraft.tags.BlockTags;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.BlockState;

/**
 * Les compagnons regardent leur maitre jouer : chaque bloc casse ou creature tuee par le maitre nourrit leur
 * {@link Memoire}. Ils gagnent aussi de l'experience avec ce qu'ils tuent eux-memes.
 */
@Mod.EventBusSubscriber
public class CompagnonEvenements {
	private static java.util.List<Compagnon> siens(PlayerEntity p) {
		if (p == null || p instanceof FakePlayer || p.world.isRemote)
			return java.util.Collections.emptyList();
		return p.world.getEntitiesWithinAABB(Compagnon.class, p.getBoundingBox().grow(48, 24, 48), c -> c.isAlive() && c.isTamed() && c.isOwner(p));
	}

	private static void observer(PlayerEntity p, int habitude, float n) {
		if (p == null || p instanceof FakePlayer || p.world.isRemote)
			return;
		for (Compagnon c : p.world.getEntitiesWithinAABB(Compagnon.class, p.getBoundingBox().grow(48, 24, 48),
				c -> c.isAlive() && c.isTamed() && c.isOwner(p)))
			c.observer(habitude, n);
	}

	@SubscribeEvent
	public static void blocCasse(BlockEvent.BreakEvent e) {
		BlockState s = e.getState();
		int h = -1;
		if (BlockTags.LOGS.contains(s.getBlock()))
			h = Memoire.BOIS;
		else if (Tags.Blocks.ORES.contains(s.getBlock()))
			h = Memoire.MINE;
		else if (s.getBlock() instanceof CropsBlock)
			h = Memoire.CHAMPS;
		if (h >= 0) {
			observer(e.getPlayer(), h, 1F);
			for (Compagnon c : siens(e.getPlayer()))
				c.maitreTravaille(h);
		}
	}

	/** Le maitre construit : ses compagnons (attitude equilibree) lui apportent ce bloc s'ils en ont. */
	@SubscribeEvent
	public static void blocPose(BlockEvent.EntityPlaceEvent e) {
		if (!(e.getEntity() instanceof PlayerEntity))
			return;
		net.minecraft.item.Item i = e.getPlacedBlock().getBlock().asItem();
		if (i == net.minecraft.item.Items.AIR)
			return;
		for (Compagnon c : siens((PlayerEntity) e.getEntity()))
			c.maitrePose(i);
	}

	@SubscribeEvent
	public static void mort(LivingDeathEvent e) {
		LivingEntity v = e.getEntityLiving();
		if (v.world.isRemote)
			return;
		Entity t = e.getSource().getTrueSource();
		if (t instanceof PlayerEntity) {
			PlayerEntity p = (PlayerEntity) t;
			if (v instanceof AnimalEntity)
				observer(p, Memoire.CHASSE, 1F);
			else if (v instanceof IMob) {
				observer(p, Memoire.COMBAT, 1F);
				if (e.getSource().isProjectile())
					observer(p, Memoire.ARC, 1.5F);
			}
		} else if (t instanceof Compagnon && !(v instanceof PlayerEntity)) {
			((Compagnon) t).gagnerXp(Math.max(1, (int) (v.getMaxHealth() / 5)));
		}
		if (v instanceof PlayerEntity)
			observer((PlayerEntity) v, Memoire.DANGER, 5F);
	}
}
