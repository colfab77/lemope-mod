package net.mcreator.lemopemod.village.client;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.client.settings.PointOfView;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.village.Terrain;

/**
 * La camera de la vue du dessus : une entite invisible, seulement chez le joueur, qui remplace ses yeux.
 * Le joueur reste ou il est. Des que la fenetre se ferme (ou qu'on le frappe), il retrouve ses yeux.
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(value = Dist.CLIENT)
public final class VueDuDessus {
	private static final double FOV = 50;
	private static ArmorStandEntity camera;
	private static PointOfView vueAvant;
	private static net.minecraft.client.settings.CloudOption nuagesAvant;
	private static long dernier;

	/** Point regarde, distance, angle autour et inclinaison (90 = tout droit vers le bas). */
	static double fx, fy, fz, distance = 45;
	static float angle = 180, pente = 58;
	private static BlockPos centre = BlockPos.ZERO;
	private static int rayon;

	private VueDuDessus() {
	}

	static boolean active() {
		return camera != null;
	}

	static void ouvrir(BlockPos hotel, int r) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.world == null || mc.player == null)
			return;
		centre = hotel;
		rayon = r;
		if (camera == null) {
			fx = hotel.getX() + 0.5;
			fy = hotel.getY();
			fz = hotel.getZ() + 0.5;
			distance = Math.min(45, loin());
			angle = 180;
			pente = 58;
			vueAvant = mc.gameSettings.getPointOfView();
			mc.gameSettings.setPointOfView(PointOfView.FIRST_PERSON);
			nuagesAvant = mc.gameSettings.cloudOption;
			mc.gameSettings.cloudOption = net.minecraft.client.settings.CloudOption.OFF; // ils passeraient devant la cite
			camera = new ArmorStandEntity(mc.world, fx, fy, fz);
			camera.setInvisible(true);
		}
		dernier = System.nanoTime();
		placer();
		mc.setRenderViewEntity(camera);
	}

	static void fermer() {
		if (camera == null)
			return;
		camera = null;
		Minecraft mc = Minecraft.getInstance();
		if (nuagesAvant != null)
			mc.gameSettings.cloudOption = nuagesAvant;
		if (vueAvant != null)
			mc.gameSettings.setPointOfView(vueAvant);
		if (mc.player != null)
			mc.setRenderViewEntity(mc.player);
	}

	/** Le recul le plus grand : au-dela, le monde n'est plus dessine. */
	private static double loin() {
		return Math.max(35, Math.min(110, Minecraft.getInstance().gameSettings.renderDistanceChunks * 14));
	}

	static void zoomer(double pas) {
		distance = Math.max(14, Math.min(loin(), distance * Math.pow(0.88, pas)));
	}

	static void tourner(double dx, double dy) {
		angle += (float) (dx * 0.5);
		pente = Math.max(30, Math.min(89, pente + (float) (dy * 0.4)));
	}

	private static Vector3d devant() {
		double a = Math.toRadians(angle), p = Math.toRadians(pente);
		return new Vector3d(-Math.sin(a) * Math.cos(p), -Math.sin(p), Math.cos(a) * Math.cos(p));
	}

	private static Vector3d droite() {
		double a = Math.toRadians(angle);
		return new Vector3d(-Math.cos(a), 0, -Math.sin(a));
	}

	private static Vector3d haut() {
		double a = Math.toRadians(angle), p = Math.toRadians(pente);
		return new Vector3d(-Math.sin(a) * Math.sin(p), Math.cos(p), Math.cos(a) * Math.sin(p));
	}

	private static void placer() {
		Vector3d d = devant();
		double x = fx - d.x * distance, y = fy - d.y * distance - camera.getEyeHeight(), z = fz - d.z * distance;
		camera.setLocationAndAngles(x, y, z, angle, pente);
		camera.prevPosX = camera.lastTickPosX = x;
		camera.prevPosY = camera.lastTickPosY = y;
		camera.prevPosZ = camera.lastTickPosZ = z;
		camera.prevRotationYaw = camera.rotationYawHead = camera.prevRotationYawHead = angle;
		camera.prevRotationPitch = pente;
	}

	private static boolean touche(KeyBinding k) {
		return !((VueScreen) Minecraft.getInstance().currentScreen).ecrit() && !k.isInvalid() && k.getKey().getType() == InputMappings.Type.KEYSYM
				&& InputMappings.isKeyDown(Minecraft.getInstance().getMainWindow().getHandle(), k.getKey().getKeyCode());
	}

	/** Deplacement avec les touches de marche, a chaque image. */
	@SubscribeEvent
	public static void onImage(TickEvent.RenderTickEvent e) {
		if (e.phase != TickEvent.Phase.START || camera == null)
			return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.world == null || mc.player == null || camera.world != mc.world || !(mc.currentScreen instanceof VueScreen)) {
			fermer();
			return;
		}
		long t = System.nanoTime();
		double dt = Math.min(0.1, (t - dernier) / 1e9);
		dernier = t;
		double av = (touche(mc.gameSettings.keyBindForward) ? 1 : 0) - (touche(mc.gameSettings.keyBindBack) ? 1 : 0);
		double co = (touche(mc.gameSettings.keyBindRight) ? 1 : 0) - (touche(mc.gameSettings.keyBindLeft) ? 1 : 0);
		double v = distance * 0.9 * dt, a = Math.toRadians(angle);
		Vector3d d = droite();
		fx += (-Math.sin(a) * av + d.x * co) * v;
		fz += (Math.cos(a) * av + d.z * co) * v;
		int r = rayon + 6;
		fx = Math.max(centre.getX() - r, Math.min(centre.getX() + r, fx));
		fz = Math.max(centre.getZ() - r, Math.min(centre.getZ() + r, fz));
		BlockPos ici = new BlockPos(fx, 0, fz);
		if (mc.world.isBlockLoaded(ici)) {
			double sol = Terrain.sol(mc.world, ici.getX(), ici.getZ()) + 1;
			fy += (sol - fy) * Math.min(1, dt * 4);
		}
		placer();
		if (mc.getRenderViewEntity() != camera)
			mc.setRenderViewEntity(camera);
	}

	/** Le bloc du monde sous ce point de l'ecran (coordonnees de la fenetre), ou null. */
	static BlockPos sous(double mx, double my, int largeur, int hauteur) {
		Minecraft mc = Minecraft.getInstance();
		if (camera == null || mc.world == null)
			return null;
		double t = Math.tan(Math.toRadians(FOV) / 2), nx = (mx / largeur * 2 - 1) * t * largeur / hauteur, ny = (1 - my / hauteur * 2) * t;
		Vector3d dir = devant().add(droite().scale(nx)).add(haut().scale(ny)).normalize();
		Vector3d o = oeil();
		BlockRayTraceResult r = mc.world.rayTraceBlocks(
				new RayTraceContext(o, o.add(dir.scale(240)), RayTraceContext.BlockMode.OUTLINE, RayTraceContext.FluidMode.ANY, camera));
		return r.getType() == RayTraceResult.Type.MISS ? null : r.getPos();
	}

	private static Vector3d oeil() {
		return new Vector3d(camera.getPosX(), camera.getPosY() + camera.getEyeHeight(), camera.getPosZ());
	}

	/** Ou ce point du monde tombe sur l'ecran, ou null s'il est derriere. */
	static double[] ecran(double x, double y, double z, int largeur, int hauteur) {
		if (camera == null)
			return null;
		Vector3d v = new Vector3d(x, y, z).subtract(oeil());
		double p = v.dotProduct(devant());
		if (p < 1)
			return null;
		double t = Math.tan(Math.toRadians(FOV) / 2) * p;
		return new double[]{(v.dotProduct(droite()) / (t * largeur / hauteur) + 1) / 2 * largeur, (1 - v.dotProduct(haut()) / t) / 2 * hauteur};
	}

	// ---------------------------------------------------------------- le reste du jeu pendant la vue

	@SubscribeEvent
	public static void onTick(TickEvent.ClientTickEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (e.phase != TickEvent.Phase.END || camera == null)
			return;
		if (!(mc.currentScreen instanceof VueScreen))
			fermer();
		else if (mc.player != null && mc.player.hurtTime > 0)
			mc.displayGuiScreen(null); // on se fait frapper : retour dans son corps
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onFov(EntityViewRenderEvent.FOVModifier e) {
		if (camera != null)
			e.setFOV(FOV);
	}

	@SubscribeEvent
	public static void onMain(RenderHandEvent e) {
		if (camera != null)
			e.setCanceled(true);
	}

	@SubscribeEvent
	public static void onHud(RenderGameOverlayEvent.Pre e) {
		if (camera != null && e.getType() == RenderGameOverlayEvent.ElementType.ALL)
			e.setCanceled(true);
	}

	@SubscribeEvent
	public static void onMonde(RenderWorldLastEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (camera != null && mc.currentScreen instanceof VueScreen)
			((VueScreen) mc.currentScreen).dessinerMonde(e.getMatrixStack(), mc.gameRenderer.getActiveRenderInfo().getProjectedView());
	}
}
