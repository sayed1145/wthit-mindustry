package wthit;

import arc.Core;
import arc.struct.ObjectMap;
import wthit.api.WthitApi;

/** 所有设置项与默认值，统一以 "wthit-" 为前缀存入游戏设置。 */
public class Cfg{
    public static final ObjectMap<String, Object> defaults = new ObjectMap<>();

    static{
        d("enabled", true);
        d("theme", 0);
        d("scale", 100);
        d("alpha", 85);
        d("x", 50);
        d("y", 1);
        d("desktoptarget", 0);   // 0 光标 1 屏幕中心
        d("mobiletarget", 0);    // 0 点按 1 屏幕中心 2 按住
        d("duration", 6);
        d("highlight", true);
        d("range", true);
        d("anim", true);
        d("units", true);
        d("blocks", true);
        d("ores", true);
        d("floor", false);
        d("enemy", false);
        d("hidebuild", false);
        d("details", false);
        d("modname", true);
        d("debug", false);
        for(String p : WthitApi.plugins) d("plugin-" + p, true);
    }

    private static void d(String k, Object v){
        defaults.put(k, v);
    }

    public static boolean is(String key){
        return Core.settings.getBool("wthit-" + key, (Boolean)defaults.get(key, Boolean.FALSE));
    }

    public static int num(String key){
        return Core.settings.getInt("wthit-" + key, (Integer)defaults.get(key, 0));
    }

    public static void set(String key, Object value){
        Core.settings.put("wthit-" + key, value);
    }

    public static void load(){
        for(ObjectMap.Entry<String, Object> e : defaults){
            Core.settings.defaults("wthit-" + e.key, e.value);
        }
    }
}
