package org.cyclops.integratedmekanism.modcompat.integratedtunnels.aspect.listproxy;

import com.google.common.collect.Iterators;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.Direction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.cyclops.cyclopscore.datastructure.DimPos;
import org.cyclops.cyclopscore.ingredient.collection.IIngredientCollectionLike;
import org.cyclops.cyclopscore.persist.nbt.INBTProvider;
import org.cyclops.cyclopscore.persist.nbt.NBTClassType;
import org.cyclops.integrateddynamics.api.ingredient.IIngredientPositionsIndex;
import org.cyclops.integrateddynamics.core.evaluate.variable.ValueTypeListProxyPositioned;
import org.cyclops.integratedmekanism.Capabilities;
import org.cyclops.integratedmekanism.value.MekanismValueTypes;
import org.cyclops.integratedmekanism.value.ValueObjectTypeChemicalStack;
import org.cyclops.integratedtunnels.part.aspect.TunnelAspectReadBuilders;

import java.util.Iterator;
import java.util.Optional;

/**
 * A list proxy for the chemicals in a network at a certain position.
 */
public class ValueTypeListProxyPositionedChemicalNetwork extends ValueTypeListProxyPositioned<ValueObjectTypeChemicalStack, ValueObjectTypeChemicalStack.ValueChemicalStack> implements INBTProvider {

    private int channel;

    public ValueTypeListProxyPositionedChemicalNetwork(DimPos pos, Direction side, int channel) {
        super(MekanismTunnelsValueTypeListProxyFactories.POSITIONED_CHEMICAL_NETWORK.getName(), MekanismValueTypes.OBJECT_CHEMICALSTACK, pos, side);
        this.channel = channel;
    }

    public ValueTypeListProxyPositionedChemicalNetwork() {
        this(null, null, 0);
    }

    @Override
    public void writeGeneratedFieldsToNBT(ValueOutput output) {
        super.writeGeneratedFieldsToNBT(output);
        NBTClassType.writeNbt(Integer.class, "channel", this.channel, output);
    }

    @Override
    public void readGeneratedFieldsFromNBT(ValueInput input) {
        super.readGeneratedFieldsFromNBT(input);
        this.channel = NBTClassType.readNbt(Integer.class, "channel", input);
    }

    protected Optional<IIngredientPositionsIndex<ChemicalStack, Integer>> getChannelIndex() {
        return TunnelAspectReadBuilders.Network.getChannelIndex(Capabilities.ChemicalNetwork.NETWORK, getPos(), getSide(), channel);
    }

    @Override
    public int getLength() {
        return getChannelIndex()
                .map(IIngredientCollectionLike::size)
                .orElse(0);
    }

    @Override
    public ValueObjectTypeChemicalStack.ValueChemicalStack get(int index) {
        return ValueObjectTypeChemicalStack.ValueChemicalStack.of(getChannelIndex()
                .map(store -> Iterators.get(store.iterator(), index, ChemicalStack.EMPTY))
                .orElse((ChemicalStack) ChemicalStack.EMPTY));
    }

    @Override
    public Iterator<ValueObjectTypeChemicalStack.ValueChemicalStack> iterator() {
        // We use a custom iterator that retrieves the network only once.
        // Because for large networks, the network would have to be retrieved for every single ingredient,
        // which could result in a major performance problem.
        return getChannelIndex()
                .map(store -> store.stream().map(ValueObjectTypeChemicalStack.ValueChemicalStack::of).iterator())
                .orElse(Iterators.forArray());
    }
}
