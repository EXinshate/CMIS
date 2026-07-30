package com.cmis.common.constant;

/**
 * 公共常量。
 */
public final class CommonConstants {

    private CommonConstants() {}

    /** 逻辑删除 - 未删除 */
    public static final boolean NOT_DELETED = false;
    /** 逻辑删除 - 已删除 */
    public static final boolean DELETED = true;

    /** 通用 - 启用 */
    public static final boolean ENABLED = true;
    /** 通用 - 禁用 */
    public static final boolean DISABLED = false;

    /** 默认页大小 */
    public static final int DEFAULT_PAGE_SIZE = 10;
    /** 最大页大小 */
    public static final int MAX_PAGE_SIZE = 200;

    /** 编码 */
    public static final String UTF_8 = "UTF-8";
}