package net.mcreator.lemopemod.procedures;

import net.minecraftforge.items.ItemHandlerHelper;

import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.LivrenecromancieviergeItem;
import net.mcreator.lemopemod.item.LivrenecromanciemonturesquelettiqueItem;
import net.mcreator.lemopemod.item.ElexirederesurectionItem;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.Map;

public class MonturesquelettiquenonsquelettiqueQuandLentiteMeurtProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("sourceentity") == null) {
			if (!dependencies.containsKey("sourceentity"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency sourceentity for procedure MonturesquelettiquenonsquelettiqueQuandLentiteMeurt!");
			return;
		}
		Entity sourceentity = (Entity) dependencies.get("sourceentity");
		if (((sourceentity instanceof PlayerEntity)
				? ((PlayerEntity) sourceentity).inventory.hasItemStack(new ItemStack(LivrenecromancieviergeItem.block))
				: false)
				&& ((sourceentity instanceof PlayerEntity)
						? ((PlayerEntity) sourceentity).inventory.hasItemStack(new ItemStack(ElexirederesurectionItem.block))
						: false)) {
			if (sourceentity instanceof PlayerEntity) {
				ItemStack _stktoremove = new ItemStack(ElexirederesurectionItem.block);
				((PlayerEntity) sourceentity).inventory.func_234564_a_(p -> _stktoremove.getItem() == p.getItem(), (int) 1,
						((PlayerEntity) sourceentity).container.func_234641_j_());
			}
			if (sourceentity instanceof PlayerEntity) {
				ItemStack _stktoremove = new ItemStack(LivrenecromancieviergeItem.block);
				((PlayerEntity) sourceentity).inventory.func_234564_a_(p -> _stktoremove.getItem() == p.getItem(), (int) 1,
						((PlayerEntity) sourceentity).container.func_234641_j_());
			}
			if (sourceentity instanceof PlayerEntity) {
				ItemStack _setstack = new ItemStack(LivrenecromanciemonturesquelettiqueItem.block);
				_setstack.setCount((int) 1);
				ItemHandlerHelper.giveItemToPlayer(((PlayerEntity) sourceentity), _setstack);
			}
		}
	}
}
