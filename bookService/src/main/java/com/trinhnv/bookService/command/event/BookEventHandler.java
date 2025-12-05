package com.trinhnv.bookService.command.event;

import com.trinhnv.bookService.command.data.BookRepository;
import com.trinhnv.bookService.command.data.Books;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class BookEventHandler {
    private final BookRepository bookRepository;

    @EventHandler
    public void on(BookCreateEvent event)
    {
        Books book = new Books();
        BeanUtils.copyProperties(event, book);
        bookRepository.save(book);

    }

    @EventHandler
    public void on(BookUpdateEvent event)
    {
        Books book = bookRepository.findById(event.getId())
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + event.getId()));

        // Chỉ cập nhật các field cần thiết, không copy id vì đã có sẵn
        book.setName(event.getName());
        book.setAuthor(event.getAuthor());
        book.setIsReady(event.getIsReady());
        book.setPrice(event.getPrice());
        
        bookRepository.save(book);
    }

    @EventHandler
    public void on(BookDeleteEvent event)
    {
        Books book = bookRepository.findById(event.getId())
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + event.getId()));
        
        book.setIsReady(false);
        
        bookRepository.save(book);
    }
}
