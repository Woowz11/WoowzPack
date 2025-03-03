package woowz.mixin;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.language.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.minecraft.client.Minecraft.checkModStatus;

@Mixin(Minecraft.class)
public class MixinMinecraft {
    @Inject(at = @At(value = "HEAD"), cancellable = true, method = "Lnet/minecraft/client/Minecraft;createTitle()Ljava/lang/String;")
    protected void createTitle(CallbackInfoReturnable<String> info) {
        info.cancel();

        Minecraft M = (Minecraft)((Object)this);

        String Result = I18n.get("title", new Object[0]);
        String R_F = "";
        String R_V = SharedConstants.getCurrentVersion().getName();
        String R_L = "";
        String R_T = "";
        if (checkModStatus().shouldReportAsModified()) {
            R_F = I18n.get("title.forge", new Object[0]);
        }

        ClientPacketListener clientpacketlistener = M.getConnection();
        if (clientpacketlistener != null && clientpacketlistener.getConnection().isConnected()) {
            R_L = I18n.get("title.line", new Object[0]);
            ServerData serverdata = M.getCurrentServer();
            if (M.getSingleplayerServer() != null && !M.getSingleplayerServer().isPublished()) {
                R_T = I18n.get("title.singleplayer", new Object[0]);
            } else if (serverdata != null && serverdata.isRealm()) {
                R_T = I18n.get("title.multiplayer.realms", new Object[0]);
            } else if (M.getSingleplayerServer() != null || serverdata != null && serverdata.isLan()) {
                R_T = I18n.get("title.multiplayer.lan", new Object[0]);
            } else {
                R_T = I18n.get("title.multiplayer.other", new Object[0]);
            }
        }

        String result = Result.replaceAll("\\{forge}",R_F).replaceAll("\\{version}",R_V).replaceAll("\\{line}",R_L).replaceAll("\\{connection}",R_T);
        if(result=="title"){ /*Я хз почему это не работает*/
            result = "Minecraft* Forge "+R_V+" - Loading...";
        }
        info.setReturnValue(result);
    }
}
