package wthit.plugins;

import arc.graphics.Color;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.type.Liquid;
import mindustry.type.LiquidStack;
import mindustry.world.blocks.ConstructBlock.ConstructBuild;
import mindustry.world.blocks.heat.HeatBlock;
import mindustry.world.blocks.heat.HeatConsumer;
import mindustry.world.blocks.payloads.Payload;
import mindustry.world.blocks.power.PowerGenerator.GeneratorBuild;
import mindustry.world.blocks.power.NuclearReactor.NuclearReactorBuild;
import mindustry.world.blocks.power.PowerGraph;
import mindustry.world.blocks.power.PowerNode;
import mindustry.world.blocks.production.Drill;
import mindustry.world.blocks.production.Drill.DrillBuild;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.blocks.production.GenericCrafter.GenericCrafterBuild;
import mindustry.world.blocks.production.Pump;
import mindustry.world.blocks.production.Pump.PumpBuild;
import mindustry.world.blocks.storage.CoreBlock.CoreBuild;
import mindustry.world.blocks.units.Reconstructor;
import mindustry.world.blocks.units.Reconstructor.ReconstructorBuild;
import mindustry.world.blocks.units.UnitFactory;
import mindustry.world.blocks.units.UnitFactory.UnitFactoryBuild;
import mindustry.world.consumers.*;
import wthit.Fmt;
import wthit.api.*;

import static mindustry.Vars.*;

/** 建筑：生命、生产、物品、液体、电力。 */
public class BuildingPlugins{
    static final Color bad = Color.valueOf("ff6b6b"), good = Color.valueOf("7ee787");

    public static void register(){
        health();
        production();
        storage();
        power();
    }

    static void health(){
        WthitApi.register(Building.class, "general", (tip, b, acc) -> {
            float f = b.health / b.maxHealth;
            tip.bar(Fmt.t("health"), Fmt.n((float)Math.ceil(b.health)) + " / " + Fmt.n(b.maxHealth), f, f > 0.5f ? Color.valueOf("c0392b") : Color.valueOf("8e2a20"));
            if(!acc.trusted) return;
            if(acc.details){
                if(b.block.armor > 0) tip.text(Fmt.t("armor"), Fmt.n(b.block.armor));
                tip.text(Fmt.t("size"), b.block.size + "×" + b.block.size);
                tip.text(Fmt.t("coords"), b.tileX() + ", " + b.tileY());
            }
            if(b.timeScale() > 1.001f) tip.text(Fmt.t("overdrive"), "×" + Fmt.n(b.timeScale()), Pal.accent);
            else if(b.timeScale() < 0.999f) tip.text(Fmt.t("slowed"), "×" + Fmt.n(b.timeScale()), bad);
            if(!b.enabled) tip.text(Fmt.t("state"), Fmt.t("disabled"), bad);
        });

        WthitApi.register(ConstructBuild.class, "general", (tip, b, acc) -> {
            tip.bar(b.activeDeconstruct ? Fmt.t("deconstructing") : Fmt.t("constructing"), Fmt.pct(b.progress), b.progress, Pal.accent);
            Tooltip.Icons cost = tip.icons(Fmt.t("cost"));
            for(ItemStack s : b.current.requirements){
                cost.add(s.item.uiIcon, String.valueOf(Math.round(s.amount * state.rules.buildCostMultiplier)));
            }
        });
    }

