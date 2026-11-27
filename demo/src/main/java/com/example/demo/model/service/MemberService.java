
package com.example.demo.model.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.model.domain.Member;
import com.example.demo.model.dto.MemberForm;
import com.example.demo.model.repository.MemberRepository;

// [6주차 연습문제]
import org.springframework.security.core.context.SecurityContextHolder;

// [10주차]
import com.example.demo.model.repository.PostRepository;
import com.example.demo.model.repository.CommentRepository;

// [11주차 연습문제2]
import com.example.demo.model.repository.EnrollmentRepository;

@Service // 서비스 등록
public class MemberService implements UserDetailsService {

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    // SecurityConfig 에 등록한 BCryptPasswordEncoder 주입
    private PasswordEncoder passwordEncoder;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;

    // [11주차 연습문제2] 신청 내역 확인
    @Autowired
    private EnrollmentRepository enrollmentRepository;

    // 관리자가 부여할 수 있는 권한
    // [6주차 연습문제] 매니저 권한 추가
    private static final List<String> ROLES =
            List.of("USER", "MANAGER", "ADMIN");

    // 회원가입
    public Member signup(MemberForm form) {

        // 아이디, 비밀번호, 이름 필수 입력 검사
        if (isBlank(form.getUsername())
                || isBlank(form.getPassword())
                || isBlank(form.getName())) {
            throw new IllegalArgumentException(
                    "아이디, 비밀번호, 이름은 필수입니다.");
        }

        // [5주차 연습문제] 비밀번호 확인 검증
        if (!form.getPassword().equals(form.getPasswordConfirm())) {
            throw new IllegalArgumentException(
                    "비밀번호가 일치하지 않습니다.");
        }

        // 아이디 중복 검사
        if (memberRepository.existsByUsername(form.getUsername())) {
            throw new IllegalArgumentException(
                    "이미 사용 중인 아이디입니다.");
        }

        Member member = new Member();

        member.setUsername(form.getUsername());
        member.setPassword(passwordEncoder.encode(form.getPassword()));
        member.setName(form.getName());
        member.setRole("USER"); // 기본 권한

        return memberRepository.save(member);
    }

    // 로그인 시 시큐리티가 자동 호출
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        Member member = memberRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "회원 없음 : " + username));

        return User.builder()
                .username(member.getUsername())
                .password(member.getPassword())
                .roles(member.getRole())
                .build();
    }

    // 로그인한 아이디로 회원 조회
    public Member findByUsername(String username) {

        return memberRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "회원이 존재하지 않습니다 : " + username));
    }

    // 전체 회원 조회
    public List<Member> findAll() {

        return memberRepository.findAll(Sort.by("id"));
    }

    // [7주차 연습문제] 아이디 또는 이름으로 회원 검색
    public List<Member> search(String keyword) {

        // 검색어가 없으면 전체 회원 조회
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }

        // 아이디 또는 이름에 검색어가 포함된 회원 조회
        return memberRepository
                .findByUsernameContainingOrNameContaining(
                        keyword, keyword);
    }

    // 관리자만 권한 변경 가능
    @PreAuthorize("hasRole('ADMIN')")
    public Member changeRole(Long id, String role) {

        if (role == null || !ROLES.contains(role)) {
            throw new IllegalArgumentException(
                    "허용되지 않는 권한입니다 : " + role);
        }

        Member member = memberRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "회원이 존재하지 않습니다."));

        // [6주차 연습문제] 현재 로그인한 관리자 확인
        String currentUsername = SecurityContextHolder
                .getContext().getAuthentication().getName();

        // [6주차 연습문제] 자신의 권한 변경 방지
        if (member.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException(
                    "자기 자신의 권한 변경·삭제는 할 수 없습니다.");
        }

        member.setRole(role);

        return memberRepository.save(member);
    }

    // 관리자만 회원 삭제 가능
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteMember(Long id) {

        Member member = memberRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "회원이 존재하지 않습니다."));

        // [6주차 연습문제] 현재 로그인한 관리자 확인
        String currentUsername = SecurityContextHolder
                .getContext().getAuthentication().getName();

        // [6주차 연습문제] 자기 자신 삭제 방지
        if (member.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException(
                    "자기 자신의 권한 변경·삭제는 할 수 없습니다.");
        }

        // [10주차] 게시글 및 댓글 작성 여부 확인
        if (postRepository.existsByAuthor(member)
                || commentRepository.existsByAuthor(member)) {
            throw new IllegalArgumentException(
                    "작성한 글이나 댓글이 있는 회원은 삭제할 수 없습니다.");
        }

        memberRepository.delete(member); // DELETE
    }

    // 회원 번호로 조회
    public Optional<Member> findById(Long id) {
        return memberRepository.findById(id);
    }

    // null 이거나 빈 문자열 또는 공백만 있는지 확인
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
