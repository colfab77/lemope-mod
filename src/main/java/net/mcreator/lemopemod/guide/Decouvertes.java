package net.mcreator.lemopemod.guide;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.ResourceLocation;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.command.Commands;

import net.mcreator.lemopemod.equilibre.Puissance;
import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.util.ArrayList;

/**
 * Les créatures du mod que chaque joueur a découvertes, pour le bestiaire (guide/bestiaire.json).
 *
 * Une créature est découverte quand le joueur la regarde d'assez près, lui parle, la frappe ou se fait frapper par elle.
 * Ses points faibles et son butin ne se lisent qu'après une victoire, comptée à tous ceux qui l'ont blessée.
 * Gardé sur le joueur (survit à la mort), dans « lemope_bestiaire » : id -> { k : vaincues, v : vie, a : attaque, d : armure, t : tout dévoilé }.
 * Essais : /bestiaire tout, /bestiaire vider.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Decouvertes extends Lemopemodv2ModElements.ModElement {
	private static final String CLE = "lemope_bestiaire";
	/** Sur la créature : les joueurs qui l'ont blessée. */
	private static final String ASSAILLANTS = "lemope_assaillants";
	private static final double LOIN = 48;
	/** Elles se font passer pour autre chose : les regarder ne suffit pas, il faut tomber dans le piège. */
	private static final Set<String> DEGUISEES = new HashSet<>(Arrays.asList("mimique", "hippodesable", "noel_cadeau"));

	public Decouvertes(Lemopemodv2ModElements instance) {
		super(instance, 9792);
		elements.addNetworkMessage(VersJoueur.class, VersJoueur::encode, VersJoueur::new, VersJoueur::handle);
		MinecraftForge.EVENT_BUS.register(this);
	}

	// ---------------------------------------------------------------- ce que le joueur connait
	private static CompoundNBT donnees(PlayerEntity p) {
		CompoundNBT persiste = p.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		p.getPersistentData().put(PlayerEntity.PERSISTED_NBT_TAG, persiste);
		CompoundNBT d = persiste.getCompound(CLE);
		persiste.put(CLE, d);
		return d;
	}

	/** L'identifiant d'une créature du mod, ou null. */
	private static String nom(Entity e) {
		ResourceLocation id = e instanceof LivingEntity && !(e instanceof PlayerEntity) ? e.getType().getRegistryName() : null;
		return id != null && "lemopemodv2".equals(id.getNamespace()) ? id.getPath() : null;
	}

	private static double attribut(LivingEntity e, net.minecraft.entity.ai.attributes.Attribute a) {
		ModifiableAttributeInstance i = e.getAttribute(a);
		return i == null ? 0 : i.getBaseValue();
	}

	private static void noter(PlayerEntity joueur, Entity e, boolean vaincue) {
		String id = nom(e);
		if (id == null || !(joueur instanceof ServerPlayerEntity) || joueur instanceof FakePlayer || joueur.isSpectator())
			return;
		CompoundNBT tout = donnees(joueur);
		boolean neuve = !tout.contains(id);
		if (!neuve && !vaincue)
			return;
		CompoundNBT m = tout.getCompound(id);
		LivingEntity l = (LivingEntity) e;
		m.putInt("v", Math.max(m.getInt("v"), (int) Math.round(Puissance.vie(l))));
		m.putInt("a", Math.max(m.getInt("a"), (int) Math.round(Puissance.coup(l))));
		m.putInt("d", Math.max(m.getInt("d"), (int) Math.round(attribut(l, Attributes.ARMOR))));
		if (vaincue)
			m.putInt("k", m.getInt("k") + 1);
		tout.put(id, m);
		CompoundNBT envoi = new CompoundNBT();
		envoi.put(id, m);
		envoyer((ServerPlayerEntity) joueur, false, neuve, envoi);
	}

	private static void envoyer(ServerPlayerEntity p, boolean tout, boolean neuve, CompoundNBT mobs) {
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), new VersJoueur(tout, neuve, mobs));
	}

	private static boolean voit(PlayerEntity p, LivingEntity e) {
		if (!e.isAlive() || e.isInvisibleToPlayer(p))
			return false;
		double portee = Math.min(LOIN, 12 + 4 * Math.max(e.getWidth(), e.getHeight()));
		Vector3d vers = new Vector3d(e.getPosX(), e.getPosYHeight(0.5), e.getPosZ()).subtract(p.getEyePosition(1F));
		if (vers.lengthSquared() > portee * portee)
			return false;
		return vers.normalize().dotProduct(p.getLookVec()) > 0.75 && p.canEntityBeSeen(e);
	}

	// ---------------------------------------------------------------- les rencontres
	@SubscribeEvent
	public void regarder(TickEvent.PlayerTickEvent event) {
		PlayerEntity p = event.player;
		if (event.phase != TickEvent.Phase.END || p.world.isRemote || (p.ticksExisted + p.getEntityId()) % 20 != 0)
			return;
		CompoundNBT connues = donnees(p);
		for (LivingEntity e : p.world.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(LOIN), x -> {
			String id = nom(x);
			return id != null && !connues.contains(id) && !DEGUISEES.contains(id);
		}))
			if (voit(p, e))
				noter(p, e, false);
	}

	@SubscribeEvent
	public void parler(PlayerInteractEvent.EntityInteract event) {
		if (!event.getWorld().isRemote && !DEGUISEES.contains(String.valueOf(nom(event.getTarget()))))
			noter(event.getPlayer(), event.getTarget(), false);
	}

	@SubscribeEvent
	public void frapper(LivingDamageEvent event) {
		LivingEntity victime = event.getEntityLiving();
		Entity auteur = maitre(event.getSource().getTrueSource());
		if (victime.world.isRemote || auteur == null)
			return;
		if (auteur instanceof PlayerEntity && nom(victime) != null) {
			CompoundNBT qui = victime.getPersistentData().getCompound(ASSAILLANTS);
			qui.putBoolean(auteur.getCachedUniqueIdString(), true);
			victime.getPersistentData().put(ASSAILLANTS, qui);
			// les coups d'une bête comptent pour la victoire, mais ne font pas découvrir de loin
			if (auteur == event.getSource().getTrueSource())
				noter((PlayerEntity) auteur, victime, false);
		}
		if (victime instanceof PlayerEntity)
			noter((PlayerEntity) victime, event.getSource().getTrueSource(), false);
	}

	/** Le coup d'une bête apprivoisée est celui de son maître. */
	private static Entity maitre(Entity e) {
		return e instanceof TameableEntity && ((TameableEntity) e).isTamed() ? ((TameableEntity) e).getOwner() : e;
	}

	/** En dernier : d'autres peuvent encore empêcher cette mort. */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void vaincre(LivingDeathEvent event) {
		LivingEntity victime = event.getEntityLiving();
		if (victime.world.isRemote || nom(victime) == null)
			return;
		Entity auteur = maitre(event.getSource().getTrueSource());
		CompoundNBT qui = victime.getPersistentData().getCompound(ASSAILLANTS);
		for (PlayerEntity p : new ArrayList<>(victime.world.getPlayers()))
			if (p == auteur || qui.contains(p.getCachedUniqueIdString()) && p.getDistanceSq(victime) < 96 * 96)
				noter(p, victime, true);
	}

	@SubscribeEvent
	public void arriver(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getPlayer() instanceof ServerPlayerEntity)
			envoyer((ServerPlayerEntity) event.getPlayer(), true, false, donnees(event.getPlayer()));
	}

	// ---------------------------------------------------------------- essais
	@SubscribeEvent
	public void commandes(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("bestiaire").requires(s -> s.hasPermissionLevel(2)) //
				.then(Commands.literal("tout").executes(c -> remplir(c.getSource().asPlayer(), true))) //
				.then(Commands.literal("vider").executes(c -> remplir(c.getSource().asPlayer(), false))));
	}

	private static int remplir(ServerPlayerEntity p, boolean tout) {
		CompoundNBT d = donnees(p);
		if (tout) {
			for (ResourceLocation id : ForgeRegistries.ENTITIES.getKeys())
				if ("lemopemodv2".equals(id.getNamespace())) {
					CompoundNBT m = d.getCompound(id.getPath());
					m.putInt("t", 1);
					d.put(id.getPath(), m);
				}
		} else
			for (String id : new HashSet<>(d.keySet()))
				d.remove(id);
		envoyer(p, true, false, d);
		p.sendStatusMessage(new StringTextComponent(tout ? "Bestiaire rempli." : "Bestiaire vidé."), false);
		return 1;
	}

	// ---------------------------------------------------------------- reseau
	/** Serveur -> joueur : tout le bestiaire (à la connexion), ou une seule créature. */
	public static class VersJoueur {
		final boolean tout, neuve;
		final CompoundNBT mobs;

		public VersJoueur(boolean tout, boolean neuve, CompoundNBT mobs) {
			this.tout = tout;
			this.neuve = neuve;
			// une copie : en solo, le message n'est pas toujours recopié
			this.mobs = mobs.copy();
		}

		public VersJoueur(PacketBuffer buf) {
			this.tout = buf.readBoolean();
			this.neuve = buf.readBoolean();
			CompoundNBT d = buf.readCompoundTag();
			this.mobs = d == null ? new CompoundNBT() : d;
		}

		public static void encode(VersJoueur m, PacketBuffer buf) {
			buf.writeBoolean(m.tout);
			buf.writeBoolean(m.neuve);
			buf.writeCompoundTag(m.mobs);
		}

		public static void handle(VersJoueur m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> DecouvertesClient.recevoir(m.tout, m.neuve, m.mobs)));
			c.setPacketHandled(true);
		}
	}
}
