package net.mcreator.lemopemod.procedures;

import net.minecraft.world.World;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.Skullprojectile1Item;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class EpeesqueletiquelegendaireEvenementAuClicDroitDansLairProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn("Failed to load dependency entity for procedure EpeesqueletiquelegendaireEvenementAuClicDroitDansLair!");
			return;
		}
		if (dependencies.get("itemstack") == null) {
			if (!dependencies.containsKey("itemstack"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency itemstack for procedure EpeesqueletiquelegendaireEvenementAuClicDroitDansLair!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		ItemStack itemstack = (ItemStack) dependencies.get("itemstack");
		{
			Entity _shootFrom = entity;
			World projectileLevel = _shootFrom.world;
			if (!projectileLevel.isRemote()) {
				ProjectileEntity _entityToSpawn = new Object() {
					public ProjectileEntity getArrow(World world, float damage, int knockback, byte piercing) {
						AbstractArrowEntity entityToSpawn = new Skullprojectile1Item.ArrowCustomEntity(Skullprojectile1Item.arrow, world);

						entityToSpawn.setDamage(damage);
						entityToSpawn.setKnockbackStrength(knockback);
						entityToSpawn.setSilent(true);
						entityToSpawn.setPierceLevel(piercing);

						return entityToSpawn;
					}
				}.getArrow(projectileLevel, 15, 0, (byte) 10);
				_entityToSpawn.setPosition(_shootFrom.getPosX(), _shootFrom.getPosYEye() - 0.1, _shootFrom.getPosZ());
				_entityToSpawn.shoot(_shootFrom.getLookVec().x, _shootFrom.getLookVec().y, _shootFrom.getLookVec().z, (float) 1.5, (float) 0.4);
				projectileLevel.addEntity(_entityToSpawn);
			}
		}
		if (entity instanceof PlayerEntity)
			((PlayerEntity) entity).getCooldownTracker().setCooldown(itemstack.getItem(), (int) 100);
	}
}
