package com.datashare.backend.Repository;

import org.springframework.stereotype.Repository;

import com.datashare.backend.entities.File;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface FileRepository extends JpaRepository<File, Long>{
    
    List<File> findByOwnerId(Long userId);    
}
