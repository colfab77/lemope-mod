package net.mcreator.lemopemod.guilde;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.itemgroup.GuildeItemGroup;

import java.util.List;

/**
 * Carte d'aventurier de la Grande Guilde.
 * - Clic droit : montre la carte (nom, rang, points de guilde).
 * - Accroupi + clic droit : voyage vers la Grande Guilde, ou retour a l'endroit d'ou l'on etait parti.
 */
public class CarteAventurierItem extends Item {
	public CarteAventurierItem() {
		super(new Item.Properties().group(GuildeItemGroup.tab).maxStackSize(1).rarity(Rarity.UNCOMMON));
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity p, Hand main) {
		ItemStack s = p.getHeldItem(main);
		if (w.isRemote() || !(p instanceof ServerPlayerEntity))
			return ActionResult.resultSuccess(s);
		ServerPlayerEntity sp = (ServerPlayerEntity) p;
		CompoundNBT tag = s.getOrCreateTag();
		if (!tag.contains("titulaire"))
			tag.putString("titulaire", p.getGameProfile().getName());
		if (p.isSneaking()) {
			Guilde.voyager(sp);
			if (!p.isCreative())
				p.getCooldownTracker().setCooldown(this, 100);
		} else {
			GuildeReseau.envoyerCarte(sp);
		}
		return ActionResult.resultSuccess(s);
	}

	@Override
	public boolean hasEffect(ItemStack s) {
		return false;
	}

	@Override
	public void addInformation(ItemStack s, World w, List<ITextComponent> l, ITooltipFlag f) {
		if (s.hasTag() && s.getTag().contains("titulaire"))
			l.add(new StringTextComponent(TextFormatting.GOLD + "Aventurier : " + TextFormatting.YELLOW + s.getTag().getString("titulaire")));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : voir sa carte (rang, points)."));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Accroupi + clic droit : aller à la Grande Guilde,"));
		l.add(new StringTextComponent(TextFormatting.GRAY + "ou en revenir."));
	}
}
