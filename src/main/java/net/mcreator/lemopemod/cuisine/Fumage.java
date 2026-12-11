package net.mcreator.lemopemod.cuisine;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.Food;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.ITooltipFlag;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;
import java.util.HashMap;

/** Le fumage : quel aliment donne quel aliment fume, et le petit bonus du bois brule (garde dans l'objet). */
public final class Fumage {
	private Fumage() {
	}

	private static Map<Item, Item> TABLE;

	private static Item it(String id) {
		return ForgeRegistries.ITEMS.getValue(new ResourceLocation(id.contains(":") ? id : "lemopemodv2:" + id));
	}

	private static void ajout(Map<Item, Item> m, String cru, String fume) {
		Item a = it(cru), b = it(fume);
		if (a != null && b != null && a != Items.AIR && b != Items.AIR)
			m.put(a, b);
	}

	/** L'aliment fume que donne cet aliment cru, ou null. */
	public static Item fume(Item cru) {
		if (TABLE == null) {
			Map<Item, Item> m = new HashMap<>();
			ajout(m, "minecraft:porkchop", "jambon_fume");
			ajout(m, "minecraft:salmon", "saumon_fume");
			ajout(m, "minecraft:cod", "poisson_fume");
			ajout(m, "minecraft:mutton", "saucisse_fumee");
			ajout(m, "minecraft:rabbit", "saucisse_fumee");
			ajout(m, "minecraft:chicken", "poulet_fume");
			ajout(m, "minecraft:beef", "boeuf_fume");
			ajout(m, "viande_dragon", "viande_dragon_fumee");
			for (Champignon c : Champignon.values())
				if (c.cultivable())
					ajout(m, c.id, "champignons_fumes");
			for (String f : new String[]{"fromage_frais", "tomme", "fromage_brebis"})
				ajout(m, f, "fromage_fume");
			TABLE = m;
		}
		return TABLE.get(cru);
	}

	public static boolean estFume(ItemStack s) {
		return s.getItem() instanceof FumeItem;
	}

	public static void marquer(ItemStack s, String essence) {
		String b = bonus(essence);
		if (b != null)
			s.getOrCreateTag().putString("bois", b);
	}

	/** cerisier, cocotier, noir, ou null pour un bois sans bonus. */
	private static String bonus(String essence) {
		if (essence.contains("cerisier"))
			return "cerisier";
		if (essence.contains("cocotier"))
			return "cocotier";
		if (essence.contains("blackdeath"))
			return "noir";
		return null;
	}

	/** Un aliment fume : se garde (ne pourrit pas) et garde le bonus du bois. */
	public static class FumeItem extends Item {
		public FumeItem(String nom, Item.Properties p) {
			super(p);
			setRegistryName(nom);
		}

		@Override
		public ItemStack onItemUseFinish(ItemStack s, World w, LivingEntity e) {
			if (!w.isRemote && s.hasTag()) {
				String b = s.getTag().getString("bois");
				if ("cerisier".equals(b))
					e.addPotionEffect(new EffectInstance(Effects.REGENERATION, 120, 0));
				else if ("cocotier".equals(b))
					e.addPotionEffect(new EffectInstance(Effects.WATER_BREATHING, 1200, 0));
				else if ("noir".equals(b)) {
					e.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 600, 0));
					e.addPotionEffect(new EffectInstance(Effects.NAUSEA, 100, 0));
				}
			}
			return super.onItemUseFinish(s, w, e);
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			String b = s.hasTag() ? s.getTag().getString("bois") : "";
			if ("cerisier".equals(b))
				t.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Fumé au cerisier : Régénération courte"));
			else if ("cocotier".equals(b))
				t.add(new StringTextComponent(TextFormatting.AQUA + "Fumé au cocotier : Respiration (1 min)"));
			else if ("noir".equals(b))
				t.add(new StringTextComponent(TextFormatting.DARK_PURPLE + "Fumé au bois noir : Résistance, petite nausée"));
			t.add(new StringTextComponent(TextFormatting.GRAY + "Fumé : ne pourrit pas"));
		}
	}

	static Food f(int faim, float sat) {
		return new Food.Builder().hunger(faim).saturation(sat).build();
	}
}
