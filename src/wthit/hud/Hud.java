package wthit.hud;

import arc.Core;
import arc.Events;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.input.KeyBind;
import arc.input.KeyCode;
import arc.math.Mathf;
import arc.scene.Element;
import arc.scene.event.ClickListener;
import arc.scene.event.InputEvent;
import arc.scene.event.Touchable;
import arc.util.Time;
import mindustry.game.EventType;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.world.Tile;
import mindustry.world.blocks.defense.MendProjector;
import mindustry.world.blocks.defense.OverdriveProjector;
import mindustry.world.blocks.defense.turrets.Turret.TurretBuild;
import mindustry.world.blocks.distribution.ItemBridge.ItemBridgeBuild;
import wthit.Cfg;
import wthit.Fmt;
import wthit.api.Accessor;
import wthit.api.Tooltip;
import wthit.api.WthitApi;

import static mindustry.Vars.*;

/** HUD 元素 + 世界内高亮。 */
public class Hud extends Element{
    public static Hud instance;
    public static KeyBind toggleKey, detailsKey;

    public final Targeter targeter = new Targeter();
    private Tooltip tip;
    private Object target;
    private float fade, curW, curH, timer;
    private boolean mobileDetails;
    /** 调试信息（调试模式下显示） */
    public String debugInfo = "";

    public static void create(){
        toggleKey = KeyBind.add("wthit-toggle", KeyCode.o, "wthit");
        detailsKey = KeyBind.add("wthit-details", KeyCode.i);

        instance = new Hud();
        instance.name = "wthit-hud";
        ui.hudGroup.addChild(instance);
        Events.run(EventType.Trigger.draw, instance::drawWorld);
        Events.on(EventType.WorldLoadEvent.class, e -> instance.clearTarget());
        Events.run(EventType.Trigger.update, instance::tick);
    }

    Hud(){
        touchable = Touchable.disabled;
        // 手机端：点按提示框切换详细模式
        addListener(new ClickListener(){
            @Override
            public void clicked(InputEvent event, float x, float y){
                mobileDetails = !mobileDetails;
                targeter.keepAlive();
                timer = 999;
            }
        });
    }

    private void clearTarget(){
        target = null;
        tip = null;
        fade = 0;
        targeter.reset();
    }

    private boolean allowed(){
        return state.isGame() && Cfg.is("enabled") && ui.hudfrag.shown && !ui.minimapfrag.shown() && !Core.scene.hasDialog()
        && !(Cfg.is("hidebuild") && (control.input.isPlacing() || control.input.isBreaking() || !control.input.selectPlans.isEmpty()))
        && !control.input.config.isShown();
    }

    private void tick(){
        if(!state.isGame()){
            clearTarget();
            return;
        }
        if(!Core.scene.hasField() && !Core.scene.hasDialog() && Core.input.keyTap(toggleKey)){
            Cfg.set("enabled", !Cfg.is("enabled"));
            ui.showInfoFade(Fmt.t(Cfg.is("enabled") ? "toggled.on" : "toggled.off"));
        }
        targeter.update();

        boolean onSelf = mobile && touchable == Touchable.enabled && Core.input.isTouched() && Core.scene.getHoverElement() == this;
        Object next = allowed() ? (onSelf ? target : targeter.find()) : null;
        if(next != null && !valid(next)) next = null;

        timer += Time.delta;
        if(next != null && (next != target || timer >= 6f)){
            long start = Time.nanos();
            target = next;
            tip = build(next);
            timer = 0;
            if(Cfg.is("debug")) debug(next, Time.timeSinceNanos(start) / 1e6f);
        }
        if(next == null) target = null;

        float goal = next == null ? 0f : 1f;
        fade = Cfg.is("anim") ? Mathf.approachDelta(fade, goal, 0.16f) : goal;
        if(fade <= 0.001f) tip = null;

        visible = tip != null && allowed();
        touchable = mobile && visible && fade > 0.5f ? Touchable.enabled : Touchable.disabled;
        if(visible) layoutTip();
    }

    private boolean valid(Object o){
        if(o instanceof Building b) return b.isValid();
        if(o instanceof Unit u) return u.isAdded() && !u.dead;
        return true;
    }

