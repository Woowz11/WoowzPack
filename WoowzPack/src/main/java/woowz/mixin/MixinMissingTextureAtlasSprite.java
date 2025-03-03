package woowz.mixin;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.AnimationFrame;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import woowz.WP;

import java.io.IOException;
import java.io.InputStream;

@Mixin(MissingTextureAtlasSprite.class)
public class MixinMissingTextureAtlasSprite {


    private static NativeImage GMI(int x, int y){
        NativeImage image = null;
        try {
            InputStream inputStream = Minecraft.getInstance().getResourceManager().getResource(ResourceLocation.withDefaultNamespace("textures/misc/missing.png")).get().open();
            image = NativeImage.read(inputStream);
        } catch (IOException e) {
            WP.LogError("Can't create missingno texture! "+e.getMessage());
            if (image != null) {
                image.close();
            }
        }

        if(image==null){
            NativeImage NI = new NativeImage(x, y, false);
            int black = -16777216;
            int purple = -16711680;

            for(int i = 0; i < y; i++) {
                for(int j = 0; j < x; j++) {
                    if (i < y / 2 ^ j < x / 2) {
                        NI.setPixelRGBA(j, i, purple);
                    } else {
                        NI.setPixelRGBA(j, i, black);
                    }
                }
            }
            return NI;
        }else{
            return image;
        }
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/renderer/texture/MissingTextureAtlasSprite;generateMissingImage(II)Lcom/mojang/blaze3d/platform/NativeImage;")
    private static void generateMissingImage(int x, int y, CallbackInfoReturnable<NativeImage> info) {
        info.cancel();
        info.setReturnValue(GMI(x,y));
    }
}
