package com.example.onlinequiz.config;
import java.util.Locale;
import org.springframework.context.annotation.*;
import org.springframework.web.servlet.config.annotation.*;
import org.springframework.web.servlet.i18n.*;
@Configuration
public class Languages implements WebMvcConfigurer {
    @Bean CookieLocaleResolver localeResolver(){
        var resolver=new CookieLocaleResolver("ollingo");
        resolver.setDefaultLocale(Locale.forLanguageTag("kk"));
        resolver.setCookieMaxAge(java.time.Duration.ofDays(365));
        return resolver;
    }
    public void addInterceptors(InterceptorRegistry registry){
        var change=new LocaleChangeInterceptor();
        change.setIgnoreInvalidLocale(true);
        registry.addInterceptor(change);
    }
}
