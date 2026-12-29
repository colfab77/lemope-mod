package net.mcreator.lemopemod.village;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ArmorItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;

import java.util.Random;

/** Ce qu'un habitant a de plus quand il part a l'aventure : sa classe, ses cinq forces, son niveau et son equipement. */
public class Aventurier {
	public static final String[] STATS = {"Force", "Agilité", "Magie", "Endurance", "Chance"};
	public static final int NIVEAU_MAX = 10;

	/** Les classes, avec leurs forces de depart (dans l'ordre de STATS) et celle qui grandit le plus. */
	public enum Classe {
		GUERRIER("Lame", 0, 7, 4, 1, 5, 3), GARDIEN("Bouclier", 3, 5, 2, 1, 8, 3), ARCHER("Arc", 1, 3, 7, 2, 3, 5), MAGE("Magie", 2, 1, 3, 8, 2, 4), //
		SOIGNEUR("Soin", 2, 2, 3, 6, 4, 5), ECLAIREUR("Piste", 4, 3, 6, 2, 3, 7);

		/** Dit par son art, pour convenir a tout le monde. */
		public final String titre;
		final int principale;
		private final int[] base;

		Classe(String titre, int principale, int... base) {
			this.titre = titre;
			this.principale = principale;
			this.base = base;
		}
	}

	public Classe classe = Classe.GUERRIER;
	public final int[] stats = new int[STATS.length];
	public int niveau = 1, xp, reussies;
	/** La mission en cours (0 : aucune), et jusqu'a quand il se remet d'une blessure (heure du monde). */
	public int mission;
	public long repos;
	public ItemStack arme = ItemStack.EMPTY, armure = ItemStack.EMPTY;
	/** Tant qu'il n'est que de passage a la taverne : combien de jours il reste encore. */
	public int jours;

	static Aventurier nouveau(Random r, int niveau) {
		Aventurier a = new Aventurier();
		a.classe = Classe.values()[r.nextInt(Classe.values().length)];
		for (int i = 0; i < a.stats.length; i++)
			a.stats[i] = Math.max(1, a.classe.base[i] + r.nextInt(3) - 1);
		while (a.niveau < niveau)
			a.monter(r);
		return a;
	}

	private void monter(Random r) {
		niveau++;
		stats[classe.principale]++;
		stats[r.nextInt(stats.length)]++;
	}

	/** Ce qu'il faut d'experience pour passer au niveau suivant. */
	public int seuil() {
		return 20 + 20 * niveau;
	}

	/** Vrai s'il monte de niveau. */
	boolean apprendre(Random r, int n) {
		if (niveau >= NIVEAU_MAX)
			return false;
		xp += n;
		boolean monte = false;
		while (niveau < NIVEAU_MAX && xp >= seuil()) {
			xp -= seuil();
			monter(r);
			monte = true;
		}
		return monte;
	}

	/** Le prix de son engagement, en pieces de cuivre. */
	public int prix() {
		return 20 + 18 * (niveau - 1);
	}

	/** Une force, equipement compris. */
	public float stat(int i) {
		float n = stats[i];
		if (i == classe.principale)
			n += Math.min(6, degats(arme, classe) / 2.5F);
		if (i == 3)
			n += Math.min(5, protection(armure) / 2);
		return n;
	}

	/** Ce que vaut cette arme pour cette classe : un arc ne sert qu'a l'archer, qui le prefere a une epee. */
	static float degats(ItemStack s, Classe c) {
		if (s.isEmpty())
			return 0;
		if (s.getItem() instanceof BowItem || s.getItem() instanceof CrossbowItem)
			return c == Classe.ARCHER ? 9 : 0;
		float n = 0;
		for (AttributeModifier m : s.getAttributeModifiers(EquipmentSlotType.MAINHAND).get(Attributes.ATTACK_DAMAGE))
			n += m.getOperation() == AttributeModifier.Operation.ADDITION ? m.getAmount() : 0;
		return c == Classe.ARCHER ? n / 2 : n;
	}

	static float protection(ItemStack s) {
		if (!(s.getItem() instanceof ArmorItem) || ((ArmorItem) s.getItem()).getEquipmentSlot() != EquipmentSlotType.CHEST)
			return 0;
		float n = ((ArmorItem) s.getItem()).getDamageReduceAmount();
		for (AttributeModifier m : s.getAttributeModifiers(EquipmentSlotType.CHEST).get(Attributes.ARMOR_TOUGHNESS))
			n += m.getAmount();
		return n;
	}

	CompoundNBT ecrire() {
		CompoundNBT t = new CompoundNBT();
		t.putString("classe", classe.name());
		t.putIntArray("stats", stats);
		t.putInt("niveau", niveau);
		t.putInt("xp", xp);
		t.putInt("reussies", reussies);
		t.putInt("mission", mission);
		t.putLong("repos", repos);
		t.putInt("jours", jours);
		if (!arme.isEmpty())
			t.put("arme", arme.write(new CompoundNBT()));
		if (!armure.isEmpty())
			t.put("armure", armure.write(new CompoundNBT()));
		return t;
	}

	static Aventurier lire(CompoundNBT t) {
		Aventurier a = new Aventurier();
		for (Classe c : Classe.values())
			if (c.name().equals(t.getString("classe")))
				a.classe = c;
		int[] s = t.getIntArray("stats");
		for (int i = 0; i < a.stats.length; i++)
			a.stats[i] = i < s.length ? s[i] : a.classe.base[i];
		a.niveau = Math.max(1, t.getInt("niveau"));
		a.xp = t.getInt("xp");
		a.reussies = t.getInt("reussies");
		a.mission = t.getInt("mission");
		a.repos = t.getLong("repos");
		a.jours = t.getInt("jours");
		a.arme = ItemStack.read(t.getCompound("arme"));
		a.armure = ItemStack.read(t.getCompound("armure"));
		return a;
	}
}
