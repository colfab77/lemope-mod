package net.mcreator.lemopemod.quete;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.RegisterCommandsEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.StringNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.command.Commands;
import net.minecraft.command.CommandSource;

import net.mcreator.lemopemod.tortue.ReputationTortue;
import net.mcreator.lemopemod.plante.ClanPiquants;
import net.mcreator.lemopemod.plante.CactusEntity;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;

import com.mojang.brigadier.arguments.StringArgumentType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Le moteur des quetes, cote serveur.
 * - Accroupi + clic droit sur un PNJ : il parle (offre une quete, attend, ou recoit la quete terminee).
 * - Les mobs tues font avancer les objectifs "tuer".
 * - Les objets "apporter" sont comptes dans l'inventaire et pris au moment de rendre la quete.
 * La progression est gardee dans les donnees du joueur (elle survit a la mort).
 */
@Mod.EventBusSubscriber
public final class QuetesServeur {
	public static final int OFFRE = 0, ATTENTE = 1, RENDU = 2, INFO = 3;
	private static final String CLE = "lemope_quetes";

	private QuetesServeur() {
	}

	// ---------------------------------------------------------------- donnees du joueur

	private static CompoundNBT racine(PlayerEntity p) {
		CompoundNBT root = p.getPersistentData();
		if (!root.contains(PlayerEntity.PERSISTED_NBT_TAG))
			root.put(PlayerEntity.PERSISTED_NBT_TAG, new CompoundNBT());
		CompoundNBT pers = root.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		if (!pers.contains(CLE))
			pers.put(CLE, new CompoundNBT());
		CompoundNBT q = pers.getCompound(CLE);
		if (!q.contains("actives"))
			q.put("actives", new CompoundNBT());
		if (!q.contains("finies"))
			q.put("finies", new CompoundNBT());
		if (!q.contains("temps"))
			q.put("temps", new CompoundNBT());
		if (!q.contains("donneurs"))
			q.put("donneurs", new CompoundNBT());
		if (!q.contains("positions"))
			q.put("positions", new CompoundNBT());
		if (!q.contains("dims"))
			q.put("dims", new CompoundNBT());
		return q;
	}

	private static CompoundNBT actives(PlayerEntity p) {
		return racine(p).getCompound("actives");
	}

	private static CompoundNBT finies(PlayerEntity p) {
		return racine(p).getCompound("finies");
	}

	public static boolean active(PlayerEntity p, String id) {
		return actives(p).contains(id);
	}

	public static boolean finie(PlayerEntity p, String id) {
		return finies(p).contains(id);
	}

	private static List<Quete> quetesActives(PlayerEntity p) {
		List<Quete> l = new ArrayList<>();
		for (String id : actives(p).keySet()) {
			Quete q = QueteRegistre.get(id);
			if (q != null)
				l.add(q);
		}
		return l;
	}

	private static int[] progres(PlayerEntity p, Quete q) {
		int[] a = actives(p).getIntArray(q.id);
		if (a.length != q.objectifs.size())
			a = Arrays.copyOf(a, q.objectifs.size());
		return a;
	}

	private static void setProgres(PlayerEntity p, Quete q, int[] a) {
		actives(p).putIntArray(q.id, a);
	}

	/** Le PNJ precis (pas seulement son espece) qui a donne la quete. */
	private static java.util.UUID donneur(PlayerEntity p, Quete q) {
		CompoundNBT d = racine(p).getCompound("donneurs");
		return d.hasUniqueId(q.id) ? d.getUniqueId(q.id) : null;
	}

	/** Peut-on rendre la quete a ce PNJ-la ? Si la quete se rend au donneur, il faut le meme individu. */
	private static boolean bonReceveur(PlayerEntity p, Quete q, Entity pnj) {
		if (!q.rendu().contains(idDe(pnj)))
			return false;
		if (!q.pnjRendu.isEmpty())
			return true;
		java.util.UUID u = donneur(p, q);
		return u == null || u.equals(pnj.getUniqueID()) || disparu(p, q, u, pnj);
	}

	/** Chez les tortues, si le donneur n'est plus la ou on l'a laisse (disparu), une autre du meme village le remplace. */
	private static boolean disparu(PlayerEntity p, Quete q, java.util.UUID u, Entity pnj) {
		if (!"tortues".equals(q.faction) || !(p.world instanceof ServerWorld) || ((ServerWorld) p.world).getEntityByUuid(u) != null)
			return false;
		int[] pos = racine(p).getCompound("positions").getIntArray(q.id);
		return pos.length == 3 && p.world.getDimensionKey().getLocation().toString().equals(racine(p).getCompound("dims").getString(q.id))
				&& pnj.getDistanceSq(pos[0], pos[1], pos[2]) < 48 * 48;
	}

