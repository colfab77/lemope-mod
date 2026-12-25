package net.mcreator.lemopemod.cuisine;

import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import net.minecraft.world.World;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.Food;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;

import net.mcreator.lemopemod.agriculture.BoissonItem;

import java.util.TreeMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * Pourriture douce (decision du 7 decembre) : un aliment frais porte par le joueur recoit sa date ; au bout de 6 jours de jeu
 * il devient « rassis » et ne nourrit plus que moitie. Il ne disparait jamais et n'empoisonne pas.
 * Ne bougent pas : aliments fumes, seches, rations, miels, boissons, et ce qui est range dans le garde-manger.
 * La date est arrondie par tranches de 3 jours pour que les aliments du meme moment s'empilent. Tous les aliments rassis portent
 * la meme date ({@link #PERDU}), et ce qu'on ramasse est date tout de suite : un aliment prend donc au plus trois sortes de piles,
 * et le bouton « Trier » reunit les piles fraiches quand cela libere une case.
 */
public class Conservation {
	public static final String DATE = "lemope_date";
	public static final int TRANCHE = 3, RASSIS_APRES = 6;
	/** La date de tout ce qui est rassis. */
	private static final long PERDU = -1000;
	private static final String[] GARDES = {"fume", "seche", "secs", "ration", "miel", "confiture", "gelee", "golden", "enchanted", "rotten", "spider_eye",
			"poisonous", "honey", "chorus", "suspicious", "pomme_doree", "elixir", "potion", "bouteil", "tomme", "bleu_cavernes", "meule", "sake", "bierre"};

	public static long jour(World w) {
		return Math.max(0, w.getDayTime() / 24000L);
	}

	/** Cet aliment peut-il devenir rassis ? */
	public static boolean perissable(ItemStack s) {
		if (s.isEmpty() || !s.getItem().isFood())
			return false;
		Item i = s.getItem();
		if (i instanceof BoissonItem || i instanceof Fumage.FumeItem)
			return false;
		ResourceLocation id = i.getRegistryName();
		if (id == null)
			return false;
		String p = id.getPath();
		for (String g : GARDES)
			if (p.contains(g))
				return false;
		return true;
	}

	/** Jours depuis la date de l'aliment, ou -1 s'il n'est pas date. */
	public static long age(ItemStack s, World w) {
		if (!s.hasTag() || !s.getTag().contains(DATE))
			return -1;
		return jour(w) - s.getTag().getLong(DATE);
	}

	public static boolean rassis(ItemStack s, World w) {
		return perissable(s) && age(s, w) >= RASSIS_APRES;
	}

	/** Remet la date a aujourd'hui (garde-manger). */
	public static void rafraichir(ItemStack s, World w) {
		if (perissable(s) && s.hasTag() && s.getTag().contains(DATE))
			s.getTag().putLong(DATE, (jour(w) / TRANCHE) * TRANCHE);
	}

	@SubscribeEvent
	public void dater(TickEvent.PlayerTickEvent e) {
		PlayerEntity j = e.player;
		if (e.phase != TickEvent.Phase.END || j.world.isRemote || j.abilities.isCreativeMode || (j.ticksExisted + j.getEntityId()) % 100 != 0)
			return;
		for (int i = 0; i < j.inventory.getSizeInventory(); i++)
			if (marquer(j.inventory.getStackInSlot(i), j.world) && i < 36)
				rejoindre(j.inventory.mainInventory, i);
	}

	/** Ramasse par terre : date avant d'entrer dans l'inventaire, pour rejoindre tout de suite la pile du meme moment. */
	@SubscribeEvent
	public void ramasser(EntityItemPickupEvent e) {
		if (!e.getPlayer().world.isRemote && !e.getPlayer().abilities.isCreativeMode)
			marquer(e.getItem().getItem(), e.getPlayer().world);
	}

	/** Date un aliment qui ne l'est pas, ou donne aux aliments rassis leur date commune. Vrai si la pile a change. */
	private static boolean marquer(ItemStack s, World w) {
		if (!perissable(s))
			return false;
		long age = age(s, w);
		if (!s.hasTag() || !s.getTag().contains(DATE))
			s.getOrCreateTag().putLong(DATE, (jour(w) / TRANCHE) * TRANCHE);
		else if (age >= RASSIS_APRES && s.getTag().getLong(DATE) != PERDU)
			s.getTag().putLong(DATE, PERDU);
		else
			return false;
		return true;
	}

	/** La pile i vient de changer de date : elle se verse dans ses semblables (la barre rapide recoit, elle ne se vide pas). */
	private static void rejoindre(List<ItemStack> inv, int i) {
		for (int k = 0; k < inv.size(); k++) {
			int de = i < 9 ? k : i, vers = i < 9 ? i : k;
			if (k == i || de < 9)
				continue;
			ItemStack a = inv.get(de), b = inv.get(vers);
			if (a.isEmpty() || b.isEmpty() || !ItemStack.areItemsEqual(a, b) || !ItemStack.areItemStackTagsEqual(a, b))
				continue;
			int n = Math.min(a.getCount(), b.getMaxStackSize() - b.getCount());
			if (n > 0) {
				b.grow(n);
				a.shrink(n);
			}
		}
	}

	private static boolean memeAliment(ItemStack a, ItemStack b) {
		if (!ItemStack.areItemsEqual(a, b))
			return false;
		ItemStack x = a.copy(), y = b.copy();
		x.getTag().remove(DATE);
		y.getTag().remove(DATE);
		return ItemStack.areItemStackTagsEqual(x, y);
	}

	/** Avant un tri : les rassis prennent leur date commune ; les frais prennent la plus ancienne des leurs, seulement si cela libere une case. */
	public static void regrouper(List<ItemStack> piles, World w) {
		List<ItemStack> frais = new ArrayList<>();
		for (ItemStack s : piles)
			if (perissable(s) && s.hasTag() && s.getTag().contains(DATE)) {
				marquer(s, w);
				if (!rassis(s, w))
					frais.add(s);
			}
		while (!frais.isEmpty()) {
			ItemStack modele = frais.get(0);
			List<ItemStack> memes = new ArrayList<>();
			Map<Long, Integer> parDate = new TreeMap<>();
			for (ItemStack s : frais)
				if (memeAliment(modele, s)) {
					memes.add(s);
					parDate.merge(s.getTag().getLong(DATE), s.getCount(), Integer::sum);
				}
			frais.removeIf(s -> memes.stream().anyMatch(m -> m == s));
			int max = modele.getMaxStackSize(), total = 0, cases = 0;
			for (int n : parDate.values()) {
				total += n;
				cases += (n + max - 1) / max;
			}
			if ((total + max - 1) / max < cases) {
				long date = parDate.keySet().iterator().next();
				memes.forEach(s -> s.getTag().putLong(DATE, date));
			}
		}
	}

	/** Un aliment rassis ne nourrit que moitie : on retire l'autre moitie apres le repas. */
	@SubscribeEvent
	public void manger(LivingEntityUseItemEvent.Finish e) {
		LivingEntity l = e.getEntityLiving();
		if (!(l instanceof PlayerEntity) || l.world.isRemote)
			return;
		ItemStack s = e.getItem();
		if (!rassis(s, l.world))
			return;
		Food f = s.getItem().getFood();
		if (f == null)
			return;
		PlayerEntity j = (PlayerEntity) l;
		int moitie = f.getHealing() / 2;
		j.getFoodStats().setFoodLevel(Math.max(0, j.getFoodStats().getFoodLevel() - moitie));
	}
}
