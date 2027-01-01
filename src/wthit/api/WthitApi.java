package wthit.api;

import arc.func.Boolf;
import arc.struct.Seq;
import arc.util.Log;

/**
 * 公开 API：其他 Java 模组可以注册自己的 Provider。
 * <pre>WthitApi.register(MyBuild.class, "general", (tip, build, acc) -&gt; tip.text("热量", "42"));</pre>
 */
public class WthitApi{
    private static final Seq<Reg<?>> providers = new Seq<>();

    private static class Reg<T>{
        final Class<T> type;
        final String plugin;
        final TooltipProvider<? super T> provider;
        boolean failed;

        Reg(Class<T> type, String plugin, TooltipProvider<? super T> provider){
            this.type = type;
            this.plugin = plugin;
            this.provider = provider;
        }

        void run(Tooltip tip, Object target, Accessor acc){
            provider.append(tip, type.cast(target), acc);
        }
    }

    /** 插件分组名，设置界面中可单独开关。 */
    public static final String[] plugins = {"general", "production", "items", "liquids", "power", "combat", "logistics", "logic", "units", "terrain"};

    public static <T> void register(Class<T> type, String plugin, TooltipProvider<? super T> provider){
        providers.add(new Reg<>(type, plugin, provider));
    }

    public static void collect(Tooltip tip, Object target, Accessor acc, Boolf<String> enabled){
        for(Reg<?> r : providers){
            if(!r.type.isInstance(target) || !enabled.get(r.plugin)) continue;
            try{
                r.run(tip, target, acc);
            }catch(Throwable t){
                // 单个 Provider 出错（例如第三方模组方块）不影响整个 HUD
                if(!r.failed){
                    r.failed = true;
                    Log.err("[WTHIT] provider '" + r.plugin + "' failed for " + target.getClass().getName(), t);
                }
            }
        }
    }

    public static int count(){
        return providers.size;
    }
}
