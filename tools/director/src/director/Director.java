package director;

import arc.Core;
import arc.Events;
import arc.graphics.Color;
import arc.graphics.Pixmap;
import arc.graphics.PixmapIO;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.GlyphLayout;
import arc.math.Interp;
import arc.math.Mat;
import arc.math.geom.Vec2;
import arc.scene.Element;
import arc.scene.Group;
import arc.scene.ui.ScrollPane;
import arc.scene.ui.Slider;
import arc.scene.ui.TextButton;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.ScreenUtils;
import arc.util.Time;
import mindustry.content.*;
import mindustry.core.GameState;
import mindustry.game.EventType;
import mindustry.game.Rules;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Unit;
import mindustry.mod.Mod;
import mindustry.ui.Fonts;
import mindustry.world.Block;
import mindustry.world.Tile;

import java.io.OutputStream;

import static mindustry.Vars.*;

/**
 * 演示视频录制脚本（不随发布 jar 分发）。
 * 在真实游戏里搭建场景、用 xdotool 移动真实鼠标，逐帧把画面管道给 ffmpeg。
 * 环境变量：WTHIT_OUT=输出 mp4，WTHIT_SHOTS=检查截图目录。
 */
public class Director extends Mod{
    static final int W = 1280, H = 720, FPS = 30;

    static class Step{
        float seconds;
        String caption = "";
        Runnable start;
        Vec2 world;              // 鼠标目标（世界坐标，格）
        arc.func.Prov<Vec2> screen; // 鼠标目标（屏幕坐标）
        Vec2 camera;
        float zoom = -1;
        arc.func.Intc frame;
    }

    final Seq<Step> steps = new Seq<>();
    int boot, index = -1, stepFrame, total;
    Process ffmpeg;
    final java.nio.ByteBuffer frameBuffer = arc.util.Buffers.newByteBuffer(W * H * 4);
    final byte[] frameBytes = new byte[W * H * 4];
    OutputStream pipe;
    final Vec2 cam = new Vec2(30 * 8, 26 * 8), camGoal = new Vec2(30 * 8, 26 * 8), mouse = new Vec2(640, 360), mouseFrom = new Vec2();
    float zoom = 4f, zoomGoal = 4f;
    int winX, winY;
    String title;
    boolean drawCursor = true, done;

    public Director(){
        Events.on(EventType.ClientLoadEvent.class, e -> {
            Core.settings.put("wthit-x", 50);
            Core.settings.put("wthit-y", 3);
            Core.settings.put("wthit-theme", 0);
            Core.settings.put("wthit-scale", 125);
            Core.settings.put("wthit-debug", false);
            Core.settings.put("minimap", false);
            Core.settings.put("fps", false);
            Core.graphics.setWindowSize(W, H);
            Core.graphics.setWindowPosition(0, 0);
            boot = 1;
        });
        Events.run(EventType.Trigger.update, this::update);
        Events.run(EventType.Trigger.preDraw, this::applyCamera);
        Events.run(EventType.Trigger.uiDrawEnd, this::capture);
    }

    // ---------------------------------------------------------------- 场景

