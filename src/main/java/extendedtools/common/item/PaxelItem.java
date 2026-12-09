package extendedtools.common.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

public class PaxelItem extends DiggerItem {

    // 1.21.4: DiggerItem applies its ToolMaterial's durability unconditionally
    // inside the
    // constructor chain, so the old "2x durability" behaviour is preserved by
    // handing the
    // super-constructor a copy of the material with doubled durability instead of
    // setting
    // Properties.durability beforehand (which would be overwritten).
    public PaxelItem(ToolMaterial tier, float attackDamageModifier, float attackSpeedModifier, Properties prop) {
	super(new ToolMaterial(tier.incorrectBlocksForDrops(), tier.durability() * 2, tier.speed(),
		tier.attackDamageBonus(), tier.enchantmentValue(), tier.repairItems()), Tags.PAXEL_BLOCKS,
		attackDamageModifier, attackSpeedModifier, prop);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
	Level world = context.getLevel();
	BlockPos pos = context.getClickedPos();
	Player player = context.getPlayer();
	ItemStack stack = context.getItemInHand();
	BlockState state = world.getBlockState(pos);
	BlockState result = state.getToolModifiedState(context, ItemAbilities.AXE_STRIP, false);
	if (result != null) {
	    world.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
	} else {
	    if (context.getClickedFace() == Direction.DOWN)
		return InteractionResult.PASS;
	    BlockState foundResult = state.getToolModifiedState(context, ItemAbilities.SHOVEL_FLATTEN, false);
	    if (foundResult != null && world.isEmptyBlock(pos.above())) {
		world.playSound(player, pos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 1.0F);
		result = foundResult;
	    } else if (state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT) == Boolean.TRUE) {
		if (!world.isClientSide) {
		    // 1.21.4: Level.levelEvent dropped its leading Player parameter.
		    world.levelEvent(1009 /* WorldEvents.FIRE_EXTINGUISH_SOUND */, pos, 0);
		}
		CampfireBlock.dowse(player, world, pos, state);
		result = state.setValue(CampfireBlock.LIT, false);
	    }
	}
	if (result == null)
	    return InteractionResult.PASS;
	if (!world.isClientSide) {
	    world.setBlock(pos, result, Block.UPDATE_ALL);
	    if (player != null) {
		stack.hurtAndBreak(1, player, context.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND
			: EquipmentSlot.OFFHAND);
	    }
	}
	// 1.21.4: InteractionResult.sidedSuccess was removed; results are symmetric
	// now.
	return InteractionResult.SUCCESS;
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
	return ItemAbilities.DEFAULT_PICKAXE_ACTIONS.contains(itemAbility)
		|| ItemAbilities.DEFAULT_AXE_ACTIONS.contains(itemAbility)
		|| ItemAbilities.DEFAULT_SHOVEL_ACTIONS.contains(itemAbility);
    }
}
