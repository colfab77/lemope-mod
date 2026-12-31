package net.mcreator.lemopemod.village;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.Onglets;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Les habitants de la cite du joueur. Leur corps n'est pas sauvegarde (voir Habitant). */
@Lemopemodv2ModElements.ModElement.Tag
public class VillageModule extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<HabitantEntity> habitant = type();

	private static EntityType<HabitantEntity> type() {
		EntityType<HabitantEntity> t = EntityType.Builder.<HabitantEntity>create(HabitantEntity::new, EntityClassification.MISC).setTrackingRange(96).setUpdateInterval(3)
				.setShouldReceiveVelocityUpdates(true).disableSerialization().size(0.6F, 1.8F).build("habitant");
		t.setRegistryName("habitant");
		return t;
	}

	/** Le scarabee de bat du Comptoir caravanier, jamais sauvegarde. */
	public static final EntityType<BeteCaravane> bete = bete();

	private static EntityType<BeteCaravane> bete() {
		EntityType<BeteCaravane> t = EntityType.Builder.<BeteCaravane>create(BeteCaravane::new, EntityClassification.MISC).setTrackingRange(96).setUpdateInterval(3)
				.setShouldReceiveVelocityUpdates(true).disableSerialization().size(1.4F, 1.4F).build("bete_caravane");
		t.setRegistryName("bete_caravane");
		return t;
	}

	/** Le sanglier de trait du Fumoir, jamais sauvegarde. */
	public static final EntityType<SanglierTrait> sanglier = sanglier();

	private static EntityType<SanglierTrait> sanglier() {
		EntityType<SanglierTrait> t = EntityType.Builder.<SanglierTrait>create(SanglierTrait::new, EntityClassification.MISC).setTrackingRange(96).setUpdateInterval(3)
				.setShouldReceiveVelocityUpdates(true).disableSerialization().size(1.3F, 1.5F).build("sanglier_trait");
		t.setRegistryName("sanglier_trait");
		return t;
	}

	public static net.minecraft.block.Block reverbere, boite, borne, pancarte;
	public static net.minecraft.tileentity.TileEntityType<Pancarte.TE> pancarteTE;
	public static net.minecraft.tileentity.TileEntityType<BoiteRelais.TE> boiteTE;
	public static net.minecraft.inventory.container.ContainerType<BoiteRelais.Menu> boiteMenu;

	public VillageModule(Lemopemodv2ModElements instance) {
		super(instance, 9760);
		boiteMenu = net.mcreator.lemopemod.ui.LemopeMenu.register("boite_relais_menu", BoiteRelais.Menu::new);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> reverbere = new Reverbere());
		elements.items.add(() -> new Reverbere.Objet(reverbere));
		elements.blocks.add(() -> boite = new BoiteRelais());
		elements.items.add(() -> new BoiteRelais.Objet(boite, "À poser dans ta cité.", "Le Lièvre du relais y apporte ce que tu demandes,", "et emporte le reste à l'entrepôt."));
		elements.blocks.add(() -> borne = new BorneRelais());
		elements.items.add(() -> new BoiteRelais.Objet(borne, "À poser où tu veux : ton relais t'y emmène,", "et t'en ramène, pour quelques pièces.", "Renomme-la à l'enclume pour lui donner un nom."));
		elements.blocks.add(() -> pancarte = new Pancarte()); // pas d'objet : la cite la pose elle-meme
		for (String n : new String[]{"veuve", "argiope", "fantome"}) {
			net.minecraft.block.Block[] t = new net.minecraft.block.Block[1];
			elements.blocks.add(() -> t[0] = new Tenture("tenture_" + n));
			elements.items.add(() -> new BoiteRelais.Objet(t[0], "Se pose contre un mur.", "L'une sous l'autre, elles n'en font qu'une."));
		}
		elements.entities.add(() -> habitant);
		elements.entities.add(() -> bete);
		elements.entities.add(() -> sanglier);
		// un oeuf pour regarder les Aubains en creatif (voir HabitantEntity, « en vitrine »)
		elements.items.add(() -> new SpawnEggItem(habitant, 0x2E5A3C, 0xE0A83C, new Item.Properties().group(Onglets.AVENTURE)).setRegistryName("habitant_spawn_egg"));
	}

	private static class Attributs {
		@SubscribeEvent
		public void coffres(net.minecraftforge.event.RegistryEvent.Register<net.minecraft.tileentity.TileEntityType<?>> event) {
			boiteTE = net.minecraft.tileentity.TileEntityType.Builder.create(BoiteRelais.TE::new, boite).build(null);
			boiteTE.setRegistryName("boite_relais");
			event.getRegistry().register(boiteTE);
			pancarteTE = net.minecraft.tileentity.TileEntityType.Builder.create(Pancarte.TE::new, pancarte).build(null);
			pancarteTE.setRegistryName("pancarte_cite");
			event.getRegistry().register(pancarteTE);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(habitant, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.5).createMutableAttribute(Attributes.MAX_HEALTH, 20)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 64).create());
			event.put(sanglier, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.25).createMutableAttribute(Attributes.MAX_HEALTH, 60)
					.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1).createMutableAttribute(Attributes.FOLLOW_RANGE, 48).create());
			event.put(bete, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.25).createMutableAttribute(Attributes.MAX_HEALTH, 70)
					.createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1).createMutableAttribute(Attributes.FOLLOW_RANGE, 48).create());
		}
	}
}
