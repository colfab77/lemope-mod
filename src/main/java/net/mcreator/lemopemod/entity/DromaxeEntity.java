package net.mcreator.lemopemod.entity;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.World;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.itemgroup.DragonsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Dromaxe : le « chocobo du desert », une fleche de 5 blocs ; apprivoisable, selle de course, longues pointes de vitesse (pas de zone d apparition : oeuf de creatif). */
@Lemopemodv2ModElements.ModElement.Tag
public class DromaxeEntity extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<CustomEntity>create(CustomEntity::new, EntityClassification.MONSTER)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).size(1.3f, 1.6f)).build("dromaxe").setRegistryName("dromaxe");

	public DromaxeEntity(Lemopemodv2ModElements instance) {
		super(instance, 9321);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
		elements.items.add(() -> new SpawnEggItem(entity, 0xD0B076, 0xB25434, new Item.Properties().group(DragonsItemGroup.tab))
				.setRegistryName("dromaxe_spawn_egg"));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
	}

	private static class EntityAttributesRegisterHandler {
		@SubscribeEvent
		public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
			event.put(entity, MontureTribu.attributs(0.36, 36, 2, 5).create());
		}
	}

	public static class CustomEntity extends MontureTribu.Course {
		public CustomEntity(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		@Override
		protected double siege() {
			return 1.12D;
		}
	}
}
