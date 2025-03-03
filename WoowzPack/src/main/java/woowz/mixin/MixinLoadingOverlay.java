package woowz.mixin;


import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woowz.StaticValues;
import woowz.WP;
import woowz.pack;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

@Mixin(LoadingOverlay.class)
public class MixinLoadingOverlay {
    private static final ResourceLocation MOJANG_STUDIOS_LOGO_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/title/mojangstudios.png");
    private static final int LOGO_BACKGROUND_COLOR = FastColor.ARGB32.color(255, 239, 50, 61);
    private static final int LOGO_BACKGROUND_COLOR_DARK = FastColor.ARGB32.color(255, 0, 0, 0);
    private static final IntSupplier BRAND_BACKGROUND = () -> {
        return (Boolean)Minecraft.getInstance().options.darkMojangStudiosBackground().get() ? LOGO_BACKGROUND_COLOR_DARK : LOGO_BACKGROUND_COLOR;
    };
    private static final int LOGO_SCALE = 240;
    private static final float LOGO_QUARTER_FLOAT = 60.0F;
    private static final int LOGO_QUARTER = 60;
    private static final int LOGO_HALF = 120;
    private static final float LOGO_OVERLAP = 0.0625F;
    private static final float SMOOTHING = 0.95F;
    private static final long FADE_OUT_TIME = 1000L;
    private static final long FADE_IN_TIME = 500L;
    private float currentProgress;

    private static int replaceAlpha(int p_169325_, int p_169326_) {
        return p_169325_ & 16777215 | p_169326_ << 24;
    }

    private void drawProgressBar(GuiGraphics gui, int p_96184_, int p_96185_, int p_96186_, int p_96187_, float alpha) {
        int i = Mth.ceil((float)(p_96186_ - p_96184_ - 2) * this.currentProgress);
        int j = Math.round(alpha * 255.0F);
        int k = FastColor.ARGB32.color(j, 255, 255, 255);
        gui.fill(p_96184_ + 2, p_96185_ + 2, p_96184_ + i, p_96187_ - 2, k);
        gui.fill(p_96184_ + 1, p_96185_, p_96186_ - 1, p_96185_ + 1, k);
        gui.fill(p_96184_ + 1, p_96187_, p_96186_ - 1, p_96187_ - 1, k);
        gui.fill(p_96184_, p_96185_, p_96184_ + 1, p_96187_, k);
        gui.fill(p_96186_, p_96185_, p_96186_ - 1, p_96187_, k);
    }

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/gui/screens/LoadingOverlay;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V")
    protected void render(GuiGraphics gui, int p_282704_, int p_283650_, float p_283394_, CallbackInfo info) {
        info.cancel();

        LoadingOverlay LO = (LoadingOverlay)((Object)this);
        boolean fadeIn = WP.GetPrivateValue(LO,"fadeIn",boolean.class);
        long fadeInStart = WP.GetPrivateValue(LO,"fadeInStart",long.class);
        long fadeOutStart = WP.GetPrivateValue(LO,"fadeOutStart",long.class);
        ReloadInstance reload = WP.GetPrivateValue(LO,"reload",ReloadInstance.class);
        Consumer<Optional<Throwable>> onFinish = WP.GetPrivateValue(LO,"onFinish",Consumer.class);

        int i = gui.guiWidth();
        int j = gui.guiHeight();
        long k = Util.getMillis();
        if (fadeIn && fadeInStart == -1L) {
            WP.SetPrivateValue(LO,"fadeInStart",k);
        }

        float f = fadeOutStart > -1L ? (float)(k - fadeOutStart) / 1000.0F : -1.0F;
        float f1 = fadeInStart > -1L ? (float)(k - fadeInStart) / 500.0F : -1.0F;
        float f2;
        int l1;
        if (f >= 1.0F) {
            if (StaticValues.Minecraft.screen != null) {
                StaticValues.Minecraft.screen.render(gui, 0, 0, p_283394_);
            }

            l1 = Mth.ceil((1.0F - Mth.clamp(f - 1.0F, 0.0F, 1.0F)) * 255.0F);
            gui.fill(RenderType.guiOverlay(), 0, 0, i, j, replaceAlpha(BRAND_BACKGROUND.getAsInt(), l1));
            f2 = 1.0F - Mth.clamp(f - 1.0F, 0.0F, 1.0F);
        } else if (fadeIn) {
            if (StaticValues.Minecraft.screen != null && f1 < 1.0F) {
                StaticValues.Minecraft.screen.render(gui, p_282704_, p_283650_, p_283394_);
            }

            l1 = Mth.ceil(Mth.clamp((double)f1, 0.15, 1.0) * 255.0);
            gui.fill(RenderType.guiOverlay(), 0, 0, i, j, replaceAlpha(BRAND_BACKGROUND.getAsInt(), l1));
            f2 = Mth.clamp(f1, 0.0F, 1.0F);
        } else {
            l1 = BRAND_BACKGROUND.getAsInt();
            float f3 = (float)(l1 >> 16 & 255) / 255.0F;
            float f4 = (float)(l1 >> 8 & 255) / 255.0F;
            float f5 = (float)(l1 & 255) / 255.0F;
            GlStateManager._clearColor(f3, f4, f5, 1.0F);
            GlStateManager._clear(16384, Minecraft.ON_OSX);
            f2 = 1.0F;
        }

        l1 = (int)((double)gui.guiWidth() * 0.5);
        int k2 = (int)((double)gui.guiHeight() * 0.5);
        double d1 = Math.min((double)gui.guiWidth() * 0.75, (double)gui.guiHeight()) * 0.25;
        int i1 = (int)(d1 * 0.5);
        double d0 = d1 * 4.0;
        int j1 = (int)(d0 * 0.5);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(770, 1);
        gui.setColor(1.0F, 1.0F, 1.0F, f2);
        gui.blit(MOJANG_STUDIOS_LOGO_LOCATION, l1 - j1, k2 - i1, j1, (int)d1, -0.0625F, 0.0F, 120, 60, 120, 120);
        gui.blit(MOJANG_STUDIOS_LOGO_LOCATION, l1, k2 - i1, j1, (int)d1, 0.0625F, 60.0F, 120, 60, 120, 120);
        gui.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        int k1 = (int)((double)gui.guiHeight() * 0.8325);
        float f6 = reload.getActualProgress();
        this.currentProgress = Mth.clamp(this.currentProgress * 0.95F + f6 * 0.050000012F, 0.0F, 1.0F);
        if (f < 1.0F) {
            this.drawProgressBar(gui, i / 2 - j1, k1 - 5, i / 2 + j1, k1 + 5, 1.0F - Mth.clamp(f, 0.0F, 1.0F));
        }

        if (f >= 2.0F) {
            StaticValues.Minecraft.setOverlay((Overlay)null);
        }

        if (fadeOutStart == -1L && reload.isDone() && (!fadeIn || f1 >= 2.0F)) {
            WP.SetPrivateValue(LO,"fadeOutStart",Util.getMillis());

            try {
                reload.checkExceptions();
                onFinish.accept(Optional.empty());
            } catch (Throwable var23) {
                Throwable throwable = var23;
                onFinish.accept(Optional.of(throwable));
            }
            pack.ResourcePackUpdated();

            if (StaticValues.Minecraft.screen != null) {
                StaticValues.Minecraft.screen.init(StaticValues.Minecraft, gui.guiWidth(), gui.guiHeight());
            }
        }

    }
}
