package net.mcreator.lemopemod.outils;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.item.PierreDeTeleportationItem;
import net.mcreator.lemopemod.entity.TortuereineEntity;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;

/**
 * Pierre de teleportation.
 * - Maj + clic droit : retient l'endroit ou l'on est (dans n'importe quel monde).
 * - Clic droit : y retourne, meme depuis un autre monde (Overworld <-> Arcanum Mortem...).
 * - Maj + clic droit en regardant le ciel : retour a l'endroit de sa derniere mort.
 * - Cadeau de la Reine tortue, une seule fois, aux membres de rang Gardien (5 000 points) ou plus.
 */
@Mod.EventBusSubscriber
public final class PierreTeleportation {
	private static final String T_MORT = "lemope_mort";
	private static final String T_CADEAU = "lemope_cadeau_pierre_tp";
	private static final int SEUIL_CADEAU = 5000;

	private PierreTeleportation() {
	}

	private static CompoundNBT donnees(PlayerEntity p) {
		CompoundNBT root = p.getPersistentData();
		if (!root.contains(PlayerEntity.PERSISTED_NBT_TAG))
			root.put(PlayerEntity.PERSISTED_NBT_TAG, new CompoundNBT());
		return root.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
	}

	private static CompoundNBT point(ServerPlayerEntity p) {
		CompoundNBT t = new CompoundNBT();
		t.putDouble("x", p.getPosX());
		t.putDouble("y", p.getPosY());
		t.putDouble("z", p.getPosZ());
		t.putFloat("yaw", p.rotationYaw);
		t.putString("dim", p.world.getDimensionKey().getLocation().toString());
		return t;
	}

	public static void utiliser(ServerPlayerEntity p, ItemStack pierre) {
		CompoundNBT d = donnees(p);
		if (p.isSneaking() && p.rotationPitch < -60) {
			if (!d.contains(T_MORT)) {
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Aucune mort connue."), true);
				return;
			}
			voyager(p, d.getCompound(T_MORT), pierre, "Retour au lieu de ta dernière mort.");
			return;
		}
		CompoundNBT tag = pierre.getOrCreateTag();
		if (p.isSneaking() || !tag.contains("lemope_point")) {
			tag.put("lemope_point", point(p));
			((ServerWorld) p.world).spawnParticle(ParticleTypes.PORTAL, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 30, 0.5, 1, 0.5, 0.5);
			p.sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "La pierre retient cet endroit."), true);
			return;
		}
		voyager(p, tag.getCompound("lemope_point"), pierre, null);
	}

	private static void voyager(ServerPlayerEntity p, CompoundNBT t, ItemStack pierre, String message) {
		RegistryKey<World> cle = RegistryKey.getOrCreateKey(Registry.WORLD_KEY, new ResourceLocation(t.getString("dim")));
		ServerWorld cible = p.getServer().getWorld(cle);
		if (cible == null) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Ce monde est introuvable."), true);
			return;
		}
		boolean autreMonde = cible != p.world;
		((ServerWorld) p.world).spawnParticle(ParticleTypes.PORTAL, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 40, 0.5, 1, 0.5, 0.5);
		p.teleport(cible, t.getDouble("x"), t.getDouble("y"), t.getDouble("z"), t.getFloat("yaw"), p.rotationPitch);
		p.fallDistance = 0;
		cible.playSound(null, p.getPosition(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1f, 1f);
		if (message != null)
			p.sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + message), true);
		if (!p.isCreative())
			p.getCooldownTracker().setCooldown(pierre.getItem(), autreMonde ? 600 : 100);
	}

	@SubscribeEvent
	public static void onDeath(LivingDeathEvent event) {
		if (event.getEntity() instanceof ServerPlayerEntity) {
			ServerPlayerEntity p = (ServerPlayerEntity) event.getEntity();
			donnees(p).put(T_MORT, point(p));
		}
	}

	/** La Reine tortue offre la pierre a un membre de rang Gardien ou plus, une seule fois. */
	@SubscribeEvent
	public static void onInteract(PlayerInteractEvent.EntityInteract event) {
		if (event.getWorld().isRemote() || event.getHand() != Hand.MAIN_HAND || !(event.getTarget() instanceof TortuereineEntity.CustomEntity)
				|| !(event.getPlayer() instanceof ServerPlayerEntity))
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) event.getPlayer();
		Lemopemodv2ModVariables.PlayerVariables v = Lemopemodv2ModVariables.pv(p);
		CompoundNBT d = donnees(p);
		if (!v.afiliation_tortue || v.nv_tortue < SEUIL_CADEAU || d.getBoolean(T_CADEAU))
			return;
		d.putBoolean(T_CADEAU, true);
		ItemStack pierre = new ItemStack(PierreDeTeleportationItem.block);
		if (!p.inventory.addItemStackToInventory(pierre))
			p.dropItem(pierre, false);
		p.sendMessage(new StringTextComponent(TextFormatting.GOLD + "La Reine tortue : " + TextFormatting.YELLOW
				+ "« Gardien, prends cette pierre. Elle te ramènera là où ton cœur le souhaite, d'un monde à l'autre. »"), p.getUniqueID());
		((ServerWorld) p.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 20, 0.5, 0.8, 0.5, 0);
		p.world.playSound(null, p.getPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.7f, 1f);
	}
}
