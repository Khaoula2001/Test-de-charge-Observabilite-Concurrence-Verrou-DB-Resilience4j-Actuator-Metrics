package com.example.book_service.service;

import com.example.book_service.doamin.Book;
import com.example.book_service.repo.BookRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {

    private final BookRepository repo;
    private final PricingClient pricing;

    public BookService(BookRepository repo, PricingClient pricing) {
        this.repo = repo;
        this.pricing = pricing;
    }

    public List<Book> all() {
        return repo.findAll();
    }

    public Book create(Book b) {
        Optional<Book> existing = repo.findByTitle(b.getTitle());
        existing.ifPresent(x -> {
            throw new IllegalArgumentException("Titre déjà existant");
        });
        Book saved = (Book) repo.save(b);
        return saved;
    }

    @Transactional
    public BorrowResult borrow(long id) {
        // verrou DB ici
        Optional<Book> opt = repo.findByIdForUpdate(id);
        Book book = opt.orElseThrow(() -> new IllegalArgumentException("Livre introuvable"));

        book.decrementStock(); // peut lancer IllegalStateException
        double price = pricing.getPrice(id);

        return new BorrowResult(book.getId(), book.getTitle(), book.getStock(), price);
    }

    public record BorrowResult(Long id, String title, int stockLeft, double price) {}
}
