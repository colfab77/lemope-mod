package net.mcreator.lemopemod.pratique;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResult;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.UseAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.AbstractFireBlock;

import net.mcreator.lemopemod.item.CoopperingotItem;

import javax.annotation.Nullable;

import java.util.List;

/**
 * La corde de remontee : garder le clic droit 3 secondes ramene la ou l'on est entre sous terre (le dernier endroit a l'air libre).
 * Un coup recu coupe la remontee : elle ne sert pas a fuir un combat.
 */
public class CordeRemontee extends Item {
	public static final int USAGES = 24;
	private static final int DUREE = 60, REPOS = 200;
	/** Au-dela de cette distance, l'entree est trop loin : on remonte tout droit. */
	private static final int PORTEE = 256;
	private static final String ENTREE = "lemope_surface", MONDE = "lemope_surface_monde";

	public CordeRemontee(Properties p) {
		super(p);
	}

	private static int sol(World w, int x, int z) {
		return w.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
	}

	private static boolean dehors(PlayerEntity p) {
		BlockPos b = p.getPosition();
		return b.getY() >= sol(p.world, b.getX(), b.getZ());
	}

	private static CompoundNBT memoire(PlayerEntity p) {
		CompoundNBT d = p.getPersistentData();
		if (!d.contains(PlayerEntity.PERSISTED_NBT_TAG))
			d.put(PlayerEntity.PERSISTED_NBT_TAG, new CompoundNBT());
		return d.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
	}

	private static String monde(World w) {
		return w.getDimensionKey().getLocation().toString();
	}

	private static boolean passe(World w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		return s.getCollisionShape(w, p).isEmpty() && s.getFluidState().isEmpty() && !(s.getBlock() instanceof AbstractFireBlock);
	}

	/** Un sol solide, et de la place pour un joueur debout. */
	private static boolean sur(World w, BlockPos p) {
		BlockPos bas = p.down();
		BlockState s = w.getBlockState(bas);
		return p.getY() > 1 && s.isSolidSide(w, bas, Direction.UP) && s.getBlock() != Blocks.MAGMA_BLOCK && passe(w, p) && passe(w, p.up());
	}

	/** Ou remonter, ou null si on ne trouve rien de sur. */
	private static BlockPos sortie(ServerPlayerEntity p) {
		World w = p.world;
		int[] m = memoire(p).getIntArray(ENTREE);
		if (m.length == 3 && monde(w).equals(memoire(p).getString(MONDE))) {
			double dx = m[0] - p.getPosX(), dz = m[2] - p.getPosZ();
			BlockPos e = new BlockPos(m[0], m[1], m[2]);
			if (dx * dx + dz * dz <= PORTEE * PORTEE && sur(w, e) && e.getY() >= sol(w, e.getX(), e.getZ()))
				return e;
		}
		BlockPos c = p.getPosition();
		for (int r = 0; r <= 12; r++)
			for (int x = -r; x <= r; x++)
				for (int z = -r; z <= r; z++) {
					if (Math.max(Math.abs(x), Math.abs(z)) != r)
						continue;
					BlockPos q = new BlockPos(c.getX() + x, sol(w, c.getX() + x, c.getZ() + z), c.getZ() + z);
					if (sur(w, q))
						return q;
				}
		return null;
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity p, Hand main) {
		ItemStack s = p.getHeldItem(main);
		if (!w.getDimensionType().hasSkyLight()) {
			Pratique.dire(p, TextFormatting.RED, "Pas de surface à rejoindre ici.");
			return ActionResult.resultFail(s);
		}
		if (dehors(p)) {
			Pratique.dire(p, TextFormatting.GRAY, "Tu es déjà à l'air libre.");
			return ActionResult.resultFail(s);
		}
		p.setActiveHand(main);
		Pratique.dire(p, TextFormatting.GOLD, "Tu lances le grappin... garde le clic droit.");
		return ActionResult.resultConsume(s);
	}

	@Override
	public int getUseDuration(ItemStack s) {
		return DUREE;
	}

	@Override
	public UseAction getUseAction(ItemStack stack) {
		return UseAction.BOW;
	}

	@Override
	public ItemStack onItemUseFinish(ItemStack s, World w, LivingEntity e) {
		if (!(e instanceof ServerPlayerEntity))
			return s;
		ServerPlayerEntity p = (ServerPlayerEntity) e;
		BlockPos q = sortie(p);
		if (q == null) {
			Pratique.dire(p, TextFormatting.RED, "Le grappin n'accroche rien là-haut. Essaie un peu plus loin.");
			return s;
		}
		ServerWorld sw = (ServerWorld) w;
		sw.spawnParticle(ParticleTypes.CLOUD, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 20, 0.3, 0.6, 0.3, 0.02);
		p.stopRiding();
		p.fallDistance = 0;
		p.teleport(sw, q.getX() + 0.5, q.getY(), q.getZ() + 0.5, p.rotationYaw, p.rotationPitch);
		sw.playSound(null, q, SoundEvents.ENTITY_LEASH_KNOT_PLACE, SoundCategory.PLAYERS, 1F, 0.8F);
		p.getCooldownTracker().setCooldown(this, REPOS);
		s.damageItem(1, p, x -> x.sendBreakAnimation(p.getActiveHand()));
		return s;
	}

	@Override
	public boolean getIsRepairable(ItemStack s, ItemStack avec) {
		return avec.getItem() == CoopperingotItem.block;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> l, ITooltipFlag f) {
		l.add(new StringTextComponent(TextFormatting.GRAY + "Sous terre : garde le clic droit 3 secondes"));
		l.add(new StringTextComponent(TextFormatting.GRAY + "pour remonter à l'entrée de la grotte."));
		l.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Un coup reçu coupe la remontée."));
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2")
	public static class Suivi {
		/** Retient le dernier endroit ou le joueur a marche a l'air libre. */
		@SubscribeEvent
		public static void marche(TickEvent.PlayerTickEvent e) {
			if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity) || e.player.ticksExisted % 20 != 0
					|| !e.player.isOnGround() || !e.player.isAlive() || !dehors(e.player))
				return;
			BlockPos b = e.player.getPosition();
			CompoundNBT m = memoire(e.player);
			m.putIntArray(ENTREE, new int[]{b.getX(), b.getY(), b.getZ()});
			m.putString(MONDE, monde(e.player.world));
		}

		@SubscribeEvent
		public static void coup(LivingDamageEvent e) {
			LivingEntity p = e.getEntityLiving();
			if (!(p instanceof ServerPlayerEntity) || e.getAmount() <= 0 || !p.isHandActive() || !(p.getActiveItemStack().getItem() instanceof CordeRemontee))
				return;
			p.resetActiveHand();
			((PlayerEntity) p).getCooldownTracker().setCooldown(Pratique.corde, 60);
			Pratique.dire((PlayerEntity) p, TextFormatting.RED, "Le coup te fait lâcher la corde !");
		}
	}
}
