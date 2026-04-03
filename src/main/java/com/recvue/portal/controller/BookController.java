package com.recvue.portal.controller;

import com.recvue.portal.entity.Book;
import com.recvue.portal.service.BookService;
import com.recvue.portal.web.ListResponse;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/books")
public class BookController {

  private final BookService bookService;

  public BookController(BookService bookService) {
    this.bookService = bookService;
  }

  @GetMapping
  public ResponseEntity<ListResponse<Book>> findAll(Pageable pageable) {
    var page = bookService.findAll(pageable);
    return ResponseEntity.ok(
        ListResponse.of(page.getContent(), page.getNumber(), page.getNumberOfElements()));
  }

  @GetMapping("/{id}")
  public ResponseEntity<Book> findById(@PathVariable UUID id) {
    return bookService
        .findById(id)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<Book> create(@RequestBody Book book) {
    Book created = bookService.create(book);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Book> update(@PathVariable UUID id, @RequestBody Book book) {
    return bookService
        .update(id, book)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteById(@PathVariable UUID id) {
    return bookService.deleteById(id)
        ? ResponseEntity.noContent().build()
        : ResponseEntity.notFound().build();
  }
}