    void buildWorld(){
        logic.reset();
        world.loadGenerator(72, 48, tiles -> {
            for(int tx = 0; tx < tiles.width; tx++) for(int ty = 0; ty < tiles.height; ty++){
                Tile t = new Tile(tx, ty);
                tiles.set(tx, ty, t);
                Block floor = Blocks.stone;
                float n = arc.math.Mathf.randomSeed(t.pos(), 0f, 1f);
                if(n > 0.93f) floor = Blocks.craters;
                if((t.x - 46) * (t.x - 46) + (t.y - 12) * (t.y - 12) < 42) floor = Blocks.darksandWater;
                if((t.x - 8) * (t.x - 8) + (t.y - 38) * (t.y - 38) < 50) floor = Blocks.sand;
                t.setFloor(floor.asFloor());
                if(t.x < 2 || t.y < 2 || t.x > 69 || t.y > 45) t.setBlock(Blocks.stoneWall);
            }
            ore(tiles, 23, 29, 6, 5, Blocks.oreCopper);
            ore(tiles, 45, 20, 4, 4, Blocks.oreThorium);
            ore(tiles, 39, 16, 4, 3, Blocks.oreLead);
        });
        Rules r = new Rules();
        r.waves = false;
        r.canGameOver = false;
        r.infiniteResources = false;
        r.fog = false;
        r.lighting = false;
        state.rules = r;

        put(14, 24, Blocks.coreShard, 0);
        // 钻头与传送带
        put(24, 30, Blocks.mechanicalDrill, 0);
        put(26, 30, Blocks.pneumaticDrill, 0);
        for(int x = 23; x >= 15; x--) put(x, 30, Blocks.titaniumConveyor, 2);
        for(int y = 30; y >= 26; y--) put(14, y, Blocks.titaniumConveyor, 3);
        put(14, 30, Blocks.titaniumConveyor, 3);
        // 硅冶炼厂与电力
        put(30, 24, Blocks.siliconSmelter, 0);
        put(29, 24, Blocks.combustionGenerator, 0);
        put(29, 25, Blocks.combustionGenerator, 0);
        put(29, 23, Blocks.battery, 0);
        for(int x = 32; x <= 34; x++) put(x, 24, Blocks.conveyor, 0);
        put(35, 24, Blocks.container, 0);
        // 炮塔与力墙
        put(37, 29, Blocks.duo, 1);
        put(40, 29, Blocks.salvo, 1);
        put(45, 29, Blocks.forceProjector, 0);
        put(48, 29, Blocks.thoriumReactor, 0);
        put(45, 32, Blocks.mendProjector, 0);
        // 单位工厂
        put(22, 18, Blocks.groundFactory, 1);
        put(20, 18, Blocks.powerSource, 0);
        // 逻辑、信息板、分类器
        put(27, 18, Blocks.message, 0);
        put(29, 18, Blocks.microProcessor, 0);
        for(int x = 31; x <= 36; x++) put(x, 18, x == 33 ? Blocks.sorter : Blocks.titaniumConveyor, 0);
        // 敌方炮塔（远离己方）
        put(66, 41, Blocks.container, 0, Team.crux);

        state.set(GameState.State.playing);
        logic.play();

        build(30, 24).items.add(Items.coal, 10);
        build(30, 24).items.add(Items.sand, 10);
        var factory = (mindustry.world.blocks.units.UnitFactory.UnitFactoryBuild)build(22, 18);
        factory.currentPlan = 0;
        build(27, 18).configureAny("欢迎来到[accent]像素工厂[]！\n看向任意东西即可查看信息。");
        build(33, 18).configureAny(Items.copper);
        Building core = build(14, 24);
        core.items.add(Items.copper, 1240);
        core.items.add(Items.lead, 860);
        core.items.add(Items.graphite, 420);
        core.items.add(Items.silicon, 315);
        core.items.add(Items.titanium, 180);
        core.items.add(Items.thorium, 64);

        Unit mace = UnitTypes.mace.spawn(Team.sharded, 38 * 8, 22 * 8);
        mace.rotation = 90;
    }

    static void ore(mindustry.world.Tiles tiles, int x, int y, int w, int h, Block ore){
        for(int i = x; i < x + w; i++) for(int j = y; j < y + h; j++) tiles.getn(i, j).setOverlay(ore);
    }

    static void put(int x, int y, Block b, int rot){
        put(x, y, b, rot, Team.sharded);
    }

    static void put(int x, int y, Block b, int rot, Team team){
        world.tile(x, y).setBlock(b, team, rot);
    }

    static Building build(int x, int y){
        return world.build(x, y);
    }

    /** 让场景持续运转。 */
    void sustain(){
        Building s = build(30, 24);
        if(s != null && s.items.get(Items.coal) < 4) s.items.add(Items.coal, 6);
        if(s != null && s.items.get(Items.sand) < 4) s.items.add(Items.sand, 8);
        for(Building g : new Building[]{build(29, 24), build(29, 25)}){
            if(g != null && g.items.get(Items.coal) < 2) g.items.add(Items.coal, 5);
        }
        Building f = build(22, 18);
        if(f != null && f.items.get(Items.silicon) < 10){
            f.items.add(Items.silicon, 10);
            f.items.add(Items.lead, 10);
        }
        for(Building t : new Building[]{build(37, 29)}){
            if(t instanceof mindustry.world.blocks.defense.turrets.Turret.TurretBuild tb && tb.totalAmmo < 10) t.handleStack(Items.copper, 10, null);
        }
        if(build(40, 29) instanceof mindustry.world.blocks.defense.turrets.Turret.TurretBuild tb && tb.totalAmmo < 10) tb.handleStack(Items.graphite, 10, null);
        Building reactor = build(48, 29);
        if(reactor != null && reactor.items.total() < 2){
            reactor.items.add(Items.thorium, 4);
        }
        if(reactor != null) reactor.liquids.add(Liquids.cryofluid, Math.max(0, 25f - reactor.liquids.get(Liquids.cryofluid)));
        Building conv = build(31, 18);
        if(conv != null && conv.acceptItem(conv, Items.copper) && total % 12 == 0) conv.handleItem(conv, Items.copper);
        Building enemy = build(66, 41);
        if(enemy != null){
            enemy.health = enemy.maxHealth;
            if(enemy.items.total() < 100) enemy.items.add(Items.copper, 200);
        }
        Building vault = build(35, 24);
        if(vault != null && vault.items.total() > 200) vault.items.clear();
    }

