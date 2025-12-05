package com.trinhnv.bookService.command.aggregate;

import com.trinhnv.bookService.command.command.CreateBookCommand;
import com.trinhnv.bookService.command.command.DeleteBookCommand;
import com.trinhnv.bookService.command.command.UpdateBookCommand;
import com.trinhnv.bookService.command.event.BookCreateEvent;
import com.trinhnv.bookService.command.event.BookDeleteEvent;
import com.trinhnv.bookService.command.event.BookUpdateEvent;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.springframework.beans.BeanUtils;

@Aggregate
@NoArgsConstructor
@Data

public class BookAgregate {
    @AggregateIdentifier //Đánh dấu ID của Aggregate
    private String id;
    private String name;
    private String author;
    private Boolean isReady;
    private Double price;

    // xác nhận thay đổi và ghi vào trong eventStore(xử lý yêu cầu)
    @CommandHandler
    public BookAgregate(CreateBookCommand command){
        BookCreateEvent bookCreatedEvent = new BookCreateEvent();
        BeanUtils.copyProperties(command,bookCreatedEvent);

        AggregateLifecycle.apply(bookCreatedEvent);
    }

    @EventSourcingHandler //ghi dữ liệu vào Aggregate
    public void on(BookCreateEvent event){
        this.id = event.getId();
        this.name = event.getName();
        this.author = event.getAuthor();
        this.isReady = event.getIsReady();
        this.price = event.getPrice();
    }

    // xác nhận thay đổi và ghi vào trong evenstore ( xử lý yêu cầu)
    @CommandHandler
    public void handle(UpdateBookCommand command){
        BookUpdateEvent bookUpdatedEvent = new BookUpdateEvent();
        BeanUtils.copyProperties(command,bookUpdatedEvent);

        AggregateLifecycle.apply(bookUpdatedEvent);

    }

    @EventSourcingHandler
    public void on(BookUpdateEvent event){
        this.id = event.getId();
        this.author= event.getAuthor();
        this.name = event.getName();
        this.isReady = event.getIsReady();
        this.price = event.getPrice();

    }

    @CommandHandler
    public void handle(DeleteBookCommand command){
        BookDeleteEvent bookDeletedEvent = new BookDeleteEvent();
        BeanUtils.copyProperties(command,bookDeletedEvent);
        AggregateLifecycle.apply(bookDeletedEvent);
    }

    @EventSourcingHandler
    public void on(BookDeleteEvent event){
        this.isReady = false;
    }
}
