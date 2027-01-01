package wthit;

import arc.Core;
import arc.util.Strings;
import mindustry.core.UI;

public class Fmt{
    public static String t(String key){
        return Core.bundle.get("wthit." + key);
    }

    public static String f(String key, Object... args){
        return Core.bundle.format("wthit." + key, args);
    }

    /** 最多两位小数，大数使用游戏自带的 k/m 缩写。 */
    public static String n(float v){
        if(Float.isInfinite(v) || Float.isNaN(v)) return "∞";
        if(Math.abs(v) >= 10000) return UI.formatAmount((long)v);
        return Strings.autoFixed(v, Math.abs(v) >= 100 ? 0 : Math.abs(v) >= 10 ? 1 : 2);
    }

    public static String signed(float v){
        return (v >= 0 ? "+" : "") + n(v);
    }

    public static String pct(float v){
        return Math.round(v * 100) + "%";
    }

    public static String perSec(float v){
        return n(v) + t("persec");
    }

    public static String time(float seconds){
        if(Float.isInfinite(seconds) || Float.isNaN(seconds) || seconds > 359999) return "∞";
        if(seconds < 60) return n(Math.round(seconds * 10) / 10f) + t("sec");
        int s = (int)seconds;
        return (s / 60) + ":" + (s % 60 < 10 ? "0" : "") + (s % 60);
    }

    /** 转义玩家输入中的颜色标记。 */
    public static String esc(String s){
        return s.replace("[", "[[");
    }
}
