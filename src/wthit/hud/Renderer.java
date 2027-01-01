package wthit.hud;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Font;
import arc.graphics.g2d.GlyphLayout;
import arc.scene.ui.layout.Scl;
import arc.util.Align;
import mindustry.ui.Fonts;
import wthit.Cfg;
import wthit.api.Tooltip;

/** 以原版 WTHIT 的外观绘制提示框：深紫底、1px 缺角、渐变内边框、左侧图标、右侧组件。 */
public class Renderer{
    private static final GlyphLayout layout = new GlyphLayout();
    private static final Color tmp = new Color(), tmp2 = new Color(), modColor = Color.valueOf("5555ff");

    private static float s, ts;       // 像素单位 / 文字缩放
    private static float line, small;
    private static float alpha;

    /** 测量结果 */
    public static float width, height;

    private static Font font(){
        return Fonts.outline;
    }

    private static void prepare(float scale){
        s = Scl.scl(1f) * scale;
        ts = scale * 0.82f;
        line = 19f * s;
        small = 17f * s;
    }

    private static float textWidth(String text, float scale){
        Font f = font();
        float ox = f.getScaleX(), oy = f.getScaleY();
        f.getData().setScale(scale);
        layout.setText(f, text);
        f.getData().setScale(ox, oy);
        return layout.width;
    }

    private static void text(String text, float x, float cy, Color color, float scale, int align){
        Font f = font();
        float ox = f.getScaleX(), oy = f.getScaleY();
        boolean integer = f.usesIntegerPositions();
        f.getData().setScale(scale);
        f.setUseIntegerPositions(false);
        layout.setText(f, text);
        float dx = (align & Align.right) != 0 ? x - layout.width : (align & Align.center) != 0 ? x - layout.width / 2f : x;
        f.setColor(color.r, color.g, color.b, color.a * alpha);
        f.draw(text, dx, cy + layout.height / 2f);
        f.setColor(Color.white);
        f.getData().setScale(ox, oy);
        f.setUseIntegerPositions(integer);
    }

    private static float iconsHeight(Tooltip.Icons icons, float maxW){
        float x = labelWidth(icons), rows = 1;
        for(Tooltip.Entry e : icons.entries){
            float w = entryWidth(e);
            if(x > 0 && x + w > maxW){
                rows++;
                x = 0;
            }
            x += w;
        }
        return rows * line;
    }

    private static float labelWidth(Tooltip.Icons icons){
        return icons.label == null ? 0f : textWidth(icons.label + ": ", ts);
    }

    private static float entryWidth(Tooltip.Entry e){
        float w = e.region == null ? 0f : 18f * s;
        if(!e.text.isEmpty()) w += textWidth(e.text, ts) + 3f * s;
        return w + 5f * s;
    }

    /** 计算提示框尺寸，写入 {@link #width} / {@link #height}。 */
    public static void measure(Tooltip tip, float scale){
        prepare(scale);
        float pad = 8f * s;
        float iconSpace = tip.icon == null ? 0f : 40f * s;
        float max = 360f * s;
        float w = textWidth(tip.title, scale);
        if(tip.subtitle != null) w = Math.max(w, textWidth(tip.subtitle, ts));
        if(Cfg.is("modname")) w = Math.max(w, textWidth(tip.modName, ts));

        for(Tooltip.Line l : tip.lines){
            if(l instanceof Tooltip.Text t){
                w = Math.max(w, textWidth((t.label == null ? "" : t.label + ": ") + t.value, ts));
            }else if(l instanceof Tooltip.Bar b){
                w = Math.max(w, Math.max(180f * s, textWidth(b.label, ts) + textWidth(b.value, ts) + 24f * s));
            }else if(l instanceof Tooltip.Icons i){
                float sum = labelWidth(i);
                for(Tooltip.Entry e : i.entries) sum += entryWidth(e);
                w = Math.max(w, Math.min(sum, 230f * s));
            }
        }
        w = Math.min(w, max);

        float h = line;
        if(tip.subtitle != null) h += small;
        for(Tooltip.Line l : tip.lines){
            if(l instanceof Tooltip.Icons i) h += iconsHeight(i, w);
            else if(l instanceof Tooltip.Bar) h += line + 1f * s;
            else h += small;
        }
        if(Cfg.is("modname")) h += line;
        h = Math.max(h, tip.icon == null ? 0f : 34f * s);

        width = w + iconSpace + pad * 2;
        height = h + pad * 2;
    }