    static void production(){
        WthitApi.register(GenericCrafterBuild.class, "production", (tip, b, acc) -> {
            if(!acc.trusted) return;
            GenericCrafter block = (GenericCrafter)b.block;
            tip.bar(Fmt.t("progress"), Fmt.pct(b.progress), b.progress, Pal.accent);
            float speed = b.efficiency * b.timeScale();
            if(block.outputItems != null){
                Tooltip.Icons out = tip.icons(Fmt.t("output"));
                for(ItemStack s : block.outputItems){
                    float max = s.amount * 60f / block.craftTime;
                    out.add(s.item.uiIcon, Fmt.n(max * speed) + " / " + Fmt.perSec(max));
                }
            }
            if(block.outputLiquids != null){
                Tooltip.Icons out = tip.icons(Fmt.t("output"));
                for(LiquidStack s : block.outputLiquids){
                    float max = s.amount * 60f;
                    out.add(s.liquid.uiIcon, Fmt.n(max * speed) + " / " + Fmt.perSec(max));
                }
            }
            if(block.outputItems != null && speed > 0.001f){
                tip.text(Fmt.t("nextin"), Fmt.time((1f - b.progress) * block.craftTime / speed / 60f));
            }
        });

        // 配方输入：缺少的原料标红
        WthitApi.register(Building.class, "production", (tip, b, acc) -> {
            if(!acc.trusted || b.block.consumers.length == 0) return;
            if(!(b instanceof GenericCrafterBuild || b instanceof UnitFactoryBuild || b instanceof ReconstructorBuild || b instanceof GeneratorBuild)) return;
            float craft = b.block instanceof GenericCrafter g ? g.craftTime : -1f;
            Tooltip.Icons in = null;
            for(Consume c : b.block.consumers){
                if(c.optional && !acc.details) continue;
                if(c instanceof ConsumeItems ci){
                    for(ItemStack s : ci.items){
                        if(in == null) in = tip.icons(Fmt.t("input"));
                        int have = b.items == null ? 0 : b.items.get(s.item);
                        String text = have + "/" + s.amount;
                        if(craft > 0) text += " (" + Fmt.perSec(s.amount * 60f / craft) + ")";
                        in.add(s.item.uiIcon, text, have >= s.amount ? null : bad);
                    }
                }else if(c instanceof ConsumeLiquid cl){
                    if(in == null) in = tip.icons(Fmt.t("input"));
                    boolean has = b.liquids != null && b.liquids.get(cl.liquid) > 0.01f;
                    in.add(cl.liquid.uiIcon, Fmt.perSec(cl.amount * 60f), has ? null : bad);
                }else if(c instanceof ConsumeLiquids cls){
                    for(LiquidStack s : cls.liquids){
                        if(in == null) in = tip.icons(Fmt.t("input"));
                        boolean has = b.liquids != null && b.liquids.get(s.liquid) > 0.01f;
                        in.add(s.liquid.uiIcon, Fmt.perSec(s.amount * 60f), has ? null : bad);
                    }
                }
            }
        });

        WthitApi.register(DrillBuild.class, "production", (tip, b, acc) -> {
            if(!acc.trusted) return;
            Drill d = (Drill)b.block;
            if(b.dominantItem == null){
                tip.text(Fmt.t("state"), Fmt.t("noore"), bad);
                return;
            }
            Item item = b.dominantItem;
            tip.icons(Fmt.t("drilling")).add(item.uiIcon, item.localizedName + " ×" + b.dominantItems);
            float rate = b.lastDrillSpeed * 60f * b.timeScale();
            float base = b.dominantItems * 60f / d.getDrillTime(item);
            float max = base * d.liquidBoostIntensity * d.liquidBoostIntensity;
            tip.bar(Fmt.t("rate"), Fmt.perSec(rate), rate / Math.max(max, 0.001f), item.color.cpy().mul(0.75f, 0.75f, 0.75f, 1f));
            if(acc.details){
                tip.text(Fmt.t("baserate"), Fmt.perSec(base));
                tip.text(Fmt.t("boostrate"), Fmt.perSec(max));
            }
        });

        WthitApi.register(PumpBuild.class, "production", (tip, b, acc) -> {
            if(!acc.trusted || b.liquidDrop == null) return;
            Pump p = (Pump)b.block;
            float rate = b.amount * p.pumpAmount * 60f * b.efficiency * b.timeScale();
            tip.icons(Fmt.t("pumping")).add(b.liquidDrop.uiIcon, b.liquidDrop.localizedName + " " + Fmt.perSec(rate));
        });

        WthitApi.register(Building.class, "production", (tip, b, acc) -> {
            if(!acc.trusted) return;
            if(b instanceof HeatConsumer hc && hc.heatRequirement() > 0){
                float heat = 0f;
                for(float h : hc.sideHeat()) heat += h;
                tip.bar(Fmt.t("heat"), Fmt.n(heat) + " / " + Fmt.n(hc.heatRequirement()), heat / hc.heatRequirement(), Pal.lightOrange);
            }else if(b instanceof NuclearReactorBuild n){
                tip.bar(Fmt.t("overheat"), Fmt.pct(n.heat), n.heat, n.heat > 0.5f ? bad : Pal.lightOrange);
            }else if(b instanceof HeatBlock hb){
                tip.bar(Fmt.t("heat"), Fmt.n(hb.heat()), hb.heatFrac(), Pal.lightOrange);
            }
        });

        WthitApi.register(UnitFactoryBuild.class, "units", (tip, b, acc) -> {
            if(!acc.trusted) return;
            UnitFactory f = (UnitFactory)b.block;
            if(b.unit() == null || b.currentPlan < 0){
                tip.text(Fmt.t("state"), Fmt.t("noplan"), bad);
                return;
            }
            tip.icons(Fmt.t("producing")).add(b.unit().uiIcon, b.unit().localizedName);
            float frac = b.fraction();
            float time = f.plans.get(b.currentPlan).time;
            float speed = b.efficiency * b.timeScale() * state.rules.unitBuildSpeed(b.team);
            tip.bar(Fmt.t("progress"), Fmt.pct(frac), frac, Pal.ammo);
            tip.text(Fmt.t("remaining"), speed > 0.001f ? Fmt.time((1f - frac) * time / speed / 60f) : Fmt.t("stalled"));
        });

        WthitApi.register(ReconstructorBuild.class, "units", (tip, b, acc) -> {
            if(!acc.trusted) return;
            Reconstructor r = (Reconstructor)b.block;
            if(b.unit() == null){
                tip.text(Fmt.t("state"), Fmt.t("waitunit"));
                return;
            }
            tip.icons(Fmt.t("upgrading")).add(b.unit().uiIcon, b.unit().localizedName);
            float frac = b.fraction();
            float speed = b.efficiency * b.timeScale() * state.rules.unitBuildSpeed(b.team);
            tip.bar(Fmt.t("progress"), Fmt.pct(frac), frac, Pal.ammo);
            tip.text(Fmt.t("remaining"), speed > 0.001f ? Fmt.time((1f - frac) * r.constructTime / speed / 60f) : Fmt.t("stalled"));
        });

        // 工作效率放在生产信息之后
        WthitApi.register(Building.class, "production", (tip, b, acc) -> {
            if(!acc.trusted || b.block.consumers.length == 0) return;
            if(!(b instanceof GenericCrafterBuild || b instanceof DrillBuild || b instanceof UnitFactoryBuild || b instanceof ReconstructorBuild || b instanceof PumpBuild)) return;
            float e = b.efficiency;
            tip.text(Fmt.t("efficiency"), Fmt.pct(e), e >= 0.99f ? good : e > 0.01f ? Pal.accent : bad);
        });
    }

