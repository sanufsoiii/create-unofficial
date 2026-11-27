package com.simibubi.create;

import com.simibubi.create.AllFluids.CreateAttributeHandler;
import com.simibubi.create.AllFluids.PotionFluidVariantAttributeHandler;
import com.simibubi.create.AllFluids.PotionFluidVariantRenderHandler;
import com.simibubi.create.AllTags.AllFluidTags;
import com.simibubi.create.content.decoration.palettes.AllPaletteStoneTypes;
import com.simibubi.create.content.fluids.VirtualFluid;
import com.simibubi.create.content.fluids.potion.PotionFluid;
import com.simibubi.create.foundation.fluid.CreateFluidRenderHandler;
import com.simibubi.create.foundation.fluid.FluidHelper;
import com.simibubi.create.foundation.utility.Iterate;
import com.tterrag.registrate.builders.FluidBuilder;
import com.tterrag.registrate.fabric.SimpleFlowableFluid.Flowing;
import com.tterrag.registrate.fabric.SimpleFlowableFluid.Source;
import com.tterrag.registrate.util.entry.FluidEntry;
import io.github.fabricators_of_create.porting_lib_ufo.event.common.FluidPlaceBlockCallback;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage.CombinedItemApiProvider;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.EmptyItemFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.FullItemFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_1936;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2680;
import net.minecraft.class_3486;
import net.minecraft.class_3610;
import net.minecraft.class_3611;
import net.minecraft.class_6862;
import net.minecraft.class_7924;

public class AllFluids {
   public static final long HONEY_BOTTLE_AMOUNT = 20250L;
   public static final FluidEntry<PotionFluid> POTION = Create.REGISTRATE
      .virtualFluid("potion", PotionFluid::new)
      .lang("Potion")
      .fluidAttributes(PotionFluidVariantAttributeHandler::new)
      .register();
   public static final FluidEntry<VirtualFluid> TEA = ((FluidBuilder)Create.REGISTRATE
         .virtualFluid("tea")
         .lang("Builder's Tea")
         .tag(new class_6862[]{AllTags.forgeFluidTag("tea")})
         .fluidAttributes(() -> new CreateAttributeHandler("fluid.create.tea"))
         .onRegisterAfter(
            class_7924.field_41197,
            tea -> {
               class_3611 still = tea.method_15751();
               FluidStorage.combinedItemApiProvider((class_1792)AllItems.BUILDERS_TEA.get())
                  .register(
                     (CombinedItemApiProvider)context -> new FullItemFluidStorage(
                        context, bottle -> ItemVariant.of(class_1802.field_8469), FluidVariant.of(still), 27000L
                     )
                  );
               FluidStorage.combinedItemApiProvider(class_1802.field_8469)
                  .register(
                     (CombinedItemApiProvider)context -> new EmptyItemFluidStorage(
                        context, bottle -> ItemVariant.of((class_1935)AllItems.BUILDERS_TEA.get()), still, 27000L
                     )
                  );
            }
         ))
      .register();
   public static final FluidEntry<Flowing> HONEY = ((FluidBuilder)((FluidBuilder)Create.REGISTRATE
            .standardFluid("honey")
            .lang("Honey")
            .fluidProperties(p -> p.levelDecreasePerBlock(2).tickRate(25).flowSpeed(3).blastResistance(100.0F))
            .fluidAttributes(() -> new CreateAttributeHandler("block.create.honey", 2000, 1400))
            .tag(new class_6862[]{AllFluidTags.HONEY.tag, class_3486.field_15517})
            .source(Source::new)
            .bucket()
            .tag(new class_6862[]{AllTags.forgeItemTag("honey_buckets")})
            .build())
         .onRegisterAfter(
            class_7924.field_41197,
            honey -> {
               class_3611 source = honey.method_15751();
               FluidStorage.combinedItemApiProvider(class_1802.field_20417)
                  .register(
                     (CombinedItemApiProvider)context -> new FullItemFluidStorage(
                        context, bottle -> ItemVariant.of(class_1802.field_8469), FluidVariant.of(source), 20250L
                     )
                  );
               FluidStorage.combinedItemApiProvider(class_1802.field_8469)
                  .register(
                     (CombinedItemApiProvider)context -> new EmptyItemFluidStorage(context, bottle -> ItemVariant.of(class_1802.field_20417), source, 20250L)
                  );
               FluidStorage.combinedItemApiProvider(source.method_15774())
                  .register(
                     (CombinedItemApiProvider)context -> new FullItemFluidStorage(
                        context, bucket -> ItemVariant.of(class_1802.field_8550), FluidVariant.of(source), 81000L
                     )
                  );
               FluidStorage.combinedItemApiProvider(class_1802.field_8550)
                  .register(
                     (CombinedItemApiProvider)context -> new EmptyItemFluidStorage(context, bucket -> ItemVariant.of(source.method_15774()), source, 81000L)
                  );
            }
         ))
      .register();
   public static final FluidEntry<Flowing> CHOCOLATE = ((FluidBuilder)Create.REGISTRATE
         .standardFluid("chocolate")
         .lang("Chocolate")
         .tag(new class_6862[]{AllTags.forgeFluidTag("chocolate"), class_3486.field_15517})
         .fluidProperties(p -> p.levelDecreasePerBlock(2).tickRate(25).flowSpeed(3).blastResistance(100.0F))
         .fluidAttributes(() -> new CreateAttributeHandler("block.create.chocolate", 1500, 1400))
         .onRegisterAfter(
            class_7924.field_41197,
            chocolate -> {
               class_3611 source = chocolate.method_15751();
               FluidStorage.combinedItemApiProvider(source.method_15774())
                  .register(
                     (CombinedItemApiProvider)context -> new FullItemFluidStorage(
                        context, bucket -> ItemVariant.of(class_1802.field_8550), FluidVariant.of(source), 81000L
                     )
                  );
               FluidStorage.combinedItemApiProvider(class_1802.field_8550)
                  .register(
                     (CombinedItemApiProvider)context -> new EmptyItemFluidStorage(context, bucket -> ItemVariant.of(source.method_15774()), source, 81000L)
                  );
            }
         ))
      .register();

