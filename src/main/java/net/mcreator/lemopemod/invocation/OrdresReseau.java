package net.mcreator.lemopemod.invocation;

import net.minecraftforge.fml.network.NetworkEvent;

import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2ModElements;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;

/** Le joueur choisit un ordre dans le menu d'un soldat : message joueur -> serveur. */
@Lemopemodv2ModElements.ModElement.Tag
public class OrdresReseau extends Lemopemodv2ModElements.ModElement {
	public OrdresReseau(Lemopemodv2ModElements instance) {
		super(instance, 4);
		elements.addNetworkMessage(Ordre.class, Ordre::encode, Ordre::new, Ordre::handle);
	}

	@Override
	@net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)
	public void clientLoad(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent event) {
		net.mcreator.lemopemod.invocation.client.GroupeScreen.enregistrer();
	}

	public static void envoyer(int entite, int mode) {
		Lemopemodv2Mod.PACKET_HANDLER.sendToServer(new Ordre(entite, mode));
	}

	public static class Ordre {
		final int entite, mode;

		public Ordre(int entite, int mode) {
			this.entite = entite;
			this.mode = mode;
		}

		public Ordre(PacketBuffer buf) {
			this.entite = buf.readVarInt();
			this.mode = buf.readVarInt();
		}

		public static void encode(Ordre m, PacketBuffer buf) {
			buf.writeVarInt(m.entite);
			buf.writeVarInt(m.mode);
		}

		public static void handle(Ordre m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p == null)
					return;
				Entity e = p.world.getEntityByID(m.entite);
				if (e != null)
					Invocations.ordonner(p, e, m.mode);
			});
			c.setPacketHandled(true);
		}
	}
}
