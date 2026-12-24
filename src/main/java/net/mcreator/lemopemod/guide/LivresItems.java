package net.mcreator.lemopemod.guide;

import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.Onglets;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.List;

/**
 * Le bestiaire (guide/bestiaire.json et guide/bestiaire/) et le livre de la guilde (guide/livre_guilde.json et guide/guilde_livre/).
 * Un nouveau livre : une ligne dans initElements, sa liste de chapitres, sa couverture dans outils/livres/fabriquer.py et ui/client/Livre.java.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class LivresItems extends Lemopemodv2ModElements.ModElement {
	public LivresItems(Lemopemodv2ModElements instance) {
		super(instance, 9793);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new LivreItem("livre_bestiaire", "bestiaire", "Bestiaire"));
		elements.items.add(() -> new LivreItem("livre_guilde", "livre_guilde", "Livre de la guilde"));
	}

	public static class LivreItem extends Item {
		private final String livre, titre;

		public LivreItem(String nom, String livre, String titre) {
			super(new Item.Properties().group(Onglets.AVENTURE).maxStackSize(1).rarity(Rarity.UNCOMMON));
			this.livre = livre;
			this.titre = titre;
			setRegistryName(nom);
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity entity, Hand hand) {
			if (world.isRemote)
				DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> GuideScreen.ouvrir(livre, titre));
			return new ActionResult<>(ActionResultType.SUCCESS, entity.getHeldItem(hand));
		}

		@Override
		public void addInformation(ItemStack stack, World world, List<ITextComponent> list, ITooltipFlag flag) {
			super.addInformation(stack, world, list, flag);
			list.add(new TranslationTextComponent(getTranslationKey() + ".aide"));
		}
	}
}
