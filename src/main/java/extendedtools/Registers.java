package extendedtools;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import extendedtools.common.item.ExtendedArmorMaterials;
import extendedtools.common.item.ExtendedItemTier;
import extendedtools.common.item.PaxelItem;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class Registers {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister
	    .create(Registries.CREATIVE_MODE_TAB, References.ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, References.ID);

    // 1.21.4: the armor_material registry this mod used on 1.21.1 (added by
    // NeoForge's patch to
    // vanilla Registries) no longer exists in NeoForge for 1.21.4. ArmorMaterial is
    // now a plain
    // record constructed inline; wearable appearance comes from EquipmentAsset
    // JSONs under
    // data/extendedtools/equipment/<material>.json instead of the removed
    // ArmorMaterial.Layer.

    public static final List<String> TYPES = List.of("axe", "hoe", "pickaxe", "shovel", "sword", "paxel");
    public static final HashMap<String, String> ARMOR_MAP = Util.make(() -> {

	HashMap<String, String> mappings = new HashMap<>();
	mappings.put("helmet", "head");
	mappings.put("chestplate", "chest");
	mappings.put("leggings", "legs");
	mappings.put("boots", "feet");

	return mappings;

    });

    /**
     * Vanilla tool tiers, kept in their old registration order so the item ids
     * (paxelwood ...) survive.
     */
    private static final Map<String, ToolMaterial> VANILLA_PAXEL_TIERS = buildVanillaPaxelTiers();

    public static DeferredHolder<Item, PaxelItem> ICON;
    public static DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN;

    static {

	for (String type : TYPES) {
	    for (ExtendedItemTier tier : ExtendedItemTier.values()) {
		// 1.21.4 §1: Item.Properties needs the registration id set before construction;
		// the id-aware register(String, Function<ResourceLocation,...>) overload
		// supplies it.
		// The old createAttributes(...)/durability(...) calls are gone: the item
		// constructors apply TOOL component, durability, enchantability and attributes
		// from
		// the ToolMaterial themselves, with the exact same arithmetic as 1.21.1.
		// 1.21.5: AxeItem/HoeItem/ShovelItem survive with identical constructors, but
		// PickaxeItem, SwordItem and DiggerItem are deleted - those two cases become a
		// plain Item whose Properties carry the tool behaviour (see PaxelItem for the
		// hand-built form). Same numbers as before, so attack damage and speed are
		// unchanged.
		ITEMS.register(type + tier.tag(), id -> switch (type) {
		case "axe" -> new AxeItem(tier.material(), 6.0F, -3.1F + tier.getAttackSpeedOffset(),
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)));
		case "hoe" -> new HoeItem(tier.material(), -2.0F, -1.0F + tier.getAttackSpeedOffset(),
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)));
		case "pickaxe" -> new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))
			.pickaxe(tier.material(), 1.0F, -2.8F + tier.getAttackSpeedOffset()));
		case "shovel" -> new ShovelItem(tier.material(), 1.5F, -3.0F + tier.getAttackSpeedOffset(),
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)));
		case "sword" -> new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))
			.sword(tier.material(), 3.0F, -2.4F + tier.getAttackSpeedOffset()));
		case "paxel" -> new PaxelItem(tier.material(), 7.0F, -3.5F + tier.getAttackSpeedOffset(),
			new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)));
		default -> throw new IllegalStateException("Unexpected type " + type);
		});
	    }
	}

	for (Map.Entry<String, ToolMaterial> entry : VANILLA_PAXEL_TIERS.entrySet()) {
	    ToolMaterial tier = entry.getValue();
	    DeferredHolder<Item, PaxelItem> obj = ITEMS.register("paxel" + entry.getKey(),
		    id -> new PaxelItem(tier, 7f, -3.5f,
			    (tier == ToolMaterial.NETHERITE ? new Item.Properties().stacksTo(1).fireResistant()
				    : new Item.Properties().stacksTo(1))
				    .setId(ResourceKey.create(Registries.ITEM, id))));
	    if (tier == ToolMaterial.NETHERITE) {
		ICON = obj;
	    }
	}

	for (ExtendedArmorMaterials material : ExtendedArmorMaterials.values()) {
	    for (ArmorType type : ArmorType.values()) {
		if (type == ArmorType.BODY) {
		    continue;
		}
		// 1.21.5: ArmorItem is deleted outright - armour became data rather than a
		// class
		// hierarchy. Properties.humanoidArmor(material, type) is what vanilla itself
		// now
		// calls for every piece, and it does exactly what 1.21.4's ArmorItem
		// constructor
		// did via ArmorMaterial.humanoidProperties: per-slot durability, attributes,
		// enchantability, the Equippable component (slot, equip sound, asset id) and
		// the
		// repair tag. Same material and type arguments as before.
		ITEMS.register(ARMOR_MAP.get(type.getName()) + material.getName(),
			id -> new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(1)
				.humanoidArmor(armorMaterial(material), type)));
	    }
	}

	MAIN = CREATIVE_TABS.register("itemgroupextendedtools",
		() -> CreativeModeTab.builder().title(Component.translatable("itemGroup.itemgroupextendedtools"))
			.icon(() -> new ItemStack(ICON.get())).build());

    }

    private static ArmorMaterial armorMaterial(ExtendedArmorMaterials material) {
	return new ArmorMaterial(material.maxDamage, material.map, material.enchantability,
		SoundEvents.ARMOR_EQUIP_IRON, material.toughness, material.knockbackRes, material.repairIng,
		ResourceKey.create(EquipmentAssets.ROOT_ID,
			ResourceLocation.fromNamespaceAndPath(References.ID, material.getName())));
    }

    private static Map<String, ToolMaterial> buildVanillaPaxelTiers() {
	Map<String, ToolMaterial> tiers = new LinkedHashMap<>();
	tiers.put("wood", ToolMaterial.WOOD);
	tiers.put("stone", ToolMaterial.STONE);
	tiers.put("iron", ToolMaterial.IRON);
	tiers.put("diamond", ToolMaterial.DIAMOND);
	tiers.put("gold", ToolMaterial.GOLD);
	tiers.put("netherite", ToolMaterial.NETHERITE);
	return tiers;
    }

}