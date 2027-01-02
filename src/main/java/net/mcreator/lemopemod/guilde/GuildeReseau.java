package net.mcreator.lemopemod.guilde;

import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.BlockPos;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;

/** Messages de la guilde entre le serveur et le joueur (carte, tableau des quetes, fenetre de la cite). */
public final class GuildeReseau {
	public static final int CARTE = 0, CITE = 1, TABLEAU = 2, VUE = 3, VUE_MESSAGE = 4, VUE_PLAN = 5, CARTE_CITE = 6, CARAVANE = 7, AVENTURES = 8, ATELIER = 9, RELAIS = 10, BIBLIOTHEQUE = 11, LABORATOIRE = 12, FUMOIR = 13, FILATURE = 14, BATIMENT = 15, GARDES = 16;
	public static final int AGRANDIR = 0, LIMITES = 1;

	private GuildeReseau() {
	}

	public static void envoyer(ServerPlayerEntity p, int type, CompoundNBT data) {
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), new VersJoueur(type, data));
	}

	public static void envoyerCarte(ServerPlayerEntity p) {
		CompoundNBT d = new CompoundNBT();
		d.putString("nom", p.getGameProfile().getName());
		d.putInt("niveau", Guilde.niveau(p));
		d.putInt("points", Guilde.points(p));
		d.putInt("seuil", Guilde.seuilSuivant(p));
		d.putInt("seuilActuel", Guilde.niveau(p) < Guilde.SEUILS.length ? Guilde.SEUILS[Guilde.niveau(p)] : 0);
		d.putInt("quetes", Guilde.donnees(p).getInt("quetes"));
		d.putInt("bourse", Territoires.bourse(p));
		Territoires.Cite c = Territoires.citeDe(p.getServer(), p.getUniqueID());
		if (c != null) {
			d.putString("cite", c.nom());
			d.putString("age", c.age());
		}
		envoyer(p, CARTE, d);
	}

	public static void action(int action, BlockPos pos) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Action(action, pos));
	}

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
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
					() -> () -> net.mcreator.lemopemod.guilde.client.GuildeClient.recevoir(m.type, m.data)));
			c.setPacketHandled(true);
		}
	}

	public static class Action {
		final int action;
		final BlockPos pos;

		public Action(int action, BlockPos pos) {
			this.action = action;
			this.pos = pos;
		}

		public Action(PacketBuffer buf) {
			this.action = buf.readVarInt();
			this.pos = buf.readBlockPos();
		}

		public static void encode(Action m, PacketBuffer buf) {
			buf.writeVarInt(m.action);
			buf.writeBlockPos(m.pos);
		}

		public static void handle(Action m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p != null)
					Territoires.action(p, m.action, m.pos);
			});
			c.setPacketHandled(true);
		}
	}
}
