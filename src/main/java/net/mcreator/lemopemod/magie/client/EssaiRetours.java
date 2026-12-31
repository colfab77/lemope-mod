package net.mcreator.lemopemod.magie.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.Hand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.client.Minecraft;


import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

/** Mousquet, pouvoirs d'oricron, montures et pingouin (-Dlemope.essai.sorts=retours, sur GitHub). Chaque verification s'ecrit « RETOURS ... OK » ou « ECHEC ». */
@OnlyIn(Dist.CLIENT)
public final class EssaiRetours {
	private EssaiRetours() {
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
	private static int tic = -1, fin = 60;
	private static float avant;
	private static net.minecraft.util.math.vector.Vector3d depart;

	private static void a(int attendre, Runnable fait) {
		ACTIONS.add(new Action(fin, fait));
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
		EssaiVisuel.log("RETOURS " + quoi + (ok ? " OK " : " ECHEC ") + detail);
	}

	private static void touche(int attendre, boolean appuyee) {
		a(attendre, () -> KeyBinding.setKeyBindState(Minecraft.getInstance().gameSettings.keyBindUseItem.getKey(), appuyee));
	}

	private static void vue(int attendre, PointOfView v) {
		a(attendre, () -> Minecraft.getInstance().gameSettings.setPointOfView(v));
	}

	private static LivingEntity mob(ServerPlayerEntity p, String nom) {
		for (LivingEntity x : p.world.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(40), x -> x.getTags().contains(nom)))
			return x;
		return null;
	}

	private static float vie(ServerPlayerEntity p, String nom) {
		LivingEntity x = mob(p, nom);
		return x == null ? -1 : x.getHealth();
	}

