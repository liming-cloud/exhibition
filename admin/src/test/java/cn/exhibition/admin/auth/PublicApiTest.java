package cn.exhibition.admin.auth;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.util.ClassUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 免登录的接口只有官网要用的这些；新增接口默认需要登录，要公开必须同时改这份清单
 */
class PublicApiTest {

    @Test
    void publicEndpoints_matchWhitelist() throws Exception {
        assertThat(publicEndpoints()).containsExactlyInAnyOrder(
                "POST /auth/login",
                "GET /exhibition/page", "GET /exhibition/detail/{id}", "GET /exhibition/featured",
                "GET /exhibition/area", "GET /exhibition/countries", "GET /exhibition/years",
                "GET /information/page", "GET /information/detail/{id}",
                "GET /cases/page", "GET /cases/detail/{id}",
                "GET /subsidies/page", "GET /subsidies/detail/{id}",
                "GET /carousel/page", "GET /carousel/detail/{id}",
                "GET /contact/info", "GET /contact/consultants", "GET /exhibition/consultants/{id}",
                "GET /file/preview",
                "GET /download/list", "GET /download/{id}",
                "POST /exhibition/registration/submit");
    }

    private static List<String> publicEndpoints() throws ClassNotFoundException {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));
        List<String> result = new ArrayList<>();
        for (var bean : scanner.findCandidateComponents("cn.exhibition.admin")) {
            Class<?> controller = ClassUtils.forName(bean.getBeanClassName(), null);
            RequestMapping base = AnnotatedElementUtils.findMergedAnnotation(controller, RequestMapping.class);
            String prefix = base != null && base.path().length > 0 ? base.path()[0] : "";
            for (Method method : controller.getDeclaredMethods()) {
                RequestMapping mapping = AnnotatedElementUtils.findMergedAnnotation(method, RequestMapping.class);
                if (mapping != null && method.isAnnotationPresent(PublicApi.class)) {
                    String path = mapping.path().length > 0 ? mapping.path()[0] : "";
                    result.add(mapping.method()[0] + " " + prefix + path);
                }
            }
        }
        return result;
    }
}
