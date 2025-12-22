package com.golubtsov.olx.repository;

import com.golubtsov.olx.model.Ad;
import com.golubtsov.olx.model.AdStatus;
import com.golubtsov.olx.model.Category;
import com.golubtsov.olx.model.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Simple text-file based repository for Ad entities.
 * <p>
 * File format: one ad per line:
 * id|title|description|price|category|status|ownerId|createdAt
 * <p>
 * createdAt is stored in ISO-8601 format (LocalDateTime.toString()).
 * ownerId refers to User.id stored in TxtUserRepository.
 * <p>
 * There is no escaping: do not use '|' character inside text fields.
 */
public class TxtAdRepository implements AdRepository {

    private final Path filePath;
    private final UserRepository userRepository;

    public TxtAdRepository(Path filePath, UserRepository userRepository) {
        this.filePath = filePath;
        this.userRepository = Objects.requireNonNull(userRepository);
        ensureFileExists();
    }

    private void ensureFileExists() {
        try {
            if (Files.notExists(filePath)) {
                Files.createDirectories(filePath.getParent());
                Files.createFile(filePath);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create ad storage file: " + filePath, e);
        }
    }

    @Override
    public synchronized Ad save(Ad ad) {
        List<Ad> all = loadAll();

        Ad toSave = ad;
        if (ad.id() == null) {
            long newId = getNextId(all);
            LocalDateTime createdAt = ad.createdAt() != null ? ad.createdAt() : LocalDateTime.now();
            toSave = new Ad(
                    newId,
                    ad.title(),
                    ad.description(),
                    ad.price(),
                    ad.category(),
                    ad.status(),
                    ad.owner(),
                    createdAt
            );
        } else {
            // remove old version with same id, if exists
            all.removeIf(a -> ad.id().equals(a.id()));
        }

        all.add(toSave);
        writeAll(all);

        return toSave;
    }

    @Override
    public synchronized Optional<Ad> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return loadAll().stream()
                .filter(a -> id.equals(a.id()))
                .findFirst();
    }

    @Override
    public synchronized List<Ad> findAll() {
        return loadAll();
    }

    @Override
    public synchronized void deleteById(Long id) {
        if (id == null) {
            return;
        }
        List<Ad> all = loadAll();
        boolean changed = all.removeIf(a -> id.equals(a.id()));
        if (changed) {
            writeAll(all);
        }
    }

    @Override
    public synchronized List<Ad> findByOwner(User owner) {
        if (owner == null || owner.id() == null) {
            return List.of();
        }
        Long ownerId = owner.id();
        List<Ad> result = new ArrayList<>();
        for (Ad ad : loadAll()) {
            if (ad.owner() != null && ownerId.equals(ad.owner().id())) {
                result.add(ad);
            }
        }
        return result;
    }

    @Override
    public synchronized List<Ad> findActive() {
        List<Ad> result = new ArrayList<>();
        for (Ad ad : loadAll()) {
            if (ad.status() == AdStatus.ACTIVE) {
                result.add(ad);
            }
        }
        return result;
    }

    @Override
    public synchronized List<Ad> searchActiveByText(String text) {
        if (text == null || text.isBlank()) {
            return findActive();
        }
        String lower = text.toLowerCase();
        List<Ad> result = new ArrayList<>();
        for (Ad ad : loadAll()) {
            if (ad.status() != AdStatus.ACTIVE) {
                continue;
            }
            String title = ad.title() != null ? ad.title().toLowerCase() : "";
            String desc = ad.description() != null ? ad.description().toLowerCase() : "";
            if (title.contains(lower) || desc.contains(lower)) {
                result.add(ad);
            }
        }
        return result;
    }

    // ==================== internal helpers ====================

    private List<Ad> loadAll() {
        List<Ad> result = new ArrayList<>();

        if (Files.notExists(filePath)) {
            return result;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                Ad ad = parseLine(line);
                if (ad != null) {
                    result.add(ad);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error reading ad storage file: " + filePath, e);
        }

        return result;
    }

    private void writeAll(List<Ad> ads) {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            for (Ad ad : ads) {
                writer.write(formatLine(ad));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error writing ad storage file: " + filePath, e);
        }
    }

    private Ad parseLine(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 8) {
            // ignore malformed line
            return null;
        }

        Long id = parseLong(parts[0]);
        String title = parts[1];
        String description = parts[2];
        BigDecimal price = parseBigDecimal(parts[3]);
        Category category = parseEnum(Category.class, parts[4]);
        AdStatus status = parseEnum(AdStatus.class, parts[5]);
        Long ownerId = parseLong(parts[6]);
        LocalDateTime createdAt = parseDateTime(parts[7]);

        User owner = null;
        if (ownerId != null) {
            owner = userRepository.findById(ownerId).orElse(null);
        }

        return new Ad(id, title, description, price, category, status, owner, createdAt);
    }

    private String formatLine(Ad ad) {
        StringBuilder sb = new StringBuilder();
        sb.append(ad.id() == null ? "" : ad.id()).append("|")
                .append(safe(ad.title())).append("|")
                .append(safe(ad.description())).append("|")
                .append(ad.price() != null ? ad.price().toString() : "").append("|")
                .append(ad.category() != null ? ad.category().name() : "").append("|")
                .append(ad.status() != null ? ad.status().name() : "").append("|")
                .append(ad.owner() != null && ad.owner().id() != null ? ad.owner().id() : "").append("|")
                .append(ad.createdAt() != null ? ad.createdAt().toString() : "");
        return sb.toString();
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private Long parseLong(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal parseBigDecimal(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDateTime parseDateTime(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(s);
        } catch (Exception e) {
            return null;
        }
    }

    private <E extends Enum<E>> E parseEnum(Class<E> type, String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(type, s);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private long getNextId(List<Ad> ads) {
        long max = 0L;
        for (Ad ad : ads) {
            if (ad.id() != null && ad.id() > max) {
                max = ad.id();
            }
        }
        return max + 1;
    }
}
