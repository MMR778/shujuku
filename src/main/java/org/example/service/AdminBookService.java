package org.example.service;

import org.example.dto.BookRequest;
import org.example.vo.AdminBookVO;
import org.example.vo.AdminBorrowVO;

import java.util.List;

public interface AdminBookService {

    List<AdminBookVO> listBooks(String keyword, String searchField, Integer isActive);

    void addBook(BookRequest request);

    void updateBook(Integer bookId, BookRequest request);

    void enableBook(Integer bookId);

    void disableBook(Integer bookId);

    List<AdminBorrowVO> listAllBorrows(String keyword, String status);

    void returnBook(Integer recordId);

    List<String> getCategories();
}