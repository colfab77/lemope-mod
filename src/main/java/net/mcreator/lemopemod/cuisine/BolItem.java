package net.mcreator.lemopemod.cuisine;

import net.minecraft.world.World;
import net.minecraft.item.SoupItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;

/** Un plat en bol qui s'empile par 16 : on en mange un, le bol vide va dans l'inventaire (la soupe de Minecraft remplacerait toute la pile). */
public class BolItem extends SoupItem {
	public BolItem(Item.Properties p) {
		super(p.maxStackSize(16));
	}

	@Override
	public ItemStack onItemUseFinish(ItemStack s, World w, LivingEntity e) {
		if (s.getCount() <= 1 || e instanceof PlayerEntity && ((PlayerEntity) e).abilities.isCreativeMode)
			return super.onItemUseFinish(s, w, e);
		ItemStack un = s.copy();
		un.setCount(1);
		ItemStack bol = super.onItemUseFinish(un, w, e);
		s.shrink(1);
		if (!w.isRemote && e instanceof PlayerEntity && !((PlayerEntity) e).inventory.addItemStackToInventory(bol))
			((PlayerEntity) e).dropItem(bol, false);
		return s;
	}
}
