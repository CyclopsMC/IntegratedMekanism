package org.cyclops.integratedmekanism.modcompat.integratedstorage.battery;

import mekanism.api.chemical.ChemicalStack;
import mekanism.common.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;
import org.cyclops.integratedmekanism.modcompat.integratedstorage.capability.ChemicalHandlerBattery;
import org.cyclops.integratedstorage.block.BlockIngredientBatteryConfig;
import org.cyclops.integratedstorage.capability.ingredient.IngredientComponentStorageBattery;
import org.cyclops.integratedstorage.item.ItemBlockIngredientBattery;

/**
 * Config for a chemical battery, whose item also exposes a chemical handler.
 * @author rubensworks
 */
public class BlockChemicalBatteryConfig extends BlockIngredientBatteryConfig {

    public BlockChemicalBatteryConfig(ModBaseNeoForge<?> mod, boolean creative) {
        super(mod, MekanismBatteryTypes.CHEMICAL, creative);
    }

    @Override
    protected ItemBlockIngredientBattery.CapabilityRegistrar createItemCapabilityRegistrar() {
        return new ItemBlockIngredientBattery.CapabilityRegistrar(() -> (ItemBlockIngredientBattery) getItemInstance()) {
            @SuppressWarnings("unchecked")
            @Override
            public void register(RegisterCapabilitiesEvent event) {
                super.register(event);
                ItemBlockIngredientBattery battery = (ItemBlockIngredientBattery) getItemInstance();
                event.registerItem(Capabilities.CHEMICAL.item(), (itemStack, access) -> {
                    IngredientComponentStorageBattery<?, ?> storage = battery.createIngredientStorage(access);
                    return storage != null ? new ChemicalHandlerBattery((IngredientComponentStorageBattery<ChemicalStack, Integer>) storage) : null;
                }, battery);
            }
        };
    }

}
