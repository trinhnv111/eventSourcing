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
}