    static void storage(){
        WthitApi.register(Building.class, "items", (tip, b, acc) -> {
            if(!acc.trusted || b.items == null || !b.block.hasItems) return;
            int total = b.items.total();
            if(b instanceof CoreBuild c){
                tip.text(Fmt.t("capacity"), Fmt.n(c.storageCapacity) + Fmt.t("each"));
            }else if(b.block.itemCapacity > 1){
                if(total == 0 && !acc.details) return;
                if(b.block.group == mindustry.world.meta.BlockGroup.transportation) return;
                tip.text(Fmt.t("stored"), total + (b.block.separateItemCapacity ? "" : " / " + b.block.itemCapacity));
            }
            if(total == 0) return;
            Tooltip.Icons icons = tip.icons(null);
            int limit = acc.details ? 64 : 8, shown = 0, hidden = 0;
            for(Item item : content.items()){
                int amount = b.items.get(item);
                if(amount <= 0) continue;
                if(shown++ < limit) icons.add(item.uiIcon, Fmt.n(amount));
                else hidden++;
            }
            if(hidden > 0) icons.add(null, "+" + hidden);
        });

        WthitApi.register(Building.class, "liquids", (tip, b, acc) -> {
            if(!acc.trusted || b.liquids == null || !b.block.hasLiquids) return;
            int shown = 0;
            for(Liquid l : content.liquids()){
                float v = b.liquids.get(l);
                if(v < 0.05f) continue;
                tip.bar(l.localizedName, Fmt.n(v) + " / " + Fmt.n(b.block.liquidCapacity), v / b.block.liquidCapacity, l.barColor().cpy().mul(0.7f, 0.7f, 0.7f, 1f));
                if(++shown >= (acc.details ? 8 : 3)) break;
            }
        });

        WthitApi.register(Building.class, "general", (tip, b, acc) -> {
            if(!acc.trusted) return;
            Payload p = b.getPayload();
            if(p != null && p.content() != null) tip.icons(Fmt.t("payload")).add(p.content().uiIcon, p.content().localizedName);
        });
    }

    static void power(){
        WthitApi.register(Building.class, "power", (tip, b, acc) -> {
            if(!acc.trusted || b.power == null || !b.block.hasPower) return;
            ConsumePower cp = b.block.consPower;
            if(b instanceof GeneratorBuild g){
                tip.text(Fmt.t("generating"), Fmt.perSec(g.getPowerProduction() * 60f * b.timeScale()), good);
            }
            if(cp != null){
                if(cp.buffered){
                    float stored = b.power.status * cp.capacity;
                    tip.bar(Fmt.t("battery"), Fmt.n(stored) + " / " + Fmt.n(cp.capacity), b.power.status, Pal.powerBar.cpy().mul(0.7f, 0.7f, 0.7f, 1f));
                }else{
                    tip.text(Fmt.t("poweruse"), Fmt.perSec(cp.usage * 60f));
                    if(b.power.status < 0.999f) tip.text(Fmt.t("satisfaction"), Fmt.pct(b.power.status), bad);
                }
            }
            PowerGraph g = b.power.graph;
            if(g == null) return;
            float balance = g.getPowerBalance() * 60f;
            tip.text(Fmt.t("grid"), Fmt.signed(balance) + Fmt.t("persec"), balance >= 0 ? good : bad);
            if(g.getLastCapacity() + g.getLastPowerStored() > 0.5f){
                float cap = g.getTotalBatteryCapacity();
                float stored = g.getLastPowerStored();
                if(cap > 0) tip.bar(Fmt.t("gridstore"), Fmt.n(stored) + " / " + Fmt.n(cap), stored / cap, Pal.powerBar.cpy().mul(0.55f, 0.55f, 0.55f, 1f));
            }
            if(b.block instanceof PowerNode n) tip.text(Fmt.t("links"), b.power.links.size + " / " + n.maxNodes);
            if(acc.details){
                tip.text(Fmt.t("gridin"), Fmt.perSec(g.getLastScaledPowerIn() * 60f));
                tip.text(Fmt.t("gridout"), Fmt.perSec(g.getLastScaledPowerOut() * 60f));
            }
        });
    }
}
