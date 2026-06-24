package org.example.service;

import org.example.vo.LibrarianBookVO;
import org.example.vo.LibrarianBorrowVO;

import java.util.List;

public interface LibrarianBookService {

    List<LibrarianBookVO> listBooks(String keyword);

    List<LibrarianBorrowVO> listBorrows(String keyword, String status);

    void returnBook(Integer librarianId, Integer recordId);

    List<String> getCategories();

    List<String> getAuthors();
}