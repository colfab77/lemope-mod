package net.mcreator.lemopemod.invocation.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.ui.client.BoutonDecor;

import net.mcreator.lemopemod.invocation.OrdresReseau;
import net.mcreator.lemopemod.invocation.Invocations;
import net.mcreator.lemopemod.item.Batonnecromancien1Item;

import com.mojang.blaze3d.matrix.MatrixStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Ordres de groupe, bâton de nécromancien en main, touche G : la liste de tes invocations (5 au plus),
 * on clique sur celles qui doivent obéir et on leur donne le même ordre d'un coup.
 */
@OnlyIn(Dist.CLIENT)
public class GroupeScreen extends Screen {
	public static KeyBinding touche;
	private static boolean avant;

	public static void enregistrer() {
		touche = new KeyBinding("key.lemopemodv2.ordres_invocations", GLFW.GLFW_KEY_G, "key.categories.misc");
		ClientRegistry.registerKeyBinding(touche);
		MinecraftForge.EVENT_BUS.register(GroupeScreen.class);
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END || touche == null)
			return;
		Minecraft mc = Minecraft.getInstance();
		boolean bas = mc.player != null && !touche.isInvalid()
				&& net.minecraft.client.util.InputMappings.isKeyDown(mc.getMainWindow().getHandle(), touche.getKey().getKeyCode());
		boolean appui = bas && !avant;
		avant = bas;
		while (touche.isPressed()) {
		}
		if (appui && mc.currentScreen == null && mc.player != null && !mc.player.isPassenger()
				&& (mc.player.getHeldItemMainhand().getItem() == Batonnecromancien1Item.block
						|| mc.player.getHeldItemOffhand().getItem() == Batonnecromancien1Item.block))
			mc.displayGuiScreen(new GroupeScreen());
	}

	private static final int W = 392, H = 208, CW = 70, CH = 76;
	private static final Theme T = Theme.NECROMANCIE;
	private final List<LivingEntity> liste;
	private final Set<Integer> choisis = new HashSet<>();
	private final List<BoutonDecor> actions = new ArrayList<>();
	private int x, y;
	private boolean confirmer;

	public GroupeScreen() {
		super(new StringTextComponent("Tes invocations"));
		this.liste = OrdresScreen.soldats(Minecraft.getInstance());
		for (LivingEntity m : liste)
			choisis.add(m.getEntityId());
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private int carteX(int i) {
		int n = Math.min(Invocations.LIMITE, liste.size());
		return x + (W - n * (CW + 4) + 4) / 2 + i * (CW + 4);
	}

	private BoutonDecor bouton(BoutonDecor.Genre genre, int bx, int by, int w, int h, Decor.Icone ic, String mot, String aide, int couleur, Runnable r) {
		return this.addButton(new BoutonDecor(genre, x + bx, y + by, w, h, ic, mot, aide, couleur, T, b -> r.run()));
	}

	@Override
	protected void init() {
		x = (this.width - W) / 2;
		y = (this.height - H) / 2 + 3;
		actions.clear();
		bouton(BoutonDecor.Genre.ACTION, W - 25, 9, 15, 15, Decor.Icone.CROIX, "", "", T.accent, this::closeScreen);
		bouton(BoutonDecor.Genre.ACTION, W - 152, 9, 58, 15, null, "Tous", "", T.accent, () -> {
			for (LivingEntity m : liste)
				choisis.add(m.getEntityId());
			textes();
		});
		bouton(BoutonDecor.Genre.ACTION, W - 90, 9, 58, 15, null, "Aucun", "", T.accent, () -> {
			choisis.clear();
			textes();
		});
		for (int i = 0; i < OrdresScreen.MOTS.length; i++) {
			final int mode = i;
			actions.add(bouton(BoutonDecor.Genre.CARTE, 14 + i * 74, 110, 68, 38, OrdresScreen.ICONES[i], OrdresScreen.MOTS[i], Invocations.AIDE_SOLDAT[i] + ".",
					OrdresScreen.COULEURS[i], () -> ordre(mode)));
		}
		actions.add(bouton(BoutonDecor.Genre.PRINCIPAL, 14, 180, 180, 18, Decor.Icone.COR, "Venez ici !", "Les appelle tout de suite près de toi.", T.buttonBg,
				() -> ordre(Invocations.RAPPEL)));
		actions.add(bouton(confirmer ? BoutonDecor.Genre.PRINCIPAL : BoutonDecor.Genre.ACTION, 198, 180, 180, 18, Decor.Icone.CRANE,
				confirmer ? "Les renvoyer pour de bon ?" : "Renvoyer", "Ils retournent à la poussière. C'est définitif.", 0xFF8A1420, () -> {
					if (confirmer) {
						ordre(Invocations.RENVOYER);
						this.closeScreen();
					} else {
						confirmer = true;
						this.init(this.minecraft, this.width, this.height);
					}
				}));
		textes();
	}

	private void ordre(int mode) {
		for (LivingEntity m : liste)
			if (choisis.contains(m.getEntityId())) {
				OrdresReseau.envoyer(m.getEntityId(), mode);
				if (mode >= 0 && mode < Invocations.NOMS_SOLDAT.length)
					m.getPersistentData().putInt(Invocations.MODE, mode);
			}
		textes();
	}

	/** Un ordre est allume quand toutes les invocations choisies le suivent deja. */
	private void textes() {
		int commun = -2;
		for (LivingEntity m : liste)
			if (choisis.contains(m.getEntityId())) {
				int mode = m.getPersistentData().getInt(Invocations.MODE);
				commun = commun == -2 || commun == mode ? mode : -1;
			}
		for (int i = 0; i < actions.size(); i++) {
			actions.get(i).active = commun != -2;
			actions.get(i).choisie = i == commun && i < OrdresScreen.MOTS.length;
		}
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button) {
		if (super.mouseClicked(mx, my, button))
			return true;
		for (int i = 0; i < liste.size() && i < Invocations.LIMITE; i++)
			if (mx >= carteX(i) && mx < carteX(i) + CW && my >= y + 29 && my < y + 29 + CH) {
				int id = liste.get(i).getEntityId();
				if (!choisis.remove(id))
					choisis.add(id);
				this.minecraft.getSoundHandler()
						.play(net.minecraft.client.audio.SimpleSound.master(net.minecraft.util.SoundEvents.UI_BUTTON_CLICK, 1.0F));
				textes();
				return true;
			}
		return false;
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float partialTicks) {
		this.renderBackground(ms);
		Decor.cadre(ms, x, y, W, H, T);
		font.drawStringWithShadow(ms, "Clique sur ceux qui doivent obéir", x + 16, y + 13, T.text);
		if (liste.isEmpty())
			LemopeUI.textCentered(ms, font, "Aucune invocation à toi à proximité.", x + W / 2, y + 62, T.muted);
		for (int i = 0; i < liste.size() && i < Invocations.LIMITE; i++) {
			LivingEntity m = liste.get(i);
			int cx = carteX(i), cy = y + 29;
			boolean oui = choisis.contains(m.getEntityId()), dessus = mx >= cx && mx < cx + CW && my >= cy && my < cy + CH;
			Decor.plaque(ms, cx, cy, CW, CH, oui ? T.accent : dessus ? T.muted : T.slotEdge, T.slotBg, oui ? 0xFF5A0A12 : LemopeUI.mix(T.slotBg, 0xFF490000, 0.4f));
			if (oui)
				Decor.halo(ms, cx + CW / 2, cy + 30, 30, 0x70CCAA00);
			Decor.creature(m, cx + 3, cy + 3, CW - 6, 50, 1f, mx, my);
			LemopeUI.smallCentered(ms, font, LemopeUI.couper(font, m.getDisplayName().getString(), (CW - 6) * 4 / 3), cx + CW / 2, cy + 55, oui ? 0xFFFFFFFF : T.muted);
			LemopeUI.bar(ms, cx + 6, cy + 67, CW - 12, 3, m.getHealth() / Math.max(1f, m.getMaxHealth()), 0xFFFF8080, 0xFFC22A2A, 0xFF601010, 0xFF150808);
			if (oui)
				Decor.iconeOmbre(ms, Decor.Icone.COCHE, cx + CW - 14, cy + 4, 10, Theme.OR_CLAIR);
		}
		String aide = "Choisis un ordre : toute la troupe cochée le suit.";
		for (Widget w : this.buttons)
			if (w instanceof BoutonDecor && w.isHovered() && !((BoutonDecor) w).aide.isEmpty())
				aide = ((BoutonDecor) w).aide;
		List<String> l = LemopeUI.wrap(font, aide, W - 44);
		Decor.encart(ms, x + 14, y + 151, W - 28, 25, T);
		for (int i = 0; i < l.size() && i < 2; i++)
			font.drawStringWithShadow(ms, l.get(i), x + 21, y + (l.size() > 1 ? 154 : 160) + i * 10, T.text);
		super.render(ms, mx, my, partialTicks);
		Decor.titre(ms, font, x + W / 2, y, "Tes invocations (" + liste.size() + " / " + Invocations.LIMITE + ")", T);
	}

	@Override
	public void tick() {
		if (liste.removeIf(m -> !m.isAlive()))
			textes();
	}
}
