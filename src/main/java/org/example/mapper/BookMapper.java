package org.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.Book;
import org.example.vo.AdminBookVO;
import org.example.vo.LibrarianBookVO;
import org.example.vo.ReaderBookVO;

import java.util.List;

@Mapper
public interface BookMapper {

    List<AdminBookVO> listBooks(@Param("keyword") String keyword,
                                @Param("searchField") String searchField,
                                @Param("isActive") Integer isActive);

    List<ReaderBookVO> listReaderBooks(@Param("readerId") Integer readerId,
                                       @Param("keyword") String keyword);

    List<LibrarianBookVO> listLibrarianBooks(@Param("keyword") String keyword);

    Book findById(@Param("bookId") Integer bookId);

    int insert(Book book);

    int update(Book book);

    int enable(@Param("bookId") Integer bookId);

    int disable(@Param("bookId") Integer bookId);

    int increaseAvailable(@Param("bookId") Integer bookId);

    int decreaseAvailable(@Param("bookId") Integer bookId);

    List<String> getCategories();

    List<String> getAuthors();
}