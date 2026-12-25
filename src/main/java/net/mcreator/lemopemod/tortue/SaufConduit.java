package net.mcreator.lemopemod.tortue;

import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.quete.QuetesServeur;
import net.mcreator.lemopemod.procedures.EmpereurColere;
import net.mcreator.lemopemod.outils.ArenesConnues;
import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.item.PieceempereurdessquelettesItem;
import net.mcreator.lemopemod.item.BoussoleArenesItem;
import net.mcreator.lemopemod.invocation.CoffreCarrosse;
import net.mcreator.lemopemod.entity.MonturesquelettiquenonsquelettiqueEntity;
import net.mcreator.lemopemod.entity.DromaxeEntity;
import net.mcreator.lemopemod.entity.CharsquelettiqueEntity;
import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import javax.annotation.Nullable;

import java.util.function.Supplier;
import java.util.UUID;
import java.util.List;
import java.util.Collections;

/**
 * Le sauf-conduit de la reine des tortues (quete « tortues_reine_saufconduit », dans quetes/tortues.json).
 * <ul>
 * <li>La reine donne son sceau. Clic droit : le joueur choisit une monture pretee, une seule fois ; ensuite le sceau montre l'Empereur.</li>
 * <li>L'Empereur des Squelettes reconnait le sceau : il oublie sa colere et confie une lettre.</li>
 * <li>La lettre, dehors, appelle une fois son char. La monture pretee monte dedans avec le joueur et ressort quand il descend.</li>
 * <li>La quete rendue, la monture revenue vivante pres de la reine appartient au joueur. Quete abandonnee : elle rentre chez elle.</li>
 * </ul>
 * Tout est garde dans les donnees du joueur, de la monture et du char : rien ne depend d'une session.
 */
@Mod.EventBusSubscriber
@Lemopemodv2ModElements.ModElement.Tag
public class SaufConduit extends Lemopemodv2ModElements.ModElement {
	public static final String QUETE = "tortues_reine_saufconduit";
	private static final String EMPEREUR = "lemopemodv2:empereurdessquelettespassif";
	public static final int DROMAXE = 0, BELBE = 1;

	/** Joueur (donnees gardees apres la mort) : numero du pret, monture deja choisie, char deja appele. */
	private static final String CLE = "lemope_sauf_conduit";
	/** Monture et char : le numero du pret dont ils font partie. */
	private static final String PRET = "lemope_pret";
	/** Char : son passager (la monture pretee), et le joueur qu'il attend. */
	private static final String A_BORD = "lemope_a_bord", ATTENDU = "lemope_attendu";
	/** Distance (carree) pour monter a bord avec le joueur, et pour etre vue par la reine. */
	private static final double PRES = 32 * 32, CHEZ_LA_REINE = 24;

	public static Item sceau, lettre;

