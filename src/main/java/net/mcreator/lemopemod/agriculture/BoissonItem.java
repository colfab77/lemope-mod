package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.ActionResult;
import net.minecraft.potion.EffectInstance;
import net.minecraft.item.UseAction;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.ITooltipFlag;

import javax.annotation.Nullable;

import java.util.function.Supplier;
import java.util.List;

/** Tisanes et elixirs : on les boit, ils donnent leurs effets et rendent la fiole vide. */
public class BoissonItem extends Item {
	private final Supplier<EffectInstance>[] effets;
	private final String description;
	private int faim;

	/** La boisson nourrit aussi (miels, jus). */
	public BoissonItem nourrit(int faim) {
		this.faim = faim;
		return this;
	}

	@SafeVarargs
	public BoissonItem(String nom, Item.Properties p, String description, Supplier<EffectInstance>... effets) {
		super(p.maxStackSize(16));
		this.effets = effets;
		this.description = description;
		setRegistryName(nom);
	}

	@Override
	public UseAction getUseAction(ItemStack stack) {
		return UseAction.DRINK;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 32;
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity joueur, Hand main) {
		joueur.setActiveHand(main);
		return new ActionResult<>(ActionResultType.CONSUME, joueur.getHeldItem(main));
	}

	@Override
	public ItemStack onItemUseFinish(ItemStack stack, World w, LivingEntity e) {
		if (!w.isRemote)
			for (Supplier<EffectInstance> s : effets)
				e.addPotionEffect(s.get());
		if (faim > 0 && e instanceof PlayerEntity)
			((PlayerEntity) e).getFoodStats().addStats(faim, 0.6f);
		boolean creatif = e instanceof PlayerEntity && ((PlayerEntity) e).abilities.isCreativeMode;
		if (creatif)
			return stack;
		stack.shrink(1);
		if (stack.isEmpty())
			return new ItemStack(Items.GLASS_BOTTLE);
		if (e instanceof PlayerEntity && !((PlayerEntity) e).inventory.addItemStackToInventory(new ItemStack(Items.GLASS_BOTTLE)))
			((PlayerEntity) e).dropItem(new ItemStack(Items.GLASS_BOTTLE), false);
		return stack;
	}

	@Override
	public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
		tooltip.add(new StringTextComponent(TextFormatting.BLUE + description));
	}
}
