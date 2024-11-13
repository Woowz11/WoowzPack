package woowz.mixin;

import net.minecraft.client.ResourceLoadStateTracker;
import net.minecraft.server.packs.PackResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woowz.StaticValues;

import java.util.List;

@Mixin(ResourceLoadStateTracker.class)
public class MixinResourceLoadStateTracker {
    @Inject(at = @At(value = "HEAD"), method = "Lnet/minecraft/client/ResourceLoadStateTracker;startReload(Lnet/minecraft/client/ResourceLoadStateTracker$ReloadReason;Ljava/util/List;)V")
    protected void startReload(ResourceLoadStateTracker.ReloadReason p_168558_, List<PackResources> p_168559_, CallbackInfo info) {
        StaticValues.Logger.info("TEXTURE PACK RELOADED!");
    }
}
