package net.mcreator.lemopemod.village;

import net.minecraftforge.fml.network.NetworkEvent;

import net.minecraft.util.math.BlockPos;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;

/** Ce que le joueur demande depuis la vue du dessus. La reponse passe par GuildeReseau (type VUE). */
public final class VillageReseau {
	public static final String OUVRIR = "ouvrir", AVENTURE = "aventure", FERMER = "fermer", POSER = "poser", RETIRER = "retirer", REPARER = "reparer", DEPOSER = "deposer", REPRENDRE = "reprendre", COPIER = "copier",
			OUBLIER = "oublier", AMELIORER = "ameliorer", TRACER = "tracer", EFFACER = "effacer", CHOISIR = "choisir", AFFECTER = "affecter", ROUTE = "route", EFFACER_ROUTE = "effacer_route", IMPOT = "impot", DECRET = "decret", TRESOR = "tresor", CARAVANE = "caravane", ATELIER = "atelier", RELAIS = "relais", BIBLIOTHEQUE = "bibliotheque", LABORATOIRE = "laboratoire", FUMOIR = "fumoir", FILATURE = "filature";

	public static final String RAID = "raid", ROYAUME = "royaume", GARDES = "gardes";

	private VillageReseau() {
	}

	public static void demander(String quoi, CompoundNBT t) {
		t.putString("quoi", quoi);
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Demande(t));
	}

	public static void ouvrir(BlockPos hotel) {
		CompoundNBT t = new CompoundNBT();
		t.putLong("pos", hotel.toLong());
		demander(OUVRIR, t);
	}

	/** Une demande du menu du royaume (voir Royaume.demande). */
	public static void royaume(String op, int id, int n) {
		CompoundNBT t = new CompoundNBT();
		t.putString("op", op);
		t.putInt("id", id);
		t.putInt("n", n);
		demander(ROYAUME, t);
	}

	public static class Demande {
		final CompoundNBT t;

		public Demande(CompoundNBT t) {
			this.t = t;
		}

		public Demande(PacketBuffer buf) {
			CompoundNBT d = buf.readCompoundTag();
			this.t = d == null ? new CompoundNBT() : d;
		}

		public static void encode(Demande m, PacketBuffer buf) {
			buf.writeCompoundTag(m.t);
		}

		public static void handle(Demande m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p != null)
					Chantiers.demande(p, m.t);
			});
			c.setPacketHandled(true);
		}
	}
}
