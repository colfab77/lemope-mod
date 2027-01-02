package net.mcreator.lemopemod.village;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.ArmorItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.enchantment.EnchantmentHelper;

/**
 * Ce qu'un garde a de plus que les autres habitants : son niveau et sa tenue. Ce que le joueur lui donne passe avant ce que la tour lui prete.
 * Il garde son niveau s'il change de metier ; ses affaires, elles, retournent a la tour (voir Gardes).
 */
public class Garde {
	public static final int NIVEAU_MAX = 20, ARME = 0;
	/** A partir de ce niveau, son coup touche aussi les ennemis colles a sa cible. */
	public static final int BALAYAGE = 10;
	public static final EquipmentSlotType[] PLACES = {EquipmentSlotType.MAINHAND, EquipmentSlotType.HEAD, EquipmentSlotType.CHEST, EquipmentSlotType.LEGS, EquipmentSlotType.FEET};
	public static final String[] NOMS = {"Arme", "Casque", "Plastron", "Jambières", "Bottes"};
	/** Ce que la tour prete, niveau par niveau. */
	private static final Item[][] PRET = {{Items.STONE_SWORD, Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS},
			{Items.IRON_SWORD, Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS},
			{Items.IRON_SWORD, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS},
			{Items.DIAMOND_SWORD, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS},
			{Items.DIAMOND_SWORD, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS}};

	public int niveau = 1, xp, victoires;
	/** Ce que le joueur lui a donne, dans l'ordre de PLACES. */
	public final ItemStack[] tenue = {ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};

	public int seuil() {
		return 15 + 10 * niveau;
	}

	/** Vrai s'il monte de niveau. */
	boolean apprendre(int n) {
		int avant = niveau;
		xp += niveau >= NIVEAU_MAX ? 0 : n;
		while (niveau < NIVEAU_MAX && xp >= seuil()) {
			xp -= seuil();
			niveau++;
		}
		if (niveau >= NIVEAU_MAX)
			xp = 0;
		return niveau > avant;
	}

	public int vie() {
		return 50 + 3 * (niveau - 1);
	}

	/** Ce que la tour lui prete a cette place. */
	private static ItemStack pret(int place, int tour) {
		return new ItemStack(PRET[Math.max(1, Math.min(PRET.length, tour)) - 1][place]);
	}

	/** Ce qu'il porte vraiment a cette place. */
	public ItemStack porte(int place, int tour) {
		return tenue[place].isEmpty() ? pret(place, tour) : tenue[place];
	}

	public static boolean tire(ItemStack arme) {
		return arme.getItem() instanceof BowItem || arme.getItem() instanceof CrossbowItem;
	}

	/** Ce qu'un coup enleve : la tour, son arme et son niveau. */
	public float degats(int tour) {
		float d = 3 + 3 * tour;
		if (!tenue[ARME].isEmpty())
			d = Math.max(d, 3 + 2 * tour + note(tenue[ARME], ARME));
		return d + 0.4F * (niveau - 1);
	}

	/** La protection de toute sa tenue, robustesse comprise. */
	public int armure(int tour) {
		float n = 0;
		for (int i = 1; i < PLACES.length; i++)
			n += note(porte(i, tour), i);
		return Math.round(n);
	}

	/** A quelle place va cet objet (-1 : il ne sert pas a un garde). */
	public static int place(ItemStack s) {
		if (s.isEmpty())
			return -1;
		if (s.getItem() instanceof ArmorItem)
			for (int i = 1; i < PLACES.length; i++)
				if (((ArmorItem) s.getItem()).getEquipmentSlot() == PLACES[i])
					return i;
		return note(s, ARME) >= 2 ? ARME : -1;
	}

	private static float somme(ItemStack s, int place, Attribute a) {
		float n = 0;
		for (AttributeModifier m : s.getAttributeModifiers(PLACES[place]).get(a))
			n += m.getOperation() == AttributeModifier.Operation.ADDITION ? m.getAmount() : 0;
		return n;
	}

	/** Combien de gardes debutants il vaut, avec son niveau et sa tenue. */
	float valeur(int tour) {
		return Math.max(1, (float) Math.sqrt(degats(tour) * vie() * (1 + 0.04F * Math.min(25, armure(tour))) / (6 * 50 * 1.28F)));
	}

	/** Ce que vaut cet objet a cette place, enchantements compris. */
	public static float note(ItemStack s, int place) {
		if (s.isEmpty())
			return 0;
		if (place != ARME) {
			net.mcreator.lemopemod.equilibre.Armures.Serie serie = net.mcreator.lemopemod.equilibre.Armures.serie(s); // ses coeurs en plus comptent aussi
			return (serie == null ? 0 : serie.coeurs / 4F + 4 * serie.garde) + somme(s, place, Attributes.ARMOR) + somme(s, place, Attributes.ARMOR_TOUGHNESS) + 0.5F * EnchantmentHelper.getEnchantmentLevel(Enchantments.PROTECTION, s);
		}
		if (tire(s))
			return 6 + 1.5F * EnchantmentHelper.getEnchantmentLevel(Enchantments.POWER, s);
		return somme(s, ARME, Attributes.ATTACK_DAMAGE) + EnchantmentHelper.getModifierForCreature(s, CreatureAttribute.UNDEFINED);
	}

	CompoundNBT ecrire() {
		CompoundNBT t = new CompoundNBT();
		t.putInt("niveau", niveau);
		t.putInt("xp", xp);
		t.putInt("victoires", victoires);
		for (int i = 0; i < tenue.length; i++)
			if (!tenue[i].isEmpty())
				t.put("tenue" + i, tenue[i].write(new CompoundNBT()));
		return t;
	}

	static Garde lire(CompoundNBT t) {
		Garde g = new Garde();
		g.niveau = Math.max(1, Math.min(NIVEAU_MAX, t.getInt("niveau")));
		g.xp = t.getInt("xp");
		g.victoires = t.getInt("victoires");
		for (int i = 0; i < g.tenue.length; i++)
			g.tenue[i] = ItemStack.read(t.getCompound("tenue" + i));
		return g;
	}
}
