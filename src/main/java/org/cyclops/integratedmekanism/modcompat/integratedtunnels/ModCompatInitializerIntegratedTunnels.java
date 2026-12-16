package org.cyclops.integratedmekanism.modcompat.integratedtunnels;

import com.google.common.collect.Lists;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import org.cyclops.cyclopscore.init.IModBase;
import org.cyclops.cyclopscore.init.ModBase;
import org.cyclops.cyclopscore.modcompat.ICompatInitializer;
import org.cyclops.integrateddynamics.core.event.IntegratedDynamicsSetupEvent;
import org.cyclops.integrateddynamics.core.part.aspect.AspectRegistry;
import org.cyclops.integratedmekanism.Reference;
import org.cyclops.integratedmekanism.gametest.GameTestsCrafting;
import org.cyclops.integratedmekanism.gametest.GameTestsQIOInterface;
import org.cyclops.integratedmekanism.gametest.GameTestsTunnelChemical;
import org.cyclops.integratedmekanism.modcompat.integratedtunnels.aspect.MekanismTunnelsAspects;
import org.cyclops.integratedmekanism.modcompat.integratedtunnels.aspect.listproxy.MekanismTunnelsValueTypeListProxyFactories;
import org.cyclops.integratedmekanism.modcompat.integratedtunnels.part.PartTypesMekanismTunnels;
import org.cyclops.integratedmekanism.modcompat.integratedtunnels.qio.ContainerPartInterfaceQIOConfig;
import org.cyclops.integratedmekanism.modcompat.integratedtunnels.qio.DataComponentQIOFrequencyLinkConfig;

/**
 * @author rubensworks
 */
public class ModCompatInitializerIntegratedTunnels implements ICompatInitializer {
    @Override
    public void initialize() {

    }

    @Override
    public void initialize(IModBase mod) {
        // These configs only register during RegisterEvent, so adding them after config loading is fine
        ((ModBase<?>) mod).getConfigHandler().addConfigurable(new DataComponentQIOFrequencyLinkConfig());
        ((ModBase<?>) mod).getConfigHandler().addConfigurable(new ContainerPartInterfaceQIOConfig());

        ((ModBase<?>) mod).getModEventBus().addListener(this::onRegistriesCreate);
        ((ModBase<?>) mod).getModEventBus().addListener(this::onSetup);
        ((ModBase<?>) mod).getModEventBus().addListener((RegisterGameTestsEvent event) -> {
            event.register(GameTestsQIOInterface.class);
            event.register(GameTestsTunnelChemical.class);
            if (mod.getModHelpers().getMinecraftHelpers().isModLoaded(Reference.MOD_INTEGRATEDCRAFTING)) {
                event.register(GameTestsCrafting.class);
            }
        });
    }

    public void onRegistriesCreate(NewRegistryEvent event) {
        PartTypesMekanismTunnels.load();
    }

    protected void onSetup(IntegratedDynamicsSetupEvent event) {
        MekanismTunnelsValueTypeListProxyFactories.load();

        // Inject aspects into ID parts
        AspectRegistry.getInstance().register(org.cyclops.integrateddynamics.core.part.PartTypes.NETWORK_READER, Lists.newArrayList(
                MekanismTunnelsAspects.Read.Chemical.LONG_COUNT,
                MekanismTunnelsAspects.Read.Chemical.LONG_COUNTMAX,
                MekanismTunnelsAspects.Read.Chemical.LIST_CHEMICALSTACKS,
                MekanismTunnelsAspects.Read.Chemical.OPERATOR_GETCHEMICALCOUNT,
                MekanismTunnelsAspects.Read.Chemical.INTEGER_INTERFACES
        ));
    }
}
