package net.mcreator.lemopemod.magie.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.util.InputMappings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.magie.Sort;
import net.mcreator.lemopemod.magie.MagieReseau;
import net.mcreator.lemopemod.magie.MagieObjets;
import net.mcreator.lemopemod.magie.Element;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Côté joueur : les touches (maintenir Z = roue des sorts, C = lancer le sort choisi), ce que le joueur sait (reçu du serveur),
 * le vol plané des Ailes du vent, les minerais vus à travers les murs, et le ciel noir de l'Éclipse.
 */
@OnlyIn(Dist.CLIENT)
public final class MagieClient {
	public static KeyBinding toucheRoue, toucheLancer, toucheSuivant, touchePrecedent;
	public static MagieReseau.Etat etat = new MagieReseau.Etat();
	private static long[] reperes = new long[0];
	private static int reperesReste, cielReste;
	private static boolean roueAvant, lancerAvant, demande;

	private MagieClient() {
	}

	public static void init() {
		EssaiVisuel.init();
		java.util.Arrays.fill(etat.roue, -1);
		toucheRoue = new KeyBinding("key.lemopemodv2.roue_magie", GLFW.GLFW_KEY_Z, "key.categories.lemope");
		toucheLancer = new KeyBinding("key.lemopemodv2.lancer_sort", GLFW.GLFW_KEY_C, "key.categories.lemope");
		ClientRegistry.registerKeyBinding(toucheRoue);
		ClientRegistry.registerKeyBinding(toucheLancer);
		toucheSuivant = new KeyBinding("key.lemopemodv2.sort_suivant", GLFW.GLFW_KEY_V, "key.categories.lemope");
		touchePrecedent = new KeyBinding("key.lemopemodv2.sort_precedent", GLFW.GLFW_KEY_X, "key.categories.lemope");
		ClientRegistry.registerKeyBinding(toucheSuivant);
		ClientRegistry.registerKeyBinding(touchePrecedent);
		MinecraftForge.EVENT_BUS.register(MagieClient.class);
		RenderingRegistry.registerEntityRenderingHandler(MagieObjets.sortType, SortRendu::new);
	}

	public static void recevoir(MagieReseau.Etat e) {
		etat = e;
	}

	public static boolean connait(Sort s) {
		return s != null && etat.appris[s.ordinal()] != 0;
	}

	public static boolean ecole(Element e) {
		return (etat.ecoles & (1 << e.ordinal())) != 0;
	}

	public static float reduction(Element e) {
		return Math.min(0.35F, etat.maitrise[e.ordinal()] + etat.peuple[e.ordinal()] + (etat.coeur == e.ordinal() ? 0.1F : 0F));
	}

	public static int cout(Sort s) {
		return Math.max(1, Math.round(s.mana * (1 - reduction(s.element))));
	}

	public static Sort actif() {
		return Sort.de(etat.roue[Math.floorMod(etat.actif, etat.roue.length)]);
	}

	public static void ouvrirGrimoire(int element) {
		Minecraft.getInstance().displayGuiScreen(new GrimoireScreen(element));
	}

	public static void reperes(long[] pos, int duree) {
		reperes = pos;
		reperesReste = duree;
	}

	public static void ciel(int duree) {
		cielReste = duree;
	}

	private static int secousseReste, secousseDuree;
	private static float secousseForce;

	public static void secousse(int duree, float force) {
		if (secousseReste <= 0 || force >= secousseForce) {
			secousseReste = duree;
			secousseDuree = duree;
			secousseForce = force;
		}
	}

