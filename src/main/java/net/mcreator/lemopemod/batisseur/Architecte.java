package net.mcreator.lemopemod.batisseur;

import net.minecraftforge.common.util.Constants;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.template.TemplateManager;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.state.Property;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.material.Material;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;

import javax.annotation.Nullable;

import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Le baton d'architecte, reserve au mode creatif : selection de deux coins, remplissages, copier-coller et pinceaux, a distance.
 * Tous ses reglages sont dans l'objet. Les blocs a poser viennent d'une palette (clic molette sur un bloc).
 */
public class Architecte extends Item {
	public static final int SELECTION = 0, COLLER = 1, BOULE = 2, CUBE = 3, DISQUE = 4, PEINDRE = 5, LISSER = 6, ELEVER = 7, CREUSER = 8;
	public static final String[] OUTILS = {"Sélection", "Coller", "Boule", "Cube", "Disque", "Peindre", "Lisser", "Élever", "Creuser"};
	public static final String[] AIDES = {"Clic gauche et clic droit : les deux coins. Accroupi + molette : agrandir ou réduire du côté où tu regardes.",
			"Clic droit : pose la copie. Accroupi + molette : la tourner.", "Une boule de blocs de la palette.", "Un cube de blocs de la palette.",
			"Un rond plat : place, chemin, étang.", "Change seulement la surface des blocs pleins. Fenêtres et escaliers restent.",
			"Adoucit le relief du terrain.", "Fait pousser une colline.", "Creuse un vallon."};
	public static final int REMPLIR = 0, VIDER = 1, REMPLACER = 2, MURS = 3, COQUE = 4, TOUR = 5, DOME = 6, LIGNE = 7, EMPILER = 8, COPIER = 9, COUPER = 10;
	public static final String[] OPERATIONS = {"Remplir", "Vider", "Remplacer", "Murs", "Coque", "Tour ronde", "Dôme", "Ligne", "Empiler", "Copier", "Couper"};
	public static final String[] AIDES_OPERATIONS = {"Remplit toute la sélection avec la palette.", "Enlève tous les blocs de la sélection.",
			"Change le bloc cible par la palette. Escaliers, dalles et bûches gardent leur sens.", "Les quatre murs, sans sol ni plafond.",
			"Une boîte creuse : murs, sol et plafond.", "Un mur rond dans la sélection.", "Une coupole creuse dans la sélection.",
			"Une ligne droite d'un coin à l'autre.", "Répète la sélection du côté où tu regardes. Reclique pour continuer.",
			"Copie la sélection, coffres compris.", "Copie puis enlève la sélection."};
	public static final String[] FILTRES = {"Partout", "Dans l'air", "Les blocs", "La cible"};
	public static final int TAILLE_MAX = 16, PALETTE_MAX = 6;
	/** Au-dela, le jeu souffrirait trop. */
	private static final long REMPLIR_MAX = 500000, COPIE_MAX = 250000;
	private static final double LOIN = 200;

	static final Map<UUID, Plan> PLANS = new HashMap<>();

	public Architecte(Properties p) {
		super(p);
	}

	// ------------------------------------------------------------ reglages, lus aussi cote joueur

	private static int nombre(ItemStack s, String cle, int defaut) {
		return s.hasTag() && s.getTag().contains(cle) ? s.getTag().getInt(cle) : defaut;
	}

	public static int outil(ItemStack s) {
		return MathHelper.clamp(nombre(s, "outil", 0), 0, OUTILS.length - 1);
	}

	public static int taille(ItemStack s) {
		return MathHelper.clamp(nombre(s, "taille", 4), 1, TAILLE_MAX);
	}

	public static int filtre(ItemStack s) {
		return MathHelper.clamp(nombre(s, "filtre", 0), 0, FILTRES.length - 1);
	}

	/** Coller aussi l'air du plan (il vide alors la place du batiment). */
	public static boolean air(ItemStack s) {
		return nombre(s, "air", 0) != 0;
	}

	@Nullable
	public static BlockState cible(ItemStack s) {
		return s.hasTag() && s.getTag().contains("cible") ? NBTUtil.readBlockState(s.getTag().getCompound("cible")) : null;
	}

