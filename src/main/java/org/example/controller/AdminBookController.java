package org.example.controller;

import jakarta.servlet.http.HttpSession;
import org.example.common.Result;
import org.example.dto.BookRequest;
import org.example.service.AdminBookService;
import org.example.vo.AdminBookVO;
import org.example.vo.AdminBorrowVO;
import org.example.vo.LoginUserVO;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminBookController {

    private final AdminBookService adminBookService;

    public AdminBookController(AdminBookService adminBookService) {
        this.adminBookService = adminBookService;
    }

    @GetMapping("/books")
    public Result<List<AdminBookVO>> listBooks(@RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) String searchField,
                                               @RequestParam(required = false) Integer isActive,
                                               HttpSession session) {
        try {
            getLoginAdminId(session);
            List<AdminBookVO> list = adminBookService.listBooks(keyword, searchField, isActive);
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @PostMapping("/books")
    public Result<Void> addBook(@RequestBody BookRequest request, HttpSession session) {
        try {
            getLoginAdminId(session);
            adminBookService.addBook(request);
            return Result.success("图书新增成功", null);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @PutMapping("/books/{bookId}")
    public Result<Void> updateBook(@PathVariable Integer bookId,
                                   @RequestBody BookRequest request,
                                   HttpSession session) {
        try {
            getLoginAdminId(session);
            adminBookService.updateBook(bookId, request);
            return Result.success("图书修改成功", null);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @PutMapping("/books/{bookId}/enable")
    public Result<Void> enableBook(@PathVariable Integer bookId, HttpSession session) {
        try {
            getLoginAdminId(session);
            adminBookService.enableBook(bookId);
            return Result.success("图书已启用", null);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @PutMapping("/books/{bookId}/disable")
    public Result<Void> disableBook(@PathVariable Integer bookId, HttpSession session) {
        try {
            getLoginAdminId(session);
            adminBookService.disableBook(bookId);
            return Result.success("图书已停用", null);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @GetMapping("/borrows")
    public Result<List<AdminBorrowVO>> listAllBorrows(@RequestParam(required = false) String keyword,
                                                      @RequestParam(required = false) String status,
                                                      HttpSession session) {
        try {
            getLoginAdminId(session);
            List<AdminBorrowVO> list = adminBookService.listAllBorrows(keyword, status);
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @PostMapping("/borrows/{recordId}/return")
    public Result<Void> returnBook(@PathVariable Integer recordId, HttpSession session) {
        try {
            getLoginAdminId(session);
            adminBookService.returnBook(recordId);
            return Result.success("归还操作成功", null);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @GetMapping("/images")
    public Result<List<String>> listImages(HttpSession session) {
        try {
            getLoginAdminId(session);
            List<String> imageList = new ArrayList<>();
            File imagesDir = new File("src/main/resources/static/images/books");
            if (!imagesDir.exists() || !imagesDir.isDirectory()) {
                return Result.success(imageList);
            }
            String[] extensions = {".jpg", ".jpeg", ".png", ".gif", ".webp"};
            File[] files = imagesDir.listFiles((dir, name) -> {
                String lower = name.toLowerCase();
                for (String ext : extensions) {
                    if (lower.endsWith(ext)) return true;
                }
                return false;
            });
            if (files != null) {
                for (File file : files) {
                    imageList.add("/images/" + file.getName());
                }
            }
            return Result.success(imageList);
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    @GetMapping("/categories")
    public Result<List<String>> getCategories(HttpSession session) {
        try {
            getLoginAdminId(session);
            return Result.success(adminBookService.getCategories());
        } catch (RuntimeException e) {
            return Result.error(500, e.getMessage());
        }
    }

    private Integer getLoginAdminId(HttpSession session) {
        LoginUserVO loginUser = (LoginUserVO) session.getAttribute("loginUser");
        if (loginUser == null) {
            throw new RuntimeException("用户未登录");
        }
        if (!"admin".equals(loginUser.getRole())) {
            throw new RuntimeException("当前用户不是管理员，不能访问管理端接口");
        }
        return loginUser.getUserId();
    }
}