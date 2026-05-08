package com.studentmgmt.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * XSS（跨站脚本攻击）防护过滤器
 * 
 * <p>XSS攻击原理：攻击者在网页中注入恶意脚本代码，当其他用户浏览该页面时，
 * 脚本在用户浏览器中执行，可窃取Cookie、会话信息或执行恶意操作。
 * 
 * <p>防护策略：
 * <ol>
 *   <li>HTML实体转义 - 将&lt;、&gt;、&amp;等特殊字符转为HTML实体</li>
 *   <li>危险标签移除 - 过滤&lt;script&gt;、javascript:等危险内容</li>
 *   <li>事件属性过滤 - 移除onclick、onerror等事件处理器</li>
 * </ol>
 * 
 * <p>处理范围：
 * <ul>
 *   <li>所有请求参数（getParameter、getParameterValues、getParameterMap）</li>
 *   <li>请求头（getHeader）</li>
 * </ul>
 * 
 * <p>注意：此过滤器在所有请求上生效，可能影响需要接收HTML内容的场景（如富文本编辑器）。
 * 如有此需求，需要针对特定接口做白名单处理。
 */
@Component
@Order(1) // 最先执行，确保后续处理的数据已清理
public class XssFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // 使用包装器替换原始请求，所有参数获取都会经过XSS清理
        chain.doFilter(new XssHttpServletRequestWrapper((HttpServletRequest) request), response);
    }

    /**
     * XSS请求包装器
     * 
     * <p>通过装饰器模式包装HttpServletRequest，重写参数获取方法，
     * 在返回参数值之前进行XSS清理。
     */
    private static class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

        public XssHttpServletRequestWrapper(HttpServletRequest request) {
            super(request);
        }

        /**
         * 获取单个参数值（清理后）
         */
        @Override
        public String getParameter(String name) {
            String value = super.getParameter(name);
            return cleanXss(value);
        }

        /**
         * 获取参数值数组（每个值都清理）
         */
        @Override
        public String[] getParameterValues(String name) {
            String[] values = super.getParameterValues(name);
            if (values == null) {
                return null;
            }
            String[] cleanValues = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                cleanValues[i] = cleanXss(values[i]);
            }
            return cleanValues;
        }

        /**
         * 获取所有参数Map（所有值都清理）
         */
        @Override
        public Map<String, String[]> getParameterMap() {
            Map<String, String[]> originalMap = super.getParameterMap();
            Map<String, String[]> cleanMap = new HashMap<>();
            for (Map.Entry<String, String[]> entry : originalMap.entrySet()) {
                String[] values = entry.getValue();
                String[] cleanValues = new String[values.length];
                for (int i = 0; i < values.length; i++) {
                    cleanValues[i] = cleanXss(values[i]);
                }
                cleanMap.put(entry.getKey(), cleanValues);
            }
            return cleanMap;
        }

        /**
         * 获取请求头（清理后）
         */
        @Override
        public String getHeader(String name) {
            String value = super.getHeader(name);
            return cleanXss(value);
        }

        /**
         * 清理XSS攻击字符
         * 
         * <p>处理步骤：
         * <ol>
         *   <li>HTML实体转义（使用Spring的HtmlUtils）</li>
         *   <li>移除&lt;script&gt;标签及内容</li>
         *   <li>移除javascript:伪协议</li>
         *   <li>移除事件处理器属性（on*）</li>
         * </ol>
         * 
         * @param value 原始值
         * @return 清理后的安全值
         */
        private String cleanXss(String value) {
            if (value == null || value.isEmpty()) {
                return value;
            }
            // Step 1: HTML实体转义（< → &lt; 等）
            value = HtmlUtils.htmlEscape(value);
            
            // Step 2: 移除<script>标签（即使已转义，也作为额外防护）
            value = value.replaceAll("(?i)<script.*?>.*?</script.*?>", "");
            
            // Step 3: 移除javascript:伪协议
            value = value.replaceAll("(?i)<.*?javascript:.*?>.*?</.*?>", "");
            
            // Step 4: 移除事件处理器（onclick, onerror等）
            value = value.replaceAll("(?i)<.*?\\s+on.*?>.*?</.*?>", "");
            
            return value;
        }
    }
}
