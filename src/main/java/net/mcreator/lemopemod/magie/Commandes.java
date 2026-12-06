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
		}))));
	}
}
