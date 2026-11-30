package net.mcreator.lemopemod.dragon;

import net.minecraftforge.fml.network.NetworkEvent;

import net.minecraft.network.PacketBuffer;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.DragonroyalmontureEntity;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import java.util.function.Supplier;

/** Ordres donnes au dragon depuis le menu du Baton du Dompteur. */
@Lemopemodv2ModElements.ModElement.Tag
public class DragonOrdres extends Lemopemodv2ModElements.ModElement {
	/** 0..3 = deplacement, 10..13 = combat, 20 = viens ici. */
	public static final int RAPPEL = 20;

	public DragonOrdres(Lemopemodv2ModElements instance) {
		super(instance, 1146);
		elements.addNetworkMessage(Ordre.class, Ordre::encode, Ordre::new, Ordre::handle);
	}

	public static class Ordre {
		final int dragon;
		final int action;

		public Ordre(int dragon, int action) {
			this.dragon = dragon;
			this.action = action;
		}

		public Ordre(PacketBuffer buf) {
			this.dragon = buf.readVarInt();
			this.action = buf.readByte();
		}

		public static void encode(Ordre m, PacketBuffer buf) {
			buf.writeVarInt(m.dragon);
			buf.writeByte(m.action);
		}

		public static void handle(Ordre m, Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				ServerPlayerEntity p = c.getSender();
				if (p == null)
					return;
				Entity e = p.world.getEntityByID(m.dragon);
				if (e instanceof DragonroyalmontureEntity.Monture && ((DragonroyalmontureEntity.Monture) e).isOwner(p)
						&& e.getDistanceSq(p) < 256 * 256)
					((DragonroyalmontureEntity.Monture) e).ordre(p, m.action);
				else if (e instanceof FamilierGerable && ((FamilierGerable) e).estMaitre(p) && e.getDistanceSq(p) < 256 * 256)
					((FamilierGerable) e).ordre(p, m.action);
			});
			c.setPacketHandled(true);
		}
	}
}
