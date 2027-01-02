package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraft.entity.passive.horse.LlamaEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.BeeEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.CreatureEntity;


import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Les plantes du mod nourrissent les animaux : elles les attirent, les font se reproduire et font grandir les petits, comme leur nourriture
 * habituelle.
 */
@Mod.EventBusSubscriber
public final class Nourriture {
	/** Sorte d'animal -> plantes acceptees (en plus de sa nourriture de Minecraft). */
	private static final String[][] MENUS = {
			{"poule", "riz", "avoine", "orge", "epi_mais"},
			{"vache", "avoine", "orge", "epi_mais", "betterave_sucriere", "navet", "chou"},
			{"mouton", "avoine", "orge", "navet", "chou", "salade"},
			{"cochon", "radis", "navet", "panais", "topinambour", "betterave_sucriere", "chou", "courge_lanterne", "epi_mais", "salade", "tomate"},
			{"lapin", "salade", "chou", "radis", "panais", "navet", "piceliphase_2"},
			{"cheval", "avoine", "orge"},
			{"abeille", "brin_lavande", "fleur_camomille", "pollen_arcanique"},
			{"yack", "avoine", "orge", "navet"},
			{"abominotouffe", "petale_givre"},
			{"verdoyant", "salade", "avoine", "menthefeuille", "piceliphase_2", "minecraft:wheat"}};
	private static Map<String, Set<Item>> menus;

	private Nourriture() {
	}

	private static Set<Item> menu(String sorte) {
		if (menus == null) {
			Map<String, Set<Item>> m = new HashMap<>();
			for (String[] l : MENUS) {
				Set<Item> s = new LinkedHashSet<>();
				for (int i = 1; i < l.length; i++) {
					Item it = l[i].indexOf(':') < 0 ? Recettes.item(l[i])
							: net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation(l[i]));
					if (it != null && it != Items.AIR)
						s.add(it);
				}
				if (l[0].equals("poule")) // toutes les graines
					for (Espece e : Espece.values())
						if (e.graine() != null && e.blocVanille() == null && e != Espece.GINGEMBRE)
							s.add(e.graine());
				m.put(l[0], s);
			}
			menus = m;
		}
		return menus.get(sorte);
	}

	/** Du miel : la fiole de Minecraft ou n'importe quel miel du mod (miel de fleurs, de lavande...). */
	public static boolean miel(ItemStack s) {
		net.minecraft.util.ResourceLocation id = s.getItem().getRegistryName();
		return s.getItem() == net.minecraft.item.Items.HONEY_BOTTLE
				|| id != null && id.getNamespace().equals("lemopemodv2") && id.getPath().startsWith("miel_");
	}

	public static Ingredient tentation(String sorte) {
		return Ingredient.fromItems(menu(sorte).toArray(new Item[0]));
	}

	/** Pour les animaux du mod (yack, abominotouffe, mouton verdoyant) : leur propre code gere la suite. */
	public static boolean aime(String sorte, ItemStack s) {
		return !s.isEmpty() && menu(sorte).contains(s.getItem());
	}

	private static String sorte(Entity e) {
		if (e instanceof ChickenEntity)
			return "poule";
		if (e instanceof CowEntity)
			return "vache";
		if (e instanceof SheepEntity)
			return "mouton";
		if (e instanceof PigEntity)
			return "cochon";
		if (e instanceof RabbitEntity)
			return "lapin";
		if (e instanceof AbstractHorseEntity && !(e instanceof LlamaEntity))
			return "cheval";
		if (e instanceof BeeEntity)
			return "abeille";
		return null;
	}

	/** Les animaux suivent le joueur qui tient une de ces plantes. */
	@SubscribeEvent
	public static void arrive(EntityJoinWorldEvent event) {
		Entity e = event.getEntity();
		if (event.getWorld().isRemote || !(e instanceof CreatureEntity))
			return;
		String sorte = sorte(e);
		if (sorte == null || menu(sorte).isEmpty() || e instanceof BeeEntity)
			return;
		((CreatureEntity) e).goalSelector.addGoal(3,
				new TemptGoal((CreatureEntity) e, 1.1, tentation(sorte), false));
	}

	@SubscribeEvent
	public static void nourrir(PlayerInteractEvent.EntityInteract event) {
		Entity e = event.getTarget();
		ItemStack s = event.getItemStack();
		String sorte = s.isEmpty() ? null : sorte(e);
		if (sorte == null || !menu(sorte).contains(s.getItem()) || !e.isAlive())
			return;
		PlayerEntity j = event.getPlayer();
		boolean mange;
		AnimalEntity a = (AnimalEntity) e;
		if (a.isBreedingItem(s))
			return; // Minecraft s'en occupe deja
		if (a instanceof AbstractHorseEntity && !((AbstractHorseEntity) a).isTame())
			return;
		if (e.world.isRemote)
			mange = true;
		else if (a.isChild()) {
			a.ageUp((int) (-a.getGrowingAge() / 20 * 0.1F), true);
			mange = true;
		} else if (a.getGrowingAge() == 0 && !a.isInLove()) {
			a.setInLove(j);
			mange = true;
		} else if (a.getHealth() < a.getMaxHealth()) {
			a.heal(2f);
			mange = true;
		} else
			mange = false;
		if (!mange)
			return;
		if (!e.world.isRemote && !j.abilities.isCreativeMode)
			s.shrink(1);
		if (event.getHand() == Hand.MAIN_HAND)
			j.swingArm(Hand.MAIN_HAND);
		event.setCanceled(true);
		event.setCancellationResult(ActionResultType.func_233537_a_(e.world.isRemote));
	}
}