	public static List<BlockState> palette(ItemStack s) {
		List<BlockState> r = new ArrayList<>();
		if (s.hasTag())
			for (int i = 0; i < s.getTag().getList("palette", Constants.NBT.TAG_COMPOUND).size(); i++)
				r.add(NBTUtil.readBlockState(s.getTag().getList("palette", Constants.NBT.TAG_COMPOUND).getCompound(i)));
		return r;
	}

	/** Combien de parts pour chaque bloc de la palette. */
	public static int part(ItemStack s, int i) {
		return s.hasTag() ? Math.max(1, s.getTag().getList("palette", Constants.NBT.TAG_COMPOUND).getCompound(i).getInt("part")) : 1;
	}

	/** Un des deux coins (« a » ou « b »), ou null ; oublie si on a change de monde. */
	@Nullable
	public static BlockPos coin(ItemStack s, World w, String lequel) {
		if (!s.hasTag() || !s.getTag().contains(lequel) || !w.getDimensionKey().getLocation().toString().equals(s.getTag().getString("monde")))
			return null;
		return BlockPos.fromLong(s.getTag().getLong(lequel));
	}

	public static BlockPos min(BlockPos a, BlockPos b) {
		return new BlockPos(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()));
	}

	public static BlockPos max(BlockPos a, BlockPos b) {
		return new BlockPos(Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
	}

	// ------------------------------------------------------------ demandes du joueur

	static void recevoir(ServerPlayerEntity p, ItemStack s, int code, BlockPos pos, Direction face, int param, String nom) {
		if (!p.abilities.isCreativeMode) {
			Batisseur.dire(p, TextFormatting.RED, "Le bâton d'architecte ne marche qu'en mode créatif.");
			return;
		}
		boolean clic = code == Batisseur.GAUCHE || code == Batisseur.DROIT || code == Batisseur.PIOCHER;
		if (clic && (pos.getY() < 0 || pos.getY() > 255 || p.getDistanceSq(pos.getX(), pos.getY(), pos.getZ()) > LOIN * LOIN))
			return;
		CompoundNBT n = s.getOrCreateTag();
		switch (code) {
			case Batisseur.GAUCHE :
				if (outil(s) == SELECTION)
					placerCoin(p, s, "a", pos);
				break;
			case Batisseur.DROIT :
				if (outil(s) == SELECTION)
					placerCoin(p, s, "b", pos);
				else if (outil(s) == COLLER)
					coller(p, s, pos.offset(face));
				else
					pinceau(p, s, pos);
				break;
			case Batisseur.PIOCHER :
				BlockState b = p.world.getBlockState(pos);
				if (param == 2) {
					n.put("cible", NBTUtil.writeBlockState(b));
					Batisseur.dire(p, TextFormatting.AQUA, "Cible : " + b.getBlock().getTranslatedName().getString());
				} else
					ajouter(p, s, b, param == 0);
				break;
			case Batisseur.MOLETTE :
				molette(p, s, param > 0 ? 1 : -1);
				break;
			case Batisseur.ANNULER :
				Chantier.revenir(p, false);
				break;
			case Batisseur.REFAIRE :
				Chantier.revenir(p, true);
				break;
			case Batisseur.OUTIL :
				n.putInt("outil", MathHelper.clamp(param, 0, OUTILS.length - 1));
				break;
			case Batisseur.FILTRE :
				n.putInt("filtre", MathHelper.clamp(param, 0, FILTRES.length - 1));
				break;
			case Batisseur.PALETTE_PLUS :
				if (param >= 0 && param < p.inventory.getSizeInventory() && p.inventory.getStackInSlot(param).getItem() instanceof BlockItem)
					ajouter(p, s, ((BlockItem) p.inventory.getStackInSlot(param).getItem()).getBlock().getDefaultState(), false);
				break;
			case Batisseur.PALETTE_MOINS :
				ListNBT l = n.getList("palette", Constants.NBT.TAG_COMPOUND);
				if (param >= 0 && param < l.size()) {
					l.remove(param);
					n.put("palette", l);
				}
				break;
			case Batisseur.OPERATION :
				operer(p, s, param);
				break;
			case Batisseur.SAUVER :
				sauver(p, nom);
				break;
			case Batisseur.OUVRIR :
				ouvrir(p, s, nom);
				break;
			case Batisseur.TOURNER :
			case Batisseur.MIROIR :
				transformer(p, code == Batisseur.MIROIR ? 0 : 1);
				break;
			case Batisseur.AIR :
				n.putInt("air", air(s) ? 0 : 1);
				break;
			case Batisseur.OUBLIER :
				n.remove("a");
				n.remove("b");
				Batisseur.dire(p, TextFormatting.GRAY, "Sélection effacée.");
				break;
			default :
		}
	}

	private static void placerCoin(ServerPlayerEntity p, ItemStack s, String lequel, BlockPos pos) {
		String monde = p.world.getDimensionKey().getLocation().toString();
		CompoundNBT n = s.getTag();
		if (!monde.equals(n.getString("monde"))) {
			n.remove("a");
			n.remove("b");
			n.putString("monde", monde);
		}
		n.putLong(lequel, pos.toLong());
	}

	private static void ajouter(ServerPlayerEntity p, ItemStack s, BlockState b, boolean seul) {
		if (b.getMaterial() == Material.AIR)
			return;
		CompoundNBT n = s.getTag();
		ListNBT l = seul ? new ListNBT() : n.getList("palette", Constants.NBT.TAG_COMPOUND);
		CompoundNBT etat = NBTUtil.writeBlockState(b);
		boolean vu = false;
		for (int i = 0; i < l.size() && !vu; i++)
			if (l.getCompound(i).equals(avecPart(etat, l.getCompound(i).getInt("part")))) {
				l.getCompound(i).putInt("part", Math.min(99, l.getCompound(i).getInt("part") + 1));
				vu = true;
			}
		if (!vu) {
			if (l.size() >= PALETTE_MAX) {
				Batisseur.dire(p, TextFormatting.RED, "La palette est pleine (" + PALETTE_MAX + " blocs).");
				return;
			}
			l.add(avecPart(etat, 1));
		}
		n.put("palette", l);
		Batisseur.dire(p, TextFormatting.GOLD, (seul ? "Palette : " : "Ajouté au mélange : ") + b.getBlock().getTranslatedName().getString());
	}

	private static CompoundNBT avecPart(CompoundNBT etat, int part) {
		CompoundNBT r = etat.copy();
		r.putInt("part", part);
		return r;
	}

	private static void molette(ServerPlayerEntity p, ItemStack s, int sens) {
		int o = outil(s);
		if (o == COLLER) {
			transformer(p, sens > 0 ? 1 : 3);
			return;
		}
		if (o != SELECTION) {
			int t = MathHelper.clamp(taille(s) + sens, 1, TAILLE_MAX);
			s.getTag().putInt("taille", t);
			Batisseur.dire(p, TextFormatting.GOLD, "Taille : " + t);
			return;
		}
		BlockPos a = coin(s, p.world, "a"), b = coin(s, p.world, "b");
		if (a == null || b == null)
			return;
		BlockPos min = min(a, b), max = max(a, b);
		Direction d = regard(p);
		boolean plus = d.getAxisDirection() == Direction.AxisDirection.POSITIVE;
		if (plus)
			max = max.offset(d, sens);
		else
			min = min.offset(d, sens);
		if (min.getX() > max.getX() || min.getY() > max.getY() || min.getZ() > max.getZ() || min.getY() < 0 || max.getY() > 255)
			return;
		s.getTag().putLong("a", min.toLong());
		s.getTag().putLong("b", max.toLong());
	}

	private static Direction regard(PlayerEntity p) {
		Vector3d v = p.getLookVec();
		return Direction.getFacingFromVector(v.x, v.y, v.z);
	}

	// ------------------------------------------------------------ ce qu'on pose

	private static final class Melange {
		final List<BlockState> blocs;
		final int[] parts;
		int total;

		Melange(ItemStack s) {
			blocs = palette(s);
			parts = new int[blocs.size()];
			for (int i = 0; i < parts.length; i++)
				total += parts[i] = part(s, i);
		}

		BlockState tirer(World w) {
			if (parts.length == 1)
				return blocs.get(0);
			int k = w.rand.nextInt(total), i = 0;
			while ((k -= parts[i]) >= 0)
				i++;
			return blocs.get(i);
		}
	}

	@Nullable
	private static Melange melange(ServerPlayerEntity p, ItemStack s) {
		Melange m = new Melange(s);
		if (m.parts.length > 0)
			return m;
		Batisseur.dire(p, TextFormatting.RED, "Palette vide : clic molette sur un bloc pour le choisir.");
		return null;
	}

	private static boolean passe(int filtre, BlockState cible, BlockState avant) {
		return filtre == 0 || filtre == 1 && avant.getMaterial() == Material.AIR || filtre == 2 && avant.getMaterial() != Material.AIR
				|| filtre == 3 && cible != null && avant.getBlock() == cible.getBlock();
	}

	/** Le nouveau bloc garde le sens de l'ancien quand ils se ressemblent (escalier pour escalier, buche pour buche). */
	private static BlockState garder(BlockState avant, BlockState neuf) {
		for (Property<?> pr : avant.getProperties())
			if (neuf.getProperties().contains(pr))
				neuf = Batisseur.copier(avant, neuf, pr);
		return neuf;
	}

	// ------------------------------------------------------------ operations sur la selection

	private static void operer(ServerPlayerEntity p, ItemStack s, int op) {
		ServerWorld w = p.getServerWorld();
		BlockPos a = coin(s, w, "a"), b = coin(s, w, "b");
		if (a == null || b == null) {
			Batisseur.dire(p, TextFormatting.RED, "Choisis d'abord deux coins avec l'outil Sélection.");
			return;
		}
		BlockPos min = min(a, b), max = max(a, b);
		int sx = max.getX() - min.getX() + 1, sy = max.getY() - min.getY() + 1, sz = max.getZ() - min.getZ() + 1;
		long volume = (long) sx * sy * sz, limite = op == COPIER || op == COUPER || op == EMPILER ? COPIE_MAX : REMPLIR_MAX;
		if (op != LIGNE && volume > limite) {
			Batisseur.dire(p, TextFormatting.RED, "Sélection trop grande : " + volume + " blocs, " + limite + " au plus.");
			return;
		}
		Chantier.Edition e = new Chantier.Edition(w.getDimensionKey());
		if (op == COPIER || op == COUPER) {
			garderPlan(p, Plan.copier(w, min, max));
			s.getTag().putInt("outil", COLLER);
			Batisseur.dire(p, TextFormatting.GOLD, "Copié : " + sx + " x " + sy + " x " + sz + ". Clic droit pour coller.");
			if (op == COPIER)
				return;
		}
		if (op == EMPILER) {
			Direction d = regard(p);
			int pas = d.getAxis() == Direction.Axis.X ? sx : d.getAxis() == Direction.Axis.Y ? sy : sz;
			BlockPos la = min.offset(d, pas);
			if (la.getY() < 0 || la.getY() + sy > 256) {
				Batisseur.dire(p, TextFormatting.RED, "On sortirait du monde.");
				return;
			}
			etaler(w, s, Plan.copier(w, min, max), la, e);
			s.getTag().putLong("a", la.toLong());
			s.getTag().putLong("b", max.offset(d, pas).toLong());
			Chantier.lancer(p, e, false);
			return;
		}
		BlockState cible = cible(s);
		int filtre = op == COUPER ? 0 : op == REMPLACER ? 3 : filtre(s);
		if (filtre == 3 && cible == null) {
			Batisseur.dire(p, TextFormatting.RED, "Choisis d'abord la cible : Ctrl + clic molette sur le bloc à remplacer.");
			return;
		}
		boolean vide = op == VIDER || op == COUPER;
		Melange m = vide ? null : melange(p, s);
		if (!vide && m == null)
			return;
		BlockState air = Blocks.AIR.getDefaultState();
		if (op == LIGNE) {
			int pas = Math.max(sx, Math.max(sy, sz)) - 1;
			for (int i = 0; i <= pas; i++) {
				double t = pas == 0 ? 0 : i / (double) pas;
				BlockPos q = new BlockPos(Math.round(a.getX() + (b.getX() - a.getX()) * t), Math.round(a.getY() + (b.getY() - a.getY()) * t),
						Math.round(a.getZ() + (b.getZ() - a.getZ()) * t));
				if (passe(filtre, cible, w.getBlockState(q)))
					e.mettre(q, m.tirer(w));
			}
			Chantier.lancer(p, e, true);
			return;
		}
		BlockPos.Mutable q = new BlockPos.Mutable();
		for (int y = 0; y < sy; y++)
			for (int z = 0; z < sz; z++)
				for (int x = 0; x < sx; x++) {
					if (!forme(op, x, y, z, sx, sy, sz))
						continue;
					q.setPos(min.getX() + x, min.getY() + y, min.getZ() + z);
					BlockState avant = w.getBlockState(q);
					if (vide && avant.getBlock() == Blocks.AIR || !passe(filtre, cible, avant))
						continue;
					BlockState neuf = vide ? air : m.tirer(w);
					e.mettre(q, op == REMPLACER ? garder(avant, neuf) : neuf);
				}
		Chantier.lancer(p, e, !vide);
	}

	/** Vrai si cette case fait partie de la forme : les formes creuses n'ont qu'un bloc d'epaisseur. */
	private static boolean forme(int op, int x, int y, int z, int sx, int sy, int sz) {
		if (op != MURS && op != COQUE && op != TOUR && op != DOME)
			return true;
		if (!dedans(op, x, y, z, sx, sy, sz))
			return false;
		boolean bord = !dedans(op, x + 1, y, z, sx, sy, sz) || !dedans(op, x - 1, y, z, sx, sy, sz) || !dedans(op, x, y, z + 1, sx, sy, sz)
				|| !dedans(op, x, y, z - 1, sx, sy, sz);
		return bord || op == COQUE && (y == 0 || y == sy - 1) || op == DOME && !dedans(op, x, y + 1, z, sx, sy, sz);
	}

	private static boolean dedans(int op, int x, int y, int z, int sx, int sy, int sz) {
		if (x < 0 || y < 0 || z < 0 || x >= sx || y >= sy || z >= sz)
			return false;
		if (op == MURS || op == COQUE)
			return true;
		double a = (x + 0.5) * 2 / sx - 1, c = (z + 0.5) * 2 / sz - 1, h = op == DOME ? (y + 0.5) / sy : 0;
		return a * a + c * c + h * h <= 1;
	}

	// ------------------------------------------------------------ copier, coller

	private static void garderPlan(ServerPlayerEntity p, Plan plan) {
		PLANS.put(p.getUniqueID(), plan);
		Batisseur.Copie.envoyer(p, plan);
	}

	private static Plan plan(ServerPlayerEntity p) {
		Plan plan = PLANS.get(p.getUniqueID());
		if (plan == null)
			Batisseur.dire(p, TextFormatting.RED, "Rien à coller : copie d'abord une sélection.");
		return plan;
	}

	/** Un a trois quarts de tour, ou 0 pour le miroir. */
	private static void transformer(ServerPlayerEntity p, int quarts) {
		Plan plan = plan(p);
		if (plan == null)
			return;
		if (quarts == 0)
			plan = plan.retourner();
		for (int i = 0; i < quarts; i++)
			plan = plan.tourner();
		garderPlan(p, plan);
	}

	private static void coller(ServerPlayerEntity p, ItemStack s, BlockPos vise) {
		Plan plan = plan(p);
		if (plan == null)
			return;
		if (filtre(s) == 3 && cible(s) == null) {
			Batisseur.dire(p, TextFormatting.RED, "Choisis d'abord la cible : Ctrl + clic molette sur un bloc.");
			return;
		}
		Chantier.Edition e = new Chantier.Edition(p.world.getDimensionKey());
		etaler(p.world, s, plan, plan.coin(vise), e);
		Chantier.lancer(p, e, false);
	}

	private static void etaler(World w, ItemStack s, Plan plan, BlockPos coin, Chantier.Edition e) {
		int filtre = filtre(s);
		BlockState cible = cible(s);
		boolean air = air(s);
		for (int y = 0; y < plan.sy; y++)
			for (int z = 0; z < plan.sz; z++)
				for (int x = 0; x < plan.sx; x++) {
					int i = plan.index(x, y, z);
					BlockState b = plan.blocs[i];
					if (b.getBlock() == Blocks.STRUCTURE_VOID || !air && b.getMaterial() == Material.AIR)
						continue;
					BlockPos q = coin.add(x, y, z);
					if (filtre != 0 && !passe(filtre, cible, w.getBlockState(q)))
						continue;
					e.mettre(q, b);
					if (plan.contenus.containsKey(i))
						e.contenus.put(q, plan.contenus.get(i));
				}
	}

	private static ResourceLocation fichier(ServerPlayerEntity p, String nom) {
		ResourceLocation r = ResourceLocation.tryCreate(nom.trim().toLowerCase(Locale.ROOT).replace(' ', '_'));
		if (r == null || r.getPath().isEmpty() || r.getPath().contains("..")) {
			Batisseur.dire(p, TextFormatting.RED, "Écris un nom simple : lettres sans accent, chiffres et tirets bas.");
			return null;
		}
		return r;
	}

	/** Range la copie dans un fichier .nbt du monde (generated/minecraft/structures), que le bloc de structure sait lire aussi. */
	private static void sauver(ServerPlayerEntity p, String nom) {
		Plan plan = plan(p);
		ResourceLocation r = plan == null ? null : fichier(p, nom);
		if (r == null)
			return;
		if (!"minecraft".equals(r.getNamespace())) {
			Batisseur.dire(p, TextFormatting.RED, "Pas de « : » dans le nom d'un plan à enregistrer.");
			return;
		}
		TemplateManager t = p.getServerWorld().getStructureTemplateManager();
		t.getTemplateDefaulted(r).read(plan.versStructure());
		if (t.writeToFile(r))
			Batisseur.dire(p, TextFormatting.GOLD, "Plan enregistré : " + r.getPath() + ".nbt");
		else
			Batisseur.dire(p, TextFormatting.RED, "Le plan n'a pas pu être enregistré.");
	}

	private static void ouvrir(ServerPlayerEntity p, ItemStack s, String nom) {
		ResourceLocation r = fichier(p, nom);
		if (r == null)
			return;
		Template t = p.getServerWorld().getStructureTemplateManager().getTemplate(r);
		Plan plan = t == null ? null : Plan.deStructure(t.writeToNBT(new CompoundNBT()), COPIE_MAX);
		if (plan == null) {
			Batisseur.dire(p, TextFormatting.RED, t == null ? "Aucun plan de ce nom." : "Ce plan est vide ou trop grand.");
			return;
		}
		garderPlan(p, plan);
		s.getTag().putInt("outil", COLLER);
		Batisseur.dire(p, TextFormatting.GOLD, "Plan ouvert : " + plan.sx + " x " + plan.sy + " x " + plan.sz + ".");
	}

	// ------------------------------------------------------------ pinceaux

	private static void pinceau(ServerPlayerEntity p, ItemStack s, BlockPos c) {
		ServerWorld w = p.getServerWorld();
		int o = outil(s), r = taille(s);
		Chantier.Edition e = new Chantier.Edition(w.getDimensionKey());
		if (o == LISSER || o == ELEVER || o == CREUSER) {
			relief(w, c, o, r, e);
			Chantier.lancer(p, e, false);
			return;
		}
		Melange m = melange(p, s);
		if (m == null)
			return;
		BlockState cible = cible(s);
		int filtre = filtre(s);
		if (filtre == 3 && cible == null) {
			Batisseur.dire(p, TextFormatting.RED, "Choisis d'abord la cible : Ctrl + clic molette sur un bloc.");
			return;
		}
		double bord = (r + 0.5) * (r + 0.5);
		for (int y = o == DISQUE ? 0 : -r; y <= (o == DISQUE ? 0 : r); y++)
			for (int z = -r; z <= r; z++)
				for (int x = -r; x <= r; x++) {
					if (o != CUBE && x * x + y * y + z * z > bord)
						continue;
					BlockPos q = c.add(x, y, z);
					BlockState avant = w.getBlockState(q);
					if (!passe(filtre, cible, avant) || o == PEINDRE && !(filtre == 3 || avant.isOpaqueCube(w, q)) || o == PEINDRE && !visible(w, q))
						continue;
					BlockState neuf = m.tirer(w);
					e.mettre(q, o == PEINDRE ? garder(avant, neuf) : neuf);
				}
		Chantier.lancer(p, e, true);
	}

	private static boolean visible(World w, BlockPos q) {
		for (Direction d : Direction.values())
			if (!w.getBlockState(q.offset(d)).isOpaqueCube(w, q.offset(d)))
				return true;
		return false;
	}

	/** De la terre, de la roche : ni air, ni plante, ni eau, ni arbre. */
	private static boolean terrain(World w, int x, int y, int z) {
		BlockState b = w.getBlockState(new BlockPos(x, y, z));
		return b.getMaterial().blocksMovement() && !b.isIn(BlockTags.LEAVES) && !b.isIn(BlockTags.LOGS);
	}

	/** La hauteur du sol pres de la hauteur visee, ou -1. */
	private static int sol(World w, int x, int depart, int z) {
		int y = depart;
		if (terrain(w, x, y, z)) {
			while (y < depart + 32 && y < 254 && terrain(w, x, y + 1, z))
				y++;
			return y;
		}
		while (y > depart - 32 && y > 0)
			if (terrain(w, x, --y, z))
				return y;
		return -1;
	}

	private static void relief(ServerWorld w, BlockPos c, int o, int r, Chantier.Edition e) {
		int n = 2 * r + 5;
		int[][] h = new int[n][n];
		for (int i = 0; i < n; i++)
			for (int j = 0; j < n; j++)
				h[i][j] = sol(w, c.getX() + i - r - 2, c.getY(), c.getZ() + j - r - 2);
		double bord = (r + 0.5) * (r + 0.5);
		for (int i = 2; i < n - 2; i++)
			for (int j = 2; j < n - 2; j++) {
				int dx = i - r - 2, dz = j - r - 2, ici = h[i][j];
				double d = (dx * dx + dz * dz) / bord;
				if (d > 1 || ici < 1)
					continue;
				int neuf;
				if (o == LISSER) {
					double somme = 0, poids = 0;
					for (int a = -2; a <= 2; a++)
						for (int b = -2; b <= 2; b++) {
							double k = 1.0 / (1 + a * a + b * b);
							somme += k * (h[i + a][j + b] < 0 ? ici : h[i + a][j + b]);
							poids += k;
						}
					neuf = (int) Math.round(somme / poids);
				} else
					neuf = ici + (o == ELEVER ? 1 : -1) * (int) Math.round((1 - d) * Math.max(1.5, r / 2.5));
				colonne(w, c.getX() + dx, c.getZ() + dz, ici, MathHelper.clamp(neuf, 1, 250), e);
			}
	}

	/** Monte ou descend une colonne de terrain : l'herbe reste dessus, la terre dessous, l'eau revient dans les creux. */
	private static void colonne(ServerWorld w, int x, int z, int ici, int neuf, Chantier.Edition e) {
		if (ici == neuf)
			return;
		BlockState haut = w.getBlockState(new BlockPos(x, ici, z)), dessus = w.getBlockState(new BlockPos(x, ici + 1, z));
		BlockState sous = terrain(w, x, ici - 1, z) ? w.getBlockState(new BlockPos(x, ici - 1, z)) : haut;
		BlockState vide = dessus.getMaterial().isLiquid() ? dessus : Blocks.AIR.getDefaultState();
		for (int y = Math.min(ici, neuf); y < neuf; y++)
			e.mettre(new BlockPos(x, y, z), sous);
		e.mettre(new BlockPos(x, neuf, z), haut);
		for (int y = neuf + 1; y <= Math.max(ici, neuf) + 2; y++) {
			BlockState b = w.getBlockState(new BlockPos(x, y, z));
			// au-dessus du sol, on n'enleve que les plantes
			if (y <= ici || b.getMaterial() != Material.AIR && !b.getMaterial().isLiquid() && !b.getMaterial().blocksMovement())
				e.mettre(new BlockPos(x, y, z), vide);
		}
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public boolean hasEffect(ItemStack s) {
		return true;
	}

	/** Les reglages changent souvent : la main ne doit pas sursauter a chaque fois. */
	@Override
	public boolean shouldCauseReequipAnimation(ItemStack avant, ItemStack apres, boolean autreCase) {
		return autreCase || avant.getItem() != apres.getItem();
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> l, ITooltipFlag f) {
		l.add(new StringTextComponent(TextFormatting.RED + "Mode créatif seulement."));
		l.add(new StringTextComponent(TextFormatting.GOLD + "Outil : " + OUTILS[outil(s)]));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Alt gauche maintenu : la roue rapide."));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Accroupi + clic droit : le menu complet."));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Accroupi + molette : taille, ou tourner la copie."));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Clic molette : prendre un bloc (accroupi : mélanger,"));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Ctrl : bloc à remplacer)."));
		l.add(new StringTextComponent(TextFormatting.GRAY + "N : annuler. Accroupi + N : refaire."));
	}
}
