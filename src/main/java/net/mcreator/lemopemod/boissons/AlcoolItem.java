package net.mcreator.lemopemod.boissons;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.item.UseAction;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.potion.EffectInstance;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.ITooltipFlag;

import javax.annotation.Nullable;

import java.util.function.Supplier;
import java.util.List;

/**
 * Une boisson alcoolisee. Elle garde son vieillissement (etiquette « garde » : 0 jeune, 1 vieux, 2 legendaire), qui allonge
 * et renforce son petit bonus. Chaque verre ajoute de l'ivresse (voir {@link Ivresse}). Les nains la rachetent (prix).
 */
public class AlcoolItem extends Item {
	public static final String[] AGES = {"jeune", "vieux", "légendaire"};
	private final String effets;
	private final Supplier<EffectInstance>[] bonus;
	public final int prix;
	public final boolean rare;

	@SafeVarargs
	public AlcoolItem(String nom, Item.Properties p, int prix, boolean rare, String effets, Supplier<EffectInstance>... bonus) {
		super(p.maxStackSize(16));
		this.effets = effets;
		this.bonus = bonus;
		this.prix = prix;
		this.rare = rare;
		setRegistryName(nom);
	}

	public static int garde(ItemStack s) {
		return s.hasTag() ? Math.max(0, Math.min(2, s.getTag().getInt("garde"))) : 0;
	}

	public static ItemStack avecGarde(ItemStack s, int garde) {
		if (garde > 0)
			s.getOrCreateTag().putInt("garde", Math.min(2, garde));
		return s;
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
	public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity j, Hand main) {
		j.setActiveHand(main);
		return ActionResult.resultConsume(j.getHeldItem(main));
	}

	@Override
	public ItemStack onItemUseFinish(ItemStack s, World w, LivingEntity e) {
		if (!w.isRemote) {
			int g = garde(s);
			for (Supplier<EffectInstance> b : bonus) {
				EffectInstance f = b.get();
				int duree = g == 0 ? f.getDuration() : g == 1 ? f.getDuration() * 3 / 2 : f.getDuration() * 2;
				e.addPotionEffect(new EffectInstance(f.getPotion(), duree, f.getAmplifier() + (g == 2 ? 1 : 0)));
			}
			if (e instanceof PlayerEntity)
				Ivresse.boire((PlayerEntity) e);
		}
		if (e instanceof PlayerEntity && ((PlayerEntity) e).abilities.isCreativeMode)
			return s;
		s.shrink(1);
		ItemStack fiole = new ItemStack(Items.GLASS_BOTTLE);
		if (s.isEmpty())
			return fiole;
		if (e instanceof PlayerEntity && !((PlayerEntity) e).inventory.addItemStackToInventory(fiole))
			((PlayerEntity) e).dropItem(fiole, false);
		return s;
	}

	@Override
	public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
		int g = garde(s);
		t.add(new StringTextComponent((g == 2 ? TextFormatting.GOLD : g == 1 ? TextFormatting.YELLOW : TextFormatting.GRAY) + "Âge : " + AGES[g]
				+ (g == 0 ? " (vieillis-le au tonneau de garde)" : "")));
		t.add(new StringTextComponent(TextFormatting.BLUE + effets + (g > 0 ? " (renforcé)" : "")));
		t.add(new StringTextComponent(TextFormatting.DARK_RED + "Alcool : trop boire rend ivre"));
		if (rare)
			t.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Rare : les nains le rachètent cher"));
	}

	@Override
	public boolean hasEffect(ItemStack s) {
		return garde(s) == 2;
	}
}
