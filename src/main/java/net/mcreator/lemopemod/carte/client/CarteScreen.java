package net.mcreator.lemopemod.carte.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.texture.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.gui.screen.Screen;

import net.mcreator.lemopemod.village.VillageReseau;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.LemopeButton;
import net.mcreator.lemopemod.ui.client.Decor;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/** La grande carte (touche M) : glisser pour se deplacer, molette pour le zoom, et la porte vers la vue du dessus de la cite. */
@OnlyIn(Dist.CLIENT)
public class CarteScreen extends Screen {
	private static final ResourceLocation IMAGE = new ResourceLocation("lemopemodv2", "grande_carte");
	private static final int PIXELS = 512;
	private static final Theme T = Theme.GUILDE;
	/** Points d'ecran par bloc. */
	private static double zoom = 2.5;
	private DynamicTexture texture;
	private double cx, cz;
	private int vueVersion = -1, vueX, vueZ;
	private long peinte;
	private int x, y, l, h;

	public CarteScreen() {
		super(new StringTextComponent("Carte"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		if (texture == null) {
			texture = new DynamicTexture(new NativeImage(PIXELS, PIXELS, true));
			minecraft.getTextureManager().loadTexture(IMAGE, texture);
			centrer();
		}
		l = Math.min(width - 40, 460);
		h = height - 74;
		x = (width - l) / 2;
		y = 26;
		int by = height - 38;
		addButton(new LemopeButton(x, by, 60, 16, "Me voir", LemopeButton.Style.SECONDAIRE, T, b -> centrer()));
		LemopeButton cite = new LemopeButton(x + 64, by, 60, 16, "Ma cité", LemopeButton.Style.SECONDAIRE, T, b -> {
			cx = MiniCarte.cite.pos.getX() + 0.5;
			cz = MiniCarte.cite.pos.getZ() + 0.5;
		});
		cite.active = MiniCarte.citeIci() != null;
		addButton(cite);
		addButton(new LemopeButton(x + l / 2 - 54, by, 52, 16, "Mini : −", LemopeButton.Style.SECONDAIRE, T, b -> MiniCarte.etendue = Math.min(128, MiniCarte.etendue + 16)));
		addButton(new LemopeButton(x + l / 2 + 2, by, 52, 16, "Mini : +", LemopeButton.Style.SECONDAIRE, T, b -> MiniCarte.etendue = Math.max(48, MiniCarte.etendue - 16)));
		LemopeButton batir = new LemopeButton(x + l - 126, by, 126, 16, "Bâtir ma cité", LemopeButton.Style.OR, T, b -> VillageReseau.ouvrir(MiniCarte.cite.pos));
		batir.active = dansMaCite();
		addButton(batir);
	}

	private boolean dansMaCite() {
		MiniCarte.Cite c = MiniCarte.citeIci();
		return c != null && Math.abs(minecraft.player.getPosX() - c.pos.getX()) <= c.rayon && Math.abs(minecraft.player.getPosZ() - c.pos.getZ()) <= c.rayon;
	}

	private void centrer() {
		cx = minecraft.player.getPosX();
		cz = minecraft.player.getPosZ();
	}

	@Override
	public void onClose() {
		if (texture != null)
			minecraft.getTextureManager().deleteTexture(IMAGE);
		texture = null;
		super.onClose();
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double pas) {
		zoom = MathHelper.clamp(zoom * Math.pow(1.25, pas), Math.max(l, h) / (double) PIXELS + 0.02, 8);
		return true;
	}

	@Override
	public boolean mouseDragged(double mx, double my, int bouton, double dx, double dy) {
		cx -= dx / zoom;
		cz -= dy / zoom;
		return true;
	}

	@Override
	public boolean keyPressed(int touche, int scan, int mod) {
		if (MiniCarte.touche.matchesKey(touche, scan)) {
			closeScreen();
			return true;
		}
		return super.keyPressed(touche, scan, mod);
	}

	@Override
	public void render(MatrixStack ms, int mx, int my, float pt) {
		renderBackground(ms);
		if (texture == null)
			return;
		zoom = Math.max(zoom, Math.max(l, h) / (double) PIXELS + 0.02);
		int bx = MathHelper.floor(cx), bz = MathHelper.floor(cz);
		if (vueX != bx || vueZ != bz || vueVersion != CarteMonde.version && System.currentTimeMillis() - peinte > 500) {
			peinte = System.currentTimeMillis();
			vueVersion = CarteMonde.version;
			vueX = bx;
			vueZ = bz;
			CarteMonde.peindre(texture.getTextureData(), bx, bz);
			texture.updateDynamicTexture();
		}
		Decor.cadre(ms, x - 10, y - 10, l + 20, h + 20, T);
		LemopeUI.rect(ms, x, y, l, h, 0xFF141A22);
		minecraft.getTextureManager().bindTexture(IMAGE);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.color4f(1F, 1F, 1F, 1F);
		int dl = (int) Math.ceil(l / zoom), dh = (int) Math.ceil(h / zoom);
		blit(ms, x, y, l, h, (float) (PIXELS / 2.0 - l / zoom / 2), (float) (PIXELS / 2.0 - h / zoom / 2), dl, dh, PIXELS, PIXELS);
		MiniCarte.cite(ms, font, x, y, l, h, bx, bz, zoom, true, mx, my);
		double jx = x + l / 2.0 + (minecraft.player.getPosX() - bx) * zoom, jy = y + h / 2.0 + (minecraft.player.getPosZ() - bz) * zoom;
		if (jx > x + 4 && jx < x + l - 4 && jy > y + 4 && jy < y + h - 4)
			MiniCarte.joueur(ms, (float) jx, (float) jy, minecraft.player.rotationYaw, 4.5F);
		Decor.titre(ms, font, width / 2, y - 10, MiniCarte.citeIci() != null ? MiniCarte.cite.nom : "Carte", T);
		if (mx >= x && mx < x + l && my >= y && my < y + h)
			LemopeUI.small(ms, font, MathHelper.floor(bx + (mx - x - l / 2.0) / zoom) + "  " + MathHelper.floor(bz + (my - y - h / 2.0) / zoom), x + 4, y + h - 9, 0xFFFFFFFF);
		LemopeUI.smallCentered(ms, font, "Glisser : se déplacer   Molette : zoom   Touche H : placer ou cacher la mini-carte", width / 2, height - 14, 0xFFFFFFFF);
		super.render(ms, mx, my, pt);
	}
}
