package org.cyclops.integratedmekanism.modcompat.integratedtunnels.qio;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import org.cyclops.cyclopscore.client.gui.ScreenFactorySafe;
import org.cyclops.cyclopscore.config.extendedconfig.GuiConfigScreenFactoryProvider;

/**
 * @author rubensworks
 */
public class ContainerPartInterfaceQIOConfigScreenFactoryProvider extends GuiConfigScreenFactoryProvider<ContainerPartInterfaceQIO> {
    @Override
    public <U extends Screen & MenuAccess<ContainerPartInterfaceQIO>> MenuScreens.ScreenConstructor<ContainerPartInterfaceQIO, U> getScreenFactory() {
        return new ScreenFactorySafe<>(ContainerScreenPartInterfaceQIO::new);
    }
}
