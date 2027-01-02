package net.mcreator.lemopemod.equilibre;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;

import javax.annotation.Nullable;

import java.util.UUID;

/**
 * L'echelle des armures, reglee a un seul endroit, du premier metal a l'oricron. Minecraft plafonne les points d'armure : une armure plus
 * avancee donne donc surtout des coeurs (chaque piece en porte un quart, l'infobulle les montre) et, la tenue complete, une garde
 * (part des degats enlevee apres l'armure). Cela vaut pour tous ceux qui les portent : joueurs, gardes, habitants.
 */
@Mod.EventBusSubscriber
public final class Armures {
	/** prefixe de l'identifiant, coeurs de la tenue complete, garde de la tenue complete. */
	public enum Serie {
		// avant la dimension et chez les tortues
		BRONZE("bronze", 2, 0),
		SAMOURAI("samourai_tortue_", 2, 0),
		// Valse Macabre
		OS("armuresquelettiquedebase_", 2, 0),
		FAUCHEUR("armure_faucheur_", 2, 0),
		NECROMANCIEN("robenecromancien_", 4, 0),
		BRISEUR("armure_briseur_", 4, 0),
		PORTE_SERMENT("armure_porte_serment_", 4, 0), // sa resistance est deja son pouvoir
		SQUELETTIQUE("armuresquelette_", 4, 0.05F),
		MAUDIT("armure_maudit_", 4, 0.05F),
		GUERRIER("armureguerriernecomancien_", 6, 0.10F),
		ROI("armureroidessquelette_", 6, 0.20F),
		// neiges
		GIVRELITHE("givrelithearmure_armor_", 8, 0.25F),
		// fin du jeu : le stade maximum
		ORICRON("armure_oricron_", 12, 0.50F);

		private final String prefixe;
		public final int coeurs;
		public final float garde;

		Serie(String prefixe, int coeurs, float garde) {
			this.prefixe = prefixe;
			this.coeurs = coeurs;
			this.garde = garde;
		}
	}

	private static final String VIE = "lemope_vie", ANCIENS = "lemope_armures_v2";
	private static final Effect[] CACHES = {Effects.HEALTH_BOOST, Effects.ABSORPTION, Effects.RESISTANCE, Effects.REGENERATION};

	private Armures() {
	}

	@Nullable
	public static Serie serie(ItemStack pile) {
		Item i = pile.getItem();
		ResourceLocation id = i instanceof ArmorItem ? i.getRegistryName() : null;
		if (id == null || !"lemopemodv2".equals(id.getNamespace()))
			return null;
		String n = id.getPath();
		if (n.endsWith("_bronze"))
			return Serie.BRONZE;
		for (Serie s : Serie.values())
			if (n.startsWith(s.prefixe))
				return s;
		return null;
	}

	/** La serie des quatre pieces portees, ou null si la tenue n'est pas complete. */
	@Nullable
	public static Serie complete(LivingEntity e) {
		Serie s = serie(e.getItemStackFromSlot(EquipmentSlotType.HEAD));
		if (s == null)
			return null;
		return serie(e.getItemStackFromSlot(EquipmentSlotType.CHEST)) == s && serie(e.getItemStackFromSlot(EquipmentSlotType.LEGS)) == s
				&& serie(e.getItemStackFromSlot(EquipmentSlotType.FEET)) == s ? s : null;
	}

	// ------------------------------------------------------------------ coeurs
	@SubscribeEvent
	public static void coeurs(ItemAttributeModifierEvent event) {
		ItemStack pile = event.getItemStack();
		if (!(pile.getItem() instanceof ArmorItem) || ((ArmorItem) pile.getItem()).getEquipmentSlot() != event.getSlotType())
			return;
		Serie s = serie(pile);
		if (s != null) // un identifiant par place : sinon les pieces se remplaceraient au lieu de s'ajouter
			event.addModifier(Attributes.MAX_HEALTH, new AttributeModifier(new UUID(0x41524D555245L, event.getSlotType().getIndex()), "Armure lemope",
					s.coeurs / 2.0, AttributeModifier.Operation.ADDITION));
	}

	@SubscribeEvent
	public static void suivre(TickEvent.PlayerTickEvent event) {
		PlayerEntity p = event.player;
		if (event.phase != TickEvent.Phase.END || p.world.isRemote || p.ticksExisted % 10 != 0 || !p.isAlive())
			return;
		CompoundNBT memoire = p.getPersistentData();
		if (!memoire.getBoolean(ANCIENS)) {
			// avant le 2 janvier 2027, ces armures donnaient des potions presque sans fin
			memoire.putBoolean(ANCIENS, true);
			for (Effect f : CACHES) {
				EffectInstance i = p.getActivePotionEffect(f);
				if (i != null && i.getDuration() > 20000)
					p.removePotionEffect(f);
			}
		}
		// a la connexion, Minecraft relit la vie avant d'avoir remis les armures : on rend les coeurs perdus
		if (p.ticksExisted == 10 && memoire.getFloat(VIE) > p.getHealth())
			p.setHealth(Math.min(memoire.getFloat(VIE), p.getMaxHealth()));
		if (p.getHealth() > p.getMaxHealth())
			p.setHealth(p.getMaxHealth());
		memoire.putFloat(VIE, p.getHealth());
	}

	// ------------------------------------------------------------------ garde
	/** Apres l'armure, et apres ce que les boss font toujours passer (Puissance). Les monstres n'en profitent pas. */
	@SubscribeEvent(priority = EventPriority.LOW)
	public static void garde(LivingDamageEvent event) {
		LivingEntity e = event.getEntityLiving();
		DamageSource source = event.getSource();
		if (e.world.isRemote || e instanceof IMob || source.isDamageAbsolute() || source == DamageSource.OUT_OF_WORLD || source.canHarmInCreative())
			return;
		Serie s = complete(e);
		if (s != null && s.garde > 0)
			event.setAmount(event.getAmount() * (1 - s.garde));
	}

	@Mod.EventBusSubscriber(value = Dist.CLIENT)
	public static final class Infobulle {
		private Infobulle() {
		}

		@SubscribeEvent
		public static void lignes(ItemTooltipEvent event) {
			Serie s = serie(event.getItemStack());
			if (s == null)
				return;
			String t = s.coeurs + " cœurs en plus" + (s.garde > 0 ? ", dégâts reçus -" + Math.round(s.garde * 100) + " %" : "");
			event.getToolTip().add(Math.min(1, event.getToolTip().size()), new StringTextComponent(TextFormatting.GOLD + "Armure complète : " + t));
		}
	}
}
