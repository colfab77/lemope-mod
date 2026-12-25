package net.mcreator.lemopemod.equilibre;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.PotionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

import net.mcreator.lemopemod.block.PicdeglaceBlock;
import net.mcreator.lemopemod.item.GivrelithearmureArmorItem;
import net.mcreator.lemopemod.item.GivrelithethinksAxeItem;
import net.mcreator.lemopemod.item.GivrelithethinksPickaxeItem;
import net.mcreator.lemopemod.item.GivrelithethinksShovelItem;
import net.mcreator.lemopemod.magie.Ctx;
import net.mcreator.lemopemod.magie.MagieMonde;
import net.mcreator.lemopemod.outils.Differe;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Ce que la givrelithe a de special (le reste, degats et solidite, est dans ses classes item/Givrelithe...) :
 * - les outils avalent les blocs de Minecraft, vont a vitesse normale sur ceux du mod et peinent sur les plus durs ;
 * - l'epee, clic droit : une fracture de glace court sur le sol ;
 * - l'armure complete : le coeur du yeti bat en permanence.
 */
@Mod.EventBusSubscriber
public final class Givrelithe {
	/** Solidite commune des outils et de l'epee (netherite 2031, oricron 3000). */
	public static final int SOLIDITE = 2800;
	private static final float VITE = 2.5F, DUR = 0.7F;
	/** Fracture : longueur en blocs, degats, recharge en ticks. */
	private static final int PORTEE = 10, RECHARGE = 100;
	private static final float DEGATS = 18F;
	private static final UUID VIE = UUID.fromString("6b1f0a52-3c1e-4d0c-9a57-9d0f5f6c2a11");
	private static final double VIE_EN_PLUS = 6;

	private Givrelithe() {
	}

	// ------------------------------------------------------------------ outils
	@SubscribeEvent
	public static void creuser(PlayerEvent.BreakSpeed event) {
		ItemStack outil = event.getPlayer().getHeldItemMainhand();
		Item i = outil.getItem();
		if (i != GivrelithethinksPickaxeItem.block && i != GivrelithethinksShovelItem.block && i != GivrelithethinksAxeItem.block)
			return;
		BlockState s = event.getState();
		if (outil.getDestroySpeed(s) <= 1)
			return; // pas le bon outil
		ResourceLocation id = s.getBlock().getRegistryName();
		if (id != null && "minecraft".equals(id.getNamespace()))
			event.setNewSpeed(event.getNewSpeed() * VITE);
		else if (s.getHarvestLevel() >= 4)
			event.setNewSpeed(event.getNewSpeed() * DUR);
	}

	// ------------------------------------------------------------------ armure
	public static boolean complete(LivingEntity e) {
		return e.getItemStackFromSlot(EquipmentSlotType.HEAD).getItem() == GivrelithearmureArmorItem.helmet
				&& e.getItemStackFromSlot(EquipmentSlotType.CHEST).getItem() == GivrelithearmureArmorItem.body
				&& e.getItemStackFromSlot(EquipmentSlotType.LEGS).getItem() == GivrelithearmureArmorItem.legs
				&& e.getItemStackFromSlot(EquipmentSlotType.FEET).getItem() == GivrelithearmureArmorItem.boots;
	}