	public SaufConduit(Lemopemodv2ModElements instance) {
		super(instance, 9472);
		elements.addNetworkMessage(Choisir.class, Choisir::encode, Choisir::new, Choisir::handle);
		elements.addNetworkMessage(Choix.class, Choix::encode, Choix::new, Choix::handle);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> sceau = new Sceau().setRegistryName("sauf_conduit"));
		elements.items.add(() -> lettre = new Lettre().setRegistryName("lettre_empereur"));
	}

	// ------------------------------------------------------------------ l'etat du joueur
	private static CompoundNBT etat(PlayerEntity p) {
		CompoundNBT racine = p.getPersistentData();
		if (!racine.contains(PlayerEntity.PERSISTED_NBT_TAG))
			racine.put(PlayerEntity.PERSISTED_NBT_TAG, new CompoundNBT());
		CompoundNBT garde = racine.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		if (!garde.contains(CLE))
			garde.put(CLE, new CompoundNBT());
		return garde.getCompound(CLE);
	}

	private static boolean enMission(PlayerEntity p) {
		return QuetesServeur.active(p, QUETE);
	}

	private static boolean porte(PlayerEntity p, Item i) {
		for (ItemStack s : p.inventory.mainInventory)
			if (s.getItem() == i)
				return true;
		return p.getHeldItemOffhand().getItem() == i;
	}

	private static void dire(PlayerEntity p, TextFormatting couleur, String texte) {
		p.sendStatusMessage(new StringTextComponent(couleur + texte), false);
	}

	private static void ames(ServerWorld w, Entity e, int n) {
		w.spawnParticle(ParticleTypes.SOUL, e.getPosX(), e.getPosY() + 0.8, e.getPosZ(), n, e.getWidth() * 0.5, 0.6, e.getWidth() * 0.5, 0.03);
		w.playSound(null, e.getPosX(), e.getPosY(), e.getPosZ(), SoundEvents.PARTICLE_SOUL_ESCAPE, SoundCategory.NEUTRAL, 2F, 0.7F);
	}

	// ------------------------------------------------------------------ la quete (appele par QuetesServeur)
	/** La quete commence : le sceau, et un nouveau pret (l'ancien, s'il y en a un, n'est plus valable). */
	public static void commencer(ServerPlayerEntity p, String quete) {
		if (!QUETE.equals(quete))
			return;
		CompoundNBT e = etat(p);
		e.putInt("pret", e.getInt("pret") + 1);
		e.remove("monture");
		e.remove("char");
		ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(sceau));
		dire(p, TextFormatting.GREEN, "La Reine te confie son sceau. Clic droit avec le sceau, dehors, pour choisir ta monture.");
	}

	/** Le joueur parle a un personnage. Rend une replique qui remplace le dialogue, ou null pour laisser la quete se derouler. */
	@Nullable
	public static List<String> parler(ServerPlayerEntity p, Entity pnj, String id) {
		if (!enMission(p))
			return null;
		if (EMPEREUR.equals(id)) {
			if (!porte(p, sceau))
				return Collections.singletonList("Tu te dis envoyé par la Reine des Tortues ? Alors montre-moi son sceau, vivant.");
			EmpereurColere.pardonner(p);
			if (!porte(p, lettre)) {
				ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(lettre));
				if (!etat(p).getBoolean("char"))
					dire(p, TextFormatting.LIGHT_PURPLE, "Clic droit avec la lettre, dehors : le char de l'Empereur vient te chercher.");
			}
			if (!etat(p).getBoolean("cadeau")) {
				etat(p).putBoolean("cadeau", true);
				ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(PieceempereurdessquelettesItem.block, 2));
			}
		} else if (reine(id) && !porte(p, sceau)) {
			ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(sceau));
			dire(p, TextFormatting.GREEN, "La Reine te donne un nouveau sceau.");
		}
		return null;
	}

	/** Un simple clic droit suffit pour montrer le sceau a l'Empereur. */
	public static boolean aMontrer(PlayerEntity p) {
		return enMission(p) && porte(p, sceau) && !porte(p, lettre);
	}

	/** Mission finie, le sceau garde un pouvoir : il rachete une fois la colere de l'Empereur, et se brise. */
	public static boolean racheter(PlayerEntity p) {
		if (!QuetesServeur.finie(p, QUETE))
			return false;
		for (ItemStack s : p.inventory.mainInventory)
			if (s.getItem() == sceau) {
				s.shrink(1);
				EmpereurColere.pardonner(p);
				p.world.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.PLAYERS, 1F, 0.8F);
				dire(p, TextFormatting.LIGHT_PURPLE, "« Pour elle, et pour elle seule, j'oublie. » Le sceau de la Reine se brise. L'Empereur te parle de nouveau.");
				return true;
			}
		return false;
	}

	private static boolean reine(String id) {
		return "lemopemodv2:reinetortueavecdress".equals(id) || "lemopemodv2:tortuereine".equals(id);
	}

	// ------------------------------------------------------------------ la monture pretee
	private static void preter(ServerPlayerEntity p, int choix) {
		CompoundNBT e = etat(p);
		if (!enMission(p) || e.contains("monture") || !porte(p, sceau) || p.isPassenger())
			return;
		Entity x = (choix == BELBE ? MonturesquelettiquenonsquelettiqueEntity.entity : DromaxeEntity.entity).create(p.world);
		if (!(x instanceof MontureTribu))
			return;
		MontureTribu m = (MontureTribu) x;
		m.setLocationAndAngles(p.getPosX(), p.getPosY(), p.getPosZ(), p.rotationYaw, 0);
		m.onInitialSpawn(p.getServerWorld(), p.world.getDifficultyForLocation(p.getPosition()), SpawnReason.EVENT, null, null);
		m.apprivoiser(p);
		if (choix == DROMAXE)
			m.poserSelle(false);
		m.getPersistentData().putInt(PRET, e.getInt("pret"));
		if (!p.world.addEntity(m))
			return;
		e.putInt("monture", choix);
		p.getServerWorld().spawnParticle(ParticleTypes.HAPPY_VILLAGER, m.getPosX(), m.getPosY() + 1, m.getPosZ(), 20, 0.8, 0.7, 0.8, 0.02);
		p.world.playSound(null, p.getPosition(), SoundEvents.ENTITY_HORSE_SADDLE, SoundCategory.NEUTRAL, 1F, 1F);
		dire(p, TextFormatting.GREEN, (choix == BELBE ? "Ton Belbe bleu" : "Ton Dromaxe") + " est là. Clic droit à main vide pour le monter. Ramène-le vivant : il sera à toi.");
	}

	/** De temps en temps, la monture pretee regarde ou en est la mission (appele par {@link MontureTribu}). */
	public static void suivreMonture(MontureTribu m) {
		if (!m.getPersistentData().contains(PRET) || !m.isAlive())
			return;
		ServerPlayerEntity p = maitre(m);
		if (p == null)
			return;
		boolean bon = m.getPersistentData().getInt(PRET) == etat(p).getInt("pret");
		if (bon && enMission(p))
			return;
		ServerWorld w = (ServerWorld) m.world;
		if (bon && QuetesServeur.finie(p, QUETE)) {
			if (w.getEntitiesWithinAABB(LivingEntity.class, m.getBoundingBox().grow(CHEZ_LA_REINE), x -> reine(QuetesServeur.idDe(x))).isEmpty())
				return;
			m.getPersistentData().remove(PRET);
			m.setHealth(m.getMaxHealth());
			w.spawnParticle(ParticleTypes.HEART, m.getPosX(), m.getPosY() + 1.4, m.getPosZ(), 14, 0.7, 0.5, 0.7, 0.02);
			w.playSound(null, m.getPosition(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.NEUTRAL, 1F, 1.2F);
			dire(p, TextFormatting.GOLD, "« Tu l'as ramené vivant. Il est à toi, maintenant. » " + nom(m) + " t'appartient pour de bon.");
			return;
		}
		w.spawnParticle(ParticleTypes.POOF, m.getPosX(), m.getPosY() + 0.8, m.getPosZ(), 25, 0.7, 0.6, 0.7, 0.03);
		m.remove();
		dire(p, TextFormatting.GRAY, "La monture prêtée par la Reine est rentrée au village.");
	}

	@Nullable
	private static ServerPlayerEntity maitre(MontureTribu m) {
		for (ServerPlayerEntity p : m.getServer().getPlayerList().getPlayers())
			if (m.isOwner(p))
				return p;
		return null;
	}

	private static String nom(MontureTribu m) {
		return m instanceof MontureTribu.Libre ? "Le Belbe bleu" : "Le Dromaxe";
	}

	@SubscribeEvent
	public static void mort(LivingDeathEvent event) {
		LivingEntity x = event.getEntityLiving();
		if (x.world.isRemote || !x.getPersistentData().contains(PRET))
			return;
		if (x instanceof MontureTribu) {
			ServerPlayerEntity p = maitre((MontureTribu) x);
			if (p != null)
				dire(p, TextFormatting.RED, nom((MontureTribu) x) + " prêté par la Reine est mort. Elle ne le remplacera pas, mais ta mission continue.");
		} else
			debarquer(x);
	}

	// ------------------------------------------------------------------ le char de l'Empereur
	private static void appelerLeChar(ServerPlayerEntity p) {
		CompoundNBT e = etat(p);
		if (!enMission(p)) {
			dire(p, TextFormatting.GRAY, "Le sceau de cire noire reste froid.");
			return;
		}
		if (e.getBoolean("char")) {
			dire(p, TextFormatting.GRAY, "Le char de l'Empereur est déjà venu. Il ne viendra pas deux fois.");
			return;
		}
		BlockPos place = p.isPassenger() ? null : placeDuChar(p);
		if (place == null) {
			dire(p, TextFormatting.GRAY, "Le char a besoin de place : va dehors, à pied, sur un terrain dégagé.");
			return;
		}
		Entity x = CharsquelettiqueEntity.entity.create(p.world);
		if (!(x instanceof MobEntity))
			return;
		MobEntity c = (MobEntity) x;
		c.setLocationAndAngles(place.getX() + 0.5, place.getY(), place.getZ() + 0.5, p.rotationYaw, 0);
		// le char de l'Empereur est plus solide que celui des necromanciens : il doit traverser la Valse Macabre
		c.getAttribute(Attributes.MAX_HEALTH).setBaseValue(120);
		c.getAttribute(Attributes.ARMOR).setBaseValue(12);
		c.setHealth(120);
		c.getPersistentData().putInt(PRET, e.getInt("pret"));
		c.getPersistentData().putUniqueId(ATTENDU, p.getUniqueID());
		if (!p.world.addEntity(c))
			return;
		e.putBoolean("char", true);
		ServerWorld w = p.getServerWorld();
		w.spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, c.getPosX(), c.getPosY() + 0.5, c.getPosZ(), 60, 1.8, 0.5, 1.8, 0.04);
		ames(w, c, 40);
		w.playSound(null, place, SoundEvents.ENTITY_SKELETON_HORSE_AMBIENT, SoundCategory.NEUTRAL, 2F, 0.6F);
		dire(p, TextFormatting.LIGHT_PURPLE, "Le char de l'Empereur est là. Ta monture prêtée voyagera à bord avec toi.");
	}

	/** Un endroit plat et a ciel ouvert, a quelques pas du joueur. */
	@Nullable
	private static BlockPos placeDuChar(ServerPlayerEntity p) {
		for (int essai = 0; essai < 24; essai++) {
			double a = Math.toRadians(p.rotationYaw + 90 + (essai % 12) * 30 * (essai % 2 == 0 ? 1 : -1));
			double r = essai < 12 ? 5 : 8;
			int x = MathHelper.floor(p.getPosX() + Math.cos(a) * r), z = MathHelper.floor(p.getPosZ() + Math.sin(a) * r);
			BlockPos b = new BlockPos(x, p.world.getHeight(Heightmap.Type.MOTION_BLOCKING, x, z), z);
			if (Math.abs(b.getY() - p.getPosY()) <= 3 && p.world.getFluidState(b.down()).isEmpty()
					&& p.world.hasNoCollisions(new AxisAlignedBB(x - 1, b.getY() + 0.05, z - 1, x + 2, b.getY() + 3.2, z + 2)))
				return b;
		}
		return null;
	}

	/** Appele de temps en temps par le char : il embarque la monture, et repart chez son maitre quand la mission est finie. */
	public static void suivreChar(MobEntity c) {
		CompoundNBT d = c.getPersistentData();
		if (!d.contains(PRET) || !d.hasUniqueId(ATTENDU) || !c.isAlive())
			return;
		UUID qui = d.getUniqueId(ATTENDU);
		ServerPlayerEntity p = c.getServer().getPlayerList().getPlayerByUUID(qui);
		if (p == null)
			return;
		if (d.getInt(PRET) != etat(p).getInt("pret") || !enMission(p)) {
			c.removePassengers();
			debarquer(c);
			CoffreCarrosse.vider(c);
			ames((ServerWorld) c.world, c, 50);
			c.remove();
			dire(p, TextFormatting.LIGHT_PURPLE, "Le char repart seul vers son maître.");
			return;
		}
		if (p.getRidingEntity() == c && !d.contains(A_BORD))
			for (MontureTribu m : c.world.getEntitiesWithinAABB(MontureTribu.class, c.getBoundingBox().grow(32),
					m -> m.isAlive() && m.isOwner(p) && !m.isBeingRidden() && m.getPersistentData().contains(PRET) && m.getDistanceSq(c) < PRES)) {
				CompoundNBT n = new CompoundNBT();
				if (!m.writeUnlessRemoved(n))
					continue;
				d.put(A_BORD, n);
				ames((ServerWorld) c.world, m, 15);
				m.remove();
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + nom(m) + " monte à bord."), true);
				return;
			}
	}

	/** La monture ressort a cote du char. */
	private static void debarquer(Entity c) {
		CompoundNBT d = c.getPersistentData();
		if (!d.contains(A_BORD))
			return;
		CompoundNBT n = d.getCompound(A_BORD);
		d.remove(A_BORD);
		Entity m = EntityType.loadEntityAndExecute(n, c.world, x -> {
			x.setLocationAndAngles(c.getPosX(), c.getPosY() + 0.1, c.getPosZ(), c.rotationYaw, 0);
			return x;
		});
		if (m != null) {
			m.setMotion(0, 0, 0);
			c.world.addEntity(m);
		}
	}

	/** Le joueur descend : la monture aussi. S'il quitte la partie, le jeu garde le char (et sa passagere) avec lui. */
	@SubscribeEvent
	public static void descendre(EntityMountEvent event) {
		Entity c = event.getEntityBeingMounted(), qui = event.getEntityMounting();
		if (event.isMounting() || event.isCanceled() || event.getWorldObj().isRemote || c == null || !(qui instanceof ServerPlayerEntity) || !c.isAlive()
				|| ((ServerPlayerEntity) qui).hasDisconnected())
			return;
		debarquer(c);
	}

	// ------------------------------------------------------------------ les deux objets
	private static class Sceau extends Item {
		Sceau() {
			super(new Item.Properties().group(TributdestortuetabsItemGroup.tab).maxStackSize(1).rarity(Rarity.RARE).isImmuneToFire());
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World monde, PlayerEntity joueur, Hand main) {
			ItemStack pile = joueur.getHeldItem(main);
			if (!(joueur instanceof ServerPlayerEntity))
				return ActionResult.resultSuccess(pile);
			ServerPlayerEntity p = (ServerPlayerEntity) joueur;
			if (enMission(p) && !etat(p).contains("monture")) {
				if (p.isPassenger())
					dire(p, TextFormatting.GRAY, "Descends d'abord de ta monture.");
				else
					Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> p), new Choisir());
			} else
				montrerLeChemin(p);
			p.getCooldownTracker().setCooldown(this, 20);
			return ActionResult.resultSuccess(pile);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World monde, List<ITextComponent> lignes, ITooltipFlag f) {
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "L'Empereur des Squelettes respecte ce sceau."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : choisir ta monture, puis trouver l'Empereur."));
			lignes.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Garde-le : il rachète une fois sa colère."));
		}
	}

	private static void montrerLeChemin(ServerPlayerEntity p) {
		BlockPos ici = p.getPosition(), chateau = ArenesConnues.plusProche(p.getServerWorld(), "empereur", ici);
		BlockPos but = chateau != null ? chateau : BoussoleArenesItem.valseProche(p.getServerWorld(), ici);
		if (but == null) {
			dire(p, TextFormatting.GRAY, "Le sceau ne sent ni l'Empereur ni la Valse Macabre dans ces terres.");
			return;
		}
		int loin = (int) Math.sqrt(Math.pow(but.getX() - ici.getX(), 2) + Math.pow(but.getZ() - ici.getZ(), 2));
		dire(p, TextFormatting.LIGHT_PURPLE, (chateau != null ? "Château de l'Empereur" : "L'Empereur vit dans la Valse Macabre. Le biome le plus proche")
				+ " : " + loin + " blocs, direction " + BoussoleArenesItem.direction(ici, but) + ".");
	}

	private static class Lettre extends Item {
		Lettre() {
			super(new Item.Properties().group(TributdestortuetabsItemGroup.tab).maxStackSize(1).rarity(Rarity.RARE).isImmuneToFire());
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World monde, PlayerEntity p, Hand main) {
			if (p instanceof ServerPlayerEntity) {
				appelerLeChar((ServerPlayerEntity) p);
				p.getCooldownTracker().setCooldown(this, 20);
			}
			return ActionResult.resultSuccess(p.getHeldItem(main));
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World monde, List<ITextComponent> lignes, ITooltipFlag f) {
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Pour la Reine des Tortues, et elle seule."));
			lignes.add(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Clic droit, dehors : appelle une fois le char de l'Empereur."));
		}
	}

	// ------------------------------------------------------------------ reseau
	/** Serveur -> joueur : ouvre le choix de la monture. */
	public static class Choisir {
		public Choisir() {
		}

		public Choisir(PacketBuffer b) {
		}

		public static void encode(Choisir m, PacketBuffer b) {
		}

		public static void handle(Choisir m, Supplier<NetworkEvent.Context> ctx) {
			ctx.get().enqueueWork(
					() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> net.mcreator.lemopemod.tortue.client.ChoixMontureScreen.ouvrir()));
			ctx.get().setPacketHandled(true);
		}
	}

	/** Joueur -> serveur : la monture choisie. */
	public static class Choix {
		private final int monture;

		public Choix(int monture) {
			this.monture = monture;
		}

		public Choix(PacketBuffer b) {
			this.monture = b.readVarInt();
		}

		public static void encode(Choix m, PacketBuffer b) {
			b.writeVarInt(m.monture);
		}

		public static void handle(Choix m, Supplier<NetworkEvent.Context> ctx) {
			ServerPlayerEntity p = ctx.get().getSender();
			ctx.get().enqueueWork(() -> {
				if (p != null && p.isAlive())
					preter(p, m.monture == BELBE ? BELBE : DROMAXE);
			});
			ctx.get().setPacketHandled(true);
		}
	}
}
