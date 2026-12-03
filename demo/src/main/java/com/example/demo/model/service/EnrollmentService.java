
package com.example.demo.model.service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.TreeSet; // [13주차 연습문제]

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.context.ApplicationEventPublisher;

import com.example.demo.model.domain.Enrollment;
import com.example.demo.model.domain.Member;
import com.example.demo.model.domain.Post;

import com.example.demo.model.dto.SeatMessage;
import com.example.demo.model.dto.Notification;

import com.example.demo.model.repository.EnrollmentRepository;
import com.example.demo.model.repository.MemberRepository;
import com.example.demo.model.repository.PostRepository;

// [13주차]
import org.springframework.dao.DataIntegrityViolationException;

@Service // [11주차] 단계 4 : 신청 서비스
public class EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private MemberRepository memberRepository;

    // [12주차] 이벤트 발행
    @Autowired
    private ApplicationEventPublisher eventPublisher;

    // 내 신청 내역
    public List<Enrollment> findMine(String username) {
        return enrollmentRepository
                .findByMember_UsernameOrderByIdDesc(username);
    }

    // 바구니의 모집글을 한 번에 신청 확정
    @Transactional
    public int confirm(String username, Collection<Long> postIds) {

        if (postIds.isEmpty()) {
            throw new IllegalStateException(
                    "바구니가 비어 있습니다.");
        }

        Member member = memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException(
                        "회원이 존재하지 않습니다."));

        // [13주차 연습문제] 모집글 번호 순으로 정렬
        TreeSet<Long> sortedIds = new TreeSet<>(postIds);

        for (Long postId : postIds) {
            // Post post = postRepository.findById(postId)
                    // .orElseThrow(() -> new IllegalStateException(
                            // "삭제된 모집글이 바구니에 있습니다."));

            Post post = postRepository.findByIdForUpdate(postId) // [13주차] 단계 3 : 잠그고 읽는다 (다른 신청은 줄 서서 기다린다)
                        .orElseThrow(() -> new IllegalStateException("삭제된 모집글이 바구니에 있습니다."));
        
            if (!post.isRecruit()) { // [13주차] 단계 1 : API 는 화면(담기 버튼)을 거치지 않는다 → 서버에서 다시 검사
                throw new IllegalStateException("모집글이 아닙니다 : " + post.getTitle());
            }

            if (enrollmentRepository.existsByMemberAndPost(member, post)) {
                throw new IllegalStateException(
                        "이미 신청한 모집글입니다 : " + post.getTitle());
            }

            if (post.isFull()) {
                throw new IllegalStateException(
                        "정원이 마감되었습니다 : " + post.getTitle());
            }

            Enrollment enrollment = new Enrollment();

            enrollment.setMember(member);
            enrollment.setPost(post);
            enrollment.setCreatedAt(LocalDateTime.now());

            try {
                enrollmentRepository.save(enrollment);
            } catch (DataIntegrityViolationException e) { // [13주차] 단계 4 : UNIQUE 위반 = 같은 신청이 동시에 들어왔다
                throw new IllegalStateException("이미 신청한 모집글입니다 : " + post.getTitle());
            }
            // 신청 인원 1명 증가
            post.setAppliedCount(post.getAppliedCount() + 1);
            postRepository.save(post);

            // [12주차] 실시간 남은 자리 갱신
            eventPublisher.publishEvent(SeatMessage.from(post));

            // [12주차] 모집글 작성자에게 신청 알림
            String writer = post.getAuthor().getUsername();

            if (!writer.equals(username)) {
                eventPublisher.publishEvent(new Notification(
                        writer,
                        member.getName() + "님이 '" + post.getTitle()
                                + "' 에 신청했습니다. ("
                                + post.getAppliedCount() + "/"
                                + post.getCapacity() + ")",
                        post.getId()));
            }
        }

        // return postIds.size();
        return sortedIds.size();
    }

    // [11주차 연습문제] 신청 취소
    @Transactional
    public void cancel(Long id, String username) {

        // 1. 취소할 신청 내역 조회
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException(
                        "신청 내역이 없습니다."));

        // 2. 본인 신청인지 확인
        if (!enrollment.getMember().getUsername().equals(username)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "본인 신청만 취소할 수 있습니다.");
        }

        // 3. 신청 인원 1명 감소
        Post post = enrollment.getPost();
        Member member = enrollment.getMember();

        post.setAppliedCount(post.getAppliedCount() - 1);

        // 4. 신청 내역 삭제
        enrollmentRepository.delete(enrollment);

        // [12주차 연습문제 1] 남은 자리 실시간 갱신
        eventPublisher.publishEvent(SeatMessage.from(post));

        // [12주차 연습문제 1] 모집글 작성자에게 취소 알림
        String writer = post.getAuthor().getUsername();

        if (!writer.equals(username)) {
            eventPublisher.publishEvent(new Notification(
                    writer,
                    member.getName() + "님이 '" + post.getTitle()
                            + "' 신청을 취소했습니다.",
                    post.getId()));
        }
    }
}