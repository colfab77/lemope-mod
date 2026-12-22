package net.mcreator.lemopemod.equilibre;

import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.world.BossInfo;
import net.minecraft.world.server.ServerBossInfo;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Barre de boss qui ne gache pas la surprise : un joueur ne la voit que s'il a frappe le boss (lui-meme ou sa bete), et elle s'efface
 * apres 30 secondes sans echange de coups. S'emploie comme une ServerBossInfo ; le boss doit appeler setPercent a chaque tick.
 */
public class BarreBoss extends ServerBossInfo {
	private static final int DUREE = 20 * 30;
	/** Pour chaque boss, le dernier echange de coups avec chaque joueur. */
	private static final Map<LivingEntity, Map<UUID, Long>> COMBATS = new WeakHashMap<>();

	private final LivingEntity boss;
	private final Set<ServerPlayerEntity> proches = new HashSet<>();

	public BarreBoss(LivingEntity boss, BossInfo.Color couleur, BossInfo.Overlay style) {
		super(boss.getDisplayName(), couleur, style);
		this.boss = boss;
	}

	/** Ce joueur se bat-il contre ce boss ? */
	public static boolean combat(LivingEntity boss, UUID joueur) {
		Map<UUID, Long> m = COMBATS.get(boss);
		Long t = m == null ? null : m.get(joueur);
		return t != null && boss.world.getGameTime() - t < DUREE;
	}

	@Override
	public void addPlayer(ServerPlayerEntity joueur) {
		this.proches.add(joueur);
		if (combat(this.boss, joueur.getUniqueID()))
			super.addPlayer(joueur);
	}

	@Override
	public void removePlayer(ServerPlayerEntity joueur) {
		this.proches.remove(joueur);
		super.removePlayer(joueur);
	}

	@Override
	public void setPercent(float part) {
		super.setPercent(part);
		if (this.boss.world.isRemote)
			return;
		for (ServerPlayerEntity joueur : this.proches) {
			if (combat(this.boss, joueur.getUniqueID()))
				super.addPlayer(joueur);
			else
				super.removePlayer(joueur);
		}
	}

	@Mod.EventBusSubscriber
	public static class Coups {
		private static ServerPlayerEntity joueur(Entity e) {
			if (e instanceof TameableEntity && ((TameableEntity) e).isTamed())
				e = ((TameableEntity) e).getOwner();
			return e instanceof ServerPlayerEntity ? (ServerPlayerEntity) e : null;
		}

		@SubscribeEvent(priority = EventPriority.LOWEST)
		public static void coup(LivingHurtEvent event) {
			LivingEntity victime = event.getEntityLiving();
			Entity source = event.getSource().getTrueSource();
			if (victime.world.isRemote || source == null || source == victime)
				return;
			ServerPlayerEntity attaquant = joueur(source);
			if (attaquant != null) {
				if (victime.getType().getRegistryName() != null && "lemopemodv2".equals(victime.getType().getRegistryName().getNamespace()))
					COMBATS.computeIfAbsent(victime, x -> new HashMap<>()).put(attaquant.getUniqueID(), victime.world.getGameTime());
				return;
			}
			// le boss rend les coups : le combat continue, mais lui seul ne fait pas apparaitre la barre
			if (victime instanceof ServerPlayerEntity && source instanceof LivingEntity && combat((LivingEntity) source, victime.getUniqueID()))
				COMBATS.get(source).put(victime.getUniqueID(), victime.world.getGameTime());
		}
	}
}
