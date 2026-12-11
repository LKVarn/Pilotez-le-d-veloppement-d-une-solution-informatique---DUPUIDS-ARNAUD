package com.datashare.backend.service;

import com.datashare.backend.entities.File;
import com.datashare.backend.entities.Share;
import com.datashare.backend.Repository.ShareRepository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ShareService {

    private final ShareRepository shareRepository;

    //#region CRUD
    // Créer un nouveau Share
    public Share createShare(Share share) {
        return shareRepository.save(share);
    }

    // Supprimer un share à partir de son identifiant
    public void deleteShare(Long id) {
        Share share = shareRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Share not found with id: " + id));

        shareRepository.delete(share);
    }

        // Modifier les informations d'un fichier
    public void updateShare(Long id, File file_id, String share_link, String password, LocalDateTime expiration) {
        Share share = shareRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Share not found with id: " + id));

        share.setFile_id(file_id);
        share.setShare_link(share_link);
        share.setFile_password(password);
        share.setExpiration_date(expiration);

        shareRepository.save(share);
    }

    // Récupérer un fichier à partir de son identifiant
    public Share getShareById(Long id) {
        return shareRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Share not found with id: " + id));
    }
    //#endregion


    // Récupérer la liste de tous les shares
    public List<Share> getAllShare() {
        log.info("Find All Files");
        return shareRepository.findAll();
    }


    // Récupérer tous les Shares  appartenant à un utilisateur
    public List<Share> getShareByUserId(Long userId) {
        return shareRepository.findByOwnerId(userId);
    }

}