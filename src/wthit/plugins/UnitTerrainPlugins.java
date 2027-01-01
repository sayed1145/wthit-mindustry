package wthit.plugins;

import arc.graphics.Color;
import mindustry.ai.types.CommandAI;
import mindustry.ai.types.LogicAI;
import mindustry.content.Blocks;
import mindustry.gen.Payloadc;
import mindustry.gen.Unit;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.type.StatusEffect;
import mindustry.world.Tile;
import mindustry.world.blocks.production.Drill;
import mindustry.world.meta.Attribute;
import wthit.Fmt;
import wthit.api.*;

import static mindustry.Vars.*;

/** 单位与地形（矿物 / 地板）。 */
public class UnitTerrainPlugins{
    static final Color bad = Color.valueOf("ff6b6b"), good = Color.valueOf("7ee787");

    public static void register(){
        units();
        terrain();
    }

    static void units(){
        WthitApi.register(Unit.class, "general", (tip, u, acc) -> {
            tip.bar(Fmt.t("health"), Fmt.n((float)Math.ceil(u.health)) + " / " + Fmt.n(u.maxHealth), u.health / u.maxHealth, Color.valueOf("c0392b"));
            if(u.shield > 0.5f) tip.bar(Fmt.t("shield"), Fmt.n(u.shield), u.shield / Math.max(u.maxHealth, u.shield), Pal.shield.cpy().mul(0.6f, 0.6f, 0.6f, 1f));
        });

        WthitApi.register(Unit.class, "units", (tip, u, acc) -> {
            if(u.armor > 0) tip.text(Fmt.t("armor"), Fmt.n(u.armor));
            tip.text(Fmt.t("movement"), u.type.flying ? Fmt.t("flying") : u.type.naval ? Fmt.t("naval") : Fmt.t("ground"));

            Tooltip.Icons fx = null;
            for(StatusEffect s : content.statusEffects()){
                if(!u.hasEffect(s) || !s.show) continue;
                if(fx == null) fx = tip.icons(Fmt.t("status"));
                fx.add(s.uiIcon, s.localizedName);
            }

            if(!acc.trusted) return;

            if(u.isPlayer()){
                tip.text(Fmt.t("control"), Fmt.t("player") + " " + u.getPlayer().coloredName());
            }else if(u.controller() instanceof LogicAI){
                tip.text(Fmt.t("control"), Fmt.t("logicai"), Pal.accent);
            }else if(u.controller() instanceof CommandAI ai && ai.command != null){
                tip.text(Fmt.t("command"), ai.command.localized());
            }

            if(u.stack.amount > 0 && u.stack.item != null){
                tip.icons(Fmt.t("carrying")).add(u.stack.item.uiIcon, u.stack.amount + " / " + u.type.itemCapacity);
            }
            if(u instanceof Payloadc p && u.type.payloadCapacity > 0 && !p.payloads().isEmpty()){
                Tooltip.Icons icons = tip.icons(Fmt.t("payload"));
                p.payloads().each(pl -> {
                    if(pl.content() != null) icons.add(pl.content().uiIcon, "");
                });
            }
            if(u.type.weapons.size > 0 && u.type.dpsEstimate > 0){
                tip.text(Fmt.t("dps"), Fmt.n(u.type.dpsEstimate), Pal.accent);
            }
            if(acc.details){
                tip.text(Fmt.t("speed"), Fmt.n(u.type.speed * 60f / tilesize) + Fmt.t("tps"));
                if(u.type.maxRange > 0) tip.text(Fmt.t("range"), Fmt.n(u.type.maxRange / tilesize) + Fmt.t("tiles"));
                if(u.type.buildSpeed > 0) tip.text(Fmt.t("buildspeed"), Fmt.pct(u.type.buildSpeed));
                if(u.type.mineTier >= 0) tip.text(Fmt.t("minetier"), String.valueOf(u.type.mineTier));
            }
        });
    }

    static void terrain(){
        WthitApi.register(Tile.class, "terrain", (tip, tile, acc) -> {
            Item item = tile.wallDrop();
            boolean wall = item != null;
            if(item == null && tile.block() == Blocks.air) item = tile.drop();

            if(item != null){
                Unit me = player.unit();
                boolean can = me != null && me.type.mineTier >= item.hardness && (wall ? me.type.mineWalls : me.type.mineFloor) && me.type.mineSpeed > 0;
                // 对应原版 WTHIT 的 “可采集 ✔/✘”
                tip.text(Fmt.t("harvestable"), (can ? mindustry.gen.Iconc.ok + " " + Fmt.t("yes") : mindustry.gen.Iconc.cancel + " " + Fmt.t("no")), can ? good : bad);
                tip.icons(Fmt.t("drops")).add(item.uiIcon, item.localizedName);
                tip.text(Fmt.t("hardness"), String.valueOf(item.hardness));
                if(!wall){
                    Drill best = null;
                    for(mindustry.world.Block b : content.blocks()){
                        if(!(b instanceof Drill d) || d.tier < item.hardness || d.blockedItem == item || (d.blockedItems != null && d.blockedItems.contains(item))) continue;
                        if(!b.environmentBuildable() || !b.isOnPlanet(state.getPlanet()) || b.isHidden()) continue;
                        if(best == null || d.tier < best.tier) best = d;
                    }
                    if(best != null) tip.icons(Fmt.t("mindrill")).add(best.uiIcon, best.localizedName);
                }
            }else{
                if(tile.floor().liquidDrop != null){
                    tip.icons(Fmt.t("liquid")).add(tile.floor().liquidDrop.uiIcon, tile.floor().liquidDrop.localizedName);
                }
                if(tile.block() == Blocks.air){
                    if(Math.abs(tile.floor().speedMultiplier - 1f) > 0.01f) tip.text(Fmt.t("movespeed"), Fmt.pct(tile.floor().speedMultiplier));
                    if(tile.floor().status != mindustry.content.StatusEffects.none) tip.icons(Fmt.t("status")).add(tile.floor().status.uiIcon, tile.floor().status.localizedName);
                }
            }

            for(Attribute a : Attribute.all){
                float v = tile.floor().attributes.get(a);
                if(Math.abs(v) > 0.001f && (acc.details || item == null)){
                    tip.text(Fmt.t("attribute") + " " + attrName(a), Fmt.signed(v * 100) + "%");
                }
            }
            if(acc.details) tip.text(Fmt.t("coords"), tile.x + ", " + tile.y);
        });
    }

    static String attrName(Attribute a){
        return arc.Core.bundle.get("wthit.attr." + a.name, a.name);
    }
}