    // ---------------------------------------------------------------- 脚本

    Step step(float seconds, String caption){
        Step s = new Step();
        s.seconds = seconds;
        s.caption = caption;
        steps.add(s);
        return s;
    }

    Step look(float seconds, float x, float y, float camX, float camY, String caption){
        Step s = step(seconds, caption);
        s.world = new Vec2(x * 8, y * 8);
        s.camera = new Vec2(camX * 8, camY * 8);
        return s;
    }

    void script(){
        Step s = step(3.5f, "");
        s.start = () -> title = "card";
        s.zoom = 3.2f;
        s.camera = new Vec2(32 * 8, 25 * 8);

        s = look(5f, 30.5f, 24.5f, 31, 26, "看向建筑：生命、进度、产出速率、配方与电力一目了然");
        s.start = () -> title = null;
        s.zoom = 5f;
        look(4f, 24.5f, 30.5f, 24, 29, "钻头：开采矿物、实时速度与工作效率");
        look(3.5f, 18f, 30f, 21, 29, "传送带：运输速率与正在运输的物品");
        look(3.5f, 14f, 24f, 18, 26, "核心：全部库存物品");
        s = look(4.5f, 37f, 29f, 39, 29, "炮塔：弹药、射程圈、秒伤");
        s.zoom = 4.2f;
        look(3.5f, 40.5f, 29.5f, 41, 29, "换弹药即时更新射程与秒伤");
        look(4f, 45f, 29f, 45, 28, "力墙投影器：护盾余量");
        look(4f, 48f, 29f, 47, 28, "钍反应堆：发电量、电网收支、冷却液");
        s = look(4.5f, 22f, 18f, 25, 21, "单位工厂：生产单位、进度与剩余时间");
        s.zoom = 4.6f;
        look(3.5f, 27f, 18f, 29, 20, "信息板内容直接预览");
        look(3f, 29f, 18f, 30, 20, "逻辑处理器：运行速度与连接数");
        look(3f, 33f, 18f, 33, 20, "分类器：当前筛选物品");
        s = look(4f, 38f, 22f, 37, 23, "单位：生命、护甲、指令与秒伤");
        s.zoom = 5f;
        look(4f, 46.4f, 21.4f, 45, 21, "矿物：可否手动开采与最低钻头（原版 WTHIT 经典功能）");
        look(3.5f, 27.6f, 33.4f, 27, 31, "铜矿：当前单位可以手动开采");
        s = look(4f, 66.4f, 41.4f, 63, 40, "敌方目标默认只显示基础信息，保证公平（可在设置中开启）");
        s.zoom = 4.5f;

        s = look(5f, 30.5f, 24.5f, 31, 30, "按住 I 键：详细模式（护甲、坐标、内部名、电网明细……）");
        s.zoom = 4.6f;
        s.start = () -> xdo("keydown", "i");
        s = step(0.5f, "");
        s.start = () -> xdo("keyup", "i");

        // 设置界面
        s = step(2f, "设置 → WTHIT 信息显示");
        s.start = () -> ui.settings.show();
        s = step(2f, "设置 → WTHIT 信息显示");
        s.screen = () -> center(findButton(ui.settings, "WTHIT"));
        s = step(0.4f, "设置 → WTHIT 信息显示");
        s.start = () -> xdo("click", "1");
        step(3f, "全中文设置页，顶部是实时预览");
        s = step(2f, "切换主题：深色");
        s.start = () -> slider(0, 1);
        s = step(2f, "切换主题：像素工厂");
        s.start = () -> slider(0, 2);
        s = step(1.5f, "切换回原版 WTHIT 配色");
        s.start = () -> slider(0, 0);
        s = step(2.5f, "缩放与背景不透明度实时生效");
        s.frame = f -> slider(1, Math.round((100 + 45 * Math.min(1f, f / 40f)) / 5f) * 5);
        s = step(1.5f, "缩放与背景不透明度实时生效");
        s.start = () -> slider(1, 125);
        s = step(1.2f, "拖动调整位置（电脑与触屏通用）");
        s.start = () -> scroll(0.16f);
        s = step(1.2f, "拖动调整位置（电脑与触屏通用）");
        s.screen = () -> center(findButton(ui.settings, "拖动调整位置"));
        s = step(0.6f, "拖动调整位置（电脑与触屏通用）");
        s.start = () -> xdo("click", "1");
        s = step(1f, "按住并拖动提示框");
        s.screen = () -> new Vec2(W / 2f, H - 150);
        s = step(0.4f, "按住并拖动提示框");
        s.start = () -> xdo("mousedown", "1");
        s = step(1.2f, "按住并拖动提示框");
        s.screen = () -> new Vec2(W * 0.22f, H * 0.5f);
        s = step(1.2f, "按住并拖动提示框");
        s.screen = () -> new Vec2(W * 0.8f, H * 0.55f);
        s = step(0.6f, "松开即保存位置");
        s.start = () -> xdo("mouseup", "1");
        s = step(0.3f, "");
        s.start = () -> {
            if(Core.scene.getDialog() != null && Core.scene.getDialog() != ui.settings) Core.scene.getDialog().hide(null);
        };
        s = step(3.5f, "每个信息模块都可以单独开关");
        s.frame = f -> scroll(0.62f * Interp.smooth.apply(Math.min(1f, f / 80f)));
        s = step(3.5f, "调试工具：调试模式、复制调试报告、恢复默认");
        s.frame = f -> scroll(0.62f + 0.38f * Interp.smooth.apply(Math.min(1f, f / 50f)));
        s = step(0.3f, "");
        s.start = () -> {
            for(Element e : Core.scene.root.getChildren().copy()){
                if(e instanceof arc.scene.ui.Dialog d) d.hide(null);
            }
            Core.settings.put("wthit-debug", true);
        };

        s = look(5f, 30.5f, 24.5f, 31, 26, "调试模式：目标类型、ID、坐标与构建耗时");
        s.zoom = 5f;
        s = step(0.2f, "");
        s.start = () -> {
            Core.settings.put("wthit-debug", false);
            Core.settings.put("wthit-x", 98);
            Core.settings.put("wthit-y", 30);
        };
        look(3.5f, 24.5f, 30.5f, 24, 29, "位置可自由调整（例如移到右侧）");

        // 手机端
        s = step(1.5f, "手机端模式（本视频在电脑上以模拟触屏方式演示）");
        s.start = () -> {
            Core.settings.put("wthit-x", 50);
            Core.settings.put("wthit-y", 3);
            mobile = true;
        };
        s.world = new Vec2(30.5f * 8, 24.5f * 8);
        s.camera = new Vec2(31 * 8, 25 * 8);
        tap(3.5f, "点按任意目标，信息框停留数秒");
        s = look(1.2f, 45f, 29f, 38, 27, "点按另一个目标即可切换");
        s.zoom = 4f;
        tap(3.5f, "点按另一个目标即可切换");
        s = step(1.2f, "点按信息框本身：展开 / 收起详细信息");
        s.screen = () -> new Vec2(W / 2f, H - 90);
        tap(3.5f, "点按信息框本身：展开 / 收起详细信息");

        s = step(4f, "");
        s.start = () -> {
            mobile = false;
            title = "end";
        };
        s.camera = new Vec2(32 * 8, 25 * 8);
        s.zoom = 3.2f;
    }

