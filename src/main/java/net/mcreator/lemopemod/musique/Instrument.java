package net.mcreator.lemopemod.musique;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvent;
import net.minecraft.particles.IParticleData;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.block.BlockState;

import java.util.function.Predicate;
import java.util.function.BiConsumer;
import java.util.List;
import java.util.ArrayList;

/**
 * Un instrument jouable : ses notes (une touche, un son, une couleur) et ses chants
 * (une suite de notes qui déclenche un effet quand on la joue en entier).
 * Le même code sert pour l'interface (client) et pour la vérification (serveur) :
 * pour ajouter un instrument, il suffit d'en décrire un nouveau dans {@link Instruments}.
 */
public final class Instrument {
	public final int id;
	public final String nom;
	/** Le bloc sur lequel on joue cet instrument (vérifié par le serveur). */
	public final Predicate<BlockState> bloc;
	public final List<Note> notes = new ArrayList<>();
	public final List<Chant> chants = new ArrayList<>();

	public Instrument(int id, String nom, Predicate<BlockState> bloc) {
		this.id = id;
		this.nom = nom;
		this.bloc = bloc;
	}

	public Instrument note(String nom, String touche, int codeTouche, SoundEvent son, float hauteur, int couleur) {
		notes.add(new Note(nom, touche, codeTouche, son, hauteur, couleur));
		return this;
	}

	public Instrument chant(String nom, String effet, int rechargeSecondes, IParticleData particule, SoundEvent son,
			BiConsumer<ServerPlayerEntity, BlockPos> action, int... suite) {
		chants.add(new Chant(nom, effet, rechargeSecondes * 20, particule, son, action, suite));
		return this;
	}

	public static final class Note {
		public final String nom, touche;
		/** Code GLFW de la touche (position physique : même place en AZERTY et QWERTY). */
		public final int codeTouche;
		public final SoundEvent son;
		public final float hauteur;
		public final int couleur;

		Note(String nom, String touche, int codeTouche, SoundEvent son, float hauteur, int couleur) {
			this.nom = nom;
			this.touche = touche;
			this.codeTouche = codeTouche;
			this.son = son;
			this.hauteur = hauteur;
			this.couleur = couleur;
		}
	}

	public static final class Chant {
		public final String nom, effet;
		public final int recharge;
		public final IParticleData particule;
		public final SoundEvent son;
		public final BiConsumer<ServerPlayerEntity, BlockPos> action;
		public final int[] suite;

		Chant(String nom, String effet, int recharge, IParticleData particule, SoundEvent son, BiConsumer<ServerPlayerEntity, BlockPos> action,
				int[] suite) {
			this.nom = nom;
			this.effet = effet;
			this.recharge = recharge;
			this.particule = particule;
			this.son = son;
			this.action = action;
			this.suite = suite;
		}

		/**
		 * Combien de notes du chant sont déjà jouées : la plus longue fin de l'historique
		 * qui est aussi le début du chant. Égal à suite.length quand le chant est complet.
		 */
		public int progression(int[] hist, int n) {
			for (int k = Math.min(n, suite.length); k > 0; k--) {
				boolean ok = true;
				for (int j = 0; j < k && ok; j++)
					ok = hist[n - k + j] == suite[j];
				if (ok)
					return k;
			}
			return 0;
		}
	}
}
