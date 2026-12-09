package extendedtools;

import extendedtools.common.item.Tags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(References.ID)
@EventBusSubscriber(modid = References.ID)
public class ExtendedTools {

    public ExtendedTools(IEventBus bus) {
	// 1.21.4: the armor_material registry no longer exists (see Registers);
	// ArmorMaterial
	// records are constructed inline there now.
	Registers.ITEMS.register(bus);
	Registers.CREATIVE_TABS.register(bus);
	Tags.init();
    }

    @SubscribeEvent
    @OnlyIn(Dist.CLIENT)
    public static void onClientSetup(FMLClientSetupEvent event) {
    }

    @SubscribeEvent
    public static void onLoadEvent(FMLLoadCompleteEvent event) {
    }

    @EventBusSubscriber(value = Dist.CLIENT, modid = References.ID)
    private static class ExtendedToolsCreativeRegistry {

	@SubscribeEvent
	public static void registerItems(BuildCreativeModeTabContentsEvent event) {
	    if (event.getTab() == Registers.MAIN.get()) {
		Registers.ITEMS.getEntries().forEach(reg -> {
		    // 1.21.4: accept now takes an explicit TabVisibility; the single-arg overloads
		    // were removed. PARENT_AND_SEARCH_TABS keeps the old show-all behaviour.
		    event.accept(new ItemStack(reg.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		});
	    }
	}
    }
}
