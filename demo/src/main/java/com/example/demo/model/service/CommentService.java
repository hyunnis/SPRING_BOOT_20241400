
package com.example.demo.model.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.model.domain.Comment;
import com.example.demo.model.domain.Member;
import com.example.demo.model.domain.Post;
import com.example.demo.model.repository.CommentRepository;
import com.example.demo.model.repository.MemberRepository;

// [10주차]
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

// [12주차 연습문제] 댓글 실시간 알림
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import com.example.demo.model.dto.Notification;

@Service // 댓글 서비스
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private PostService postService;

    // [12주차 연습문제] 이벤트 발행
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    // 이 글의 댓글 목록
    public List<Comment> findByPost(Post post) {
        return commentRepository.findByPostOrderByIdAsc(post);
    }

    // [12주차 연습문제] 트랜잭션 추가
    @Transactional
    public Comment write(Long postId, String content, String username) {

        // 댓글 입력값 검사
        if (content == null || content.isBlank()
                || content.length() > 500) {
            throw new IllegalArgumentException(
                    "댓글은 1~500자로 입력하세요.");
        }

        // 게시글 조회 (없는 글이면 404)
        Post post = postService.findById(postId);

        Member author = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "회원이 존재하지 않습니다."));

        Comment comment = new Comment();

        comment.setContent(content.trim());
        comment.setPost(post);
        comment.setAuthor(author);
        comment.setCreatedAt(LocalDateTime.now());

        // 댓글 DB 저장
        Comment savedComment = commentRepository.save(comment);

        // [12주차 연습문제 2] 게시글 작성자 확인
        String writer = post.getAuthor().getUsername();

        // [12주차 연습문제 2] 댓글 알림 발송
        // 자신의 글에 댓글을 작성하면 알림을 보내지 않음
        if (!writer.equals(username)) {
            eventPublisher.publishEvent(new Notification(
                    writer,
                    author.getName() + "님이 '" + post.getTitle()
                            + "'에 댓글을 남겼습니다.",
                    post.getId()));
        }

        return savedComment;
    }

    // 댓글 삭제 (본인 또는 관리자)
    public void delete(Long id) {

        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "댓글이 존재하지 않습니다."));

        if (!isAdmin()) {
            checkWriter(comment);
        }

        commentRepository.delete(comment); // DELETE
    }

    // 로그인한 사람이 댓글 작성자인지 확인
    private void checkWriter(Comment comment) {

        Authentication auth = SecurityContextHolder
                .getContext().getAuthentication();

        if (auth == null
                || !comment.getAuthor().getUsername()
                        .equals(auth.getName())) {
            throw new AccessDeniedException(
                    "본인이 쓴 댓글만 삭제할 수 있습니다.");
        }
    }

    // 로그인한 사람이 관리자인지 확인
    private boolean isAdmin() {

        Authentication auth = SecurityContextHolder
                .getContext().getAuthentication();

        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a ->
                        a.getAuthority().equals("ROLE_ADMIN"));
    }
}
