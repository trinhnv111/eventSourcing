package com.trinhnv.bookService.command.event;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class BookUpdateEvent {
    @XStreamAlias("bookId")
    private String id;
    private String name;
    private String author;
    private Boolean isReady;
    private Double price;
}
