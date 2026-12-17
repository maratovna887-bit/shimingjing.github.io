package com.example.onlinequiz;

import com.example.onlinequiz.repository.QuestionRepository;
import com.example.onlinequiz.repository.ResultRepository;
import com.example.onlinequiz.repository.UserRepository;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"quiz.admin.email=admin@example.test", "quiz.admin.password=Admin-Quiz-123"})
@ActiveProfiles("demo")
@AutoConfigureMockMvc
class OnlineQuizIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired QuestionRepository questions;
    @Autowired UserRepository users;
    @Autowired ResultRepository results;
    @Autowired PasswordEncoder encoder;
    @Autowired Journey journey;

    @Test
    void fullRouteAndInventory() {
        String email="admin@example.test";
        assertThat(journey.toggle(email,0)).isEqualTo("poor");
        assertThat(journey.check(email,0,"wrong")).isEqualTo("retry");
        int step=0;
        for(var unit:Journey.route){
            for(var task:unit.tasks()){
                assertThat(journey.check(email,step++,task.solution())).isEqualTo("good");
            }
        }
        assertThat(journey.check(email,30,"")).isEqualTo("locked");
        assertThat(journey.profile(email).xp).isEqualTo(8125);
        for(int i=0;i<4;i++){
            journey.toggle(email,i);
            journey.toggle(email,i);
            assertThat(journey.profile(email).visible(i)).isFalse();
        }
        assertThat(journey.profile(email).pearls).isEqualTo(1010);
    }

    @Test
    void studentJourneyStoresOnePrivateResult() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(containsString("біліміңізді тексеріңіз")));
        mvc.perform(get("/quiz/java")).andExpect(status().is3xxRedirection());
        mvc.perform(post("/register").with(csrf()).param("email", "invalid"))
                .andExpect(status().isOk()).andExpect(content().string(containsString("пішімі дұрыс емес")));
        String email = "student@example.test";
        var registration = post("/register").with(csrf()).param("username", "Студент")
                .param("email", "Student@example.test").param("password", "Test-Password-123");
        mvc.perform(registration).andExpect(redirectedUrl("/login?registered"));
        mvc.perform(registration).andExpect(content().string(containsString("пошта тіркелген")));
        var saved = users.findByEmail(email).orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo("Test-Password-123");
        assertThat(encoder.matches("Test-Password-123", saved.getPassword())).isTrue();
        mvc.perform(formLogin().user("email", email).password("wrong-password")).andExpect(unauthenticated());
        MockHttpSession student = login(email, "Test-Password-123");
        mvc.perform(get("/dashboard").session(student)).andExpect(redirectedUrl("/onboarding"));
        mvc.perform(post("/begin").session(student).with(csrf()).param("goal","study").param("target","2").param("mode","skip")).andExpect(redirectedUrl("/dashboard"));
        mvc.perform(get("/ocean-map?locale=ru").session(student)).andExpect(status().isOk());
        for(String[] attempt:new String[][]{{"2","juggles"},{"0","juggling"},{"0","juggling"},{"1","at"},{"2","juggles"}})
            mvc.perform(post("/answer").session(student).with(csrf()).param("step",attempt[0]).param("response",attempt[1]))
                    .andExpect(status().is3xxRedirection());
        mvc.perform(post("/decorate").session(student).with(csrf()).param("item","0")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/dashboard").session(student)).andExpect(status().isOk());
        var diver=journey.profile(email);
        assertThat(diver.xp).isEqualTo(905);
        assertThat(diver.pearls).isEqualTo(115);
        mvc.perform(get("/admin/questions").session(student)).andExpect(status().isForbidden());
        mvc.perform(get("/quizzes").session(student)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Spring және веб")));
        var open = mvc.perform(get("/quiz/java").session(student)).andExpect(status().isOk())
                .andExpect(content().string(containsString("type=\"radio\""))).andReturn();
        var token = Pattern.compile("name=\"token\" value=\"([^\"]+)\"")
                .matcher(open.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8));
        assertThat(token.find()).isTrue();
        var javaQuestions = questions.findByCategoryOrderByIdAsc("java");
        assertThat(javaQuestions).hasSize(5);
        var submit = post("/quiz/java").session(student).with(csrf()).param("token", token.group(1));
        for (var q : javaQuestions.subList(0, 4)) {
            submit.param("q" + q.getId(), q.getCorrectAnswer());
        }
        var resultUrl = mvc.perform(submit).andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        mvc.perform(get(resultUrl).session(student)).andExpect(status().isOk())
                .andExpect(content().string(containsString("80%")));
        mvc.perform(get("/results").session(student)).andExpect(status().isOk())
                .andExpect(content().string(containsString("80%")));
        mvc.perform(submit).andExpect(redirectedUrl("/quizzes"));
        assertThat(results.findByUserEmailOrderByIdDesc(email)).singleElement()
                .satisfies(result -> {
                    assertThat(result.getScore()).isEqualTo(4);
                    assertThat(result.getIncorrect()).isEqualTo(1);
                });
        mvc.perform(get(resultUrl).session(login("admin@example.test", "Admin-Quiz-123")))
                .andExpect(status().isNotFound());
    }

    @Test
    void adminCanCreateReadUpdateAndDeleteQuestion() throws Exception {
        var admin = login("admin@example.test", "Admin-Quiz-123");
        mvc.perform(get("/admin/questions/new").session(admin)).andExpect(status().isOk());
        mvc.perform(questionForm(post("/admin/questions").session(admin), "Тексеру сұрағы")
                        .param("correctAnswer", "A")).andExpect(redirectedUrl("/admin/questions"));
        var created = questions.findAll().stream().filter(q -> q.getQuestionText().equals("Тексеру сұрағы"))
                .findFirst().orElseThrow();
        mvc.perform(get("/admin/questions").session(admin)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Тексеру сұрағы")));
        mvc.perform(get("/admin/questions/{id}/edit", created.getId()).session(admin)).andExpect(status().isOk());
        mvc.perform(questionForm(post("/admin/questions/{id}", created.getId()).session(admin), "Жаңа мәтін")
                        .param("correctAnswer", "B")).andExpect(redirectedUrl("/admin/questions"));
        assertThat(questions.findById(created.getId()).orElseThrow().getCorrectAnswer()).isEqualTo("B");
        mvc.perform(post("/admin/questions/{id}/delete", created.getId()).session(admin))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/questions/{id}/delete", created.getId()).session(admin).with(csrf()))
                .andExpect(redirectedUrl("/admin/questions"));
        assertThat(questions.findById(created.getId())).isEmpty();
    }

    private MockHttpSession login(String email, String password) throws Exception {
        var request = mvc.perform(formLogin().user("email", email).password(password))
                .andExpect(authenticated().withUsername(email)).andReturn().getRequest();
        return (MockHttpSession) request.getSession(false);
    }

    private MockHttpServletRequestBuilder questionForm(MockHttpServletRequestBuilder request, String text) {
        return request.with(csrf()).param("category", "spring").param("questionText", text)
                .param("optionA", "Бір").param("optionB", "Екі")
                .param("optionC", "Үш").param("optionD", "Төрт");
    }
}
