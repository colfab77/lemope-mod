package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.IBlockReader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.state.StateContainer;
import net.minecraft.state.IntegerProperty;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

/**
 * L'insectarium : la maison vitree des papillons, des vers a soie et des lucioles. Il marche comme la ruche (RucheTE), mais a l'abri : ni la
 * pluie ni une entree bouchee ne genent. Les insectes se voient derriere la vitre, et les lucioles eclairent.
 */
public class InsectariumBlock extends RucheBlock {
	/** 0 vide, 1 papillons, 2 vers a soie, 3 lucioles. */
	public static final IntegerProperty HABITANT = IntegerProperty.create("habitant", 0, 3);

	public InsectariumBlock() {
		super("insectarium", Block.Properties.create(Material.GLASS).hardnessAndResistance(0.6f).sound(SoundType.GLASS).notSolid()
				.setLightLevel(s -> s.get(HABITANT) == 3 ? 10 : 0));
		setDefaultState(getDefaultState().with(HABITANT, 0));
	}

	@Override
	protected void fillStateContainer(StateContainer.Builder<Block, BlockState> b) {
		super.fillStateContainer(b);
		b.add(HABITANT);
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state, IBlockReader w, BlockPos pos) {
		return true;
	}

	@Override
	public String titre() {
		return "Insectarium";
	}

	/** Qui voit-on derriere la vitre ? */
	public static int habitant(Insecte e) {
		if (e == null)
			return 0;
		switch (e.type) {
			case PAPILLON :
				return 1;
			case VER_A_SOIE :
				return 2;
			case LUCIOLE :
				return 3;
			default :
				return 0;
		}
	}
}