	@SubscribeEvent
	public static void coeur(TickEvent.PlayerTickEvent event) {
		PlayerEntity p = event.player;
		if (event.phase != TickEvent.Phase.END || p.world.isRemote || p.ticksExisted % 10 != 0)
			return;
		boolean porte = complete(p);
		ModifiableAttributeInstance vie = p.getAttribute(Attributes.MAX_HEALTH);
		if (vie != null && porte != (vie.getModifier(VIE) != null)) {
			if (porte) {
				vie.applyNonPersistentModifier(new AttributeModifier(VIE, "coeur de givrelithe", VIE_EN_PLUS, AttributeModifier.Operation.ADDITION));
			} else {
				vie.removeModifier(VIE);
				if (p.getHealth() > p.getMaxHealth())
					p.setHealth(p.getMaxHealth());
			}
		}
		if (!porte)
			return;
		p.removePotionEffect(Effects.SLOWNESS);
		p.removePotionEffect(Effects.MINING_FATIGUE);
		p.addPotionEffect(new EffectInstance(Effects.STRENGTH, 50, 0, true, false, true));
		p.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 50, 0, true, false, true));
	}

	/** Le froid ne ralentit plus celui qui porte l'armure complete. */
	@SubscribeEvent
	public static void effet(PotionEvent.PotionApplicableEvent event) {
		if (!(event.getEntityLiving() instanceof PlayerEntity) || !complete(event.getEntityLiving()))
			return;
		if (event.getPotionEffect().getPotion() == Effects.SLOWNESS || event.getPotionEffect().getPotion() == Effects.MINING_FATIGUE)
			event.setResult(Event.Result.DENY);
	}

	// ------------------------------------------------------------------ epee
	/** Le clic droit : des pics de glace jaillissent du sol, droit devant, et touchent tout ce qui est sur la ligne. */
	public static void fracture(ServerPlayerEntity p, ItemStack epee) {
		p.getCooldownTracker().setCooldown(epee.getItem(), RECHARGE);
		ServerWorld w = p.getServerWorld();
		double a = Math.toRadians(p.rotationYaw);
		Vector3d avant = new Vector3d(-Math.sin(a), 0, Math.cos(a)), cote = new Vector3d(avant.z, 0, -avant.x);
		Vector3d depart = p.getPositionVec();
		w.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1F, 0.6F);
		Set<UUID> touches = new HashSet<>();
		int[] sol = {plancher(depart.y)};
		boolean[] arret = {false};
		for (int i = 1; i <= PORTEE; i++) {
			final int k = i;
			Differe.plusTard(w, i, () -> {
				if (arret[0] || !p.isAlive() || p.world != w)
					return;
				Vector3d milieu = depart.add(avant.scale(k + 0.5));
				int y = auSol(w, new BlockPos(milieu.x, sol[0], milieu.z));
				if (y < 0) {
					arret[0] = true; // un mur ou un trou
					return;
				}
				sol[0] = y;
				front(p, w, new Vector3d(milieu.x, y, milieu.z), cote, k < 4 ? 0 : 1, touches);
			});
		}
	}

	private static int plancher(double v) {
		return (int) Math.floor(v);
	}

	/** De la place au-dessus d'un sol : l'herbe et les fleurs (jamais abimees) et les pics deja sortis n'arretent pas la fracture. */
	private static boolean pose(ServerWorld w, BlockPos b) {
		BlockState ici = w.getBlockState(b), dessous = w.getBlockState(b.down());
		return w.getFluidState(b).isEmpty() && (ici.getBlock() == PicdeglaceBlock.block || ici.getCollisionShape(w, b).isEmpty())
				&& dessous.getBlock() != PicdeglaceBlock.block && !dessous.getCollisionShape(w, b.down()).isEmpty();
	}

	/** La hauteur ou la glace peut sortir (une marche de 2 au plus), ou -1. */
	private static int auSol(ServerWorld w, BlockPos b) {
		if (!w.isBlockLoaded(b))
			return -1;
		for (int d : new int[]{0, 1, -1, 2, -2, -3})
			if (pose(w, b.up(d)))
				return b.getY() + d;
		return -1;
	}

	private static void front(ServerPlayerEntity p, ServerWorld w, Vector3d c, Vector3d cote, int large, Set<UUID> touches) {
		for (LivingEntity e : w.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(c, c).grow(0.8 + large * 0.7, 0.5, 0.8 + large * 0.7).expand(0, 2.5, 0),
				x -> visee(p, x))) {
			if (!touches.add(e.getUniqueID()))
				continue;
			if (e.attackEntityFrom(DamageSource.causePlayerDamage(p), DEGATS)) {
				e.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 3));
				e.setMotion(e.getMotion().add(0, 0.35, 0));
				e.velocityChanged = true;
			}
		}
		for (int j = -large; j <= large; j++) {
			Vector3d v = c.add(cote.scale(j));
			int y = auSol(w, new BlockPos(v.x, c.y, v.z));
			if (y < 0)
				continue;
			BlockPos b = new BlockPos(v.x, y, v.z);
			if (w.getEntitiesWithinAABB(PlayerEntity.class, new AxisAlignedBB(b)).isEmpty())
				MagieMonde.poser(w, b, PicdeglaceBlock.block.getDefaultState(), 26 + w.rand.nextInt(8));
			w.spawnParticle(ParticleTypes.ITEM_SNOWBALL, b.getX() + 0.5, y + 0.4, b.getZ() + 0.5, 8, 0.3, 0.5, 0.3, 0.1);
			w.spawnParticle(ParticleTypes.CLOUD, b.getX() + 0.5, y + 0.2, b.getZ() + 0.5, 2, 0.3, 0.1, 0.3, 0.02);
		}
		w.playSound(null, c.x, c.y, c.z, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 0.7F, 0.6F + w.rand.nextFloat() * 0.3F);
	}

	/** Les monstres, et ceux que le joueur combat deja : jamais une tortue ou une vache qui passe. */
	private static boolean visee(ServerPlayerEntity p, LivingEntity e) {
		if (!Ctx.ennemi(p, e))
			return false;
		return e instanceof IMob || e == p.getLastAttackedEntity() || e instanceof MobEntity && ((MobEntity) e).getAttackTarget() == p;
	}
}
