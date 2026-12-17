package thelm.jaopca.mixins;

import org.apache.logging.log4j.LogManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.EventHooks;

@Mixin(EventHooks.class)
public class EventHooksMixin {

	// Suppress the duplicate entry crash, currently we can't test game run properly with it
	@ModifyExpressionValue(method = "lambda$onCreativeModeTabBuildContents$0", at = @At(value = "INVOKE", target = "Lnet/neoforged/fml/loading/FMLEnvironment;isProduction()Z"))
	private static boolean jaopca$suppressDuplicateTabEntryCrash(boolean original, @Local(argsOnly = true) CreativeModeTab tab, @Local(argsOnly = true) ItemStack stack) {
		if(!original) {
			LogManager.getLogger().error("Stack {} has already been added to the tab {} previously", stack.getDisplayName().getString(), tab.getDisplayName().getString());
		}
		return true;
	}
}
