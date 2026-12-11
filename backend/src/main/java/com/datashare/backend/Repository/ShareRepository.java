package com.datashare.backend.Repository;

import org.springframework.stereotype.Repository;

import com.datashare.backend.entities.Share;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface ShareRepository extends JpaRepository<Share, Long>{
        List<Share> findByOwnerId(Long userId);
}