	private static void main(ServerPlayerEntity p, String objet) {
		p.setHeldItem(Hand.MAIN_HAND, objet == null ? ItemStack.EMPTY : new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation(objet))));
	}

	private static void avancer(int attendre, boolean appuyee) {
		a(attendre, () -> KeyBinding.setKeyBindState(Minecraft.getInstance().gameSettings.keyBindForward.getKey(), appuyee));
	}

	private static void sauter(int attendre, boolean appuyee) {
		a(attendre, () -> KeyBinding.setKeyBindState(Minecraft.getInstance().gameSettings.keyBindJump.getKey(), appuyee));
	}

	private static void net(String... plus) {
		cmds(20, "kill @e[type=!player]", "tp @a 0.5 100 0.5 0 0");
		cmds(20, plus);
	}

	/** Le meme cavalier (un zombie des sables, assis comme un joueur) vu de cote. */
	private static void cote(String type, String nom, double recul) {
		net("summon " + type + " 0.5 100 3 {PersistenceRequired:1b,Tags:[\"bete\"],Rotation:[0f,0f]}", "summon minecraft:husk 3 100 3 {NoAI:1b,PersistenceRequired:1b,Tags:[\"cavalier\"]}",
				"tp @a " + (0.5 + recul) + " 101 4 90 0");
		serveur(40, p -> {
			mob(p, "cavalier").startRiding(mob(p, "bete"), true);
			((net.minecraft.entity.MobEntity) mob(p, "bete")).setNoAI(true);
		});
		photo(nom + "_cote");
	}

	private static void monter(String type, String friandise, String nom, boolean vole) {
		net("summon " + type + " 0.5 100 3 {PersistenceRequired:1b,Tags:[\"bete\"],Rotation:[0f,0f]}");
		serveur(5, p -> {
			LivingEntity b = mob(p, "bete");
			for (int i = 0; i < 60 && friandise != null; i++) {
				main(p, friandise);
				((net.minecraft.entity.MobEntity) b).processInitialInteract(p, Hand.MAIN_HAND);
			}
			main(p, null);
			depart = b.getPositionVec();
			b.processInitialInteract(p, Hand.MAIN_HAND);
		});
		vue(20, PointOfView.THIRD_PERSON_BACK);
		serveur(2, p -> verdict(nom + " monte", p.getRidingEntity() == mob(p, "bete"), p.getRidingEntity()));
		photo(nom + "_dos");
		if (vole) {
			sauter(30, true);
			sauter(2, false);
		}
		avancer(40, true);
		photo(nom + "_marche");
		avancer(5, false);
		serveur(5, p -> {
			net.minecraft.util.math.vector.Vector3d d = p.getPositionVec().subtract(depart);
			verdict(nom + " avance", d.z > 4 && (!vole || d.y > 3), d);
			p.stopRiding();
		});
		vue(5, PointOfView.FIRST_PERSON);
	}

	private static void preparer() {
		cmds(20, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
				"gamerule doWeatherCycle false", "difficulty normal", "time set 6000", "weather clear", "gamemode survival @a", "effect give @a minecraft:resistance 9999 4 true",
				"fill -20 99 -10 20 99 60 minecraft:stone", "fill -20 100 -10 20 112 24 minecraft:air", "fill -20 100 25 20 112 60 minecraft:air", "tp @a 0.5 100 0.5 0 0");
		// --- le mousquet
		net("replaceitem entity @a hotbar.0 lemopemodv2:mousquet_rat", "replaceitem entity @a hotbar.1 lemopemodv2:cartouche_rat 5",
				"summon minecraft:husk 0.5 100 12.5 {NoAI:1b,Health:100f,Attributes:[{Name:\"minecraft:generic.max_health\",Base:100}],PersistenceRequired:1b,Tags:[\"cible\"],Rotation:[180f,0f]}");
		a(5, () -> Minecraft.getInstance().player.inventory.currentItem = 0);
		photo("01_mousquet_vide");
		touche(22, true);
		photo("02_mousquet_charge");
		vue(5, PointOfView.THIRD_PERSON_FRONT);
		photo("03_mousquet_charge_joueur");
		vue(15, PointOfView.FIRST_PERSON);
		touche(5, false);
		serveur(5, p -> verdict("la balle est dans le canon", net.mcreator.lemopemod.rat.ArmesRats.Mousquet.charge(p.getHeldItemMainhand()) && p.inventory.getStackInSlot(1).getCount() == 4,
				p.getHeldItemMainhand().getTag()));
		a(10, () -> Minecraft.getInstance().player.inventory.currentItem = 5);
		a(15, () -> Minecraft.getInstance().player.inventory.currentItem = 0);
		photo("04_mousquet_pret");
		vue(5, PointOfView.THIRD_PERSON_FRONT);
		photo("05_mousquet_pret_joueur");
		vue(5, PointOfView.FIRST_PERSON);
		serveur(5, p -> {
			avant = vie(p, "cible");
			verdict("elle y reste quand on le range", net.mcreator.lemopemod.rat.ArmesRats.Mousquet.charge(p.getHeldItemMainhand()), "");
		});
		touche(1, true);
		touche(1, false);
		photo("06_mousquet_tir");
		serveur(10, p -> verdict("le tir touche", vie(p, "cible") < avant && !net.mcreator.lemopemod.rat.ArmesRats.Mousquet.charge(p.getHeldItemMainhand()), avant + " puis " + vie(p, "cible")));
		// --- l'epee d'oricron
		net("replaceitem entity @a hotbar.0 lemopemodv2:lame_oricron", "summon minecraft:husk 0.5 100 3 {NoAI:1b,Health:100f,Attributes:[{Name:\"minecraft:generic.max_health\",Base:100}],PersistenceRequired:1b,Tags:[\"cible\"],Rotation:[180f,0f]}",
				"summon minecraft:husk 0.5 100 9 {NoAI:1b,Health:100f,Attributes:[{Name:\"minecraft:generic.max_health\",Base:100}],PersistenceRequired:1b,Tags:[\"fond\"],Rotation:[180f,0f]}");
		for (int i = 0; i < 5; i++)
			serveur(16, p -> {
				mob(p, "cible").setHealth(100);
				mob(p, "cible").hurtResistantTime = 0;
				p.attackTargetEntityWithCurrentItem(mob(p, "cible"));
			});
		photo("07_lame_eclats");
		serveur(1, p -> avant = vie(p, "fond"));
		touche(1, true);
		touche(3, false);
		photo("08_lame_croissant");
		serveur(15, p -> {
		});
		serveur(5, p -> verdict("le croissant traverse", avant - vie(p, "fond") > 25, avant + " puis " + vie(p, "fond")));
		// --- la lance d'oricron
		net("replaceitem entity @a hotbar.0 lemopemodv2:lanceoricron", "summon minecraft:husk 0.5 100 8 {NoAI:1b,Health:100f,Attributes:[{Name:\"minecraft:generic.max_health\",Base:100}],PersistenceRequired:1b,Tags:[\"cible\"],Rotation:[180f,0f]}",
				"summon minecraft:husk 0.5 100 12 {NoAI:1b,Health:100f,Attributes:[{Name:\"minecraft:generic.max_health\",Base:100}],PersistenceRequired:1b,Tags:[\"fond\"],Rotation:[180f,0f]}");
		touche(15, true);
		photo("09_lance_armee");
		touche(3, false);
		photo("10_lance_vol");
		a(60, () -> {
		});
		serveur(5, p -> verdict("la lance traverse et revient", vie(p, "cible") < 85 && vie(p, "fond") < 85 && !p.getHeldItemMainhand().isEmpty(), vie(p, "cible") + " et " + vie(p, "fond")));
		photo("11_lance_revenue");
		// --- les montures
		monter("lemopemodv2:yack", "lemopemodv2:fleuredegivre", "12_yack", false);
		serveur(5, p -> verdict("yack apprivoise", ((net.minecraft.entity.passive.TameableEntity) mob(p, "bete")).isTamed(), ""));
		monter("lemopemodv2:louplicorn", "minecraft:cod", "13_loup", false);
		monter("lemopemodv2:feuillage_colibri", "minecraft:sugar", "14_colibri", true);
		cote("lemopemodv2:yack", "15_yack", 7);
		cote("lemopemodv2:louplicorn", "16_loup", 6);
		cote("lemopemodv2:feuillage_colibri", "17_colibri", 6);
		for (String s : new String[]{"serpent_sonnette", "serpent_plumes", "basilic", "serpent_glace", "serpent_collerette"})
			cote("lemopemodv2:" + s, "18_" + s, 9);
		// --- le pingouin
		net("summon lemopemodv2:pinguin 0.5 100 3 {PersistenceRequired:1b,Tags:[\"bete\"],Rotation:[0f,0f]}");
		serveur(5, p -> {
			main(p, "lemopemodv2:beau_galet");
			mob(p, "bete").processInitialInteract(p, Hand.MAIN_HAND);
			verdict("le galet est pris", p.getHeldItemMainhand().isEmpty() && mob(p, "bete").writeWithoutTypeId(new net.minecraft.nbt.CompoundNBT()).toString().contains("Fidele:1b"), "");
		});
		photo("19_pingouin");
		cmds(120, "tp @a 0.5 100 16.5 180 0");
		serveur(5, p -> verdict("le pingouin suit", mob(p, "bete").getDistance(p) < 7.5F, mob(p, "bete").getPositionVec()));
		serveur(5, p -> {
			main(p, "lemopemodv2:bouteille_mer");
			p.getHeldItemMainhand().useItemRightClick(p.world, p, Hand.MAIN_HAND);
		});
		photo("20_bouteille");
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || mc.player == null || mc.world == null || mc.getIntegratedServer() == null)
			return;
		if (++tic == 0)
			preparer();
		for (Action x : ACTIONS)
			if (x.quand == tic)
				x.fait.run();
		if (tic == fin + 20) {
			EssaiVisuel.log("FIN");
			mc.shutdown();
		}
	}
}
