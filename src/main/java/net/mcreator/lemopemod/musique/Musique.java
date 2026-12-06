package net.mcreator.lemopemod.musique;

import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;
import java.util.UUID;
import java.util.Map;
import java.util.HashMap;

/**
 * Les instruments jouables. Le joueur joue dans une interface (client) ; chaque note est envoyée au serveur,
 * qui la fait entendre aux autres joueurs, garde les dernières notes et déclenche un chant s'il est complet.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Musique extends Lemopemodv2ModElements.ModElement {
	/** Au-delà de ce délai entre deux notes (en ticks), la suite recommence à zéro. */
	public static final int PAUSE_MAX = 50;
	private static final int HIST = 16;
	private static final Map<UUID, Historique> JOUEURS = new HashMap<>();

	public Musique(Lemopemodv2ModElements instance) {
		super(instance, 4);
		elements.addNetworkMessage(Jouer.class, Jouer::encode, Jouer::new, Jouer::handle);
		elements.addNetworkMessage(Retour.class, Retour::encode, Retour::new, Retour::handle);
	}

	private static final class Historique {
		final int[] notes = new int[HIST];
		int n, instrument = -1, dansLeTick;
		long dernier, tick;

		void ajouter(int note) {
			if (n == HIST) {
				System.arraycopy(notes, 1, notes, 0, HIST - 1);
				n--;
			}
			notes[n++] = note;
		}
	}

	/** Une note jouée par un joueur (côté serveur). */
	static void jouer(ServerPlayerEntity p, int id, int note, boolean aigu, BlockPos pos) {
		Instrument in = Instruments.get(id);
		if (in == null || note < 0 || note >= in.notes.size())
			return;
		if (p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 10 * 10 || !in.bloc.test(p.world.getBlockState(pos)))
			return;
		Historique h = JOUEURS.computeIfAbsent(p.getUniqueID(), k -> new Historique());
		long t = p.world.getGameTime();
		// pas plus de 4 notes dans le même tick (anti-triche)
		if (t == h.tick) {
			if (++h.dansLeTick > 4)
				return;
		} else {
			h.tick = t;
			h.dansLeTick = 1;
		}
		if (h.instrument != id || t - h.dernier > PAUSE_MAX)
			h.n = 0;
		h.instrument = id;
		h.dernier = t;

		Instrument.Note n = in.notes.get(note);
		float hauteur = aigu ? Math.min(2f, n.hauteur * 1.5f) : n.hauteur;
		// le musicien entend déjà la note chez lui (sans délai) : on l'envoie seulement aux autres
		p.world.playSound(p, pos, n.son, SoundCategory.RECORDS, 1f, hauteur);
		ServerWorld w = p.getServerWorld();
		w.spawnParticle(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 0, note / 24.0 + (aigu ? 0.5 : 0), 0, 0, 1);

		h.ajouter(note);
		for (int i = 0; i < in.chants.size(); i++) {
			Instrument.Chant c = in.chants.get(i);
			if (c.progression(h.notes, h.n) == c.suite.length) {
				h.n = 0;
				declencher(p, in, i, pos);
				return;
			}
		}
	}

	private static void declencher(ServerPlayerEntity p, Instrument in, int i, BlockPos pos) {
		Instrument.Chant c = in.chants.get(i);
		ServerWorld w = p.getServerWorld();
		long t = w.getGameTime();
		CompoundNBT d = p.getPersistentData();
		String cle = "lemope_chant_" + in.id + "_" + i;
		long pret = d.getLong(cle);
		if (pret > t + c.recharge)
			pret = 0; // horloge du monde remise à zéro : on oublie l'ancienne recharge
		if (t < pret) {
			int reste = (int) (pret - t);
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + c.nom + " : encore " + (reste + 19) / 20 + " s de repos"), true);
			Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), new Retour(in.id, i, reste));
			return;
		}
		d.putLong(cle, t + c.recharge);
		c.action.accept(p, pos);

		// onde de choc : trois anneaux de particules qui s'éloignent du tambour
		double x = pos.getX() + 0.5, y = pos.getY() + 0.6, z = pos.getZ() + 0.5;
		for (int r = 1; r <= 3; r++) {
			int nb = 10 + r * 8;
			for (int k = 0; k < nb; k++) {
				double a = Math.PI * 2 * k / nb;
				w.spawnParticle(c.particule, x + Math.cos(a) * r * 1.4, y + 0.2 * r, z + Math.sin(a) * r * 1.4, 1, 0, 0.05, 0, 0.01);
			}
		}
		for (int k = 0; k < 12; k++)
			w.spawnParticle(ParticleTypes.NOTE, x, y + 1, z, 0, k / 12.0, 0, 0, 1);
		w.spawnParticle(ParticleTypes.END_ROD, x, y + 1, z, 30, 0.2, 1.2, 0.2, 0.02);
		w.playSound(null, pos, c.son, SoundCategory.RECORDS, 1f, 1f);

		String msg = TextFormatting.GOLD + "♫ " + c.nom + " " + TextFormatting.YELLOW + "- " + c.effet;
		for (PlayerEntity j : w.getEntitiesWithinAABB(PlayerEntity.class, new net.minecraft.util.math.AxisAlignedBB(pos).grow(Instruments.RAYON)))
			j.sendStatusMessage(new StringTextComponent(msg), true);
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), new Retour(in.id, i, 0));
	}

	/** Client -> serveur : une note jouée. */
	public static class Jouer {
		final int instrument, note;
		final boolean aigu;
		final BlockPos pos;

		public Jouer(int instrument, int note, boolean aigu, BlockPos pos) {
			this.instrument = instrument;
			this.note = note;
			this.aigu = aigu;
			this.pos = pos;
		}

		public Jouer(PacketBuffer buf) {
			this.instrument = buf.readByte();
			this.note = buf.readByte();
			this.aigu = buf.readBoolean();
			this.pos = buf.readBlockPos();
		}

		public static void encode(Jouer m, PacketBuffer buf) {
			buf.writeByte(m.instrument);
			buf.writeByte(m.note);
			buf.writeBoolean(m.aigu);
			buf.writeBlockPos(m.pos);
		}

		public static void handle(Jouer m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p != null)
					jouer(p, m.instrument, m.note, m.aigu, m.pos);
			});
			c.setPacketHandled(true);
		}
	}

	/** Serveur -> client : un chant vient d'être joué (reste = 0) ou il est encore au repos (reste en ticks). */
	public static class Retour {
		final int instrument, chant, reste;

		public Retour(int instrument, int chant, int reste) {
			this.instrument = instrument;
			this.chant = chant;
			this.reste = reste;
		}

		public Retour(PacketBuffer buf) {
			this.instrument = buf.readByte();
			this.chant = buf.readByte();
			this.reste = buf.readVarInt();
		}

		public static void encode(Retour m, PacketBuffer buf) {
			buf.writeByte(m.instrument);
			buf.writeByte(m.chant);
			buf.writeVarInt(m.reste);
		}

		public static void handle(Retour m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
					() -> () -> net.mcreator.lemopemod.musique.client.InstrumentScreen.retour(m.instrument, m.chant, m.reste)));
			c.setPacketHandled(true);
		}
	}

	/** Appelé par le bloc, côté client : ouvre l'interface de l'instrument. */
	public static void ouvrir(int instrument, BlockPos pos) {
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> net.mcreator.lemopemod.musique.client.InstrumentScreen.ouvrir(instrument, pos));
	}
}
