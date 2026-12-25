package net.mcreator.lemopemod.tortue;

import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.EntityType;

import net.mcreator.lemopemod.quete.QuetesServeur;
import net.mcreator.lemopemod.entity.TortuepethabileEntity;

/** Une villageoise tortue qui a un metier (jardiniere, chamane, bergere) : elle ne vend rien, le clic droit lui parle. */
public class TortueMetier extends TortuepethabileEntity.CustomEntity {
	@SuppressWarnings("unchecked")
	public TortueMetier(EntityType<? extends TortueMetier> type, World world) {
		super((EntityType<TortuepethabileEntity.CustomEntity>) (EntityType<?>) type, world);
		enablePersistence();
	}

	@Override
	public boolean canDespawn(double distance) {
		return false;
	}

	@Override
	public ActionResultType func_230254_b_(PlayerEntity joueur, Hand main) {
		if (main == Hand.MAIN_HAND && joueur instanceof ServerPlayerEntity) {
			if (ComportementTortue.enColereContre(this, joueur))
				joueur.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Elle ne veut pas te parler pour l'instant !"), true);
			else
				QuetesServeur.parler((ServerPlayerEntity) joueur, this);
		}
		return ActionResultType.func_233537_a_(this.world.isRemote);
	}
}
