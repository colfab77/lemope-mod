package net.mcreator.lemopemod.nain.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;

import net.mcreator.lemopemod.nain.Runes;

import java.util.List;

/** Cote joueur seulement : les runes gravees et le metal de renfort dans la bulle d'aide des objets. */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public class BulleRunes {
	@SubscribeEvent
	public static void bulle(ItemTooltipEvent event) {
		ItemStack s = event.getItemStack();
		CompoundNBT t = s.getTag();
		if (t == null || (!t.contains(Runes.CLE_RUNES) && !t.contains(Runes.CLE_METAL)))
			return;
		List<ITextComponent> l = event.getToolTip();
		List<Runes.Gravure> g = Runes.gravures(s);
		int m = Runes.metal(s);
		int pos = Math.min(1, l.size());
		l.add(pos++, new StringTextComponent(TextFormatting.GOLD + "Runes " + g.size() + "/" + m + TextFormatting.DARK_GRAY + " (" + Runes.nomMetal(m) + ")"));
		for (Runes.Gravure x : g)
			l.add(pos++, new StringTextComponent(x.rune.couleur + "  • " + x.rune.nom + " " + Runes.romain(x.niveau)));
	}
}