    void tap(float seconds, String caption){
        Step s = step(seconds, caption);
        s.frame = f -> {
            if(f == 2) xdo("mousedown", "1");
            if(f == 6) xdo("mouseup", "1");
        };
    }

    // ---------------------------------------------------------------- 工具

    static void xdo(String... args){
        try{
            String[] cmd = new String[args.length + 1];
            cmd[0] = "xdotool";
            System.arraycopy(args, 0, cmd, 1, args.length);
            new ProcessBuilder(cmd).start().waitFor();
        }catch(Exception e){
            Log.err(e);
        }
    }

    static TextButton findButton(Element root, String text){
        if(root instanceof TextButton b && b.getText().toString().contains(text)) return b;
        if(root instanceof Group g){
            for(Element c : g.getChildren()){
                TextButton b = findButton(c, text);
                if(b != null) return b;
            }
        }
        return null;
    }

    static <T> void findAll(Element root, Class<T> type, Seq<T> out){
        if(type.isInstance(root)) out.add(type.cast(root));
        if(root instanceof Group g){
            for(Element c : g.getChildren()) findAll(c, type, out);
        }
    }

    static Vec2 center(Element e){
        if(e == null){
            Log.err("[director] element not found");
            return new Vec2(W / 2f, H / 2f);
        }
        return e.localToStageCoordinates(new Vec2(e.getWidth() / 2f, e.getHeight() / 2f));
    }

