package net.mcreator.lemopemod.carte.client;

import org.lwjgl.opengl.GL11;
import org.lwjgl.glfw.GLFW;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.texture.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.client.VueScreen;
import net.mcreator.lemopemod.village.Chantier;
import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.HudPlace;

import java.util.List;
import java.util.Collections;
import java.util.ArrayList;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * La mini-carte : le terrain autour du joueur (nord en haut), le territoire de sa cite, ses batiments et ses chantiers.
 * Touche M : la grande carte (CarteScreen). Touche H : la deplacer, la redimensionner ou la cacher.
 */
@OnlyIn(Dist.CLIENT)
public final class MiniCarte {
	static final ResourceLocation IMAGE = new ResourceLocation("lemopemodv2", "mini_carte");
	private static final int COTE = 80, PIXELS = 128;
	private static DynamicTexture texture;
	private static int vueVersion = -1, vueX, vueZ;
	private static long peinte;
	/** Blocs montres sur la largeur de la mini-carte. */
	static int etendue = 96;
	public static KeyBinding touche;

	/** La cite du joueur, envoyee par le serveur (null : pas de cite dans ce monde). */
	static Cite cite;

	static final class Cite {
		BlockPos pos;
		int rayon;
		String nom, dim;
		final List<Chantier> batiments = new ArrayList<>();
		final List<BlockPos> habitants = new ArrayList<>();
	}

	private MiniCarte() {
	}

	public static void recevoir(CompoundNBT t) {
		net.mcreator.lemopemod.village.client.RoyaumeHud.recevoir(t);
		if (!t.contains("pos")) {
			cite = null;
			return;
		}
		Cite c = new Cite();
		c.pos = BlockPos.fromLong(t.getLong("pos"));
		c.rayon = t.getInt("rayon");
		c.nom = t.getString("nom");
		c.dim = t.getString("dim");
		ListNBT l = t.getList("chantiers", 10);
		for (int i = 0; i < l.size(); i++) {
			Chantier ch = Chantier.lire(l.getCompound(i), Collections.emptyList());
			if (ch != null)
				c.batiments.add(ch);
		}
		ListNBT g = t.getList("habitants", 10);
		for (int i = 0; i < g.size(); i++)
			c.habitants.add(BlockPos.fromLong(g.getCompound(i).getLong("pos")));
		cite = c;
	}

	/** La cite, si elle est dans le monde ou l'on est. */
	static Cite citeIci() {
		Minecraft mc = Minecraft.getInstance();
		return cite != null && mc.world != null && cite.dim.equals(mc.world.getDimensionKey().getLocation().toString()) ? cite : null;
	}

	private static void dessiner(MatrixStack ms, Minecraft mc) {
		int px = MathHelper.floor(mc.player.getPosX()), pz = MathHelper.floor(mc.player.getPosZ());
		if (texture == null) {
			texture = new DynamicTexture(new NativeImage(PIXELS, PIXELS, true));
			mc.getTextureManager().loadTexture(IMAGE, texture);
		}
		if (vueX != px || vueZ != pz || vueVersion != CarteMonde.version && System.currentTimeMillis() - peinte > 250) {
			peinte = System.currentTimeMillis();
			vueVersion = CarteMonde.version;
			vueX = px;
			vueZ = pz;
			CarteMonde.peindre(texture.getTextureData(), px, pz);
			texture.updateDynamicTexture();
		}
		int c = COTE;
		LemopeUI.rect(ms, 0, 0, c + 6, c + 6, 0xFF000000);
		LemopeUI.outline(ms, 1, 1, c + 4, c + 4, Theme.OR);
		LemopeUI.rect(ms, 3, 3, c, c, 0xFF141A22);
		mc.getTextureManager().bindTexture(IMAGE);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.color4f(1F, 1F, 1F, 1F);
		float bord = (PIXELS - etendue) / 2F;
		AbstractGui.blit(ms, 3, 3, c, c, bord, bord, etendue, etendue, PIXELS, PIXELS);
		double k = c / (double) etendue;
		// le centre de l'image est le coin du bloc ou se tient le joueur
		cite(ms, mc.fontRenderer, 3, 3, c, c, px, pz, k, false, 0, 0);
		joueur(ms, 3 + c / 2F + (float) ((mc.player.getPosX() - px) * k), 3 + c / 2F + (float) ((mc.player.getPosZ() - pz) * k), mc.player.rotationYaw, 3.2F);
		LemopeUI.smallCentered(ms, mc.fontRenderer, "N", 3 + c / 2, 4, Theme.OR_CLAIR);
		LemopeUI.smallCentered(ms, mc.fontRenderer, px + "  " + MathHelper.floor(mc.player.getPosY()) + "  " + pz, 3 + c / 2, c + 8, 0xFFFFFFFF);
	}

