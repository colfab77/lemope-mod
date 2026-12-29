package net.mcreator.lemopemod.guilde;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Rarity;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.GuildeItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * La Grande Guilde et la cite du joueur (premiere tranche) :
 * pieces (cuivre, argent, or, mithril), carte d'aventurier, tableau des quetes, maitresse de guilde, hotel de ville et Veloria, l'hotesse de la cite.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class GuildeModule extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<MaitresseGuildeEntity> maitresse = type();
	public static final EntityType<VeloriaEntity> veloria = typeVeloria();
	public static Item carte;
	public static PieceItem[] pieces = new PieceItem[4];
	public static TableauQuetesBlock tableau;
	public static HotelDeVilleBlock hotel;

	private static EntityType<MaitresseGuildeEntity> type() {
		EntityType<MaitresseGuildeEntity> t = EntityType.Builder.create(MaitresseGuildeEntity::new, EntityClassification.MISC).setTrackingRange(64)
				.setUpdateInterval(3).setShouldReceiveVelocityUpdates(true).size(0.6F, 1.8F).build("maitresse_guilde");
		t.setRegistryName("maitresse_guilde");
		return t;
	}

	private static EntityType<VeloriaEntity> typeVeloria() {
		EntityType<VeloriaEntity> t = EntityType.Builder.create(VeloriaEntity::new, EntityClassification.MISC).setTrackingRange(64)
				.setUpdateInterval(3).setShouldReceiveVelocityUpdates(true).size(0.6F, 1.9F).build("veloria");
		t.setRegistryName("veloria");
		return t;
	}

	public GuildeModule(Lemopemodv2ModElements instance) {
		super(instance, 9700);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
		elements.addNetworkMessage(GuildeReseau.VersJoueur.class, GuildeReseau.VersJoueur::encode, GuildeReseau.VersJoueur::new,
				GuildeReseau.VersJoueur::handle);
		elements.addNetworkMessage(GuildeReseau.Action.class, GuildeReseau.Action::encode, GuildeReseau.Action::new, GuildeReseau.Action::handle);
		elements.addNetworkMessage(net.mcreator.lemopemod.village.VillageReseau.Demande.class, net.mcreator.lemopemod.village.VillageReseau.Demande::encode,
				net.mcreator.lemopemod.village.VillageReseau.Demande::new, net.mcreator.lemopemod.village.VillageReseau.Demande::handle);
	}

	@Override
	public void initElements() {
		for (int i = 0; i < 4; i++) {
			final int n = i;
			elements.items.add(() -> pieces[n] = (PieceItem) new PieceItem(n).setRegistryName(PieceItem.IDS[n]));
		}
		elements.items.add(() -> carte = new CarteAventurierItem().setRegistryName("carte_aventurier"));
		elements.blocks.add(() -> tableau = new TableauQuetesBlock());
		elements.items.add(() -> new BlockItem(tableau, new Item.Properties().group(GuildeItemGroup.tab)).setRegistryName("tableau_quetes"));
		elements.blocks.add(() -> hotel = new HotelDeVilleBlock());
		elements.items.add(() -> new BlockItem(hotel, new Item.Properties().group(GuildeItemGroup.tab).maxStackSize(1).rarity(Rarity.RARE))
				.setRegistryName("hotel_de_ville"));
		elements.entities.add(() -> maitresse);
		elements.items.add(() -> new SpawnEggItem(maitresse, 0x1E2A4A, 0xD9A93A, new Item.Properties().group(GuildeItemGroup.tab))
				.setRegistryName("maitresse_guilde_spawn_egg"));
		elements.entities.add(() -> veloria);
		elements.items.add(() -> new SpawnEggItem(veloria, 0x7A1E32, 0xAC4E26, new Item.Properties().group(GuildeItemGroup.tab))
				.setRegistryName("veloria_spawn_egg"));
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(maitresse, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.2)
					.createMutableAttribute(Attributes.MAX_HEALTH, 40).createMutableAttribute(Attributes.FOLLOW_RANGE, 16).create());
			event.put(veloria, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.25)
					.createMutableAttribute(Attributes.MAX_HEALTH, 40).createMutableAttribute(Attributes.FOLLOW_RANGE, 16).create());
		}
	}
}
