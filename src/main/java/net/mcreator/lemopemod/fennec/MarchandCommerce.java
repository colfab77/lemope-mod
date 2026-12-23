package net.mcreator.lemopemod.fennec;

import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.fml.DeferredWorkQueue;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import io.netty.buffer.Unpooled;

/**
 * La fenetre du marchand fennec : les betes capturees par le clan (a acheter), une case pour vendre les tiennes
 * (en cage), des cages vides et des oeufs de scorpion. Les prix suivent le cours du jour de chaque espece :
 * il bouge chaque jour, baisse quand on lui vend beaucoup d'une espece et monte quand on lui en achete.
 * Bon client ou ami du clan : de meilleurs prix.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class MarchandCommerce extends Lemopemodv2ModElements.ModElement {
	public static final int VENDRE = 0, CAGE = 1, OEUF = 2, BETE = 100;
	private static ContainerType<Menu> type = null;

	public MarchandCommerce(Lemopemodv2ModElements instance) {
		super(instance, 9331);
		type = LemopeMenu.register("commerce_fennec", Menu::new);
	}

	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		DeferredWorkQueue.runLater(() -> ScreenManager.registerFactory(type, net.mcreator.lemopemod.fennec.client.MarchandScreen::new));
	}

	// ------------------------------------------------------------------ prix
	/** L'espece d'une bete en cage (cle du cours), d'apres l'identifiant de l'entite. */
	public static String espece(String id) {
		int i = id.indexOf(':');
		return i >= 0 ? id.substring(i + 1) : id;
	}

	public static int base(String espece) {
		switch (espece) {
			case "lezard_collerette" :
				return 10;
			case "gerboise_course" :
				return 14;
			case "lezard_de_guerre" :
				return 20;
			case "crapaud_tonnerre" :
				return 28;
			case "libellule_des_brumes" :
				return 34;
			case "scarabee_bat" :
				return 22;
			case "yack" :
				return 24;
			case "scorpion_fennec" :
				return 26;
			case "dromaxe" :
				return 30;
			case "horse" :
			case "mule" :
				return 18;
			case "donkey" :
			case "llama" :
			case "trader_llama" :
				return 12;
			case "mouton_verdoyant" :
			case "moutonverdoyant_tondu" :
				return 10;
			case "sheep" :
			case "cow" :
			case "pig" :
			case "goat" :
			case "chicken" :
			case "rabbit" :
				return 4;
			default :
				return 8;
		}
	}

	public static float cours(CompoundNBT cours, String espece) {
		return cours.contains(espece) ? cours.getFloat(espece) : 1.0F;
	}

	/** Ce que le joueur paie pour une bete du marchand. */
	public static int prixVente(CompoundNBT cours, String espece, boolean ami) {
		return Math.max(3, Math.round(base(espece) * cours(cours, espece) * 1.25F * (ami ? 0.85F : 1F)));
	}

	/** Ce que le marchand donne au joueur pour une bete en cage. */
	public static int prixAchat(CompoundNBT cours, String espece, boolean ami) {
		return Math.max(1, Math.round(base(espece) * cours(cours, espece) * 0.7F * (ami ? 1.1F : 1F)));
	}

	public static int prixOeuf(CompoundNBT cours, boolean ami) {
		return Math.max(8, Math.round(24 * cours(cours, "scorpion_fennec") * (ami ? 0.85F : 1F)));
	}

	public static final int PRIX_CAGE = 3;

	/** L'espece de la bete dans une cage pleine ("" si la cage est vide ou inconnue). */
	public static String especeEnCage(ItemStack s) {
		CompoundNBT b = s.getChildTag("Bete");
		return b == null ? "" : espece(b.getCompound("Entite").getString("id"));
	}

	// ------------------------------------------------------------------ ouverture (serveur)
	public static void ouvrir(ServerPlayerEntity p, FennecsClasses.Marchand m) {
		CompoundNBT d = m.donneesCommerce(p);
		int id = m.getEntityId();
		NetworkHooks.openGui(p, new INamedContainerProvider() {
			@Override
			public ITextComponent getDisplayName() {
				return new StringTextComponent("Marchand fennec");
			}

			@Override
			public Container createMenu(int w, PlayerInventory inv, PlayerEntity pl) {
				PacketBuffer b = new PacketBuffer(Unpooled.buffer());
				b.writeBlockPos(m.getPosition());
				b.writeVarInt(id);
				b.writeCompoundTag(d);
				return new Menu(w, inv, b);
			}
		}, b -> {
			b.writeBlockPos(m.getPosition());
			b.writeVarInt(id);
			b.writeCompoundTag(d);
		});
	}

	// ------------------------------------------------------------------ fenetre (client et serveur)
	public static class Menu extends LemopeMenu {
		public final int marchand;
		public final CompoundNBT donnees;

		public Menu(int id, PlayerInventory inv, PacketBuffer extra) {
			super(type, id, inv, extra, 1, false);
			this.marchand = extra.readVarInt();
			CompoundNBT d = extra.readCompoundTag();
			this.donnees = d == null ? new CompoundNBT() : d;
			filtered(0, 212, 50, s -> s.getItem() == FennecsClan.cagePleine);
			playerInventory(inv, 8, 144);
		}

		public ListNBT stock() {
			return this.donnees.getList("Stock", 10);
		}

		public CompoundNBT cours() {
			return this.donnees.getCompound("Cours");
		}

		public boolean ami() {
			return this.donnees.getBoolean("Ami");
		}

		@Override
		public boolean canInteractWith(PlayerEntity player) {
			Entity e = player.world.getEntityByID(this.marchand);
			return e != null && e.isAlive() && player.getDistanceSq(e) < 10 * 10;
		}

		@Override
		public void onButton(ServerPlayerEntity player, int id) {
			Entity e = player.world.getEntityByID(this.marchand);
			if (!(e instanceof FennecsClasses.Marchand) || !e.isAlive())
				return;
			FennecsClasses.Marchand m = (FennecsClasses.Marchand) e;
			boolean ami = FennecEntity.reputation(player) >= FennecEntity.AMI_DU_CLAN;
			CompoundNBT cours = m.cours();
			boolean fait = false;
			if (id == VENDRE) {
				ItemStack s = this.stackIn(0);
				if (s.getItem() == FennecsClan.cagePleine && s.getChildTag("Bete") != null) {
					String esp = especeEnCage(s);
					int prix = prixAchat(cours, esp, ami);
					CompoundNBT bete = s.getChildTag("Bete").copy();
					this.internal.extractItem(0, 1, false);
					ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(Items.EMERALD, prix));
					ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(FennecsClan.cage));
					m.acheterAuJoueur(bete, esp);
					FennecEntity.reputation(player, 1);
					fait = true;
				}
			} else {
				int prix;
				ItemStack objet;
				if (id == CAGE) {
					prix = PRIX_CAGE;
					objet = new ItemStack(FennecsClan.cage);
				} else if (id == OEUF) {
					prix = prixOeuf(cours, ami);
					objet = new ItemStack(player.getRNG().nextBoolean() ? FennecsClan.oeufOs : FennecsClan.oeufBraise);
				} else {
					int i = id - BETE;
					ListNBT stock = m.stock();
					if (i < 0 || i >= stock.size())
						return;
					CompoundNBT b = stock.getCompound(i);
					String esp = espece(b.getCompound("Entite").getString("id"));
					prix = prixVente(cours, esp, ami);
					objet = new ItemStack(FennecsClan.cagePleine);
					objet.getOrCreateChildTag("Bete").merge(b);
				}
				if (EmeraudesDe(player) < prix)
					return;
				retirerEmeraudes(player, prix);
				if (id >= BETE) {
					m.vendreAuJoueur(id - BETE);
					FennecEntity.reputation(player, 1);
				}
				ItemHandlerHelper.giveItemToPlayer(player, objet);
				fait = true;
			}
			if (fait) {
				player.world.playSound(null, m.getPosition(), SoundEvents.ENTITY_VILLAGER_YES, SoundCategory.NEUTRAL, 1F, 1.5F);
				ouvrir(player, m); // la fenetre se rouvre avec le stock et les prix a jour
			}
		}
	}

	public static int EmeraudesDe(PlayerEntity p) {
		int n = 0;
		for (ItemStack s : p.inventory.mainInventory)
			if (s.getItem() == Items.EMERALD)
				n += s.getCount();
		return n;
	}

	static void retirerEmeraudes(PlayerEntity p, int n) {
		for (ItemStack s : p.inventory.mainInventory) {
			if (n <= 0)
				break;
			if (s.getItem() == Items.EMERALD) {
				int k = Math.min(n, s.getCount());
				s.shrink(k);
				n -= k;
			}
		}
	}
}
