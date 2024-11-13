package woowz;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.util.Optional;

public class WP {
    /*Получить приватную переменную*/
    public static <T> T GetPrivateValue(Object Comp, String ValueName, Class<T> fieldType){
        try {
            Field ClassField = Comp.getClass().getDeclaredField(ValueName);
            ClassField.setAccessible(true);
            return fieldType.cast(ClassField.get(Comp));
        } catch (NoSuchFieldException | IllegalAccessException e){
            WP.LogError("Can't get private ("+fieldType.getName()+") value"+e.getMessage());
            return null;
        }
    }

    /*Установить приватную переменную типа FLOAT*/
    /*public static void SetPrivateValue(Object Comp, String ValueName, float Value){
        try {
            Field panoramaFadeField = Comp.getClass().getDeclaredField(ValueName);
            panoramaFadeField.setAccessible(true);
            panoramaFadeField.setFloat(Comp, Value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }*/

    /*================================================================================================================*/
    /*[Получение данных из ресурсов]*/

    /*Получить JSON данные из ResourceLocation*/
    public static JsonObject GetJsonFromRL(ResourceLocation RL) {
        if(RL==null){WP.LogError("Empty ResourceLocation in GetJsonFromRL()!"); return null;}
        try {
            Optional<Resource> optionalResource = StaticValues.ResourceManager.getResource(RL);
            if (optionalResource.isPresent()) {
                Resource resource = optionalResource.get();
                InputStream IS = resource.open();
                BufferedReader BR = new BufferedReader(new InputStreamReader(IS));
                JsonElement JE = new JsonParser().parse(BR);
                return JE.getAsJsonObject();
            }else{
                return null;
            }
        } catch (IOException e){
            WP.LogError("JSON resource can't read information!"+e.getMessage());
            return null;
        }
    }

    /*Получить FLOAT из JSON*/
    public static float GetFloat(JsonObject JO, String ValueName){
        float ErrorReturnValue = 0;
        if(JO==null){return ErrorReturnValue;}
        if(!JO.has(ValueName)){
            WP.LogError("JSON not has ("+ValueName+") type (FLOAT)!");
            return ErrorReturnValue;
        }

        return JO.get(ValueName).getAsFloat();
    }

    /*================================================================================================================*/

    /*Отправка сообщений в консоль*/
    public static void Log(Object Message){
        StaticValues.Logger.info(Message.toString());
    }
    public static void LogError(Object Message){
        StaticValues.Logger.error(Message.toString());
    }
    public static void LogWarning(Object Message){
        StaticValues.Logger.warn(Message.toString());
    }
}
