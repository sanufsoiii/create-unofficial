package io.github.fabricators_of_create.porting_lib_ufo.entity.mixin.common;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.github.fabricators_of_create.porting_lib_ufo.entity.IEntityAdditionalSpawnData;
import io.github.fabricators_of_create.porting_lib_ufo.entity.PortingLibEntity;
import io.github.fabricators_of_create.porting_lib_ufo.entity.events.EntityDataEvents;
import io.github.fabricators_of_create.porting_lib_ufo.entity.events.EntityEvents;
import io.github.fabricators_of_create.porting_lib_ufo.entity.events.EntityMountEvents;
import io.github.fabricators_of_create.porting_lib_ufo.entity.events.MinecartEvents;
import io.github.fabricators_of_create.porting_lib_ufo.entity.events.EntityDataEvents.Load;
import io.github.fabricators_of_create.porting_lib_ufo.entity.events.EntityDataEvents.Save;
import io.github.fabricators_of_create.porting_lib_ufo.entity.events.EntityEvents.EyeHeight;
import io.github.fabricators_of_create.porting_lib_ufo.entity.events.EntityEvents.Remove;
import io.github.fabricators_of_create.porting_lib_ufo.entity.events.EntityEvents.Size;
import io.github.fabricators_of_create.porting_lib_ufo.entity.events.EntityMountEvents.Dismount;
import io.github.fabricators_of_create.porting_lib_ufo.entity.events.EntityMountEvents.Mount;
import io.github.fabricators_of_create.porting_lib_ufo.entity.extensions.EntityExtensions;
import java.util.Collection;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1542;
import net.minecraft.class_1688;
import net.minecraft.class_1937;
import net.minecraft.class_2487;
import net.minecraft.class_2596;
import net.minecraft.class_2602;
import net.minecraft.class_4048;
import net.minecraft.class_4050;
import net.minecraft.class_1297.class_5529;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(class_1297.class)
public abstract class EntityMixin implements EntityExtensions {
   @Unique
   private Collection<class_1542> port_lib$captureDrops = null;
   @Shadow
   @Nullable
   private class_1297 field_6034;
   @Shadow
   private class_1937 field_6002;
   @Shadow
   private float field_6031;
   @Shadow
   private class_4048 field_18065;
   @Unique
   private class_2487 customData;

   @Inject(at = @At("TAIL"), method = "<init>")
   public void port_lib$entityInit(class_1299<?> entityType, class_1937 world, CallbackInfo ci) {
      class_4048 dims = this.field_18065;
      if (dims != null) {
         ((EyeHeight)EntityEvents.EYE_HEIGHT.invoker()).onEntitySize((class_1297)this, dims.comp_2187());
      }
   }

   @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityDimensions;eyeHeight()F"))
   private float entitySizeConstructEvent(class_4048 instance, Operation<Float> original) {
      Size sizeEvent = new Size((class_1297)this, class_4050.field_18076, this.field_18065, (Float)original.call(new Object[]{this.field_18065}));
      sizeEvent.sendEvent();
      this.field_18065 = sizeEvent.getNewSize();
      return sizeEvent.getNewEyeHeight();
   }

