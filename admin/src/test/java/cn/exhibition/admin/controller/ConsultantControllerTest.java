package cn.exhibition.admin.controller;

import cn.exhibition.admin.auth.LoggedIn;
import cn.exhibition.admin.domain.entity.ConsultantPo;
import cn.exhibition.admin.mapper.ConsultantMapper;
import cn.exhibition.admin.service.impl.ConsultantServiceImpl;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ConsultantController.class)
@Import({ConsultantServiceImpl.class, LoggedIn.class})
class ConsultantControllerTest {

    private static final String BODY = """
            {"name":"王经理","title":"欧洲展会顾问","phone":"138 0000 0001","wechat":"yabo-wang","sort":1,
             "id":99,"createTime":"2020-01-01 00:00:00"}""";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ConsultantMapper mapper;

    @Test
    void list_returnsMockShape() throws Exception {
        ConsultantPo po = new ConsultantPo();
        po.setId(1);
        po.setName("王经理");
        po.setTitle("欧洲展会顾问");
        po.setPhone("138 0000 0001");
        po.setWechat("yabo-wang");
        po.setSort(1);
        when(mapper.selectList(any(Wrapper.class))).thenReturn(List.of(po));

        mvc.perform(get("/contact/consultants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].id").value(1))
                .andExpect(jsonPath("$.data[0].name").value("王经理"))
                .andExpect(jsonPath("$.data[0].title").value("欧洲展会顾问"))
                .andExpect(jsonPath("$.data[0].phone").value("138 0000 0001"))
                .andExpect(jsonPath("$.data[0].wechat").value("yabo-wang"))
                .andExpect(jsonPath("$.data[0].sort").value(1));
    }

    @Test
    void add_savesFormFieldsOnly() throws Exception {
        mvc.perform(post("/contact/consultants/add").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<ConsultantPo> saved = ArgumentCaptor.forClass(ConsultantPo.class);
        verify(mapper).insert(saved.capture());
        assertThat(saved.getValue().getName()).isEqualTo("王经理");
        assertThat(saved.getValue().getWechat()).isEqualTo("yabo-wang");
        // 前端传的 id、createTime 不生效
        assertThat(saved.getValue().getId()).isNull();
        assertThat(saved.getValue().getCreateTime()).isNull();
    }

    @Test
    void add_savesContinents() throws Exception {
        mvc.perform(post("/contact/consultants/add").contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("\"sort\":1,", "\"sort\":1,\"continents\":[\"EU\",\"AF\"],")))
                .andExpect(status().isOk());

        ArgumentCaptor<ConsultantPo> saved = ArgumentCaptor.forClass(ConsultantPo.class);
        verify(mapper).insert(saved.capture());
        assertThat(saved.getValue().getContinents()).containsExactly("EU", "AF");
    }

    @Test
    void add_rejectsBadContinentCode() throws Exception {
        mvc.perform(post("/contact/consultants/add").contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("\"sort\":1,", "\"sort\":1,\"continents\":[\"欧洲\"],")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("负责大洲不正确"));
        verify(mapper, never()).insert(any(ConsultantPo.class));
    }

    @Test
    void add_wechatIsOptional() throws Exception {
        mvc.perform(post("/contact/consultants/add").contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("\"wechat\":\"yabo-wang\",", "")))
                .andExpect(status().isOk());
    }

    @Test
    void add_rejectsInvalidFields() throws Exception {
        mvc.perform(post("/contact/consultants/add").contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("\"name\":\"王经理\"", "\"name\":\" \"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("姓名不能为空"));
        mvc.perform(post("/contact/consultants/add").contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("\"phone\":\"138 0000 0001\",", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("电话不能为空"));
        mvc.perform(post("/contact/consultants/add").contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("\"sort\":1", "\"sort\":1000")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("排序范围 0-999"));
        verify(mapper, never()).insert(any(ConsultantPo.class));
    }

    @Test
    void update_usesPathIdOr404() throws Exception {
        when(mapper.updateById(any(ConsultantPo.class))).thenReturn(1, 0);

        mvc.perform(put("/contact/consultants/update/7").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isOk());
        ArgumentCaptor<ConsultantPo> saved = ArgumentCaptor.forClass(ConsultantPo.class);
        verify(mapper).updateById(saved.capture());
        assertThat(saved.getValue().getId()).isEqualTo(7);

        mvc.perform(put("/contact/consultants/update/8").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.msg").value("顾问不存在"));
    }

    @Test
    void delete_okOr404() throws Exception {
        when(mapper.deleteById(1)).thenReturn(1);

        mvc.perform(delete("/contact/consultants/delete/1"))
                .andExpect(status().isOk());
        mvc.perform(delete("/contact/consultants/delete/2"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.msg").value("顾问不存在"));
    }
}
