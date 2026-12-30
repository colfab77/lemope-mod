package net.mcreator.lemopemod.utilitaires;

import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.RegistryEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.itemgroup.Onglets;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Les utilitaires de base demandes le 29 decembre : lanterne de veille, ancre de zone (chunk loader), coffre de tri, etabli d'artisan (garde
 * ses objets) et etabli relie aux coffres. Dessins, modeles et recettes : outils/utilitaires/fabriquer.py.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Utilitaires extends Lemopemodv2ModElements.ModElement {
	public static Block lanterne, ancre, coffreTri, etabli, etabliRelie;
	public static TileEntityType<CoffreTri.TE> coffreTriTE;
	public static TileEntityType<Etabli.TE> etabliTE;
	public static ContainerType<CoffreTri.Menu> coffreTriMenu;
	public static ContainerType<EtabliMenu> etabliMenu;

	public Utilitaires(Lemopemodv2ModElements instance) {
		super(instance, 9811);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EnregistrementTE());
		coffreTriMenu = LemopeMenu.register("coffre_tri_menu", CoffreTri.Menu::new);
		etabliMenu = LemopeMenu.register("etabli_artisan_menu", EtabliMenu::new);
		elements.addNetworkMessage(EtabliMenu.Stock.class, EtabliMenu.Stock::encode, EtabliMenu.Stock::new, EtabliMenu.Stock::handle);
		elements.addNetworkMessage(EtabliMenu.ClicListe.class, EtabliMenu.ClicListe::encode, EtabliMenu.ClicListe::new, EtabliMenu.ClicListe::handle);
		elements.addNetworkMessage(EtabliMenu.Placer.class, EtabliMenu.Placer::encode, EtabliMenu.Placer::new, EtabliMenu.Placer::handle);
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> lanterne = new LanterneVeille());
		elements.blocks.add(() -> ancre = new AncreZone());
		elements.blocks.add(() -> coffreTri = new CoffreTri());
		elements.blocks.add(() -> etabli = new Etabli("etabli_artisan", false));
		elements.blocks.add(() -> etabliRelie = new Etabli("etabli_relie", true));
		elements.items.add(() -> new Objet(lanterne, "Aucun monstre n'apparaît à " + LanterneVeille.RAYON + " blocs.", "Clic droit : voir le bord de la zone."));
		elements.items.add(() -> new Objet(ancre, "La zone autour marche même quand tu es loin.", "Clic droit : changer la taille, ou éteindre."));
		elements.items.add(() -> new Objet(coffreTri, "Range tout seul dans les coffres à " + Voisins.LARGE + " blocs", "qui ont déjà le même objet."));
		elements.items.add(() -> new Objet(etabli, "Garde les objets posés dans sa grille."));
		elements.items.add(() -> new Objet(etabliRelie, "Garde les objets, et se sert dans les coffres à " + Voisins.LARGE + " blocs."));
	}

	/** Un bloc en objet, avec son mode d'emploi. */
	private static class Objet extends BlockItem {
		private final String[] aide;

		Objet(Block b, String... aide) {
			super(b, new Item.Properties().group(Onglets.AVENTURE));
			this.aide = aide;
			setRegistryName(b.getRegistryName());
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			for (String l : aide)
				t.add(new StringTextComponent(TextFormatting.GRAY + l));
		}
	}

	private static class EnregistrementTE {
		@SubscribeEvent
		public void tileEntities(RegistryEvent.Register<TileEntityType<?>> event) {
			coffreTriTE = TileEntityType.Builder.create(CoffreTri.TE::new, coffreTri).build(null);
			coffreTriTE.setRegistryName("coffre_tri");
			event.getRegistry().register(coffreTriTE);
			etabliTE = TileEntityType.Builder.create(Etabli.TE::new, etabli, etabliRelie).build(null);
			etabliTE.setRegistryName("etabli_artisan");
			event.getRegistry().register(etabliTE);
		}
	}

	/** Un petit message au-dessus de la barre d'objets. */
	static void dire(PlayerEntity j, TextFormatting couleur, String texte) {
		if (!j.world.isRemote)
			j.sendStatusMessage(new StringTextComponent(couleur + texte), true);
	}

	/** Deux etincelles que ce joueur est seul a voir : au sol, et a la hauteur du bloc (pour les caves). */
	static void etincelle(ServerPlayerEntity j, BlockPos bloc, double x, double z) {
		ServerWorld w = (ServerWorld) j.world;
		int bx = MathHelper.floor(x), bz = MathHelper.floor(z);
		if (w.isBlockLoaded(new BlockPos(bx, bloc.getY(), bz)))
			w.spawnParticle(j, ParticleTypes.END_ROD, true, x, w.getHeight(Heightmap.Type.MOTION_BLOCKING, bx, bz) + 0.6, z, 1, 0, 0.3, 0, 0);
		w.spawnParticle(j, ParticleTypes.END_ROD, true, x, bloc.getY() + 0.5, z, 1, 0, 0.3, 0, 0);
	}

	/** Le bloc est casse : son contenu tombe, et sa memoire est videe aussitot (une fenetre encore ouverte n'y trouve plus rien). */
	static void repandre(World w, BlockPos pos, ItemStackHandler inv) {
		for (int i = 0; i < inv.getSlots(); i++) {
			ItemStack s = inv.getStackInSlot(i);
			inv.setStackInSlot(i, ItemStack.EMPTY);
			if (!w.isRemote)
				InventoryHelper.spawnItemStack(w, pos.getX(), pos.getY(), pos.getZ(), s);
		}
	}

	static void donner(PlayerEntity j, ItemStack s) {
		if (!j.inventory.addItemStackToInventory(s) || !s.isEmpty())
			j.dropItem(s, false);
	}
}
