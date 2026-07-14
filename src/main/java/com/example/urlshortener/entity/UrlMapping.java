package com.example.urlshortener.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "url_mapping")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UrlMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2048)
    private String longUrl;

    @Column(length = 16)
    private String shortCode;

}
