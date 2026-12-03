
package com.example.demo.model.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.demo.model.domain.Member;
import com.example.demo.model.domain.Post;
import com.example.demo.model.dto.PostForm;
import com.example.demo.model.repository.MemberRepository;
import com.example.demo.model.repository.PostRepository;

// [9주차] 게시글 상세 조회 및 404 오류 처리
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

// [9주차] 게시글 수정·삭제 권한 확인
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

// [10주차]
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

// [11주차]
import java.util.Collection;

// [11주차 연습문제]
import com.example.demo.model.repository.EnrollmentRepository;
import org.springframework.transaction.annotation.Transactional;

@Service // 게시판 서비스
public class PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private MemberRepository memberRepository;

    // [11주차] 단계 2 : 업로드 파일 저장소
    @Autowired
    private FileStore fileStore;

    // [11주차 연습문제] 신청 내역 확인
    @Autowired
    private EnrollmentRepository enrollmentRepository;

    // 전체 목록 (최신 글이 위로)
    public List<Post> findAll() {
        return postRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id"));
    }

    // [11주차] 바구니에 담긴 글들
    public List<Post> findAllById(Collection<Long> ids) {
        return postRepository.findAllById(ids);
    }

    // [9주차] 글 1개 조회 (없으면 404)
    public Post findById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "글이 존재하지 않습니다."));
    }

    // [9주차 연습문제 1] 게시글 조회수 증가 (추가)
    @Transactional
    public Post read(Long id) {

        Post post = findById(id);

        post.setViewCount(post.getViewCount() + 1);

        return postRepository.save(post);
    }

    // [9주차 연습문제 2] 내가 쓴 글 최신순 조회 (추가)
    public List<Post> findMyPosts(String username) {

        return postRepository
                .findByAuthor_UsernameOrderByIdDesc(username);
    }

    // 글쓰기 (작성자 = 로그인한 회원)
    public Post write(PostForm form, String username) {

        validate(form);

        Member author = memberRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "회원이 존재하지 않습니다."));

        Post post = new Post();

        post.setTitle(form.getTitle().trim());
        post.setContent(form.getContent());
        post.setAuthor(author);
        post.setCreatedAt(LocalDateTime.now());

        return postRepository.save(post); // INSERT
    }

    private void validate(PostForm form) {

        // 빈 값 검사
        if (form.getTitle() == null
                || form.getTitle().isBlank()
                || form.getContent() == null
                || form.getContent().isBlank()) {
            throw new IllegalArgumentException(
                    "제목과 내용을 모두 입력하세요.");
        }

        if (form.getTitle().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "제목은 100자까지 입력할 수 있습니다.");
        }
    }

    // 수정 화면에 보여줄 글 (본인 글만)
    public Post findForEdit(Long id) {

        Post post = findById(id);
        checkWriter(post);

        return post;
    }

    // 글 수정
    public Post edit(Long id, PostForm form) {

        Post post = findForEdit(id);

        validate(form);

        post.setTitle(form.getTitle().trim());
        post.setContent(form.getContent());

        // [11주차] 포스터 저장
        post.setPosterFile(fileStore.save(form.getPoster()));

        post.setUpdatedAt(LocalDateTime.now());

        return postRepository.save(post); // UPDATE
    }

    // 한 페이지에 보여 줄 글 수
    public static final int PAGE_SIZE = 10;

    // [10주차] 단계 1 : 페이지 목록
    public Page<Post> findPage(int page) {

        PageRequest pageable = PageRequest.of(
                Math.max(page, 0),
                PAGE_SIZE,
                Sort.by(Sort.Direction.DESC, "id"));

        return postRepository.findAll(pageable);
    }

    // [11주차 연습문제 2] 신청자가 있는 모집글 삭제 방지
    @Transactional
    public void delete(Long id) {

        Post post = findById(id);

        // 관리자가 아니면 작성자 확인
        if (!isAdmin()) {
            checkWriter(post);
        }

        // 신청자가 있는 모집글은 삭제 불가
        if (enrollmentRepository.existsByPost(post)) {
            throw new IllegalStateException(
                    "신청자가 있는 모집글은 삭제할 수 없습니다.");
        }

        // 게시글 삭제
        postRepository.delete(post);

        // 업로드된 포스터 파일도 삭제
        fileStore.delete(post.getPosterFile());
    }

    // [9주차] 로그인한 사람이 글쓴이인지 확인
    private void checkWriter(Post post) {

        String loginUsername = SecurityContextHolder
                .getContext().getAuthentication().getName();

        if (!post.getAuthor().getUsername().equals(loginUsername)) {
            throw new AccessDeniedException(
                    "본인이 쓴 글만 수정·삭제할 수 있습니다.");
        }
    }

    // [9주차] 로그인한 사람이 관리자인지 확인
    private boolean isAdmin() {

        Authentication auth = SecurityContextHolder
                .getContext().getAuthentication();

        return auth.getAuthorities().stream()
                .anyMatch(a ->
                        a.getAuthority().equals("ROLE_ADMIN"));
    }

    // [10주차] 단계 2 : 페이지 목록 + 검색
    public Page<Post> findPage(String keyword, int page) {

        PageRequest pageable = PageRequest.of(
                Math.max(page, 0),
                PAGE_SIZE,
                Sort.by(Sort.Direction.DESC, "id"));

        if (keyword == null || keyword.isBlank()) {
            return postRepository.findAll(pageable);
        }

        return postRepository.search(keyword.trim(), pageable);
    }
}
