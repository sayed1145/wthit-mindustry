package wthit.api;

import arc.graphics.Color;
import arc.graphics.g2d.TextureRegion;
import arc.struct.Seq;

/** 一个提示框的内容模型。Provider 只负责往里填数据，渲染由 HUD 完成。 */
public class Tooltip{
    public TextureRegion icon;
    public String title = "";
    public String subtitle;
    public String modName = "Mindustry";
    public final Seq<Line> lines = new Seq<>();

    public static abstract class Line{}

    /** “标签: 数值” 文本行。label 为 null 时只显示数值。 */
    public static class Text extends Line{
        public String label, value;
        public Color color;
    }

    /** 进度条行。 */
    public static class Bar extends Line{
        public String label, value;
        public float fraction;
        public final Color color = new Color();
    }

    /** 图标 + 数量的流式排列（物品、配方、状态效果）。 */
    public static class Icons extends Line{
        public String label;
        public final Seq<Entry> entries = new Seq<>();

        public Icons add(TextureRegion region, String text){
            return add(region, text, null);
        }

        public Icons add(TextureRegion region, String text, Color color){
            Entry e = new Entry();
            e.region = region;
            e.text = text == null ? "" : text;
            e.color = color;
            entries.add(e);
            return this;
        }
    }

    public static class Entry{
        public TextureRegion region;
        public String text;
        public Color color;
    }

    public void text(String label, String value){
        text(label, value, null);
    }

    public void text(String label, String value, Color color){
        Text t = new Text();
        t.label = label;
        t.value = value;
        t.color = color;
        lines.add(t);
    }

    public void bar(String label, String value, float fraction, Color color){
        Bar b = new Bar();
        b.label = label;
        b.value = value;
        b.fraction = Float.isNaN(fraction) ? 0f : Math.max(0f, Math.min(1f, fraction));
        b.color.set(color);
        lines.add(b);
    }

    public Icons icons(String label){
        Icons i = new Icons();
        i.label = label;
        lines.add(i);
        return i;
    }
}
