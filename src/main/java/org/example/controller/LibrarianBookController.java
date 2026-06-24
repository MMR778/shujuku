package org.example.controller;

import jakarta.servlet.http.HttpSession;
import org.example.common.Result;
import org.example.service.LibrarianBookService;
import org.example.vo.LibrarianBookVO;
import org.example.vo.LibrarianBorrowVO;
import org.example.vo.LoginUserVO;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/librarian")
public class LibrarianBookController {

    private final LibrarianBookService librarianBookService;

    public LibrarianBookController(LibrarianBookService librarianBookService) {
        this.librarianBookService = librarianBookService;
    }

    @GetMapping("/books")
    public Result<List<LibrarianBookVO>> listBooks(@RequestParam(required = false) String keyword,
                                                   HttpSession session) {
        try {
            getLoginLibrarianId(session);
            List<LibrarianBookVO> list = librarianBookService.listBooks(keyword);
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(401, e.getMessage());
        }
    }

    @GetMapping("/borrows")
    public Result<List<LibrarianBorrowVO>> listBorrows(@RequestParam(required = false) String keyword,
                                                       @RequestParam(required = false) String status,
                                                       HttpSession session) {
        try {
            getLoginLibrarianId(session);
            List<LibrarianBorrowVO> list = librarianBookService.listBorrows(keyword, status);
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @PostMapping("/borrows/{recordId}/return")
    public Result<Void> returnBook(@PathVariable Integer recordId, HttpSession session) {
        try {
            Integer librarianId = getLoginLibrarianId(session);
            librarianBookService.returnBook(librarianId, recordId);
            return Result.success("归还操作成功", null);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @GetMapping("/categories")
    public Result<List<String>> getCategories(HttpSession session) {
        try {
            getLoginLibrarianId(session);
            return Result.success(librarianBookService.getCategories());
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @GetMapping("/authors")
    public Result<List<String>> getAuthors(HttpSession session) {
        try {
            getLoginLibrarianId(session);
            return Result.success(librarianBookService.getAuthors());
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    private Integer getLoginLibrarianId(HttpSession session) {
        LoginUserVO loginUser = (LoginUserVO) session.getAttribute("loginUser");
        if (loginUser == null) {
            throw new RuntimeException("用户未登录");
        }
        if (!"librarian".equals(loginUser.getRole())) {
            throw new RuntimeException("当前用户不是图书管理员，不能访问图书管理员端接口");
        }
        return loginUser.getUserId();
    }
}