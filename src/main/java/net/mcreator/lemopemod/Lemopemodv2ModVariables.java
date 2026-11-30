package net.mcreator.lemopemod;

import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Direction;
import net.minecraft.nbt.INBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.Minecraft;

import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import net.minecraft.world.storage.WorldSavedData;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.world.IServerWorld;
import net.minecraft.network.PacketBuffer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.ServerPlayerEntity;

import java.util.function.Supplier;

public class Lemopemodv2ModVariables {
	public Lemopemodv2ModVariables(Lemopemodv2ModElements elements) {
		elements.addNetworkMessage(WorldSavedDataSyncMessage.class, WorldSavedDataSyncMessage::buffer, WorldSavedDataSyncMessage::new,
				WorldSavedDataSyncMessage::handler);
		elements.addNetworkMessage(PlayerVariablesSyncMessage.class, PlayerVariablesSyncMessage::buffer, PlayerVariablesSyncMessage::new,
				PlayerVariablesSyncMessage::handler);
		FMLJavaModLoadingContext.get().getModEventBus().addListener(this::init);
	}

	private void init(FMLCommonSetupEvent event) {
		CapabilityManager.INSTANCE.register(PlayerVariables.class, new PlayerVariablesStorage(), PlayerVariables::new);
	}

	/** Variables propres a chaque joueur (anciennement partagees par tout le serveur). */
	public static PlayerVariables pv(Entity entity) {
		if (entity == null || PLAYER_VARIABLES_CAPABILITY == null)
			return new PlayerVariables();
		return entity.getCapability(PLAYER_VARIABLES_CAPABILITY, null).orElse(new PlayerVariables());
	}

	public static double MoveX = 0;
	public static double MoveZ = 0;
	public static double MoveY = 0;

