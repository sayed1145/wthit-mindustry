package wthit.hud;

import arc.Core;
import arc.math.geom.Vec2;
import arc.util.Time;
import mindustry.content.Blocks;
import mindustry.gen.BlockUnitc;
import mindustry.gen.Building;
import mindustry.gen.Groups;
import mindustry.gen.Unit;
import mindustry.world.Tile;
import wthit.Cfg;

import static mindustry.Vars.*;

/** 决定“正在看什么”：桌面端用光标，手机端用点按 / 屏幕中心 / 按住。 */
public class Targeter{
    private final Vec2 tapped = new Vec2();
    private final Vec2 touchStart = new Vec2();
    private float tapTime;
    private boolean hasTap, touching;
    private final Vec2 out = new Vec2();

    /** 最近一次取样的世界坐标 */
    public final Vec2 point = new Vec2();

    public void reset(){
        hasTap = false;
        touching = false;
    }

    /** 每帧调用，跟踪手机端点按。拖动视角和缩放不会被当作点按。 */
    public void update(){
        if(!mobile) return;
        // 注意：桌面后端的 isTouched(int) 恒为 false，这里必须用无参版本
        boolean down = Core.input.isTouched();
        if(down && !touching){
            touching = !Core.scene.hasMouse(Core.input.mouseX(0), Core.input.mouseY(0));
            touchStart.set(Core.input.mouseX(0), Core.input.mouseY(0));
        }else if(!down && touching){
            touching = false;
            float dx = Core.input.mouseX(0) - touchStart.x, dy = Core.input.mouseY(0) - touchStart.y;
            if(dx * dx + dy * dy < 30 * 30){
                tapped.set(Core.input.mouseWorld(touchStart.x, touchStart.y));
                tapTime = Time.time;
                hasTap = true;
            }
        }
        if(Core.input.isTouched(1)) touching = false;
    }

    /** 点按提示框时续期，避免展开详情后立刻消失。 */
    public void keepAlive(){
        tapTime = Time.time;
    }

    private Vec2 sample(){
        if(mobile){
            int mode = Cfg.num("mobiletarget");
            if(mode == 1) return out.set(Core.camera.position);
            if(mode == 2){
                if(!touching) return null;
                return out.set(Core.input.mouseWorld(Core.input.mouseX(0), Core.input.mouseY(0)));
            }
            if(!hasTap) return null;
            int duration = Cfg.num("duration");
            if(duration < 31 && Time.time - tapTime > duration * 60f) return null;
            return out.set(tapped);
        }
        if(Cfg.num("desktoptarget") == 1) return out.set(Core.camera.position);
        if(Core.scene.hasMouse()) return null;
        return out.set(Core.input.mouseWorld());
    }

    /** @return Unit、Building、Tile 或 null */
    public Object find(){
        Vec2 p = sample();
        if(p == null || player == null) return null;
        point.set(p);

        if(Cfg.is("units")){
            Unit best = null;
            float bestDst = Float.MAX_VALUE;
            for(Unit u : Groups.unit){
                float r = Math.max(u.hitSize / 2f, 4f);
                float dst = u.dst(p.x, p.y);
                if(dst > r || dst >= bestDst || u.dead || u instanceof BlockUnitc || u.inFogTo(player.team())) continue;
                best = u;
                bestDst = dst;
            }
            // 不显示自己正在操控的单位，以免挡住脚下的建筑
            if(best != null && best != player.unit()) return best;
        }

        Tile tile = world.tileWorld(p.x, p.y);
        if(tile == null) return null;

        Building b = tile.build;
        if(b != null){
            if(!Cfg.is("blocks") || b.inFogTo(player.team()) || !b.isDiscovered(player.team())) return null;
            return b;
        }

        if(state.rules.fog && state.rules.staticFog && !fogControl.isDiscovered(player.team(), tile.x, tile.y)) return null;

        boolean ore = tile.wallDrop() != null || (tile.block() == Blocks.air && tile.drop() != null);
        if(ore) return Cfg.is("ores") ? tile : null;
        if(tile.block() != Blocks.air) return Cfg.is("blocks") ? tile : null;
        return Cfg.is("floor") && tile.floor() != Blocks.empty ? tile : null;
    }
}