   @WrapOperation(method = "refreshDimensions", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/EntityDimensions;eyeHeight()F"))
   private float entitySizeEvent(class_4048 instance, Operation<Float> original, @Local(index = 3) class_4048 old, @Share("size") LocalRef<Size> event) {
      Size sizeEvent = new Size(
         (class_1297)this, this.method_18376(), this.field_18065, old, this.field_18065.comp_2187(), (Float)original.call(new Object[]{this.field_18065})
      );
      event.set(sizeEvent);
      sizeEvent.sendEvent();
      this.field_18065 = sizeEvent.getNewSize();
      return sizeEvent.getNewEyeHeight();
   }

   @ModifyVariable(method = "refreshDimensions", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;reapplyPosition()V"), index = 3)
   private class_4048 modifyDimensions(class_4048 value, @Share("size") LocalRef<Size> event) {
      return ((Size)event.get()).getNewSize();
   }

   @ModifyReturnValue(method = "getAddEntityPacket", at = @At("RETURN"))
   private class_2596<class_2602> useExtendedSpawnPacket(class_2596<class_2602> base) {
      if (!(this instanceof IEntityAdditionalSpawnData)) {
         return base;
      } else {
         PortingLibEntity.LOGGER
            .warn(
               this.getClass().getSimpleName()
                  + " is using IEntityAdditionalSpawnData without a custom packet. Please migrate to using PortingLibEntity.getEntitySpawningPacket. This functionality will be removed in 1.20.4!"
            );
         return PortingLibEntity.getEntitySpawningPacket((class_1297)this, base);
      }
   }

   @WrapWithCondition(
      method = "spawnAtLocation(Lnet/minecraft/world/item/ItemStack;F)Lnet/minecraft/world/entity/item/ItemEntity;",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z")
   )
   public boolean port_lib$captureDrops(class_1937 level, class_1297 entity) {
      if (this.port_lib$captureDrops != null && entity instanceof class_1542 item) {
         this.port_lib$captureDrops.add(item);
         return false;
      } else {
         return true;
      }
   }

   @Unique
   public Collection<class_1542> captureDrops() {
      return this.port_lib$captureDrops;
   }

   @Unique
   public Collection<class_1542> captureDrops(Collection<class_1542> value) {
      Collection<class_1542> ret = this.port_lib$captureDrops;
      this.port_lib$captureDrops = value;
      return ret;
   }

   @Shadow
   public abstract void method_18375();

   @Shadow
   protected abstract void method_30076();

   @Shadow
   public abstract boolean method_31481();

   @Shadow
   public abstract class_1299<?> method_5864();

   @Shadow
   public abstract int method_5628();

   @Shadow
   public abstract class_4050 method_18376();

   @Inject(
      method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isPassenger()Z", shift = Shift.BEFORE),
      cancellable = true
   )
   public void port_lib$startRiding(class_1297 entity, boolean bl, CallbackInfoReturnable<Boolean> cir) {
      if (!((Mount)EntityMountEvents.MOUNT.invoker()).canStartRiding(entity, (class_1297)this)) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "removeVehicle", at = @At(value = "CONSTANT", args = "nullValue=true"), cancellable = true)
   public void port_lib$removeRidingEntity(CallbackInfo ci) {
      if (!((Dismount)EntityMountEvents.DISMOUNT.invoker()).onStopRiding(this.field_6034, (class_1297)this)) {
         ci.cancel();
      }
   }

   @Inject(method = "remove", at = @At("TAIL"))
   public void port_lib$onEntityRemove(class_5529 reason, CallbackInfo ci) {
      ((Remove)EntityEvents.ON_REMOVE.invoker()).onRemove((class_1297)this, reason);
      if (this instanceof class_1688 cart) {
         ((io.github.fabricators_of_create.porting_lib_ufo.entity.events.MinecartEvents.Remove)MinecartEvents.REMOVE.invoker())
            .minecartRemove(cart, this.field_6002);
      }
   }

   @Inject(
      method = "saveWithoutId",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V")
   )
   private void saveCustomData(class_2487 tag, CallbackInfoReturnable<class_2487> cir) {
      if (this.customData != null && !this.customData.method_33133()) {
         tag.method_10566("ForgeData", this.customData);
      }
   }

   @Inject(method = "load", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V"))
   private void loadCustomData(class_2487 tag, CallbackInfo ci) {
      if (tag.method_10545("ForgeData")) {
         this.customData = tag.method_10562("ForgeData");
      }
   }

   public class_2487 getCustomData() {
      if (this.customData == null) {
         this.customData = new class_2487();
      }

      return this.customData;
   }

   @Inject(method = "saveWithoutId", at = @At("RETURN"))
   public void afterSave(class_2487 nbt, CallbackInfoReturnable<class_2487> cir) {
      ((Save)EntityDataEvents.SAVE.invoker()).onSave((class_1297)this, nbt);
   }

   @Inject(method = "load", at = @At("RETURN"))
   public void afterLoad(class_2487 nbt, CallbackInfo ci) {
      ((Load)EntityDataEvents.LOAD.invoker()).onLoad((class_1297)this, nbt);
   }
}
