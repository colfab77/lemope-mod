"""Ecrit les fiches Java des 8 creatures Belbe / Wylkroms (a lancer apres modification : python3 outils/belbe/generer_java.py)."""
import os
import commun

GAB = '''package net.mcreator.lemopemod.entity;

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
import net.mcreator.lemopemod.itemgroup.@TAB@ItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** @DOC@ */
@Lemopemodv2ModElements.ModElement.Tag
public class @CLASSE@ extends Lemopemodv2ModElements.ModElement {
	public static EntityType entity = (EntityType.Builder.<CustomEntity>create(CustomEntity::new, EntityClassification.MONSTER)
			.setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).size(@L@f, @H@f)).build("@NOM@").setRegistryName("@NOM@");

	public @CLASSE@(Lemopemodv2ModElements instance) {
		super(instance, @ID@);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EntityAttributesRegisterHandler());
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> entity);
		elements.items.add(() -> new SpawnEggItem(entity, @C1@, @C2@, new Item.Properties().group(@TAB@ItemGroup.tab))
				.setRegistryName("@NOM@_spawn_egg"));
	}
@SPAWN@
	private static class EntityAttributesRegisterHandler {
		@SubscribeEvent
		public void onEntityAttributeCreation(EntityAttributeCreationEvent event) {
			event.put(entity, MontureTribu.attributs(@ATTR@).create());
		}
	}

	public static class CustomEntity extends @BASE@ {
		public CustomEntity(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}
@SIEGE@	}
}
'''
SPAWN_BIOME = '''
	@SubscribeEvent
	public void addFeatureToBiomes(BiomeLoadingEvent event) {
		if (!new ResourceLocation("lemopemodv2:@BIOME@").equals(event.getName()))
			return;
		event.getSpawns().getSpawner(EntityClassification.MONSTER).add(new MobSpawnInfo.Spawners(entity, @POIDS@, @MIN@, @MAX@));
	}

	@Override
	public void init(FMLCommonSetupEvent event) {
		EntitySpawnPlacementRegistry.register(entity, EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
				MonsterEntity::canMonsterSpawn);
	}
'''
SPAWN_AUCUN = '''
	@Override
	public void init(FMLCommonSetupEvent event) {
	}
'''
SIEGE = '''
		@Override
		protected double siege() {
			return 1.16D;
		}
'''
B = dict(L=1.3, H=2.1)
BC = dict(L=1.3, H=3.0)
W_ = dict(L=1.5, H=1.6)
WC = dict(L=1.5, H=2.6)
FICHES = [
    dict(CLASSE='MonturesquelettiquenonsquelettiqueEntity', NOM='monturesquelettiquenonsquelettique', ID=14, TAB='Tributdestortuetabs',
         DOC="Le Belbe bleu (oeufs de la tribu des tortues) : oiseau coureur sauvage, apprivoisable, selle, petits coffres. Voir rat/MontureTribu.",
         C1='0x9E8FBD', C2='0xF0622C', ATTR='0.30, 40, 2, 6', BASE='MontureTribu', spawn=('sanctuaire_verdoyant', 3, 1, 1), siege=True, **B),
    dict(CLASSE='MonturesquelletiqueEntity', NOM='monturesquelletique', ID=259, TAB='Squelettetabs',
         DOC="Monture squelettique du necromancien : un Belbe au pelage d'os, toujours selle, que tout le monde peut monter.",
         C1='-3355444', C2='-16724788', ATTR='0.34, 30, 0, 0', BASE='MontureTribu.Os', spawn=None, siege=True, **B),
    dict(CLASSE='ChevaliersquelettiqueEntity', NOM='chevaliersquelettique', ID=347, TAB='Squelettetabs',
         DOC="Chevalier squelettique : un cavalier d'os sur un Belbe squelettique (un seul modele).",
         C1='-1', C2='-1', ATTR='0.40, 25, 2, 5', BASE='MontureTribu.Cavalier', spawn=('valse_macabre', 17, 2, 4), siege=False, **BC),
    dict(CLASSE='BelbeLancierEntity', NOM='belbe_tortue_lancier', ID=9301, TAB='Tributdestortuetabs',
         DOC="Tortue guerriere a lance sur un Belbe : rare, pacifique tant que la tribu n'est pas provoquee.",
         C1='0x1A9634', C2='0xCE4E16', ATTR='0.30, 40, 5, 7', BASE='MontureTribu.Lancier', spawn=('sanctuaire_verdoyant', 1, 1, 1), siege=False, **BC),
    dict(CLASSE='WylkromsEntity', NOM='wylkroms', ID=9311, TAB='Tributdestortuetabs',
         DOC="Le Wylkroms : sorte de petit dragon quadrupede, apprivoisable, selle, petits coffres (pas de zone d'apparition : oeuf de creatif). Voir rat/MontureTribu.",
         C1='0x6278C4', C2='0xEE682C', ATTR='0.30, 40, 2, 6', BASE='MontureTribu', spawn=None, siege=False, **W_),
    dict(CLASSE='WylkromsSquelettiqueEntity', NOM='wylkroms_squelettique', ID=9312, TAB='Squelettetabs',
         DOC="Wylkroms squelettique : pelage d'os, toujours selle, que tout le monde peut monter.",
         C1='-3355444', C2='-16724788', ATTR='0.34, 30, 0, 0', BASE='MontureTribu.Os', spawn=None, siege=False, **W_),
    dict(CLASSE='ChevalierWylkromsEntity', NOM='chevalier_wylkroms', ID=9313, TAB='Squelettetabs',
         DOC="Chevalier squelettique sur un Wylkroms d'os (un seul modele).",
         C1='-1', C2='-1', ATTR='0.40, 25, 2, 5', BASE='MontureTribu.Cavalier', spawn=None, siege=False, **WC),
    dict(CLASSE='WylkromsLancierEntity', NOM='wylkroms_tortue_lancier', ID=9314, TAB='Tributdestortuetabs',
         DOC="Tortue lanciere sur un Wylkroms : pacifique tant que la tribu n'est pas provoquee.",
         C1='0x56863F', C2='0xC49634', ATTR='0.30, 40, 5, 7', BASE='MontureTribu.Lancier', spawn=None, siege=False, L=1.5, H=2.9),
]


def main():
    dossier = os.path.join(commun.RACINE, 'src/main/java/net/mcreator/lemopemod/entity')
    for f in FICHES:
        s = GAB
        sp = f['spawn']
        if sp:
            s = s.replace('@SPAWN@', SPAWN_BIOME.replace('@BIOME@', sp[0]).replace('@POIDS@', str(sp[1])).replace('@MIN@', str(sp[2])).replace('@MAX@', str(sp[3])))
        else:
            s = s.replace('@SPAWN@', SPAWN_AUCUN)
        s = s.replace('@SIEGE@', SIEGE if f['siege'] else '')
        for k in ('CLASSE', 'NOM', 'ID', 'TAB', 'DOC', 'C1', 'C2', 'ATTR', 'BASE', 'L', 'H'):
            s = s.replace('@%s@' % k, str(f[k]))
        open(os.path.join(dossier, f['CLASSE'] + '.java'), 'w').write(s)
        print(f['CLASSE'])


if __name__ == '__main__':
    main()
