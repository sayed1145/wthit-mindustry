package wthit;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.scene.Element;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.layout.Scl;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.gen.Icon;
import mindustry.graphics.Pal;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.BaseDialog;
import mindustry.ui.dialogs.SettingsMenuDialog.SettingsTable;
import wthit.api.Tooltip;
import wthit.api.WthitApi;
import wthit.hud.Hud;
import wthit.hud.Renderer;

import static mindustry.Vars.*;

/** 设置 → WTHIT 信息显示。所有功能均可在此调试。 */
public class SettingsUI{

    public static void register(){
        ui.settings.addCategory("@wthit.category", Icon.zoom, SettingsUI::build);
    }

    static void build(SettingsTable t){
        section(t, "preview");
        t.pref(new Custom("wthit-preview", table -> table.add(new Preview()).size(420f, 190f).pad(4f).row()));

        section(t, "appearance");
        t.checkPref("wthit-enabled", true);
        t.sliderPref("wthit-theme", 0, 0, 3, 1, i -> Fmt.t("theme." + wthit.hud.Theme.ids[i]));
        t.textPref("wthit-c-bg", "100010");
        t.textPref("wthit-c-start", "5000ff");
        t.textPref("wthit-c-end", "28007f");
        t.textPref("wthit-c-font", "a0a0a0");
        t.sliderPref("wthit-scale", 100, 50, 200, 5, i -> i + "%");
        t.sliderPref("wthit-alpha", 85, 0, 100, 5, i -> i + "%");
        t.sliderPref("wthit-x", 50, 0, 100, 1, i -> i + "%");
        t.sliderPref("wthit-y", 1, 0, 100, 1, i -> i + "%");
        button(t, "drag", Icon.move, () -> dragDialog(t));
        t.checkPref("wthit-anim", true);
        t.checkPref("wthit-modname", true);

        section(t, "behavior");
        t.sliderPref("wthit-desktoptarget", 0, 0, 1, 1, i -> Fmt.t("target.desktop." + i));
        t.sliderPref("wthit-mobiletarget", 0, 0, 2, 1, i -> Fmt.t("target.mobile." + i));
        t.sliderPref("wthit-duration", 6, 1, 31, 1, i -> i >= 31 ? Fmt.t("forever") : i + Fmt.t("sec"));
        t.checkPref("wthit-details", false);
        t.checkPref("wthit-highlight", true);
        t.checkPref("wthit-range", true);
        t.checkPref("wthit-hidebuild", false);
        t.checkPref("wthit-blocks", true);
        t.checkPref("wthit-units", true);
        t.checkPref("wthit-ores", true);
        t.checkPref("wthit-floor", false);
        t.checkPref("wthit-enemy", false);

        section(t, "plugins");
        for(String p : WthitApi.plugins) t.checkPref("wthit-plugin-" + p, true);

        section(t, "debugging");
        t.checkPref("wthit-debug", false);
        button(t, "copy", Icon.copy, () -> {
            Core.app.setClipboardText(report());
            ui.showInfoFade(Fmt.t("copied"));
        });
        // “恢复默认”由游戏设置页底部自带按钮提供
    }

    static String report(){
        StringBuilder b = new StringBuilder("WTHIT for Mindustry " + WthitMod.version + "\n");
        b.append("game build ").append(mindustry.core.Version.buildString()).append(" | mobile=").append(mobile)
            .append(" | screen ").append(Core.graphics.getWidth()).append('x').append(Core.graphics.getHeight())
            .append(" | scl ").append(Scl.scl(1f)).append(" | providers ").append(WthitApi.count()).append('\n');
        for(String key : Cfg.defaults.keys().toSeq().sort()){
            Object def = Cfg.defaults.get(key);
            b.append(key).append('=').append(def instanceof Boolean ? String.valueOf(Cfg.is(key)) : String.valueOf(Cfg.num(key))).append('\n');
        }
        if(Hud.instance != null) b.append(Hud.instance.debugInfo);
        return b.toString();
    }

