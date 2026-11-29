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

import net.mcreator.lemopemod.entity.DragonroyalmontureEntity;
import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;

/** Touche R : ton dragon crache son souffle d'ames quand tu le montes. */
@Lemopemodv2ModElements.ModElement.Tag
public class DragonSouffleTouche extends Lemopemodv2ModElements.ModElement {
	@OnlyIn(Dist.CLIENT)
	private KeyBinding touche;

	public DragonSouffleTouche(Lemopemodv2ModElements instance) {
		super(instance, 1142);
		elements.addNetworkMessage(Souffle.class, Souffle::encode, Souffle::new, Souffle::handle);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void initElements() {
		touche = new KeyBinding("key.lemopemodv2.souffle_dragon", GLFW.GLFW_KEY_R, "key.categories.lemope");
		ClientRegistry.registerKeyBinding(touche);
		MinecraftForge.EVENT_BUS.register(this);
	}

	@SubscribeEvent
	@OnlyIn(Dist.CLIENT)
	public void onKeyInput(InputEvent.KeyInputEvent event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.currentScreen == null && mc.player != null && event.getAction() == GLFW.GLFW_PRESS && event.getKey() == touche.getKey().getKeyCode()
				&& mc.player.getRidingEntity() instanceof DragonroyalmontureEntity.Monture)
			Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Souffle());
	}

	public static class Souffle {
		public Souffle() {
		}

		public Souffle(PacketBuffer buf) {
		}

		public static void encode(Souffle m, PacketBuffer buf) {
		}

		public static void handle(Souffle m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p != null && p.getRidingEntity() instanceof DragonroyalmontureEntity.Monture) {
					DragonroyalmontureEntity.Monture d = (DragonroyalmontureEntity.Monture) p.getRidingEntity();
					if (d.isOwner(p))
						d.souffler();
				}
			});
			c.setPacketHandled(true);
		}
	}
}
