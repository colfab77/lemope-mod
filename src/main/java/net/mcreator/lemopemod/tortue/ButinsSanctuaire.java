package net.mcreator.lemopemod.tortue;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Rarity;
import net.minecraft.item.Item;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Ce que laissent les trois grandes betes du pays des tortues : l'Igrogne, le Beezdardar et la Reine des papillons.
 * Reunis (avec la racine de tige d'or), ils font l'armure papillon ; les crocs et les dards font aussi les trois armes de
 * ArmesSanctuaire. Textures : outils/butins_sanctuaire/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class ButinsSanctuaire extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<DardEntity> DARD = EntityType.Builder.<DardEntity>create(DardEntity::new, EntityClassification.MISC).size(0.4F, 0.4F)
			.setTrackingRange(64).setUpdateInterval(2).setShouldReceiveVelocityUpdates(true)
			.setCustomClientFactory((spawn, w) -> new DardEntity(ButinsSanctuaire.DARD, w)).build("dard_lance");
	static {
		DARD.setRegistryName("dard_lance");
	}

	public ButinsSanctuaire(Lemopemodv2ModElements instance) {
		super(instance, 9821);
	}

	@Override
	public void initElements() {
		reste("croc_igrogne");
		reste("dard_beezdardar");
		reste("aile_reine_papillon");
		elements.items.add(ArmesSanctuaire.Griffes::new);
		elements.items.add(ArmesSanctuaire.Aiguillon::new);
		elements.items.add(ArmesSanctuaire.Lance::new);
		elements.entities.add(() -> DARD);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		net.mcreator.lemopemod.tortue.client.DardRendu.enregistrer();
	}

	private void reste(String nom) {
		elements.items.add(() -> new Item(new Item.Properties().group(TributdestortuetabsItemGroup.tab).rarity(Rarity.UNCOMMON)).setRegistryName(nom));
	}
}
