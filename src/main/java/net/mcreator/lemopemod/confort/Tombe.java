package net.mcreator.lemopemod.confort;

import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.storage.WorldSavedData;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tags.FluidTags;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.fluid.Fluids;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.item.ExperienceOrbEntity;
import net.minecraft.command.Commands;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;
import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * La pierre tombale : a la mort d'un joueur, une tombe se dresse sur place et garde ses objets et son experience, sans limite de temps.
 * Les coordonnees sont gravees dessus, rappelees dans le chat au retour, et par la commande « /tombe ». Une boussole y mene
 * (« /tombe oublier » l'eteint pour les tombes actuelles).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class Tombe extends Lemopemodv2ModElements.ModElement {
	/** Autour de la mort, on cherche une place libre jusqu'a cette distance. */
	private static final int RAYON = 5;
	public static Block bloc;
	public static TileEntityType<TombeTE> tombeTE;

	// le temps d'une mort, entre les trois evenements qui la racontent
	private final Map<UUID, IdentityHashMap<ItemStack, Integer>> places = new HashMap<>();
	private final Map<UUID, Integer> experience = new HashMap<>();
	/** Le dernier endroit sur ou chacun a pose le pied : la tombe y va si on meurt dans le vide ou au fond de la lave. */
	private final Map<UUID, Lieu> dernierSol = new HashMap<>();

	public Tombe(Lemopemodv2ModElements instance) {
		super(instance, 9800);
		FMLJavaModLoadingContext.get().getModEventBus().register(new EnregistrementTE());
		MinecraftForge.EVENT_BUS.register(this);
		elements.addNetworkMessage(Boussole.class, Boussole::encode, Boussole::new, Boussole::handle);
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> bloc = new TombeBlock());
	}

	private static class EnregistrementTE {
		@SubscribeEvent
		public void tileEntities(RegistryEvent.Register<TileEntityType<?>> event) {
			tombeTE = TileEntityType.Builder.create(TombeTE::new, bloc).build(null);
			tombeTE.setRegistryName("tombe");
			event.getRegistry().register(tombeTE);
		}
	}

	private static class Lieu {
		final String monde;
		final BlockPos pos;
		/** Le joueur ne veut plus que la boussole la montre. */
		boolean oubliee;

		Lieu(World w, BlockPos pos) {
			this(monde(w), pos);
		}

		Lieu(String monde, BlockPos pos) {
			this.monde = monde;
			this.pos = pos;
		}
	}

	private static String monde(World w) {
		return w.getDimensionKey().getLocation().toString();
	}

	public static String nomDuMonde(String monde) {
		switch (monde) {
			case "minecraft:overworld" :
				return "monde normal";
			case "minecraft:the_nether" :
				return "Nether";
			case "minecraft:the_end" :
				return "End";
			case "lemopemodv2:arcanum_mortem" :
				return "Arcanum Mortem";
			default :
				return monde.substring(monde.indexOf(':') + 1).replace('_', ' ');
		}
	}

	// ------------------------------------------------------------------ la mort

	private static boolean joueur(Object e) {
		return e instanceof ServerPlayerEntity && !(e instanceof FakePlayer);
	}

	@SubscribeEvent
	public void sol(TickEvent.PlayerTickEvent e) {
		if (e.phase != TickEvent.Phase.END || !joueur(e.player) || e.player.ticksExisted % 10 != 0 || !e.player.isAlive() || !e.player.isOnGround()
				|| e.player.isInLava())
			return;
		dernierSol.put(e.player.getUniqueID(), new Lieu(e.player.world, e.player.getPosition()));
	}

	/** Mort certaine (personne ne l'a annulee) : on note la case de chaque objet avant que l'inventaire ne se vide. */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void mort(LivingDeathEvent e) {
		if (!joueur(e.getEntityLiving()))
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) e.getEntityLiving();
		IdentityHashMap<ItemStack, Integer> m = new IdentityHashMap<>();
		for (int i = 0; i < p.inventory.getSizeInventory(); i++)
			if (!p.inventory.getStackInSlot(i).isEmpty())
				m.put(p.inventory.getStackInSlot(i), i);
		places.put(p.getUniqueID(), m);
		experience.remove(p.getUniqueID());
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void experience(LivingExperienceDropEvent e) {
		if (!joueur(e.getEntityLiving()))
			return;
		experience.put(e.getEntityLiving().getUniqueID(), e.getDroppedExperience());
		e.setDroppedExperience(0);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void objets(LivingDropsEvent e) {
		if (!joueur(e.getEntityLiving()))
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) e.getEntityLiving();
		ServerWorld w = (ServerWorld) p.world;
		IdentityHashMap<ItemStack, Integer> m = places.remove(p.getUniqueID());
		Integer xp = experience.remove(p.getUniqueID());
		List<TombeTE.Objet> contenu = new ArrayList<>();
		for (ItemEntity i : e.getDrops())
			if (!i.getItem().isEmpty())
				contenu.add(new TombeTE.Objet(i.getItem(), m == null ? -1 : m.getOrDefault(i.getItem(), -1)));
		boolean vide = contenu.isEmpty() && (xp == null || xp == 0);
		Registre r = Registre.de(w);
		// mourir encore et encore les mains vides au meme endroit ne remplit pas le terrain de tombes
		if (vide) {
			Lieu pres = r.pres(p.getUniqueID(), new Lieu(w, p.getPosition()));
			if (pres != null) {
				r.annoncer(p.getUniqueID(), pres);
				return;
			}
		}
		BlockPos ou = place(p, w);
		if (ou != null && w.setBlockState(ou, bloc.getDefaultState().with(TombeBlock.FACING, p.getHorizontalFacing().getOpposite())
				.with(TombeBlock.WATERLOGGED, w.getFluidState(ou).getFluid() == Fluids.WATER), 3)) {
			TileEntity t = w.getTileEntity(ou);
			if (t instanceof TombeTE) {
				((TombeTE) t).remplir(p, contenu, xp == null ? 0 : xp);
				e.getDrops().clear();
				r.ajouter(p.getUniqueID(), new Lieu(w, ou));
				guider(p);
				return;
			}
		}
		// aucune place pour une tombe : les objets tombent comme d'habitude
		dire(p, TextFormatting.GOLD + "Pas de place pour une tombe, tes affaires sont tombées au sol : " + situation(p, new Lieu(w, p.getPosition())));
		if (xp != null && xp > 0)
			w.addEntity(new ExperienceOrbEntity(w, p.getPosX(), p.getPosY(), p.getPosZ(), xp));
	}

	// ------------------------------------------------------------------ ou poser la tombe

	private static boolean lave(World w, BlockPos p) {
		return w.getFluidState(p).isTagged(FluidTags.LAVA);
	}

	/** Une place que la tombe peut prendre sans rien detruire : air, eau, herbe haute, neige fine, feu. */
	private static boolean libre(World w, BlockPos p) {
		if (p.getY() < 1 || p.getY() >= w.getHeight())
			return false;
		BlockState s = w.getBlockState(p);
		return !s.hasTileEntity() && (s.getBlock().isAir(s, w, p) || s.getMaterial().isReplaceable());
	}

	private BlockPos place(ServerPlayerEntity p, ServerWorld w) {
		BlockPos d = p.getPosition();
		// mort en l'air ou dans l'eau : la tombe descend jusqu'au sol
		while (libre(w, d) && libre(w, d.down()) && !lave(w, d.down()))
			d = d.down();
		boolean lave = lave(w, d) || lave(w, d.down());
		if (lave || d.getY() <= 1) {
			Lieu sol = dernierSol.get(p.getUniqueID());
			if (sol != null && sol.monde.equals(monde(w)) && (!lave || sol.pos.withinDistance(p.getPosition(), 48)))
				d = sol.pos;
			else if (lave) // trop loin de la rive : elle flotte sur la lave
				while (lave(w, d) && d.getY() < w.getHeight() - 1)
					d = d.up();
			else
				d = new BlockPos(d.getX(), Math.max(d.getY(), 1), d.getZ());
		}
		BlockPos mieux = null;
		double note = Double.MAX_VALUE;
		for (BlockPos q : BlockPos.getAllInBoxMutable(d.add(-RAYON, -RAYON, -RAYON), d.add(RAYON, RAYON, RAYON))) {
			// pas BlockPos.distanceSq, qui mesure depuis le centre et decale la tombe d'un bloc
			int dx = q.getX() - d.getX(), dy = q.getY() - d.getY(), dz = q.getZ() - d.getZ();
			double n = dx * dx + dy * dy + dz * dz;
			if (n >= note || !libre(w, q))
				continue;
			if (lave(w, q))
				n += 300;
			if (libre(w, q.down()) || q.getY() == 1)
				n += 100; // de preference posee sur quelque chose
			if (n < note) {
				note = n;
				mieux = q.toImmutable();
			}
		}
		return mieux;
	}

	// ------------------------------------------------------------------ les coordonnees

	private static String situation(ServerPlayerEntity p, Lieu l) {
		String s = TextFormatting.YELLOW + "X " + l.pos.getX() + "  Y " + l.pos.getY() + "  Z " + l.pos.getZ() + TextFormatting.GRAY + " (" + nomDuMonde(l.monde);
		if (l.monde.equals(monde(p.world))) {
			double dx = l.pos.getX() + 0.5 - p.getPosX(), dz = l.pos.getZ() + 0.5 - p.getPosZ();
			int n = (int) Math.sqrt(dx * dx + dz * dz);
			String[] sens = {"au sud", "au sud-ouest", "à l'ouest", "au nord-ouest", "au nord", "au nord-est", "à l'est", "au sud-est"};
			s += n < 3 ? ", juste ici" : ", à " + n + " blocs " + sens[(int) Math.round(Math.toDegrees(Math.atan2(-dx, dz)) / 45) & 7];
		}
		return s + ")";
	}

	private static void dire(ServerPlayerEntity p, String s) {
		p.sendMessage(new StringTextComponent(s), p.getUniqueID());
	}

	@SubscribeEvent
	public void retour(PlayerEvent.PlayerRespawnEvent e) {
		if (!joueur(e.getPlayer()))
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) e.getPlayer();
		guider(p);
		if (e.isEndConquered())
			return;
		Lieu l = Registre.de((ServerWorld) p.world).nouvelle(p.getUniqueID());
		if (l != null)
			dire(p, TextFormatting.GOLD + "Ta tombe t'attend : " + situation(p, l) + TextFormatting.GRAY + " (/tombe pour revoir l'endroit)");
	}

	@SubscribeEvent
	public void connexion(PlayerEvent.PlayerLoggedInEvent e) {
		if (joueur(e.getPlayer()))
			guider((ServerPlayerEntity) e.getPlayer());
	}

	@SubscribeEvent
	public void voyage(PlayerEvent.PlayerChangedDimensionEvent e) {
		if (joueur(e.getPlayer()))
			guider((ServerPlayerEntity) e.getPlayer());
	}

	/** Dit a la boussole du joueur ou aller : sa tombe la plus recente de ce monde, sinon celle d'un autre, sinon rien. */
	private static void guider(ServerPlayerEntity p) {
		Lieu but = null;
		for (Lieu l : Registre.de((ServerWorld) p.world).tombes(p.getUniqueID()))
			if (!l.oubliee && (but == null || l.monde.equals(monde(p.world)) || !but.monde.equals(monde(p.world))))
				but = l;
		Lieu l = but;
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), new Boussole(l == null ? "" : l.monde, l == null ? BlockPos.ZERO : l.pos));
	}

	/** Serveur -> joueur : le but de la boussole (monde vide : aucun). Garde aussi, cote joueur, le dernier recu. */
	public static class Boussole {
		public static volatile String monde = "";
		/** Null si aucune tombe n'attend. */
		public static volatile BlockPos pos;
		private final String m;
		private final BlockPos p;

		Boussole(String m, BlockPos p) {
			this.m = m;
			this.p = p;
		}

		public Boussole(PacketBuffer b) {
			this(b.readString(200), b.readBlockPos());
		}

		public static void encode(Boussole x, PacketBuffer b) {
			b.writeString(x.m, 200);
			b.writeBlockPos(x.p);
		}

		public static void handle(Boussole x, Supplier<NetworkEvent.Context> ctx) {
			ctx.get().enqueueWork(() -> {
				if (ctx.get().getDirection().getReceptionSide() != LogicalSide.CLIENT)
					return;
				pos = null;
				monde = x.m;
				pos = x.m.isEmpty() ? null : x.p;
			});
			ctx.get().setPacketHandled(true);
		}
	}

	@SubscribeEvent
	public void commande(RegisterCommandsEvent e) {
		e.getDispatcher().register(Commands.literal("tombe").then(Commands.literal("oublier").executes(c -> {
			ServerPlayerEntity p = c.getSource().asPlayer();
			Registre r = Registre.de((ServerWorld) p.world);
			r.tombes(p.getUniqueID()).forEach(l -> l.oubliee = true);
			r.markDirty();
			guider(p);
			dire(p, TextFormatting.GRAY + "La boussole ne montre plus tes tombes actuelles. Elles gardent tes affaires, et /tombe redonne leur place.");
			return 1;
		})).executes(c -> {
			ServerPlayerEntity p = c.getSource().asPlayer();
			List<Lieu> l = Registre.de((ServerWorld) p.world).tombes(p.getUniqueID());
			dire(p, TextFormatting.GOLD + (l.isEmpty() ? "Tu n'as aucune tombe qui t'attend." : l.size() == 1 ? "Ta tombe :" : "Tes " + l.size() + " tombes, la plus récente en premier :"));
			for (int i = l.size() - 1; i >= 0; i--)
				dire(p, situation(p, l.get(i)));
			return l.size();
		}));
	}

	/** Toutes les tombes encore debout, sauvees avec le monde. */
	public static class Registre extends WorldSavedData {
		private static final String NOM = "lemope_tombes";
		private final Map<UUID, List<Lieu>> tombes = new HashMap<>();
		/** Ceux a qui il faut annoncer leur derniere tombe quand ils reviennent. */
		private final Map<UUID, Lieu> aAnnoncer = new HashMap<>();

		public Registre() {
			super(NOM);
		}

		static Registre de(ServerWorld w) {
			return w.getServer().getWorld(World.OVERWORLD).getSavedData().getOrCreate(Registre::new, NOM);
		}

		List<Lieu> tombes(UUID j) {
			return tombes.getOrDefault(j, new ArrayList<>());
		}

		/** Une tombe de ce joueur a moins de 16 blocs, ou null. */
		Lieu pres(UUID j, Lieu ou) {
			return tombes(j).stream().filter(l -> l.monde.equals(ou.monde) && l.pos.withinDistance(ou.pos, 16)).findFirst().orElse(null);
		}

		void annoncer(UUID j, Lieu l) {
			aAnnoncer.put(j, l);
		}

		void ajouter(UUID j, Lieu l) {
			tombes.computeIfAbsent(j, k -> new ArrayList<>()).add(l);
			annoncer(j, l);
			markDirty();
		}

		Lieu nouvelle(UUID j) {
			return aAnnoncer.remove(j);
		}

		static void retirer(World w, BlockPos p) {
			if (!(w instanceof ServerWorld))
				return;
			Registre r = de((ServerWorld) w);
			String monde = monde(w);
			r.tombes.forEach((j, l) -> {
				if (l.removeIf(x -> x.monde.equals(monde) && x.pos.equals(p))) {
					r.markDirty();
					ServerPlayerEntity mort = w.getServer().getPlayerList().getPlayerByUUID(j);
					if (mort != null)
						guider(mort);
				}
			});
		}

		@Override
		public void read(CompoundNBT n) {
			tombes.clear();
			ListNBT l = n.getList("tombes", 10);
			for (int i = 0; i < l.size(); i++) {
				CompoundNBT c = l.getCompound(i);
				Lieu x = new Lieu(c.getString("monde"), BlockPos.fromLong(c.getLong("pos")));
				x.oubliee = c.getBoolean("oubliee");
				tombes.computeIfAbsent(c.getUniqueId("joueur"), k -> new ArrayList<>()).add(x);
			}
		}

		@Override
		public CompoundNBT write(CompoundNBT n) {
			ListNBT l = new ListNBT();
			tombes.forEach((j, lieux) -> lieux.forEach(x -> {
				CompoundNBT c = new CompoundNBT();
				c.putUniqueId("joueur", j);
				c.putString("monde", x.monde);
				c.putLong("pos", x.pos.toLong());
				c.putBoolean("oubliee", x.oubliee);
				l.add(c);
			}));
			n.put("tombes", l);
			return n;
		}
	}
}
