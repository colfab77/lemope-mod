package net.mcreator.lemopemod.magie;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.RegisterCommandsEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.command.Commands;
import net.minecraft.command.CommandSource;

import com.mojang.brigadier.arguments.StringArgumentType;

/**
 * La commande /magie (opérateurs) pour tester : tout apprendre, remplir le mana, vider les recharges, tout oublier,
 * apprendre un sort précis. Et une aide pour lancer une commande du jeu (météo).
 */
@Mod.EventBusSubscriber
public final class Commandes {
	private Commandes() {
	}

	public static void executer(ServerWorld w, String commande) {
		CommandSource src = w.getServer().getCommandSource().withFeedbackDisabled().withWorld(w);
		w.getServer().getCommandManager().handleCommand(src, commande);
	}

	/**
	 * La météo : les autres dimensions (dont celles du mod) suivent la météo du monde normal, on la change donc là-bas.
	 * Elle se voit partout où il y a un ciel.
	 */
	public static void meteo(ServerWorld w, String commande) {
		ServerWorld monde = w.getServer().getWorld(net.minecraft.world.World.OVERWORLD);
		executer(monde != null ? monde : w, commande);
	}

	@SubscribeEvent
	public static void onCommandes(RegisterCommandsEvent e) {
		e.getDispatcher().register(Commands.literal("magie").requires(s -> s.hasPermissionLevel(2)).then(Commands.literal("tout").executes(ctx -> {
			ServerPlayerEntity p = ctx.getSource().asPlayer();
			for (Element el : Element.values())
				MagieJoueur.ouvrirEcole(p, el);
			for (Sort s : Sort.TOUS)
				MagieJoueur.apprendre(p, s);
			MagieJoueur.mana(p, MagieJoueur.manaMax(p));
			MagieObjets.donnerGrimoire(p);
			MagieJoueur.synchroniser(p);
			ctx.getSource().sendFeedback(new StringTextComponent(TextFormatting.GOLD + "Tu connais les 90 sorts. Roue : maintiens Z. Lancer : C."), false);
			return 1;
		})).then(Commands.literal("element").then(Commands.argument("element", StringArgumentType.word()).executes(ctx -> {
			ServerPlayerEntity p = ctx.getSource().asPlayer();
			Element el = Element.parId(StringArgumentType.getString(ctx, "element"));
			if (el == null) {
				ctx.getSource().sendErrorMessage(new StringTextComponent("Éléments : eau, air, terre, feu, obscur, lumiere, plante, foudre, glace"));
				return 0;
			}
			MagieJoueur.ouvrirEcole(p, el);
			for (int i = 0; i < 10; i++)
				MagieJoueur.apprendre(p, Sort.de(el, i));
			// la roue montre cet élément
			for (int i = 0; i < MagieJoueur.ROUE; i++)
				MagieJoueur.assigner(p, i, Sort.de(el, i == 7 ? 9 : i).ordinal());
			MagieJoueur.mana(p, MagieJoueur.manaMax(p));
			MagieObjets.donnerGrimoire(p);
			MagieJoueur.synchroniser(p);
			ctx.getSource().sendFeedback(new StringTextComponent(TextFormatting.GOLD + "Les 10 sorts " + MagieJoueur.de(el) + " sont appris et rangés dans la roue."), false);
			return 1;
		}))).then(Commands.literal("mana").executes(ctx -> {
			ServerPlayerEntity p = ctx.getSource().asPlayer();
			MagieJoueur.mana(p, MagieJoueur.manaMax(p));
			MagieJoueur.synchroniser(p);
			return 1;
		})).then(Commands.literal("recharge").executes(ctx -> {
			ServerPlayerEntity p = ctx.getSource().asPlayer();
			MagieJoueur.donnees(p).put("recharges", new CompoundNBT());
			MagieJoueur.synchroniser(p);
			ctx.getSource().sendFeedback(new StringTextComponent(TextFormatting.GOLD + "Tous tes sorts sont rechargés."), false);
			return 1;
		})).then(Commands.literal("oublier").executes(ctx -> {
			MagieJoueur.toutOublier(ctx.getSource().asPlayer());
			ctx.getSource().sendFeedback(new StringTextComponent(TextFormatting.GOLD + "Tu as tout oublié de la magie élémentaire."), false);
			return 1;
		})).then(Commands.literal("lancer").then(Commands.argument("sort", StringArgumentType.word()).executes(ctx -> {
			ServerPlayerEntity p = ctx.getSource().asPlayer();
			Sort s;
			try {
				s = Sort.valueOf(StringArgumentType.getString(ctx, "sort").toUpperCase());
			} catch (IllegalArgumentException ex) {
				ctx.getSource().sendErrorMessage(new StringTextComponent("Sort inconnu (ex. : meteore, chaine_eclairs, titan)."));
				return 0;
			}
			if (!MagieJoueur.connait(p, s)) {
				MagieJoueur.ouvrirEcole(p, s.element);
				MagieJoueur.apprendre(p, s);
			}
			return MagieJoueur.lancer(p, s) ? 1 : 0;
		}))).then(Commands.literal("essai").executes(ctx -> essai(ctx.getSource()))));
	}

	/**
	 * Essai automatique (aussi depuis la console du serveur) : un faux joueur lance les 90 sorts devant un zombie,
	 * et on compte les sorts qui plantent. Sert au test du serveur sur GitHub.
	 */
	private static int essai(CommandSource src) {
		ServerWorld w = src.getServer().getWorld(net.minecraft.world.World.OVERWORLD);
		net.minecraftforge.common.util.FakePlayer fp = net.minecraftforge.common.util.FakePlayerFactory.get(w,
				new com.mojang.authlib.GameProfile(java.util.UUID.fromString("6c656d6f-7065-6d61-6769-650000000001"), "[MagieEssai]"));
		if (fp.connection == null)
			fp.connection = new net.minecraft.network.play.ServerPlayNetHandler(src.getServer(),
					new net.minecraft.network.NetworkManager(net.minecraft.network.PacketDirection.CLIENTBOUND), fp);
		int ok = 0, refus = 0, plantes = 0;
		StringBuilder erreurs = new StringBuilder();
		for (Sort s : Sort.TOUS) {
			fp.setPositionAndRotation(0.5, 201, 0.5, 0, 10);
			fp.setHealth(fp.getMaxHealth());
			net.minecraft.entity.monster.ZombieEntity z = net.minecraft.entity.EntityType.ZOMBIE.create(w);
			if (z != null) {
				z.setPositionAndRotation(0.5, 201, 6.5, 180, 0);
				w.addEntity(z);
			}
			try {
				if (Sorts.lancer(new Ctx(fp, s, 1F)))
					ok++;
				else
					refus++;
			} catch (Throwable t) {
				plantes++;
				StackTraceElement[] st = t.getStackTrace();
				erreurs.append(" | ").append(s.name()).append(": ").append(t).append(st.length > 0 ? " @ " + st[0] : "");
				org.apache.logging.log4j.LogManager.getLogger("lemope-magie").error("Sort " + s.name() + " a plante", t);
			}
			if (z != null)
				z.remove();
		}
		fp.abilities.allowFlying = false;
		fp.abilities.isFlying = false;
		String r = "MAGIE_ESSAI lances=" + ok + " refuses=" + refus + " plantes=" + plantes + erreurs;
		org.apache.logging.log4j.LogManager.getLogger("lemope-magie").info(r);
		src.sendFeedback(new StringTextComponent(r), false);
		return plantes == 0 ? 1 : 0;
	}
}
