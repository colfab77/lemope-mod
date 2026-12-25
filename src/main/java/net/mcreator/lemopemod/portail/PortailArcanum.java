package net.mcreator.lemopemod.portail;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Rotation;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.Mirror;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.play.server.SPlayerAbilitiesPacket;
import net.minecraft.network.play.server.SPlayEntityEffectPacket;
import net.minecraft.network.play.server.SPlaySoundEventPacket;
import net.minecraft.network.play.server.SChangeGameStatePacket;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.decouverte.Decouverte;
import net.mcreator.lemopemod.block.BlocportailarcanummortemBlock;

/**
 * Portail d'ortie (Arcanum Mortem), réécrit :
 * - compteur propre à chaque joueur (avant : un seul compteur partagé par tout le monde, même les mobs) ;
 * - il faut rester ~3 secondes dans le portail, puis en sortir avant de pouvoir le reprendre ;
 * - la première fois on arrive chez les tortues, ensuite à l'endroit d'où on était parti ;
 * - un portail de retour est posé à l'arrivée s'il n'y en a pas déjà un tout près.
 */
public final class PortailArcanum {
	public static final RegistryKey<World> ARCANUM = RegistryKey.getOrCreateKey(Registry.WORLD_KEY,
			new ResourceLocation("lemopemodv2:arcanum_mortem"));
	private static final int DUREE = 60; // ticks dans le portail avant le voyage
	private static final String T_CONTACT = "lemope_portail_contact";
	private static final String T_DERNIER = "lemope_portail_dernier";
	private static final String T_SORTIR = "lemope_portail_sortir";

	/**
	 * Premiere arrivee : le Sanctuaire verdoyant (les tortues), a environ 140 blocs d'une grande Valse Macabre au sud-est. La carte des
	 * biomes est la meme dans tous les mondes (graine fixe dans dimension/arcanum_mortem.json) : si on touche aux biomes, verifier ce point.
	 */
	private static final int DEPART_X = 1872, DEPART_Z = 3760;

	private PortailArcanum() {
	}

	private static CompoundNBT data(PlayerEntity p) {
		CompoundNBT root = p.getPersistentData();
		if (!root.contains(PlayerEntity.PERSISTED_NBT_TAG))
			root.put(PlayerEntity.PERSISTED_NBT_TAG, new CompoundNBT());
		return root.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
	}

	public static void contact(Entity entity) {
		if (!(entity instanceof ServerPlayerEntity) || entity.world.isRemote())
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) entity;
		CompoundNBT d = data(p);
		long now = p.world.getGameTime();
		long dernier = d.getLong(T_DERNIER);
		if (dernier == now)
			return; // plusieurs blocs touchés dans le même tick : un seul compte
		boolean continu = now - dernier <= 5;
		d.putLong(T_DERNIER, now);
		if (d.getBoolean(T_SORTIR)) {
			if (continu)
				return; // vient d'arriver : il faut d'abord sortir du portail
			d.putBoolean(T_SORTIR, false);
		}
		int c = continu ? d.getInt(T_CONTACT) + 1 : 1;
		d.putInt(T_CONTACT, c);
		if (c % 10 == 1 && p.world instanceof ServerWorld)
			((ServerWorld) p.world).spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, p.getPosX(), p.getPosY() + 1, p.getPosZ(), 12, 0.4, 0.8, 0.4,
					0.02);
		if (c < DUREE)
			return;
		d.putInt(T_CONTACT, 0);
		voyager(p, d);
	}

	private static void voyager(ServerPlayerEntity p, CompoundNBT d) {
		boolean versArcanum = p.world.getDimensionKey() != ARCANUM;
		ServerWorld cible = p.getServer().getWorld(versArcanum ? ARCANUM : World.OVERWORLD);
		if (cible == null)
			return;
		// mémorise d'où l'on part, pour y revenir au prochain passage
		String depart = versArcanum ? "lemope_portail_ow" : "lemope_portail_am";
		String arrivee = versArcanum ? "lemope_portail_am" : "lemope_portail_ow";
		d.putIntArray(depart, new int[]{(int) Math.floor(p.getPosX()), (int) Math.floor(p.getPosY()), (int) Math.floor(p.getPosZ())});
		BlockPos dest;
		int[] mem = d.getIntArray(arrivee);
		if (mem.length == 3) {
			dest = new BlockPos(mem[0], mem[1], mem[2]);
		} else {
			// premier voyage : chez les tortues, avec la Valse Macabre a cote
			int x = versArcanum ? DEPART_X : (int) Math.floor(p.getPosX()), z = versArcanum ? DEPART_Z : (int) Math.floor(p.getPosZ());
			cible.getChunk(x >> 4, z >> 4);
			int y = cible.getHeight(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
			if (y <= 1)
				y = 80;
			dest = new BlockPos(x, y, z);
		}
		cible.getChunk(dest.getX() >> 4, dest.getZ() >> 4);
		if (!portailProche(cible, dest)) {
			Template t = cible.getStructureTemplateManager().getTemplateDefaulted(new ResourceLocation("lemopemodv2", "portail_arcanum_mortem"));
			if (t != null)
				t.func_237144_a_(cible, dest.add(-3, -1, -3), new PlacementSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE)
						.setChunk(null).setIgnoreEntities(false), cible.rand);
		}
		d.putBoolean(T_SORTIR, true);
		p.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 200, 4, false, false));
		p.connection.sendPacket(new SChangeGameStatePacket(SChangeGameStatePacket.field_241768_e_, 0));
		p.teleport(cible, dest.getX() + 0.5, dest.getY(), dest.getZ() + 0.5, p.rotationYaw, p.rotationPitch);
		p.connection.sendPacket(new SPlayerAbilitiesPacket(p.abilities));
		for (EffectInstance e : p.getActivePotionEffects())
			p.connection.sendPacket(new SPlayEntityEffectPacket(p.getEntityId(), e));
		// la toute premiere fois, la scene d'entree a son propre son
		if (!versArcanum || !Decouverte.arriver(p))
			p.connection.sendPacket(new SPlaySoundEventPacket(1032, BlockPos.ZERO, 0, false));
		d.putLong(T_DERNIER, cible.getGameTime());
	}

	private static boolean portailProche(ServerWorld w, BlockPos c) {
		if (BlocportailarcanummortemBlock.block == null)
			return true;
		for (BlockPos q : BlockPos.getAllInBoxMutable(c.add(-6, -4, -6), c.add(6, 4, 6)))
			if (w.getBlockState(q).getBlock() == BlocportailarcanummortemBlock.block)
				return true;
		return false;
	}
}
