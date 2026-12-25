package net.mcreator.lemopemod.tortue;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;

/**
 * Les tortues ont peur de la Valse Macabre : elles n'y entrent pas, et celles qui s'y trouvent rentrent chez elles.
 * Une tortue en colere, montee ou tenue en laisse n'est pas concernee.
 */
@Mod.EventBusSubscriber
public final class PeurValse {
	private static final ResourceLocation VALSE = new ResourceLocation("lemopemodv2", "valse_macabre");
	private static final String CHEZ_ELLE = "lemope_tortue_abri";
	/** Pas de recherche a chaque seconde : une toutes les 10 secondes. */
	private static final String CHERCHE = "lemope_tortue_cherche";
	private static final int LOIN = 160, PAS = 16;

	private PeurValse() {
	}

	private static boolean valse(World w, BlockPos p) {
		return VALSE.equals(w.getBiome(p).getRegistryName());
	}

	@SubscribeEvent
	public static void tic(LivingEvent.LivingUpdateEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || (e.ticksExisted + e.getEntityId()) % 20 != 0 || !(e instanceof MobEntity) || !ComportementTortue.estTortue(e))
			return;
		MobEntity m = (MobEntity) e;
		if (m.getAttackTarget() != null || m.isPassenger() || m.isBeingRidden() || m.getLeashed())
			return;
		CompoundNBT d = m.getPersistentData();
		BlockPos ici = m.getPosition();
		if (!valse(m.world, ici)) {
			d.putLong(CHEZ_ELLE, ici.toLong());
			// elle regarde ou elle va : trois blocs plus loin, c'est la Valse ?
			Vector3d v = m.getMotion();
			double n = Math.sqrt(v.x * v.x + v.z * v.z);
			if (n > 0.01 && valse(m.world, ici.add(Math.round(v.x / n * 3), 0, Math.round(v.z / n * 3))))
				m.getNavigator().clearPath();
			return;
		}
		BlockPos abri = d.contains(CHEZ_ELLE) ? BlockPos.fromLong(d.getLong(CHEZ_ELLE)) : null;
		if (abri == null || abri.distanceSq(ici) > LOIN * LOIN) {
			if (m.world.getGameTime() < d.getLong(CHERCHE))
				return;
			d.putLong(CHERCHE, m.world.getGameTime() + 200);
			abri = chercher(m.world, ici);
			if (abri == null)
				return;
			d.putLong(CHEZ_ELLE, abri.toLong());
		}
		// par etapes : le chemin d'une creature ne va pas plus loin que sa vue
		double dx = abri.getX() + 0.5 - m.getPosX(), dz = abri.getZ() + 0.5 - m.getPosZ();
		double dist = Math.max(1, Math.sqrt(dx * dx + dz * dz)), etape = Math.min(10, dist + 4);
		BlockPos but = new BlockPos(m.getPosX() + dx / dist * etape, 0, m.getPosZ() + dz / dist * etape);
		if (m.world.isBlockLoaded(but))
			m.getNavigator().tryMoveToXYZ(but.getX() + 0.5, m.world.getHeight(net.minecraft.world.gen.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, but).getY(), but.getZ() + 0.5, 1.3);
	}

	/** Le bord le plus proche de la Valse, dans huit directions. */
	private static BlockPos chercher(World w, BlockPos ici) {
		for (int r = PAS; r <= LOIN; r += PAS)
			for (int i = 0; i < 8; i++) {
				BlockPos p = ici.add(Math.round(Math.cos(i * Math.PI / 4) * r), 0, Math.round(Math.sin(i * Math.PI / 4) * r));
				if (w.isBlockLoaded(p) && !valse(w, p))
					return p;
			}
		return null;
	}
}
