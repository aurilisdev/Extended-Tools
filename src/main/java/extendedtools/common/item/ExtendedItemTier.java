package extendedtools.common.item;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ToolMaterial;

/**
 * 1.21.4: the {@code Tier} interface is gone; tool behaviour now lives in the
 * {@link ToolMaterial} record, and items apply their own durability/TOOL
 * component/attributes from it via their constructors. Each constant therefore
 * carries a ToolMaterial built from the exact values this mod used on 1.21.1
 * (referenced through the vanilla ToolMaterial constants so the numbers stay
 * identical), plus this mod's own attack-speed offset, which is not part of the
 * record and is applied at registration time.
 */
public enum ExtendedItemTier {

    STEEL(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, (int) (ToolMaterial.IRON.durability() * 2.7),
	    ToolMaterial.IRON.speed(), ToolMaterial.IRON.attackDamageBonus() * 1.2F, 5, Tags.INGOT_STEEL), 0.00F),

    BRONZE(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, ToolMaterial.IRON.durability(),
	    ToolMaterial.IRON.speed(), ToolMaterial.IRON.attackDamageBonus(), 5, Tags.INGOT_BRONZE), -0.05F),

    TIN(new ToolMaterial(BlockTags.INCORRECT_FOR_STONE_TOOL, ToolMaterial.STONE.durability(),
	    ToolMaterial.STONE.speed(), ToolMaterial.IRON.attackDamageBonus(), 5, Tags.INGOT_TIN), 0.10F),

    COPPER(new ToolMaterial(BlockTags.INCORRECT_FOR_STONE_TOOL, ToolMaterial.STONE.durability() * 2,
	    ToolMaterial.STONE.speed(), ToolMaterial.STONE.attackDamageBonus(), 5,
	    net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER), 0.05F),

    LEAD(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, ToolMaterial.DIAMOND.durability() * 2,
	    ToolMaterial.STONE.speed(), ToolMaterial.IRON.attackDamageBonus(), 5, Tags.INGOT_LEAD), -0.20F),

    VANADIUM(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, ToolMaterial.STONE.durability(),
	    ToolMaterial.IRON.speed(), ToolMaterial.IRON.attackDamageBonus(), 5, Tags.INGOT_VANADIUM), 0.05F),

    SILVER(new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, (int) (ToolMaterial.IRON.durability() * 1.3),
	    ToolMaterial.GOLD.speed(), ToolMaterial.GOLD.attackDamageBonus(), 5, Tags.INGOT_SILVER), 0.15F),

    TITANIUM(new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, ToolMaterial.IRON.durability() * 4,
	    ToolMaterial.IRON.speed() * 1.1F, ToolMaterial.IRON.attackDamageBonus() * 1.3F, 5, Tags.INGOT_TITANIUM),
	    0.10F);

    private final ToolMaterial material;
    private final float attackSpeedOffset;

    ExtendedItemTier(ToolMaterial material, float attackSpeedOffset) {
	this.material = material;
	this.attackSpeedOffset = attackSpeedOffset;
    }

    public ToolMaterial material() {
	return material;
    }

    public float getAttackSpeedOffset() {
	return attackSpeedOffset;
    }

    public String tag() {
	return name().toLowerCase();
    }

}