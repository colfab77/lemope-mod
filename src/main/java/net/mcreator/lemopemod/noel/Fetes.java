package net.mcreator.lemopemod.noel;

import java.time.LocalDate;
import javax.annotation.Nullable;
import net.minecraft.command.Commands;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Le calendrier de Noel (date reelle de l'ordinateur ou du serveur) et les cadeaux de decembre.
 *
 * Du 1er au 31 decembre, chaque joueur recoit un cadeau par jour reel en jouant (un grand cadeau le 24 et le 25).
 * Celui du 24 contient toujours le grelot du traineau. Le Pere Noel en personne en offre un deuxieme par jour (clic droit).
 * Hors decembre, pas de cadeau (choix de colfab77 : le clan est alors seulement neutre).
 */
@Mod.EventBusSubscriber
public final class Fetes {
	/** Pour les essais (commande /noel fete) : null = la vraie date. */
	private static Boolean force = null;

	private Fetes() {
	}

	public static boolean decembre() {
		return force != null ? force : LocalDate.now().getMonthValue() == 12;
	}

	private static int jour() {
		LocalDate d = LocalDate.now();
		return d.getYear() * 10000 + d.getMonthValue() * 100 + d.getDayOfMonth();
	}

	private static CompoundNBT donnees(PlayerEntity p) {
		CompoundNBT persiste = p.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		p.getPersistentData().put(PlayerEntity.PERSISTED_NBT_TAG, persiste);
		CompoundNBT d = persiste.getCompound("lemope_noel");
		persiste.put("lemope_noel", d);
		return d;
	}

	/** Le cadeau du jour : grand le 24 et le 25 ; celui du 24 cache le grelot du traineau. */
	private static ItemStack cadeauDuJour() {
		int j = LocalDate.now().getDayOfMonth();
		boolean grand = LocalDate.now().getMonthValue() == 12 && (j == 24 || j == 25);
		ItemStack s = new ItemStack(grand ? ClanNoel.grandCadeau : ClanNoel.cadeau);
		if (grand && j == 24)
			s.getOrCreateTag().putBoolean("Traineau", true);
		return s;
	}

	private static void quotidien(PlayerEntity p) {
		if (!decembre())
			return;
		CompoundNBT d = donnees(p);
		if (d.getInt("Jour") == jour())
			return;
		d.putInt("Jour", jour());
		ItemStack s = cadeauDuJour();
		boolean grand = s.getItem() == ClanNoel.grandCadeau;
		ItemHandlerHelper.giveItemToPlayer(p, s);
		p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Clan de Noël" + TextFormatting.GRAY + " : " + TextFormatting.WHITE
				+ (grand ? "un GRAND cadeau t'attend aujourd'hui !" : "voici ton cadeau du jour. Reviens demain pour le suivant !")), false);
		p.world.playSound(null, p.getPosition(), SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 0.7F, 1.4F);
	}

	/** Clic droit sur le Pere Noel en decembre : un cadeau de plus par jour. Vrai s'il en a donne un. */
	static boolean cadeauDuPereNoel(PlayerEntity p) {
		if (!decembre())
			return false;
		CompoundNBT d = donnees(p);
		if (d.getInt("JourPere") == jour())
			return false;
		d.putInt("JourPere", jour());
		ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(ClanNoel.cadeau));
		return true;
	}

	@SubscribeEvent
	public static void surTick(TickEvent.PlayerTickEvent e) {
		// peu apres la connexion, puis une fois par minute (pour ceux qui jouent a minuit)
		if (e.phase == TickEvent.Phase.END && !e.player.world.isRemote && e.player.ticksExisted % 1200 == 100)
			quotidien(e.player);
	}

	@SubscribeEvent
	public static void surCommandes(RegisterCommandsEvent e) {
		e.getDispatcher().register(Commands.literal("noel").requires(s -> s.hasPermissionLevel(2)).then(Commands.literal("cadeau").executes(c -> {
			ItemHandlerHelper.giveItemToPlayer(c.getSource().asPlayer(), new ItemStack(ClanNoel.cadeau));
			return 1;
		})).then(Commands.literal("grand").executes(c -> {
			ItemStack s = new ItemStack(ClanNoel.grandCadeau);
			s.getOrCreateTag().putBoolean("Traineau", true);
			ItemHandlerHelper.giveItemToPlayer(c.getSource().asPlayer(), s);
			return 1;
		})).then(Commands.literal("fete").then(Commands.literal("oui").executes(c -> forcer(true))).then(Commands.literal("non").executes(c -> forcer(false)))
				.then(Commands.literal("auto").executes(c -> forcer(null)))));
	}

	private static int forcer(@Nullable Boolean b) {
		force = b;
		return 1;
	}
}
