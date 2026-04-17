package com.recruit.framework.security;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.regex.Pattern;

/**
 * XSS 攻击防护过滤器
 * 
 * 功能：
 * 1. 过滤请求参数中的 XSS 攻击代码
 * 2. 过滤请求头中的危险字符
 * 3. 支持白名单路径排除
 * 
 * 防护策略：
 * - 转义 HTML 特殊字符
 * - 移除危险的 JavaScript 代码
 * - 移除事件处理属性
 * 
 * @author recruit-system
 * @since 1.0.0
 */
@Component
@WebFilter(urlPatterns = "/*", filterName = "xssFilter")
@Order(1)
public class XssFilter implements Filter {

    // XSS 危险模式匹配
    private static final Pattern[] XSS_PATTERNS = {
        // Script 标签
        Pattern.compile("<script>(.*?)</script>", Pattern.CASE_INSENSITIVE),
        Pattern.compile("</script>", Pattern.CASE_INSENSITIVE),
        Pattern.compile("<script(.*?)>", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        // eval 函数
        Pattern.compile("eval\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        // expression 表达式
        Pattern.compile("expression\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        // JavaScript 协议
        Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
        Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE),
        // 事件处理器
        Pattern.compile("onload(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        Pattern.compile("onerror(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        Pattern.compile("onclick(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        Pattern.compile("onmouseover(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        Pattern.compile("onfocus(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        // iframe 和 frame
        Pattern.compile("<iframe(.*?)>", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        Pattern.compile("<frame(.*?)>", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        // object 和 embed
        Pattern.compile("<object(.*?)>", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),
        Pattern.compile("<embed(.*?)>", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL)
    };

    // 白名单路径（不进行 XSS 过滤）
    private static final String[] EXCLUDE_PATHS = {
        "/api/doc.html",
        "/api/swagger-resources",
        "/api/v3/api-docs"
    };

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 初始化配置
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        
        // 检查是否在白名单中
        String uri = httpRequest.getRequestURI();
        for (String excludePath : EXCLUDE_PATHS) {
            if (uri.startsWith(excludePath)) {
                chain.doFilter(request, response);
                return;
            }
        }
        
        // 使用 XSS 包装器处理请求
        chain.doFilter(new XssHttpServletRequestWrapper(httpRequest), response);
    }

    @Override
    public void destroy() {
        // 清理资源
    }

    /**
     * XSS 防护请求包装器
     */
    private static class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

        public XssHttpServletRequestWrapper(HttpServletRequest request) {
            super(request);
        }

        @Override
        public String getHeader(String name) {
            String value = super.getHeader(name);
            return cleanXss(value);
        }

        @Override
        public String getParameter(String name) {
            String value = super.getParameter(name);
            return cleanXss(value);
        }

        @Override
        public String[] getParameterValues(String name) {
            String[] values = super.getParameterValues(name);
            if (values == null) {
                return null;
            }
            int count = values.length;
            String[] cleanValues = new String[count];
            for (int i = 0; i < count; i++) {
                cleanValues[i] = cleanXss(values[i]);
            }
            return cleanValues;
        }

        /**
         * 清理 XSS 攻击代码
         */
        private String cleanXss(String value) {
            if (!StringUtils.hasText(value)) {
                return value;
            }
            
            // 应用所有 XSS 模式过滤
            for (Pattern pattern : XSS_PATTERNS) {
                value = pattern.matcher(value).replaceAll("");
            }
            
            // HTML 实体编码
            value = escapeHtml(value);
            
            return value;
        }

        /**
         * HTML 特殊字符转义
         */
        private String escapeHtml(String value) {
            if (!StringUtils.hasText(value)) {
                return value;
            }
            
            StringBuilder sb = new StringBuilder(value.length() * 2);
            for (int i = 0; i < value.length(); i++) {
                char c = value.charAt(i);
                switch (c) {
                    case '<':
                        sb.append("&lt;");
                        break;
                    case '>':
                        sb.append("&gt;");
                        break;
                    case '&':
                        sb.append("&amp;");
                        break;
                    case '"':
                        sb.append("&quot;");
                        break;
                    case '\'':
                        sb.append("&#x27;");
                        break;
                    case '/':
                        sb.append("&#x2F;");
                        break;
                    default:
                        sb.append(c);
                }
            }
            return sb.toString();
        }
    }
}
