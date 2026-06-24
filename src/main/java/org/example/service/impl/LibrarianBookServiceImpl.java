package org.example.service.impl;

import org.example.mapper.BookMapper;
import org.example.mapper.BorrowRecordMapper;
import org.example.service.LibrarianBookService;
import org.example.vo.LibrarianBookVO;
import org.example.vo.LibrarianBorrowVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LibrarianBookServiceImpl implements LibrarianBookService {

    private final BookMapper bookMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    public LibrarianBookServiceImpl(BookMapper bookMapper, BorrowRecordMapper borrowRecordMapper) {
        this.bookMapper = bookMapper;
        this.borrowRecordMapper = borrowRecordMapper;
    }

    @Override
    public List<LibrarianBookVO> listBooks(String keyword) {
        return bookMapper.listLibrarianBooks(keyword);
    }

    @Override
    public List<LibrarianBorrowVO> listBorrows(String keyword, String status) {
        return borrowRecordMapper.listLibrarianBorrows(keyword, status);
    }

    @Override
    @Transactional
    public void returnBook(Integer librarianId, Integer recordId) {
        var record = borrowRecordMapper.findById(recordId);
        if (record == null) {
            throw new RuntimeException("借阅记录不存在");
        }
        if (!"borrowing".equals(record.getStatus())) {
            throw new RuntimeException("该记录不是借阅中状态");
        }

        borrowRecordMapper.returnBook(recordId);
        bookMapper.increaseAvailable(record.getBookId());
    }

    @Override
    public List<String> getCategories() {
        return bookMapper.getCategories();
    }

    @Override
    public List<String> getAuthors() {
        return bookMapper.getAuthors();
    }
}