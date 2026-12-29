package net.mcreator.lemopemod.batisseur;

import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.state.Property;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.itemgroup.Onglets;
import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;

/**
 * Les outils de construction : les baguettes de batisseur (survie, voir {@link Baguette}) et le baton d'architecte (creatif, voir
 * {@link Architecte}). Les gros travaux passent par {@link Chantier}, qui les etale dans le temps et sait les annuler.
 * Images et recettes : outils/batisseur/fabriquer.py. Essai : -f 'inputs[sorts]=batisseur'.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Batisseur extends Lemopemodv2ModElements.ModElement {
	public static Item bois, cuivre, givrelithe, oricron, architecte;

	/** Ce que le joueur demande au serveur (cote joueur : client/BatisseurClient et client/ArchitecteScreen). */
	public static final int GAUCHE = 0, DROIT = 1, PIOCHER = 2, MOLETTE = 3, ANNULER = 4, REFAIRE = 5, OUTIL = 6, FILTRE = 7, PALETTE_PLUS = 8,
			PALETTE_MOINS = 9, OPERATION = 10, SAUVER = 11, OUVRIR = 12, TOURNER = 13, MIROIR = 14, AIR = 15, OUBLIER = 16;

	public Batisseur(Lemopemodv2ModElements instance) {
		super(instance, 9840);
		elements.addNetworkMessage(Message.class, Message::encode, Message::new, Message::handle);
		elements.addNetworkMessage(Copie.class, Copie::encode, Copie::new, Copie::handle);
	}

	private static Item.Properties p() {
		return new Item.Properties().group(Onglets.AVENTURE).maxStackSize(1);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> bois = new Baguette(9, p()).setRegistryName("baguette_batisseur_bois"));
		elements.items.add(() -> cuivre = new Baguette(27, p()).setRegistryName("baguette_batisseur_cuivre"));
		elements.items.add(() -> givrelithe = new Baguette(81, p().rarity(Rarity.RARE)).setRegistryName("baguette_batisseur_givrelithe"));
		elements.items.add(() -> oricron = new Baguette(243, p().rarity(Rarity.EPIC)).setRegistryName("baguette_batisseur_oricron"));
		elements.items.add(() -> architecte = new Architecte(p().rarity(Rarity.EPIC)).setRegistryName("baton_architecte"));
	}

	/** Un petit message au-dessus de la barre d'objets. */
	static void dire(PlayerEntity j, TextFormatting couleur, String texte) {
		if (!j.world.isRemote)
			j.sendStatusMessage(new StringTextComponent(couleur + texte), true);
	}

	/** Copie une propriete (sens, moitie, axe...) d'un bloc vers un autre. */
	static <T extends Comparable<T>> BlockState copier(BlockState de, BlockState vers, Property<T> pr) {
		return vers.with(pr, de.get(pr));
	}

	public static void demander(int code, BlockPos pos, Direction face, int param, String nom) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Message(code, pos, face, param, nom));
	}

	public static void demander(int code, int param) {
		demander(code, BlockPos.ZERO, Direction.UP, param, "");
	}

	public static class Message {
		private final int code, param;
		private final BlockPos pos;
		private final Direction face;
		private final String nom;

		public Message(int code, BlockPos pos, Direction face, int param, String nom) {
			this.code = code;
			this.pos = pos;
			this.face = face;
			this.param = param;
			this.nom = nom;
		}

		public Message(PacketBuffer b) {
			this.code = b.readByte();
			this.pos = b.readBlockPos();
			this.face = b.readEnumValue(Direction.class);
			this.param = b.readInt();
			this.nom = b.readString(64);
		}

		public static void encode(Message m, PacketBuffer b) {
			b.writeByte(m.code);
			b.writeBlockPos(m.pos);
			b.writeEnumValue(m.face);
			b.writeInt(m.param);
			b.writeString(m.nom, 64);
		}

		public static void handle(Message m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p == null || p.isSpectator() || !p.isAlive())
					return;
				ItemStack s = p.getHeldItemMainhand();
				if (s.getItem() instanceof Baguette) {
					if (m.code == MOLETTE)
						Baguette.changerMode(p, s, m.param);
					else if (m.code == ANNULER)
						Baguette.annuler(p);
				} else if (s.getItem() instanceof Architecte)
					Architecte.recevoir(p, s, m.code, m.pos, m.face, m.param, m.nom);
			});
			c.setPacketHandled(true);
		}
	}

	/** La copie en cours, envoyee au joueur pour qu'il en voie le fantome avant de coller. */
	public static class Copie {
		private final Plan plan;

		public Copie(Plan plan) {
			this.plan = plan;
		}

		public Copie(PacketBuffer b) {
			this.plan = Plan.lire(b);
		}

		public static void encode(Copie m, PacketBuffer b) {
			m.plan.ecrire(b);
		}

		public static void handle(Copie m, Supplier<NetworkEvent.Context> ctx) {
			ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> net.mcreator.lemopemod.batisseur.client.Fantome.recevoir(m.plan)));
			ctx.get().setPacketHandled(true);
		}

		static void envoyer(ServerPlayerEntity p, Plan plan) {
			Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), new Copie(plan));
		}
	}
}
