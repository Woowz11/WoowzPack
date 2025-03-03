package woowz;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

public class WR {
    public static JsonObject OTHER_JSON;
    public static JsonObject OPTIONS_JSON;

    public static void UpdateJsonObjects(){
        if(StaticValues.ResourceManager!=null) {
            OTHER_JSON = WP.LoadWRJson("woowzpack/other");
            OPTIONS_JSON = WP.LoadWRJson("woowzpack/options");
        }
    }
}
