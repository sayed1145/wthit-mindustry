package wthit.hud;

import arc.Core;
import arc.graphics.Color;
import wthit.Cfg;

/** 主题数值与原版 WTHIT 的 waila_themes/*.json 保持一致。 */
public class Theme{
    public final Color background, gradientStart, gradientEnd, font, title;

    Theme(String bg, String start, String end, String font){
        this.background = Color.valueOf(bg);
        this.gradientStart = Color.valueOf(start);
        this.gradientEnd = Color.valueOf(end);
        this.font = Color.valueOf(font);
        this.title = Color.valueOf("ffffff");
    }

    public static final String[] ids = {"vanilla", "dark", "mindustry", "custom"};

    static final Theme vanilla = new Theme("100010", "5000ff", "28007f", "a0a0a0");
    static final Theme dark = new Theme("131313", "383838", "242424", "a0a0a0");
    static final Theme mindustry = new Theme("16161c", "ffd37f", "d4816b", "b4b4bc");
    static final Theme custom = new Theme("100010", "5000ff", "28007f", "a0a0a0");

    public static Theme current(){
        int i = Cfg.num("theme");
        if(i == 1) return dark;
        if(i == 2) return mindustry;
        if(i == 3){
            parse(custom.background, "wthit-c-bg", vanilla.background);
            parse(custom.gradientStart, "wthit-c-start", vanilla.gradientStart);
            parse(custom.gradientEnd, "wthit-c-end", vanilla.gradientEnd);
            parse(custom.font, "wthit-c-font", vanilla.font);
            return custom;
        }
        return vanilla;
    }

    private static void parse(Color out, String key, Color fallback){
        String s = Core.settings.getString(key, "").replace("#", "").trim();
        if(s.matches("[0-9a-fA-F]{6}")) Color.valueOf(out, s);
        else out.set(fallback);
    }
}
