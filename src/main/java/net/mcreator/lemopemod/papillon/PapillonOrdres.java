package net.mcreator.lemopemod.papillon;

import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;

/** Messages du menu des papillons (Bâton du Papillonnier) : demande, ordre, et état renvoyé au joueur. */
@Lemopemodv2ModElements.ModElement.Tag
public class PapillonOrdres extends Lemopemodv2ModElements.ModElement {
	public PapillonOrdres(Lemopemodv2ModElements instance) {
		super(instance, 1160);
		elements.addNetworkMessage(Demande.class, Demande::encode, Demande::new, Demande::handle);
		elements.addNetworkMessage(Ordre.class, Ordre::encode, Ordre::new, Ordre::handle);
		elements.addNetworkMessage(Etat.class, Etat::encode, Etat::new, Etat::handle);
	}

	public static void demander(int entite) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Demande(entite));
	}

	public static void ordonner(int entite, int action) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Ordre(entite, action));
	}

	/** Joueur -> serveur : ouvre le menu de ce papillon (-1 : le plus proche de toi). */
	public static class Demande {
		final int entite;

		public Demande(int entite) {
			this.entite = entite;
		}

		public Demande(PacketBuffer buf) {
			this.entite = buf.readVarInt() - 1;
		}

		public static void encode(Demande m, PacketBuffer buf) {
			buf.writeVarInt(m.entite + 1);
		}

		public static void handle(Demande m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p != null)
					PapillonGestion.ouvrir(p, m.entite);
			});
			c.setPacketHandled(true);
		}
	}

	/** Joueur -> serveur : un ordre choisi dans le menu. */
	public static class Ordre {
		final int entite, action;

		public Ordre(int entite, int action) {
			this.entite = entite;
			this.action = action;
		}

		public Ordre(PacketBuffer buf) {
			this.entite = buf.readVarInt();
			this.action = buf.readVarInt();
		}

		public static void encode(Ordre m, PacketBuffer buf) {
			buf.writeVarInt(m.entite);
			buf.writeVarInt(m.action);
		}

		public static void handle(Ordre m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p == null)
					return;
				Entity e = p.world.getEntityByID(m.entite);
				if (e != null)
					PapillonGestion.ordre(p, e, m.action);
			});
			c.setPacketHandled(true);
		}
	}

	/** Serveur -> joueur : l'état d'un papillon (ouvre ou met à jour son menu). */
	public static class Etat {
		final int entite, mode;

		public Etat(int entite, int mode) {
			this.entite = entite;
			this.mode = mode;
		}

		public Etat(PacketBuffer buf) {
			this.entite = buf.readVarInt();
			this.mode = buf.readVarInt();
		}

		public static void encode(Etat m, PacketBuffer buf) {
			buf.writeVarInt(m.entite);
			buf.writeVarInt(m.mode);
		}

		public static void handle(Etat m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
					() -> () -> net.mcreator.lemopemod.papillon.client.PapillonMenu.recevoir(m.entite, m.mode)));
			c.setPacketHandled(true);
		}
	}
}
