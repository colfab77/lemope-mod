package net.mcreator.lemopemod.invocation;

import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.IInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.Entity;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.agriculture.TuteurBlock;
import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Le totem du squelette fermier : son entité, et les messages entre le joueur et le serveur pour le plan du champ
 * (la grille 9 × 9 : ce qui pousse sur chaque case, la graine choisie pour chaque case).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class ChampReseau extends Lemopemodv2ModElements.ModElement {
	public static final EntityType<TotemEntity> totemType = EntityType.Builder.<TotemEntity>create(TotemEntity::new, EntityClassification.MISC)
			.size(0.7F, 0.7F).setTrackingRange(64).setUpdateInterval(5).immuneToFire()
			.setCustomClientFactory((spawn, w) -> new TotemEntity(ChampReseau.totemType, w)).build("totem_fermier");
	static {
		totemType.setRegistryName("totem_fermier");
	}

	/** État d'une case, pour la grille. */
	public static final byte RIEN = 0, TERRE = 1, HERBE = 2, POUSSE = 3, MURE = 4, TUTEUR = 5, TUTEUR_CROISE = 6, BLOQUE = 7;
	/** Les boutons de la fenêtre. */
	public static final int RAFRAICHIR = 0, INVOQUER = 1, RESERVE = 2, RENVOYER = 3;

	public ChampReseau(Lemopemodv2ModElements instance) {
		super(instance, 9430);
		elements.addNetworkMessage(Champ.class, Champ::encode, Champ::new, Champ::handle);
		elements.addNetworkMessage(Plan.class, Plan::encode, Plan::new, Plan::handle);
		elements.addNetworkMessage(Action.class, Action::encode, Action::new, Action::handle);
	}

	@Override
	public void initElements() {
		elements.entities.add(() -> totemType);
	}

	@Override
	@net.minecraftforge.api.distmarker.OnlyIn(Dist.CLIENT)
	public void clientLoad(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
		net.mcreator.lemopemod.invocation.client.TotemRendu.enregistrer();
	}

	// ---------- serveur ----------
	/** Le totem que ce joueur a le droit de commander, ou null. */
	static TotemEntity totem(ServerPlayerEntity p, int id) {
		Entity e = p.world.getEntityByID(id);
		if (!(e instanceof TotemEntity) || !e.isAlive() || !((TotemEntity) e).estMaitre(p) || p.getDistanceSq(e) > 48 * 48)
			return null;
		return (TotemEntity) e;
	}

	/** Envoie au joueur l'état du champ (et ouvre la fenêtre si ouvrir). */
	static void envoyerChamp(ServerPlayerEntity p, TotemEntity t, boolean ouvrir) {
		Champ m = new Champ();
		m.totem = t.getEntityId();
		m.ouvrir = ouvrir;
		Entity f = t.fermier();
		m.statut = t.retour() > 0 ? (t.retour() + 19) / 20 : f != null ? 0 : -1;
		World w = t.world;
		BlockPos z = t.zone();
		for (int dz = -GoalFermier.RAYON; dz <= GoalFermier.RAYON; dz++)
			for (int dx = -GoalFermier.RAYON; dx <= GoalFermier.RAYON; dx++) {
				int i = TotemEntity.index(dx, dz);
				m.plans[i] = t.planCase(i);
				lireCase(w, z.add(dx, 0, dz), m, i);
			}
		compter(CoffreCarrosse.de(t), m.stock);
		for (IInventory tiroir : TiroirsFermier.vues(w, t.getPosition()))
			compter(tiroir, m.stock);
		if (f != null)
			compter(CoffreCarrosse.de(f), m.stock);
		Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), m);
	}

	private static void compter(IInventory inv, Map<String, Integer> stock) {
		for (int i = 0; i < inv.getSizeInventory(); i++) {
			ItemStack it = inv.getStackInSlot(i);
			if (!it.isEmpty() && (GoalFermier.estGraine(it) || GoalFermier.estTuteur(it)))
				stock.merge(GoalFermier.idDe(it), it.getCount(), Integer::sum);
		}
	}

	/** Ce qu'il y a sur la case (colonne de 2 blocs sous le sol du champ à 1 bloc au-dessus). */
	private static void lireCase(World w, BlockPos c, Champ m, int i) {
		m.objets[i] = "";
		for (int dy = 1; dy >= -2; dy--) {
			BlockPos p = c.up(dy);
			BlockState s = w.getBlockState(p);
			Block b = s.getBlock();
			if (GoalFermier.estPlante(s) && !GoalFermier.hautDePlante(s)) {
				if (b instanceof TuteurBlock) {
					m.etats[i] = s.get(TuteurBlock.CROISE) ? TUTEUR_CROISE : TUTEUR;
					m.objets[i] = "lemopemodv2:tuteur";
					return;
				}
				m.objets[i] = GoalFermier.graineDe(w, p, s);
				m.etats[i] = GoalFermier.estMure(s) ? MURE : POUSSE;
				if (b instanceof CropsBlock) {
					CropsBlock cb = (CropsBlock) b;
					m.ages[i] = (byte) (100 * s.get(cb.getAgeProperty()) / Math.max(1, cb.getMaxAge()));
				} else
					m.ages[i] = (byte) (m.etats[i] == MURE ? 100 : 50);
				return;
			}
		}
		for (int dy = 1; dy >= -2; dy--) {
			BlockPos p = c.up(dy);
			BlockState s = w.getBlockState(p);
			if (s.isAir())
				continue;
			Block b = s.getBlock();
			if (b instanceof FarmlandBlock)
				m.etats[i] = TERRE;
			else if (b == Blocks.GRASS_BLOCK || b == Blocks.DIRT || b == Blocks.GRASS_PATH || b == Blocks.COARSE_DIRT)
				m.etats[i] = HERBE;
			else if (GoalFermier.libreAuDessusPublic(w, p))
				continue; // herbes hautes, fleurs : on regarde dessous
			else
				m.etats[i] = BLOQUE;
			return;
		}
		m.etats[i] = RIEN;
	}

	/** Serveur -> joueur : l'état du champ. */
	public static class Champ {
		public int totem, statut;
		public boolean ouvrir;
		public final String[] plans = new String[TotemEntity.CASES], objets = new String[TotemEntity.CASES];
		public final byte[] etats = new byte[TotemEntity.CASES], ages = new byte[TotemEntity.CASES];
		public final Map<String, Integer> stock = new LinkedHashMap<>();

		public Champ() {
		}

		public Champ(PacketBuffer b) {
			totem = b.readVarInt();
			statut = b.readVarInt();
			ouvrir = b.readBoolean();
			for (int i = 0; i < TotemEntity.CASES; i++) {
				plans[i] = b.readString(256);
				objets[i] = b.readString(256);
				etats[i] = b.readByte();
				ages[i] = b.readByte();
			}
			int n = b.readVarInt();
			for (int i = 0; i < n; i++)
				stock.put(b.readString(256), b.readVarInt());
		}

		public static void encode(Champ m, PacketBuffer b) {
			b.writeVarInt(m.totem);
			b.writeVarInt(m.statut);
			b.writeBoolean(m.ouvrir);
			for (int i = 0; i < TotemEntity.CASES; i++) {
				b.writeString(m.plans[i] == null ? "" : m.plans[i], 256);
				b.writeString(m.objets[i] == null ? "" : m.objets[i], 256);
				b.writeByte(m.etats[i]);
				b.writeByte(m.ages[i]);
			}
			b.writeVarInt(m.stock.size());
			for (Map.Entry<String, Integer> e : m.stock.entrySet()) {
				b.writeString(e.getKey(), 256);
				b.writeVarInt(e.getValue());
			}
		}

		public static void handle(Champ m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> net.mcreator.lemopemod.invocation.client.ChampScreen.recevoir(m)));
			c.setPacketHandled(true);
		}
	}

	/** Joueur -> serveur : ces cases reçoivent ce plan. */
	public static class Plan {
		final int totem;
		final int[] cases;
		final String plan;

		public Plan(int totem, int[] cases, String plan) {
			this.totem = totem;
			this.cases = cases;
			this.plan = plan;
		}

		public Plan(PacketBuffer b) {
			totem = b.readVarInt();
			cases = b.readVarIntArray(TotemEntity.CASES);
			plan = b.readString(256);
		}

		public static void encode(Plan m, PacketBuffer b) {
			b.writeVarInt(m.totem);
			b.writeVarIntArray(m.cases);
			b.writeString(m.plan, 256);
		}

		public static void handle(Plan m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				TotemEntity t = p == null ? null : totem(p, m.totem);
				if (t == null)
					return;
				for (int i : m.cases)
					t.changerPlan(i, m.plan);
				envoyerChamp(p, t, false);
			});
			c.setPacketHandled(true);
		}
	}

	/** Joueur -> serveur : un bouton de la fenêtre du totem. */
	public static class Action {
		final int totem, action;

		public Action(int totem, int action) {
			this.totem = totem;
			this.action = action;
		}

		public Action(PacketBuffer b) {
			totem = b.readVarInt();
			action = b.readVarInt();
		}

		public static void encode(Action m, PacketBuffer b) {
			b.writeVarInt(m.totem);
			b.writeVarInt(m.action);
		}

		public static void handle(Action m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				TotemEntity t = p == null ? null : totem(p, m.totem);
				if (t == null)
					return;
				switch (m.action) {
					case INVOQUER :
						t.invoquer(p);
						break;
					case RESERVE :
						CoffreCarrosse.ouvrir(p, t, "Réserve du totem (outils, tuteurs, graines)");
						return;
					case RENVOYER :
						t.renvoyer();
						Invocations.dire(p, "Le squelette fermier et son totem sont renvoyés.");
						return;
				}
				envoyerChamp(p, t, false);
			});
			c.setPacketHandled(true);
		}
	}

	public static void envoyerPlan(int totem, int[] cases, String plan) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Plan(totem, cases, plan));
	}

	public static void envoyerAction(int totem, int action) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Action(totem, action));
	}
}
