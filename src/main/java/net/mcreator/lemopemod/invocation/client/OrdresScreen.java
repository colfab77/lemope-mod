package net.mcreator.lemopemod.invocation.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.invocation.OrdresReseau;
import net.mcreator.lemopemod.invocation.Invocations;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Menu des ordres d'un soldat (façon ARK) : accroupi + clic droit sur un Mini Squelette ou un loup.
 * Chaque bouton donne un ordre ; l'ordre actuel est en or, avec son explication en dessous.
 */
@OnlyIn(Dist.CLIENT)
public class OrdresScreen extends Screen {
	private static final int OR = 0xFFE8B23A, SANG = 0xFF7A0A12, NOIR = 0xE8100608;
	private final Entity cible;
	private int survol = -1;

	public OrdresScreen(Entity cible) {
		super(new StringTextComponent("Ordres"));
		this.cible = cible;
	}

	public static void ouvrir(Entity cible) {
		Minecraft.getInstance().displayGuiScreen(new OrdresScreen(cible));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		int n = Invocations.NOMS_SOLDAT.length, w = 150, h = 20, x = width / 2 - w / 2, y0 = height / 2 - (n * 24) / 2 + 6;
		for (int i = 0; i < n; i++) {
			final int m = i;
			addButton(new Button(x, y0 + i * 24, w, h, new StringTextComponent(Invocations.NOMS_SOLDAT[i]), b -> {
				OrdresReseau.envoyer(cible.getEntityId(), m);
				// l'étiquette se met à jour côté serveur ; on la montre tout de suite ici
				cible.getPersistentData().putInt(Invocations.MODE, m);
				closeScreen();
			}));
		}
	}

	@Override
	public void tick() {
		if (!cible.isAlive() || minecraft.player == null || minecraft.player.getDistanceSq(cible) > 16 * 16)
			closeScreen();
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		int n = Invocations.NOMS_SOLDAT.length, cx = width / 2, haut = height / 2 - (n * 24) / 2 - 30, bas = height / 2 + (n * 24) / 2 + 34;
		fill(ms, 0, 0, width, height, 0x70000000);
		fill(ms, cx - 172, haut - 1, cx + 172, bas + 1, OR);
		fill(ms, cx - 171, haut, cx + 171, bas, NOIR);
		fill(ms, cx - 171, haut, cx + 171, haut + 2, SANG);
		drawCenteredString(ms, font, "§6§l" + cible.getType().getName().getString(), cx, haut + 7, 0xFFFFFF);
		if (cible instanceof LivingEntity) {
			LivingEntity l = (LivingEntity) cible;
			int pv = (int) Math.ceil(l.getHealth()), max = (int) l.getMaxHealth();
			drawCenteredString(ms, font, "§c❤ " + pv + " / " + max, cx, haut + 18, 0xFFFFFF);
		}
		super.render(ms, mx, my, pt);
		survol = -1;
		for (int i = 0; i < buttons.size(); i++)
			if (buttons.get(i).isHovered())
				survol = i;
		int actuel = cible.getPersistentData().getInt(Invocations.MODE);
		// cadre doré autour de l'ordre actuel
		if (actuel >= 0 && actuel < buttons.size()) {
			Button b = (Button) buttons.get(actuel);
			fill(ms, b.x - 3, b.y + 4, b.x - 1, b.y + b.getHeight() - 4, OR);
			fill(ms, b.x + b.getWidth() + 1, b.y + 4, b.x + b.getWidth() + 3, b.y + b.getHeight() - 4, OR);
		}
		int aide = survol >= 0 ? survol : actuel;
		if (aide >= 0 && aide < Invocations.AIDE_SOLDAT.length)
			drawCenteredString(ms, font, "§7" + Invocations.AIDE_SOLDAT[aide], cx, bas - 14, 0xFFFFFF);
	}
}
