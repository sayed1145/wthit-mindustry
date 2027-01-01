package wthit.api;

/** 传给 Provider 的查询上下文。 */
public class Accessor{
    /** 是否处于“详细模式”（原版为按住潜行键）。 */
    public boolean details;
    /** 目标是否可以查看完整内部数据（己方，或设置允许查看敌方）。 */
    public boolean trusted;
}
