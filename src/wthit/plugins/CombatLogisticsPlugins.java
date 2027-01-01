package wthit.plugins;

import arc.graphics.Color;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.world.blocks.defense.Door.DoorBuild;
import mindustry.world.blocks.defense.ForceProjector;
import mindustry.world.blocks.defense.ForceProjector.ForceBuild;
import mindustry.world.blocks.defense.MendProjector;
import mindustry.world.blocks.defense.OverdriveProjector;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.blocks.defense.turrets.LiquidTurret.LiquidTurretBuild;
import mindustry.world.blocks.defense.turrets.Turret;
import mindustry.world.blocks.defense.turrets.Turret.TurretBuild;
import mindustry.world.blocks.distribution.Conveyor;
import mindustry.world.blocks.distribution.Conveyor.ConveyorBuild;
import mindustry.world.blocks.distribution.Duct;
import mindustry.world.blocks.distribution.Duct.DuctBuild;
import mindustry.world.blocks.distribution.ItemBridge.ItemBridgeBuild;
import mindustry.world.blocks.distribution.MassDriver.MassDriverBuild;
import mindustry.world.blocks.distribution.Sorter.SorterBuild;
import mindustry.world.blocks.distribution.StackConveyor.StackConveyorBuild;
import mindustry.world.blocks.logic.LogicBlock.LogicBuild;
import mindustry.world.blocks.logic.MemoryBlock;
import mindustry.world.blocks.logic.MemoryBlock.MemoryBuild;
import mindustry.world.blocks.logic.MessageBlock.MessageBuild;
import mindustry.world.blocks.storage.Unloader.UnloaderBuild;
import wthit.Fmt;
import wthit.api.*;

import static mindustry.Vars.*;

/** 炮塔 / 防御 / 运输 / 逻辑。 */
public class CombatLogisticsPlugins{

    public static void register(){
        combat();
        logistics();
        logic();
    }

    static void combat(){
        WthitApi.register(TurretBuild.class, "combat", (tip, b, acc) -> {
            if(!acc.trusted) return;
            Turret t = (Turret)b.block;
            if(b.block instanceof ItemTurret it){
                if(b.ammo.isEmpty()){
                    tip.text(Fmt.t("ammo"), Fmt.t("noammo"), Color.valueOf("ff6b6b"));
                }else{
                    // 末尾是当前使用的弹药
                    Tooltip.Icons icons = tip.icons(Fmt.t("ammo"));
                    for(int i = b.ammo.size - 1; i >= 0; i--){
                        ItemTurret.ItemEntry e = (ItemTurret.ItemEntry)b.ammo.get(i);
                        icons.add(e.item.uiIcon, String.valueOf(e.amount));
                    }
                    tip.bar(Fmt.t("magazine"), b.totalAmmo + " / " + it.maxAmmo, (float)b.totalAmmo / it.maxAmmo, Pal.ammo.cpy().mul(0.7f, 0.7f, 0.7f, 1f));
                }
            }else if(b instanceof LiquidTurretBuild && b.liquids.current() != null && b.liquids.currentAmount() > 0.01f){
                tip.icons(Fmt.t("ammo")).add(b.liquids.current().uiIcon, b.liquids.current().localizedName);
            }
            tip.text(Fmt.t("range"), Fmt.n(b.range() / tilesize) + Fmt.t("tiles"));
            float dps = b.estimateDps();
            if(dps > 0.01f) tip.text(Fmt.t("dps"), Fmt.n(dps), Pal.accent);
            if(acc.details){
                tip.text(Fmt.t("firerate"), Fmt.perSec(60f / t.reload * t.shoot.shots));
                tip.text(Fmt.t("targets"), t.targetAir && t.targetGround ? Fmt.t("airground") : t.targetAir ? Fmt.t("air") : Fmt.t("ground"));
            }
        });

        WthitApi.register(ForceBuild.class, "combat", (tip, b, acc) -> {
            ForceProjector p = (ForceProjector)b.block;
            float max = p.shieldHealth + p.phaseShieldBoost * b.phaseHeat;
            float left = Math.max(0, max - b.buildup);
            tip.bar(Fmt.t("shield"), b.broken ? Fmt.t("broken") : Fmt.n(left) + " / " + Fmt.n(max), b.broken ? 0 : left / max, Pal.shield.cpy().mul(0.6f, 0.6f, 0.6f, 1f));
        });

        WthitApi.register(Building.class, "combat", (tip, b, acc) -> {
            if(!acc.trusted) return;
            if(b.block instanceof MendProjector m){
                tip.text(Fmt.t("range"), Fmt.n(m.range / tilesize) + Fmt.t("tiles"));
                tip.text(Fmt.t("heals"), Fmt.n(m.healPercent) + "% / " + Fmt.time(m.reload / 60f), Pal.heal);
            }else if(b.block instanceof OverdriveProjector o){
                tip.text(Fmt.t("range"), Fmt.n(o.range / tilesize) + Fmt.t("tiles"));
                tip.text(Fmt.t("boost"), "×" + Fmt.n(o.speedBoost), Pal.accent);
            }
        });

        WthitApi.register(DoorBuild.class, "general", (tip, b, acc) ->
            tip.text(Fmt.t("state"), b.open ? Fmt.t("open") : Fmt.t("closed")));
    }

