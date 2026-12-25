package net.mcreator.lemopemod.tortue;

import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.IItemProvider;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.Slot;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.TigedorfruitItem;
import net.mcreator.lemopemod.item.SoupeortieItem;
import net.mcreator.lemopemod.item.SaladeseedItem;
import net.mcreator.lemopemod.item.RacinedetigedorItem;
import net.mcreator.lemopemod.item.PiecetortueItem;
import net.mcreator.lemopemod.item.PiecedelareinetortueItem;
import net.mcreator.lemopemod.item.MenthegraineItem;
import net.mcreator.lemopemod.item.MandragoreseedItem;
import net.mcreator.lemopemod.item.LivrenecromancienfermiersquelettiqueItem;
import net.mcreator.lemopemod.item.GingembreItem;
import net.mcreator.lemopemod.item.AmulettemananecromancienItem;
import net.mcreator.lemopemod.block.Statuewarriortortue2Block;
import net.mcreator.lemopemod.block.Statuewarriortortue1Block;
import net.mcreator.lemopemod.block.IrisvioletteBlock;
import net.mcreator.lemopemod.block.IrisrougeBlock;
import net.mcreator.lemopemod.block.IrisroseBlock;
import net.mcreator.lemopemod.block.IrisorangeBlock;
import net.mcreator.lemopemod.block.IrisjauneBlock;
import net.mcreator.lemopemod.block.IrisbleuBlock;
import net.mcreator.lemopemod.block.IrisblancheBlock;
import net.mcreator.lemopemod.block.HibiscusrougeBlock;
import net.mcreator.lemopemod.block.HibiscusbleuBlock;
import net.mcreator.lemopemod.block.FleuredelotusBlock;
import net.mcreator.lemopemod.block.DentecielrougeBlock;
import net.mcreator.lemopemod.block.AvalvivantvioletBlock;
import net.mcreator.lemopemod.block.AvalvivantrougeBlock;
import net.mcreator.lemopemod.block.AvalvivantnoirBlock;
import net.mcreator.lemopemod.block.AvalvivantjauneBlock;
import net.mcreator.lemopemod.block.AvalvivantbleuBlock;
import net.mcreator.lemopemod.block.AvalvivantblancheBlock;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;

import java.util.function.Supplier;
import java.util.Random;
import java.util.Map;

/**
 * Reputation aupres de la Tribu des Tortues.
 * Points : commerce avec une tortue (+5) et offrandes a la tablette diplomatique.
 * 6 rangs ; la recompense de chaque rang est donnee UNE seule fois, automatiquement.
 */
public final class ReputationTortue {
	public static final int[] SEUILS = {1000, 2500, 5000, 10000, 15000, 20000};
	public static final String[] RANGS = {"Ami des tortues", "Allié", "Gardien", "Champion", "Héros de la tribu", "Élu de la Reine"};
	public static final String RANG_DEBUT = "Membre de la tribu";
	public static final int POINTS_COMMERCE = 5;
	private static final String TAG_RANG_RECOMPENSE = "lemope_rang_tortue_recompense";
	private static final Random RANDOM = new Random();

	private ReputationTortue() {
	}

	/** Valeur d'une offrande a la tablette (0 = refusee). */
	public static double valeurOffrande(ItemStack stack) {
		if (stack.isEmpty())
			return 0;
		net.minecraft.item.Item i = stack.getItem();
		if (i == FleuredelotusBlock.block.asItem())
			return 500;
		if (i == PiecetortueItem.block)
			return 15;
		if (i == HibiscusrougeBlock.block.asItem() || i == HibiscusbleuBlock.block.asItem())
			return 8;
		if (i == DentecielrougeBlock.block.asItem())
			return 7.5;
		if (i == AvalvivantrougeBlock.block.asItem() || i == AvalvivantvioletBlock.block.asItem() || i == AvalvivantnoirBlock.block.asItem()
				|| i == AvalvivantjauneBlock.block.asItem() || i == AvalvivantblancheBlock.block.asItem() || i == AvalvivantbleuBlock.block.asItem())
			return 7;
		if (i == IrisvioletteBlock.block.asItem() || i == IrisblancheBlock.block.asItem() || i == IrisorangeBlock.block.asItem())
			return 3;
		if (i == net.mcreator.lemopemod.item.SaladeItem.block)
			return 2;
		if (i == IrisroseBlock.block.asItem() || i == IrisbleuBlock.block.asItem() || i == IrisjauneBlock.block.asItem()
				|| i == IrisrougeBlock.block.asItem())
			return 1;
		return 0;
	}

