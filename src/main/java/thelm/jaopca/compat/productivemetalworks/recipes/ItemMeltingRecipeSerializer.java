package thelm.jaopca.compat.productivemetalworks.recipes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.google.gson.JsonElement;

import cy.jdkdigital.productivemetalworks.recipe.ItemMeltingRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import thelm.jaopca.api.recipes.IRecipeSerializer;
import thelm.jaopca.utils.MiscHelper;

public class ItemMeltingRecipeSerializer implements IRecipeSerializer {

	private static final Logger LOGGER = LogManager.getLogger();

	public final ResourceLocation key;
	public final Object input;
	public final Object[] output;
	public final int minTemperature;
	public final int maxTemperature;

	public ItemMeltingRecipeSerializer(ResourceLocation key, Object input, Object[] output, int minTemperature) {
		this(key, input, output, minTemperature, 0);
	}

	public ItemMeltingRecipeSerializer(ResourceLocation key, Object input, Object[] output, int minTemperature, int maxTemperature) {
		this.key = Objects.requireNonNull(key);
		this.input = input;
		this.output = output;
		this.minTemperature = minTemperature;
		this.maxTemperature = maxTemperature;
	}

	@Override
	public JsonElement get() {
		Ingredient ing = MiscHelper.INSTANCE.getIngredient(input);
		if(ing == null) {
			throw new IllegalArgumentException("Empty ingredient in recipe "+key+": "+input);
		}
		List<FluidStack> outputs = new ArrayList<>();
		int i = 0;
		while(i < output.length) {
			Object out = output[i];
			++i;
			Integer amount = 90;
			if(i < output.length && output[i] instanceof Integer) {
				amount = (Integer)output[i];
				++i;
			}
			FluidStack is = MiscHelper.INSTANCE.getFluidStack(out, amount);
			if(is.isEmpty()) {
				LOGGER.warn("Empty output in recipe {}: {}", key, out);
				continue;
			}
			outputs.add(is);
		}
		if(outputs.isEmpty()) {
			throw new IllegalArgumentException("Empty outputs in recipe "+key+": "+Arrays.deepToString(output));
		}
		ItemMeltingRecipe recipe = new ItemMeltingRecipe(ing, outputs, minTemperature, maxTemperature);
		return MiscHelper.INSTANCE.serializeRecipe(recipe);
	}
}