    static void logistics(){
        WthitApi.register(ConveyorBuild.class, "logistics", (tip, b, acc) -> {
            if(!acc.trusted) return;
            tip.text(Fmt.t("throughput"), Fmt.perSec(((Conveyor)b.block).displayedSpeed));
            if(b.len > 0){
                Tooltip.Icons icons = tip.icons(Fmt.t("carrying"));
                int[] counts = new int[content.items().size];
                for(int i = 0; i < b.len; i++){
                    if(b.ids[i] != null) counts[b.ids[i].id]++;
                }
                for(Item item : content.items()){
                    if(counts[item.id] > 0) icons.add(item.uiIcon, "×" + counts[item.id]);
                }
            }
        });

        WthitApi.register(DuctBuild.class, "logistics", (tip, b, acc) -> {
            if(!acc.trusted) return;
            tip.text(Fmt.t("throughput"), Fmt.perSec(60f / ((Duct)b.block).speed));
            if(b.current != null) tip.icons(Fmt.t("carrying")).add(b.current.uiIcon, b.current.localizedName);
        });

        WthitApi.register(StackConveyorBuild.class, "logistics", (tip, b, acc) -> {
            if(!acc.trusted || b.items.total() == 0 || b.items.first() == null) return;
            tip.icons(Fmt.t("carrying")).add(b.items.first().uiIcon, "×" + b.items.total());
        });

        WthitApi.register(SorterBuild.class, "logistics", (tip, b, acc) -> {
            if(!acc.trusted) return;
            filter(tip, b.sortItem);
        });

        WthitApi.register(UnloaderBuild.class, "logistics", (tip, b, acc) -> {
            if(!acc.trusted) return;
            filter(tip, b.sortItem);
        });

        WthitApi.register(ItemBridgeBuild.class, "logistics", (tip, b, acc) -> {
            if(!acc.trusted) return;
            link(tip, b, b.link);
        });

        WthitApi.register(MassDriverBuild.class, "logistics", (tip, b, acc) -> {
            if(!acc.trusted) return;
            link(tip, b, b.link);
        });
    }

    static void filter(Tooltip tip, Item item){
        if(item == null) tip.text(Fmt.t("filter"), Fmt.t("none"));
        else tip.icons(Fmt.t("filter")).add(item.uiIcon, item.localizedName);
    }

    static void link(Tooltip tip, Building b, int pos){
        Building other = pos == -1 ? null : world.build(pos);
        if(other == null) tip.text(Fmt.t("link"), Fmt.t("none"));
        else tip.text(Fmt.t("link"), other.tileX() + ", " + other.tileY());
    }

    static void logic(){
        WthitApi.register(LogicBuild.class, "logic", (tip, b, acc) -> {
            if(!acc.trusted) return;
            tip.text(Fmt.t("speed"), Fmt.n(b.ipt * 60) + Fmt.t("ips"));
            tip.text(Fmt.t("links"), String.valueOf(b.links.count(l -> l.valid)));
            if(acc.details && b.code != null && !b.code.isEmpty()){
                tip.text(Fmt.t("codelines"), String.valueOf(b.code.split("\n").length));
            }
        });

        WthitApi.register(MemoryBuild.class, "logic", (tip, b, acc) -> {
            if(!acc.trusted) return;
            tip.text(Fmt.t("memory"), ((MemoryBlock)b.block).memoryCapacity + Fmt.t("slots"));
        });

        WthitApi.register(MessageBuild.class, "logic", (tip, b, acc) -> {
            if(b.message == null || b.message.length() == 0) return;
            String s = b.message.toString();
            int max = acc.details ? 10 : 3, n = 0;
            for(String line : s.split("\n")){
                if(n++ >= max){
                    tip.text(null, "…");
                    break;
                }
                line = arc.util.Strings.stripColors(line);
                if(line.length() > 40) line = line.substring(0, 40) + "…";
                tip.text(null, Fmt.esc(line), Color.lightGray);
            }
        });
    }
}
