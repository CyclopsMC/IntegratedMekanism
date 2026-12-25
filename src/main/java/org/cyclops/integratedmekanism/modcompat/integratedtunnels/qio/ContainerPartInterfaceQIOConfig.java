package org.cyclops.integratedmekanism.modcompat.integratedtunnels.qio;

import net.minecraft.world.flag.FeatureFlags;
import org.cyclops.cyclopscore.config.extendedconfig.GuiConfigCommon;
import org.cyclops.cyclopscore.config.extendedconfig.GuiConfigScreenFactoryProvider;
import org.cyclops.cyclopscore.init.IModBase;
import org.cyclops.cyclopscore.inventory.container.ContainerTypeData;
import org.cyclops.integratedmekanism.IntegratedMekanism;

/**
 * Config for {@link ContainerPartInterfaceQIO}.
 * @author rubensworks
 */
public class ContainerPartInterfaceQIOConfig extends GuiConfigCommon<ContainerPartInterfaceQIO, IModBase> {

    public ContainerPartInterfaceQIOConfig() {
        super(IntegratedMekanism._instance,
                "part_interface_qio",
                eConfig -> new ContainerTypeData<>(ContainerPartInterfaceQIO::new, FeatureFlags.VANILLA_SET));
    }

    @Override
    public GuiConfigScreenFactoryProvider<ContainerPartInterfaceQIO> getScreenFactoryProvider() {
        return new ContainerPartInterfaceQIOConfigScreenFactoryProvider();
    }

}