	/** Le territoire et les batiments, dans le cadre (x, y, l, h) ou le milieu montre le bloc (cx, cz). */
	static void cite(MatrixStack ms, FontRenderer font, int x, int y, int l, int h, double cx, double cz, double k, boolean noms, int sx, int sy) {
		Cite c = citeIci();
		if (c == null)
			return;
		double ox = x + l / 2.0 - cx * k, oy = y + h / 2.0 - cz * k;
		int r = c.rayon;
		contour(ms, x, y, l, h, ox + (c.pos.getX() - r) * k, oy + (c.pos.getZ() - r) * k, ox + (c.pos.getX() + r + 1) * k, oy + (c.pos.getZ() + r + 1) * k, 0xFFFFD040, 0);
		for (Chantier b : c.batiments) {
			int col = b.fini ? 0xFF58B4E8 : 0xFFE8A030;
			double x0 = ox + b.coin.getX() * k, y0 = oy + b.coin.getZ() * k, x1 = x0 + b.largeur() * k, y1 = y0 + b.profondeur() * k;
			contour(ms, x, y, l, h, x0, y0, x1, y1, col, b.fini ? 0 : col & 0xFFFFFF | 0x40000000);
			int mx = (int) ((x0 + x1) / 2), my = (int) ((y0 + y1) / 2);
			// un nom plus large que son batiment ne s'affiche que sous la souris, sinon les noms se couvrent
			boolean vise = sx >= x0 && sx < x1 && sy >= y0 && sy < y1;
			if (noms && (vise || font.getStringWidth(b.titre()) * 0.75 < x1 - x0 + 8) && mx > x + 20 && mx < x + l - 20 && my > y + 6 && my < y + h - 6) {
				int w = font.getStringWidth(b.titre()) * 3 / 4 + 4;
				LemopeUI.rect(ms, mx - w / 2, my - 4, w, 9, 0xB0101820);
				LemopeUI.smallCentered(ms, font, b.titre(), mx, my - 2, b.fini ? 0xFFDFF2FF : Theme.OR_CLAIR);
				if (!b.fini)
					LemopeUI.smallCentered(ms, font, 100 * b.etape / Math.max(1, b.total()) + " %", mx, my + 6, Theme.OR_CLAIR);
			}
		}
		for (BlockPos p : c.habitants) {
			int hx = (int) Math.round(ox + (p.getX() + 0.5) * k), hy = (int) Math.round(oy + (p.getZ() + 0.5) * k);
			coupe(ms, x, y, l, h, hx - 2, hy - 2, hx + 2, hy + 2, 0xFF203018);
			coupe(ms, x, y, l, h, hx - 1, hy - 1, hx + 1, hy + 1, 0xFF9CFF8C);
		}
		// l'hotel de ville : un losange dore, colle au bord quand il est hors du cadre
		float hx = (float) MathHelper.clamp(ox + (c.pos.getX() + 0.5) * k, x + 3, x + l - 3), hy = (float) MathHelper.clamp(oy + (c.pos.getZ() + 0.5) * k, y + 3, y + h - 3);
		forme(ms, new float[]{hx, hy - 3.6F, hx - 3.6F, hy, hx, hy + 3.6F, hx + 3.6F, hy}, 0xFF3A2A08);
		forme(ms, new float[]{hx, hy - 2.4F, hx - 2.4F, hy, hx, hy + 2.4F, hx + 2.4F, hy}, 0xFFFFD040);
	}

	private static void contour(MatrixStack ms, int x, int y, int l, int h, double xa, double ya, double xb, double yb, int col, int fond) {
		int x0 = (int) Math.round(xa), y0 = (int) Math.round(ya), x1 = (int) Math.round(xb), y1 = (int) Math.round(yb);
		if (fond != 0)
			coupe(ms, x, y, l, h, x0, y0, x1, y1, fond);
		coupe(ms, x, y, l, h, x0, y0, x1, y0 + 1, col);
		coupe(ms, x, y, l, h, x0, y1 - 1, x1, y1, col);
		coupe(ms, x, y, l, h, x0, y0, x0 + 1, y1, col);
		coupe(ms, x, y, l, h, x1 - 1, y0, x1, y1, col);
	}

