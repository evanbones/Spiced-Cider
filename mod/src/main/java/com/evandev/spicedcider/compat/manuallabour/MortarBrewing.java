package com.evandev.spicedcider.compat.manuallabour;

import com.evandev.manual_labour.content.block.entity.AbstractMortarBlockEntity;
import com.evandev.manual_labour.content.block.entity.MortarFluidTank;
import com.evandev.manual_labour.foundation.recipe.ProcessingOutput;
import com.evandev.manual_labour.recipe.MortarProcess;
import com.evandev.spicedcider.compat.create.BasinBrewing;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.DataComponentFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MortarBrewing {
    private static final int BREWING_TIME = 100;

    public static Optional<MortarProcess> find(AbstractMortarBlockEntity mortar) {
        IItemHandler items = mortar.getItemHandler();
        for (MortarFluidTank.Segment segment : mortar.getFluidTank().getSegments()) {
            FluidStack fluid = segment.getTank().getFluid();
            if (!BasinBrewing.isPotion(fluid)) continue;
            BasinBrewing.Plan plan = BasinBrewing.plan(fluid, items);
            if (plan == null) continue;
            List<Ingredient> ingredients = new ArrayList<>();
            for (BasinBrewing.Take take : plan.takes()) {
                Ingredient ingredient = Ingredient.of(items.getStackInSlot(take.slot()).copyWithCount(1));
                for (int i = 0; i < take.count(); i++) ingredients.add(ingredient);
            }
            return Optional.of(new Process(plan, ingredients));
        }
        return Optional.empty();
    }

    private record Process(BasinBrewing.Plan plan, List<Ingredient> ingredients) implements MortarProcess {
        @Override
        public List<SizedFluidIngredient> fluidIngredients() {
            return List.of(new SizedFluidIngredient(DataComponentFluidIngredient.of(true, this.plan.before()), this.plan.before().getAmount()));
        }

        @Override
        public int processingTime() {
            return BREWING_TIME;
        }

        @Override
        public List<ItemStack> rollResults(RandomSource random) {
            return this.plan.outputs().stream().map(ItemStack::copy).toList();
        }

        @Override
        public List<FluidStack> fluidResults() {
            FluidStack result = this.plan.result();
            return result.isEmpty() ? List.of() : List.of(result);
        }

        @Override
        public List<ProcessingOutput> displayOutputs() {
            return this.plan.outputs().stream().map(stack -> new ProcessingOutput(stack, 1.0F)).toList();
        }

        public void onCompleted(ServerLevel level, BlockPos pos) {
            if (this.plan.tainted()) BasinBrewing.playTainted(level, pos);
        }
    }
}