   public static void register() {
   }

   @Environment(EnvType.CLIENT)
   public static void initRendering() {
      registerDefaultHandler(POTION, "potion");
      registerDefaultHandler(TEA, "tea");
      registerDefaultHandler(HONEY, "honey");
      registerDefaultHandler(CHOCOLATE, "chocolate");
      PotionFluidVariantRenderHandler handler = new PotionFluidVariantRenderHandler();
      PotionFluid potionFluid = (PotionFluid)POTION.get();
      FluidVariantRendering.register(potionFluid.method_15750(), handler);
      FluidVariantRendering.register(potionFluid.method_15751(), handler);
   }

   @Environment(EnvType.CLIENT)
   private static void registerDefaultHandler(FluidEntry<?> fluid, String name) {
      CreateFluidRenderHandler handler = new CreateFluidRenderHandler(
         Create.asResource("fluid/" + name + "_still"), Create.asResource("fluid/" + name + "_flow")
      );
      FluidRenderHandlerRegistry.INSTANCE.register((class_3611)fluid.get(), handler);
      FluidRenderHandlerRegistry.INSTANCE.register(fluid.getSource(), handler);
   }

   public static void registerFluidInteractions() {
      FluidPlaceBlockCallback.EVENT.register(AllFluids::whenFluidsMeet);
   }

   public static class_2680 whenFluidsMeet(class_1936 world, class_2338 pos, class_2680 blockState) {
      class_3610 fluidState = blockState.method_26227();
      if (fluidState.method_15771() && FluidHelper.isLava(fluidState.method_15772())) {
         return null;
      } else {
         for (class_2350 direction : Iterate.directions) {
            class_3610 metFluidState = fluidState.method_15771() ? fluidState : world.method_8316(pos.method_10093(direction));
            if (metFluidState.method_15767(class_3486.field_15517)) {
               class_2680 lavaInteraction = getLavaInteraction(metFluidState);
               if (lavaInteraction != null) {
                  return lavaInteraction;
               }
            }
         }

         return null;
      }
   }

   @Nullable
   public static class_2680 getLavaInteraction(class_3610 fluidState) {
      class_3611 fluid = fluidState.method_15772();
      if (fluid.method_15780((class_3611)HONEY.get())) {
         return ((class_2248)AllPaletteStoneTypes.LIMESTONE.getBaseBlock().get()).method_9564();
      } else {
         return fluid.method_15780((class_3611)CHOCOLATE.get()) ? ((class_2248)AllPaletteStoneTypes.SCORIA.getBaseBlock().get()).method_9564() : null;
      }
   }

   static {
      Create.REGISTRATE.setCreativeTab(AllCreativeModeTabs.BASE_CREATIVE_TAB.key());
   }
}
