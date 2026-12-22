package net.mcreator.lemopemod.magie;

import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.BlockPos;
import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.ServerPlayerEntity;

import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;
import java.util.List;

/** Les messages réseau de la magie élémentaire. */
public final class MagieReseau {
	private MagieReseau() {
	}

	public static void enregistrer(net.mcreator.lemopemod.Lemopemodv2ModElements el) {
		el.addNetworkMessage(Etat.class, Etat::encode, Etat::new, Etat::handle);
		el.addNetworkMessage(Action.class, Action::encode, Action::new, Action::handle);
		el.addNetworkMessage(Reperes.class, Reperes::encode, Reperes::new, Reperes::handle);
		el.addNetworkMessage(Ciel.class, Ciel::encode, Ciel::new, Ciel::handle);
		el.addNetworkMessage(Secousse.class, Secousse::encode, Secousse::new, Secousse::handle);
	}

	/** Serveur -> joueur : tout ce que le joueur sait et a (pour la roue, le HUD et le grimoire). */
	public static class Etat {
		public byte[] appris = new byte[Sort.TOUS.length];
		public int ecoles, coeur, actif, ailes, vol;
		public float mana, max, regen;
		public boolean grimoire;
		public int[] roue = new int[MagieJoueur.ROUE];
		public int[] recharges = new int[Sort.TOUS.length];
		public float[] maitrise = new float[Element.values().length], peuple = new float[Element.values().length];
		public long recu;

		public Etat() {
		}

		public static Etat de(ServerPlayerEntity p) {
			Etat e = new Etat();
			byte[] a = MagieJoueur.donnees(p).getByteArray("appris");
			System.arraycopy(a, 0, e.appris, 0, Math.min(a.length, e.appris.length));
			e.ecoles = MagieJoueur.donnees(p).getInt("ecoles");
			Element c = MagieJoueur.coeur(p);
			e.coeur = c == null ? -1 : c.ordinal();
			e.actif = MagieJoueur.actif(p);
			e.ailes = MagieJoueur.etat(p, "ailes");
			e.vol = MagieJoueur.etat(p, "vol");
			e.mana = MagieJoueur.mana(p);
			e.max = MagieJoueur.manaMax(p);
			e.regen = MagieJoueur.regen(p);
			e.grimoire = MagieJoueur.aLeGrimoire(p);
			e.roue = MagieJoueur.roue(p);
			for (Sort s : Sort.TOUS)
				e.recharges[s.ordinal()] = e.appris[s.ordinal()] != 0 ? MagieJoueur.recharge(p, s) : 0;
			for (Element el : Element.values()) {
				e.maitrise[el.ordinal()] = MagieJoueur.maitrise(p, el);
				e.peuple[el.ordinal()] = MagieJoueur.peuple(p, el);
			}
			return e;
		}

		public Etat(PacketBuffer b) {
			b.readBytes(appris);
			ecoles = b.readVarInt();
			coeur = b.readVarInt() - 1;
			actif = b.readVarInt();
			ailes = b.readVarInt();
			vol = b.readVarInt();
			mana = b.readFloat();
			max = b.readFloat();
			regen = b.readFloat();
			grimoire = b.readBoolean();
			for (int i = 0; i < roue.length; i++)
				roue[i] = b.readVarInt() - 1;
			for (int i = 0; i < recharges.length; i++)
				recharges[i] = b.readVarInt();
			for (int i = 0; i < maitrise.length; i++) {
				maitrise[i] = b.readFloat();
				peuple[i] = b.readFloat();
			}
		}

		public static void encode(Etat e, PacketBuffer b) {
			b.writeBytes(e.appris);
			b.writeVarInt(e.ecoles);
			b.writeVarInt(e.coeur + 1);
			b.writeVarInt(e.actif);
			b.writeVarInt(e.ailes);
			b.writeVarInt(e.vol);
			b.writeFloat(e.mana);
			b.writeFloat(e.max);
			b.writeFloat(e.regen);
			b.writeBoolean(e.grimoire);
			for (int i = 0; i < e.roue.length; i++)
				b.writeVarInt(e.roue[i] + 1);
			for (int i = 0; i < e.recharges.length; i++)
				b.writeVarInt(e.recharges[i]);
			for (int i = 0; i < e.maitrise.length; i++) {
				b.writeFloat(e.maitrise[i]);
				b.writeFloat(e.peuple[i]);
			}
		}

