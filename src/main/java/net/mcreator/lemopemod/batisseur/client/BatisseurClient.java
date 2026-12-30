package net.mcreator.lemopemod.batisseur.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.Direction;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.block.BlockState;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.HudPlace;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.batisseur.Baguette;
import net.mcreator.lemopemod.batisseur.Batisseur;
import net.mcreator.lemopemod.batisseur.Architecte;

import java.util.List;
import java.util.Collections;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

/** Cote joueur : les clics, la molette et la touche N des outils de construction, et tout ce qu'on voit avant de cliquer. */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = "lemopemodv2", value = Dist.CLIENT)
public final class BatisseurClient {
	private static final double PORTEE = 120;
	static KeyBinding roue;
	private static KeyBinding annuler;
	/** Ce que la baguette va poser. */
	private static List<BlockPos> prevu = Collections.emptyList();
	/** Ce que le baton d'architecte vise, meme de loin. */
	private static BlockRayTraceResult vise;
	private static int repos;

	private BatisseurClient() {
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class Enregistrement {
		@SubscribeEvent
		public static void client(FMLClientSetupEvent event) {
			annuler = new KeyBinding("key.lemopemodv2.batisseur_annuler", GLFW.GLFW_KEY_N, "key.categories.lemope");
			ClientRegistry.registerKeyBinding(annuler);
			roue = new KeyBinding("key.lemopemodv2.batisseur_roue", GLFW.GLFW_KEY_LEFT_ALT, "key.categories.lemope");
			ClientRegistry.registerKeyBinding(roue);
		}
	}

	static ItemStack tenu() {
		PlayerEntity p = Minecraft.getInstance().player;
		return p == null ? ItemStack.EMPTY : p.getHeldItemMainhand();
	}

	private static boolean architecte(PlayerEntity p) {
		return p != null && !p.isSpectator() && p.getHeldItemMainhand().getItem() instanceof Architecte;
	}

	private static BlockRayTraceResult viser(PlayerEntity p) {
		Vector3d oeil = p.getEyePosition(1F), v = p.getLook(1F);
		BlockRayTraceResult r = p.world.rayTraceBlocks(new RayTraceContext(oeil, oeil.add(v.x * PORTEE, v.y * PORTEE, v.z * PORTEE),
				RayTraceContext.BlockMode.OUTLINE, RayTraceContext.FluidMode.NONE, p));
		return r.getType() == RayTraceResult.Type.BLOCK ? r : null;
	}

	@SubscribeEvent
	public static void clic(InputEvent.ClickInputEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (!architecte(mc.player) || mc.world == null)
			return;
		e.setSwingHand(false);
		e.setCanceled(true);
		boolean accroupi = mc.player.isSneaking();
		if (e.isUseItem() && accroupi) {
			mc.displayGuiScreen(new ArchitecteScreen());
			return;
		}
		if (e.isAttack()) {
			// Minecraft repete le clic gauche a chaque tic tant qu'on appuie
			if (repos > 0)
				return;
			repos = 5;
			if (accroupi) {
				if (Architecte.outil(tenu()) == Architecte.SELECTION)
					Batisseur.demander(Batisseur.OUBLIER, 0);
				return;
			}
		}
		BlockRayTraceResult r = viser(mc.player);
		if (r == null)
			return;
		int code = e.isAttack() ? Batisseur.GAUCHE : e.isPickBlock() ? Batisseur.PIOCHER : Batisseur.DROIT;
		Batisseur.demander(code, r.getPos(), r.getFace(), Screen.hasControlDown() ? 2 : accroupi ? 1 : 0, "");
	}

	@SubscribeEvent
	public static void molette(InputEvent.MouseScrollEvent e) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !mc.player.isSneaking() || e.getScrollDelta() == 0)
			return;
		if (tenu().getItem() instanceof Baguette || architecte(mc.player)) {
			Batisseur.demander(Batisseur.MOLETTE, e.getScrollDelta() > 0 ? 1 : -1);
			e.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void tic(TickEvent.ClientTickEvent e) {
		if (e.phase != TickEvent.Phase.END || annuler == null)
			return;
		Minecraft mc = Minecraft.getInstance();
		if (repos > 0)
			repos--;
		boolean presse = false;
		while (annuler.isPressed())
			presse = true;
		boolean ouvrir = false;
		while (roue.isPressed())
			ouvrir = true;
		if (ouvrir && mc.currentScreen == null && architecte(mc.player))
			mc.displayGuiScreen(new RoueArchitecte());
		prevu = Collections.emptyList();
		vise = null;
		if (mc.player == null || mc.world == null)
			return;
		ItemStack s = tenu();
		boolean baguette = s.getItem() instanceof Baguette;
		if (presse && (baguette || architecte(mc.player)))
			Batisseur.demander(!baguette && mc.player.isSneaking() ? Batisseur.REFAIRE : Batisseur.ANNULER, 0);
		if (baguette && mc.player.isAllowEdit() && mc.objectMouseOver instanceof BlockRayTraceResult && mc.objectMouseOver.getType() == RayTraceResult.Type.BLOCK) {
			BlockRayTraceResult r = (BlockRayTraceResult) mc.objectMouseOver;
			prevu = Baguette.calculer(mc.player, s, r.getPos(), r.getFace());
		} else if (architecte(mc.player))
			vise = viser(mc.player);
	}

	@SubscribeEvent
	public static void depart(ClientPlayerNetworkEvent.LoggedOutEvent e) {
		Fantome.oublier();
	}

	// ------------------------------------------------------------ dans le monde

	@SubscribeEvent
	public static void monde(RenderWorldLastEvent e) {
		Minecraft mc = Minecraft.getInstance();
		boolean baton = architecte(mc.player);
		if (mc.world == null || prevu.isEmpty() && !baton)
			return;
		MatrixStack ms = e.getMatrixStack();
		Vector3d cam = mc.gameRenderer.getActiveRenderInfo().getProjectedView();
		IRenderTypeBuffer.Impl buf = mc.getRenderTypeBuffers().getBufferSource();
		ItemStack s = tenu();
		int outil = baton ? Architecte.outil(s) : 0;
		if (baton && outil == Architecte.COLLER && vise != null && Fantome.plan != null) {
			BlockPos c = Fantome.plan.coin(vise.getPos().offset(vise.getFace()));
			// quand on est dedans, le batiment boucherait la vue : la boite suffit
			if (!new AxisAlignedBB(c, c.add(Fantome.plan.sx, Fantome.plan.sy, Fantome.plan.sz)).grow(0.5).contains(cam)) {
				ms.push();
				ms.translate(c.getX() - cam.x, c.getY() - cam.y, c.getZ() - cam.z);
				Fantome.dessiner(ms);
				ms.pop();
			}
		}
		IVertexBuilder vb = buf.getBuffer(RenderType.getLines());
		ms.push();
		ms.translate(-cam.x, -cam.y, -cam.z);
		for (BlockPos q : prevu)
			boite(ms, vb, q, q, 0.004, 1F, 0.85F, 0.35F);
		if (baton) {
			BlockPos a = Architecte.coin(s, mc.world, "a"), b = Architecte.coin(s, mc.world, "b");
			if (a != null && b != null)
				boite(ms, vb, Architecte.min(a, b), Architecte.max(a, b), 0.02, 1F, 1F, 1F);
			if (a != null)
				boite(ms, vb, a, a, 0.03, 1F, 0.6F, 0.2F);
			if (b != null)
				boite(ms, vb, b, b, 0.04, 0.3F, 0.8F, 1F);
			if (vise != null)
				viseur(ms, vb, outil, Architecte.taille(s), vise);
		}
		ms.pop();
		buf.finish(RenderType.getLines());
	}

	private static void viseur(MatrixStack ms, IVertexBuilder vb, int outil, int r, BlockRayTraceResult v) {
		BlockPos p = v.getPos();
		if (outil == Architecte.COLLER) {
			if (Fantome.plan != null) {
				BlockPos c = Fantome.plan.coin(p.offset(v.getFace()));
				boite(ms, vb, c, c.add(Fantome.plan.sx - 1, Fantome.plan.sy - 1, Fantome.plan.sz - 1), 0.02, 0.4F, 1F, 0.6F);
			}
			return;
		}
		boite(ms, vb, p, p, 0.01, 1F, 0.95F, 0.5F);
		if (outil == Architecte.CUBE)
			boite(ms, vb, p.add(-r, -r, -r), p.add(r, r, r), 0.02, 1F, 0.95F, 0.5F);
		else if (outil != Architecte.SELECTION) {
			cercle(ms, vb, p, r + 0.5, Direction.Axis.Y);
			if (outil == Architecte.BOULE || outil == Architecte.PEINDRE) {
				cercle(ms, vb, p, r + 0.5, Direction.Axis.X);
				cercle(ms, vb, p, r + 0.5, Direction.Axis.Z);
			}
		}
	}

	private static void boite(MatrixStack ms, IVertexBuilder vb, BlockPos a, BlockPos b, double marge, float r, float v, float bl) {
		WorldRenderer.drawBoundingBox(ms, vb, a.getX() - marge, a.getY() - marge, a.getZ() - marge, b.getX() + 1 + marge, b.getY() + 1 + marge,
				b.getZ() + 1 + marge, r, v, bl, 0.9F);
	}

	private static void cercle(MatrixStack ms, IVertexBuilder vb, BlockPos c, double r, Direction.Axis axe) {
		Matrix4f m = ms.getLast().getMatrix();
		int n = 48;
		for (int i = 0; i < n; i++)
			for (int k = 0; k < 2; k++) {
				double t = (i + k) * 2 * Math.PI / n, u = Math.cos(t) * r, w = Math.sin(t) * r;
				double x = axe == Direction.Axis.X ? 0 : u, y = axe == Direction.Axis.Y ? 0.55 : axe == Direction.Axis.X ? u : w, z = axe == Direction.Axis.Z ? 0 : w;
				vb.pos(m, (float) (c.getX() + 0.5 + x), (float) (c.getY() + 0.5 + y), (float) (c.getZ() + 0.5 + z)).color(1F, 0.95F, 0.5F, 0.9F).endVertex();
			}
	}

	// ------------------------------------------------------------ a l'ecran

	@SubscribeEvent
	public static void hud(RenderGameOverlayEvent.Post e) {
		if (e.getType() != RenderGameOverlayEvent.ElementType.ALL)
			return;
		Minecraft mc = Minecraft.getInstance();
		ItemStack s = tenu();
		boolean baton = architecte(mc.player);
		if (mc.world == null || mc.gameSettings.hideGUI || mc.currentScreen instanceof RoueArchitecte || !baton && !(s.getItem() instanceof Baguette))
			return;
		MatrixStack ms = e.getMatrixStack();
		if (!HudPlace.debut(ms, HudPlace.OUTIL, e.getWindow().getScaledWidth(), e.getWindow().getScaledHeight()))
			return;
		FontRenderer f = mc.fontRenderer;
		Theme t = Theme.GUILDE;
		Decor.plaque(ms, 0, 0, HudPlace.OUTIL.w, baton ? HudPlace.OUTIL.h : 27, t.frame, t.bgTop, t.bgBottom);
		if (!baton) {
			f.drawStringWithShadow(ms, Baguette.MODES[Baguette.mode(s)], 6, 5, t.accent);
			f.drawStringWithShadow(ms, prevu.isEmpty() ? "Vise une surface" : prevu.size() + (prevu.size() > 1 ? " blocs à poser" : " bloc à poser"), 6, 15, t.text);
		} else {
			int o = Architecte.outil(s);
			BlockPos a = Architecte.coin(s, mc.world, "a"), b = Architecte.coin(s, mc.world, "b");
			String detail = "Taille " + Architecte.taille(s);
			if (o == Architecte.COLLER)
				detail = Fantome.plan == null ? "Rien de copié" : Fantome.plan.sx + " x " + Fantome.plan.sy + " x " + Fantome.plan.sz;
			else if (o == Architecte.SELECTION)
				detail = a == null || b == null ? "Choisis 2 coins" : (Math.abs(a.getX() - b.getX()) + 1) + " x " + (Math.abs(a.getY() - b.getY()) + 1) + " x "
						+ (Math.abs(a.getZ() - b.getZ()) + 1);
			f.drawStringWithShadow(ms, Architecte.OUTILS[o], 6, 5, t.accent);
			f.drawStringWithShadow(ms, detail, 6, 15, t.text);
			f.drawStringWithShadow(ms, Architecte.FILTRES[Architecte.filtre(s)], 64, 5, t.muted);
			palette(s, HudPlace.OUTIL.place(e.getWindow().getScaledWidth(), e.getWindow().getScaledHeight()));
		}
		HudPlace.fin(ms);
	}

	/** Les objets se dessinent sans la matrice du HUD : on leur donne la place et la taille a la main. */
	private static void palette(ItemStack s, int[] place) {
		com.mojang.blaze3d.systems.RenderSystem.pushMatrix();
		com.mojang.blaze3d.systems.RenderSystem.translatef(place[0], place[1], 0);
		float k = HudPlace.OUTIL.largeur() / (float) HudPlace.OUTIL.w;
		com.mojang.blaze3d.systems.RenderSystem.scalef(k, k, 1);
		int x = 5;
		for (BlockState b : Architecte.palette(s)) {
			Minecraft.getInstance().getItemRenderer().renderItemAndEffectIntoGUI(new ItemStack(b.getBlock()), x, 26);
			x += 18;
		}
		com.mojang.blaze3d.systems.RenderSystem.popMatrix();
	}
}
