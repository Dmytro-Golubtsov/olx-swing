package com.golubtsov.olx.repository;

import com.golubtsov.olx.model.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Simple text-file based repository for User entities.
 * <p>
 * File format: one user per line:
 * id|name|email|phone|passwordHash
 * <p>
 * There is no escaping: do not use '|' character inside fields.
 */
public class TxtUserRepository implements UserRepository {

    private final Path filePath;

    public TxtUserRepository(Path filePath) {
        this.filePath = filePath;
        ensureFileExists();
    }

    private void ensureFileExists() {
        try {
            if (Files.notExists(filePath)) {
                Files.createDirectories(filePath.getParent());
                Files.createFile(filePath);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create user storage file: " + filePath, e);
        }
    }

    @Override
    public synchronized User save(User user) {
        List<User> all = loadAll();

        User toSave = user;
        if (user.id() == null) {
            long newId = getNextId(all);
            toSave = new User(newId, user.name(), user.email(), user.phone(), user.passwordHash());
        } else {
            // remove old version with same id, if exists
            all.removeIf(u -> user.id().equals(u.id()));
        }

        all.add(toSave);
        writeAll(all);

        return toSave;
    }

    @Override
    public synchronized Optional<User> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return loadAll().stream()
                .filter(u -> id.equals(u.id()))
                .findFirst();
    }

    @Override
    public synchronized Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return loadAll().stream()
                .filter(u -> email.equals(u.email()))
                .findFirst();
    }

    @Override
    public synchronized List<User> findAll() {
        return loadAll();
    }

    @Override
    public synchronized void deleteById(Long id) {
        if (id == null) {
            return;
        }
        List<User> all = loadAll();
        boolean changed = all.removeIf(u -> id.equals(u.id()));
        if (changed) {
            writeAll(all);
        }
    }

    // ==================== internal helpers ====================

    private List<User> loadAll() {
        List<User> result = new ArrayList<>();

        if (Files.notExists(filePath)) {
            return result;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                User user = parseLine(line);
                if (user != null) {
                    result.add(user);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error reading user storage file: " + filePath, e);
        }

        return result;
    }

    private void writeAll(List<User> users) {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            for (User u : users) {
                writer.write(formatLine(u));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new IllegalStateException("Error writing user storage file: " + filePath, e);
        }
    }

    private User parseLine(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 5) {
            // ignore malformed line
            return null;
        }

        Long id = parseLong(parts[0]);
        String name = parts[1];
        String email = parts[2];
        String phone = parts[3];
        String passwordHash = parts[4];

        return new User(id, name, email, phone, passwordHash);
    }

    private String formatLine(User user) {
        return (user.id() == null ? "" : user.id().toString()) + "|" +
                safe(user.name()) + "|" +
                safe(user.email()) + "|" +
                safe(user.phone()) + "|" +
                safe(user.passwordHash());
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

    private long getNextId(List<User> users) {
        long max = 0L;
        for (User u : users) {
            if (u.id() != null && u.id() > max) {
                max = u.id();
            }
        }
        return max + 1;
    }
}
