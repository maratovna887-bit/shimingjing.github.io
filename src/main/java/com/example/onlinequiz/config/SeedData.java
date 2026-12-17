package com.example.onlinequiz.config;

import com.example.onlinequiz.model.Question;
import com.example.onlinequiz.repository.QuestionRepository;
import com.example.onlinequiz.service.UserService;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedData {
    @Bean
    CommandLineRunner seed(QuestionRepository questions, UserService users,
                           @Value("${quiz.admin.email}") String email,
                           @Value("${quiz.admin.password}") String password) {
        return args -> {
            if (questions.count() == 0) {
                questions.saveAll(List.of(
                        new Question("java", "Java тілінде класс жариялайтын кілт сөз қандай?", "class", "define", "struct", "create", "A", "initial-1"),
                        new Question("java", "Бүтін санды сақтау үшін қай тип қолданылады?", "boolean", "int", "String", "double", "B", "initial-2"),
                        new Question("java", "Шартты тексеретін оператор қайсы?", "import", "package", "if", "return", "C", "initial-3"),
                        new Question("java", "Java бағдарламасының негізгі кіру әдісі қалай аталады?", "print", "start", "init", "main", "D", "initial-4"),
                        new Question("java", "Массивтің алғашқы элементінің индексі қандай?", "0", "1", "−1", "Массив ұзындығына тең", "A", "initial-5"),
                        new Question("spring", "HTTP GET сұранысын өңдеу үшін қай аннотация қолданылады?", "@Entity", "@GetMapping", "@Service", "@Id", "B", "initial-6"),
                        new Question("spring", "JPA моделін белгілейтін аннотация қайсы?", "@Bean", "@Controller", "@Entity", "@RequestParam", "C", "initial-7"),
                        new Question("spring", "Thymeleaf жобада қандай қызмет атқарады?", "SQL сұраныстарын орындайды", "Құпиясөзді хэштейді", "Java кодын компиляциялайды", "HTML үлгілерін деректермен толықтырады", "D", "initial-8"),
                        new Question("spring", "Құпиясөзді сақтау алдында қай алгоритм қолданылады?", "BCrypt", "Base64", "UTF-8", "AES", "A", "initial-9"),
                        new Question("spring", "Тест нәтижелері қай кестеде сақталады?", "users", "results", "questions", "sessions", "B", "initial-10")
                ));
            }
            users.createInitialAdmin(email, password);
        };
    }
}