    static void section(SettingsTable t, String key){
        t.pref(new Custom("wthit-section-" + key, table -> {
            table.add("@wthit.section." + key).color(Pal.accent).left().padTop(18f).row();
            table.image().color(Pal.accent).height(3f).growX().padBottom(4f).row();
        }));
    }

    static void button(SettingsTable t, String key, arc.scene.style.Drawable icon, Runnable run){
        t.pref(new Custom("wthit-button-" + key, table ->
            table.button("@wthit.button." + key, icon, Styles.flatt, 24f, run).size(320f, 48f).marginLeft(10f).pad(4f).row()));
    }

    static class Custom extends SettingsTable.Setting{
        final arc.func.Cons<SettingsTable> cons;

        Custom(String name, arc.func.Cons<SettingsTable> cons){
            super(name);
            this.cons = cons;
        }

        @Override
        public void add(SettingsTable table){
            cons.get(table);
        }
    }

    static Tooltip sample(){
        Tooltip tip = new Tooltip();
        tip.icon = Blocks.siliconSmelter.uiIcon;
        tip.title = Blocks.siliconSmelter.localizedName;
        tip.bar(Fmt.t("health"), "160 / 160", 1f, arc.graphics.Color.valueOf("c0392b"));
        tip.bar(Fmt.t("progress"), "64%", 0.64f, Pal.accent);
        tip.icons(Fmt.t("output")).add(Items.silicon.uiIcon, "1.5 / 1.5" + Fmt.t("persec"));
        tip.text(Fmt.t("efficiency"), "100%", arc.graphics.Color.valueOf("7ee787"));
        return tip;
    }

    /** 设置页内的实时预览。 */
    static class Preview extends Element{
        Tooltip tip;

        @Override
        public void draw(){
            if(tip == null) tip = sample();
            float scale = Cfg.num("scale") / 100f;
            Renderer.measure(tip, scale);
            float fit = Math.min(1f, Math.min(width / Renderer.width, height / Renderer.height));
            if(fit < 1f){
                scale *= fit;
                Renderer.measure(tip, scale);
            }
            Renderer.draw(tip, x + (width - Renderer.width) / 2f, y + (height - Renderer.height) / 2f, Renderer.width, Renderer.height, scale, parentAlpha);
            Draw.reset();
        }
    }

    /** 全屏拖动调整位置，桌面和触屏都可用。 */
    static void dragDialog(SettingsTable settings){
        BaseDialog d = new BaseDialog("@wthit.button.drag");
        Element area = new Element(){
            final Tooltip tip = sample();

            @Override
            public void draw(){
                float scale = Cfg.num("scale") / 100f;
                Renderer.measure(tip, scale);
                float[] p = Hud.position(Renderer.width, Renderer.height);
                Renderer.draw(tip, p[0], p[1], Renderer.width, Renderer.height, scale, 1f);
                Draw.reset();
            }
        };
        area.touchable = Touchable.enabled;
        area.addListener(new InputListener(){
            void move(InputEvent event){
                float sw = Core.scene.getWidth(), sh = Core.scene.getHeight();
                float w = Renderer.width, h = Renderer.height;
                float px = (event.stageX - w / 2f) / Math.max(1f, sw - w);
                float top = sh - Core.scene.marginTop - 4f, bottom = Core.scene.marginBottom + 4f;
                float py = (top - h / 2f - event.stageY) / Math.max(1f, top - bottom - h);
                Cfg.set("x", arc.math.Mathf.clamp(Math.round(px * 100), 0, 100));
                Cfg.set("y", arc.math.Mathf.clamp(Math.round(py * 100), 0, 100));
            }

            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, arc.input.KeyCode button){
                move(event);
                return true;
            }

            @Override
            public void touchDragged(InputEvent event, float x, float y, int pointer){
                move(event);
            }
        });
        d.cont.add("@wthit.drag.hint").row();
        d.cont.add(area).grow();
        d.addCloseButton();
        d.hidden(settings::rebuild); // 让位置滑块显示拖动后的新数值
        d.show();
    }
}
