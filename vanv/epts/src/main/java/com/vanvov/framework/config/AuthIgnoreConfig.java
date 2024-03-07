package com.vanvov.framework.config;

import com.vanvov.common.annotation.AuthIgnore;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 启动的时候，加载controller中不拦截的部分
 *
 * @author vanv
 * @date 2019/12/24 15:56
 */
@RequiredArgsConstructor
@Configuration
public class AuthIgnoreConfig implements InitializingBean {

    private final WebApplicationContext context;
    @Getter
    @Setter
    private List<String> ignoreUrls = new ArrayList<>();

    @Override
    public void afterPropertiesSet() {
        RequestMappingHandlerMapping mapping = context.getBean(RequestMappingHandlerMapping.class);
        Map<RequestMappingInfo, HandlerMethod> map = mapping.getHandlerMethods();
        map.keySet().forEach(info -> {
            if (info.getPatternsCondition() == null) return;

            HandlerMethod handlerMethod = map.get(info);
            AuthIgnore method = AnnotationUtils.findAnnotation(handlerMethod.getMethod(), AuthIgnore.class);
            if (method == null) return;
            info.getPatternsCondition().getPatterns().forEach(t -> ignoreUrls.add(t.replaceAll("\\{(.*?)}", "*")));
        });
    }
}