    /** 渐变主题背景（对应 GradientTheme）。 */
    public static void background(float x, float y, float w, float h, float scale, float a){
        Theme t = Theme.current();
        float p = Math.max(1f, Math.round(Scl.scl(2f) * scale));
        Draw.color(t.background, a);
        // 缺角矩形
        fill(x + p, y, w - p * 2, h);
        fill(x, y + p, p, h - p * 2);
        fill(x + w - p, y + p, p, h - p * 2);

        float bx = x + p, by = y + p, bw = w - p * 2, bh = h - p * 2;
        float top = tmp.set(t.gradientStart).a(Math.min(1f, a + 0.15f)).toFloatBits();
        float bottom = tmp2.set(t.gradientEnd).a(Math.min(1f, a + 0.15f)).toFloatBits();
        Draw.color();
        Fill.quad(bx, by, bottom, bx + p, by, bottom, bx + p, by + bh, top, bx, by + bh, top);
        Fill.quad(bx + bw - p, by, bottom, bx + bw, by, bottom, bx + bw, by + bh, top, bx + bw - p, by + bh, top);
        Draw.color(t.gradientStart, Math.min(1f, a + 0.15f));
        fill(bx + p, by + bh - p, bw - p * 2, p);
        Draw.color(t.gradientEnd, Math.min(1f, a + 0.15f));
        fill(bx + p, by, bw - p * 2, p);
        Draw.color();
    }

    private static void fill(float x, float y, float w, float h){
        Fill.rect(x + w / 2f, y + h / 2f, w, h);
    }

    /** @param x 左下角 */
    public static void draw(Tooltip tip, float x, float y, float w, float h, float scale, float fade){
        prepare(scale);
        alpha = fade;
        Theme theme = Theme.current();
        background(x, y, w, h, scale, Cfg.num("alpha") / 100f * fade);

        float pad = 8f * s;
        float cx = x + pad;
        float cw = w - pad * 2;
        if(tip.icon != null){
            float size = 32f * s;
            float ratio = (float)tip.icon.width / Math.max(1, tip.icon.height);
            Draw.color(1f, 1f, 1f, fade);
            Draw.rect(tip.icon, cx + size / 2f, y + h - pad - size / 2f - 1f * s, ratio >= 1 ? size : size * ratio, ratio >= 1 ? size / ratio : size);
            Draw.color();
            cx += 40f * s;
            cw -= 40f * s;
        }

        float cy = y + h - pad;
        text(tip.title, cx, cy - line / 2f, theme.title, scale, Align.left);
        cy -= line;
        if(tip.subtitle != null){
            text(tip.subtitle, cx, cy - small / 2f, theme.font, ts, Align.left);
            cy -= small;
        }

        for(Tooltip.Line l : tip.lines){
            if(l instanceof Tooltip.Text t){
                float tx = cx;
                if(t.label != null){
                    text(t.label + ": ", tx, cy - small / 2f, theme.font, ts, Align.left);
                    tx += textWidth(t.label + ": ", ts);
                }
                text(t.value, tx, cy - small / 2f, t.color != null ? t.color : t.label == null ? theme.font : Color.white, ts, Align.left);
                cy -= small;
            }else if(l instanceof Tooltip.Bar b){
                float bh = line - 2f * s, by = cy - line + 0.5f * s;
                Draw.color(0f, 0f, 0f, 0.55f * fade);
                fill(cx, by, cw, bh);
                Draw.color(b.color, fade);
                fill(cx + s, by + s, (cw - 2 * s) * b.fraction, bh - 2 * s);
                Draw.color(1f, 1f, 1f, 0.16f * fade);
                fill(cx + s, by + bh / 2f, (cw - 2 * s) * b.fraction, bh / 2f - s);
                Draw.color();
                text(b.label, cx + 5f * s, by + bh / 2f, Color.white, ts, Align.left);
                text(b.value, cx + cw - 5f * s, by + bh / 2f, Color.white, ts, Align.right);
                cy -= line + 1f * s;
            }else if(l instanceof Tooltip.Icons i){
                float ix = 0;
                if(i.label != null){
                    text(i.label + ": ", cx, cy - line / 2f, theme.font, ts, Align.left);
                    ix = labelWidth(i);
                }
                for(Tooltip.Entry e : i.entries){
                    float ew = entryWidth(e);
                    if(ix > 0 && ix + ew > cw + 1f){
                        cy -= line;
                        ix = 0;
                    }
                    float tx = cx + ix;
                    if(e.region != null){
                        Draw.color(1f, 1f, 1f, fade);
                        Draw.rect(e.region, tx + 8f * s, cy - line / 2f, 16f * s, 16f * s);
                        Draw.color();
                        tx += 18f * s;
                    }
                    if(!e.text.isEmpty()) text(e.text, tx, cy - line / 2f, e.color != null ? e.color : Color.white, ts, Align.left);
                    ix += ew;
                }
                cy -= line;
            }
        }

        if(Cfg.is("modname")){
            text(tip.modName, cx, cy - line / 2f, modColor, ts, Align.left);
        }
    }
}
