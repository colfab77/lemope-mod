package net.mcreator.lemopemod.papillon;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.CompoundNBT;

import net.mcreator.lemopemod.entity.PapillongeantvioletEntity;
import net.mcreator.lemopemod.entity.PapillongeantvertEntity;
import net.mcreator.lemopemod.entity.PapillongeantnoirEntity;
import net.mcreator.lemopemod.entity.PapillongeantbleuEntity;
import net.mcreator.lemopemod.entity.OeufpapillonEntity;
import net.mcreator.lemopemod.block.IrisvioletteBlock;
import net.mcreator.lemopemod.block.IrisverteBlock;
import net.mcreator.lemopemod.block.IrisbleuBlock;

/**
 * Eclosion des oeufs de papillon geant.
 * <ul>
 * <li>Sans rien : l'espece est tiree au hasard (bleu, vert, violet ou noir).</li>
 * <li>Clic droit sur l'oeuf avec un iris bleu, vert ou violet : le joueur choisit l'espece qui va naitre.</li>
 * <li>Dans tous les cas la couleur du papillon est tiree au hasard parmi {@link PapillonColore#NB}.</li>
 * </ul>
 */
@Mod.EventBusSubscriber
public class PapillonEclosion {
	public static final String CLE = "lemope_espece";

	@SubscribeEvent
	public static void clicSurOeuf(PlayerInteractEvent.EntityInteract event) {
		Entity cible = event.getTarget();
		if (!(cible instanceof OeufpapillonEntity.CustomEntity))
			return;
		PlayerEntity joueur = event.getPlayer();
		ItemStack main = joueur.getHeldItem(event.getHand());
		Item it = main.getItem();
		int espece = 0;
		String nom = null;
		if (it == IrisbleuBlock.block.asItem()) {
			espece = 1;
			nom = "un papillon bleu (givre)";
		} else if (it == IrisverteBlock.block.asItem()) {
			espece = 2;
			nom = "un papillon vert (pollen)";
		} else if (it == IrisvioletteBlock.block.asItem()) {
			espece = 3;
			nom = "un papillon violet (ruee)";
		}
		if (espece == 0)
			return;
		event.setCanceled(true);
		event.setCancellationResult(ActionResultType.SUCCESS);
		World w = cible.world;
		if (w.isRemote())
			return;
		cible.getPersistentData().putInt(CLE, espece);
		if (!joueur.abilities.isCreativeMode)
			main.shrink(1);
		((ServerWorld) w).spawnParticle(ParticleTypes.HAPPY_VILLAGER, cible.getPosX(), cible.getPosY() + 0.5, cible.getPosZ(), 12, 0.4, 0.4, 0.4, 0.05);
		w.playSound(null, cible.getPosition(), SoundEvents.BLOCK_GRASS_PLACE, SoundCategory.NEUTRAL, 1f, 1.2f);
		joueur.sendStatusMessage(new StringTextComponent("Cet oeuf donnera " + nom + "."), true);
	}

	/** Fait naitre le papillon a la place de l'oeuf. */
	public static void eclore(IWorld world, double x, double y, double z, Entity oeuf) {
		if (!(world instanceof ServerWorld))
			return;
		World w = (World) world;
		int espece = oeuf.getPersistentData().getInt(CLE);
		if (espece < 1 || espece > 3)
			espece = 1 + w.rand.nextInt(4); // 1 bleu, 2 vert, 3 violet, 4 noir
		Entity bebe;
		switch (espece) {
			case 1 :
				bebe = new PapillongeantbleuEntity.CustomEntity(PapillongeantbleuEntity.entity, w);
				break;
			case 2 :
				bebe = new PapillongeantvertEntity.CustomEntity(PapillongeantvertEntity.entity, w);
				break;
			case 3 :
				bebe = new PapillongeantvioletEntity.CustomEntity(PapillongeantvioletEntity.entity, w);
				break;
			default :
				bebe = new PapillongeantnoirEntity.CustomEntity(PapillongeantnoirEntity.entity, w);
		}
		bebe.setLocationAndAngles(x, y, z, w.rand.nextFloat() * 360F, 0);
		if (bebe instanceof MobEntity)
			((MobEntity) bebe).onInitialSpawn((ServerWorld) world, world.getDifficultyForLocation(bebe.getPosition()), SpawnReason.MOB_SUMMONED,
					(ILivingEntityData) null, (CompoundNBT) null);
		if (bebe instanceof PapillonColore)
			((PapillonColore) bebe).setCouleur(w.rand.nextInt(PapillonColore.NB));
		world.addEntity(bebe);
		((ServerWorld) world).spawnParticle(ParticleTypes.END_ROD, x, y + 0.5, z, 20, 0.5, 0.5, 0.5, 0.05);
	}
}
