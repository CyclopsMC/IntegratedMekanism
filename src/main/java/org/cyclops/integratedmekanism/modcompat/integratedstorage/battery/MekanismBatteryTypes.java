package org.cyclops.integratedmekanism.modcompat.integratedstorage.battery;

import org.cyclops.integratedstorage.IntegratedStorage;
import org.cyclops.integratedstorage.api.battery.IBatteryTypeRegistry;

/**
 * Battery types of this mod, which are registered when this class is loaded.
 * @author rubensworks
 */
public final class MekanismBatteryTypes {

    public static final IBatteryTypeRegistry REGISTRY = IntegratedStorage._instance.getRegistryManager().getRegistry(IBatteryTypeRegistry.class);

    public static final ChemicalBatteryType CHEMICAL = REGISTRY.register(new ChemicalBatteryType());

    private MekanismBatteryTypes() {
    }

}
