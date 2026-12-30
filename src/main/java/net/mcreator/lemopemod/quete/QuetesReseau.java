package net.mcreator.lemopemod.quete;

import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;

import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

/** Les messages du systeme de quetes entre le serveur et le joueur. */
@Lemopemodv2ModElements.ModElement.Tag
public class QuetesReseau extends Lemopemodv2ModElements.ModElement {
	public static final int ETAT = 0, DIALOGUE = 1;
	public static final int ACCEPTER = 0, RENDRE = 1, ABANDONNER = 2, ACTUALISER = 3, AUTRE = 4, MISSIONS = 5;

	/** Cote joueur : les mobs qui ont une quete (pour accroupi + clic droit). */
	public static volatile Set<String> pnjsClient = new HashSet<>();

	public QuetesReseau(Lemopemodv2ModElements instance) {
		super(instance, 2);
		elements.addNetworkMessage(VersJoueur.class, VersJoueur::encode, VersJoueur::new, VersJoueur::handle);
		elements.addNetworkMessage(Action.class, Action::encode, Action::new, Action::handle);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		net.mcreator.lemopemod.quete.client.QuetesClient.init();
	}

	public static void envoyer(ServerPlayerEntity p, int type, CompoundNBT data) {
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), new VersJoueur(type, data));
	}

	public static void action(String quete, int action, int entite) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Action(quete, action, entite));
	}

	/** Serveur -> joueur : etat du journal, ou ouverture d'un dialogue. */
	public static class VersJoueur {
		final int type;
		final CompoundNBT data;

		public VersJoueur(int type, CompoundNBT data) {
			this.type = type;
			this.data = data;
		}

		public VersJoueur(PacketBuffer buf) {
			this.type = buf.readVarInt();
			CompoundNBT d = buf.readCompoundTag();
			this.data = d == null ? new CompoundNBT() : d;
		}

		public static void encode(VersJoueur m, PacketBuffer buf) {
			buf.writeVarInt(m.type);
			buf.writeCompoundTag(m.data);
		}

		public static void handle(VersJoueur m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> net.mcreator.lemopemod.quete.client.QuetesClient.recevoir(m.type, m.data)));
			c.setPacketHandled(true);
		}
	}

	/** Joueur -> serveur : accepter, rendre, abandonner une quete, ou demander le journal a jour. */
	public static class Action {
		final String quete;
		final int action, entite;

		public Action(String quete, int action, int entite) {
			this.quete = quete;
			this.action = action;
			this.entite = entite;
		}

		public Action(PacketBuffer buf) {
			this.quete = buf.readString(128);
			this.action = buf.readVarInt();
			this.entite = buf.readVarInt();
		}

		public static void encode(Action m, PacketBuffer buf) {
			buf.writeString(m.quete);
			buf.writeVarInt(m.action);
			buf.writeVarInt(m.entite);
		}

		public static void handle(Action m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p != null)
					QuetesServeur.action(p, m.quete, m.action, m.entite);
			});
			c.setPacketHandled(true);
		}
	}
}