	/** La caméra tremble un moment (séisme, météore, titan...). */
	@SubscribeEvent
	public static void onCamera(EntityViewRenderEvent.CameraSetup e) {
		if (secousseReste <= 0)
			return;
		float t = (float) (secousseReste - e.getRenderPartialTicks());
		float k = secousseForce * Math.max(0F, t / secousseDuree);
		double temps = (Minecraft.getInstance().world != null ? Minecraft.getInstance().world.getGameTime() : 0) + e.getRenderPartialTicks();
		e.setPitch(e.getPitch() + (float) Math.sin(temps * 2.1) * 2.2F * k);
		e.setYaw(e.getYaw() + (float) Math.sin(temps * 1.7 + 1) * 1.6F * k);
		e.setRoll(e.getRoll() + (float) Math.sin(temps * 2.9 + 2) * 1.8F * k);
	}

	private static void changer(int sens) {
		int n = etat.roue.length;
		for (int k = 1; k <= n; k++) {
			int i = Math.floorMod(etat.actif + sens * k, n);
			if (etat.roue[i] >= 0) {
				etat.actif = i;
				MagieReseau.envoyer(MagieReseau.Action.CHOISIR, i, 0);
				return;
			}
		}
	}

	private static boolean bas(KeyBinding k) {
		return k != null && !k.isInvalid() && InputMappings.isKeyDown(Minecraft.getInstance().getMainWindow().getHandle(), k.getKey().getKeyCode());
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		if (secousseReste > 0)
			secousseReste--;
		Minecraft mc = Minecraft.getInstance();
		ClientPlayerEntity p = mc.player;
		if (p == null) {
			demande = false;
			return;
		}
		if (!demande) {
			demande = true;
			MagieReseau.envoyer(MagieReseau.Action.DEMANDE, 0, 0);
		}
		for (int i = 0; i < etat.recharges.length; i++)
			if (etat.recharges[i] > 0)
				etat.recharges[i]--;
		if (reperesReste > 0)
			reperesReste--;
		if (cielReste > 0)
			cielReste--;
		boolean roue = bas(toucheRoue), lancer = bas(toucheLancer);
		while (toucheRoue != null && toucheRoue.isPressed()) {
		}
		while (toucheLancer != null && toucheLancer.isPressed()) {
		}
		if (mc.currentScreen == null && etat.ecoles != 0) {
			if (roue && !roueAvant)
				mc.displayGuiScreen(new RoueMagieScreen());
			else if (lancer && !lancerAvant)
				MagieReseau.envoyer(MagieReseau.Action.LANCER, 0, 0);
		}
		// changer de sort sans ouvrir la roue : la case remplie suivante (ou précédente)
		while (toucheSuivant != null && toucheSuivant.isPressed())
			if (mc.currentScreen == null && etat.ecoles != 0)
				changer(1);
		while (touchePrecedent != null && touchePrecedent.isPressed())
			if (mc.currentScreen == null && etat.ecoles != 0)
				changer(-1);
		roueAvant = roue;
		lancerAvant = lancer;
		// Ailes du vent : vol plané vers où l'on regarde
		if (etat.ailes > 0) {
			etat.ailes--;
			if (!p.isOnGround() && !p.abilities.isFlying && !p.isInWater() && !p.isSneaking()) {
				Vector3d l = p.getLookVec(), m = p.getMotion();
				Vector3d n = m.add(l.x * 0.05, 0, l.z * 0.05);
				double h = Math.sqrt(n.x * n.x + n.z * n.z);
				if (h > 1.1)
					n = new Vector3d(n.x / h * 1.1, n.y, n.z / h * 1.1);
				double y = Math.max(n.y, l.y < -0.5 ? -0.6 : -0.12);
				if (mc.gameSettings.keyBindJump.isKeyDown())
					y = Math.max(y, 0.12);
				p.setMotion(n.x, y, n.z);
				p.fallDistance = 0;
			}
		}
	}

