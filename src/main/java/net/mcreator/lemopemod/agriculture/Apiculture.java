package net.mcreator.lemopemod.agriculture;

import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.IntArray;
import net.minecraft.util.IIntArray;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.Food;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.function.Supplier;
import java.util.List;
import java.util.ArrayList;

/**
 * L'apiculture : insectes (reines et males de chaque espece), filet, cadres, rayons, miels, cire, gelee royale, soie, ecailles de papillon,
 * poussiere de luciole ; les fenetres de la ruche et de l'alambic ; le message qui ouvre l'herbier.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Apiculture extends Lemopemodv2ModElements.ModElement {
	public static Item reine, male;
	public static ContainerType<RucheMenu> rucheMenu;
	public static ContainerType<AlambicMenu> alambicMenu;

	/** Rayons : id, nom du miel qu'ils donnent. */
	public static final String[][] RAYONS = {{"rayon_fleurs", "miel_fleurs"}, {"rayon_lavande", "miel_lavande"}, {"rayon_arcanique", "miel_arcanique"},
			{"rayon_sanctuaire", "miel_sanctuaire"}, {"rayon_givre", "miel_givre"}, {"rayon_ambre", "miel_ambre"}, {"rayon_braise", "miel_braise"}};

	public Apiculture(Lemopemodv2ModElements instance) {
		super(instance, 9603);
		rucheMenu = LemopeMenu.register("ruche_herboriste_menu", RucheMenu::new);
		alambicMenu = LemopeMenu.register("alambic_herboriste_menu", AlambicMenu::new);
		elements.addNetworkMessage(HerbierPaquet.class, HerbierPaquet::encode, HerbierPaquet::new, HerbierPaquet::handle);
	}

	private static Item.Properties p() {
		return new Item.Properties().group(Agriculture.tab);
	}

	private static EffectInstance fx(net.minecraft.potion.Effect e, int secondes, int niveau) {
		return new EffectInstance(e, secondes * 20, niveau);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> reine = new InsecteItem(true, p()));
		elements.items.add(() -> male = new InsecteItem(false, p()));
		elements.items.add(() -> new FiletItem(p()));
		elements.items.add(() -> new CadreItem("cadre_ruche", 40, 0.25, p()));
		elements.items.add(() -> new CadreItem("cadre_cire", 80, 0.4, p()));
		elements.items.add(() -> new CadreItem("cadre_royal", 120, 0.6, p()));
		for (String[] r : RAYONS)
			elements.items.add(() -> new Item(p()).setRegistryName(r[0]));
		elements.items.add(() -> new Item(p()).setRegistryName("cire_abeille"));
		elements.items.add(() -> new PollenItem(p()));
		elements.items.add(() -> new Item(p()).setRegistryName("ecaille_papillon"));
		elements.items.add(() -> new Item(p()).setRegistryName("cocon_soie"));
		elements.items.add(() -> new Item(p()).setRegistryName("poussiere_luciole"));
		elements.items.add(() -> new Item(p().food(new Food.Builder().hunger(4).saturation(1f).setAlwaysEdible()
				.effect(() -> fx(Effects.REGENERATION, 30, 1), 1f).effect(() -> fx(Effects.ABSORPTION, 120, 1), 1f).build())).setRegistryName("gelee_royale"));
		elements.items.add(() -> new BoissonItem("miel_sanctuaire", p(), "Régénération (30 s), Saturation", () -> fx(Effects.REGENERATION, 30, 0),
				() -> fx(Effects.SATURATION, 1, 0)).nourrit(6));
		elements.items.add(() -> new BoissonItem("miel_givre", p(), "Résistance au feu (3 min)", () -> fx(Effects.FIRE_RESISTANCE, 180, 0)).nourrit(5));
		elements.items.add(() -> new BoissonItem("miel_ambre", p(), "Vitesse (2 min)", () -> fx(Effects.SPEED, 120, 0)).nourrit(5));
		elements.items.add(() -> new BoissonItem("miel_braise", p(), "Force (1 min)", () -> fx(Effects.STRENGTH, 60, 0)).nourrit(5));
	}

	/** Cadre de ruche : augmente la production tant qu'il n'est pas use. */
	public static class CadreItem extends Item {
		public final double bonus;

		public CadreItem(String nom, int duree, double bonus, Item.Properties p) {
			super(p.maxStackSize(1).maxDamage(duree));
			this.bonus = bonus;
			setRegistryName(nom);
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(TextFormatting.GOLD + "+" + Math.round(bonus * 100) + " % de production dans la ruche"));
			t.add(new StringTextComponent(TextFormatting.GRAY + "S'use un peu à chaque récolte."));
		}
	}

	// ------------------------------------------------------------------ fenetres

	private static TileEntity te(LemopeMenu m) {
		return m.world.getTileEntity(new BlockPos(m.x, m.y, m.z));
	}

	public static class RucheMenu extends LemopeMenu {
		public final IIntArray data;

		public RucheMenu(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(rucheMenu, id, inv, extraData, RucheTE.TAILLE, true);
			TileEntity t = te(this);
			data = !world.isRemote && t instanceof RucheTE ? ((RucheTE) t).data : new IntArray(10);
			filtered(RucheTE.REINE, 12, 22, s -> s.getItem() == reine);
			filtered(RucheTE.MALE, 12, 50, s -> s.getItem() == male);
			for (int i = 0; i < RucheTE.NB_CADRES; i++)
				filtered(RucheTE.CADRE0 + i, 36, 18 + i * 18, s -> s.getItem() instanceof CadreItem);
			for (int i = 0; i < RucheTE.NB_SORTIES; i++)
				output(RucheTE.SORTIE0 + i, 134 + (i % 3) * 18, 18 + (i / 3) * 18);
			playerInventory(inv, 17, 124);
			trackIntArray(data);
		}

		public ItemStack reine() {
			return stackIn(RucheTE.REINE);
		}
	}

	public static class AlambicMenu extends LemopeMenu {
		public final IIntArray data;

		public AlambicMenu(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(alambicMenu, id, inv, extraData, 3, true);
			TileEntity t = te(this);
			data = !world.isRemote && t instanceof AlambicHerboristeBlock.TE ? ((AlambicHerboristeBlock.TE) t).data : new IntArray(5);
			filtered(AlambicHerboristeBlock.TE.PLANTE, 30, 26, s -> Recettes.essence(s) != null);
			filtered(AlambicHerboristeBlock.TE.FIOLE, 112, 18, Recettes::fiole);
			output(AlambicHerboristeBlock.TE.SORTIE, 112, 50);
			playerInventory(inv, 8, 100);
			trackIntArray(data);
		}
	}

	// ------------------------------------------------------------------ herbier

	/** Serveur -> joueur : ouvre l'herbier avec les plantes et insectes decouverts. */
	public static class HerbierPaquet {
		public final List<String> plantes, insectes;

		public HerbierPaquet(List<String> plantes, List<String> insectes) {
			this.plantes = plantes;
			this.insectes = insectes;
		}

		public HerbierPaquet(PacketBuffer b) {
			plantes = lire(b);
			insectes = lire(b);
		}

		private static List<String> lire(PacketBuffer b) {
			int n = b.readVarInt();
			List<String> l = new ArrayList<>();
			for (int i = 0; i < n; i++)
				l.add(b.readString(128));
			return l;
		}

		public static void encode(HerbierPaquet m, PacketBuffer b) {
			b.writeVarInt(m.plantes.size());
			for (String s : m.plantes)
				b.writeString(s);
			b.writeVarInt(m.insectes.size());
			for (String s : m.insectes)
				b.writeString(s);
		}

		public static void handle(HerbierPaquet m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
					() -> () -> net.mcreator.lemopemod.agriculture.client.HerbierScreen.ouvrir(m.plantes, m.insectes)));
			c.setPacketHandled(true);
		}
	}
}
