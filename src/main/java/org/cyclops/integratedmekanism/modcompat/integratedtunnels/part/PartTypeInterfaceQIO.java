package org.cyclops.integratedmekanism.modcompat.integratedtunnels.part;

import mekanism.api.SerializationConstants;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.item.ItemConfigurationCard;
import mekanism.common.lib.frequency.Frequency;
import mekanism.common.lib.frequency.FrequencyTypes;
import mekanism.common.lib.frequency.IdentitySerializer;
import mekanism.common.registries.MekanismDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import mekanism.common.component.ConfigurationData;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.apache.commons.lang3.tuple.Triple;
import org.cyclops.commoncapabilities.api.ingredient.storage.IIngredientComponentStorageHandler;
import org.cyclops.cyclopscore.config.extendedconfig.BlockConfigCommon;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.function.Consumer;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;
import org.cyclops.integrateddynamics.api.evaluate.variable.ValueDeseralizationContext;
import org.cyclops.integrateddynamics.api.network.INetwork;
import org.cyclops.integrateddynamics.api.network.IPartNetwork;
import org.cyclops.integrateddynamics.api.network.NetworkCapability;
import org.cyclops.integrateddynamics.api.part.IPartContainer;
import org.cyclops.integrateddynamics.api.part.PartCapability;
import org.cyclops.integrateddynamics.api.part.PartPos;
import org.cyclops.integrateddynamics.api.part.PartTarget;
import org.cyclops.integrateddynamics.core.block.IgnoredBlockStatus;
import org.cyclops.integrateddynamics.core.helper.NetworkHelpers;
import org.cyclops.integrateddynamics.core.helper.PartHelpers;
import org.cyclops.integrateddynamics.core.part.PartTypeBase;
import org.cyclops.integratedmekanism.Capabilities;
import org.cyclops.integratedmekanism.GeneralConfig;
import org.cyclops.integratedmekanism.IntegratedMekanism;
import org.cyclops.integratedmekanism.RegistryEntries;
import org.cyclops.integratedmekanism.modcompat.integratedtunnels.qio.ContainerPartInterfaceQIO;
import org.cyclops.integratedmekanism.modcompat.integratedtunnels.qio.IngredientComponentStorageHandlerQIO;
import org.cyclops.integratedmekanism.modcompat.integratedtunnels.qio.IngredientComponentStorageQIO;
import org.cyclops.integratedmekanism.modcompat.integratedtunnels.qio.QIOFrequencyLink;
import org.cyclops.integratedmekanism.modcompat.integratedtunnels.qio.QIOLinkStatus;
import org.cyclops.integratedtunnels.api.network.IItemNetwork;
import org.cyclops.integratedtunnels.core.part.PartTypeInterfacePositionedAddon;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

/**
 * Interface that links an item network to a QIO frequency, without requiring a physical connection.
 * @author rubensworks
 */
public class PartTypeInterfaceQIO extends PartTypeInterfacePositionedAddon<IItemNetwork, IIngredientComponentStorageHandler, PartTypeInterfaceQIO, PartTypeInterfaceQIO.State> {

    public PartTypeInterfaceQIO(String name) {
        super(name);
    }

    @Override
    public ModBaseNeoForge<?> getMod() {
        return IntegratedMekanism._instance;
    }

    @Override
    public NetworkCapability<IItemNetwork> getNetworkCapability() {
        return org.cyclops.integratedtunnels.Capabilities.ItemNetwork.NETWORK;
    }

    @Override
    public PartCapability<IIngredientComponentStorageHandler> getPartCapability() {
        return Capabilities.IngredientComponentStorageHandler.PART;
    }

    @Override
    public BlockCapability<IIngredientComponentStorageHandler, Direction> getBlockCapability() {
        return org.cyclops.commoncapabilities.api.capability.Capabilities.IngredientComponentStorageHandler.BLOCK;
    }

    @Override
    protected PartTypeInterfaceQIO.State constructDefaultState() {
        return new PartTypeInterfaceQIO.State();
    }

