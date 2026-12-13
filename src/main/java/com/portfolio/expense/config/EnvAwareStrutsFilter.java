package com.portfolio.expense.config;

import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import org.apache.struts2.dispatcher.filter.StrutsPrepareAndExecuteFilter;

import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * StrutsPrepareAndExecuteFilter that lets the environment toggle devMode
 * (STRUTS_DEV_MODE=true) without editing struts.xml. Struts treats filter init-params as
 * constants with the highest precedence. Default is devMode=false (production-safe:
 * no stack traces, no config reloading, OGNL allowlist fully active).
 */
public class EnvAwareStrutsFilter extends StrutsPrepareAndExecuteFilter {

    @Override
    public void init(FilterConfig original) throws ServletException {
        Map<String, String> params = new LinkedHashMap<>();
        for (String name : Collections.list(original.getInitParameterNames())) {
            params.put(name, original.getInitParameter(name));
        }
        params.put("struts.devMode", String.valueOf(AppConfig.strutsDevMode()));

        super.init(new FilterConfig() {
            @Override public String getFilterName() { return original.getFilterName(); }
            @Override public ServletContext getServletContext() { return original.getServletContext(); }
            @Override public String getInitParameter(String name) { return params.get(name); }
            @Override public Enumeration<String> getInitParameterNames() { return Collections.enumeration(params.keySet()); }
        });
    }
}
