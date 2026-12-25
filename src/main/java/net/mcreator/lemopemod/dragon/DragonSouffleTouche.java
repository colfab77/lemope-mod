package net.mcreator.lemopemod.dragon;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.papillon.PapillonPouvoirs;
import net.mcreator.lemopemod.entity.DragonroyalmontureEntity;
import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;

/**
 * Quand tu montes ton dragon : clic gauche = morsure, clic droit (ou R) = souffle d'ames.
 * Sur un tigre aux ailes de feu : R = souffle de feu.
 * Sur un papillon geant : R = pouvoir de son espece (voir PapillonPouvoirs).
 */
@Lemopemodv2ModElements.ModElement.Tag
public class DragonSouffleTouche extends Lemopemodv2ModElements.ModElement {
	@OnlyIn(Dist.CLIENT)
	private KeyBinding touche;
	private KeyBinding capacite;

	public DragonSouffleTouche(Lemopemodv2ModElements instance) {
		super(instance, 1142);
		elements.addNetworkMessage(Souffle.class, Souffle::encode, Souffle::new, Souffle::handle);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		touche = new KeyBinding("key.lemopemodv2.souffle_dragon", GLFW.GLFW_KEY_R, "key.categories.lemope");
		ClientRegistry.registerKeyBinding(touche);
		capacite = new KeyBinding("key.lemopemodv2.capacite_dragon", GLFW.GLFW_KEY_V, "key.categories.lemope");
		ClientRegistry.registerKeyBinding(capacite);
		MinecraftForge.EVENT_BUS.register(this);
	}

	@SubscribeEvent
	@OnlyIn(Dist.CLIENT)
	public void onKeyInput(InputEvent.KeyInputEvent event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.currentScreen == null && mc.player != null && event.getAction() == GLFW.GLFW_PRESS && capacite != null
				&& event.getKey() == capacite.getKey().getKeyCode() && (mc.player.getRidingEntity() instanceof net.mcreator.lemopemod.legendes.DragonLegendaire
						|| mc.player.getRidingEntity() instanceof net.mcreator.lemopemod.serpent.GrandSerpentEntity)) {
			Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Souffle(4));
			return;
		}
		// a pied, un dragonnet sur l'epaule : la meme touche le fait redescendre
		if (mc.currentScreen == null && mc.player != null && event.getAction() == GLFW.GLFW_PRESS && capacite != null
				&& event.getKey() == capacite.getKey().getKeyCode() && net.mcreator.lemopemod.legendes.Dragonnet.surEpauleDe(mc.player) != null) {
			Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Souffle(5));
			return;
		}
		if (mc.currentScreen == null && mc.player != null && event.getAction() == GLFW.GLFW_PRESS && event.getKey() == touche.getKey().getKeyCode()) {
			if (mc.player.getRidingEntity() instanceof DragonroyalmontureEntity.Monture
					|| mc.player.getRidingEntity() instanceof net.mcreator.lemopemod.legendes.DragonLegendaire
					|| mc.player.getRidingEntity() instanceof net.mcreator.lemopemod.serpent.GrandSerpentEntity
					|| mc.player.getRidingEntity() instanceof net.mcreator.lemopemod.panda.TigreFeu)
				Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Souffle(1));
			else if (mc.player.getRidingEntity() != null && PapillonPouvoirs.espece(mc.player.getRidingEntity()) != null)
				Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Souffle(9)); // pouvoir du papillon geant
		}
	}

	@SubscribeEvent
	@OnlyIn(Dist.CLIENT)
	public void onClick(InputEvent.ClickInputEvent event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !(mc.player.getRidingEntity() instanceof DragonroyalmontureEntity.Monture
				|| mc.player.getRidingEntity() instanceof net.mcreator.lemopemod.legendes.DragonLegendaire
				|| mc.player.getRidingEntity() instanceof net.mcreator.lemopemod.serpent.GrandSerpentEntity))
			return;
		if (event.isAttack()) {
			Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Souffle(0));
		} else if (event.isUseItem()) {
			Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Souffle(1));
		} else {
			return;
		}
		event.setSwingHand(false);
		event.setCanceled(true);
	}

	public static class Souffle {
		final int type; // 0 morsure, 1 souffle, 2 s'envole, 3 se pose, 4 capacite, 5 le dragonnet descend de l'epaule, 9 pouvoir du papillon

		public Souffle(int type) {
			this.type = type;
		}

		public Souffle(PacketBuffer buf) {
			this.type = buf.readByte();
		}

		public static void encode(Souffle m, PacketBuffer buf) {
			buf.writeByte(m.type);
		}

		public static void handle(Souffle m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (m.type == 9 && p != null && p.getRidingEntity() instanceof net.minecraft.entity.LivingEntity) {
					PapillonPouvoirs.pouvoir(p, (net.minecraft.entity.LivingEntity) p.getRidingEntity());
					return;
				}
				if (m.type == 5) {
					net.mcreator.lemopemod.legendes.Dragonnet petit = p == null ? null : net.mcreator.lemopemod.legendes.Dragonnet.surEpauleDe(p);
					if (petit != null)
						petit.descendre();
					return;
				}
				if (p != null && p.getRidingEntity() instanceof net.mcreator.lemopemod.serpent.GrandSerpentEntity) {
					net.mcreator.lemopemod.serpent.GrandSerpentEntity g = (net.mcreator.lemopemod.serpent.GrandSerpentEntity) p.getRidingEntity();
					if (g.isOwner(p)) {
						if (m.type == 0)
							g.mordreMonte();
						else if (m.type == 1)
							g.pouvoirMonte();
						else if (m.type == 4)
							g.capaciteMonte(p);
					}
					return;
				}
				if (p != null && p.getRidingEntity() instanceof net.mcreator.lemopemod.legendes.DragonLegendaire) {
					net.mcreator.lemopemod.legendes.DragonLegendaire d = (net.mcreator.lemopemod.legendes.DragonLegendaire) p.getRidingEntity();
					if (d.isOwner(p)) {
						if (m.type == 0)
							d.mordre();
						else if (m.type == 1)
							d.souffler();
						else if (m.type == 4)
							d.capacite(p);
						else
							d.setVole(m.type == 2);
					}
					return;
				}
				if (p != null && p.getRidingEntity() instanceof net.mcreator.lemopemod.panda.TigreFeu) {
					net.mcreator.lemopemod.panda.TigreFeu t = (net.mcreator.lemopemod.panda.TigreFeu) p.getRidingEntity();
					if (m.type == 1 && t.isOwner(p))
						t.souffler();
					return;
				}
				if (p != null && p.getRidingEntity() instanceof DragonroyalmontureEntity.Monture) {
					DragonroyalmontureEntity.Monture d = (DragonroyalmontureEntity.Monture) p.getRidingEntity();
					if (d.isOwner(p)) {
						if (m.type == 0)
							d.mordre();
						else if (m.type == 1)
							d.souffler();
						else
							d.setVole(m.type == 2);
					}
				}
			});
			c.setPacketHandled(true);
		}
	}
}
