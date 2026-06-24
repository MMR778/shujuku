package org.example.service.impl;

import org.example.dto.BookRequest;
import org.example.entity.Book;
import org.example.mapper.BookMapper;
import org.example.mapper.BorrowRecordMapper;
import org.example.service.AdminBookService;
import org.example.vo.AdminBookVO;
import org.example.vo.AdminBorrowVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminBookServiceImpl implements AdminBookService {

    private final BookMapper bookMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    public AdminBookServiceImpl(BookMapper bookMapper, BorrowRecordMapper borrowRecordMapper) {
        this.bookMapper = bookMapper;
        this.borrowRecordMapper = borrowRecordMapper;
    }

    @Override
    public List<AdminBookVO> listBooks(String keyword, String searchField, Integer isActive) {
        return bookMapper.listBooks(keyword, searchField, isActive);
    }

    @Override
    public void addBook(BookRequest request) {
        Book book = new Book();
        book.setIsbn(request.getIsbn());
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPublisher(request.getPublisher());
        book.setPublishYear(request.getPublishYear());
        book.setCategory(request.getCategory());
        book.setDescription(request.getDescription());
        book.setCoverImage(request.getCoverImage());
        book.setTotalCopies(request.getTotalCopies());
        book.setLocation(request.getLocation());
        book.setPrice(request.getPrice());
        bookMapper.insert(book);
    }

    @Override
    public void updateBook(Integer bookId, BookRequest request) {
        Book book = bookMapper.findById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        book.setIsbn(request.getIsbn());
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setPublisher(request.getPublisher());
        book.setPublishYear(request.getPublishYear());
        book.setCategory(request.getCategory());
        book.setDescription(request.getDescription());
        book.setCoverImage(request.getCoverImage());
        book.setTotalCopies(request.getTotalCopies());
        book.setLocation(request.getLocation());
        book.setPrice(request.getPrice());
        bookMapper.update(book);
    }

    @Override
    public void enableBook(Integer bookId) {
        bookMapper.enable(bookId);
    }

    @Override
    public void disableBook(Integer bookId) {
        bookMapper.disable(bookId);
    }

    @Override
    public List<AdminBorrowVO> listAllBorrows(String keyword, String status) {
        return borrowRecordMapper.listAllBorrows(keyword, status);
    }

    @Override
    @Transactional
    public void returnBook(Integer recordId) {
        borrowRecordMapper.returnBook(recordId);
        var record = borrowRecordMapper.findById(recordId);
        if (record != null) {
            bookMapper.increaseAvailable(record.getBookId());
        }
    }

    @Override
    public List<String> getCategories() {
        return bookMapper.getCategories();
    }
}