	@SubscribeEvent
	public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
		if (!event.getPlayer().world.isRemote()) {
			WorldSavedData mapdata = MapVariables.get(event.getPlayer().world);
			WorldSavedData worlddata = WorldVariables.get(event.getPlayer().world);
			if (mapdata != null)
				Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity) event.getPlayer()),
						new WorldSavedDataSyncMessage(0, mapdata));
			if (worlddata != null)
				Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity) event.getPlayer()),
						new WorldSavedDataSyncMessage(1, worlddata));
		}
	}

	@SubscribeEvent
	public void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (!event.getPlayer().world.isRemote()) {
			WorldSavedData worlddata = WorldVariables.get(event.getPlayer().world);
			if (worlddata != null)
				Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity) event.getPlayer()),
						new WorldSavedDataSyncMessage(1, worlddata));
		}
	}

	public static class WorldVariables extends WorldSavedData {
		public static final String DATA_NAME = "lemopemodv2_worldvars";

		public WorldVariables() {
			super(DATA_NAME);
		}

		public WorldVariables(String s) {
			super(s);
		}

		@Override
		public void read(CompoundNBT nbt) {
		}

		@Override
		public CompoundNBT write(CompoundNBT nbt) {
			return nbt;
		}

		public void syncData(IWorld world) {
			this.markDirty();
			if (world instanceof World && !world.isRemote())
				Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.DIMENSION.with(((World) world)::getDimensionKey),
						new WorldSavedDataSyncMessage(1, this));
		}

		static WorldVariables clientSide = new WorldVariables();

		public static WorldVariables get(IWorld world) {
			if (world instanceof ServerWorld) {
				return ((ServerWorld) world).getSavedData().getOrCreate(WorldVariables::new, DATA_NAME);
			} else {
				return clientSide;
			}
		}
	}

	public static class MapVariables extends WorldSavedData {
		public static final String DATA_NAME = "lemopemodv2_mapvars";
		public boolean arcanium_mortem_portail_generation = false;
		public double timer_arcanium_mortem_portail = 0;
		public boolean mob_accroupi = false;

		public MapVariables() {
			super(DATA_NAME);
		}

		public MapVariables(String s) {
			super(s);
		}

		@Override
		public void read(CompoundNBT nbt) {
			arcanium_mortem_portail_generation = nbt.getBoolean("arcanium_mortem_portail_generation");
			timer_arcanium_mortem_portail = nbt.getDouble("timer_arcanium_mortem_portail");
			mob_accroupi = nbt.getBoolean("mob_accroupi");
		}

		@Override
		public CompoundNBT write(CompoundNBT nbt) {
			nbt.putBoolean("arcanium_mortem_portail_generation", arcanium_mortem_portail_generation);
			nbt.putDouble("timer_arcanium_mortem_portail", timer_arcanium_mortem_portail);
			nbt.putBoolean("mob_accroupi", mob_accroupi);
			return nbt;
		}

		public void syncData(IWorld world) {
			this.markDirty();
			if (world instanceof World && !world.isRemote())
				Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.ALL.noArg(), new WorldSavedDataSyncMessage(0, this));
		}

		static MapVariables clientSide = new MapVariables();

		public static MapVariables get(IWorld world) {
			if (world instanceof IServerWorld) {
				return ((IServerWorld) world).getWorld().getServer().getWorld(World.OVERWORLD).getSavedData().getOrCreate(MapVariables::new,
						DATA_NAME);
			} else {
				return clientSide;
			}
		}
	}

	public static class WorldSavedDataSyncMessage {
		public int type;
		public WorldSavedData data;

		public WorldSavedDataSyncMessage(PacketBuffer buffer) {
			this.type = buffer.readInt();
			this.data = this.type == 0 ? new MapVariables() : new WorldVariables();
			this.data.read(buffer.readCompoundTag());
		}

		public WorldSavedDataSyncMessage(int type, WorldSavedData data) {
			this.type = type;
			this.data = data;
		}

		public static void buffer(WorldSavedDataSyncMessage message, PacketBuffer buffer) {
			buffer.writeInt(message.type);
			buffer.writeCompoundTag(message.data.write(new CompoundNBT()));
		}

		public static void handler(WorldSavedDataSyncMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
			NetworkEvent.Context context = contextSupplier.get();
			context.enqueueWork(() -> {
				if (!context.getDirection().getReceptionSide().isServer()) {
					if (message.type == 0)
						MapVariables.clientSide = (MapVariables) message.data;
					else
						WorldVariables.clientSide = (WorldVariables) message.data;
				}
			});
			context.setPacketHandled(true);
		}
	}

	@CapabilityInject(PlayerVariables.class)
	public static Capability<PlayerVariables> PLAYER_VARIABLES_CAPABILITY = null;

	@SubscribeEvent
	public void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
		if (event.getObject() instanceof PlayerEntity && !(event.getObject() instanceof FakePlayer))
			event.addCapability(new ResourceLocation("lemopemodv2", "player_variables"), new PlayerVariablesProvider());
	}

	private static class PlayerVariablesProvider implements ICapabilitySerializable<INBT> {
		private final LazyOptional<PlayerVariables> instance = LazyOptional.of(PLAYER_VARIABLES_CAPABILITY::getDefaultInstance);

		@Override
		public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
			return cap == PLAYER_VARIABLES_CAPABILITY ? instance.cast() : LazyOptional.empty();
		}

		@Override
		public INBT serializeNBT() {
			return PLAYER_VARIABLES_CAPABILITY.getStorage().writeNBT(PLAYER_VARIABLES_CAPABILITY, this.instance.orElseThrow(RuntimeException::new), null);
		}

		@Override
		public void deserializeNBT(INBT nbt) {
			PLAYER_VARIABLES_CAPABILITY.getStorage().readNBT(PLAYER_VARIABLES_CAPABILITY, this.instance.orElseThrow(RuntimeException::new), null, nbt);
		}
	}

	private static class PlayerVariablesStorage implements Capability.IStorage<PlayerVariables> {
		@Override
		public INBT writeNBT(Capability<PlayerVariables> capability, PlayerVariables instance, Direction side) {
			CompoundNBT nbt = new CompoundNBT();
			nbt.putBoolean("afiliation_tortue", instance.afiliation_tortue);
			nbt.putBoolean("palier_prestige_tortue", instance.palier_prestige_tortue);
			nbt.putDouble("procahin_palier_prestige_tortue", instance.procahin_palier_prestige_tortue);
			nbt.putDouble("nv_tortue", instance.nv_tortue);
			nbt.putDouble("spawn_necomancien", instance.spawn_necomancien);
			nbt.putDouble("spawn_necomancien2", instance.spawn_necomancien2);
			nbt.putDouble("mana_necromancien", instance.mana_necromancien);
			nbt.putDouble("sacrifice_lance", instance.sacrifice_lance);
			nbt.putDouble("timer_table_tortue_recompence", instance.timer_table_tortue_recompence);
			nbt.putDouble("TickArmurePapillon", instance.TickArmurePapillon);
			return nbt;
		}

		@Override
		public void readNBT(Capability<PlayerVariables> capability, PlayerVariables instance, Direction side, INBT inbt) {
			CompoundNBT nbt = (CompoundNBT) inbt;
			instance.afiliation_tortue = nbt.getBoolean("afiliation_tortue");
			instance.palier_prestige_tortue = nbt.getBoolean("palier_prestige_tortue");
			instance.procahin_palier_prestige_tortue = nbt.getDouble("procahin_palier_prestige_tortue");
			instance.nv_tortue = nbt.getDouble("nv_tortue");
			instance.spawn_necomancien = nbt.getDouble("spawn_necomancien");
			instance.spawn_necomancien2 = nbt.getDouble("spawn_necomancien2");
			instance.mana_necromancien = nbt.getDouble("mana_necromancien");
			instance.sacrifice_lance = nbt.getDouble("sacrifice_lance");
			instance.timer_table_tortue_recompence = nbt.getDouble("timer_table_tortue_recompence");
			instance.TickArmurePapillon = nbt.getDouble("TickArmurePapillon");
		}
	}

	public static class PlayerVariables {
		public boolean afiliation_tortue = false;
		public boolean palier_prestige_tortue = false;
		public double procahin_palier_prestige_tortue = 0;
		public double nv_tortue = 0;
		public double spawn_necomancien = 0;
		public double spawn_necomancien2 = 0;
		public double mana_necromancien = 0;
		public double sacrifice_lance = 0;
		public double timer_table_tortue_recompence = 0;
		public double TickArmurePapillon = 0;

		public void syncPlayerVariables(Entity entity) {
			if (entity instanceof ServerPlayerEntity)
				Lemopemodv2Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity) entity), new PlayerVariablesSyncMessage(this));
		}
	}

	@SubscribeEvent
	public void onPlayerLoggedInSyncPlayerVariables(PlayerEvent.PlayerLoggedInEvent event) {
		if (!event.getPlayer().world.isRemote())
			pv(event.getPlayer()).syncPlayerVariables(event.getPlayer());
	}

	@SubscribeEvent
	public void onPlayerRespawnedSyncPlayerVariables(PlayerEvent.PlayerRespawnEvent event) {
		if (!event.getPlayer().world.isRemote())
			pv(event.getPlayer()).syncPlayerVariables(event.getPlayer());
	}

	@SubscribeEvent
	public void onPlayerChangedDimensionSyncPlayerVariables(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (!event.getPlayer().world.isRemote())
			pv(event.getPlayer()).syncPlayerVariables(event.getPlayer());
	}

	@SubscribeEvent
	public void clonePlayer(PlayerEvent.Clone event) {
		PlayerVariables original = pv(event.getOriginal());
		PlayerVariables clone = pv(event.getEntity());
			clone.afiliation_tortue = original.afiliation_tortue;
			clone.palier_prestige_tortue = original.palier_prestige_tortue;
			clone.procahin_palier_prestige_tortue = original.procahin_palier_prestige_tortue;
			clone.nv_tortue = original.nv_tortue;
			clone.spawn_necomancien = original.spawn_necomancien;
			clone.spawn_necomancien2 = original.spawn_necomancien2;
			clone.mana_necromancien = original.mana_necromancien;
			clone.sacrifice_lance = original.sacrifice_lance;
			clone.timer_table_tortue_recompence = original.timer_table_tortue_recompence;
			clone.TickArmurePapillon = original.TickArmurePapillon;
	}

	public static class PlayerVariablesSyncMessage {
		public PlayerVariables data;

		public PlayerVariablesSyncMessage(PacketBuffer buffer) {
			this.data = new PlayerVariables();
			new PlayerVariablesStorage().readNBT(null, data, null, buffer.readCompoundTag());
		}

		public PlayerVariablesSyncMessage(PlayerVariables data) {
			this.data = data;
		}

		public static void buffer(PlayerVariablesSyncMessage message, PacketBuffer buffer) {
			buffer.writeCompoundTag((CompoundNBT) new PlayerVariablesStorage().writeNBT(null, message.data, null));
		}

		public static void handler(PlayerVariablesSyncMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
			NetworkEvent.Context context = contextSupplier.get();
			context.enqueueWork(() -> {
				if (!context.getDirection().getReceptionSide().isServer()) {
					PlayerVariables variables = pv(CoteClient.joueur());
					variables.afiliation_tortue = message.data.afiliation_tortue;
					variables.palier_prestige_tortue = message.data.palier_prestige_tortue;
					variables.procahin_palier_prestige_tortue = message.data.procahin_palier_prestige_tortue;
					variables.nv_tortue = message.data.nv_tortue;
					variables.spawn_necomancien = message.data.spawn_necomancien;
					variables.spawn_necomancien2 = message.data.spawn_necomancien2;
					variables.mana_necromancien = message.data.mana_necromancien;
					variables.sacrifice_lance = message.data.sacrifice_lance;
					variables.timer_table_tortue_recompence = message.data.timer_table_tortue_recompence;
					variables.TickArmurePapillon = message.data.TickArmurePapillon;
				}
			});
			context.setPacketHandled(true);
		}
	}

	/** Acces au joueur client dans une classe a part : un serveur dedie ne la charge jamais (sinon le mod plante au demarrage). */
	static class CoteClient {
		static Entity joueur() {
			return Minecraft.getInstance().player;
		}
	}
}
