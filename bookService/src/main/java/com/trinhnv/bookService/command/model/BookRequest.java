package com.trinhnv.bookService.command.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data

public class BookRequest {

    private String id;

    @NotBlank(message = "Name is mandatory")
    @Size(min = 2, max = 30, message = "Name must be between 2 and 30 characters")
    private String name;
    @NotBlank(message = "Author is mandatory")
    private String author;
    private Boolean isReady;
    private Double price;
}
