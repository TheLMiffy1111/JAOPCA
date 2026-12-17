package thelm.jaopca.compat.productivemetalworks;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import com.google.common.collect.ImmutableSetMultimap;
import com.google.common.collect.Multimap;

import cy.jdkdigital.productivemetalworks.common.datamap.UnitMap;
import cy.jdkdigital.productivemetalworks.registry.MetalworksRegistrator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import thelm.jaopca.api.JAOPCAApi;
import thelm.jaopca.api.fluids.IFluidFormType;
import thelm.jaopca.api.forms.IForm;
import thelm.jaopca.api.helpers.IMiscHelper;
import thelm.jaopca.api.materials.IMaterial;
import thelm.jaopca.api.materials.MaterialType;
import thelm.jaopca.api.modules.IModule;
import thelm.jaopca.api.modules.IModuleData;
import thelm.jaopca.api.modules.JAOPCAModule;
import thelm.jaopca.fluids.FluidFormType;
import thelm.jaopca.utils.ApiImpl;
import thelm.jaopca.utils.MiscHelper;

@JAOPCAModule(modDependencies = "productivemetalworks")
public class ProductiveMetalworksModule implements IModule {

	private static final Set<String> BLACKLIST = new TreeSet<>(List.of(
			"allthemodium", "aluminium", "aluminum", "brass", "bronze", "coal", "constantan", "copper", "diamond",
			"electrum", "emerald", "enderium", "gold", "invar", "iridium", "iron", "lapis", "lead", "lumium",
			"netherite", "netherite_scrap", "nickel", "osmium", "platinum", "quartz", "redstone", "refined_glowstone",
			"refined_obsidian", "signalum", "silver", "steel", "tin", "unobtainium", "uranium", "vibranium", "zinc"));

	@Override
	public String getName() {
		return "productivemetalworks";
	}

	@Override
	public Multimap<Integer, String> getModuleDependencies() {
		ImmutableSetMultimap.Builder<Integer, String> builder = ImmutableSetMultimap.builder();
		builder.put(0, "molten");
		return builder.build();
	}

	@Override
	public Set<MaterialType> getMaterialTypes() {
		return EnumSet.of(MaterialType.INGOT, MaterialType.INGOT_LEGACY, MaterialType.GEM, MaterialType.CRYSTAL);
	}

	@Override
	public Set<String> getDefaultMaterialBlacklist() {
		return BLACKLIST;
	}

	@Override
	public void onCommonSetup(IModuleData moduleData, FMLCommonSetupEvent event) {
		JAOPCAApi api = ApiImpl.INSTANCE;
		ProductiveMetalworksHelper helper = ProductiveMetalworksHelper.INSTANCE;
		IMiscHelper miscHelper = MiscHelper.INSTANCE;
		IFluidFormType fluidFormType = FluidFormType.INSTANCE;
		Set<ResourceLocation> itemTags = api.getItemTags();
		IForm moltenForm = api.getForm("molten");
		Set<IMaterial> moltenMaterials = moltenForm.getMaterials();
		UnitMap ingotUnits = new UnitMap(List.of(new UnitMap.Unit(10, "nugget"), new UnitMap.Unit(90, "ingot"), new UnitMap.Unit(810, "block")));
		UnitMap ingotSmallUnits = new UnitMap(List.of(new UnitMap.Unit(10, "nugget"), new UnitMap.Unit(90, "ingot"), new UnitMap.Unit(360, "block")));
		UnitMap gemUnits = new UnitMap(List.of(new UnitMap.Unit(100, "gem"), new UnitMap.Unit(900, "block")));
		UnitMap gemSmallUnits = new UnitMap(List.of(new UnitMap.Unit(100, "gem"), new UnitMap.Unit(400, "block")));
		for(IMaterial material : moltenMaterials) {
			ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluidFormType.getMaterialFormInfo(moltenForm, material).getFluid());
			UnitMap units = material.getType().isIngot() ?
					(material.isSmallStorageBlock() ? ingotSmallUnits : ingotUnits) :
						(material.isSmallStorageBlock() ? gemSmallUnits : gemUnits);
			api.registerDataMapEntry(MetalworksRegistrator.UNIT_MAP, new ExtraCodecs.TagOrElementLocation(id, false), ()->units);
		}
		for(IMaterial material : moduleData.getMaterials()) {
			ResourceLocation oreLocation = miscHelper.getTagLocation("ores", material.getName());
			ResourceLocation moltenLocation = miscHelper.getTagLocation("molten", material.getName(), "_");
			boolean isIngot = material.getType().isIngot();
			int baseAmount = isIngot ? 90 : 100;
			helper.registerItemMeltingRecipe(
					miscHelper.getRecipeKey("productivemetalworks.ore_to_molten", material.getName()),
					oreLocation, new Object[] {moltenLocation, baseAmount*3}, 1000);
			if(material.getType() == MaterialType.INGOT) {
				ResourceLocation rawMaterialLocation = miscHelper.getTagLocation("raw_materials", material.getName());
				ResourceLocation rawStorageBlockLocation = miscHelper.getTagLocation("storage_blocks/raw", material.getName(), "_");
				helper.registerItemMeltingRecipe(
						miscHelper.getRecipeKey("productivemetalworks.raw_material_to_molten", material.getName()),
						rawMaterialLocation, new Object[] {moltenLocation, 180}, 1000);
				if(itemTags.contains(rawStorageBlockLocation)) {
					helper.registerItemMeltingRecipe(
							miscHelper.getRecipeKey("productivemetalworks.raw_storage_block_to_molten", material.getName()),
							rawStorageBlockLocation, new Object[] {moltenLocation, 1620}, 1000);
				}
			}
		}
	}
}
