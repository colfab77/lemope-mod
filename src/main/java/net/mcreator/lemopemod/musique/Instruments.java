package net.mcreator.lemopemod.musique;

import org.lwjgl.glfw.GLFW;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effect;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.MobEntity;

import net.mcreator.lemopemod.block.TambourtortueBlock;

import java.util.function.BiConsumer;

/**
 * La liste des instruments jouables. Les numéros de notes des chants renvoient à l'ordre des notes.
 * Les codes de touches GLFW sont des constantes : elles sont recopiées à la compilation,
 * donc le serveur (qui n'a pas LWJGL) ne charge jamais la classe GLFW.
 */
public final class Instruments {
	/** Rayon (en blocs) dans lequel les chants touchent les joueurs et les monstres. */
	public static final double RAYON = 16;

	// notes du tambour
	private static final int COEUR = 0, TONNERRE = 1, ECAILLE = 2, COQUILLE = 3, GRELOT = 4, SOUFFLE = 5, RESSAC = 6;

	public static final Instrument TAMBOUR = new Instrument(0, "Tambour des tortues", s -> s.getBlock() == TambourtortueBlock.block)
			.note("Cœur", "G", GLFW.GLFW_KEY_G, SoundEvents.BLOCK_NOTE_BLOCK_BASEDRUM, 0.6f, 0xFFC4553A)
			.note("Tonnerre", "S", GLFW.GLFW_KEY_S, SoundEvents.BLOCK_NOTE_BLOCK_BASEDRUM, 1.0f, 0xFF9A6A3A)
			.note("Écaille", "D", GLFW.GLFW_KEY_D, SoundEvents.BLOCK_NOTE_BLOCK_SNARE, 0.9f, 0xFF3F8F5A)
			.note("Coquille", "F", GLFW.GLFW_KEY_F, SoundEvents.BLOCK_NOTE_BLOCK_HAT, 1.2f, 0xFFD9C38A)
			.note("Grelot", "H", GLFW.GLFW_KEY_H, SoundEvents.BLOCK_NOTE_BLOCK_COW_BELL, 0.8f, 0xFFE0B040)
			.note("Souffle", "J", GLFW.GLFW_KEY_J, SoundEvents.BLOCK_NOTE_BLOCK_DIDGERIDOO, 0.9f, 0xFF3C8DA0)
			.note("Ressac", "K", GLFW.GLFW_KEY_K, SoundEvents.BLOCK_NOTE_BLOCK_SNARE, 0.6f, 0xFF2F5F8F)
			.chant("Chant de la Carapace", "Résistance pour le groupe (90 s)", 60, ParticleTypes.TOTEM_OF_UNDYING,
					SoundEvents.BLOCK_CONDUIT_ACTIVATE, groupe(Effects.RESISTANCE, 90, 0), COEUR, COEUR, ECAILLE, ECAILLE, COEUR)
			.chant("Pas de la Tribu", "Vitesse et saut pour le groupe (60 s)", 60, ParticleTypes.CLOUD, SoundEvents.BLOCK_BEACON_POWER_SELECT,
					groupe(Effects.SPEED, 60, 1).andThen(groupe(Effects.JUMP_BOOST, 60, 0)), TONNERRE, ECAILLE, COQUILLE, ECAILLE,
					TONNERRE)
			.chant("Battement du Cœur", "Régénération pour le groupe (12 s)", 90, ParticleTypes.HEART, SoundEvents.ENTITY_PLAYER_LEVELUP,
					groupe(Effects.REGENERATION, 12, 1), COEUR, SOUFFLE, COEUR, SOUFFLE, COEUR, SOUFFLE)
			.chant("Tambour de Guerre", "Force pour le groupe, les monstres proches brillent (60 s)", 90, ParticleTypes.ANGRY_VILLAGER,
					SoundEvents.EVENT_RAID_HORN, groupe(Effects.STRENGTH, 60, 0).andThen(monstres(Effects.GLOWING, 30, 0)), TONNERRE,
					TONNERRE, RESSAC, TONNERRE, TONNERRE, RESSAC, COEUR)
			.chant("Berceuse du Rivage", "Les monstres proches deviennent lents et faibles (20 s)", 90, ParticleTypes.NAUTILUS,
					SoundEvents.BLOCK_BELL_RESONATE, monstres(Effects.SLOWNESS, 20, 2).andThen(monstres(Effects.WEAKNESS, 20, 0)), RESSAC,
					SOUFFLE, GRELOT, SOUFFLE, RESSAC)
			.chant("Danse de la Pluie", "Fait venir la pluie, ou le soleil s'il pleut déjà", 300, ParticleTypes.FALLING_WATER,
					SoundEvents.ITEM_TRIDENT_THUNDER, Instruments::meteo, GRELOT, COQUILLE, GRELOT, COQUILLE, SOUFFLE, RESSAC, COEUR);

	private static final Instrument[] PAR_ID = {TAMBOUR};

	private Instruments() {
	}

	public static Instrument get(int id) {
		return id >= 0 && id < PAR_ID.length ? PAR_ID[id] : null;
	}

	private static AxisAlignedBB zone(BlockPos pos) {
		return new AxisAlignedBB(pos).grow(RAYON);
	}

	/** Effet donné à tous les joueurs autour de l'instrument (le musicien compris). */
	private static BiConsumer<ServerPlayerEntity, BlockPos> groupe(Effect effet, int secondes, int niveau) {
		return (p, pos) -> {
			for (PlayerEntity j : p.world.getEntitiesWithinAABB(PlayerEntity.class, zone(pos)))
				j.addPotionEffect(new EffectInstance(effet, secondes * 20, niveau, false, true));
		};
	}

	/** Effet donné aux monstres autour de l'instrument. */
	private static BiConsumer<ServerPlayerEntity, BlockPos> monstres(Effect effet, int secondes, int niveau) {
		return (p, pos) -> {
			for (MobEntity m : p.world.getEntitiesWithinAABB(MobEntity.class, zone(pos), e -> e instanceof IMob && (effet != Effects.GLOWING || net.mcreator.lemopemod.village.Alerte.menace(e))))
				m.addPotionEffect(new EffectInstance(effet, secondes * 20, niveau));
		};
	}

	private static void meteo(ServerPlayerEntity p, BlockPos pos) {
		ServerWorld w = p.getServerWorld();
		if (w.isRaining())
			net.mcreator.lemopemod.world.Meteo.beau(w, 12000);
		else
			net.mcreator.lemopemod.world.Meteo.pluie(w, 6000);
	}
}
