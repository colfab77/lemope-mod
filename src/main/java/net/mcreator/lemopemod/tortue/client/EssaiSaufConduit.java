package net.mcreator.lemopemod.tortue.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.tortue.SaufConduit;
import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.quete.QuetesServeur;
import net.mcreator.lemopemod.quete.QuetesReseau;
import net.mcreator.lemopemod.procedures.EmpereurColere;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.entity.CharsquelettiqueEntity;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

/** Essai de la mission du sauf-conduit, du sceau au retour (sorts=saufconduit, sur GitHub). Chaque verification s'ecrit « SAUFCONDUIT ... OK » ou « ECHEC ». */
@OnlyIn(Dist.CLIENT)
public final class EssaiSaufConduit {
	private EssaiSaufConduit() {
	}

	private static final List<Object[]> ACTIONS = new ArrayList<>();
	private static int tic = -1, fin = 60;

	private static void a(int attendre, Runnable fait) {
		ACTIONS.add(new Object[]{fin, fait});
		fin += attendre;
	}

	private static void cmds(int attendre, String... l) {
		a(attendre, () -> {
			for (String c : l)
				EssaiVisuel.cmd(Minecraft.getInstance().getIntegratedServer(), c);
		});
	}

	private static void serveur(int attendre, Consumer<ServerPlayerEntity> fait) {
		a(attendre, () -> {
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> fait.accept(s.getPlayerList().getPlayers().get(0)));
		});
	}

	private static void photo(String nom) {
		a(5, () -> {
			Minecraft.getInstance().getToastGui().clear();
			EssaiVisuel.capture(Minecraft.getInstance(), nom + "_a");
		});
	}

	private static void verdict(String quoi, boolean ok, Object detail) {
		EssaiVisuel.log("SAUFCONDUIT " + quoi + (ok ? " OK " : " ECHEC ") + detail);
	}

	private static void vue(int attendre, PointOfView v) {
		a(attendre, () -> Minecraft.getInstance().gameSettings.setPointOfView(v));
	}

	private static LivingEntity mob(ServerPlayerEntity p, String nom) {
		for (LivingEntity x : p.world.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(40), x -> x.getTags().contains(nom)))
			return x;
		return null;
	}

	private static String poser(String type, String nom, String ou, boolean fige) {
		return "summon " + type + " " + ou + " {" + (fige ? "NoAI:1b," : "") + "PersistenceRequired:1b,Tags:[\"" + nom + "\"],Rotation:[180f,0f]}";
	}

	private static MontureTribu monture(ServerPlayerEntity p) {
		for (MontureTribu m : p.world.getEntitiesWithinAABB(MontureTribu.class, p.getBoundingBox().grow(40)))
			return m;
		return null;
	}

	private static CharsquelettiqueEntity.CustomEntity leChar(ServerPlayerEntity p) {
		for (CharsquelettiqueEntity.CustomEntity c : p.world.getEntitiesWithinAABB(CharsquelettiqueEntity.CustomEntity.class, p.getBoundingBox().grow(40)))
			return c;
		return null;
	}

	/** Le joueur prend cet objet en main et s'en sert. */
	private static void utiliser(ServerPlayerEntity p, Item i) {
		for (int k = 0; k < p.inventory.mainInventory.size(); k++)
			if (p.inventory.getStackInSlot(k).getItem() == i) {
				p.inventory.setInventorySlotContents(k, ItemStack.EMPTY);
				p.setHeldItem(Hand.MAIN_HAND, new ItemStack(i));
				i.onItemRightClick(p.world, p, Hand.MAIN_HAND);
				return;
			}
		verdict("objet absent", false, i);
	}

	private static void fermer() {
		a(5, () -> Minecraft.getInstance().displayGuiScreen(null));
	}

	private static void choisir(int monture) {
		a(25, () -> {
			Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new SaufConduit.Choix(monture));
			Minecraft.getInstance().displayGuiScreen(null);
		});
	}

	private static void preparer() {
		String mission = "execute as @p run quetes commencer " + SaufConduit.QUETE;
		cmds(20, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
				"gamerule doWeatherCycle false", "gamerule naturalRegeneration false", "difficulty normal", "time set 6000", "weather clear", "gamemode survival @a",
				"fill -30 99 -30 30 99 30 minecraft:grass_block", "fill -30 100 -30 30 112 30 minecraft:air", "tp @a 0.5 100 0.5 0 0", "clear @a",
				"kill @e[type=!player]", mission);
		// --- le sceau, puis le choix de la monture
		serveur(25, p -> utiliser(p, SaufConduit.sceau));
		a(5, () -> verdict("le choix s'ouvre", Minecraft.getInstance().currentScreen != null, ""));
		photo("01_choix");
		choisir(SaufConduit.BELBE);
		serveur(5, p -> verdict("le belbe est prete", monture(p) instanceof MontureTribu.Libre && monture(p).isOwner(p) && monture(p).getMaxHealth() == 60, monture(p)));
		serveur(25, p -> utiliser(p, SaufConduit.sceau));
		serveur(5, p -> verdict("une seule monture", p.world.getEntitiesWithinAABB(MontureTribu.class, p.getBoundingBox().grow(40)).size() == 1, ""));
		a(1, () -> verdict("le choix ne revient pas", Minecraft.getInstance().currentScreen == null, ""));
		// --- l'atout du belbe
		vue(1, PointOfView.THIRD_PERSON_BACK);
		cmds(5, poser("minecraft:husk", "brute", "0.5 100 6.5", true));
		serveur(25, p -> p.startRiding(monture(p)));
		photo("02_en_selle");
		serveur(5, p -> {
			p.setHealth(20);
			p.attackEntityFrom(DamageSource.causeMobDamage(mob(p, "brute")), 10);
			verdict("le belbe prend la moitie", p.getHealth() == 15 && monture(p).getHealth() < 60 && p.isPassenger(), p.getHealth() + " " + monture(p).getHealth());
			verdict("aucun recul", p.getMotion().x == 0 && p.getMotion().z == 0, p.getMotion());
			p.stopRiding();
		});
		// --- l'Empereur, qui etait en colere
		cmds(5, "kill @e[type=minecraft:husk]", poser("lemopemodv2:empereurdessquelettespassif", "empereur", "0.5 100 5.5", true));
		serveur(5, p -> {
			CompoundNBT garde = p.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
			garde.putLong("lemope_empereur_rancune", p.world.getGameTime() + 24000);
			verdict("il est fache", EmpereurColere.rancune(p), "");
			mob(p, "empereur").processInitialInteract(p, Hand.MAIN_HAND);
		});
		a(20, () -> {
		});
		photo("03_empereur");
		serveur(5, p -> verdict("l'Empereur pardonne et ecrit", !EmpereurColere.rancune(p) && !SaufConduit.aMontrer(p) && QuetesServeur.active(p, SaufConduit.QUETE), ""));
		fermer();
		// --- son char
		cmds(5, "kill @e[tag=empereur]");
		serveur(30, p -> utiliser(p, SaufConduit.lettre));
		serveur(5, p -> verdict("le char arrive", leChar(p) != null && leChar(p).getMaxHealth() == 120, leChar(p)));
		photo("04_char");
		serveur(30, p -> p.startRiding(leChar(p)));
		serveur(5, p -> verdict("le belbe monte a bord", p.isPassenger() && monture(p) == null, monture(p)));
		photo("05_a_bord");
		serveur(10, p -> p.stopRiding());
		serveur(5, p -> verdict("et redescend", monture(p) != null && monture(p).isAlive() && monture(p).isOwner(p), monture(p)));
		// --- la reine
		cmds(10, poser("lemopemodv2:reinetortueavecdress", "reine", "4.5 100 3.5", true));
		serveur(5, p -> verdict("la monture attend la fin", monture(p).getPersistentData().contains("lemope_pret"), ""));
		serveur(20, p -> QuetesServeur.parler(p, mob(p, "reine")));
		photo("06_reine");
		serveur(60, p -> QuetesServeur.action(p, SaufConduit.QUETE, QuetesReseau.RENDRE, mob(p, "reine").getEntityId()));
		serveur(5, p -> verdict("mission rendue", QuetesServeur.finie(p, SaufConduit.QUETE), ""));
		serveur(5, p -> verdict("le belbe est a lui", monture(p) != null && !monture(p).getPersistentData().contains("lemope_pret") && monture(p).isOwner(p), monture(p)));
		serveur(5, p -> verdict("le char est reparti", leChar(p) == null, leChar(p)));
		fermer();
		// --- mission abandonnee : la monture rentre
		cmds(10, "kill @e[type=!player]", "clear @a", "execute as @p run quetes reset", mission);
		serveur(25, p -> utiliser(p, SaufConduit.sceau));
		choisir(SaufConduit.DROMAXE);
		serveur(5, p -> verdict("le dromaxe est prete", monture(p) instanceof MontureTribu.Course && monture(p).aSelle(), monture(p)));
		photo("07_dromaxe");
		serveur(60, p -> QuetesServeur.action(p, SaufConduit.QUETE, QuetesReseau.ABANDONNER, -1));
		serveur(5, p -> verdict("abandon : il rentre chez lui", monture(p) == null, monture(p)));
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			preparer();
		for (Object[] x : ACTIONS)
			if ((Integer) x[0] == tic)
				((Runnable) x[1]).run();
		if (tic == fin + 20) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
