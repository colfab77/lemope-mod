package net.mcreator.lemopemod.pratique;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.item.Item;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.BedItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.itemgroup.Onglets;
import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

/**
 * Les objets pratiques demandes apres la partie en survie du 25 decembre : la cle du portail, la corde de remontee, le poseur de torches
 * les lits en laine et la tenue de berger (TenueLaine). Dessins, modeles et recettes : outils/pratique/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Pratique extends Lemopemodv2ModElements.ModElement {
	public static Item cle, corde, poseur, pelerine, pantalon, bottes;
	public static Block litVerdoyant, litAbominotouffe;

	public Pratique(Lemopemodv2ModElements instance) {
		super(instance, 9810);
	}

	private static Item.Properties p() {
		return new Item.Properties().group(Onglets.AVENTURE);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> cle = new ClePortail(p().maxStackSize(1)).setRegistryName("cle_arcanum"));
		elements.items.add(() -> corde = new CordeRemontee(p().maxDamage(CordeRemontee.USAGES)).setRegistryName("corde_remontee"));
		elements.items.add(() -> poseur = new PoseurTorches(p().maxStackSize(1)).setRegistryName("poseur_torches"));
		elements.items.add(() -> pelerine = new TenueLaine.Piece(EquipmentSlotType.CHEST, p()).setRegistryName("tenue_laine_chestplate"));
		elements.items.add(() -> pantalon = new TenueLaine.Piece(EquipmentSlotType.LEGS, p()).setRegistryName("tenue_laine_leggings"));
		elements.items.add(() -> bottes = new TenueLaine.Piece(EquipmentSlotType.FEET, p()).setRegistryName("tenue_laine_boots"));
		elements.blocks.add(() -> litVerdoyant = new LitLaine("lit_verdoyant"));
		elements.blocks.add(() -> litAbominotouffe = new LitLaine("lit_abominotouffe"));
		elements.items.add(() -> new BedItem(litVerdoyant, p().maxStackSize(1)).setRegistryName("lit_verdoyant"));
		elements.items.add(() -> new BedItem(litAbominotouffe, p().maxStackSize(1)).setRegistryName("lit_abominotouffe"));
	}

	/** Un petit message au-dessus de la barre d'objets (cote serveur seulement, sinon il s'affiche deux fois). */
	static void dire(PlayerEntity j, TextFormatting couleur, String texte) {
		if (!j.world.isRemote)
			j.sendStatusMessage(new StringTextComponent(couleur + texte), true);
	}

	/** Le poseur de torches montre ses flammes quand il est en marche. */
	@Mod.EventBusSubscriber(modid = "lemopemodv2", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Client {
		@SubscribeEvent
		public static void proprietes(FMLClientSetupEvent event) {
			event.enqueueWork(() -> {
				IItemPropertyGetter actif = (s, w, e) -> PoseurTorches.actif(s) ? 1F : 0F;
				try {
					// registerProperty n'est pas public avec ces noms (voir ArcsSylve)
					ObfuscationReflectionHelper.findMethod(ItemModelsProperties.class, "func_239418_a_", Item.class, ResourceLocation.class,
							IItemPropertyGetter.class).invoke(null, poseur, new ResourceLocation("lemopemodv2", "actif"), actif);
				} catch (Exception ex) {
					Lemopemodv2Mod.LOGGER.warn("Poseur de torches : image allumee non enregistree", ex);
				}
			});
		}
	}
}
