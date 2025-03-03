package woowz;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.checkerframework.checker.units.qual.N;
import org.lwjgl.opengl.GL11;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;

public class WP {
    /*Получить приватную переменную*/
    public static <T> T GetPrivateValue(Object Comp, String ValueName, Class<T> fieldType){
        try {
            Field ClassField = Comp.getClass().getDeclaredField(ValueName);
            ClassField.setAccessible(true);
            Object value = ClassField.get(Comp);
            if (fieldType.isPrimitive()) {
                if(fieldType.getName().equals("boolean")) {
                    return (T)(Boolean)value;
                } else if (fieldType.getName().equals("long")) {
                    return (T)(Long)value;
                }
                return fieldType.cast(value);
            } else {
                return fieldType.cast(value);
            }
        } catch (NoSuchFieldException | IllegalAccessException e){
            WP.LogError("Can't get private ("+fieldType.getName()+") value"+e.getMessage());
            return null;
        }
    }

    /*Установить приватную переменную*/
    public static <T> void SetPrivateValue(Object Comp, String ValueName, T Value){
        try {
            Field ClassField = Comp.getClass().getDeclaredField(ValueName);
            ClassField.setAccessible(true);
            ClassField.set(Comp,Value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            WP.LogError("Can't set private ("+Value.getClass().getName()+") value"+e.getMessage());
        }
    }

    /*Вызвать приватную функцию*/
    public static void RunPrivateVoid(Object Comp, String VoidName, String[] Args){
        try {
            Method privateMethod = Comp.getClass().getDeclaredMethod(VoidName, String[].class);
            privateMethod.setAccessible(true);
            privateMethod.invoke(Comp, (Object) Args);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            WP.LogError("Can't run private void " + VoidName + ": " + e.getMessage());
        }
    }
    public static void RunPrivateVoid(Object Comp, String VoidName){
        RunPrivateVoid(Comp,VoidName,null);
    }

    /*Вызвать приватную функцию (возвращаемую)*/
    public static Object RunPrivateVoidWithResult(Object Comp, String VoidName, String[] Args){
        try {
            Method privateMethod = Comp.getClass().getDeclaredMethod(VoidName, String[].class);
            privateMethod.setAccessible(true);
            Object result = privateMethod.invoke(Comp, (Object) Args);
            return result;
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            WP.LogError("Can't run private void (with return) " + VoidName + ": " + e.getMessage());
        }
        return null;
    }

    /*Получить ресурсы из других модификаций*/
    public static ResourceLocation ResourceLocationwithCustomNamespace(String Namespace, String Path){
        try {
            Class<?> resourceLocationClass = ResourceLocation.class;
            Method createUntrustedMethod = resourceLocationClass.getDeclaredMethod("createUntrusted", String.class, String.class);
            createUntrustedMethod.setAccessible(true);
            ResourceLocation result = (ResourceLocation) createUntrustedMethod.invoke(null, Namespace, Path);
            return result;
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            WP.LogError("Can't get ResourceLocation ("+Path+") from ("+Namespace+") " + e.getMessage());
        }
        return null;
    }

    /*================================================================================================================*/
    /*[Конвертирование]*/

    /*================================================================================================================*/
    /*[Получение данных из ресурсов]*/

    /*Объеденить JsonObject*/
    public static JsonObject MergeJsonsObjects(JsonObject Base, JsonObject Extra){
        for (String key : Base.keySet()) {
            JsonElement element = Base.get(key);
            if (!Extra.has(key)) {
                Extra.add(key, element);
            }
        }
        return Extra;
    }

    /*Получение умного JSON для текстур пака*/
    public static JsonObject LoadWRJson(String Path){
        ResourceLocation RL_TexturePack = ResourceLocation.withDefaultNamespace(Path+".json");
        JsonObject JO_TexturePack = WP.GetJsonFromRL(RL_TexturePack);

        ResourceLocation RL_Vanilla = WP.ResourceLocationwithCustomNamespace(StaticValues.ModID,Path+".json");
        JsonObject JO_Vanilla = WP.GetJsonFromRL(RL_Vanilla);

        if(JO_Vanilla==null){
            WP.LogError("Can't load Json from Vanilla!");
            return null;
        }
        if(JO_TexturePack==null){
            return JO_Vanilla;
        }

        return WP.MergeJsonsObjects(JO_Vanilla,JO_TexturePack);
    }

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
    /*Получить BOOL из JSON*/
    public static boolean GetBool(JsonObject JO, String ValueName){
        boolean ErrorReturnValue = false;
        if(JO==null){return ErrorReturnValue;}
        if(!JO.has(ValueName)){
            WP.LogError("JSON not has ("+ValueName+") type (BOOL)!");
            return ErrorReturnValue;
        }

        return JO.get(ValueName).getAsBoolean();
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