    static void slider(int index, float value){
        Seq<Slider> all = new Seq<>();
        findAll(ui.settings, Slider.class, all);
        if(index < all.size) all.get(index).setValue(value);
        else Log.err("[director] slider missing @ of @", index, all.size);
    }

    static void scroll(float fraction){
        Seq<ScrollPane> all = new Seq<>();
        findAll(ui.settings, ScrollPane.class, all);
        for(ScrollPane p : all){
            if(p.getMaxY() > 100){
                p.setScrollYForce(p.getMaxY() * fraction);
                p.updateVisualScroll();
            }
        }
    }

    // ---------------------------------------------------------------- 主循环

    void update(){
        if(boot == 0 || done) return;
        boot++;
        if(boot == 30){
            buildWorld();
            script();
            String from = System.getenv("WTHIT_FROM");
            if(from != null){
                while(steps.size > 0 && !steps.first().caption.startsWith(from)) steps.remove(0);
            }
        }
        if(boot < 30) return;
        // 固定 60tps 游戏时间：每个视频帧推进 2 tick
        if(boot == 31) Time.setDeltaProvider(() -> 2f);
        ui.hudfrag.shown = true;
        sustain();
        if(boot < 150) return; // 预热

        if(pipe == null) openPipe();
        Step s = index >= 0 ? steps.get(index) : null;
        if(s == null || stepFrame >= s.seconds * FPS){
            index++;
            stepFrame = 0;
            if(index >= steps.size){
                finish();
                return;
            }
            s = steps.get(index);
            mouseFrom.set(mouse);
            if(s.camera != null) camGoal.set(s.camera);
            if(s.zoom > 0) zoomGoal = s.zoom;
            if(s.start != null) s.start.run();
            Log.info("[director] step @/@ @", index + 1, steps.size, s.caption);
        }

        Vec2 goal = null;
        if(s.screen != null){
            if(stepFrame == 0) s.world = null;
            goal = s.screen.get();
        }else if(s.world != null){
            goal = Core.camera.project(new Vec2(s.world));
        }
        if(goal != null){
            float t = Interp.smooth.apply(Math.min(1f, stepFrame / 22f));
            mouse.set(mouseFrom).lerp(goal, t);
            xdo("mousemove", String.valueOf(winX + Math.round(mouse.x)), String.valueOf(winY + Math.round(H - mouse.y)));
        }
        if(s.frame != null) s.frame.get(stepFrame);
        stepFrame++;
        total++;
    }

    void applyCamera(){
        if(boot < 31 || done) return;
        cam.lerp(camGoal, 0.09f);
        zoom += (zoomGoal - zoom) * 0.09f;
        renderer.setScale(zoom);
        renderer.camerascale = zoom;
        Core.camera.position.set(cam);
        Core.camera.width = Core.graphics.getWidth() / zoom;
        Core.camera.height = Core.graphics.getHeight() / zoom;
        Core.camera.update();
    }

