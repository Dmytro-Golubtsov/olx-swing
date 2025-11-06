package com.golubtsov.olx.repository;

import com.golubtsov.olx.model.Advertisement;
import java.util.List;

public interface AdvertisementRepository {
    void save(Advertisement ad);
    List<Advertisement> findAll();
}
