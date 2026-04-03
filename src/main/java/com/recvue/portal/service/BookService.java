package com.recvue.portal.service;

import com.recvue.portal.entity.Book;
import com.recvue.portal.repository.BookRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

  private final BookRepository bookRepository;

  public BookService(BookRepository bookRepository) {
    this.bookRepository = bookRepository;
  }

  @Transactional(readOnly = true)
  public List<Book> findAll() {
    return bookRepository.findAll();
  }

  @Transactional(readOnly = true)
  public Page<Book> findAll(Pageable pageable) {
    return bookRepository.findAll(pageable);
  }

  @Transactional(readOnly = true)
  public Optional<Book> findById(UUID id) {
    return bookRepository.findById(id);
  }

  @Transactional
  public Book create(Book book) {
    return bookRepository.save(book);
  }

  @Transactional
  public Optional<Book> update(UUID id, Book book) {
    return bookRepository
        .findById(id)
        .map(
            existing -> {
              existing.setTitle(book.getTitle());
              existing.setAuthor(book.getAuthor());
              existing.setIsbn(book.getIsbn());
              return bookRepository.save(existing);
            });
  }

  @Transactional
  public boolean deleteById(UUID id) {
    if (!bookRepository.existsById(id)) {
      return false;
    }
    bookRepository.deleteById(id);
    return true;
  }
}
