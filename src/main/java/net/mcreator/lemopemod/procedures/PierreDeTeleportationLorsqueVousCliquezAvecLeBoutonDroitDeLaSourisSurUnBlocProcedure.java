package net.mcreator.lemopemod.procedures;

import java.util.Map;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;

/**
 * Pierre de teleportation, reecrite.
 * Maj + clic droit : retient la position actuelle (et la dimension). Clic droit : y retourne.
 * Avant : le joueur etait d'abord envoye en (0, 1, 0), et rien n'empechait de sauter d'une dimension a l'autre.
 */
public class PierreDeTeleportationLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBlocProcedure {
	public static void executeProcedure(Map<String, Object> dependencies) {
		Object e = dependencies.get("entity");
		if (!(e instanceof ServerPlayerEntity))
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) e;
		ItemStack pierre = dependencies.get("itemstack") instanceof ItemStack ? (ItemStack) dependencies.get("itemstack") : ItemStack.EMPTY;
		CompoundNBT d = p.getPersistentData();
		String dim = p.world.getDimensionKey().getLocation().toString();
		ServerWorld sw = (ServerWorld) p.world;
		if (p.isSneaking() || !d.getBoolean("StoneOk")) {
			d.putDouble("PosX", p.getPosX());
			d.putDouble("PosY", p.getPosY());
			d.putDouble("PosZ", p.getPosZ());
			d.putString("StoneDim", dim);
			d.putBoolean("StoneOk", true);
			sw.spawnParticle(ParticleTypes.PORTAL, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 30, 0.5, 1, 0.5, 0.5);
			p.sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Position retenue par la pierre."), true);
			return;
		}
		if (!dim.equals(d.getString("StoneDim")) && d.contains("StoneDim")) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "La pierre ne peut pas traverser les dimensions."), true);
			return;
		}
		sw.spawnParticle(ParticleTypes.PORTAL, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 30, 0.5, 1, 0.5, 0.5);
		p.setPositionAndUpdate(d.getDouble("PosX"), d.getDouble("PosY"), d.getDouble("PosZ"));
		p.fallDistance = 0;
		sw.playSound(null, p.getPosition(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1f, 1f);
		if (!pierre.isEmpty())
			p.getCooldownTracker().setCooldown(pierre.getItem(), 40);
	}
}
