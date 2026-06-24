package org.example.controller;

import jakarta.servlet.http.HttpSession;
import org.example.common.Result;
import org.example.dto.BorrowRequest;
import org.example.dto.ReviewRequest;
import org.example.service.ReaderBorrowService;
import org.example.vo.LoginUserVO;
import org.example.vo.ReaderBookVO;
import org.example.vo.ReaderBorrowVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reader")
public class ReaderBorrowController {

    private final ReaderBorrowService readerBorrowService;

    public ReaderBorrowController(ReaderBorrowService readerBorrowService) {
        this.readerBorrowService = readerBorrowService;
    }

    @GetMapping("/books")
    public Result<List<ReaderBookVO>> listBooks(@RequestParam(required = false) String keyword,
                                                HttpSession session) {
        try {
            Integer readerId = getLoginReaderId(session);
            List<ReaderBookVO> list = readerBorrowService.listBooks(readerId, keyword);
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(401, e.getMessage());
        }
    }

    @GetMapping("/borrows")
    public Result<List<ReaderBorrowVO>> listMyBorrows(@RequestParam(required = false) String status,
                                                      HttpSession session) {
        try {
            Integer readerId = getLoginReaderId(session);
            List<ReaderBorrowVO> list = readerBorrowService.listMyBorrows(readerId, status);
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(401, e.getMessage());
        }
    }

    @PostMapping("/borrows")
    public Result<Void> borrowBook(@RequestBody BorrowRequest request, HttpSession session) {
        try {
            Integer readerId = getLoginReaderId(session);
            readerBorrowService.borrowBook(readerId, request.getBookId());
            return Result.success("借阅成功", null);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @PostMapping("/borrows/{recordId}/return")
    public Result<Void> returnBook(@PathVariable Integer recordId, HttpSession session) {
        try {
            Integer readerId = getLoginReaderId(session);
            readerBorrowService.returnBook(readerId, recordId);
            return Result.success("归还成功", null);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @GetMapping("/favorites")
    public Result<List<ReaderBookVO>> listFavorites(@RequestParam(required = false) String keyword,
                                                    HttpSession session) {
        try {
            Integer readerId = getLoginReaderId(session);
            List<ReaderBookVO> list = readerBorrowService.listFavorites(readerId, keyword);
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(401, e.getMessage());
        }
    }

    @PostMapping("/books/{bookId}/favorite")
    public Result<Void> addFavorite(@PathVariable Integer bookId, HttpSession session) {
        try {
            Integer readerId = getLoginReaderId(session);
            readerBorrowService.addFavorite(readerId, bookId);
            return Result.success("收藏成功", null);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @DeleteMapping("/books/{bookId}/favorite")
    public Result<Void> removeFavorite(@PathVariable Integer bookId, HttpSession session) {
        try {
            Integer readerId = getLoginReaderId(session);
            readerBorrowService.removeFavorite(readerId, bookId);
            return Result.success("取消收藏成功", null);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @PostMapping("/reviews")
    public Result<Void> submitReview(@RequestBody ReviewRequest request, HttpSession session) {
        try {
            Integer readerId = getLoginReaderId(session);
            return Result.success("书评提交成功", null);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    private Integer getLoginReaderId(HttpSession session) {
        LoginUserVO loginUser = (LoginUserVO) session.getAttribute("loginUser");
        if (loginUser == null) {
            throw new RuntimeException("用户未登录");
        }
        if (!"reader".equals(loginUser.getRole())) {
            throw new RuntimeException("当前用户不是读者，不能访问读者端接口");
        }
        return loginUser.getUserId();
    }
}