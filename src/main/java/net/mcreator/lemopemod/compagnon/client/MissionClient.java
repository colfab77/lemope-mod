package net.mcreator.lemopemod.compagnon.client;

import java.util.TreeMap;
import java.util.Map;
import java.util.Collection;

import org.lwjgl.opengl.GL11;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.HudPlace;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.compagnon.Ligavox;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Ce que le joueur voit d'une mission : le bandeau d'avancement, le contour des filons reperes (a travers la roche) et, le
 * Ligavox en main, le contour de la zone.
 */
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public final class MissionClient {
	static final Decor.Icone[] ICONES = {Decor.Icone.PIOCHE, Decor.Icone.HACHE, Decor.Icone.BLE};
	private static final String[] MOTS = {"Mine", "Coupe", "Récolte"};
	/** Un message par compagnon, sinon celui de l'un effacerait celui de l'autre. */
	private static final Map<Integer, CompoundNBT> SIGNAUX = new TreeMap<>();

	private MissionClient() {
	}

	public static void recevoir(CompoundNBT t) {
		if (t == null)
			return;
		t.putLong("recu", System.currentTimeMillis());
		SIGNAUX.put(t.getInt("id"), t);
	}

	/** Le serveur repete son message toutes les 10 secondes : plus de nouvelles, plus rien a montrer. */
	private static Collection<CompoundNBT> signaux() {
		long t = System.currentTimeMillis();
		SIGNAUX.values().removeIf(d -> t - d.getLong("recu") > 15000);
		return SIGNAUX.values();
	}

	/** Combien de filons sont montres (pour l'essai). */
	static int filons() {
		int n = 0;
		for (CompoundNBT d : signaux())
			n += d.getList("filons", 10).size();
		return n;
	}

	/** La mission du bandeau : celle qui avance, sinon celle en pause. */
	private static CompoundNBT mission() {
		CompoundNBT m = null;
		for (CompoundNBT d : signaux())
			if (d.contains("mission") && (m == null || m.getBoolean("pause") && !d.getCompound("mission").getBoolean("pause")))
				m = d.getCompound("mission");
		return m;
	}

	@SubscribeEvent
	public static void hud(RenderGameOverlayEvent.Post e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || mc.player == null || mc.currentScreen != null
				|| mc.gameSettings.hideGUI)
			return;
		CompoundNBT m = mission();
		if (m == null)
			return;
		MatrixStack ms = e.getMatrixStack();
		if (!HudPlace.debut(ms, HudPlace.MISSION, e.getWindow().getScaledWidth(), e.getWindow().getScaledHeight()))
			return;
		int type = Math.max(0, Math.min(2, m.getInt("type"))), part = m.getInt("part");
		boolean pause = m.getBoolean("pause");
		int c = pause ? 0xFFFFA84A : 0xFF4FD0B0;
		AbstractGui.fill(ms, 0, 0, 130, 24, 0x90000000);
		Decor.iconeOmbre(ms, ICONES[type], 4, 4, 16, c);
		mc.fontRenderer.drawStringWithShadow(ms, pause ? "En pause" : MOTS[type], 24, 4, 0xFFFFFFFF);
		String pc = part / 10 + " %";
		mc.fontRenderer.drawStringWithShadow(ms, pc, 126 - mc.fontRenderer.getStringWidth(pc), 4, c);
		AbstractGui.fill(ms, 24, 16, 126, 19, 0xFF202824);
		AbstractGui.fill(ms, 24, 16, 24 + 102 * part / 1000, 19, c);
		HudPlace.fin(ms);
	}

	@SubscribeEvent
	public static void monde(RenderWorldLastEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.world == null || mc.player == null)
			return;
		for (CompoundNBT d : signaux())
			if (mc.world.getDimensionKey().getLocation().toString().equals(d.getString("monde")))
				contours(e, mc, d);
	}

	private static void contours(RenderWorldLastEvent e, Minecraft mc, CompoundNBT d) {
		ListNBT filons = d.getList("filons", 10);
		boolean zone = d.contains("mission")
				&& (mc.player.getHeldItemMainhand().getItem() instanceof Ligavox || mc.player.getHeldItemOffhand().getItem() instanceof Ligavox);
		if (filons.isEmpty() && !zone)
			return;
		MatrixStack ms = e.getMatrixStack();
		Vector3d cam = mc.gameRenderer.getActiveRenderInfo().getProjectedView();
		ms.push();
		ms.translate(-cam.x, -cam.y, -cam.z);
		RenderSystem.disableTexture();
		RenderSystem.disableDepthTest();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.lineWidth(2F);
		BufferBuilder b = Tessellator.getInstance().getBuffer();
		b.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
		Matrix4f m = ms.getLast().getMatrix();
		for (int i = 0; i < filons.size(); i++) {
			CompoundNBT f = filons.getCompound(i);
			BlockPos p = BlockPos.fromLong(f.getLong("a")), q = BlockPos.fromLong(f.getLong("b"));
			if (mc.player.getDistanceSq(Vector3d.copyCentered(p)) < 24 * 24)
				boite(b, m, p, q, f.getInt("c"), 220);
		}
		if (zone) {
			CompoundNBT z = d.getCompound("mission");
			boite(b, m, BlockPos.fromLong(z.getLong("a")), BlockPos.fromLong(z.getLong("b")), 0x4FD0B0, 160);
		}
		Tessellator.getInstance().draw();
		RenderSystem.lineWidth(1F);
		RenderSystem.enableDepthTest();
		RenderSystem.enableTexture();
		RenderSystem.disableBlend();
		ms.pop();
	}

	private static void boite(BufferBuilder b, Matrix4f m, BlockPos p, BlockPos q, int c, int alpha) {
		float[] x = {p.getX() - 0.01F, q.getX() + 1.01F}, y = {p.getY() - 0.01F, q.getY() + 1.01F}, z = {p.getZ() - 0.01F, q.getZ() + 1.01F};
		for (int i = 0; i < 2; i++)
			for (int j = 0; j < 2; j++) {
				trait(b, m, x[0], y[i], z[j], x[1], y[i], z[j], c, alpha);
				trait(b, m, x[i], y[0], z[j], x[i], y[1], z[j], c, alpha);
				trait(b, m, x[i], y[j], z[0], x[i], y[j], z[1], c, alpha);
			}
	}

	private static void trait(BufferBuilder b, Matrix4f m, float x, float y, float z, float x2, float y2, float z2, int c, int alpha) {
		b.pos(m, x, y, z).color(c >> 16 & 255, c >> 8 & 255, c & 255, alpha).endVertex();
		b.pos(m, x2, y2, z2).color(c >> 16 & 255, c >> 8 & 255, c & 255, alpha).endVertex();
	}
}
