package net.mcreator.lemopemod.grenouille;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.Hand;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.monster.RavagerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.rat.RatTribuEntity;
import net.mcreator.lemopemod.magie.client.EssaiVisuel;
import net.mcreator.lemopemod.lezard.HommeLezard;
import net.mcreator.lemopemod.lezard.EssaiLezards;

/**
 * Essai visuel du peuple des grenouilles (-Dlemope.essai.sorts=grenouilles, sur GitHub) : les robes, les gestes de chaque
 * rang, la libellule et ses cavaliers, le joueur en vol, puis une vraie melee. Meme mise en scene que {@link EssaiLezards}.
 */
@OnlyIn(Dist.CLIENT)
public final class EssaiGrenouilles {
	private static final String[] RANGS = {"grenouille_sauteur", "grenouille_lame", "grenouille_chevalier", "grenouille_rempart", "grenouille_chamane",
			"grenouille_reine"};
	private static final String LIBELLULE = "libellule_des_brumes";

	private EssaiGrenouilles() {
	}

	/** A appeler avant d'inscrire EssaiLezards : il joue alors les scenes d'ici. */
	public static void preparer() {
		EssaiLezards.scenario = EssaiGrenouilles::scenes;
	}

	private static void scenes() {
		for (int r = 0; r < HommeLezard.NB_ROBES; r++) {
			String[] l = new String[RANGS.length];
			for (int i = 0; i < RANGS.length; i++)
				l[i] = EssaiLezards.invoquer(RANGS[i], 6 - i * 2.3, 8.5, EssaiLezards.FACE + ",Variante:" + r);
			EssaiLezards.scene(PointOfView.FIRST_PERSON, l);
			EssaiLezards.photo(45, "peuple_robe" + r);
			EssaiLezards.avancer(50);
		}
		for (int i = 0; i < RANGS.length; i++) {
			byte geste = i == 0 ? RatTribuEntity.ANIM_TIR : i >= 4 ? RatTribuEntity.ANIM_SORT : 0;
			EssaiLezards.scene(PointOfView.FIRST_PERSON, EssaiLezards.invoquer(RANGS[i], 2.2, 5.6, EssaiLezards.FACE),
					EssaiLezards.invoquer(RANGS[i], -1.6, 5.6, EssaiLezards.FACE.replace("205f", "255f")));
			EssaiLezards.photo(40, RANGS[i] + "_repos");
			EssaiLezards.agir(42, HommeGrenouille.class, e -> {
				if (geste != 0)
					e.world.setEntityState(e, geste);
				else
					e.swingArm(Hand.MAIN_HAND);
			});
			EssaiLezards.film(RANGS[i] + "_geste1", 46, 49, 52);
			EssaiLezards.film(RANGS[i] + "_geste2", 55, 60, 66);
			EssaiLezards.agir(74, HommeGrenouille.class, e -> e.world.setEntityState(e, RatTribuEntity.ANIM_CRI));
			EssaiLezards.photo(92, RANGS[i] + "_cri");
			EssaiLezards.agir(110, HommeGrenouille.class, LivingEntity::onKillCommand);
			EssaiLezards.photo(134, RANGS[i] + "_mort");
			EssaiLezards.avancer(142);
		}
		String[] harnais = {",Variante:0", ",Variante:1,Selle:1b", ",Variante:2,Selle:1b,Coffre:1b"};
		for (int i = 0; i < harnais.length; i++) {
			EssaiLezards.scene(PointOfView.FIRST_PERSON, EssaiLezards.invoquer(LIBELLULE, 0.5, 8, EssaiLezards.FACE + harnais[i]));
			EssaiLezards.photo(40, LIBELLULE + "_harnais" + i);
			EssaiLezards.avancer(45);
		}
		EssaiLezards.scene(PointOfView.FIRST_PERSON, EssaiLezards.invoquer(LIBELLULE, 0.5, 8, EssaiLezards.FACE
				+ ",Variante:3,Selle:1b,Coffre:1b,Passengers:[{id:\"lemopemodv2:grenouille_chevalier\",NoAI:1b,PersistenceRequired:1b,Rotation:[205f,0f]}]"));
		EssaiLezards.photo(40, LIBELLULE + "_cavalier");
		EssaiLezards.avancer(45);
		// le joueur la monte, puis elle s'envole (poussee vers le haut : pas de touche dans un essai)
		EssaiLezards.scene(PointOfView.THIRD_PERSON_BACK, EssaiLezards.invoquer(LIBELLULE, 0.5, 3, EssaiLezards.FACE + ",Variante:0,Selle:1b"));
		EssaiLezards.a(12, () -> {
			IntegratedServer s = Minecraft.getInstance().getIntegratedServer();
			s.execute(() -> {
				for (ServerPlayerEntity j : s.getPlayerList().getPlayers())
					for (MontureLibellule b : j.world.getEntitiesWithinAABB(MontureLibellule.class, j.getBoundingBox().grow(20))) {
						b.apprivoiser(j);
						b.func_230254_b_(j, Hand.MAIN_HAND);
						EssaiVisuel.log("libellule montee " + b.isBeingRidden());
					}
			});
		});
		EssaiLezards.photo(40, LIBELLULE + "_joueur_sol");
		EssaiLezards.a(42, () -> {
			if (Minecraft.getInstance().player.getRidingEntity() != null)
				Minecraft.getInstance().player.getRidingEntity().setMotion(0, 1.6, 0);
		});
		EssaiLezards.photo(58, LIBELLULE + "_joueur_vol");
		EssaiLezards.a(60, () -> Minecraft.getInstance().gameSettings.setPointOfView(PointOfView.THIRD_PERSON_FRONT));
		EssaiLezards.photo(66, LIBELLULE + "_joueur_face");
		EssaiLezards.a(68, () -> Minecraft.getInstance().gameSettings.setPointOfView(PointOfView.FIRST_PERSON));
		EssaiLezards.photo(74, LIBELLULE + "_joueur_yeux");
		EssaiLezards.avancer(80);
		// melees : chacun contre un ravageur immobile
		String proie = "summon minecraft:ravager -2 100 12 {NoAI:1b,PersistenceRequired:1b,Attributes:[{Name:\"generic.max_health\",Base:900}],Health:900f}";
		String[][] groupes = {{"grenouille_sauteur", "grenouille_lame"}, {"grenouille_rempart", "grenouille_chamane"}, {"grenouille_reine"}, {LIBELLULE}};
		for (String[] g : groupes) {
			String[] l = new String[g.length + 2];
			l[0] = "difficulty normal";
			l[1] = proie;
			for (int i = 0; i < g.length; i++)
				l[i + 2] = "summon lemopemodv2:" + g[i] + " " + (6 - i * 3) + " 100 " + (9 + i) + (g[i].equals(LIBELLULE)
						? " {Selle:1b,Passengers:[{id:\"lemopemodv2:grenouille_chevalier\",PersistenceRequired:1b}]}"
						: " {PersistenceRequired:1b}");
			EssaiLezards.scene(PointOfView.FIRST_PERSON, l);
			EssaiLezards.agir(8, RatTribuEntity.class, m -> {
				for (LivingEntity r : m.world.getEntitiesWithinAABB(RavagerEntity.class, m.getBoundingBox().grow(30)))
					m.setAttackTarget(r);
			});
			EssaiLezards.film("combat_" + g[0] + "1", 16, 24, 32);
			EssaiLezards.film("combat_" + g[0] + "2", 42, 54, 66);
			EssaiLezards.film("combat_" + g[0] + "3", 80, 95, 110);
			EssaiLezards.agir(115, RavagerEntity.class, r -> EssaiVisuel.log("ravageur contre " + g[0] + " : " + r.getHealth()));
			EssaiLezards.avancer(120);
		}
	}
}
