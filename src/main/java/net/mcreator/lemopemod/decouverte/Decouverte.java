package net.mcreator.lemopemod.decouverte;

import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.command.Commands;

import net.mcreator.lemopemod.portail.PortailArcanum;
import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;
import java.util.UUID;
import java.util.Map;
import java.util.HashSet;
import java.util.HashMap;

/**
 * Les lieux que chaque joueur a decouverts : une grande annonce la premiere fois dans un biome du mod, son nom seul ensuite,
 * et une scene a la toute premiere entree dans Arcanum Mortem. Le dessin et les sons sont dans client/.
 *
 * Garde sur le joueur (survit a la mort), dans « lemope_lieux ». Essais : /lieux vider, /lieux voir <biome ou arcanum>.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Decouverte extends Lemopemodv2ModElements.ModElement {
	private static final String CLE = "lemope_lieux", MONDE = "monde";
	/** Le meme nom ne revient pas avant 2 minutes : on peut longer une frontiere tranquille. */
	private static final int REPOS = 2400;
	/** Genre d'annonce. */
	public static final int PASSAGE = 0, PREMIERE = 1, ARCANUM = 2;

	/** Ce que le serveur retient d'un joueur connecte. */
	private static final class Etat {
		Lieu vu, affiche;
		final Map<Lieu, Integer> quand = new HashMap<>();
	}

	private static final Map<UUID, Etat> ETATS = new HashMap<>();

	public Decouverte(Lemopemodv2ModElements instance) {
		super(instance, 9830);
		elements.addNetworkMessage(VersJoueur.class, VersJoueur::encode, VersJoueur::new, VersJoueur::handle);
		MinecraftForge.EVENT_BUS.register(this);
	}

	private static CompoundNBT donnees(PlayerEntity p) {
		CompoundNBT persiste = p.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		p.getPersistentData().put(PlayerEntity.PERSISTED_NBT_TAG, persiste);
		CompoundNBT d = persiste.getCompound(CLE);
		persiste.put(CLE, d);
		return d;
	}

	/** Ce joueur est-il deja alle dans ce lieu ? */
	public static boolean connait(PlayerEntity p, Lieu l) {
		return donnees(p).getBoolean(l.id);
	}

	/** Combien de lieux ce joueur connait. */
	public static int connus(PlayerEntity p) {
		CompoundNBT d = donnees(p);
		int n = 0;
		for (Lieu l : Lieu.values())
			if (d.getBoolean(l.id))
				n++;
		return n;
	}

	private static void envoyer(ServerPlayerEntity p, int genre, int lieu, int n) {
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), new VersJoueur(genre, lieu, n));
	}

	/** Le joueur vient d'entrer dans Arcanum Mortem. Vrai si c'est la premiere fois : la scene se lance. */
	public static boolean arriver(ServerPlayerEntity p) {
		CompoundNBT d = donnees(p);
		if (d.getBoolean(MONDE) || p instanceof FakePlayer)
			return false;
		d.putBoolean(MONDE, true);
		// l'ecran est noir pendant 5 secondes : rien ne doit pouvoir le tuer
		p.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 200, 4, false, false));
		envoyer(p, ARCANUM, 0, 0);
		return true;
	}

	@SubscribeEvent
	public void marcher(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayerEntity) || event.player instanceof FakePlayer
				|| (event.player.ticksExisted + event.player.getEntityId()) % 20 != 0)
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) event.player;
		if (p.isSpectator() || !p.isAlive())
			return;
		if (p.world.getDimensionKey() == PortailArcanum.ARCANUM)
			arriver(p);
		ResourceLocation id = p.world.getBiome(p.getPosition()).getRegistryName();
		Lieu ici = id != null && "lemopemodv2".equals(id.getNamespace()) ? Lieu.de(id.getPath()) : null;
		Etat etat = ETATS.computeIfAbsent(p.getUniqueID(), k -> new Etat());
		// il faut y etre depuis une seconde au moins
		boolean installe = ici == etat.vu;
		etat.vu = ici;
		if (!installe || ici == etat.affiche)
			return;
		etat.affiche = ici;
		if (ici == null)
			return;
		int now = p.server.getTickCounter();
		CompoundNBT d = donnees(p);
		if (!d.getBoolean(ici.id)) {
			d.putBoolean(ici.id, true);
			envoyer(p, PREMIERE, ici.ordinal(), connus(p));
		} else if (now - etat.quand.getOrDefault(ici, now - REPOS) >= REPOS)
			envoyer(p, PASSAGE, ici.ordinal(), 0);
		else
			return;
		etat.quand.put(ici, now);
	}

	@SubscribeEvent
	public void partir(PlayerEvent.PlayerLoggedOutEvent event) {
		ETATS.remove(event.getPlayer().getUniqueID());
	}

	// ---------------------------------------------------------------- essais
	@SubscribeEvent
	public void commandes(RegisterCommandsEvent event) {
		com.mojang.brigadier.builder.LiteralArgumentBuilder<net.minecraft.command.CommandSource> voir = Commands.literal("voir");
		voir.then(Commands.literal("arcanum").executes(c -> montrer(c.getSource().asPlayer(), ARCANUM, 0)));
		for (Lieu l : Lieu.values())
			voir.then(Commands.literal(l.id).executes(c -> montrer(c.getSource().asPlayer(), PREMIERE, l.ordinal())) //
					.then(Commands.literal("passage").executes(c -> montrer(c.getSource().asPlayer(), PASSAGE, l.ordinal()))));
		event.getDispatcher().register(Commands.literal("lieux").requires(s -> s.hasPermissionLevel(2)).then(voir) //
				.then(Commands.literal("vider").executes(c -> vider(c.getSource().asPlayer()))));
	}

	private static int montrer(ServerPlayerEntity p, int genre, int lieu) {
		envoyer(p, genre, lieu, lieu + 1);
		return 1;
	}

	private static int vider(ServerPlayerEntity p) {
		CompoundNBT d = donnees(p);
		for (String k : new HashSet<>(d.keySet()))
			d.remove(k);
		ETATS.remove(p.getUniqueID());
		p.sendStatusMessage(new StringTextComponent("Lieux oubliés : tout est à redécouvrir."), false);
		return 1;
	}

	// ---------------------------------------------------------------- reseau
	/** Serveur -> joueur : une annonce a montrer. */
	public static class VersJoueur {
		final int genre, lieu, n;

		public VersJoueur(int genre, int lieu, int n) {
			this.genre = genre;
			this.lieu = lieu;
			this.n = n;
		}

		public VersJoueur(PacketBuffer buf) {
			this(buf.readByte(), buf.readByte(), buf.readByte());
		}

		public static void encode(VersJoueur m, PacketBuffer buf) {
			buf.writeByte(m.genre);
			buf.writeByte(m.lieu);
			buf.writeByte(m.n);
		}

		public static void handle(VersJoueur m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
					() -> () -> net.mcreator.lemopemod.decouverte.client.Annonces.recevoir(m.genre, m.lieu, m.n)));
			c.setPacketHandled(true);
		}
	}
}
