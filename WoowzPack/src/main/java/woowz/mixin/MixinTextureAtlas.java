package woowz.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.logging.LogUtils;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.client.ForgeHooksClient;
import org.apache.commons.compress.utils.IOUtils;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woowz.StaticValues;
import woowz.WP;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Mixin(TextureAtlas.class)
public class MixinTextureAtlas extends AbstractTexture implements Dumpable, Tickable {
    private static final Logger LOGGER = LogUtils.getLogger();

    /*@Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/renderer/texture/TextureAtlas;upload(Lnet/minecraft/client/renderer/texture/SpriteLoader$Preparations;)V")
    private void upload(SpriteLoader.Preparations SLP, CallbackInfo info) {
        info.cancel();
        TextureAtlas TA = (TextureAtlas)((Object)this);

        LOGGER.info("Created: {}x{}x{} {}-atlas", new Object[]{SLP.width(), SLP.height(), SLP.mipLevel(), WP.GetPrivateValue(TA,"location",ResourceLocation.class)});
        TextureUtil.prepareImage(this.getId(), SLP.mipLevel(), SLP.width(), SLP.height());
        WP.SetPrivateValue(TA,"width",SLP.width());
        WP.SetPrivateValue(TA,"height",SLP.height());
        WP.SetPrivateValue(TA,"mipLevel",SLP.mipLevel());
        WP.RunPrivateVoid(TA,"clearTextureData");
        WP.SetPrivateValue(TA,"texturesByName",Map.copyOf(SLP.regions()));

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
        if(image!=null) {
            DynamicTexture NewMissingTexture = new DynamicTexture(image);
            Minecraft.getInstance().getTextureManager().register(MissingTextureAtlasSprite.getLocation(), NewMissingTexture);
        }

        WP.SetPrivateValue(TA,"missingSprite",(TextureAtlasSprite)WP.GetPrivateValue(TA,"texturesByName",Map.class).get(MissingTextureAtlasSprite.getLocation()));
        if (WP.GetPrivateValue(TA,"missingSprite",TextureAtlasSprite.class) == null) {
            String var10002 = String.valueOf(WP.GetPrivateValue(TA,"location",ResourceLocation.class));
            throw new IllegalStateException("Atlas '" + var10002 + "' (" + WP.GetPrivateValue(TA,"texturesByName",Map.class).size() + " sprites) has no missing texture sprite");
        } else {
            List<SpriteContents> list = new ArrayList();
            List<TextureAtlasSprite.Ticker> list1 = new ArrayList();
            Iterator var4 = SLP.regions().values().iterator();

            while(var4.hasNext()) {
                TextureAtlasSprite textureatlassprite = (TextureAtlasSprite)var4.next();
                list.add(textureatlassprite.contents());

                try {
                    textureatlassprite.uploadFirstFrame();
                } catch (Throwable var9) {
                    Throwable throwable = var9;
                    CrashReport crashreport = CrashReport.forThrowable(throwable, "Stitching texture atlas");
                    CrashReportCategory crashreportcategory = crashreport.addCategory("Texture being stitched together");
                    crashreportcategory.setDetail("Atlas path", WP.GetPrivateValue(TA,"location",ResourceLocation.class));
                    crashreportcategory.setDetail("Sprite", textureatlassprite);
                    throw new ReportedException(crashreport);
                }

                TextureAtlasSprite.Ticker textureatlassprite$ticker = textureatlassprite.createTicker();
                if (textureatlassprite$ticker != null) {
                    list1.add(textureatlassprite$ticker);
                }
            }

            WP.SetPrivateValue(TA,"sprites",List.copyOf(list));
            WP.SetPrivateValue(TA,"animatedTextures",List.copyOf(list1));
            ForgeHooksClient.onTextureStitchedPost(TA);
        }
    }*/

    @Override
    public void load(ResourceManager resourceManager) throws IOException {

    }

    @Override
    public void dumpContents(ResourceLocation resourceLocation, Path path) throws IOException {

    }

    @Override
    public void tick() {

    }
}
