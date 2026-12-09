package extendedtools.common.item;

import java.util.EnumMap;
import java.util.Locale;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;

public enum ExtendedArmorMaterials {

    STEEL(40, new int[] { 3, 5, 7, 3 }, 10, 1, 0, Tags.INGOT_STEEL, "steel"),
    BRONZE(20, new int[] { 2, 5, 6, 2 }, 10, 0, 0, Tags.INGOT_BRONZE, "bronze"),
    TIN(12, new int[] { 2, 4, 5, 2 }, 10, 0, 0, Tags.INGOT_TIN, "tin"),
    COPPER(17, new int[] { 2, 4, 5, 2 }, 10, 0, 0, net.neoforged.neoforge.common.Tags.Items.INGOTS_COPPER, "copper"),
    LEAD(33, new int[] { 2, 4, 5, 2 }, 10, 0, 3, Tags.INGOT_LEAD, "lead"),
    VANADIUM(22, new int[] { 3, 4, 5, 3 }, 10, 0, 0, Tags.INGOT_VANADIUM, "vanadium"),
    SILVER(27, new int[] { 3, 5, 7, 3 }, 10, 0, 0, Tags.INGOT_SILVER, "silver"),
    TITANIUM(75, new int[] { 4, 6, 8, 4 }, 10, 2, 0, Tags.INGOT_TITANIUM, "titanium");

    public final EnumMap<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
    public final int maxDamage;
    public final int enchantability;
    public final float toughness;
    public final float knockbackRes;
    public final TagKey<Item> repairIng;

    // 1.21.4: ArmorMaterial.Layer no longer exists - wearable appearance is defined
    // by an
    // EquipmentAsset (data/extendedtools/equipment/<name>.json) referenced from the
    // ArmorMaterial record registered in Registers.
    private ExtendedArmorMaterials(int maxDamageFactor, int[] dmgArray, int enchantability, float toughness,
	    float knockbackResistance, TagKey<Item> repairIng, String name) {
	maxDamage = maxDamageFactor;
	map.put(ArmorType.HELMET, dmgArray[0]);
	map.put(ArmorType.CHESTPLATE, dmgArray[1]);
	map.put(ArmorType.LEGGINGS, dmgArray[2]);
	map.put(ArmorType.BOOTS, dmgArray[3]);
	this.enchantability = enchantability;
	this.toughness = toughness;
	this.knockbackRes = knockbackResistance;
	this.repairIng = repairIng;
    }

    public int getDurabilityForType(ArmorType type) {
	return type.getDurability(maxDamage);
    }

    public String getName() {
	return name().toLowerCase(Locale.ROOT);
    }

}
