package net.mcreator.lemopemod.porcin;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.Item;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;

import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.itemgroup.ClanPorcinItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Clan porcin, version 2 : les Hures, plus monstrueuses (orc / ogre a tete de verrat), a cote de la v1 pour comparer.
 * Troupes : brute, traqueur, sorcier (feu), tambour de guerre, massacreur, Seigneur Hure.
 * Betes : verrat monstre, mammouth de guerre a double defense et structure de guerre.
 * Modeles : outils/porcins/hure.py, verrat.py, mammouth.py (python3 outils/porcins/fabriquer.py v2).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class PorcinsV2 extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<PorcinEntity.Guerrier> brute = type("hure_brute",
			(t, w) -> new PorcinEntity.Guerrier(t, w, 3.3, "attack_marteau", 0), 1.4F, 3.0F);
	public static final EntityType<PorcinEntity.Lanceur> traqueur = type("hure_traqueur", PorcinEntity.Lanceur::new, 1.2F, 2.8F);
	public static final EntityType<SorcierFeu> sorcier = type("hure_sorcier", SorcierFeu::new, 1.2F, 2.7F);
	public static final EntityType<PorcinEntity.Sonneur> tambour = type("hure_tambour", PorcinEntity.Sonneur::new, 1.3F, 2.9F);
	public static final EntityType<PorcinEntity.Guerrier> massacreur = type("hure_massacreur",
			(t, w) -> new PorcinEntity.Guerrier(t, w, 3.6, "attack_marteau", 3), 1.6F, 3.4F);
	public static final EntityType<PorcinEntity.Guerrier> seigneur = type("hure_seigneur",
			(t, w) -> new PorcinEntity.Guerrier(t, w, 3.8, "attack_marteau", 2), 1.9F, 3.8F);

	public static final EntityType<VerratMonstre> verrat = type("verrat_monstre", VerratMonstre::new, 2.6F, 3.0F);
	public static final EntityType<MammouthGuerre> mammouth = type("mammouth_guerre", MammouthGuerre::new, 4.2F, 5.6F);

	private static <T extends MonsterEntity> EntityType<T> type(String nom, EntityType.IFactory<T> f, float l, float h) {
		EntityType<T> t = EntityType.Builder.create(f, EntityClassification.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80)
				.setUpdateInterval(3).size(l, h).build(nom);
		t.setRegistryName(nom);
		return t;
	}

	public PorcinsV2(Lemopemodv2ModElements instance) {
		super(instance, 9371);
		FMLJavaModLoadingContext.get().getModEventBus().register(new Attributs());
	}

	@Override
	public void initElements() {
		ajouter(brute, "hure_brute", 0xB2806E, 0x48484A);
		ajouter(traqueur, "hure_traqueur", 0xB2806E, 0x2C221E);
		ajouter(sorcier, "hure_sorcier", 0xB2806E, 0xFF8228);
		ajouter(tambour, "hure_tambour", 0xB2806E, 0x6E1C16);
		ajouter(massacreur, "hure_massacreur", 0x48484A, 0xB2806E);
		ajouter(seigneur, "hure_seigneur", 0x2C221E, 0xE6D8B4);
		ajouter(verrat, "verrat_monstre", 0x805840, 0xE8DCBC);
		ajouter(mammouth, "mammouth_guerre", 0x684630, 0xB02E24);
	}

	private void ajouter(EntityType<?> t, String nom, int c1, int c2) {
		elements.entities.add(() -> t);
		elements.items.add(() -> new SpawnEggItem(t, c1, c2, new Item.Properties().group(ClanPorcinItemGroup.tab)).setRegistryName(nom + "_spawn_egg"));
	}

	private static class Attributs {
		private static AttributeModifierMap.MutableAttribute base(double vitesse, double vie, double armure, double degats) {
			return MobEntity.func_233666_p_().createMutableAttribute(Attributes.MOVEMENT_SPEED, vitesse).createMutableAttribute(Attributes.MAX_HEALTH, vie)
					.createMutableAttribute(Attributes.ARMOR, armure).createMutableAttribute(Attributes.ATTACK_DAMAGE, degats)
					.createMutableAttribute(Attributes.FOLLOW_RANGE, 22);
		}

		@SubscribeEvent
		public void attributs(EntityAttributeCreationEvent event) {
			event.put(brute, base(0.27, 80, 8, 14).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.7).create());
			event.put(traqueur, base(0.29, 56, 5, 7).createMutableAttribute(Attributes.FOLLOW_RANGE, 30).create());
			event.put(sorcier, base(0.25, 50, 4, 5).create());
			event.put(tambour, base(0.26, 70, 7, 10).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.6).create());
			event.put(massacreur, base(0.23, 190, 18, 18).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.95).create());
			event.put(seigneur, base(0.22, 380, 16, 24).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
			event.put(verrat, MontureTribu.attributs(0.28, 130, 10, 13).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 0.9).create());
			event.put(mammouth, MontureTribu.attributs(0.19, 340, 14, 22).createMutableAttribute(Attributes.KNOCKBACK_RESISTANCE, 1.0).create());
		}
	}

	// ================================================================== sorcier Hure : le feu au lieu du givre
	public static class SorcierFeu extends PorcinEntity.Chaman {
		SorcierFeu(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
		}

		/** Une gerbe de braises : brule la cible, et les siens autour reprennent des forces. */
		@Override
		public void attackEntityWithRangedAttack(LivingEntity cible, float distance) {
			this.world.setEntityState(this, ANIM_SORT);
			cible.setFire(4);
			cible.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 6.0F);
			if (this.world instanceof ServerWorld) {
				((ServerWorld) this.world).spawnParticle(ParticleTypes.FLAME, cible.getPosX(), cible.getPosYHeight(0.5), cible.getPosZ(), 30, 0.4, 0.6, 0.4, 0.05);
				((ServerWorld) this.world).spawnParticle(ParticleTypes.LARGE_SMOKE, cible.getPosX(), cible.getPosYHeight(0.7), cible.getPosZ(), 8, 0.3, 0.4, 0.3,
						0.02);
			}
			for (PorcinEntity f : this.world.getEntitiesWithinAABB(PorcinEntity.class, this.getBoundingBox().grow(10, 4, 10), f -> f.memeCamp(this)))
				f.heal(3.0F);
			this.world.playSound(null, this.getPosition(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.HOSTILE, 1F, 0.6F);
		}
	}

	// ================================================================== verrat monstre
	public static class VerratMonstre extends PorcinBetes.SanglierGuerre {
		public VerratMonstre(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.stepHeight = 1.4F;
		}

		@Override
		protected String nomEspece() {
			return "verrat monstre";
		}

		@Override
		public String nomFamilier() {
			return "Ton verrat monstre";
		}

		@Override
		protected double siege() {
			return 2.55D;
		}
	}

	// ================================================================== mammouth de guerre
	public static class MammouthGuerre extends PorcinBetes.Mastodonte {
		public MammouthGuerre(EntityType<? extends MonsterEntity> type, World world) {
			super(type, world);
			this.stepHeight = 1.8F;
		}

		@Override
		protected String nomEspece() {
			return "mammouth de guerre";
		}

		@Override
		public String nomFamilier() {
			return "Ton mammouth de guerre";
		}

		@Override
		protected String conseilApprivoise() {
			return "Selle en main pour lui poser sa structure de guerre (3 places), puis clic droit pour y monter. Coffre en main pour la cargaison.";
		}

		@Override
		protected double siege() {
			return 5.7D;
		}
	}
}
