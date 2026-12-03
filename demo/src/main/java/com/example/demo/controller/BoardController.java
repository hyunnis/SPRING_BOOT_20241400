
package com.example.demo.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.model.domain.Post;
import com.example.demo.model.dto.PostForm;
import com.example.demo.model.service.PostService;
import com.example.demo.model.service.CommentService;

// [11주차 연습문제]
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/board")
public class BoardController {

    @Autowired
    PostService postService;

    @Autowired
    CommentService commentService;

    // 게시판 목록 + 페이징 + 검색
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String keyword,
            Model model) {

        Page<Post> posts = postService.findPage(keyword, page);

        model.addAttribute("posts", posts.getContent());
        model.addAttribute("page", posts);
        model.addAttribute("keyword", keyword);

        // [9주차 연습문제] 목록 화면 제목
        model.addAttribute("listTitle", "게시판");

        return "board/list";
    }

    // [9주차 연습문제 2] 내가 쓴 글 모아 보기
    @GetMapping("/my")
    public String myPosts(Principal principal, Model model) {

        List<Post> posts =
                postService.findMyPosts(principal.getName());

        model.addAttribute("posts", posts);
        model.addAttribute("listTitle", "내가 쓴 글");

        return "board/list";
    }

    // 글쓰기 화면
    @GetMapping("/write")
    public String writeForm() {
        return "board/form";
    }

    // 글쓰기 처리
    @PostMapping("/write")
    public String write(
            PostForm postForm,
            Principal principal,
            Model model) {

        try {
            Post post = postService.write(
                    postForm, principal.getName());

            return "redirect:/board/" + post.getId();

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "board/form";
        }
    }

    // 게시글 상세 + 댓글
    @GetMapping("/{id}")
    public String detail(
            @PathVariable Long id,
            Model model) {

        // [9주차 연습문제 1] 상세 화면 조회 시 조회수 증가
        Post post = postService.read(id);

        model.addAttribute("post", post);
        model.addAttribute(
                "comments",
                commentService.findByPost(post));

        return "board/detail";
    }

    // 수정 화면
    @GetMapping("/{id}/edit")
    public String editForm(
            @PathVariable Long id,
            Model model) {

        Post post = postService.findForEdit(id);
        PostForm postForm = new PostForm();

        postForm.setTitle(post.getTitle());
        postForm.setContent(post.getContent());

        model.addAttribute("postForm", postForm);
        model.addAttribute("postId", id);

        return "board/form";
    }

    // 수정 처리
    @PostMapping("/{id}/edit")
    public String edit(
            @PathVariable Long id,
            PostForm postForm,
            Model model) {

        try {
            postService.edit(id, postForm);

            return "redirect:/board/" + id;

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("postId", id);

            return "board/form";
        }
    }

    // [11주차 연습문제 2] 신청자가 있는 모집글 삭제 방지
    @PostMapping("/{id}/delete")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirect) {

        try {
            postService.delete(id);

            return "redirect:/board?deleted";

        } catch (IllegalStateException e) {

            return "redirect:/board/" + id + "?deleteError";
        }
    }
}
