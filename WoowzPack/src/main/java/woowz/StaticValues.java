package woowz;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

public class StaticValues {
    public static final String ModID = "woowzpack";
    public static final Logger Logger = LogUtils.getLogger();
    public static Minecraft Minecraft;
    public static ResourceManager ResourceManager;
    public static TextureManager TextureManager;
}
