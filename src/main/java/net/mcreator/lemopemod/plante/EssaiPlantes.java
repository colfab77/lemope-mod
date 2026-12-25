package net.mcreator.lemopemod.plante;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;

import java.util.List;
import java.util.ArrayList;

/**
 * Essai visuel des plantes (seulement avec -Dlemope.essai=1 -Dlemope.essai.sorts=plantes, sur GitHub) :
 * les sept cote a cote, puis chaque plante face a une proie, les cactus contre des zombies, et le joueur avale par le nepenthes.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiPlantes {
	private EssaiPlantes() {
	}

	private static class Action {
		private final int quand;
		private final Runnable fait;

		Action(int quand, Runnable fait) {
			this.quand = quand;
			this.fait = fait;
		}
	}

	private static final List<Action> ACTIONS = new ArrayList<>();
	private static final String FACE = "{NoAI:1b,Rotation:[205f,0f]}";
	private static int tic = -1, fin = 120, numero;

	private static void a(int apres, Runnable fait) {
		ACTIONS.add(new Action(fin + apres, fait));
	}

	private static void cmds(String... l) {
		IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
		if (s != null)
			for (String c : l)
				EssaiVisuel.cmd(s, c);
	}

	private static void scene(PointOfView vue, String... commandes) {
		a(0, () -> {
			Minecraft.getInstance().gameSettings.setPointOfView(vue);
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> s.getWorld(net.minecraft.world.World.OVERWORLD).getEntities().filter(e -> !(e instanceof ServerPlayerEntity))
					.collect(java.util.stream.Collectors.toList()).forEach(net.minecraft.entity.Entity::remove));
			cmds("tp @a 0.5 100 0.5 0 5");
		});
		a(4, () -> cmds(commandes));
	}

	/** Trois images d'une meme scene, cote a cote sur la planche. */
	private static void film(String nom, int... instants) {
		String n = String.format("%02d_%s_", ++numero, nom);
		for (int i = 0; i < instants.length; i++) {
			String f = n + "abc".charAt(i);
			a(instants[i], () -> {
				Minecraft mc = Minecraft.getInstance();
				mc.gameSettings.hideGUI = true;
				mc.getToastGui().clear();
				EssaiVisuel.capture(mc, f);
			});
		}
	}

	private static String mob(String nom, double x, double z, String nbt) {
		return "summon " + (nom.contains(":") ? nom : "lemopemodv2:" + nom) + " " + x + " 100 " + z + " " + nbt;
	}

	private static void preparer() {
		scene(PointOfView.FIRST_PERSON, mob("colosse_saguaro", 4.5, 9, FACE), mob("piquant_guerrier", 0.5, 6, FACE), mob("piquant_chamane", -2.5, 6.5, FACE));
		film("cactus", 45);
		fin += 50;
		scene(PointOfView.FIRST_PERSON, mob("dionee", 9, 14, FACE), mob("nepenthes", 2.8, 14, FACE), mob("rossolis", -3, 14, FACE), mob("rafflesia", -9, 14, FACE));
		film("carnivores", 45);
		fin += 50;
		String proie = "{PersistenceRequired:1b,Attributes:[{Name:\"generic.max_health\",Base:60}],Health:60f}";
		String[] plantes = {"dionee", "nepenthes", "rossolis", "rafflesia"};
		double[] ou = {3.4, 5, 2.6, 1.6};
		for (int i = 0; i < 4; i++) {
			scene(PointOfView.FIRST_PERSON, "difficulty normal", mob(plantes[i], 0.5, 9, "{Rotation:[180f,0f]}"), mob("minecraft:vindicator", 0.5 - ou[i], 9 - 0.8, proie));
			film(plantes[i] + "_chasse", 14, 24, 34);
			film(plantes[i] + "_chasse2", 48, 64, 90);
			a(100, () -> cmds("kill @e[type=!player]"));
			film(plantes[i] + "_mort", 108, 118, 130);
			fin += 145;
		}
		scene(PointOfView.FIRST_PERSON, mob("colosse_saguaro", 4.5, 9, "{}"), mob("piquant_guerrier", 2, 7, "{}"), mob("piquant_guerrier", 3, 10, "{}"),
				mob("piquant_chamane", 6, 6, "{Health:20f}"), mob("minecraft:husk", -3, 8, proie), mob("minecraft:husk", -4, 10, proie), mob("minecraft:husk", -4, 7, proie));
		film("cactus_combat", 25, 40, 55);
		film("cactus_combat2", 70, 85, 100);
		film("cactus_combat3", 115, 130, 145);
		fin += 155;
		// le joueur, en survie, se fait avaler
		scene(PointOfView.THIRD_PERSON_BACK, "gamemode survival @a", "effect give @a minecraft:resistance 60 4 true", mob("nepenthes", 0.5, 5.5, "{Rotation:[180f,0f]}"));
		film("joueur_avale", 30, 55, 75);
		a(80, () -> Minecraft.getInstance().gameSettings.setPointOfView(PointOfView.FIRST_PERSON));
		film("joueur_yeux", 95);
		a(97, () -> EssaiVisuel.log("joueur avale " + (Minecraft.getInstance().player.getRidingEntity() instanceof PlanteCarnivore)));
		fin += 100;
		// dispute avec les cactus : le coup revient en partie, puis l'eau ramene la paix
		scene(PointOfView.FIRST_PERSON, "effect clear @a", mob("piquant_guerrier", 0.5, 3.5, "{}"), mob("piquant_guerrier", 3.5, 4.5, "{}"));
		a(20, () -> joueur((p, c) -> {
			ClanPiquants.amitie(p, -12);
			float vie = p.getHealth();
			c.attackEntityFrom(net.minecraft.util.DamageSource.causePlayerDamage(p), 10);
			EssaiVisuel.log("cactus frappe : vie " + c.getHealth() + "/" + c.getMaxHealth() + ", joueur " + vie + " -> " + p.getHealth());
		}));
		a(40, () -> joueur((p, c) -> {
			EssaiVisuel.log("cactus en colere : amitie " + ClanPiquants.amitie(p) + ", cible " + c.getAttackTarget());
			p.setHeldItem(net.minecraft.util.Hand.MAIN_HAND, net.minecraft.potion.PotionUtils
					.addPotionToItemStack(new net.minecraft.item.ItemStack(net.minecraft.item.Items.POTION, 16), net.minecraft.potion.Potions.WATER));
			for (int i = 0; i < 10; i++)
				c.processInitialInteract(p, net.minecraft.util.Hand.MAIN_HAND);
			EssaiVisuel.log("apres l'eau : amitie " + ClanPiquants.amitie(p) + ", fioles " + p.getHeldItemMainhand().getCount());
		}));
		a(90, () -> joueur((p, c) -> EssaiVisuel.log("cactus calme : cible " + c.getAttackTarget() + ", amitie " + ClanPiquants.amitie(p))));
		fin += 100;
		// les trois enfants du chef a leurs quatre ages, puis une bouture recue du chef, plantee, arrosee, et un zombie
		for (Enfant enfant : Enfant.values()) {
			String[] l = new String[4];
			for (int k = 0; k < 4; k++)
				l[k] = mob("gardien_piquant", new double[]{3.3, 1.7, -0.1, -2.3}[k], 4.2, gardien(8000 * k, enfant));
			scene(PointOfView.FIRST_PERSON, l);
			film("enfant_" + enfant.id, 45);
			fin += 50;
		}
		scene(PointOfView.FIRST_PERSON, "gamemode survival @a", "clear @a", mob("colosse_saguaro", 6.5, 0.5, "{NoAI:1b}"));
		a(10, () -> joueur((p, c) -> {
			ClanPiquants.amitie(p, 50);
			c.processInitialInteract(p, net.minecraft.util.Hand.MAIN_HAND);
		}));
		film("choix", 40);
		fin += 40;
		a(20, () -> joueur((p, c) -> {
			LemopeMenu menu = (LemopeMenu) p.openContainer;
			menu.onButton(p, 0);
			menu.onButton(p, 1); // un seul choix
			EssaiVisuel.log("boutures recues " + ClanPiquants.compter(p, ClanPiquants.bouture));
			c.remove();
			net.minecraft.util.math.BlockPos sol = new net.minecraft.util.math.BlockPos(0, 99, 4);
			p.getHeldItemMainhand().onItemUse(new net.minecraft.item.ItemUseContext(p, net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.util.math.BlockRayTraceResult(
					net.minecraft.util.math.vector.Vector3d.copyCentered(sol), net.minecraft.util.Direction.UP, sol, false)));
		}));
		a(30, () -> joueur((p, c) -> {
			EssaiVisuel.log("plante : " + c.getType().getRegistryName() + " vie " + c.getMaxHealth() + ", largeur " + c.getWidth());
			for (int i = 0; i < 4; i++) {
				p.setHeldItem(net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.item.ItemStack(net.minecraft.item.Items.WATER_BUCKET));
				c.processInitialInteract(p, net.minecraft.util.Hand.MAIN_HAND);
			}
			p.inventory.clear();
			EssaiVisuel.log("arrose : vie " + c.getHealth() + "/" + c.getMaxHealth() + ", largeur " + c.getWidth());
			boolean blesse = c.attackEntityFrom(net.minecraft.util.DamageSource.causePlayerDamage(p), 5);
			EssaiVisuel.log("son jardinier peut le blesser : " + blesse);
		}));
		a(32, () -> cmds("difficulty normal", mob("minecraft:husk", -3.5, 6.5, "{}"), mob("lemopemodv2:tortuewarrior_1passif", 4.5, 6.5, "{Tags:[\"paisible\"]}")));
		film("gardien_combat", 45, 55, 65);
		a(150, () -> joueur((p, c) -> {
			EssaiVisuel.log("husks restants " + p.world.getEntitiesWithinAABB(net.minecraft.entity.monster.HuskEntity.class, p.getBoundingBox().grow(30)).size() + ", cible "
					+ c.getAttackTarget() + ", tortues "
					+ p.world.getEntitiesWithinAABB(net.minecraft.entity.LivingEntity.class, p.getBoundingBox().grow(30), e -> e.getTags().contains("paisible")).size());
			p.setHeldItem(net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.item.ItemStack(net.minecraft.item.Items.SHEARS));
			c.processInitialInteract(p, net.minecraft.util.Hand.MAIN_HAND);
			for (net.minecraft.item.ItemStack s : p.inventory.mainInventory)
				if (s.getItem() == ClanPiquants.bouture)
					EssaiVisuel.log("cisailles : bouture " + s.getTag() + ", gardien parti " + !c.isAlive());
		}));
		fin += 160;
		// les pouvoirs : soin, lueur dans la nuit, cultures
		scene(PointOfView.FIRST_PERSON, mob("gardien_piquant", 0.5, 4.5, gardien(24000, Enfant.LAINE).replace("NoAI:1b,", "")));
		a(10, () -> joueur((p, c) -> p.setHealth(4)));
		a(150, () -> joueur((p, c) -> EssaiVisuel.log("soin : joueur a " + p.getHealth() + ", dauphin " + c.getMaxHealth() + " PV")));
		fin += 155;
		scene(PointOfView.FIRST_PERSON, "gamemode creative @a", "time set 18000", mob("gardien_piquant", 0.5, 5.5, gardien(24000, Enfant.LUNE).replace("NoAI:1b,", "")));
		film("nuit_prince", 60);
		a(62, () -> joueur((p, c) -> {
			EssaiVisuel.log("lumiere au pied du prince " + p.world.getLightFor(net.minecraft.world.LightType.BLOCK, c.getPosition()));
			c.remove();
		}));
		a(130, () -> joueurSeul(p -> EssaiVisuel.log("lumiere apres son depart " + p.world.getLightFor(net.minecraft.world.LightType.BLOCK, new net.minecraft.util.math.BlockPos(0, 100, 5)))));
		fin += 135;
		scene(PointOfView.FIRST_PERSON, "time set 6000", "gamerule randomTickSpeed 0", "fill -6 99 2 6 99 12 minecraft:farmland", "fill -6 100 2 6 100 12 minecraft:wheat",
				mob("gardien_piquant", 0.5, 7.5, gardien(24000, Enfant.CORAIL)));
		a(300, () -> joueurSeul(p -> {
			int total = 0;
			for (net.minecraft.util.math.BlockPos b : net.minecraft.util.math.BlockPos.getAllInBoxMutable(-6, 100, 2, 6, 100, 12))
				total += p.world.getBlockState(b).getBlock() == net.minecraft.block.Blocks.WHEAT ? p.world.getBlockState(b).get(net.minecraft.block.CropsBlock.AGE) : 0;
			EssaiVisuel.log("ble pousse de " + total + " etapes ; champ garde " + GardienPiquant.cultureGardee(p.world, new net.minecraft.util.math.BlockPos(3, 99, 5)) + ", loin "
					+ GardienPiquant.cultureGardee(p.world, new net.minecraft.util.math.BlockPos(20, 99, 5)));
		}));
		film("champ_infante", 301);
		a(305, () -> cmds("fill -6 100 2 6 100 12 minecraft:air", "fill -6 99 2 6 99 12 minecraft:grass_block"));
		fin += 310;
		// le troc du chamane donne ensuite le frere, puis la soeur
		scene(PointOfView.FIRST_PERSON, "clear @a", "give @a minecraft:diamond 8", mob("piquant_chamane", 0.5, 4.5, "{NoAI:1b}"));
		for (int k = 0; k < 2; k++) {
			a(20 + 40 * k, () -> joueur((p, c) -> ClanPiquants.ouvrir(p, c)));
			a(35 + 40 * k, () -> joueur((p, c) -> {
				((ClanPiquants.Menu) p.openContainer).onButton(p, ClanPiquants.OFFRES.size() - 1);
				for (net.minecraft.item.ItemStack s : p.inventory.mainInventory)
					if (s.getItem() == ClanPiquants.bouture)
						EssaiVisuel.log("troc : " + s.getDisplayName().getString());
			}));
		}
		film("troc", 90);
		a(95, () -> joueur((p, c) -> p.closeScreen()));
		fin += 100;
	}

	private static String gardien(int croissance, Enfant enfant) {
		return "{NoAI:1b,Rotation:[205f,0f],Croissance:" + croissance + ",Enfant:" + enfant.ordinal() + "}";
	}

	private static void joueurSeul(java.util.function.Consumer<ServerPlayerEntity> fait) {
		IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
		s.execute(() -> fait.accept(s.getPlayerList().getPlayers().get(0)));
	}

	/** Sur le serveur, avec le joueur et le premier cactus trouve. */
	private static void joueur(java.util.function.BiConsumer<ServerPlayerEntity, CactusEntity> fait) {
		IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
		s.execute(() -> {
			ServerPlayerEntity p = s.getPlayerList().getPlayers().get(0);
			p.world.getEntitiesWithinAABB(CactusEntity.class, p.getBoundingBox().grow(16)).stream().findFirst().ifPresent(c -> fait.accept(p, c));
		});
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			preparer();
		if (tic == 20)
			cmds("gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
					"gamerule doWeatherCycle false", "gamerule doMobLoot false", "gamemode creative @a", "time set 6000", "weather clear",
					"fill -30 99 -30 30 99 30 minecraft:grass_block", "tp @a 0.5 100 0.5 0 5");
		for (Action x : ACTIONS)
			if (x.quand == tic)
				x.fait.run();
		if (tic == fin + 20) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
