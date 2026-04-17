package com.recruit.project.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 路由配置信息
 *
 * @author Recruit
 */
@Data
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class RouterVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 路由名字 */
    private String name;

    /** 路由地址 */
    private String path;

    /** 是否隐藏路由，当设置 true 的时候该路由不会在侧边栏出现 */
    private boolean hidden;

    /** 重定向地址 */
    private String redirect;

    /** 组件地址 */
    private String component;

    /** 路由参数 */
    private String query;

    /** 是否总是显示 */
    private Boolean alwaysShow;

    /** 其他元素 */
    private MetaVO meta;

    /** 子路由 */
    private List<RouterVO> children;

    /**
     * 路由meta信息
     */
    @Data
    public static class MetaVO implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        /** 设置该路由在侧边栏和面包屑中展示的名字 */
        private String title;

        /** 设置该路由的图标 */
        private String icon;

        /** 设置为true，则不会被 <keep-alive>缓存 */
        private boolean noCache;

        /** 内链地址 */
        private String link;

        public MetaVO() {
        }

        public MetaVO(String title, String icon) {
            this.title = title;
            this.icon = icon;
        }

        public MetaVO(String title, String icon, boolean noCache) {
            this.title = title;
            this.icon = icon;
            this.noCache = noCache;
        }

        public MetaVO(String title, String icon, String link) {
            this.title = title;
            this.icon = icon;
            this.link = link;
        }

        public MetaVO(String title, String icon, boolean noCache, String link) {
            this.title = title;
            this.icon = icon;
            this.noCache = noCache;
            this.link = link;
        }
    }
}
