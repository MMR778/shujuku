package org.example.service.impl;

import org.example.entity.BorrowRecord;
import org.example.mapper.BookMapper;
import org.example.mapper.BorrowRecordMapper;
import org.example.service.ReaderBorrowService;
import org.example.vo.ReaderBookVO;
import org.example.vo.ReaderBorrowVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReaderBorrowServiceImpl implements ReaderBorrowService {

    private static final int MAX_BORROW_COUNT = 5;

    private final BookMapper bookMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    public ReaderBorrowServiceImpl(BookMapper bookMapper, BorrowRecordMapper borrowRecordMapper) {
        this.bookMapper = bookMapper;
        this.borrowRecordMapper = borrowRecordMapper;
    }

    @Override
    public List<ReaderBookVO> listBooks(Integer readerId, String keyword) {
        return bookMapper.listReaderBooks(readerId, keyword);
    }

    @Override
    public List<ReaderBorrowVO> listMyBorrows(Integer readerId, String status) {
        return borrowRecordMapper.listReaderBorrows(readerId, status);
    }

    @Override
    @Transactional
    public void borrowBook(Integer readerId, Integer bookId) {
        int activeBorrows = borrowRecordMapper.countActiveBorrows(readerId);
        if (activeBorrows >= MAX_BORROW_COUNT) {
            throw new RuntimeException("借阅数量已达上限（" + MAX_BORROW_COUNT + "本），请先归还后再借阅");
        }

        var book = bookMapper.findById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        if (book.getIsActive() == 0) {
            throw new RuntimeException("该图书已下架");
        }
        if (book.getAvailableCopies() <= 0) {
            throw new RuntimeException("该图书已全部借出，暂无库存");
        }

        boolean alreadyBorrowed = borrowRecordMapper.isBookBorrowedByUser(bookId, readerId);
        if (alreadyBorrowed) {
            throw new RuntimeException("您已借阅过该图书，请先归还");
        }

        BorrowRecord record = new BorrowRecord();
        record.setUserId(readerId);
        record.setBookId(bookId);
        record.setBorrowDate(LocalDateTime.now());
        record.setDueDate(LocalDateTime.now().plusDays(30));
        borrowRecordMapper.insert(record);

        bookMapper.decreaseAvailable(bookId);
    }

    @Override
    @Transactional
    public void returnBook(Integer readerId, Integer recordId) {
        var record = borrowRecordMapper.findById(recordId);
        if (record == null || !record.getUserId().equals(readerId)) {
            throw new RuntimeException("借阅记录不存在");
        }
        if (!"borrowing".equals(record.getStatus())) {
            throw new RuntimeException("该记录不是借阅中状态");
        }

        borrowRecordMapper.returnBook(recordId);
        bookMapper.increaseAvailable(record.getBookId());
    }

    @Override
    public List<ReaderBookVO> listFavorites(Integer readerId, String keyword) {
        return bookMapper.listReaderBooks(readerId, keyword);
    }

    @Override
    public void addFavorite(Integer readerId, Integer bookId) {
        // 通过bookMapper间接实现，可扩展
    }

    @Override
    public void removeFavorite(Integer readerId, Integer bookId) {
        // 通过bookMapper间接实现，可扩展
    }
}