
package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/hello", "/detailed_web.html",
                                 "/login", "/signup", "/error").permitAll()
                .requestMatchers("/css/**", "/js/**", "/images/**", "/fonts/**").permitAll()
                //.requestMatchers("/admin/**").hasRole("ADMIN") // [6주차] 관리자만
                .requestMatchers("/admin/**","/api/admin/**") // 나머지 : 로그인 필요
                .hasRole("ADMIN")
                //[6주차 연습문제] 회원목록 접근 권한 설정
                .requestMatchers("/testdb")
                .hasAnyRole("ADMIN", "MANAGER")
                .requestMatchers("/api/hello").permitAll()
                //[11주차] 포스터 이미지 : 누구나 (올리기는 글쓰기라서 로그인 해야함)
                .requestMatchers("/uploads/**").permitAll()
                //[12주차] 실시간 연결 : 누구나
                .requestMatchers("/ws").permitAll()
                // (남은 자리는 비로그인도 본다, 개인 알림은 로그인한 사람만 받는다)
                
                // [9주차] 게시판 목록·상세 : 누구나 접근 가능
                .requestMatchers("/board", "/board/{id:\\d+}").permitAll()
                .anyRequest().authenticated()) // 나머지는 로그인 필요(/mypage 등)
                


            // 2. 폼 로그인 설정(인증)
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/")
                .failureUrl("/login?error")
                .permitAll())

            //3. 로그아웃 설정
            .logout(logout -> logout
                .logoutUrl("/logout") // 로그아웃처리 URL
                .logoutSuccessUrl("/login?logout") // 로그아웃 후 이동
                .invalidateHttpSession(true) // 세션 삭제
                .deleteCookies("JSESSIONID", "remember-me")) // 쿠키 삭제

            //4. [5주차] 로그인 상태 유지
            .rememberMe(remember -> remember
                .key("portfolio-remember-me-key") // 쿠키 서명용 비밀 키
                .tokenValiditySeconds(60 * 60 * 24 * 7) // 7일 유지
            )

            //5.[7주차] REST API 설정
            .httpBasic(Customizer.withDefaults()) // Postman : 요청마다 아이디·비밀번호 (Basic 인증)

            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**")) // JSON API 는 CSRF 토큰 검사 제외

            .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor( // 로그인 안 한 API 요청 :
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), // 로그인 화면(302) 대신 401
                request -> request.getRequestURI().startsWith("/api/")));

        return http.build();
    }
}
