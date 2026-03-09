package com.example.lap05_j2ee.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tiêu đề không được để trống")
    private String title;

    private String author;

    @Min(value = 1, message = "Giá phải lớn hơn hoặc bằng 1")
    @Max(value = 9999999, message = "Giá phải nhỏ hơn hoặc bằng 9,999,999")
    private long price;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
}