    @Override
    public int getConsumptionRate(State state) {
        return GeneralConfig.interfaceQIOBaseConsumption;
    }

    @Override
    protected Block createBlock(BlockConfigCommon<?> blockConfig, BlockBehaviour.Properties properties) {
        return new IgnoredBlockStatus(properties);
    }

    @Override
    public BlockState getBlockState(IPartContainer partContainer, Direction side) {
        State state = partContainer != null ? (State) partContainer.getPartState(side) : null;
        IgnoredBlockStatus.Status status = state != null ? state.getLinkStatus().getBlockStatus() : IgnoredBlockStatus.Status.INACTIVE;
        return super.getBlockState(partContainer, side).setValue(IgnoredBlockStatus.STATUS, status);
    }

    // The storage is exposed at the position of this part itself, so there is no target block.

    @Override
    public PartPos getEffectiveTargetPos(PartTarget target, State state) {
        return target.getCenter();
    }

    @Override
    public boolean supportsOffsets() {
        return false;
    }

    @Override
    public Optional<IIngredientComponentStorageHandler> getTargetCapabilityInstance(PartPos pos) {
        PartHelpers.PartStateHolder<?, ?> holder = PartHelpers.getPart(pos);
        if (holder != null && holder.getState() instanceof State state && state.getActiveFrequency() != null) {
            return Optional.of(state.getCapabilityInstance());
        }
        return Optional.empty();
    }

    @Override
    public boolean canNeighbourChangeAffectTarget(State state, BlockGetter world) {
        return false;
    }

    @Override
    public void registerTargetCapabilityListener(PartPos posTarget, State state) {
        // Our target is this part itself
    }

    @Override
    public boolean isUpdate(State state) {
        return true;
    }

    @Override
    public void update(INetwork network, IPartNetwork partNetwork, PartTarget target, State state) {
        super.update(network, partNetwork, target, state);
        updateLink(network, target, state);
    }

    @Override
    public void onNetworkAddition(INetwork network, IPartNetwork partNetwork, PartTarget target, State state) {
        state.setLinkResult(resolveLink(state));
        super.onNetworkAddition(network, partNetwork, target, state);
    }

    @Override
    public void afterNetworkReAlive(INetwork network, IPartNetwork partNetwork, PartTarget target, State state) {
        state.setLinkResult(resolveLink(state));
        super.afterNetworkReAlive(network, partNetwork, target, state);
    }

    /**
     * Change the frequency this interface links to.
     * @param target The part target.
     * @param state The part state.
     * @param link The new link, or null to unlink.
     */
    public void setLink(PartTarget target, State state, @Nullable QIOFrequencyLink link) {
        state.setLink(link);
        updateLink(NetworkHelpers.getNetwork(target.getCenter()).orElse(null), target, state);
    }

    /**
     * Re-check the linked frequency, and update this interface's presence in the network if it changed.
     * @param network The network, may be null.
     * @param target The part target.
     * @param state The part state.
     */
    public void updateLink(@Nullable INetwork network, PartTarget target, State state) {
        LinkResult result = resolveLink(state);
        if (result.status() != state.getLinkStatus() || result.frequency() != state.getActiveFrequency()) {
            if (network != null) {
                scheduleNetworkObservation(target, state);
                removeTargetFromNetwork(network, state);
            }
            state.setLinkResult(result);
            if (network != null) {
                addTargetToNetwork(network, target, state.getPriority(), state.getChannelInterface(), state);
                scheduleNetworkObservation(target, state);
            }
            state.sendUpdate();
        }
    }

    protected LinkResult resolveLink(State state) {
        QIOFrequencyLink link = state.getLink();
        if (link == null) {
            return new LinkResult(QIOLinkStatus.UNLINKED, null);
        }
        QIOFrequency frequency = link.getFrequency();
        if (frequency == null) {
            return new LinkResult(QIOLinkStatus.NOT_FOUND, null);
        }
        if (!link.isAuthorized()) {
            return new LinkResult(QIOLinkStatus.NO_ACCESS, null);
        }
        return new LinkResult(QIOLinkStatus.LINKED, frequency);
    }

