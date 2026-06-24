package org.example.service;

import org.example.dto.BookRequest;
import org.example.vo.AdminBookVO;
import org.example.vo.AdminBorrowVO;
import org.example.vo.ReaderBookVO;
import org.example.vo.ReaderBorrowVO;

import java.util.List;

public interface ReaderBorrowService {

    List<ReaderBookVO> listBooks(Integer readerId, String keyword);

    List<ReaderBorrowVO> listMyBorrows(Integer readerId, String status);

    void borrowBook(Integer readerId, Integer bookId);

    void returnBook(Integer readerId, Integer recordId);

    List<ReaderBookVO> listFavorites(Integer readerId, String keyword);

    void addFavorite(Integer readerId, Integer bookId);

    void removeFavorite(Integer readerId, Integer bookId);
}