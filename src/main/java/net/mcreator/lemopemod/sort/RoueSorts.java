package net.mcreator.lemopemod.sort;

import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;

import net.mcreator.lemopemod.sort.forge.Recette;
import net.mcreator.lemopemod.sort.forge.GlypheNecro;
import net.mcreator.lemopemod.sort.forge.ForgeObjets;
import net.mcreator.lemopemod.item.Batonnecromancien1Item;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import javax.annotation.Nullable;

import java.util.function.Supplier;

/**
 * Roue des sorts du bâton nécromancien : 4 emplacements pour le sort du clic droit.
 * La touche R (réglable) passe au sort suivant. Le bouton "lier" de la fenêtre du bâton
 * range le livre de la case "clic droit" dans l'emplacement actif de la roue.
 * Le sort du maj + clic droit reste un sort fixe à part (un 5e sort).
 *
 * Fonctionnement : le sort actif est toujours copié dans spawn_necomancien2 (la variable que lit le bâton),
 * donc tous les sorts existants marchent sans changement.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class RoueSorts extends Lemopemodv2ModElements.ModElement {
	public static final int TAILLE = 4;
	/** Valeurs spéciales du message Tourner : demander l'état de la roue, ou choisir directement l'emplacement CHOIX + n. */
	public static final int DEMANDE = 0, CHOIX = 10;
	/** À partir de ce numéro : le Grimoire forgé rangé dans l'emplacement (numéro - FORGE) de la roue. */
	public static final int FORGE = 100;
	private static final String CLE = "lemope_roue", ACTIF = "lemope_roue_actif", GRAVE = "lemope_roue_forge_", GLYPHES = "lemope_glyphes_necro";

	public static final String[] NOMS = {"aucun", "Mini squelettes I", "Mini squelettes II", "Mini squelettes III", "Dragon des Os",
			"Monture squelettique", "Char squelettique", "Loups squelettiques", "Squelette fermier", "Coffre vivant", "Malédiction",
			"Emprisonnement", "Armée d'os", "Drain de vie", "Zone de dégâts", "Épée squelettique", "Armure squelettique", "Transmutation"};

	public RoueSorts(Lemopemodv2ModElements instance) {
		super(instance, 3);
		elements.addNetworkMessage(Tourner.class, Tourner::encode, Tourner::new, Tourner::handle);
		elements.addNetworkMessage(Etat.class, Etat::encode, Etat::new, Etat::handle);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		net.mcreator.lemopemod.sort.client.RoueSortsClient.init();
	}

	/** Les données de la roue, gardées même après la mort du joueur. */
	private static CompoundNBT donnees(PlayerEntity p) {
		CompoundNBT persiste = p.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		p.getPersistentData().put(PlayerEntity.PERSISTED_NBT_TAG, persiste);
		return persiste;
	}

	public static String nom(int id) {
		return id > 0 && id < NOMS.length ? NOMS[id] : "vide";
	}

	/** Le sort forgé gravé dans cet emplacement de la roue, ou null. */
	@Nullable
	public static Recette forge(PlayerEntity p, int place) {
		return Recette.lire(donnees(p).getCompound(GRAVE + place));
	}

	/** Le nom du sort, en comptant les Grimoires forgés de ce joueur. */
	private static String nom(PlayerEntity p, int id) {
		if (id < FORGE)
			return nom(id);
		Recette r = forge(p, id - FORGE);
		return r == null ? "vide" : r.nom;
	}

	/** Les glyphes de forge connus (un bit par glyphe). */
	public static int glyphes(PlayerEntity p) {
		return donnees(p).getInt(GLYPHES) | GlypheNecro.DE_BASE;
	}

	public static void apprendre(ServerPlayerEntity p, int bits) {
		donnees(p).putInt(GLYPHES, glyphes(p) | bits);
		envoyerEtat(p);
	}

	public static void oublier(ServerPlayerEntity p) {
		donnees(p).remove(GLYPHES);
		envoyerEtat(p);
	}

	/** Envoie au joueur sa roue, ses sorts forgés et ses glyphes. */
	public static void envoyerEtat(ServerPlayerEntity p) {
		tourner(p, DEMANDE);
	}

	/** Numéro du sort d'un livre (0 = pas un livre de sort). Mêmes numéros que le bâton. */
	public static int idDuLivre(net.minecraft.item.ItemStack livre) {
		if (livre.isEmpty())
			return 0;
		if (ForgeObjets.recette(livre) != null)
			return FORGE;
		net.minecraft.item.Item i = livre.getItem();
		if (i == net.mcreator.lemopemod.item.LivreminionsqueletteT1Item.block)
			return 1;
		if (i == net.mcreator.lemopemod.item.LivreminionsqueletteT2Item.block)
			return 2;
		if (i == net.mcreator.lemopemod.item.LivreminionsqueletteT3Item.block)
			return 3;
		if (i == net.mcreator.lemopemod.item.LivrenecromanciedragonsquelettiqueItem.block)
			return 4;
		if (i == net.mcreator.lemopemod.item.LivrenecromanciemonturesquelettiqueItem.block)
			return 5;
		if (i == net.mcreator.lemopemod.item.LivrenecromanciecharsquelettiqueItem.block)
			return 6;
		if (i == net.mcreator.lemopemod.item.LivrenecromancienloupssquelettiqueItem.block)
			return 7;
		if (i == net.mcreator.lemopemod.item.LivrenecromancienfermiersquelettiqueItem.block)
			return 8;
		if (i == net.mcreator.lemopemod.item.LivrenecromancieinvocationchestsqueletiqueItem.block)
			return 9;
		if (i == net.mcreator.lemopemod.item.LivresortmaledictionnecromancienItem.block)
			return 10;
		if (i == net.mcreator.lemopemod.item.LivresortemprisonementnecromancieItem.block)
			return 11;
		if (i == net.mcreator.lemopemod.item.LivresortgenerateurdesqueletteultraagressifItem.block)
			return 12;
		if (i == net.mcreator.lemopemod.item.LivresortdrenagedevienecromancienItem.block)
			return 13;
		if (i == net.mcreator.lemopemod.item.LivresortdezonededegatnecromancienItem.block)
			return 14;
		if (i == net.mcreator.lemopemod.item.LivrenecromancienepeesquelettiqueItem.block)
			return 15;
		if (i == net.mcreator.lemopemod.item.LivresortnecromancienarmuresquelettiqueItem.block)
			return 16;
		if (i == net.mcreator.lemopemod.item.LivresortdetransmutationnecromancienItem.block)
			return 17;
		return 0;
	}

	/**
	 * L'autel lie les livres posés dans la roue (case vide = on garde l'ancien sort de cet emplacement).
	 * Un Grimoire forgé est recopié dans l'emplacement : le joueur peut reprendre son livre.
	 */
	public static void lier(ServerPlayerEntity p, net.minecraft.item.ItemStack[] livres) {
		CompoundNBT d = donnees(p);
		int[] roue = d.getIntArray(CLE);
		if (roue.length != TAILLE)
			roue = new int[TAILLE];
		int actif = Math.floorMod(d.getInt(ACTIF), TAILLE);
		Lemopemodv2ModVariables.PlayerVariables v = Lemopemodv2ModVariables.pv(p);
		if (roue[actif] == 0)
			roue[actif] = (int) v.spawn_necomancien2;
		int lies = 0;
		for (int i = 0; i < TAILLE; i++)
			if (idDuLivre(livres[i]) > 0) {
				roue[i] = idDuLivre(livres[i]);
				if (roue[i] == FORGE) {
					d.put(GRAVE + i, ForgeObjets.recette(livres[i]).ecrire());
					roue[i] = FORGE + i;
				}
				lies++;
			}
		d.putIntArray(CLE, roue);
		v.spawn_necomancien2 = roue[actif];
		p.getPersistentData().putDouble("spawn_necomancien2", roue[actif]);
		// un seul sort actif : clic droit et maj + clic droit lancent le même (plus de sort "maj" à part)
		v.spawn_necomancien = roue[actif];
		p.getPersistentData().putDouble("spawn_necomancien", roue[actif]);
		v.syncPlayerVariables(p);
		Lemopemodv2Mod.PACKET_HANDLER.send(net.minecraftforge.fml.network.PacketDistributor.PLAYER.with(() -> p), new Etat(p, roue, actif));
		if (lies == 0) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Pose au moins un livre de sort."), true);
			return;
		}
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "" + lies + " sort(s) lié(s). " + TextFormatting.GRAY
				+ "Maintiens R avec le bâton pour choisir."), true);
		p.world.playSound(null, p.getPosition(), SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 0.8f, 0.7f);
		if (p.world instanceof net.minecraft.world.server.ServerWorld)
			((net.minecraft.world.server.ServerWorld) p.world).spawnParticle(net.minecraft.particles.ParticleTypes.SOUL, p.getPosX(), p.getPosY() + 1,
					p.getPosZ(), 20, 0.4, 0.6, 0.4, 0.03);
	}

	/** Côté serveur : passe au sort suivant de la roue. */
	public static void tourner(ServerPlayerEntity p, int sens) {
		CompoundNBT d = donnees(p);
		int[] roue = d.getIntArray(CLE);
		if (roue.length != TAILLE)
			roue = new int[TAILLE];
		int actif = Math.floorMod(d.getInt(ACTIF), TAILLE);
		Lemopemodv2ModVariables.PlayerVariables v = Lemopemodv2ModVariables.pv(p);
		// garder le sort actuellement lié (peut venir du bouton "lier")
		roue[actif] = (int) v.spawn_necomancien2;
		if (sens == DEMANDE) {
			d.putIntArray(CLE, roue);
			Lemopemodv2Mod.PACKET_HANDLER.send(net.minecraftforge.fml.network.PacketDistributor.PLAYER.with(() -> p), new Etat(p, roue, actif));
			return;
		}
		if (sens >= CHOIX && sens < CHOIX + TAILLE)
			actif = sens - CHOIX;
		else
			actif = Math.floorMod(actif + (sens < 0 ? -1 : 1), TAILLE);
		d.putIntArray(CLE, roue);
		d.putInt(ACTIF, actif);
		v.spawn_necomancien2 = roue[actif];
		p.getPersistentData().putDouble("spawn_necomancien2", roue[actif]);
		// un seul sort actif : clic droit et maj + clic droit lancent le même (plus de sort "maj" à part)
		v.spawn_necomancien = roue[actif];
		p.getPersistentData().putDouble("spawn_necomancien", roue[actif]);
		v.syncPlayerVariables(p);
		StringBuilder ligne = new StringBuilder();
		for (int i = 0; i < TAILLE; i++) {
			ligne.append(i == actif ? TextFormatting.GOLD + "" + TextFormatting.BOLD + "◆ " : TextFormatting.DARK_GRAY + "◇ ");
			if (i == actif)
				ligne.append(nom(p, roue[i])).append(TextFormatting.RESET).append("  ");
		}
		p.sendStatusMessage(new StringTextComponent(TextFormatting.DARK_RED + "Sort " + (actif + 1) + "/" + TAILLE + " : " + ligne), true);
		p.world.playSound(null, p.getPosition(), SoundEvents.UI_BUTTON_CLICK, SoundCategory.PLAYERS, 0.4f, 0.6f + actif * 0.15f);
		Lemopemodv2Mod.PACKET_HANDLER.send(net.minecraftforge.fml.network.PacketDistributor.PLAYER.with(() -> p), new Etat(p, roue, actif));
	}

	/** Serveur -> joueur : contenu de la roue (pour l'afficher). */
	public static class Etat {
		final int[] roue;
		final int actif, glyphes;
		final CompoundNBT forges;

		public Etat(PlayerEntity p, int[] roue, int actif) {
			this.roue = roue;
			this.actif = actif;
			this.glyphes = glyphes(p);
			this.forges = new CompoundNBT();
			for (int i = 0; i < TAILLE; i++) {
				Recette r = forge(p, i);
				if (r != null)
					forges.put("" + i, r.ecrire());
			}
		}

		public Etat(PacketBuffer buf) {
			this.roue = buf.readVarIntArray(TAILLE);
			this.actif = buf.readVarInt();
			this.glyphes = buf.readVarInt();
			this.forges = buf.readCompoundTag();
		}

		public static void encode(Etat m, PacketBuffer buf) {
			buf.writeVarIntArray(m.roue);
			buf.writeVarInt(m.actif);
			buf.writeVarInt(m.glyphes);
			buf.writeCompoundTag(m.forges);
		}

		public static void handle(Etat m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
					() -> () -> net.mcreator.lemopemod.sort.client.RoueSortsClient.recevoir(m.roue, m.actif, m.glyphes, m.forges)));
			c.setPacketHandled(true);
		}
	}

	public static class Tourner {
		final int sens;

		public Tourner(int sens) {
			this.sens = sens;
		}

		public Tourner(PacketBuffer buf) {
			this.sens = buf.readByte();
		}

		public static void encode(Tourner m, PacketBuffer buf) {
			buf.writeByte(m.sens);
		}

		public static void handle(Tourner m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p != null && (m.sens == DEMANDE || p.getHeldItemMainhand().getItem() == Batonnecromancien1Item.block
						|| p.getHeldItemOffhand().getItem() == Batonnecromancien1Item.block))
					tourner(p, m.sens);
			});
			c.setPacketHandled(true);
		}
	}

	public static void envoyer(int sens) {
		// sens : 1 suivant, -1 précédent, DEMANDE, ou CHOIX + emplacement
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Tourner(sens));
	}
}