	public static String idDe(Entity e) {
		if (e instanceof net.mcreator.lemopemod.guilde.VeloriaEntity)
			return HOTESSE; // dans la cite, Veloria tient la guilde a sa place
		ResourceLocation r = e.getType().getRegistryName();
		return r == null ? "" : r.toString();
	}

	private static int compter(PlayerEntity p, List<String> ids) {
		int n = 0;
		for (ItemStack s : p.inventory.mainInventory) {
			ResourceLocation r = s.isEmpty() ? null : s.getItem().getRegistryName();
			if (r != null && ids.contains(r.toString()))
				n += s.getCount();
		}
		return n;
	}

	private static int avance(PlayerEntity p, Quete q, int i, int[] pr) {
		Quete.Objectif o = q.objectifs.get(i);
		int v = Quete.APPORTER.equals(o.type) ? compter(p, o.cibles) : pr[i];
		return Math.min(v, o.nombre);
	}

	public static boolean prete(PlayerEntity p, Quete q) {
		int[] pr = progres(p, q);
		for (int i = 0; i < q.objectifs.size(); i++)
			if (avance(p, q, i, pr) < q.objectifs.get(i).nombre)
				return false;
		return true;
	}

	public static boolean disponible(PlayerEntity p, Quete q) {
		if (active(p, q.id) || (finie(p, q.id) && !q.repetable))
			return false;
		// une quete repetable ne revient qu'apres un jour de jeu (20 minutes)
		if (finie(p, q.id) && q.repetable && p.world.getGameTime() - racine(p).getCompound("temps").getLong(q.id) < q.delai)
			return false;
		for (String r : q.requis)
			if (!finie(p, r))
				return false;
		if (!q.rang.isEmpty() && !net.mcreator.lemopemod.guilde.Guilde.peutPrendre(p, q.rang))
			return false;
		Lemopemodv2ModVariables.PlayerVariables vars = Lemopemodv2ModVariables.pv(p);
		if (q.amitiePiquantsMin > -100 && ClanPiquants.amitie(p) < q.amitiePiquantsMin)
			return false;
		if (q.tribuRequise && !vars.afiliation_tortue)
			return false;
		return vars.nv_tortue >= q.reputationMin;
	}

	// ---------------------------------------------------------------- evenements

	@SubscribeEvent
	public static void onInteract(PlayerInteractEvent.EntityInteract e) {
		PlayerEntity p = e.getPlayer();
		if (!p.isSneaking())
			return;
		String id = idDe(e.getTarget());
		boolean pnj = e.getWorld().isRemote() ? QuetesReseau.pnjsClient.contains(id) : QueteRegistre.pnjs().contains(id);
		if (!pnj)
			return;
		// accroupi : on parle au PNJ au lieu d'ouvrir son commerce
		e.setCanceled(true);
		e.setCancellationResult(ActionResultType.SUCCESS);
		if (e.getWorld().isRemote() || e.getHand() != Hand.MAIN_HAND || !(p instanceof ServerPlayerEntity))
			return;
		parler((ServerPlayerEntity) p, e.getTarget(), id);
	}

