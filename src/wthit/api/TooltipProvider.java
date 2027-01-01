package wthit.api;

/** 信息提供器，对应原版 WTHIT 的 IBlockComponentProvider / IEntityComponentProvider。 */
public interface TooltipProvider<T>{
    void append(Tooltip tip, T target, Accessor accessor);
}