    public boolean details(){
        return Cfg.is("details") || (mobile ? mobileDetails : (detailsKey != null && Core.input.keyDown(detailsKey)));
    }

    /** 构建目标的提示内容。 */
    public Tooltip build(Object o){
        Tooltip t = new Tooltip();
        Accessor acc = new Accessor();
        acc.details = details();
        Team team = null;

        if(o instanceof Building b){
            team = b.team;
            t.icon = b.getDisplayIcon();
            t.title = b.getDisplayName();
            if(b.block.minfo.mod != null) t.modName = b.block.minfo.mod.meta.displayName;
            if(acc.details) t.subtitle = b.block.name;
        }else if(o instanceof Unit u){
            team = u.team;
            t.icon = u.type.uiIcon;
            t.title = u.type.localizedName;
            if(u.type.minfo.mod != null) t.modName = u.type.minfo.mod.meta.displayName;
            if(acc.details) t.subtitle = u.type.name;
        }else if(o instanceof Tile tile){
            mindustry.world.Block block = tile.wallDrop() != null ? (tile.block().itemDrop != null ? tile.block() : tile.overlay())
                : tile.block() != mindustry.content.Blocks.air ? tile.block()
                : tile.drop() != null && tile.overlay() != mindustry.content.Blocks.air ? tile.overlay() : tile.floor();
            t.icon = block.uiIcon;
            t.title = tile.wallDrop() != null || (tile.block() == mindustry.content.Blocks.air && tile.drop() != null)
                ? tile.wallDrop() != null ? block.localizedName : tile.overlay() != mindustry.content.Blocks.air ? tile.overlay().localizedName : tile.floor().localizedName
                : block.localizedName;
            if(block.minfo.mod != null) t.modName = block.minfo.mod.meta.displayName;
            if(acc.details) t.subtitle = block.name;
        }

        acc.trusted = team == null || team == player.team() || Cfg.is("enemy") || state.rules.infiniteResources || state.isEditor();
        if(team != null && team != player.team()){
            String name = "[#" + team.color + "]" + team.localized() + "[]";
            t.subtitle = t.subtitle == null ? name : t.subtitle + "  " + name;
        }

        WthitApi.collect(t, o, acc, p -> Cfg.is("plugin-" + p));
        return t;
    }

    private void debug(Object o, float ms){
        String pos = o instanceof Building b ? b.tileX() + "," + b.tileY() + " id=" + b.id
            : o instanceof Unit u ? u.tileX() + "," + u.tileY() + " id=" + u.id
            : o instanceof Tile t ? t.x + "," + t.y : "?";
        String name = o instanceof Building b ? b.block.name : o instanceof Unit u ? u.type.name : o instanceof Tile t ? t.floor().name + "/" + t.overlay().name + "/" + t.block().name : "";
        debugInfo = "WTHIT debug | " + o.getClass().getSimpleName() + " | " + name + " | " + pos
            + "\nworld " + (int)targeter.point.x + "," + (int)targeter.point.y + " | lines " + tip.lines.size
            + " | providers " + WthitApi.count() + " | " + arc.util.Strings.fixed(ms, 2) + " ms | fps " + Core.graphics.getFramesPerSecond();
    }

    private void layoutTip(){
        float scale = Cfg.num("scale") / 100f;
        // 小屏幕（竖屏手机）上自动缩小，避免超出屏幕
        Renderer.measure(tip, scale);
        float maxW = Core.scene.getWidth() * 0.94f, maxH = Core.scene.getHeight() * 0.75f;
        float fit = Math.min(1f, Math.min(maxW / Renderer.width, maxH / Renderer.height));
        if(fit < 1f){
            scale *= fit;
            Renderer.measure(tip, scale);
        }
        float w = Renderer.width, h = Renderer.height;
        if(!Cfg.is("anim") || curW <= 0 || fade < 0.2f){
            curW = w;
            curH = h;
        }else{
            curW = Mathf.lerpDelta(curW, w, 0.35f);
            curH = Mathf.lerpDelta(curH, h, 0.35f);
        }
        float[] pos = position(Math.max(curW, w), Math.max(curH, h));
        setBounds(pos[0], pos[1], Math.max(curW, w), Math.max(curH, h));
        curScale = scale;
    }