	/** Index du rang atteint (-1 = aucun rang). */
	public static int rang(double points) {
		int r = -1;
		for (int k = 0; k < SEUILS.length; k++)
			if (points >= SEUILS[k])
				r = k;
		return r;
	}

	public static String nomRang(double points) {
		int r = rang(points);
		return r < 0 ? RANG_DEBUT : RANGS[r];
	}

	/** Progression vers le rang suivant, de 0 a 1 (1 = rang maximum). */
	public static double progression(double points) {
		int r = rang(points);
		if (r >= SEUILS.length - 1)
			return 1;
		double bas = r < 0 ? 0 : SEUILS[r];
		double haut = SEUILS[r + 1];
		return Math.max(0, Math.min(1, (points - bas) / (haut - bas)));
	}

	/** Ajoute des points (seulement si le joueur fait partie de la tribu) et donne les recompenses des nouveaux rangs. */
	public static double ajouterPoints(Entity entity, double points) {
		if (!(entity instanceof ServerPlayerEntity) || points <= 0)
			return 0;
		Lemopemodv2ModVariables.PlayerVariables vars = Lemopemodv2ModVariables.pv(entity);
		if (!vars.afiliation_tortue)
			return 0;
		// la tribu se mefie de ceux qui l'ont attaquee : moins de reputation gagnee
		points = points * ComportementTortue.partReputation((PlayerEntity) entity);
		vars.nv_tortue += points;
		entity.getPersistentData().putDouble("nv_tortue", vars.nv_tortue);
		vars.syncPlayerVariables(entity);
		verifierRangs((ServerPlayerEntity) entity, vars.nv_tortue);
		return points;
	}

	private static CompoundNBT donneesPersistantes(PlayerEntity p) {
		CompoundNBT root = p.getPersistentData();
		if (!root.contains(PlayerEntity.PERSISTED_NBT_TAG))
			root.put(PlayerEntity.PERSISTED_NBT_TAG, new CompoundNBT());
		return root.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
	}

	/** Rattrape les recompenses de rang manquees (points gagnes par un autre chemin, anciens mondes...). */
	public static void rattraper(Entity entity) {
		if (entity instanceof ServerPlayerEntity) {
			Lemopemodv2ModVariables.PlayerVariables vars = Lemopemodv2ModVariables.pv(entity);
			if (vars.afiliation_tortue)
				verifierRangs((ServerPlayerEntity) entity, vars.nv_tortue);
		}
	}

