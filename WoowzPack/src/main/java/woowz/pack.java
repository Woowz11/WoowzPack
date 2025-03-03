package woowz;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(StaticValues.ModID)
public class pack {

    public pack() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        modEventBus.addListener(this::commonSetup);

        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        WP.Log("Woowzpack loaded!");
        StaticValues.Minecraft = Minecraft.getInstance();
        StaticValues.ResourceManager = StaticValues.Minecraft.getResourceManager();
        StaticValues.TextureManager = StaticValues.Minecraft.getTextureManager();
        ResourcePackUpdated();
    }

    public static void ResourcePackUpdated(){
        WP.Log("Update Woowzpack Resources!");
        WR.UpdateJsonObjects();
        StaticValues.Minecraft.updateTitle();
    }
}