	/** Sens de la pierre : les minerais brillent à travers les murs. */
	@SubscribeEvent
	public static void onMonde(RenderWorldLastEvent e) {
		if (reperesReste <= 0 || reperes.length == 0)
			return;
		Minecraft mc = Minecraft.getInstance();
		MatrixStack ms = e.getMatrixStack();
		Vector3d cam = mc.gameRenderer.getActiveRenderInfo().getProjectedView();
		// on efface la profondeur : les cadres se voient à travers la roche (la main est dessinée après, elle aussi efface)
		RenderSystem.clear(256, Minecraft.IS_RUNNING_ON_MAC);
		IRenderTypeBuffer.Impl buf = mc.getRenderTypeBuffers().getBufferSource();
		IVertexBuilder vb = buf.getBuffer(RenderType.getLines());
		ms.push();
		ms.translate(-cam.x, -cam.y, -cam.z);
		float a = Math.min(1F, reperesReste / 40F);
		for (long l : reperes) {
			BlockPos b = BlockPos.fromLong(l);
			if (mc.world.isAirBlock(b))
				continue;
			float[] c = couleurMinerai(mc.world.getBlockState(b).getBlock().getRegistryName());
			WorldRenderer.drawBoundingBox(ms, vb, b.getX() + 0.02, b.getY() + 0.02, b.getZ() + 0.02, b.getX() + 0.98, b.getY() + 0.98, b.getZ() + 0.98, c[0],
					c[1], c[2], a);
		}
		ms.pop();
		buf.finish(RenderType.getLines());
	}

	private static float[] couleurMinerai(net.minecraft.util.ResourceLocation n) {
		String p = n == null ? "" : n.getPath();
		if (p.contains("diamond"))
			return new float[]{0.3F, 1F, 1F};
		if (p.contains("emerald"))
			return new float[]{0.2F, 1F, 0.3F};
		if (p.contains("gold") || p.contains("or_"))
			return new float[]{1F, 0.85F, 0.1F};
		if (p.contains("iron") || p.contains("fer"))
			return new float[]{0.9F, 0.7F, 0.55F};
		if (p.contains("redstone"))
			return new float[]{1F, 0.1F, 0.1F};
		if (p.contains("lapis"))
			return new float[]{0.2F, 0.3F, 1F};
		if (p.contains("coal") || p.contains("charbon"))
			return new float[]{0.35F, 0.35F, 0.35F};
		if (p.contains("debris"))
			return new float[]{0.6F, 0.35F, 0.25F};
		return new float[]{1F, 0.5F, 1F};
	}

	/** Éclipse : le monde s'assombrit autour du lanceur. */
	@SubscribeEvent
	public static void onBrouillard(EntityViewRenderEvent.FogColors e) {
		if (cielReste <= 0)
			return;
		float k = 1F - 0.85F * Math.min(1F, Math.min(cielReste, 1200 - Math.min(1200, cielReste) + 20) / 20F);
		e.setRed(e.getRed() * k + 0.05F * (1 - k));
		e.setGreen(e.getGreen() * k);
		e.setBlue(e.getBlue() * k + 0.08F * (1 - k));
	}

	@SubscribeEvent
	public static void onEcran(RenderGameOverlayEvent.Pre e) {
		// une roue est ouverte : la vie, la barre d'objets et le reste s'effacent pour qu'on puisse la lire
		net.minecraft.client.gui.screen.Screen ouvert = Minecraft.getInstance().currentScreen;
		if (e.getType() == RenderGameOverlayEvent.ElementType.ALL
				&& (ouvert instanceof RoueMagieScreen || ouvert instanceof net.mcreator.lemopemod.sort.client.RoueSortsScreen
						|| ouvert instanceof net.mcreator.lemopemod.batisseur.client.RoueArchitecte)) {
			e.setCanceled(true);
			return;
		}
		if (cielReste <= 0 || e.getType() != RenderGameOverlayEvent.ElementType.ALL)
			return;
		int a = (int) (110 * Math.min(1F, cielReste / 20F));
		AbstractGui.fill(e.getMatrixStack(), 0, 0, e.getWindow().getScaledWidth(), e.getWindow().getScaledHeight(), (a << 24) | 0x0A0014);
	}
}
