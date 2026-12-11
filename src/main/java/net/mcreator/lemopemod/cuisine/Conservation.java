package net.mcreator.lemopemod.cuisine;

import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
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

/**
 * Pourriture douce (decision du 7 decembre) : un aliment frais porte par le joueur recoit sa date ; au bout de 6 jours de jeu
 * il devient « rassis » et ne nourrit plus que moitie. Il ne disparait jamais et n'empoisonne pas.
 * Ne bougent pas : aliments fumes, seches, rations, miels, boissons, et ce qui est range dans le garde-manger.
 * La date est arrondie par tranches de 3 jours pour que les aliments du meme moment s'empilent.
 */
public class Conservation {
	public static final String DATE = "lemope_date";
	public static final int TRANCHE = 3, RASSIS_APRES = 6;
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
		long d = (jour(j.world) / TRANCHE) * TRANCHE;
		for (int i = 0; i < j.inventory.getSizeInventory(); i++) {
			ItemStack s = j.inventory.getStackInSlot(i);
			if (perissable(s) && (!s.hasTag() || !s.getTag().contains(DATE)))
				s.getOrCreateTag().putLong(DATE, d);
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
