package net.mcreator.lemopemod.legendes;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.itemgroup.MajbiomeItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Les dragons legendaires (crees de zero) : pour l'instant le Dragon de Feu.
 * Pas d'apparition naturelle : on les fait venir avec leur oeuf d'apparition (creatif).
 * Modeles, textures et animations : outils/dragons/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class DragonsLegendaires extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<DragonFeu> dragon_feu = EntityType.Builder.<DragonFeu>create(DragonFeu::new, EntityClassification.CREATURE)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(1).immuneToFire().size(5.0F, 6.0F).build("dragon_feu");
	static {
		dragon_feu.setRegistryName("dragon_feu");
	}

	public DragonsLegendaires(Lemopemodv2ModElements instance) {
		super(instance, 9500);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> dragon_feu);
		elements.items.add(() -> new SpawnEggItem(dragon_feu, 0x3A1618, 0xFF8A1E, new Item.Properties().group(MajbiomeItemGroup.tab))
				.setRegistryName("dragon_feu_spawn_egg"));
	}

	private static class Attributs {
		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(dragon_feu, MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, 0.3)
					.createMutableAttribute(Attributes.MAX_HEALTH, 400).createMutableAttribute(Attributes.ARMOR, 14)
					.createMutableAttribute(Attributes.ARMOR_TOUGHNESS, 6).createMutableAttribute(Attributes.ATTACK_DAMAGE, 18)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 40).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
		}
	}
}
