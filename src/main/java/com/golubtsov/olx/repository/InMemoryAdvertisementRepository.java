package com.golubtsov.olx.repository;

import com.golubtsov.olx.model.Advertisement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InMemoryAdvertisementRepository implements AdvertisementRepository {
    private final List<Advertisement> data = new ArrayList<>();

    @Override
    public void save(Advertisement ad) {
        data.add(ad);
    }

    @Override
    public List<Advertisement> findAll() {
        return Collections.unmodifiableList(data);
    }
}
