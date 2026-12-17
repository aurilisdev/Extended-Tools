package extendedtools.common.item;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

public class PaxelItem extends Item {

    // 1.21.5: DiggerItem is deleted, so the paxel becomes a plain Item built from
    // ToolMaterial.applyToolProperties - exactly what DiggerItem's constructor
    // delegated to on 1.21.4. Two behaviour-preserving details:
    // * the "2x durability" trick still applies (see below), and
    // * DiggerItem.postHurtEnemy used to deal 2 damage to MAINHAND on every hit;
    // in 1.21.5 that moved into the Weapon data component
    // (Weapon.itemDamagePerAttack == 2), which applyToolProperties now sets for
    // us, so it must NOT be re-implemented here.
    // The trailing 0.0F is the new "disable blocking for N seconds" parameter; 0
    // keeps the paxel from gaining the axe-only shield-disable behaviour, and
    // matches Electrodynamics' ItemElectricDrill, which passes a mod-defined block
    // tag the same way.
    public PaxelItem(ToolMaterial tier, float attackDamageModifier, float attackSpeedModifier, Properties prop) {
	super(new ToolMaterial(tier.incorrectBlocksForDrops(), tier.durability() * 2, tier.speed(),
		tier.attackDamageBonus(), tier.enchantmentValue(), tier.repairItems())
		.applyToolProperties(prop, Tags.PAXEL_BLOCKS, attackDamageModifier, attackSpeedModifier, 0.0F));
    }

    @Override
    @NonNull
    public InteractionResult useOn(@NonNull UseOnContext context) {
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
		if (!world.isClientSide()) {
		    // 1.21.4: Level.levelEvent dropped its leading Player parameter.
		    world.levelEvent(1009 /* WorldEvents.FIRE_EXTINGUISH_SOUND */, pos, 0);
		}
		CampfireBlock.dowse(player, world, pos, state);
		result = state.setValue(CampfireBlock.LIT, false);
	    }
	}
	if (result == null)
	    return InteractionResult.PASS;
	if (!world.isClientSide()) {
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

    // 1.21.5: NeoForge dropped the whole *_DIG ability family (PICKAXE_DIG,
    // AXE_DIG, SHOVEL_DIG, HOE_DIG, ...) along with DEFAULT_PICKAXE_ACTIONS and
    // DEFAULT_SWORD_ACTIONS - mining speed is now a Tool data component, not an
    // item ability. Nothing can request those abilities any more, so leaving the
    // pickaxe term out changes nothing observable; the axe and shovel sets still
    // exist and cover strip/scrape/wax-off and flatten/douse.
    // MC 26.1: IItemExtension#canPerformAction now receives an ItemInstance (the
    // pre-consumption stack abstraction); the body only queries the ability, same
    // substitution as Electrodynamics' ItemElectricChainsaw.
    @Override
    public boolean canPerformAction(@NonNull ItemInstance stack, @NonNull ItemAbility itemAbility) {
	return ItemAbilities.DEFAULT_AXE_ACTIONS.contains(itemAbility)
		|| ItemAbilities.DEFAULT_SHOVEL_ACTIONS.contains(itemAbility);
    }
}
