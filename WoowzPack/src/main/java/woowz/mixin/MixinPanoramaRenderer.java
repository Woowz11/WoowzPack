package woowz.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import woowz.StaticValues;
import woowz.WP;
import woowz.WR;

@Mixin(PanoramaRenderer.class)
public class MixinPanoramaRenderer {

    private static final ResourceLocation PANORAMA_OVERLAY = ResourceLocation.withDefaultNamespace("textures/gui/title/background/panorama_overlay.png");
    private float spin;
    private float spin2 = 0.1231f;

    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/renderer/PanoramaRenderer;render(Lnet/minecraft/client/gui/GuiGraphics;IIFF)V")
    public void render(GuiGraphics gui, int x, int y, float p_110004_, float spinspeed, CallbackInfo info) {
        info.cancel();

        PanoramaRenderer PR = (PanoramaRenderer)((Object)this);

        boolean Options_SpinSpeed_enabled = WP.GetBool(WR.OPTIONS_JSON,"panorama_spin");
        float Options_SpinSpeed = WP.GetFloat(WR.OPTIONS_JSON,"panorama_spin_default");
        if(Options_SpinSpeed_enabled){
            Options_SpinSpeed *= StaticValues.Minecraft.options.panoramaSpeed().get();
        }

        float rotspeed = spinspeed * Options_SpinSpeed;
        spin = wrap(spin + rotspeed * 0.1F, 360.0F);
        if(spin2==0.1231f){spin2 = WP.GetFloat(WR.OTHER_JSON,"panorama_rotation");}
        spin2 = spin2 + WP.GetFloat(WR.OTHER_JSON,"panorama_rotation_speed");
        WP.GetPrivateValue(PR,"cubeMap", CubeMap.class).render(StaticValues.Minecraft, spin2, -spin, p_110004_);
        RenderSystem.enableBlend();
        gui.setColor(1.0F, 1.0F, 1.0F, p_110004_);
        gui.blit(PANORAMA_OVERLAY, 0, 0, x, y, 0.0F, 0.0F, 16, 128, 16, 128);
        gui.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    private static float wrap(float p_249058_, float p_249548_) {
        return p_249058_ > p_249548_ ? p_249058_ - p_249548_ : p_249058_;
    }
}
