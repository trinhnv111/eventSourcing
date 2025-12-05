package com.trinhnv.bookService.command.controller;

import com.trinhnv.bookService.command.command.CreateBookCommand;
import com.trinhnv.bookService.command.command.DeleteBookCommand;
import com.trinhnv.bookService.command.command.UpdateBookCommand;
import com.trinhnv.bookService.command.model.BookRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.axonframework.commandhandling.gateway.CommandGateway;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/book")
public class BookCommandController {
    private  final CommandGateway commandGateway;

    @PostMapping
    public String addBook(@Valid @RequestBody BookRequest model){
        CreateBookCommand command = new CreateBookCommand(
                UUID.randomUUID().toString(),
                model.getName(),
                model.getAuthor(),
                model.getIsReady() != null ? model.getIsReady() : true,
                model.getPrice()
        );
        return commandGateway.sendAndWait(command);
    }

    @PutMapping("/{bookId}")
    public String updateBook(@PathVariable String bookId, @Valid @RequestBody BookRequest model){
        UpdateBookCommand command = new UpdateBookCommand(
                bookId,
                model.getName(),
                model.getAuthor(),
                model.getIsReady(),
                model.getPrice()
        );
        return commandGateway.sendAndWait(command);
    }

    @DeleteMapping("/{bookId}")
    public String deleteBook(@PathVariable String bookId){
        DeleteBookCommand command = new DeleteBookCommand(bookId);

        return commandGateway.sendAndWait(command);
    }
}
