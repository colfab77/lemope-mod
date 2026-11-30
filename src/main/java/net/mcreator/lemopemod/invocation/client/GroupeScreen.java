package net.mcreator.lemopemod.invocation.client;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.Minecraft;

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
 * on coche celles qu'on veut et on leur donne le même ordre d'un coup.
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

	private final List<MobEntity> liste = new ArrayList<>();
	private final Set<Integer> choisis = new HashSet<>();
	private final List<Button> lignes = new ArrayList<>();

	public GroupeScreen() {
		super(new StringTextComponent("Tes invocations"));
		Minecraft mc = Minecraft.getInstance();
		for (Entity e : mc.world.getAllEntities())
			if (e instanceof MobEntity && e.isAlive() && Invocations.SOLDATS.contains(Invocations.id(e)) && e.getDistanceSq(mc.player) < 150 * 150
					&& Invocations.estMaitre(e, mc.player))
				liste.add((MobEntity) e);
		liste.sort((a, b) -> Integer.compare(a.getEntityId(), b.getEntityId()));
		for (MobEntity m : liste)
			choisis.add(m.getEntityId());
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private int haut() {
		return this.height / 2 - 20 - Math.max(1, liste.size()) * 12;
	}

	@Override
	protected void init() {
		int x = this.width / 2;
		int y = haut();
		lignes.clear();
		for (int i = 0; i < liste.size(); i++) {
			final MobEntity m = liste.get(i);
			Button b = this.addButton(new Button(x - 150, y + 30 + i * 24, 300, 20, StringTextComponent.EMPTY, bt -> {
				if (!choisis.remove(m.getEntityId()))
					choisis.add(m.getEntityId());
				textes();
			}));
			lignes.add(b);
		}
		int ob = y + 34 + Math.max(1, liste.size()) * 24;
		this.addButton(new Button(x - 150, ob, 148, 20, new StringTextComponent("Tout choisir"), b -> {
			for (MobEntity m : liste)
				choisis.add(m.getEntityId());
			textes();
		}));
		this.addButton(new Button(x + 2, ob, 148, 20, new StringTextComponent("Aucun"), b -> {
			choisis.clear();
			textes();
		}));
		int n = Invocations.NOMS_SOLDAT.length;
		for (int i = 0; i < n; i++) {
			final int mode = i;
			int col = i % 3, lig = i / 3;
			this.addButton(new Button(x - 150 + col * 101, ob + 24 + lig * 24, 98, 20, new StringTextComponent(Invocations.NOMS_SOLDAT[i]), b -> ordre(mode)));
		}
		int bas = ob + 24 + 2 * 24;
		this.addButton(new Button(x - 150, bas, 98, 20, new StringTextComponent("Viens ici !"), b -> ordre(Invocations.RAPPEL)));
		this.addButton(new Button(x - 49, bas, 98, 20, new StringTextComponent(TextFormatting.RED + "Renvoyer"), b -> {
			ordre(Invocations.RENVOYER);
			this.closeScreen();
		}));
		this.addButton(new Button(x + 52, bas, 98, 20, new StringTextComponent("Fermer"), b -> this.closeScreen()));
		textes();
	}

	private void ordre(int mode) {
		for (MobEntity m : liste)
			if (choisis.contains(m.getEntityId())) {
				OrdresReseau.envoyer(m.getEntityId(), mode);
				if (mode >= 0 && mode < Invocations.NOMS_SOLDAT.length)
					m.getPersistentData().putInt(Invocations.MODE, mode);
			}
	}

	private void textes() {
		for (int i = 0; i < lignes.size(); i++) {
			MobEntity m = liste.get(i);
			String nom = m.getDisplayName().getString();
			lignes.get(i).setMessage(new StringTextComponent((choisis.contains(m.getEntityId()) ? TextFormatting.GREEN + "[x] " : TextFormatting.GRAY + "[ ] ")
					+ TextFormatting.WHITE + nom + TextFormatting.RED + "  " + (int) Math.ceil(m.getHealth()) + "/" + (int) m.getMaxHealth()));
		}
	}

	@Override
	public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
		this.renderBackground(ms);
		int x = this.width / 2;
		int y = haut();
		drawCenteredString(ms, this.font, TextFormatting.GOLD + "Tes invocations (" + liste.size() + " / " + Invocations.LIMITE + ")", x, y + 4, 0xFFFFFF);
		drawCenteredString(ms, this.font, TextFormatting.GRAY + "Coche celles qui doivent obéir, puis choisis l'ordre.", x, y + 16, 0xFFFFFF);
		if (liste.isEmpty())
			drawCenteredString(ms, this.font, TextFormatting.RED + "Aucune invocation à toi à proximité.", x, y + 42, 0xFFFFFF);
		super.render(ms, mouseX, mouseY, partialTicks);
	}

	@Override
	public void tick() {
		liste.removeIf(m -> !m.isAlive());
		textes();
	}
}
