package wthit;

import arc.Events;
import arc.util.Log;
import mindustry.game.EventType.ClientLoadEvent;
import mindustry.mod.Mod;
import wthit.hud.Hud;
import wthit.plugins.BuildingPlugins;
import wthit.plugins.CombatLogisticsPlugins;
import wthit.plugins.UnitTerrainPlugins;

import static mindustry.Vars.*;

/**
 * WTHIT (What The Hell Is That) 的 Mindustry 移植版。
 * 原作：badasintended/wthit（CC BY-NC-SA 4.0），本移植沿用同一许可。
 */
public class WthitMod extends Mod{
    public static final String version = "1.0.0";

    public WthitMod(){
        Events.on(ClientLoadEvent.class, e -> {
            if(headless) return;
            Cfg.load();
            BuildingPlugins.register();
            CombatLogisticsPlugins.register();
            UnitTerrainPlugins.register();
            Hud.create();
            SettingsUI.register();
            Log.info("[WTHIT] @ loaded", version);
        });
    }
}