    void openPipe(){
        try{
            ffmpeg = new ProcessBuilder("ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgba",
                "-s", W + "x" + H, "-r", String.valueOf(FPS), "-i", "-", "-vf", "vflip", "-c:v", "libx264",
                "-preset", "ultrafast", "-crf", "14", "-pix_fmt", "yuv420p", System.getenv("WTHIT_OUT"))
                .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.INHERIT).start();
            pipe = ffmpeg.getOutputStream();
            Log.info("[director] window @x@", Core.graphics.getWidth(), Core.graphics.getHeight());
        }catch(Exception e){
            throw new RuntimeException(e);
        }
    }

    void finish(){
        done = true;
        try{
            pipe.close();
            ffmpeg.waitFor();
        }catch(Exception e){
            Log.err(e);
        }
        Log.info("[director] DONE frames=@", total);
        Core.app.exit();
    }

    void text(String str, float x, float y, float scale, Color color){
        Fonts.outline.getData().setScale(scale);
        Fonts.outline.setColor(color);
        Fonts.outline.draw(str, x, y, arc.util.Align.center);
        Fonts.outline.getData().setScale(1f);
        Fonts.outline.setColor(Color.white);
    }

    void capture(){
        if(pipe == null || done || index < 0 || index >= steps.size) return;
        Step s = steps.get(index);
        Draw.flush();
        Mat old = new Mat(Draw.proj());
        Draw.proj().setOrtho(0, 0, W, H);
        Draw.reset();

        if(title != null){
            Draw.color(0f, 0f, 0f, 0.72f);
            Fill.rect(W / 2f, H / 2f, W, H);
            Draw.color(Color.valueOf("5000ff"));
            Fill.rect(W / 2f, H / 2f + 5, 520, 4);
            Draw.color();
            boolean end = title.equals("end");
            text(end ? "WTHIT for Mindustry v160.5" : "WTHIT · 这到底是什么？", W / 2f, H / 2f + 80, 2.4f, Color.white);
            text(end ? "一个 jar，电脑与手机通用 · 全中文 · 设置内可调试" : "Minecraft 经典信息模组 · 像素工厂移植版", W / 2f, H / 2f - 30, 1.35f, Color.valueOf("ffd37f"));
            text(end ? "原作 badasintended/wthit · CC BY-NC-SA 4.0" : "游戏内实机录制 · Mindustry v160.5", W / 2f, H / 2f - 80, 1f, Color.lightGray);
        }else{
            if(!s.caption.isEmpty()){
                GlyphLayout l = new GlyphLayout();
                Fonts.outline.getData().setScale(1.25f);
                l.setText(Fonts.outline, s.caption);
                Fonts.outline.getData().setScale(1f);
                Draw.color(0f, 0f, 0f, 0.75f);
                Fill.rect(W / 2f, 46, l.width + 48, 46);
                Draw.color(Color.valueOf("5000ff"));
                Fill.rect(W / 2f, 24, l.width + 48, 3);
                Draw.color();
                text(s.caption, W / 2f, 55, 1.25f, Color.white);
            }
            // 画出真实鼠标位置（系统光标不在帧缓冲里）
            float mx = Core.input.mouseX(), my = Core.input.mouseY();
            if(drawCursor){
                if(mobile){
                    boolean down = Core.input.isTouched();
                    Draw.color(1f, 1f, 1f, down ? 0.75f : 0.35f);
                    Fill.circle(mx, my, down ? 20 : 15);
                }else{
                    Draw.color(Color.black);
                    Fill.tri(mx - 2, my + 3, mx - 2, my - 24, mx + 19, my - 15);
                    Draw.color(Color.white);
                    Fill.tri(mx, my, mx, my - 20, mx + 15, my - 14);
                }
                Draw.color();
            }
        }
        Draw.flush();
        Draw.proj(old);

        try{
            // 复用同一块缓冲区读取帧，避免每帧分配 native 内存
            frameBuffer.clear();
            Core.gl.glReadPixels(0, 0, W, H, arc.graphics.GL20.GL_RGBA, arc.graphics.GL20.GL_UNSIGNED_BYTE, frameBuffer);
            frameBuffer.position(0);
            frameBuffer.get(frameBytes);
            pipe.write(frameBytes);
            String dir = System.getenv("WTHIT_SHOTS");
            if(dir != null && stepFrame == (int)(s.seconds * FPS * 0.8f)){
                Pixmap p = ScreenUtils.getFrameBufferPixmap(0, 0, W, H, true);
                PixmapIO.writePng(Core.files.absolute(dir + "/" + String.format("%02d", index) + ".png"), p);
                p.dispose();
            }
        }catch(Exception e){
            Log.err(e);
            done = true;
            Core.app.exit();
        }
    }
}
