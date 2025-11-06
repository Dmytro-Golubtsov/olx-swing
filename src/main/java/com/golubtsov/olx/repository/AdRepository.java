package com.golubtsov.olx.repository;

import com.golubtsov.olx.model.Ad;
import com.golubtsov.olx.model.AdStatus;
import com.golubtsov.olx.model.User;

import java.util.List;
import java.util.Optional;

public interface AdRepository {

    Ad save(Ad ad);

    Optional<Ad> findById(Long id);

    List<Ad> findAll();

    List<Ad> findByOwner(User owner);

    List<Ad> findByStatus(AdStatus status);

    List<Ad> searchByText(String text);

    void deleteById(Long id);
}