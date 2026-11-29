package net.mcreator.lemopemod.gui;

import net.minecraftforge.fml.DeferredWorkQueue;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.PacketBuffer;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.client.gui.ScreenManager;

import net.mcreator.lemopemod.ui.LemopeMenu;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/**
 * Pierre du temps : un cadran pour choisir precisement l'heure du monde.
 * Boutons : moments de la journee, +/- 1 heure, +/- 10 minutes. Le compteur de jours n'est jamais remis a zero
 * (avant : passer au matin ramenait le monde au jour 0).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class PierreDuTempsGui extends Lemopemodv2ModElements.ModElement {
	static ContainerType<Menu> containerType = null;

	/** Moments proposes : nom, heure (0-23999, 0 = 6 h du matin). */
	public static final String[] MOMENTS = {"Aube", "Matin", "Midi", "Après-midi", "Crépuscule", "Nuit", "Minuit", "Avant l'aube"};
	public static final int[] HEURES = {23000, 1000, 6000, 9000, 12000, 13500, 18000, 21000};
	public static final int BTN_PLUS_H = 20, BTN_MOINS_H = 21, BTN_PLUS_10 = 22, BTN_MOINS_10 = 23;

	public PierreDuTempsGui(Lemopemodv2ModElements instance) {
		super(instance, 9101);
		containerType = LemopeMenu.register("pierre_du_temps_menu", Menu::new);
	}

	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		DeferredWorkQueue.runLater(() -> ScreenManager.registerFactory(containerType, PierreDuTempsScreen::new));
	}

	public static void ouvrir(ServerPlayerEntity player) {
		LemopeMenu.open(player, new StringTextComponent("Pierre du temps"), player.getPosition(), Menu::new);
	}

	/** Heure affichable (0 = 6:00). */
	public static String heure(long dayTime) {
		long t = ((dayTime % 24000) + 24000) % 24000;
		int h = (int) ((t / 1000 + 6) % 24);
		int m = (int) ((t % 1000) * 60 / 1000);
		return String.format("%02d:%02d", h, m);
	}

	public static class Menu extends LemopeMenu {
		public Menu(int id, PlayerInventory inv, PacketBuffer extraData) {
			super(containerType, id, inv, extraData, 0, false);
		}

		@Override
		public void onButton(ServerPlayerEntity player, int b) {
			if (!(player.world instanceof ServerWorld))
				return;
			ServerWorld sw = (ServerWorld) player.world;
			long now = (sw.getServer().getWorld(net.minecraft.world.World.OVERWORLD) != null ? sw.getServer().getWorld(net.minecraft.world.World.OVERWORLD) : sw).getDayTime();
			long jour = Math.floorDiv(now, 24000L) * 24000L;
			long cible;
			if (b >= 0 && b < HEURES.length) {
				cible = jour + HEURES[b];
				if (cible <= now)
					cible += 24000; // on avance toujours vers ce moment, jamais en arriere
			} else if (b == BTN_PLUS_H)
				cible = now + 1000;
			else if (b == BTN_MOINS_H)
				cible = Math.max(0, now - 1000);
			else if (b == BTN_PLUS_10)
				cible = now + 167;
			else if (b == BTN_MOINS_10)
				cible = Math.max(0, now - 167);
			else
				return;
			ServerWorld monde = sw.getServer().getWorld(net.minecraft.world.World.OVERWORLD);
			(monde != null ? monde : sw).setDayTime(cible);
			BlockPos p = player.getPosition();
			sw.spawnParticle(ParticleTypes.END_ROD, p.getX() + 0.5, p.getY() + 1.5, p.getZ() + 0.5, 20, 0.6, 0.6, 0.6, 0.05);
			sw.playSound(null, p, SoundEvents.BLOCK_BELL_RESONATE, SoundCategory.PLAYERS, 0.5f, 1.5f);
		}
	}
}