	/** Un rectangle, sans deborder du cadre. */
	private static void coupe(MatrixStack ms, int x, int y, int l, int h, int x0, int y0, int x1, int y1, int col) {
		x0 = Math.max(x0, x);
		y0 = Math.max(y0, y);
		x1 = Math.min(x1, x + l);
		y1 = Math.min(y1, y + h);
		if (x1 > x0 && y1 > y0)
			AbstractGui.fill(ms, x0, y0, x1, y1, col);
	}

	/** Une fleche blanche dans le sens du regard. */
	static void joueur(MatrixStack ms, float x, float y, float regard, float t) {
		double a = Math.toRadians(regard);
		float dx = (float) -Math.sin(a), dy = (float) Math.cos(a);
		for (int i = 0; i < 2; i++) {
			float k = i == 0 ? t + 1.3F : t;
			forme(ms, new float[]{x + dx * k * 1.2F, y + dy * k * 1.2F, x - dx * k + dy * k * 0.8F, y - dy * k - dx * k * 0.8F, x - dx * k * 0.4F, y - dy * k * 0.4F,
					x - dx * k - dy * k * 0.8F, y - dy * k + dx * k * 0.8F}, i == 0 ? 0xFF101010 : 0xFFFFFFFF);
		}
	}

	private static void forme(MatrixStack ms, float[] p, int c) {
		Matrix4f m = ms.getLast().getMatrix();
		RenderSystem.disableTexture();
		RenderSystem.disableCull();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		BufferBuilder b = Tessellator.getInstance().getBuffer();
		b.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
		// on part d'un creux de la fleche, pour que l'eventail reste dans la forme
		for (int i = 0; i < p.length / 2; i++) {
			int j = (i + 2) % (p.length / 2);
			b.pos(m, p[2 * j], p[2 * j + 1], 0).color(c >> 16 & 255, c >> 8 & 255, c & 255, c >>> 24).endVertex();
		}
		Tessellator.getInstance().draw();
		RenderSystem.enableCull();
		RenderSystem.enableTexture();
	}

	/** Dans une dimension sans ciel, la vue d'en haut ne montrerait que le plafond. */
	static boolean possible(Minecraft mc) {
		return mc.player != null && mc.world != null && !mc.world.getDimensionType().getHasCeiling();
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class Enregistrement {
		@SubscribeEvent
		public static void client(FMLClientSetupEvent event) {
			touche = new KeyBinding("key.lemopemodv2.carte", GLFW.GLFW_KEY_M, "key.categories.lemope");
			ClientRegistry.registerKeyBinding(touche);
		}
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
	public static final class Evenements {
		@SubscribeEvent
		public static void tic(TickEvent.ClientTickEvent e) {
			Minecraft mc = Minecraft.getInstance();
			if (e.phase != TickEvent.Phase.END || touche == null)
				return;
			if (mc.world == null)
				cite = null;
			if (!possible(mc))
				return;
			if (!mc.isGamePaused() && (!HudPlace.cache(HudPlace.CARTE) || mc.currentScreen instanceof CarteScreen))
				CarteMonde.avancer(mc.world, MathHelper.floor(mc.player.getPosX()) >> 4, MathHelper.floor(mc.player.getPosZ()) >> 4);
			while (touche.isPressed())
				if (mc.currentScreen == null)
					mc.displayGuiScreen(new CarteScreen());
		}

		@SubscribeEvent
		public static void hud(RenderGameOverlayEvent.Post e) {
			Minecraft mc = Minecraft.getInstance();
			if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || !possible(mc) || mc.gameSettings.showDebugInfo || mc.gameSettings.hideGUI
					|| mc.currentScreen instanceof CarteScreen || mc.currentScreen instanceof VueScreen)
				return;
			MatrixStack ms = e.getMatrixStack();
			if (!HudPlace.debut(ms, HudPlace.CARTE, e.getWindow().getScaledWidth(), e.getWindow().getScaledHeight()))
				return;
			dessiner(ms, mc);
			HudPlace.fin(ms);
		}
	}
}
