package com.golubtsov.olx.controller;

import com.golubtsov.olx.model.Advertisement;
import com.golubtsov.olx.repository.AdvertisementRepository;
import com.golubtsov.olx.view.AdvertisementConsoleView;

import java.util.Map;

public class AdvertisementController {
    private final AdvertisementRepository repo;
    private final AdvertisementConsoleView view;

    public AdvertisementController(AdvertisementRepository repo, AdvertisementConsoleView view) {
        this.repo = repo;
        this.view = view;
    }

    public void createAdvertisement() {
        Advertisement ad = view.readAdvertisement();
        Map<String, String> errors = ad.validate();
        if (!errors.isEmpty()) {
            view.showValidationErrors(errors);
            return;
        }
        repo.save(ad);
        view.showCreated();
    }

    public void listAll() {
        view.listAll(repo.findAll());
    }
}