    @Override
    public Optional<MenuProvider> getContainerProvider(PartPos pos) {
        return Optional.of(new MenuProvider() {

            @Override
            public Component getDisplayName() {
                return Component.translatable(getTranslationKey());
            }

            @Nullable
            @Override
            public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player playerEntity) {
                Triple<IPartContainer, PartTypeBase, PartTarget> data = PartHelpers.getContainerPartConstructionData(pos);
                return new ContainerPartInterfaceQIO(id, playerInventory, data.getRight(), Optional.of(data.getLeft()), (PartTypeInterfaceQIO) data.getMiddle());
            }

            @Override
            public boolean shouldTriggerClientSideContainerClosingOnOpen() {
                return false;
            }
        });
    }

    @Override
    public Optional<MenuProvider> getContainerProviderSettings(PartPos pos) {
        // Priority and channel are configured in the main gui
        return Optional.empty();
    }

    @Override
    public InteractionResult onPartActivated(State partState, BlockPos pos, Level world, Player player, InteractionHand hand,
                                             ItemStack heldItem, BlockHitResult hit) {
        if (!player.isSecondaryUseActive() && heldItem.getItem() instanceof ItemConfigurationCard) {
            if (!world.isClientSide()) {
                Frequency.FrequencyIdentity identity = getConfigurationCardFrequency(heldItem, world.registryAccess());
                if (identity == null) {
                    player.sendOverlayMessage(Component.translatable("gui.integratedmekanism.interface_qio.card.empty"));
                } else {
                    QIOFrequencyLink link = new QIOFrequencyLink(identity, player.getUUID());
                    if (link.isAuthorized()) {
                        PartTarget target = getTarget(PartPos.of(world, pos, hit.getDirection()), partState);
                        setLink(target, partState, link);
                        player.sendOverlayMessage(partState.getLinkStatus().getMessage(link));
                    } else {
                        player.sendOverlayMessage(QIOLinkStatus.NO_ACCESS.getMessage(link));
                    }
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.onPartActivated(partState, pos, world, player, hand, heldItem, hit);
    }

    /**
     * @param stack A Mekanism configuration card.
     * @param provider The registry lookup.
     * @return The QIO frequency stored in the card, or null.
     */
    @Nullable
    public static Frequency.FrequencyIdentity getConfigurationCardFrequency(ItemStack stack, HolderLookup.Provider provider) {
        ConfigurationData configurationData = stack.get(MekanismDataComponents.CONFIGURATION_DATA);
        CompoundTag data = configurationData == null ? null : configurationData.configuration();
        CompoundTag config = data == null ? null : data.getCompound(SerializationConstants.CONFIG).orElse(null);
        CompoundTag frequencies = config == null ? null : config.getCompound(SerializationConstants.COMPONENT_FREQUENCY).orElse(null);
        CompoundTag frequency = frequencies == null ? null : frequencies.getCompound(FrequencyTypes.QIO.getName()).orElse(null);
        if (frequency == null) {
            return null;
        }
        return IdentitySerializer.NAME.codec()
                .parse(provider.createSerializationContext(NbtOps.INSTANCE), frequency)
                .result()
                .filter(identity -> identity.ownerUUID() != null)
                .orElse(null);
    }

    @Override
    public ItemStack getItemStack(ValueDeseralizationContext valueDeseralizationContext, ProblemReporter.PathElement problemPath, State state, boolean saveState) {
        ItemStack itemStack = super.getItemStack(valueDeseralizationContext, problemPath, state, saveState);
        if (state.getLink() != null) {
            // Don't store who authorized the link, as the item may end up with another player
            itemStack.set(RegistryEntries.DATACOMPONENT_QIO_FREQUENCY_LINK, state.getLink().withAuthorizer(null));
        }
        return itemStack;
    }

    @Override
    public State getState(ValueDeseralizationContext valueDeseralizationContext, ProblemReporter.PathElement problemPath, ItemStack itemStack) {
        State state = super.getState(valueDeseralizationContext, problemPath, itemStack);
        QIOFrequencyLink link = itemStack.has(RegistryEntries.DATACOMPONENT_QIO_FREQUENCY_LINK)
                ? itemStack.get(RegistryEntries.DATACOMPONENT_QIO_FREQUENCY_LINK) : state.getLink();
        // A placed interface must be re-authorized for non-public frequencies
        state.setLink(link == null ? null : link.withAuthorizer(null));
        return state;
    }

    @Override
    public void loadTooltip(State state, List<Component> lines) {
        super.loadTooltip(state, lines);
        lines.add(state.getLinkStatus().getMessage(state.getLink()));
    }

    @Override
    public void loadTooltip(ItemStack itemStack, Consumer<Component> tooltipAdder) {
        super.loadTooltip(itemStack, tooltipAdder);
        QIOFrequencyLink link = itemStack.get(RegistryEntries.DATACOMPONENT_QIO_FREQUENCY_LINK);
        if (link != null) {
            tooltipAdder.accept(Component.translatable("gui.integratedmekanism.interface_qio.frequency", link.getName()));
        }
    }

    public record LinkResult(QIOLinkStatus status, @Nullable QIOFrequency frequency) {
    }

    public static class State extends PartTypeInterfacePositionedAddon.State<IItemNetwork, IIngredientComponentStorageHandler, PartTypeInterfaceQIO, PartTypeInterfaceQIO.State> {

        @Nullable
        private QIOFrequencyLink link = null;
        private QIOLinkStatus linkStatus = QIOLinkStatus.UNLINKED;
        @Nullable
        private QIOFrequency activeFrequency = null;
        private final IngredientComponentStorageHandlerQIO storageHandler =
                new IngredientComponentStorageHandlerQIO(new IngredientComponentStorageQIO(this::getActiveFrequency));

        @Nullable
        public QIOFrequencyLink getLink() {
            return link;
        }

        public void setLink(@Nullable QIOFrequencyLink link) {
            this.link = link;
            sendUpdate();
        }

        public QIOLinkStatus getLinkStatus() {
            return linkStatus;
        }

        /**
         * @return The frequency this interface currently exposes to the network, or null.
         */
        @Nullable
        public QIOFrequency getActiveFrequency() {
            return activeFrequency != null && !activeFrequency.isRemoved() ? activeFrequency : null;
        }

        public void setLinkResult(LinkResult result) {
            this.linkStatus = result.status();
            this.activeFrequency = result.frequency();
        }

        @Override
        protected int getDefaultUpdateInterval() {
            return 10;
        }

        @Override
        public PartCapability<IIngredientComponentStorageHandler> getTargetCapability() {
            return Capabilities.IngredientComponentStorageHandler.PART;
        }

        @Override
        public IIngredientComponentStorageHandler getCapabilityInstance() {
            return storageHandler;
        }

        @Override
        public <T> Optional<T> getCapability(PartTypeInterfaceQIO partType, PartCapability<T> capability, INetwork network, IPartNetwork partNetwork, PartTarget target) {
            if (capability == getTargetCapability()) {
                return getActiveFrequency() != null ? Optional.of((T) storageHandler) : Optional.empty();
            }
            return super.getCapability(partType, capability, network, partNetwork, target);
        }

        @Override
        public void serialize(ValueOutput valueOutput) {
            super.serialize(valueOutput);
            valueOutput.storeNullable("qioLink", QIOFrequencyLink.CODEC, link);
            valueOutput.putInt("qioLinkStatus", linkStatus.ordinal());
        }

        @Override
        public void deserialize(ValueInput valueInput) {
            super.deserialize(valueInput);
            this.link = valueInput.read("qioLink", QIOFrequencyLink.CODEC).orElse(null);
            this.linkStatus = QIOLinkStatus.fromOrdinal(valueInput.getIntOr("qioLinkStatus", 0));
        }
    }

}
