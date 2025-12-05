package com.trinhnv.bookService.command.event;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookCreateEvent {
    @XStreamAlias("bookId") // map tên cũ vào field mới
    private String id;
    private String name;
    private String author;
    private Boolean isReady;
    private Double price;
}