		public static void handle(Etat e, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> net.mcreator.lemopemod.magie.client.MagieClient.recevoir(e)));
			c.setPacketHandled(true);
		}
	}

	/** Joueur -> serveur : lancer le sort actif, choisir une case de la roue, ranger un sort dans une case. */
	public static class Action {
		public static final int LANCER = 0, CHOISIR = 1, RANGER = 2, DEMANDE = 3;
		final int type, a, b;

		public Action(int type, int a, int b) {
			this.type = type;
			this.a = a;
			this.b = b;
		}

		public Action(PacketBuffer buf) {
			this.type = buf.readVarInt();
			this.a = buf.readVarInt() - 1;
			this.b = buf.readVarInt() - 1;
		}

		public static void encode(Action m, PacketBuffer buf) {
			buf.writeVarInt(m.type);
			buf.writeVarInt(m.a + 1);
			buf.writeVarInt(m.b + 1);
		}

		public static void handle(Action m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p == null)
					return;
				switch (m.type) {
					case LANCER :
						MagieJoueur.lancerActif(p);
						break;
					case CHOISIR :
						MagieJoueur.choisir(p, m.a);
						break;
					case RANGER :
						MagieJoueur.assigner(p, m.a, m.b);
						break;
					default :
						MagieJoueur.synchroniser(p);
						break;
				}
			});
			c.setPacketHandled(true);
		}
	}

	public static void envoyer(int type, int a, int b) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Action(type, a, b));
	}

	/** Serveur -> joueur : des blocs à montrer à travers les murs (Sens de la pierre). */
	public static class Reperes {
		final long[] pos;
		final int duree;

		public Reperes(long[] pos, int duree) {
			this.pos = pos;
			this.duree = duree;
		}

		public Reperes(PacketBuffer b) {
			this.pos = b.readLongArray(null);
			this.duree = b.readVarInt();
		}

		public static void encode(Reperes m, PacketBuffer b) {
			b.writeLongArray(m.pos);
			b.writeVarInt(m.duree);
		}

		public static void handle(Reperes m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
					() -> () -> net.mcreator.lemopemod.magie.client.MagieClient.reperes(m.pos, m.duree)));
			c.setPacketHandled(true);
		}
	}

	public static void envoyerReperes(ServerPlayerEntity p, List<BlockPos> l, int duree) {
		long[] a = new long[l.size()];
		for (int i = 0; i < a.length; i++)
			a[i] = l.get(i).toLong();
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), new Reperes(a, duree));
	}

	/** Serveur -> joueurs proches : le ciel s'assombrit (Éclipse). */
	public static class Ciel {
		final int duree;

		public Ciel(int duree) {
			this.duree = duree;
		}

		public Ciel(PacketBuffer b) {
			this.duree = b.readVarInt();
		}

		public static void encode(Ciel m, PacketBuffer b) {
			b.writeVarInt(m.duree);
		}

		public static void handle(Ciel m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> net.mcreator.lemopemod.magie.client.MagieClient.ciel(m.duree)));
			c.setPacketHandled(true);
		}
	}

	public static void envoyerCiel(ServerPlayerEntity p, int duree) {
		for (ServerPlayerEntity o : p.getServerWorld().getPlayers())
			if (o.getDistanceSq(p) < 80 * 80)
				Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> o), new Ciel(duree));
	}

	/** Serveur -> joueurs proches : la caméra tremble (séisme, météore, titan, sorts ultimes). */
	public static class Secousse {
		final int duree;
		final float force;

		public Secousse(int duree, float force) {
			this.duree = duree;
			this.force = force;
		}

		public Secousse(PacketBuffer b) {
			this.duree = b.readVarInt();
			this.force = b.readFloat();
		}

		public static void encode(Secousse m, PacketBuffer b) {
			b.writeVarInt(m.duree);
			b.writeFloat(m.force);
		}

		public static void handle(Secousse m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> net.mcreator.lemopemod.magie.client.MagieClient.secousse(m.duree, m.force)));
			c.setPacketHandled(true);
		}
	}

	public static void envoyerSecousse(net.minecraft.world.server.ServerWorld w, net.minecraft.util.math.vector.Vector3d v, double rayon, int duree, float force) {
		for (ServerPlayerEntity o : w.getPlayers())
			if (o.connection != null && o.getPositionVec().squareDistanceTo(v) < rayon * rayon) {
				float k = (float) (1 - o.getPositionVec().distanceTo(v) / rayon);
				Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> o), new Secousse(duree, force * (0.4F + 0.6F * k)));
			}
	}
}
