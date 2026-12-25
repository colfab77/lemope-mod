package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ActionResultType;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.BlockState;

import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;

/** La loupe d'herboriste : clic droit sur une plante (qualites, stade) ou sur un tuteur croise (croisements possibles). */
public class LoupeItem extends Item {
	public LoupeItem(Item.Properties p) {
		super(p.maxStackSize(1));
		setRegistryName("loupe_herboriste");
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext ctx) {
		World w = ctx.getWorld();
		PlayerEntity j = ctx.getPlayer();
		BlockPos pos = PlanteBlock.base(w, ctx.getPos());
		BlockState s = w.getBlockState(pos);
		if (j == null)
			return ActionResultType.PASS;
		if (s.getBlock() instanceof PlanteBlock) {
			if (!w.isRemote) {
				PlanteBlock b = (PlanteBlock) s.getBlock();
				Stats st = PlanteBlock.stats(w, pos);
				dire(j, TextFormatting.GREEN + b.espece.nom + TextFormatting.GRAY + " - stade " + (s.get(PlanteBlock.STADE) + 1) + "/4"
						+ (s.get(PlanteBlock.STADE) >= 3 ? TextFormatting.GOLD + " (mûre : clic droit pour cueillir)" : ""));
				dire(j, TextFormatting.GREEN + "Vigueur " + st.vigueur + TextFormatting.GOLD + "  Récolte " + st.recolte + TextFormatting.AQUA
						+ "  Résistance " + st.resistance);
			}
			return ActionResultType.func_233537_a_(w.isRemote);
		}
		if (s.getBlock() instanceof TuteurBlock) {
			if (!w.isRemote) {
				if (!s.get(TuteurBlock.CROISE)) {
					dire(j, TextFormatting.GRAY + "Tuteur simple : plante une graine dessus, ou ajoute un 2e tuteur pour le croiser.");
				} else {
					List<Croisements.Parent> ps = Croisements.parentsAutour(w, pos);
					if (ps.size() < 2) {
						dire(j, TextFormatting.YELLOW + "Tuteur croisé : il faut au moins deux plantes mûres juste à côté (" + ps.size() + " pour l'instant).");
					} else {
						Set<String> vus = new LinkedHashSet<>();
						for (int a = 0; a < ps.size(); a++)
							for (int b = a + 1; b < ps.size(); b++) {
								Object[] r = Croisements.recette(ps.get(a).id, ps.get(b).id);
								if (r != null)
									vus.add(TextFormatting.LIGHT_PURPLE + Croisements.nom((String) r[2]) + TextFormatting.GRAY + " ("
											+ Math.round((Float) r[3] * 100) + " % par essai)");
							}
						dire(j, TextFormatting.GREEN + "Tuteur croisé prêt : " + ps.size() + " parents mûrs.");
						if (vus.isEmpty())
							dire(j, TextFormatting.GRAY + "Aucune nouvelle espèce possible ici : la pousse copiera un des parents.");
						else
							for (String v : vus)
								dire(j, TextFormatting.GRAY + "Peut donner : " + v);
					}
				}
			}
			return ActionResultType.func_233537_a_(w.isRemote);
		}
		if (s.getBlock() instanceof net.mcreator.lemopemod.cuisine.ChampignonBlock) {
			if (!w.isRemote) {
				net.mcreator.lemopemod.cuisine.Champignon c = ((net.mcreator.lemopemod.cuisine.ChampignonBlock) s.getBlock()).espece;
				if (c == net.mcreator.lemopemod.cuisine.Champignon.FAUX_CEPE)
					dire(j, TextFormatting.RED + "Faux-cèpe : vénéneux ! Il ressemble au cèpe, mais son pied est rougeâtre.");
				else
					dire(j, TextFormatting.GREEN + c.nom + TextFormatting.GRAY + " : comestible.");
			}
			return ActionResultType.func_233537_a_(w.isRemote);
		}
		Croisements.Parent p = Croisements.parent(w, pos);
		if (p != null) {
			if (!w.isRemote)
				dire(j, TextFormatting.GREEN + Croisements.nom(p.id) + TextFormatting.GRAY + " (mûre, peut servir de parent pour un croisement)");
			return ActionResultType.func_233537_a_(w.isRemote);
		}
		return ActionResultType.PASS;
	}

	private static void dire(PlayerEntity j, String t) {
		j.sendStatusMessage(new StringTextComponent(t), false);
	}
}
