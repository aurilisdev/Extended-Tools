package extendedtools.common.item;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.BlockTransformers;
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

    // 26.3: strip/scrape/wax-off and flatten are no longer ItemAbility-based
    // (ItemAbilities.AXE_STRIP / SHOVEL_FLATTEN are gone) - they are data-driven
    // BlockTransformers on the new block_transformer registry (vanilla entries
    // minecraft:axe and minecraft:shovel). Neo added an overload of
    // BlockTransformer#transformBlock(UseOnContext, Holder) that explicitly exists
    // for multitools: it runs the given transformer's data without requiring the
    // held stack to carry that transformer as its BLOCK_TRANSFORMER component.
    // Each successful transform applies sound, particles, loot, durability
    // (itemDamagePerUse defaults to 1 on non-stackables - same as the old manual
    // hurtAndBreak(1)), setBlock and the game event itself, so no post-processing
    // is needed here any more.
    @Override
    @NonNull
    public InteractionResult useOn(@NonNull UseOnContext context) {
	Level world = context.getLevel();
	BlockPos pos = context.getClickedPos();
	Player player = context.getPlayer();
	ItemStack stack = context.getItemInHand();
	BlockState state = world.getBlockState(pos);

	HolderLookup.Provider registries = world.registryAccess();

	InteractionResult stripped = registries.lookupOrThrow(Registries.BLOCK_TRANSFORMER)
		.getOrThrow(BlockTransformers.AXE).value().transformBlock(context, null);
	if (stripped instanceof InteractionResult.Success)
	    return stripped;

	if (context.getClickedFace() == Direction.DOWN)
	    return InteractionResult.PASS;

	InteractionResult flattened = registries.lookupOrThrow(Registries.BLOCK_TRANSFORMER)
		.getOrThrow(BlockTransformers.SHOVEL).value().transformBlock(context, null);
	if (flattened instanceof InteractionResult.Success)
	    return flattened;

	if (state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT) == Boolean.TRUE) {
	    if (!world.isClientSide()) {
		// 1.21.4: Level.levelEvent dropped its leading Player parameter.
		world.levelEvent(1009 /* WorldEvents.FIRE_EXTINGUISH_SOUND */, pos, 0);
	    }
	    // 26.3: CampfireBlock.dowse was renamed to douse (US spelling).
	    CampfireBlock.douse(player, world, pos, state);
	    if (!world.isClientSide()) {
		world.setBlock(pos, state.setValue(CampfireBlock.LIT, false), Block.UPDATE_ALL);
		if (player != null) {
		    stack.hurtAndBreak(1, player,
			    context.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND
				    : EquipmentSlot.OFFHAND);
		}
	    }
	    // 26.3: InteractionResult.sidedSuccess was removed; results are symmetric now.
	    return InteractionResult.SUCCESS;
	}

	return InteractionResult.PASS;
    }

    // 26.3: DEFAULT_AXE_ACTIONS / DEFAULT_SHOVEL_ACTIONS are gone - their former
    // contents moved into the data-driven BlockTransformers handled by useOn above,
    // and the old *_DIG family was briefly removed before returning. The abilities
    // a paxel can still be asked about are the revived axe/shovel dig gates and
    // campfire dousing; this mirrors Electrodynamics' ItemElectricChainsaw, which
    // gates on AXE_DIG plus the shear set.
    @Override
    public boolean canPerformAction(@NonNull ItemInstance stack, @NonNull ItemAbility itemAbility) {
	return itemAbility == ItemAbilities.AXE_DIG || itemAbility == ItemAbilities.SHOVEL_DIG
		|| itemAbility == ItemAbilities.SHOVEL_DOUSE;
    }

}