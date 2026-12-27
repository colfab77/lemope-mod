package net.mcreator.lemopemod.tortue.client;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.Hand;
import net.minecraft.potion.Effects;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.magie.client.EssaiVisuel;

import java.util.function.Consumer;
import java.util.List;
import java.util.ArrayList;

/**
 * Essai des Griffes d'Igrogne et de l'Aiguillon de Beezdardar (-Dlemope.essai.sorts=sanctuaire, sur GitHub).
 * Chaque verification s'ecrit « SANCTUAIRE ... OK » ou « ECHEC ».
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiSanctuaire {
	private EssaiSanctuaire() {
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
	private static float vieTortue, face, avant, voisin;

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
		EssaiVisuel.log("SANCTUAIRE " + quoi + (ok ? " OK " : " ECHEC ") + detail);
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

	private static void frapper(int attendre, String nom) {
		serveur(attendre, p -> {
			p.world.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(40), x -> x.getTags().contains(nom)).forEach(x -> {
				x.hurtResistantTime = 0;
				p.attackTargetEntityWithCurrentItem(x);
			});
		});
	}

	private static void clicDroit(int attendre) {
		a(attendre, () -> {
			Minecraft mc = Minecraft.getInstance();
			mc.playerController.processRightClick(mc.player, mc.world, Hand.MAIN_HAND);
		});
	}

	private static String poser(String type, String nom, String ou, int tourne) {
		return "summon " + type + " " + ou + " {NoAI:1b,PersistenceRequired:1b,Tags:[\"" + nom + "\"],Rotation:[" + tourne + "f,0f]}";
	}

	private static void preparer() {
		cmds(20, "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "gamerule doMobSpawning false", "gamerule doDaylightCycle false",
				"gamerule doWeatherCycle false", "difficulty normal", "time set 13500", "weather clear", "gamemode survival @a",
				"fill -30 99 -30 30 99 30 minecraft:grass_block", "fill -30 100 -30 30 112 30 minecraft:air", "tp @a 0.5 100 0.5 0 0", "clear @a",
				"effect give @a minecraft:night_vision 9999 0 true", "replaceitem entity @a hotbar.0 lemopemodv2:griffes_igrogne",
				"replaceitem entity @a hotbar.1 lemopemodv2:aiguillon_beezdardar");
		a(10, () -> Minecraft.getInstance().player.inventory.currentItem = 0);
		photo("01_griffes_main");
		vue(10, PointOfView.THIRD_PERSON_FRONT);
		photo("02_griffes_joueur");
		vue(10, PointOfView.FIRST_PERSON);
		// --- le bond : un zombie a 6 blocs, une tortue sur le chemin
		cmds(30, poser("minecraft:zombie", "proie", "0.5 100 6.5", 180), poser("lemopemodv2:tortuewarrior_2", "tortue", "1.6 100 4", 180));
		photo("03_avant_bond");
		serveur(1, p -> vieTortue = vie(p, "tortue"));
		clicDroit(12);
		photo("04_bond");
		serveur(20, p -> verdict("le bond touche et plaque", vie(p, "proie") < 20 && mob(p, "proie").isPotionActive(Effects.SLOWNESS), vie(p, "proie") + " a " + p.getPositionVec()));
		serveur(5, p -> verdict("la proie brille", mob(p, "proie").isPotionActive(Effects.GLOWING), ""));
		serveur(5, p -> verdict("la tortue est epargnee", vieTortue > 0 && vie(p, "tortue") == vieTortue, vie(p, "tortue")));
		serveur(5, p -> verdict("le bond se repose", p.getCooldownTracker().hasCooldown(p.getHeldItemMainhand().getItem()), ""));
		photo("05_plaquee");
		serveur(5, p -> mob(p, "proie").setHealth(1));
		frapper(5, "proie");
		serveur(5, p -> verdict("la proie tuee rend le bond", !p.getCooldownTracker().hasCooldown(p.getHeldItemMainhand().getItem()), ""));
		// --- dans le dos : face, puis dos
		cmds(30, "kill @e[type=!player]", "tp @a 0.5 100 0.5 0 0", poser("minecraft:husk", "face", "0.5 100 2.5", 180));
		frapper(5, "face");
		serveur(5, p -> face = 20 - vie(p, "face"));
		cmds(30, "kill @e[type=!player]", poser("minecraft:husk", "dos", "0.5 100 2.5", 0));
		frapper(5, "dos");
		serveur(5, p -> verdict("plus fort dans le dos", 20 - vie(p, "dos") > face * 1.2 && face > 0, face + " puis " + (20 - vie(p, "dos"))));
		// --- la chute apres un bond
		cmds(30, "kill @e[type=!player]", "effect give @a minecraft:instant_health 1 5", "tp @a 0.5 100 0.5 0 -80");
		clicDroit(60);
		serveur(5, p -> verdict("retombe sans mal", p.getHealth() == p.getMaxHealth(), p.getHealth()));
		// --- les dards
		a(10, () -> Minecraft.getInstance().player.inventory.currentItem = 1);
		cmds(30, "tp @a 0.5 100 0.5 0 0", "kill @e[type=!player]", poser("minecraft:wither_skeleton", "pique", "0.5 100 3", 180), poser("minecraft:husk", "voisin", "2.5 100 4", 180));
		photo("06_aiguillon_main");
		clicDroit(10);
		photo("07_aucun_dard");
		serveur(1, p -> mob(p, "pique").getAttribute(Attributes.MAX_HEALTH).setBaseValue(100));
		serveur(5, p -> mob(p, "pique").setHealth(100));
		for (int i = 0; i < 5; i++)
			frapper(15, "pique");
		photo("08_cinq_dards");
		serveur(1, p -> {
			avant = vie(p, "pique");
			voisin = vie(p, "voisin");
		});
		clicDroit(3);
		photo("09_eclat");
		serveur(5, p -> verdict("les dards eclatent", Math.abs(avant - vie(p, "pique") - 25) < 0.6, avant + " puis " + vie(p, "pique")));
		serveur(5, p -> verdict("le voisin est eclabousse", vie(p, "voisin") < voisin, voisin + " puis " + vie(p, "voisin")));
		serveur(5, p -> verdict("la cible est paralysee", mob(p, "pique").isPotionActive(Effects.SLOWNESS), ""));
		cmds(10, "kill @e[type=!player]");
		vue(15, PointOfView.THIRD_PERSON_FRONT);
		photo("10_aiguillon_joueur");
		vue(5, PointOfView.FIRST_PERSON);
		// --- l'arc du Geant, au repos puis tendu
		cmds(20, "kill @e[type=!player]", "replaceitem entity @a hotbar.2 lemopemodv2:arc_os", "give @a minecraft:arrow 16", "give @a lemopemodv2:talisman_fletrissure");
		a(20, () -> Minecraft.getInstance().player.inventory.currentItem = 2);
		photo("12_arc_main");
		touche(10, true);
		photo("13_arc_mi_tendu");
		a(15, () -> {
		});
		photo("14_arc_tendu");
		vue(10, PointOfView.THIRD_PERSON_FRONT);
		photo("15_arc_joueur");
		vue(10, PointOfView.THIRD_PERSON_BACK);
		photo("16_arc_dos");
		touche(5, false);
		vue(10, PointOfView.FIRST_PERSON);
		photo("17_arc_lache");
		a(20, () -> Minecraft.getInstance().displayGuiScreen(new InventoryScreen(Minecraft.getInstance().player)));
		photo("11_inventaire");
		// --- la lance : en main, un dard en vol, cinq dards plantes, puis l'eclat
		a(5, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(30, "kill @e[type=!player]", "tp @a 0.5 100 0.5 0 0", "replaceitem entity @a hotbar.3 lemopemodv2:lance_beezdardar",
				poser("minecraft:wither_skeleton", "loin", "0.5 100 14.5", 180), poser("lemopemodv2:tortuewarrior_2", "tortue2", "0.5 100 7.5", 180));
		a(20, () -> Minecraft.getInstance().player.inventory.currentItem = 3);
		photo("18_lance_main");
		vue(10, PointOfView.THIRD_PERSON_FRONT);
		photo("19_lance_joueur");
		vue(10, PointOfView.THIRD_PERSON_BACK);
		photo("20_lance_dos");
		vue(10, PointOfView.FIRST_PERSON);
		serveur(1, p -> {
			mob(p, "loin").getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
			mob(p, "loin").setHealth(200);
			vieTortue = vie(p, "tortue2");
		});
		clicDroit(2);
		photo("21_dard_en_vol");
		a(15, () -> {
		});
		for (int i = 0; i < 4; i++)
			clicDroit(20);
		serveur(5, p -> {
			avant = vie(p, "loin");
			verdict("cinq dards touchent de loin", mob(p, "loin").getPersistentData().getInt("lemope_dards") == 5 && avant < 175, avant);
		});
		serveur(5, p -> verdict("le dard epargne la tortue", vie(p, "tortue2") == vieTortue, vie(p, "tortue2")));
		serveur(5, p -> {
			p.setSneaking(true);
			p.getHeldItemMainhand().useItemRightClick(p.world, p, Hand.MAIN_HAND);
			p.setSneaking(false);
		});
		serveur(5, p -> verdict("les dards de la lance eclatent", Math.abs(avant - vie(p, "loin") - 25) < 0.6, avant + " puis " + vie(p, "loin")));
		// --- l'arc d'os : trois fleches, une petite creature puis le Dragon squelette
		cmds(20, "kill @e[type=!player]", "time set 6000", "tp @a 0.5 100 0.5 0 -10", "summon minecraft:phantom 0.5 110 12.5 {PersistenceRequired:1b,Tags:[\"vole\"]}");
		serveur(5, p -> {
			mob(p, "vole").getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
			mob(p, "vole").setHealth(200);
		});
		for (int i = 0; i < 3; i++)
			fleche("vole");
		photo("22_chaines_chute");
		a(25, () -> {
		});
		photo("23_chaines_sol");
		serveur(40, p -> verdict("la creature est clouee", mob(p, "vole").getPosY() < 100.3 && chaines(p) == 1, mob(p, "vole").getPositionVec()));
		serveur(60, p -> verdict("elle l'est encore", mob(p, "vole").getPosY() < 100.3, mob(p, "vole").getPositionVec()));
		serveur(5, p -> verdict("puis elle est liberee", chaines(p) == 0, chaines(p)));
		cmds(20, "kill @e[type=!player]", "effect give @a minecraft:resistance 60 4 true", "tp @a 0.5 100 -10.5 0 -5",
				"summon lemopemodv2:dragonsquelette 0.5 116 12.5 {PersistenceRequired:1b,Tags:[\"dragon\"]}");
		serveur(1, p -> {
			net.mcreator.lemopemod.entity.DragonsqueletteEntity.CustomEntity d = (net.mcreator.lemopemod.entity.DragonsqueletteEntity.CustomEntity) mob(p, "dragon");
			d.setPosition(0.5, 116, 12.5);
			d.setVol(true);
			EssaiVisuel.log("SANCTUAIRE dragon en vol " + d.enVol() + " a " + d.getPositionVec());
		});
		for (int i = 0; i < 6; i++) {
			serveur(2, p -> {
				if (chaines(p) == 0)
					mob(p, "dragon").setPosition(0.5, 116, 12.5);
			});
			fleche("dragon");
			serveur(1, p -> EssaiVisuel.log("SANCTUAIRE fleche sur le dragon : " + mob(p, "dragon").getPersistentData().getInt("lemope_os_fleches") + " a "
					+ mob(p, "dragon").getPositionVec() + " chaines " + chaines(p)));
		}
		photo("24_dragon_chute");
		photo("25_dragon_cloue");
		serveur(5, p -> {
			net.mcreator.lemopemod.entity.DragonsqueletteEntity.CustomEntity d = (net.mcreator.lemopemod.entity.DragonsqueletteEntity.CustomEntity) mob(p, "dragon");
			verdict("le Dragon est cloue", !d.enVol() && d.getPosY() < 100.3 && chaines(p) == 1, d.getPositionVec());
		});
		serveur(60, p -> verdict("il est assomme", ((net.mcreator.lemopemod.entity.DragonsqueletteEntity.CustomEntity) mob(p, "dragon")).ia.multiplicateurDegats() > 1, ""));
		serveur(5, p -> verdict("le Dragon est libere", chaines(p) == 0, chaines(p)));
		cmds(5, "effect clear @a");
		// --- le Belbe bleu apparait en plein jour, sur l'herbe
		a(5, () -> Minecraft.getInstance().displayGuiScreen(null));
		cmds(40, "kill @e[type=!player]", "time set 6000");
		serveur(5, p -> {
			net.minecraft.entity.EntityType<?> t = net.mcreator.lemopemod.entity.MonturesquelettiquenonsquelettiqueEntity.entity;
			net.minecraft.util.math.BlockPos ou = new net.minecraft.util.math.BlockPos(5, 100, 5);
			net.minecraft.entity.MobEntity b = (net.minecraft.entity.MobEntity) t.create(p.world);
			b.setPosition(5.5, 100, 5.5);
			boolean place = net.minecraft.entity.EntitySpawnPlacementRegistry.canSpawnEntity(t, p.getServerWorld(), net.minecraft.entity.SpawnReason.NATURAL, ou,
					p.getRNG());
			verdict("le Belbe apparait de jour", place && b.canSpawn(p.world, net.minecraft.entity.SpawnReason.NATURAL), place);
		});
		String[] armes = {"lemopemodv2:aiguillon_beezdardar", "lemopemodv2:lance_beezdardar"};
		for (int tour = 0; tour < 3; tour++) {
			for (String arme : armes)
				combattre(arme, "une meute de la Valse, tour " + tour, "squeletteavecepee", "squeletteavecepee", "squeletteavecepee", "squeletteavecepee",
						"squeletteavecepeealpha", "squeletteavecepeealpha", "chevaliersquelettique", "chevaliersquelettique");
			cmds(20, "kill @a");
			a(20, () -> {
				Minecraft.getInstance().player.respawnPlayer();
				Minecraft.getInstance().displayGuiScreen(null);
			});
		}

	}

	private static int chaines(ServerPlayerEntity p) {
		return p.world.getEntitiesWithinAABB(net.mcreator.lemopemod.invocation.ChainesOs.class, p.getBoundingBox().grow(60), x -> x.isAlive()).size();
	}

	/** Une fleche de l'arc d'os, tiree par le joueur juste sous la creature. */
	private static void fleche(String nom) {
		serveur(12, p -> {
			if (chaines(p) > 0)
				return;
			LivingEntity x = mob(p, nom);
			x.hurtResistantTime = 0;
			net.minecraft.entity.projectile.AbstractArrowEntity f = new net.minecraft.entity.projectile.ArrowEntity(p.world, p);
			f = ((net.minecraft.item.BowItem) net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation("lemopemodv2:arc_os")))
					.customArrow(f);
			f.setPosition(x.getPosX(), x.getPosY() - 1.5, x.getPosZ());
			f.shoot(0, 1, 0, 2, 0);
			p.world.addEntity(f);
		});
	}

	// ------------------------------------------------------------------ de vrais combats, en tenue du samourai
	private static boolean combat;
	private static int duree, coups;
	private static float recus;

	/** Le joueur reste sur place et frappe l'ennemi le plus proche des que son arme est prete ; les monstres gardent leur IA. */
	private static void combattre(String arme, String quoi, String... ennemis) {
		cmds(20, "kill @e[type=!player]", "time set 18000", "difficulty hard", "tp @a 0.5 100 0.5 0 0", "effect clear @a", "effect give @a minecraft:instant_health 1 5",
				"effect give @a minecraft:saturation 1 5", "replaceitem entity @a hotbar.0 " + arme, "replaceitem entity @a armor.head lemopemodv2:samourai_tortue_helmet",
				"replaceitem entity @a armor.chest lemopemodv2:samourai_tortue_chestplate",
				"replaceitem entity @a armor.legs lemopemodv2:samourai_tortue_leggings", "replaceitem entity @a armor.feet lemopemodv2:samourai_tortue_boots");
		a(5, () -> Minecraft.getInstance().player.inventory.currentItem = 0);
		for (int i = 0; i < ennemis.length; i++) {
			double t = Math.PI * 2 * i / ennemis.length;
			cmds(1, "summon lemopemodv2:" + ennemis[i] + " " + (0.5 + 5 * Math.cos(t)) + " 100 " + (0.5 + 5 * Math.sin(t)) + " {PersistenceRequired:1b,Tags:[\"duel\"]}");
		}
		a(1, () -> {
			duree = 0;
			coups = 0;
			recus = 0;
			combat = true;
		});
		serveur(700, p -> {
		});
		serveur(5, p -> {
			combat = false;
			EssaiVisuel.log("SANCTUAIRE COMBAT " + arme + " contre " + quoi + " : " + (p.getHealth() <= 0 ? "PERDU" : mob(p, "duel") == null ? "GAGNE" : "PAS FINI")
					+ " en " + duree / 20F + " s, vie " + p.getHealth() + ", " + coups + " coups recus, " + recus + " degats, armure " + p.getTotalArmorValue() + ", a " + p.getPositionVec()
					+ " effets " + p.getActivePotionEffects() + " fin");
			p.world.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(60), x -> x.getTags().contains("duel"))
					.forEach(x -> EssaiVisuel.log("SANCTUAIRE RESTE " + x.getType().getRegistryName() + " vie " + x.getHealth() + " a " + x.getPositionVec()
							+ " cible " + (((net.minecraft.entity.MobEntity) x).getAttackTarget() != null) + " age " + x.ticksExisted + " chemin " + !((net.minecraft.entity.MobEntity) x).getNavigator().noPath()
							+ " pousse " + ((net.minecraft.entity.MobEntity) x).getMoveHelper().isUpdating() + " " + x.moveForward + " " + x.getMotion() + " sur " + x.world.getBlockState(x.getPosition()) + " " + x.getActivePotionEffects() + " fin"));
		});
		a(20, () -> {
			if (Minecraft.getInstance().player.getHealth() <= 0)
				Minecraft.getInstance().player.respawnPlayer();
			Minecraft.getInstance().displayGuiScreen(null);
		});
	}

	@SubscribeEvent
	public static void duel(TickEvent.PlayerTickEvent e) {
		if (!combat || e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity) || e.player.getHealth() <= 0)
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) e.player;
		LivingEntity cible = null;
		boolean reste = false;
		for (LivingEntity x : p.world.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(40), x -> x.isAlive() && x.getTags().contains("duel"))) {
			reste = true;
			if (x.getDistance(p) < 3.2F && (cible == null || x.getDistanceSq(p) < cible.getDistanceSq(p)))
				cible = x;
		}
		if (reste)
			duree++;
		if (p.getHeldItemMainhand().getItem().getRegistryName().getPath().startsWith("lance") && reste) {
			tirer(p);
			return;
		}
		if (cible != null && p.getCooledAttackStrength(0.5F) >= 1) {
			p.attackTargetEntityWithCurrentItem(cible);
			p.resetCooldown();
		}
	}

	/** Avec la lance : un dard sur le plus proche des que possible, et l'eclat quand il en porte cinq. */
	private static void tirer(ServerPlayerEntity p) {
		LivingEntity cible = null;
		for (LivingEntity x : p.world.getEntitiesWithinAABB(LivingEntity.class, p.getBoundingBox().grow(40), x -> x.isAlive() && x.getTags().contains("duel")))
			if (cible == null || x.getDistanceSq(p) < cible.getDistanceSq(p))
				cible = x;
		if (cible == null || p.getCooldownTracker().hasCooldown(p.getHeldItemMainhand().getItem()))
			return;
		double dx = cible.getPosX() - p.getPosX(), dy = cible.getPosYHeight(0.6) - p.getPosYEye(), dz = cible.getPosZ() - p.getPosZ();
		p.rotationYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
		p.rotationPitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
		p.setSneaking(cible.getPersistentData().getInt("lemope_dards") >= 5 && cible.getPersistentData().contains("lemope_dards_fin"));
		p.getHeldItemMainhand().useItemRightClick(p.world, p, Hand.MAIN_HAND);
		p.setSneaking(false);
	}

	@SubscribeEvent
	public static void blessure(LivingDamageEvent e) {
		if (combat && e.getEntityLiving() instanceof ServerPlayerEntity) {
			coups++;
			recus += e.getAmount();
		}
		if (!combat && e.getEntityLiving() instanceof ServerPlayerEntity)
			EssaiVisuel.log("BLESSURE " + e.getSource().getDamageType() + " " + e.getAmount() + " chute " + e.getEntityLiving().fallDistance + " vie "
					+ e.getEntityLiving().getHealth() + " " + e.getEntityLiving().getPersistentData());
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
