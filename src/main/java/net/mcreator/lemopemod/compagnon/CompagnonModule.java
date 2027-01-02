package net.mcreator.lemopemod.compagnon;

import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;
import java.util.List;

/** Enregistre le collier Ligavox et les messages reseau du menu des compagnons. */
@Lemopemodv2ModElements.ModElement.Tag
public class CompagnonModule extends Lemopemodv2ModElements.ModElement {
	public CompagnonModule(Lemopemodv2ModElements instance) {
		super(instance, 1180);
		elements.addNetworkMessage(Demande.class, Demande::encode, Demande::new, Demande::handle);
		elements.addNetworkMessage(Ordre.class, Ordre::encode, Ordre::new, Ordre::handle);
		elements.addNetworkMessage(Etat.class, Etat::encode, Etat::new, Etat::handle);
		elements.addNetworkMessage(Signal.class, Signal::encode, Signal::new, Signal::handle);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> new Ligavox().setRegistryName("ligavox"));
		elements.items.add(() -> ArmureCompagnon.creerDameDeCuivre());
		elements.items.add(() -> new NoyauAptitude().setRegistryName("noyau_aptitude"));
	}

	/** Envoie au joueur l'etat d'un de ses compagnons (ouvre son menu). id -1 : le plus proche. */
	public static void ouvrirMenu(ServerPlayerEntity p, int id) {
		Compagnon c = null;
		Entity e = id >= 0 ? p.world.getEntityByID(id) : null;
		if (e instanceof Compagnon && ((Compagnon) e).isTamed() && ((Compagnon) e).isOwner(p))
			c = (Compagnon) e;
		if (c == null) {
			List<Compagnon> l = Ligavox.mesCompagnons(p);
			double best = Double.MAX_VALUE;
			for (Compagnon k : l)
				if (p.getDistanceSq(k) < best) {
					best = p.getDistanceSq(k);
					c = k;
				}
		}
		if (c == null)
			c = Compagnon.auLoin(p, id); // partie travailler loin d'ici
		if (c == null) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Le Ligavox grésille : aucun compagnon ne répond."), true);
			return;
		}
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p),
				new Etat(c.getEntityId(), c.fiche()));
	}

	public static void demander(int id) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Demande(id));
	}

	public static void ordonner(int id, int action) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Ordre(id, action));
	}

	/** Joueur -> serveur : rafraichir le menu de ce compagnon. */
	public static class Demande {
		final int entite;

		public Demande(int entite) {
			this.entite = entite;
		}

		public Demande(PacketBuffer b) {
			this.entite = b.readVarInt() - 1;
		}

		public static void encode(Demande m, PacketBuffer b) {
			b.writeVarInt(m.entite + 1);
		}

		public static void handle(Demande m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p != null)
					ouvrirMenu(p, m.entite);
			});
			c.setPacketHandled(true);
		}
	}

	/** Joueur -> serveur : un bouton du menu. */
	public static class Ordre {
		final int entite, action;

		public Ordre(int entite, int action) {
			this.entite = entite;
			this.action = action;
		}

		public Ordre(PacketBuffer b) {
			this.entite = b.readVarInt();
			this.action = b.readVarInt();
		}

		public static void encode(Ordre m, PacketBuffer b) {
			b.writeVarInt(m.entite);
			b.writeVarInt(m.action);
		}

		public static void handle(Ordre m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p == null)
					return;
				Entity e = p.world.getEntityByID(m.entite);
				if (!(e instanceof Compagnon) || p.getDistanceSq(e) > 160 * 160)
					e = Compagnon.auLoin(p, m.entite);
				if (e == null)
					return;
				Compagnon k = (Compagnon) e;
				// seuls les ordres et actions sans parametre passent par le menu
				if (m.action >= 0 && m.action < Compagnon.ORDRES.length || m.action == Compagnon.VIENS || m.action == Compagnon.SAC
						|| m.action == Compagnon.TENUE_SUIVANTE || m.action == Compagnon.RETIRER_ARMURE || m.action == Compagnon.ANNULER_TACHE
						|| m.action == Compagnon.OUBLIER_MONTURE || m.action >= Compagnon.MISSION_PAUSE && m.action <= Compagnon.REGLE_PIERRE
						|| m.action >= Mission.ORDRE && m.action < Mission.ORDRE + 300 || m.action >= Compagnon.APTITUDE && m.action < Compagnon.APTITUDE + Compagnon.APTITUDES.length) {
					k.commander(p, m.action, 0, null);
					if (m.action != Compagnon.SAC)
						ouvrirMenu(p, k.getEntityId());
				}
			});
			c.setPacketHandled(true);
		}
	}

	/** Serveur -> joueur : l'etat d'un compagnon (ouvre ou met a jour le menu). */
	public static class Etat {
		final int entite;
		final CompoundNBT fiche;

		public Etat(int entite, CompoundNBT fiche) {
			this.entite = entite;
			this.fiche = fiche;
		}

		public Etat(PacketBuffer b) {
			this.entite = b.readVarInt();
			this.fiche = b.readCompoundTag();
		}

		public static void encode(Etat m, PacketBuffer b) {
			b.writeVarInt(m.entite);
			b.writeCompoundTag(m.fiche);
		}

		public static void handle(Etat m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
					() -> () -> net.mcreator.lemopemod.compagnon.client.CompagnonMenu.recevoir(m.entite, m.fiche)));
			c.setPacketHandled(true);
		}
	}

	/** Serveur -> joueur : avancement de la mission et contours des minerais. */
	public static class Signal {
		final CompoundNBT d;

		public Signal(CompoundNBT d) {
			this.d = d;
		}

		public Signal(PacketBuffer b) {
			this.d = b.readCompoundTag();
		}

		public static void encode(Signal m, PacketBuffer b) {
			b.writeCompoundTag(m.d);
		}

		public static void handle(Signal m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
					() -> () -> net.mcreator.lemopemod.compagnon.client.MissionClient.recevoir(m.d)));
			c.setPacketHandled(true);
		}
	}
}
