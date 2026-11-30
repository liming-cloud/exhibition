package cn.exhibition.admin.auth;

import cn.exhibition.admin.controller.CarouselController;
import cn.exhibition.admin.controller.ExhibitionRegistrationController;
import cn.exhibition.admin.mapper.CarouselMapper;
import cn.exhibition.admin.mapper.ExhibitionDetailMapper;
import cn.exhibition.admin.mapper.ExhibitionRegistrationMapper;
import cn.exhibition.admin.service.impl.CarouselServiceImpl;
import cn.exhibition.admin.service.impl.ExhibitionRegistrationServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 登录校验：公开接口免登录，其余接口要求有效令牌
 */
@WebMvcTest({CarouselController.class, ExhibitionRegistrationController.class})
@Import({CarouselServiceImpl.class, ExhibitionRegistrationServiceImpl.class})
class AuthInterceptorTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private AuthTokens tokens;

    @Autowired
    private AuthProperties properties;

    @MockitoBean
    private CarouselMapper carouselMapper;

    @MockitoBean
    private ExhibitionRegistrationMapper registrationMapper;

    @MockitoBean
    private ExhibitionDetailMapper exhibitionDetailMapper;

    @Test
    void publicGet_needsNoToken() throws Exception {
        mvc.perform(get("/carousel/detail/1")).andExpect(status().isNotFound());
    }

    @Test
    void registrationSubmit_needsNoToken() throws Exception {
        // 校验失败说明请求已进入接口，没有被登录校验拦下
        mvc.perform(post("/exhibition/registration/submit").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void write_withoutToken_is401() throws Exception {
        expect401(mvc.perform(delete("/carousel/delete/1")));
        verifyNoInteractions(carouselMapper);
    }

    @Test
    void registrationList_withoutToken_is401() throws Exception {
        expect401(mvc.perform(get("/exhibition/registration/page")));
        verify(registrationMapper, never()).selectPage(any(), any());
    }

    @Test
    void unknownPath_withoutToken_is401() throws Exception {
        expect401(mvc.perform(get("/no-such-api")));
    }

    @Test
    void validToken_passes() throws Exception {
        // 令牌有效时进入接口：mock 删除 0 行，按记录不存在返回 404
        mvc.perform(delete("/carousel/delete/1").header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.issue().token()))
                .andExpect(status().isNotFound());
    }

    @Test
    void expiredToken_is401() throws Exception {
        Clock thirteenHoursAgo = Clock.fixed(Instant.now().minus(Duration.ofHours(13)), ZoneId.systemDefault());
        String expired = new AuthTokens(properties, thirteenHoursAgo).issue().token();
        expect401(mvc.perform(delete("/carousel/delete/1").header(HttpHeaders.AUTHORIZATION, "Bearer " + expired)));
    }

    @Test
    void tokenSignedWithOtherSecret_is401() throws Exception {
        AuthProperties other = new AuthProperties(properties.username(), properties.passwordHash(), "another-secret-0123456789abcdefghijk");
        String forged = new AuthTokens(other, Clock.systemDefaultZone()).issue().token();
        expect401(mvc.perform(delete("/carousel/delete/1").header(HttpHeaders.AUTHORIZATION, "Bearer " + forged)));
    }

    @Test
    void malformedHeader_is401() throws Exception {
        expect401(mvc.perform(delete("/carousel/delete/1").header(HttpHeaders.AUTHORIZATION, tokens.issue().token())));
        expect401(mvc.perform(delete("/carousel/delete/1").header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt")));
    }

    private static void expect401(ResultActions result) throws Exception {
        result.andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.msg").value("请先登录"));
    }
}
