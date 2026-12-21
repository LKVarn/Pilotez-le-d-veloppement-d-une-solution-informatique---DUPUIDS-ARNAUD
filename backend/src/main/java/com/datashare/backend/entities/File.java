package com.datashare.backend.entities;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "file")
public class File  {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")    
    private Long id;
    
    @Column(name = "name", length = 100,nullable = false)
    private String name;
    @ManyToOne
    @JoinColumn(name = "owner", nullable = false)
    private User owner;
    @Column(name = "file_token", nullable = false, unique = true)
    private String fileToken;
    @Column (name= "password", nullable = true)
    private String password;
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
        name = "file_tags",
        joinColumns = @JoinColumn(name = "file_id")
    )
    @Column(name = "tag", length = 50, nullable = false)
    private Set<String> tags = new HashSet<>();
    @Column(name = "expiration_delay", nullable = false)
    private Integer expirationDelay = 7;
    
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime created_at;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updated_at;
}
