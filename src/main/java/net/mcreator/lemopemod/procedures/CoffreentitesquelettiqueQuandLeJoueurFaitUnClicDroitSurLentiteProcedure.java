package net.mcreator.lemopemod.procedures;

import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.Batonnecromancien1Item;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class CoffreentitesquelettiqueQuandLeJoueurFaitUnClicDroitSurLentiteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency entity for procedure CoffreentitesquelettiqueQuandLeJoueurFaitUnClicDroitSurLentite!");
			return;
		}
		if (dependencies.get("sourceentity") == null) {
			if (!dependencies.containsKey("sourceentity"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency sourceentity for procedure CoffreentitesquelettiqueQuandLeJoueurFaitUnClicDroitSurLentite!");
			return;
		}
		Entity entity = (Entity) dependencies.get("entity");
		Entity sourceentity = (Entity) dependencies.get("sourceentity");
		if (sourceentity.isSneaking()
				&& (((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemMainhand() : ItemStack.EMPTY)
						.getItem() == Batonnecromancien1Item.block
						|| ((sourceentity instanceof LivingEntity) ? ((LivingEntity) sourceentity).getHeldItemOffhand() : ItemStack.EMPTY)
								.getItem() == Batonnecromancien1Item.block)) {
			if (!entity.world.isRemote())
				entity.remove();
		}
	}
}