    private float curScale = 1f;
    private static final float[] posOut = new float[2];

    /** 由百分比位置计算左下角坐标，并限制在屏幕内。 */
    public static float[] position(float w, float h){
        float sw = Core.scene.getWidth(), sh = Core.scene.getHeight();
        float px = Cfg.num("x") / 100f, py = Cfg.num("y") / 100f;
        posOut[0] = Mathf.clamp((sw - w) * px, 0, Math.max(0, sw - w));
        float top = sh - Core.scene.marginTop - 4f;
        float bottom = Core.scene.marginBottom + 4f;
        posOut[1] = Mathf.clamp(top - h - (top - bottom - h) * py, bottom, Math.max(bottom, top - h));
        return posOut;
    }

    @Override
    public void draw(){
        if(tip == null) return;
        Renderer.draw(tip, x, y, width, height, curScale, fade);
        if(Cfg.is("debug")){
            mindustry.ui.Fonts.outline.setColor(Color.green);
            mindustry.ui.Fonts.outline.getData().setScale(0.7f);
            float ty = y - 6f;
            if(ty < 50f) ty = y + height + 40f;
            mindustry.ui.Fonts.outline.draw(debugInfo, x, ty, arc.util.Align.left);
            mindustry.ui.Fonts.outline.getData().setScale(1f);
            mindustry.ui.Fonts.outline.setColor(Color.white);
        }
        Draw.reset();
    }

    /** 在世界中高亮当前目标：角标框、射程圈、连接线。 */
    private void drawWorld(){
        if(!state.isGame() || target == null || !Cfg.is("highlight") || !allowed() || !valid(target)) return;
        Theme theme = Theme.current();
        float x, y, r;
        if(target instanceof Building b){
            x = b.x;
            y = b.y;
            r = b.block.size * tilesize / 2f;
        }else if(target instanceof Unit u){
            x = u.x;
            y = u.y;
            r = Math.max(u.hitSize / 2f, 4f);
        }else{
            Tile t = (Tile)target;
            x = t.worldx();
            y = t.worldy();
            r = tilesize / 2f;
        }

        float z = Draw.z();
        Draw.z(Layer.overlayUI + 0.5f);

        if(Cfg.is("range")){
            if(target instanceof TurretBuild t) Drawf.dashCircle(x, y, t.range(), t.team.color);
            else if(target instanceof Building b && b.block instanceof MendProjector m) Drawf.dashCircle(x, y, m.range, mindustry.graphics.Pal.heal);
            else if(target instanceof Building b && b.block instanceof OverdriveProjector o) Drawf.dashCircle(x, y, o.range, mindustry.graphics.Pal.accent);
            if(target instanceof ItemBridgeBuild br && br.link != -1){
                Building other = world.build(br.link);
                if(other != null){
                    Lines.stroke(1.2f, theme.gradientStart);
                    Lines.line(br.x, br.y, other.x, other.y);
                    Lines.square(other.x, other.y, other.block.size * tilesize / 2f);
                }
            }
        }

        float pulse = Mathf.absin(Time.time, 8f, 0.8f);
        r += 1.2f + pulse;
        Draw.color(theme.gradientStart, 0.12f);
        Fill.rect(x, y, r * 2, r * 2);
        float len = Math.max(2.5f, r * 0.45f);
        for(int pass = 0; pass < 2; pass++){
            Lines.stroke(pass == 0 ? 2.6f : 1.1f, pass == 0 ? Color.black : Color.white);
            if(pass == 1) Draw.color(theme.gradientStart.cpy().lerp(Color.white, 0.35f));
            for(int sx = -1; sx <= 1; sx += 2){
                for(int sy = -1; sy <= 1; sy += 2){
                    float cx = x + r * sx, cy = y + r * sy;
                    Lines.line(cx + sx * 0.5f, cy, cx - sx * len, cy);
                    Lines.line(cx, cy + sy * 0.5f, cx, cy - sy * len);
                }
            }
        }
        Draw.reset();
        Draw.z(z);
    }
}
