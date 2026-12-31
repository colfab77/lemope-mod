package net.mcreator.lemopemod.nord;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.Util;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/** Ce que seul un pingouin rapporte : le beau galet (a lui rendre, voir PecheEtCadeaux) et la bouteille a la mer. Images : outils/pingouins. */
@Lemopemodv2ModElements.ModElement.Tag
public class ObjetsPingouin extends Lemopemodv2ModElements.ModElement {
	public static Item galet, bouteille;
	private static final String[] MOTS = {"« Si tu lis ceci, le pingouin a bien travaillé. »",
			"« J'ai suivi le chant jusqu'au lagon. Elles sont belles, les sirènes. Trop. »",
			"« Ne plonge pas dans la Fosse. Ce que j'ai pris pour une île a cligné de l'œil. »", "« Jour 40 sur la banquise. Le pingouin me regarde. Je crois qu'il me juge. »",
			"« Les tortues ne mentent jamais, mais elles mettent trois jours à répondre. »", "« J'ai enterré mon or. Puis j'ai oublié où. Bonne chance. »",
			"« Au nord, un yack a rugi. J'ai fui. On m'a dit ensuite qu'il bluffait. »", "« Le caillou est pour elle. Si elle le garde, c'est oui. »"};

	public ObjetsPingouin(Lemopemodv2ModElements instance) {
		super(instance, 9852);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> galet = new Galet());
		elements.items.add(() -> bouteille = new Bouteille());
	}

	private static class Galet extends Item {
		Galet() {
			super(new Item.Properties().group(CreaturesItemGroup.tab));
			setRegistryName("beau_galet");
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> l, ITooltipFlag f) {
			l.add(new StringTextComponent(TextFormatting.AQUA + "Rends-le à un pingouin : il deviendra ton ami."));
		}
	}

	private static class Bouteille extends Item {
		Bouteille() {
			super(new Item.Properties().group(CreaturesItemGroup.tab).maxStackSize(16));
			setRegistryName("bouteille_mer");
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> l, ITooltipFlag f) {
			l.add(new StringTextComponent(TextFormatting.GRAY + "Il y a un mot dedans. Clic droit pour l'ouvrir."));
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity p, Hand main) {
			ItemStack s = p.getHeldItem(main);
			if (w.isRemote)
				return ActionResult.resultSuccess(s);
			w.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), SoundEvents.ITEM_BOTTLE_EMPTY, SoundCategory.PLAYERS, 1F, 0.8F);
			p.sendMessage(new StringTextComponent(TextFormatting.AQUA + "" + TextFormatting.ITALIC + MOTS[w.rand.nextInt(MOTS.length)]), Util.DUMMY_UUID);
			if (!p.abilities.isCreativeMode)
				s.shrink(1);
			int n = w.rand.nextInt(3);
			donner(p, n == 0 ? new ItemStack(Items.GOLD_NUGGET, 4 + w.rand.nextInt(6)) : n == 1 ? new ItemStack(Items.PRISMARINE_CRYSTALS, 2) : new ItemStack(Items.EMERALD));
			donner(p, new ItemStack(Items.GLASS_BOTTLE));
			return ActionResult.resultConsume(p.getHeldItem(main));
		}

		private static void donner(PlayerEntity p, ItemStack s) {
			if (!p.inventory.addItemStackToInventory(s))
				p.dropItem(s, false);
		}
	}
}
