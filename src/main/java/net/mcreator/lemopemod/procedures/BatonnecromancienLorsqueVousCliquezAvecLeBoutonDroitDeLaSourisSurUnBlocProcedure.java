package net.mcreator.lemopemod.procedures;

import net.minecraft.world.IWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.stream.Stream;
import java.util.Map;
import java.util.HashMap;
import java.util.AbstractMap;

public class BatonnecromancienLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBlocProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		if (dependencies.get("world") == null) {
			if (!dependencies.containsKey("world"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency world for procedure BatonnecromancienLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("x") == null) {
			if (!dependencies.containsKey("x"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency x for procedure BatonnecromancienLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("y") == null) {
			if (!dependencies.containsKey("y"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency y for procedure BatonnecromancienLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("z") == null) {
			if (!dependencies.containsKey("z"))
				Lemopemodv2Mod.LOGGER
						.warn("Failed to load dependency z for procedure BatonnecromancienLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		if (dependencies.get("entity") == null) {
			if (!dependencies.containsKey("entity"))
				Lemopemodv2Mod.LOGGER.warn(
						"Failed to load dependency entity for procedure BatonnecromancienLorsqueVousCliquezAvecLeBoutonDroitDeLaSourisSurUnBloc!");
			return;
		}
		IWorld world = (IWorld) dependencies.get("world");
		double x = dependencies.get("x") instanceof Integer ? (int) dependencies.get("x") : (double) dependencies.get("x");
		double y = dependencies.get("y") instanceof Integer ? (int) dependencies.get("y") : (double) dependencies.get("y");
		double z = dependencies.get("z") instanceof Integer ? (int) dependencies.get("z") : (double) dependencies.get("z");
		Entity entity = (Entity) dependencies.get("entity");
		if (entity.isSneaking()) {
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 1
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 145) {
				Proceduremananecromanciensquelettenv1Procedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 2
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 145) {
				Proceduremananecromancienminisquelettenv2Procedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 3
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 145) {
				Proceduremananecromancienminisquelettenv3Procedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 4
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 650) {
				ProceduremananecromanciendragonsquelettiqueProcedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 5
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 160) {
				ProceduremananecromancienmonturesquelettiqueProcedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 6
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 300) {
				ProceduremananecromanciencharsquelettiqueProcedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 7
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 120) {
				ProceduremananecromancienloupsquelettiqueProcedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 8
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 160) {
				ProceduremananecromancienminifermierProcedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 9
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 80) {
				ProceduremananecromanciencoffresquelettiqueProcedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 10
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 100) {
				ProceduremananecromanciensortmaledictionProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 11
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 100) {
				ProceduremananecromanciensortemprisonnementProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 12
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 150) {
				ProceduremananecromanciensortsqueletteaggressifProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 13
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 100) {
				ProceduremananecromancienlivredrenagedevieProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 14
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 150) {
				ProceduremananecromancienzonededegatProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 15
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien >= 800) {
				ProceduremananecromanciensortepeesquelettiqueProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 16
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien >= 800) {
				ProceduremananecromanciensortarmureProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien == 17
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien >= 300) {
				LivresorttransmutationlorsshiftclicProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
		} else {
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 1
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 145) {
				Proceduremananecromanciensquelettenv1Procedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 2
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 145) {
				Proceduremananecromancienminisquelettenv2Procedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 3
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 145) {
				Proceduremananecromancienminisquelettenv3Procedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 4
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 650) {
				ProceduremananecromanciendragonsquelettiqueProcedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 5
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 160) {
				ProceduremananecromancienmonturesquelettiqueProcedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 6
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 300) {
				ProceduremananecromanciencharsquelettiqueProcedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 7
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 120) {
				ProceduremananecromancienloupsquelettiqueProcedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 8
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 160) {
				ProceduremananecromancienminifermierProcedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 9
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 80) {
				ProceduremananecromanciencoffresquelettiqueProcedure.executeProcedure(Stream
						.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("x", x),
								new AbstractMap.SimpleEntry<>("y", y), new AbstractMap.SimpleEntry<>("z", z),
								new AbstractMap.SimpleEntry<>("entity", entity))
						.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 10
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 100) {
				ProceduremananecromanciensortmaledictionProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 11
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 100) {
				ProceduremananecromanciensortemprisonnementProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 12
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 150) {
				ProceduremananecromanciensortsqueletteaggressifProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 13
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 100) {
				ProceduremananecromancienlivredrenagedevieProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 14
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien > 150) {
				ProceduremananecromancienzonededegatProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 15
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien >= 800) {
				ProceduremananecromanciensortepeesquelettiqueProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 16
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien >= 800) {
				ProceduremananecromanciensortarmureProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
			if (Lemopemodv2ModVariables.pv(entity).spawn_necomancien2 == 17
					&& Lemopemodv2ModVariables.pv(entity).mana_necromancien >= 300) {
				ProceduremananecromanciensortdetransmutationProcedure
						.executeProcedure(Stream.of(new AbstractMap.SimpleEntry<>("world", world), new AbstractMap.SimpleEntry<>("entity", entity))
								.collect(HashMap::new, (_m, _e) -> _m.put(_e.getKey(), _e.getValue()), Map::putAll));
			}
		}
		if (entity instanceof PlayerEntity)
			((PlayerEntity) entity).closeScreen();
	}
}