	private static void verifierRangs(ServerPlayerEntity p, double points) {
		CompoundNBT data = donneesPersistantes(p);
		int dejaRecompense = data.contains(TAG_RANG_RECOMPENSE) ? data.getInt(TAG_RANG_RECOMPENSE) : -1;
		int atteint = rang(points);
		for (int r = dejaRecompense + 1; r <= atteint; r++) {
			donnerRecompense(p, r);
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Nouveau rang chez les tortues : " + TextFormatting.YELLOW
					+ RANGS[r] + TextFormatting.GOLD + " ! Une récompense t'a été donnée."), false);
		}
		if (atteint > dejaRecompense) {
			data.putInt(TAG_RANG_RECOMPENSE, atteint);
			p.world.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1f, 1f);
			if (p.world instanceof ServerWorld) {
				((ServerWorld) p.world).spawnParticle(ParticleTypes.TOTEM_OF_UNDYING, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 60, 0.6, 0.8, 0.6, 0.3);
				((ServerWorld) p.world).spawnParticle(ParticleTypes.HAPPY_VILLAGER, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 30, 0.8, 0.8, 0.8, 0);
			}
		}
	}

	private static int entre(int min, int max) {
		return min + RANDOM.nextInt(max - min + 1);
	}

	private static void donner(PlayerEntity p, IItemProvider item, int nombre) {
		for (int k = 0; k < nombre; k++)
			ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(item));
	}

	/** Recompenses reprises de l'ancien systeme (une par palier). */
	private static void donnerRecompense(PlayerEntity p, int r) {
		switch (r) {
			case 0 : {
				IItemProvider[] choix = {SaladeseedItem.block, GingembreItem.block, MandragoreseedItem.block, MenthegraineItem.block, SoupeortieItem.block};
				donner(p, choix[RANDOM.nextInt(choix.length)], entre(4, 7));
				break;
			}
			case 1 : {
				IItemProvider[] choix = {AvalvivantrougeBlock.block, AvalvivantvioletBlock.block, AvalvivantnoirBlock.block, AvalvivantjauneBlock.block,
						AvalvivantbleuBlock.block};
				donner(p, choix[RANDOM.nextInt(choix.length)], entre(4, 7));
				break;
			}
			case 2 :
				donner(p, AvalvivantvioletBlock.block, 10);
				break;
			case 3 :
				donner(p, Statuewarriortortue1Block.block, 1);
				donner(p, Statuewarriortortue2Block.block, 1);
				donner(p, PiecedelareinetortueItem.block, 1);
				donner(p, LivrenecromancienfermiersquelettiqueItem.block, 1);
				break;
			case 4 :
				donner(p, PiecetortueItem.block, entre(15, 64));
				donner(p, PiecedelareinetortueItem.block, 1);
				donner(p, AmulettemananecromancienItem.block, 1);
				break;
			default :
				donner(p, RacinedetigedorItem.block, entre(4, 5));
				donner(p, TigedorfruitItem.block, entre(2, 5));
				donner(p, PiecedelareinetortueItem.block, 1);
				break;
		}
	}

	/** Bouton "offrir" de la tablette : offre toute la pile posee dans la case. */
	public static void offrir(Entity entity) {
		if (!(entity instanceof ServerPlayerEntity))
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) entity;
		Container c = p.openContainer;
		if (!(c instanceof Supplier))
			return;
		Object invobj = ((Supplier<?>) c).get();
		if (!(invobj instanceof Map))
			return;
		Object slotObj = ((Map<?, ?>) invobj).get(0);
		if (!(slotObj instanceof Slot))
			return;
		Slot slot = (Slot) slotObj;
		ItemStack stack = slot.getStack();
		double valeur = valeurOffrande(stack);
		if (valeur <= 0) {
			if (!stack.isEmpty())
				p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Les tortues n'acceptent pas cette offrande."), true);
			return;
		}
		int nombre = stack.getCount();
		slot.putStack(ItemStack.EMPTY);
		c.detectAndSendChanges();
		double gagne = ajouterPoints(p, valeur * nombre);
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "+" + format(gagne) + " points de réputation"
				+ (gagne < valeur * nombre ? TextFormatting.GRAY + " (la tribu se méfie encore de toi)" : "")), true);
	}

	/** Bouton "mon rang". */
	public static void afficherRang(Entity entity) {
		if (!(entity instanceof ServerPlayerEntity))
			return;
		rattraper(entity);
		double pts = Lemopemodv2ModVariables.pv(entity).nv_tortue;
		int r = rang(pts);
		String suite = r >= SEUILS.length - 1 ? "Rang maximum atteint !"
				: "Prochain rang : " + RANGS[r + 1] + " à " + SEUILS[r + 1] + " points (encore " + format(SEUILS[r + 1] - pts) + ")";
		((PlayerEntity) entity).sendStatusMessage(new StringTextComponent(
				TextFormatting.GOLD + "Rang : " + TextFormatting.YELLOW + nomRang(pts) + TextFormatting.GOLD + " (" + format(pts) + " points). " + suite),
				false);
	}

	/** En quittant la tribu : tout est remis a zero (comme avant). */
	public static void reinitialiser(Entity entity) {
		if (entity instanceof PlayerEntity)
			donneesPersistantes((PlayerEntity) entity).remove(TAG_RANG_RECOMPENSE);
	}

	/** Texte affiche dans la tablette. */
	public static String texteRang(double points) {
		return nomRang(points) + " - " + format(points) + " pts";
	}

	public static String format(double v) {
		return v == Math.floor(v) ? String.valueOf((long) v) : String.valueOf(Math.round(v * 10) / 10.0);
	}
}
