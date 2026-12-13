package com.example.ArtManagementMvc.service;

import com.example.ArtManagementMvc.exception.DuplicateObjectException;
import com.example.ArtManagementMvc.model.Art;
import com.example.ArtManagementMvc.repository.ArtRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ArtService {
    private static final org.apache.log4j.Logger logger = org.apache.log4j.Logger.getLogger(ArtService.class);
    private final ArtRepository artRepo;

    public ArtService(ArtRepository artRepo) {
        this.artRepo = artRepo;
    }

    public List<Art> findAllArts() {
        return artRepo.findAll();
    }

    public Optional<Art> findArtById(int id) {
        return Optional.of(artRepo.findById(id)
                .orElseThrow(() -> {
                    IllegalArgumentException ex = new IllegalArgumentException(
                            "Invalid art ID: " + id
                    );
                    logger.error(ex.getMessage(), ex);
                    return ex;
                }));
    }

    // --- ACCOUNT CRUD ---
    @Transactional
    public Art addArt(Art art) {

        if (art.getId() != null && artRepo.existsById(art.getId())) {
            DuplicateObjectException ex = new DuplicateObjectException(
                    "Art already exists on add action with the same id: " + art.getId()
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        if (artRepo.existsByArtIdIgnoreCase(art.getArtId())) {
            DuplicateObjectException ex = new DuplicateObjectException(
                    "Art id already exists: " + art.getArtId()
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        try {
            return artRepo.save(art);
        } catch (Exception e) {
            String error = "addArt Error: " + e.getMessage();
            logger.error(error, e);
            throw e;
        }
    }

    @Transactional
    public Art updateArt(Art art) {
        if (art.getId() != null && !artRepo.existsById(art.getId())) {
            IllegalArgumentException ex = new IllegalArgumentException(
                    "Art not found for update."
            );
            logger.error(ex.getMessage(), ex);
            throw ex;
        }

        try {

            return artRepo.save(art);
        } catch (Exception e) {
            String error = "updateArt Error: " + e.getMessage();
            logger.error(error, e);
            throw e;
        }
    }

    @Transactional
    public void deleteArt(int id) {

        try {
            artRepo.deleteById(id);
        } catch (Exception e) {
            String error = "deleteArt Error: " + e.getMessage();
            logger.error(error, e);
            throw e;
        }

    }


}
