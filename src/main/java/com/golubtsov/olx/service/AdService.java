package com.golubtsov.olx.service;

import com.golubtsov.olx.model.Ad;
import com.golubtsov.olx.model.AdStatus;
import com.golubtsov.olx.model.Category;
import com.golubtsov.olx.model.User;
import com.golubtsov.olx.repository.AdRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AdService {

    private final AdRepository adRepository;

    public AdService(AdRepository adRepository) {
        this.adRepository = adRepository;
    }

    public Ad createAd(User owner,
                       String title,
                       String description,
                       BigDecimal price,
                       Category category) {

        if (owner == null) {
            throw new IllegalArgumentException("Владелец объявления не может быть null");
        }

        Ad ad = new Ad(title, description, price, category, owner);
        ad.setStatus(AdStatus.ACTIVE);
        ad.setCreatedAt(LocalDateTime.now());

        return adRepository.save(ad);
    }

    public List<Ad> listAllAds() {
        return adRepository.findAll();
    }

    public List<Ad> listActiveAds() {
        return adRepository.findByStatus(AdStatus.ACTIVE);
    }

    public List<Ad> listAdsByOwner(User owner) {
        return adRepository.findByOwner(owner);
    }

    public Optional<Ad> findById(Long id) {
        return adRepository.findById(id);
    }

    public void archiveAd(Long id) {
        changeStatus(id, AdStatus.ARCHIVED);
    }

    public void deleteAd(Long id) {
        changeStatus(id, AdStatus.DELETED);
    }

    private void changeStatus(Long id, AdStatus newStatus) {
        Ad ad = adRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Объявление не найдено: id=" + id));
        ad.setStatus(newStatus);
        adRepository.save(ad);
    }

    public List<Ad> searchActiveAds(String text) {
        return adRepository.searchByText(text).stream()
                .filter(ad -> ad.getStatus() == AdStatus.ACTIVE)
                .collect(Collectors.toList());
    }
}
