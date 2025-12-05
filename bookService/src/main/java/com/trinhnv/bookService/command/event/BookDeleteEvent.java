package com.trinhnv.bookService.command.event;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor

public class BookDeleteEvent {
    @XStreamAlias("bookId") // map tên cũ vào field mới
    private String id;

}
