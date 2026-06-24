package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.BorrowRecord;
import org.example.vo.AdminBorrowVO;
import org.example.vo.LibrarianBorrowVO;
import org.example.vo.ReaderBorrowVO;

import java.util.List;

@Mapper
public interface BorrowRecordMapper {

    List<ReaderBorrowVO> listReaderBorrows(@Param("readerId") Integer readerId,
                                           @Param("status") String status);

    List<LibrarianBorrowVO> listLibrarianBorrows(@Param("keyword") String keyword,
                                                  @Param("status") String status);

    List<AdminBorrowVO> listAllBorrows(@Param("keyword") String keyword,
                                       @Param("status") String status);

    int insert(BorrowRecord record);

    int returnBook(@Param("recordId") Integer recordId);

    int updateFine(@Param("recordId") Integer recordId,
                   @Param("fineAmount") java.math.BigDecimal fineAmount);

    int payFine(@Param("recordId") Integer recordId);

    BorrowRecord findById(@Param("recordId") Integer recordId);

    boolean isBookBorrowedByUser(@Param("bookId") Integer bookId,
                                 @Param("userId") Integer userId);

    int countActiveBorrows(@Param("userId") Integer userId);
}