	@SubscribeEvent
	public static void onDeath(LivingDeathEvent e) {
		if (e.isCanceled())
			return;
		ServerPlayerEntity p = tueur(e.getSource().getTrueSource());
		if (p == null)
			p = tueur(e.getSource().getImmediateSource());
		if (p == null)
			return;
		String id = idDe(e.getEntity());
		boolean change = false;
		for (Quete q : quetesActives(p)) {
			int[] pr = progres(p, q);
			boolean avant = prete(p, q);
			for (int i = 0; i < q.objectifs.size(); i++) {
				Quete.Objectif o = q.objectifs.get(i);
				if (Quete.TUER.equals(o.type) && o.cibles.contains(id) && pr[i] < o.nombre) {
					pr[i]++;
					change = true;
					p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + q.titre + TextFormatting.GRAY + " : " + TextFormatting.WHITE + o.texte
							+ TextFormatting.YELLOW + " (" + pr[i] + "/" + o.nombre + ")"), true);
				}
			}
			setProgres(p, q, pr);
			if (!avant && prete(p, q))
				annoncerPrete(p, q);
		}
		if (change)
			synchroniser(p);
	}

	/** Toutes les 5 secondes : les marques suivent l'inventaire, la reputation et l'heure. */
	@SubscribeEvent
	public static void onTick(net.minecraftforge.event.TickEvent.PlayerTickEvent e) {
		if (e.phase == net.minecraftforge.event.TickEvent.Phase.END && e.player instanceof ServerPlayerEntity && e.player.ticksExisted % 100 == 0)
			synchroniser((ServerPlayerEntity) e.player);
	}

	/** Le PNJ qui attendait le joueur est mort : la quete est perdue (sauf chez les tortues). */
	@SubscribeEvent
	public static void onMortPnj(LivingDeathEvent e) {
		if (e.isCanceled() || e.getEntity().world.isRemote() || e.getEntity().getServer() == null)
			return;
		String id = idDe(e.getEntity());
		if (!QueteRegistre.pnjs().contains(id))
			return;
		java.util.UUID mort = e.getEntity().getUniqueID();
		for (ServerPlayerEntity p : e.getEntity().getServer().getPlayerList().getPlayers()) {
			boolean change = false;
			for (Quete q : quetesActives(p))
				if (!mort.equals(donneur(p, q)))
					continue;
				else if ("tortues".equals(q.faction)) {
					// la tribu se souvient : la quete continue, une autre tortue du meme metier la recevra
					racine(p).getCompound("donneurs").remove(q.id);
					racine(p).getCompound("positions").remove(q.id);
					change = true;
					if (q.pnjRendu.isEmpty())
						p.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "✝ " + e.getEntity().getDisplayName().getString().trim()
								+ " est mort. Une autre tortue pareille pourra recevoir ta quête : " + q.titre), false);
				} else if (q.pnjRendu.isEmpty()) {
					actives(p).remove(q.id);
					change = true;
					p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "✝ " + e.getEntity().getDisplayName().getString()
							+ " est mort. Quête perdue : " + q.titre), false);
				}
			if (change)
				synchroniser(p);
		}
	}

	/** Ou aller : le PNJ donneur (suivi meme s'il bouge), le receveur ou le PNJ a qui parler le plus proche. */
	private static void cible(ServerPlayerEntity p, Quete q, CompoundNBT d) {
		List<String> types = new ArrayList<>();
		if (prete(p, q)) {
			java.util.UUID u = donneur(p, q);
			if (q.pnjRendu.isEmpty() && u != null) {
				for (ServerWorld w : p.getServer().getWorlds()) {
					Entity e = w.getEntityByUuid(u);
					if (e != null) {
						racine(p).getCompound("positions").putIntArray(q.id, new int[]{(int) e.getPosX(), (int) e.getPosY(), (int) e.getPosZ()});
						racine(p).getCompound("dims").putString(q.id, w.getDimensionKey().getLocation().toString());
						break;
					}
				}
				int[] pos = racine(p).getCompound("positions").getIntArray(q.id);
				if (pos.length == 3) {
					d.putIntArray("cible", pos);
					d.putString("cibleDim", racine(p).getCompound("dims").getString(q.id));
				}
				return;
			}
			types.addAll(q.rendu());
		} else {
			int[] pr = progres(p, q);
			for (int i = 0; i < q.objectifs.size(); i++)
				if (Quete.PARLER.equals(q.objectifs.get(i).type) && pr[i] < q.objectifs.get(i).nombre)
					types.addAll(q.objectifs.get(i).cibles);
		}
		if (types.isEmpty())
			return;
		Entity proche = null;
		double best = Double.MAX_VALUE;
		for (net.minecraft.entity.LivingEntity e : p.world.getEntitiesWithinAABB(net.minecraft.entity.LivingEntity.class, p.getBoundingBox().grow(160, 64, 160),
				x -> types.contains(idDe(x)))) {
			double dd = e.getDistanceSq(p);
			if (dd < best) {
				best = dd;
				proche = e;
			}
		}
		if (proche != null) {
			d.putIntArray("cible", new int[]{(int) proche.getPosX(), (int) proche.getPosY(), (int) proche.getPosZ()});
			d.putString("cibleDim", p.world.getDimensionKey().getLocation().toString());
		}
	}

	/** Le joueur a qui revient le kill : lui-meme, ou le maitre de son compagnon, monture ou invocation. */
	private static ServerPlayerEntity tueur(Entity source) {
		if (source instanceof ServerPlayerEntity)
			return (ServerPlayerEntity) source;
		if (source == null || source.getServer() == null)
			return null;
		if (source instanceof net.minecraft.entity.passive.TameableEntity) {
			net.minecraft.entity.LivingEntity maitre = ((net.minecraft.entity.passive.TameableEntity) source).getOwner();
			if (maitre instanceof ServerPlayerEntity)
				return (ServerPlayerEntity) maitre;
		}
		CompoundNBT d = source.getPersistentData();
		if (d.hasUniqueId(net.mcreator.lemopemod.invocation.Invocations.MAITRE))
			return source.getServer().getPlayerList().getPlayerByUUID(d.getUniqueId(net.mcreator.lemopemod.invocation.Invocations.MAITRE));
		// une monture : le joueur qui la chevauche
		for (Entity passager : source.getPassengers())
			if (passager instanceof ServerPlayerEntity)
				return (ServerPlayerEntity) passager;
		return null;
	}

	@SubscribeEvent
	public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
		if (e.getPlayer() instanceof ServerPlayerEntity)
			synchroniser((ServerPlayerEntity) e.getPlayer());
	}

	@SubscribeEvent
	public static void onCommandes(RegisterCommandsEvent e) {
		e.getDispatcher().register(Commands.literal("quetes").requires(s -> s.hasPermissionLevel(2))
				.then(Commands.literal("recharger").executes(ctx -> {
					int n = QueteRegistre.recharger();
					for (ServerPlayerEntity p : ctx.getSource().getServer().getPlayerList().getPlayers())
						synchroniser(p);
					ctx.getSource().sendFeedback(new StringTextComponent(TextFormatting.GOLD + "" + n + " quêtes chargées."), true);
					return n;
				})).then(Commands.literal("reset").executes(ctx -> {
					ServerPlayerEntity p = ctx.getSource().asPlayer();
					racine(p).put("actives", new CompoundNBT());
					racine(p).put("finies", new CompoundNBT());
					synchroniser(p);
					ctx.getSource().sendFeedback(new StringTextComponent(TextFormatting.GOLD + "Toutes tes quêtes ont été remises à zéro."), false);
					return 1;
				})).then(Commands.literal("commencer").then(Commands.argument("id", StringArgumentType.word()).executes(ctx -> {
					ServerPlayerEntity p = ctx.getSource().asPlayer();
					Quete q = QueteRegistre.get(StringArgumentType.getString(ctx, "id"));
					if (q == null) {
						ctx.getSource().sendErrorMessage(new StringTextComponent("Quête inconnue."));
						return 0;
					}
					commencer(p, q);
					return 1;
				}))).then(Commands.literal("liste").executes(ctx -> {
					CommandSource s = ctx.getSource();
					for (Quete q : QueteRegistre.liste())
						s.sendFeedback(new StringTextComponent(TextFormatting.YELLOW + q.id + TextFormatting.GRAY + " - " + q.titre), false);
					return 1;
				})));
	}

	// ---------------------------------------------------------------- dialogue

	/** Parler a un PNJ sans etre accroupi (maitresse de guilde). */
	public static void parler(ServerPlayerEntity p, Entity pnj) {
		parler(p, pnj, idDe(pnj));
	}

	private static void parler(ServerPlayerEntity p, Entity pnj, String id) {
		if (pnj instanceof CactusEntity && ClanPiquants.ennemi(p)) {
			ouvrir(p, pnj, null, INFO, Collections.singletonList("Tu as frappé les nôtres. Apporte de l'eau à nos racines, et nous parlerons."));
			return;
		}
		List<String> replique = net.mcreator.lemopemod.tortue.SaufConduit.parler(p, pnj, id);
		if (replique != null) {
			ouvrir(p, pnj, null, INFO, replique);
			return;
		}
		// 1. objectifs "aller parler a ..."
		Quete parlee = null;
		List<String> lignes = new ArrayList<>();
		for (Quete q : quetesActives(p)) {
			int[] pr = progres(p, q);
			boolean avant = prete(p, q);
			for (int i = 0; i < q.objectifs.size(); i++) {
				Quete.Objectif o = q.objectifs.get(i);
				if (Quete.PARLER.equals(o.type) && o.cibles.contains(id) && pr[i] < o.nombre) {
					pr[i] = o.nombre;
					parlee = q;
					lignes.addAll(o.dialogue);
					p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + q.titre + TextFormatting.GRAY + " : " + TextFormatting.GREEN + o.texte + " ✔"), true);
				}
			}
			setProgres(p, q, pr);
			if (parlee == q && !avant && prete(p, q) && !q.rendu().contains(id))
				annoncerPrete(p, q);
		}
		if (parlee != null)
			synchroniser(p);
		// 2. une quete terminee a rendre a ce PNJ
		for (Quete q : quetesActives(p))
			if (bonReceveur(p, q, pnj) && prete(p, q)) {
				List<String> l = new ArrayList<>(lignes);
				l.addAll(q.dialogueFin.isEmpty() ? Collections.singletonList("Tu as accompli ce que je t'avais demandé. Merci, voyageur.") : q.dialogueFin);
				ouvrir(p, pnj, q, RENDU, l);
				return;
			}
		if (parlee != null) {
			ouvrir(p, pnj, parlee, INFO, lignes.isEmpty() ? Collections.singletonList("...") : lignes);
			return;
		}
		// 4. une quete en cours donnee par CE PNJ (ou a lui rendre)
		for (Quete q : quetesActives(p))
			if (bonReceveur(p, q, pnj) || pnj.getUniqueID().equals(donneur(p, q))) {
				ouvrir(p, pnj, q, ATTENTE,
						q.dialogueAttente.isEmpty() ? Collections.singletonList("Reviens me voir quand ce sera fait.") : q.dialogueAttente);
				return;
			}
		// 3. une nouvelle quete : chaque PNJ de la meme espece propose une quete differente
		Quete offre = offrePour(p, pnj, id, null);
		if (offre != null) {
			ouvrir(p, pnj, offre, OFFRE, offre.dialogueDebut.isEmpty() ? Collections.singletonList(offre.resume.isEmpty() ? "J'ai besoin de ton aide." : offre.resume) : offre.dialogueDebut);
			return;
		}
		// 5. rien pour l'instant
		ouvrir(p, pnj, null, INFO, Collections.singletonList("Je n'ai rien à te demander pour le moment, voyageur. Reviens plus tard."));
	}

	/** La maitresse de la Grande Guilde : elle propose aussi, une par une, les affiches du tableau. */
	private static final String HOTESSE = "lemopemodv2:maitresse_guilde";

	private static boolean propose(Quete q, String id) {
		return q.pnj.contains(id) || q.tableau && HOTESSE.equals(id);
	}

	/** « Autre quete » : la suivante apres celle-ci, dans l'ordre des rangs. */
	private static void autre(ServerPlayerEntity p, Entity pnj, String apres) {
		String id = idDe(pnj);
		List<Quete> l = new ArrayList<>();
		for (Quete q : QueteRegistre.liste())
			if (propose(q, id) && disponible(p, q))
				l.add(q);
		if (l.isEmpty()) {
			ouvrir(p, pnj, null, INFO, Collections.singletonList("Je n'ai pas d'autre quête pour toi aujourd'hui. Reviens demain, ou change de rang."));
			return;
		}
		l.sort((a, b) -> net.mcreator.lemopemod.guilde.Guilde.indexRang(a.rang) - net.mcreator.lemopemod.guilde.Guilde.indexRang(b.rang));
		int i = 0;
		for (int k = 0; k < l.size(); k++)
			if (l.get(k).id.equals(apres))
				i = (k + 1) % l.size();
		Quete q = l.get(i);
		ouvrir(p, pnj, q, OFFRE, q.dialogueDebut.isEmpty() ? Collections.singletonList(q.resume.isEmpty() ? "J'ai besoin de ton aide." : q.resume) : q.dialogueDebut);
	}

	private static Quete offrePour(PlayerEntity p, Entity pnj, String id, Quete sauf) {
		List<Quete> l = new ArrayList<>();
		for (Quete q : QueteRegistre.liste())
			if (q != sauf && propose(q, id) && disponible(p, q))
				l.add(q);
		if (l.isEmpty())
			return null;
		// les quetes d'histoire (avec des prerequis) passent avant les petites quetes
		for (Quete q : l)
			if (!q.requis.isEmpty() && !q.repetable)
				return q;
		return l.get(Math.floorMod(pnj.getUniqueID().hashCode(), l.size()));
	}

	private static void ouvrir(ServerPlayerEntity p, Entity pnj, Quete q, int mode, List<String> lignes) {
		CompoundNBT d = q == null ? new CompoundNBT() : decrire(p, q);
		d.putInt("entite", pnj.getEntityId());
		d.putInt("mode", mode);
		d.putBoolean("guilde", HOTESSE.equals(idDe(pnj)));
		if (pnj instanceof net.mcreator.lemopemod.guilde.VeloriaEntity)
			d.putString("nom", "Véloria");
		// un personnage croise en chemin (ni donneur ni receveur) parle en son propre nom
		if (q != null && !propose(q, idDe(pnj)) && !q.rendu().contains(idDe(pnj)))
			d.putString("nom", pnj.getDisplayName().getString().trim());
		if (q == null) {
			d.putString("faction", pnj.getType().getRegistryName() != null && pnj.getType().getRegistryName().getPath().contains("squelet") ? "necromancie"
					: pnj instanceof CactusEntity ? "piquants" : "tortues");
			d.putString("pnjId", idDe(pnj));
		}
		d.put("lignes", liste(lignes));
		QuetesReseau.envoyer(p, QuetesReseau.DIALOGUE, d);
	}

	private static ListNBT liste(List<String> l) {
		ListNBT n = new ListNBT();
		for (String s : l)
			n.add(StringNBT.valueOf(s));
		return n;
	}

	/** Tout ce que le joueur doit voir d'une quete (titre, objectifs, recompenses). */
	private static CompoundNBT decrire(PlayerEntity p, Quete q) {
		CompoundNBT d = new CompoundNBT();
		d.putString("id", q.id);
		d.putString("titre", q.titre);
		d.putString("faction", q.faction);
		d.putString("resume", q.resume);
		d.putString("nom", q.nomPnj);
		d.putString("rang", q.rang);
		d.putInt("pg", q.pointsGuilde);
		d.putString("pnjId", q.rendu().isEmpty() ? "" : q.rendu().get(0));
		boolean act = active(p, q.id);
		int[] pr = act ? progres(p, q) : new int[q.objectifs.size()];
		ListNBT objs = new ListNBT();
		for (int i = 0; i < q.objectifs.size(); i++) {
			Quete.Objectif o = q.objectifs.get(i);
			CompoundNBT c = new CompoundNBT();
			c.putString("t", o.texte);
			c.putString("type", o.type);
			c.putInt("c", act || Quete.APPORTER.equals(o.type) ? avance(p, q, i, pr) : 0);
			c.putInt("n", o.nombre);
			if (Quete.APPORTER.equals(o.type))
				c.putString("objet", o.cibles.get(0));
			objs.add(c);
		}
		d.put("objs", objs);
		ListNBT rec = new ListNBT();
		for (int i = 0; i < q.recompenseObjets.size(); i++) {
			CompoundNBT c = new CompoundNBT();
			c.putString("id", q.recompenseObjets.get(i));
			c.putInt("n", q.recompenseNombres.get(i));
			rec.add(c);
		}
		d.put("recomp", rec);
		d.putInt("xp", q.xp);
		d.putDouble("rep", q.reputation);
		d.putBoolean("pret", act && prete(p, q));
		if (act && p instanceof ServerPlayerEntity)
			cible((ServerPlayerEntity) p, q, d);
		return d;
	}

	/** Etat d'une affiche du tableau pour ce joueur. */
	public static final int AFFICHE_LIBRE = 0, AFFICHE_EN_COURS = 1, AFFICHE_RANG = 2, AFFICHE_DEMAIN = 3, AFFICHE_FAITE = 4, AFFICHE_INSCRIPTION = 5;

	/** Le tableau des quetes de la Grande Guilde : toutes les affiches, du rang F au rang SS+. */
	public static void envoyerTableau(ServerPlayerEntity p) {
		CompoundNBT d = new CompoundNBT();
		ListNBT l = new ListNBT();
		List<Quete> affiches = new ArrayList<>();
		for (Quete q : QueteRegistre.liste())
			if (q.tableau)
				affiches.add(q);
		affiches.sort((a, b) -> net.mcreator.lemopemod.guilde.Guilde.indexRang(a.rang) - net.mcreator.lemopemod.guilde.Guilde.indexRang(b.rang));
		for (Quete q : affiches) {
			CompoundNBT c = decrire(p, q);
			int etat;
			if (active(p, q.id))
				etat = AFFICHE_EN_COURS;
			else if (disponible(p, q))
				etat = AFFICHE_LIBRE;
			else if (finie(p, q.id) && !q.repetable)
				etat = AFFICHE_FAITE;
			else if (!q.rang.isEmpty() && !net.mcreator.lemopemod.guilde.Guilde.peutPrendre(p, q.rang))
				etat = AFFICHE_RANG;
			else if (finie(p, q.id) && q.repetable)
				etat = AFFICHE_DEMAIN;
			else
				etat = AFFICHE_INSCRIPTION;
			c.putInt("etat", etat);
			l.add(c);
		}
		d.put("affiches", l);
		d.putString("rangJoueur", net.mcreator.lemopemod.guilde.Guilde.rang(p));
		int niveau = net.mcreator.lemopemod.guilde.Guilde.niveau(p);
		int[] seuils = net.mcreator.lemopemod.guilde.Guilde.SEUILS;
		d.putInt("points", net.mcreator.lemopemod.guilde.Guilde.points(p));
		d.putInt("seuil", net.mcreator.lemopemod.guilde.Guilde.seuilSuivant(p));
		d.putInt("seuilActuel", niveau < seuils.length ? seuils[niveau] : 0);
		net.mcreator.lemopemod.guilde.GuildeReseau.envoyer(p, net.mcreator.lemopemod.guilde.GuildeReseau.TABLEAU, d);
	}

	public static void synchroniser(ServerPlayerEntity p) {
		CompoundNBT d = new CompoundNBT();
		d.put("pnjs", liste(new ArrayList<>(QueteRegistre.pnjs())));
		ListNBT act = new ListNBT();
		for (Quete q : quetesActives(p))
			act.add(decrire(p, q));
		d.put("actives", act);
		ListNBT fin = new ListNBT();
		for (String id : finies(p).keySet()) {
			Quete q = QueteRegistre.get(id);
			if (q == null)
				continue;
			CompoundNBT c = new CompoundNBT();
			c.putString("id", q.id);
			c.putString("titre", q.titre);
			c.putString("faction", q.faction);
			c.putString("resume", q.resume);
			c.putString("nom", q.nomPnj);
			c.putString("pnjId", q.rendu().isEmpty() ? "" : q.rendu().get(0));
			fin.add(c);
		}
		d.put("finies", fin);
		// marques au-dessus des PNJ : "!" = quete a prendre, "?" = quete a rendre ou PNJ a qui parler
		java.util.Set<String> offres = new java.util.HashSet<>(), rendus = new java.util.HashSet<>(), rendusPnj = new java.util.HashSet<>();
		for (Quete q : QueteRegistre.liste())
			if (disponible(p, q))
				offres.addAll(q.pnj);
		for (Quete q : quetesActives(p)) {
			if (prete(p, q)) {
				java.util.UUID u = donneur(p, q);
				if (q.pnjRendu.isEmpty() && u != null)
					rendusPnj.add(u.toString());
				else
					rendus.addAll(q.rendu());
			}
			int[] pr = progres(p, q);
			for (int i = 0; i < q.objectifs.size(); i++) {
				Quete.Objectif o = q.objectifs.get(i);
				if (Quete.PARLER.equals(o.type) && pr[i] < o.nombre)
					rendus.addAll(o.cibles);
			}
		}
		d.put("offres", liste(new ArrayList<>(offres)));
		d.put("rendus", liste(new ArrayList<>(rendus)));
		d.put("rendusPnj", liste(new ArrayList<>(rendusPnj)));
		QuetesReseau.envoyer(p, QuetesReseau.ETAT, d);
	}

	// ---------------------------------------------------------------- actions du joueur

	public static void action(ServerPlayerEntity p, String id, int action, int entite) {
		if (action == QuetesReseau.ACTUALISER) {
			synchroniser(p);
			return;
		}
		if (action == QuetesReseau.AUTRE || action == QuetesReseau.MISSIONS) {
			Entity h = p.world.getEntityByID(entite);
			if (h == null || !h.isAlive() || p.getDistanceSq(h) > 12 * 12 || !HOTESSE.equals(idDe(h)))
				return;
			net.mcreator.lemopemod.guilde.Territoires.Cite c = action == QuetesReseau.MISSIONS ? net.mcreator.lemopemod.guilde.Territoires.citeA(p.world, h.getPosition()) : null;
			if (action == QuetesReseau.AUTRE)
				autre(p, h, id);
			else if (c != null)
				net.mcreator.lemopemod.village.Aventures.ouvrir(p, c, 1);
			return;
		}
		Quete q = QueteRegistre.get(id);
		if (q == null)
			return;
		Entity pnj = entite >= 0 ? p.world.getEntityByID(entite) : null;
		boolean proche = pnj != null && pnj.isAlive() && p.getDistanceSq(pnj) < 12 * 12;
		switch (action) {
			case QuetesReseau.ACCEPTER :
				// affiche prise au tableau des quetes de la Grande Guilde
				if (entite < 0 && q.tableau && net.mcreator.lemopemod.guilde.TableauQuetesBlock.procheDe(p) && disponible(p, q)) {
					commencer(p, q);
					envoyerTableau(p);
					break;
				}
				if (proche && propose(q, idDe(pnj)) && disponible(p, q)) {
					racine(p).getCompound("donneurs").putUniqueId(q.id, pnj.getUniqueID());
					racine(p).getCompound("positions").putIntArray(q.id, new int[]{(int) pnj.getPosX(), (int) pnj.getPosY(), (int) pnj.getPosZ()});
					racine(p).getCompound("dims").putString(q.id, p.world.getDimensionKey().getLocation().toString());
					// il attendra le joueur : il ne disparait plus quand on s'eloigne
					if (pnj instanceof net.minecraft.entity.MobEntity)
						((net.minecraft.entity.MobEntity) pnj).enablePersistence();
					commencer(p, q);
					// une quete sans objectif (accueil) est rendue tout de suite
					if (q.objectifs.isEmpty() && bonReceveur(p, q, pnj))
						terminer(p, q);
				}
				break;
			case QuetesReseau.RENDRE :
				if (proche && bonReceveur(p, q, pnj) && active(p, q.id) && prete(p, q)) {
					terminer(p, q);
					// le PNJ enchaine directement sur la quete suivante, s'il en a une
					String pid = idDe(pnj);
					Quete s = offrePour(p, pnj, pid, q);
					if (s != null)
						ouvrir(p, pnj, s, OFFRE, s.dialogueDebut.isEmpty() ? Collections.singletonList("J'ai encore besoin de toi.") : s.dialogueDebut);
				}
				break;
			case QuetesReseau.ABANDONNER :
				if (active(p, q.id)) {
					actives(p).remove(q.id);
					p.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Quête abandonnée : " + q.titre), true);
					synchroniser(p);
				}
				break;
			default :
		}
	}

	private static void commencer(ServerPlayerEntity p, Quete q) {
		setProgres(p, q, new int[q.objectifs.size()]);
		net.mcreator.lemopemod.tortue.SaufConduit.commencer(p, q.id);
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Nouvelle quête : " + TextFormatting.YELLOW + q.titre), false);
		p.world.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), SoundEvents.BLOCK_NOTE_BLOCK_CHIME, SoundCategory.PLAYERS, 1f, 1.2f);
		synchroniser(p);
	}

	private static void annoncerPrete(ServerPlayerEntity p, Quete q) {
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "« " + q.titre + " » est prête : " + TextFormatting.YELLOW
				+ "retourne voir le PNJ (accroupi + clic droit)."), false);
		p.world.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1f, 0.8f);
	}

	private static void terminer(ServerPlayerEntity p, Quete q) {
		// on prend les objets demandes
		for (Quete.Objectif o : q.objectifs) {
			if (!Quete.APPORTER.equals(o.type))
				continue;
			int reste = o.nombre;
			for (ItemStack s : p.inventory.mainInventory) {
				if (reste <= 0)
					break;
				ResourceLocation r = s.isEmpty() ? null : s.getItem().getRegistryName();
				if (r != null && o.cibles.contains(r.toString())) {
					int pris = Math.min(reste, s.getCount());
					s.shrink(pris);
					reste -= pris;
				}
			}
		}
		actives(p).remove(q.id);
		finies(p).putInt(q.id, finies(p).getInt(q.id) + 1);
		racine(p).getCompound("temps").putLong(q.id, p.world.getGameTime());
		// recompenses
		for (int i = 0; i < q.recompenseObjets.size(); i++) {
			ResourceLocation r = ResourceLocation.tryCreate(q.recompenseObjets.get(i));
			Item it = r == null ? null : ForgeRegistries.ITEMS.getValue(r);
			if (it == null || it == Items.AIR)
				continue;
			int n = q.recompenseNombres.get(i);
			while (n > 0) {
				int pile = Math.min(n, new ItemStack(it).getMaxStackSize());
				ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(it, pile));
				n -= pile;
			}
		}
		if (q.xp > 0)
			p.giveExperiencePoints(q.xp);
		if (q.pointsGuilde > 0)
			net.mcreator.lemopemod.guilde.Guilde.ajouterPoints(p, q.pointsGuilde);
		if (q.amitiePiquants != 0)
			ClanPiquants.amitie(p, q.amitiePiquants);
		if (q.reputation > 0) {
			if (Lemopemodv2ModVariables.pv(p).afiliation_tortue)
				ReputationTortue.ajouterPoints(p, q.reputation);
			else
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "(Rejoins la tribu à la tablette diplomatique pour gagner de la réputation.)"), false);
		}
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "✦ Quête accomplie : " + TextFormatting.YELLOW + q.titre + TextFormatting.GOLD + " ✦"), false);
		p.world.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 0.8f, 1f);
		if (p.world instanceof ServerWorld) {
			boolean necro = "necromancie".equals(q.faction);
			((ServerWorld) p.world).spawnParticle(necro ? ParticleTypes.SOUL : ParticleTypes.HAPPY_VILLAGER, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 40, 0.7, 0.9,
					0.7, 0.02);
			((ServerWorld) p.world).spawnParticle(ParticleTypes.TOTEM_OF_UNDYING, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 30, 0.5, 0.8, 0.5, 0.25);
		}
		synchroniser(p);
	}
}
