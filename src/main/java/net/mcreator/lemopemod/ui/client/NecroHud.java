package net.mcreator.lemopemod.ui.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.item.RobenecromancienItem;
import net.mcreator.lemopemod.invocation.client.GroupeScreen;
import net.mcreator.lemopemod.item.DaguetortueItem;
import net.mcreator.lemopemod.item.BouteildemananecromancienItem;
import net.mcreator.lemopemod.item.Batonnecromancien1Item;
import net.mcreator.lemopemod.item.ArmureroidessqueletteItem;
import net.mcreator.lemopemod.item.ArmureguerriernecomancienItem;
import net.mcreator.lemopemod.item.AmulettemananecromancienItem;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * HUD du necromancien (remplace les 2 anciens overlays et leurs 56 petites procedures).
 *
 * Un petit cadre (78 x 54 avec le baton, 78 x 44 avec la fiole seule) a droite de la barre d'objets par defaut (deplacable, voir HudPlace), visible quand on tient le baton ou la fiole de mana :
 * mana exact et barre continue, le sort actif de la roue (R pour changer), les pieces d'armure
 * squelettique portees, l'amulette de mana et, baton en main, la touche des ordres de groupe. Le compteur de la dague de sacrifice s'affiche sous le viseur.
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public final class NecroHud {
	private static final int W = 78, H = 44, LIGNE = 10;

	private static final String[] SORTS = {null, "livre_squelette_t1", "livre_squelette_t2", "livre_squelette_t3", "livre_dragon_squelettique",
			"livre_monture_squelettique", "livre_char_squelettique", "livre_loup_squelettique", "livre_fermier_squelettique",
			"livre_chest_squelettique", "livre_sort_malediction_squelettique", "livre_sort_emprisonement_squelettique",
			"livre_sort_generateur_de_squelette_ultra_agressif", "livre_sort_drenage_de_vie_necromancien", "livre_sort_zone_de_degat_necromancien",
			"livre_eppee_squelettique", "livre_armure_squelettique", "sort_de_transmutation"};

	private static final EquipmentSlotType[] PIECES = {EquipmentSlotType.HEAD, EquipmentSlotType.CHEST, EquipmentSlotType.LEGS,
			EquipmentSlotType.FEET};
	private static final String[] ROBE = {"overlayarmuresquelettenecromancientcasque", "overlayarmuresquelettenecromancientplastron",
			"overlayarmuresquelettenecromancientpantalon", "overlayarmuresquelettenecromancientbotte"};
	private static final String[] GUERRIER = {"overlayarmuresqueletteguerriernecromancientcasque",
			"overlayarmuresqueletteguerriernecromancientplastron", "overlayarmuresqueletteguerriernecromancientpantalon",
			"overlayarmuresqueletteguerriernecromancientbotte"};
	private static final String[] ROI = {"armure_roi_squelette_casque_overlay", "armure_roi_squelette_armure_overlay",
			"armure_roi_squelette_jambiere_overlay", "armure_roi_squelette_botte_overlay"};

	private NecroHud() {
	}

	private static boolean tient(PlayerEntity p, Item item) {
		return p.getHeldItemMainhand().getItem() == item || p.getHeldItemOffhand().getItem() == item;
	}

	@SubscribeEvent
	public static void onOverlay(RenderGameOverlayEvent.Post event) {
		if (event.getType() != RenderGameOverlayEvent.ElementType.HOTBAR)
			return;
		Minecraft mc = Minecraft.getInstance();
		PlayerEntity p = mc.player;
		if (p == null || p.isSpectator())
			return;
		MatrixStack ms = event.getMatrixStack();
		int w = event.getWindow().getScaledWidth(), h = event.getWindow().getScaledHeight();
		Lemopemodv2ModVariables.PlayerVariables v = Lemopemodv2ModVariables.pv(p);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		if ((tient(p, Batonnecromancien1Item.block) || tient(p, BouteildemananecromancienItem.block)) && HudPlace.debut(ms, HudPlace.NECRO, w, h)) {
			boolean baton = tient(p, Batonnecromancien1Item.block);
			dessinerMana(ms, mc, p, v, 0, baton ? 0 : LIGNE, baton);
			HudPlace.fin(ms);
		}
		if (p.getHeldItemMainhand().getItem() == DaguetortueItem.block && HudPlace.debut(ms, HudPlace.SACRIFICES, w, h)) {
			String t = "Sacrifices : " + (int) v.sacrifice_lance + " / " + net.mcreator.lemopemod.procedures.ProceduresacrificelancesquelettiqueProcedure.SACRIFICES;
			FontRenderer f = mc.fontRenderer;
			f.drawStringWithShadow(ms, t, HudPlace.SACRIFICES.w / 2f - f.getStringWidth(t) / 2f, 0, 0xFFE07070);
			HudPlace.fin(ms);
		}
		RenderSystem.color4f(1, 1, 1, 1);
	}

	private static void dessinerMana(MatrixStack ms, Minecraft mc, PlayerEntity p, Lemopemodv2ModVariables.PlayerVariables v, int x, int y, boolean baton) {
		Theme t = Theme.NECROMANCIE;
		FontRenderer f = mc.fontRenderer;
		int haut = baton ? H + LIGNE : H;
		LemopeUI.rect(ms, x, y, W, haut, 0xFF000000);
		LemopeUI.rect(ms, x + 1, y + 1, W - 2, haut - 2, t.frameDark);
		LemopeUI.rect(ms, x + 2, y + 2, W - 4, haut - 4, 0xE0100404);
		if (baton)
			ligneOrdres(ms, f, t, x, y + H - 1);
		// mana
		double mana = v.mana_necromancien;
		LemopeUI.small(ms, f, "MANA", x + 4, y + 4, t.accent);
		int max = net.mcreator.lemopemod.procedures.MananecromancienProcedure.max(p);
		String val = (int) Math.min(mana, max) + "/" + max;
		ms.push();
		ms.translate(x + W - 4 - f.getStringWidth(val) * 0.75f, y + 4, 0);
		ms.scale(0.75f, 0.75f, 1);
		f.drawString(ms, val, 0, 0, t.text);
		ms.pop();
		LemopeUI.bar(ms, x + 4, y + 12, W - 8, 4, Math.min(1, mana / max), 0xFF8A1C24, 0xFF600000, 0xFF270000, 0xFF0A0303);
		// sort actif de la roue (R pour changer) et les 4 emplacements en petits points
		icone(ms, mc, sort((int) v.spawn_necomancien2), x + 4, y + 20, 16);
		int[] roue = net.mcreator.lemopemod.sort.client.RoueSortsClient.roue;
		int actif = net.mcreator.lemopemod.sort.client.RoueSortsClient.actif;
		for (int i = 0; i < roue.length; i++)
			LemopeUI.rect(ms, x + 23, y + 20 + i * 4, 3, 3, i == actif ? t.accent : roue[i] > 0 ? t.frame : t.frameDark);
		LemopeUI.small(ms, f, "sort", x + 5, y + 37, t.muted);
		LemopeUI.small(ms, f, "R", x + 29, y + 26, t.text);
		// armure
		for (int i = 0; i < 4; i++) {
			int ax = x + 43 + (i % 2) * 10, ay = y + 20 + (i / 2) * 10;
			Item porte = p.getItemStackFromSlot(PIECES[i]).getItem();
			String tex = null;
			if (porte == piece(RobenecromancienItem.helmet, RobenecromancienItem.body, RobenecromancienItem.legs, RobenecromancienItem.boots, i))
				tex = ROBE[i];
			else if (porte == piece(ArmureguerriernecomancienItem.helmet, ArmureguerriernecomancienItem.body, ArmureguerriernecomancienItem.legs,
					ArmureguerriernecomancienItem.boots, i))
				tex = GUERRIER[i];
			else if (porte == piece(ArmureroidessqueletteItem.helmet, ArmureroidessqueletteItem.body, ArmureroidessqueletteItem.legs,
					ArmureroidessqueletteItem.boots, i))
				tex = ROI[i];
			LemopeUI.rect(ms, ax, ay, 9, 9, tex != null ? t.frame : t.frameDark);
			LemopeUI.rect(ms, ax + 1, ay + 1, 7, 7, 0xFF0A0405);
			if (tex != null)
				icone(ms, mc, tex, ax + 1, ay + 1, 7);
		}
		// amulette de mana dans l'inventaire : sa propre case, a droite de l'armure
		boolean amu = p.inventory.hasItemStack(new ItemStack(AmulettemananecromancienItem.block));
		LemopeUI.rect(ms, x + 65, y + 20, 10, 19, amu ? t.frame : t.frameDark);
		LemopeUI.rect(ms, x + 66, y + 21, 8, 17, 0xFF0A0405);
		if (amu)
			icone(ms, mc, "amulette_de_mana_necromencien", x + 66, y + 25, 8);
	}

	/** La touche qui ouvre les ordres de groupe (G, sauf si le joueur l'a changee). */
	private static void ligneOrdres(MatrixStack ms, FontRenderer f, Theme t, int x, int y) {
		KeyBinding k = GroupeScreen.touche;
		if (k == null)
			return;
		String touche = k.isInvalid() ? "?" : k.func_238171_j_().getString().toUpperCase();
		if (touche.length() > 6)
			touche = touche.substring(0, 6);
		LemopeUI.rect(ms, x + 4, y, W - 8, 1, t.frameDark);
		LemopeUI.small(ms, f, touche, x + 5, y + 3, t.text);
		LemopeUI.small(ms, f, "Ordres", x + 5 + Math.round(f.getStringWidth(touche + " ") * 0.75f), y + 3, t.accent);
	}

	private static Item piece(Item casque, Item plastron, Item jambieres, Item bottes, int i) {
		return i == 0 ? casque : i == 1 ? plastron : i == 2 ? jambieres : bottes;
	}

	private static String sort(int id) {
		if (id >= net.mcreator.lemopemod.sort.RoueSorts.FORGE)
			return "livre_forge";
		return id > 0 && id < SORTS.length ? SORTS[id] : null;
	}

	private static void icone(MatrixStack ms, Minecraft mc, String tex, int x, int y, int size) {
		if (tex == null) {
			if (size >= 16) {
				LemopeUI.rect(ms, x, y, size, size, 0xFF490000);
				LemopeUI.rect(ms, x + 1, y + 1, size - 2, size - 2, 0xFF0A0405);
			}
			return;
		}
		RenderSystem.color4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(new ResourceLocation("lemopemodv2", "textures/screens/" + tex + ".png"));
		mc.ingameGUI.blit(ms, x, y, 0, 0, size, size, size, size);
	}
}
