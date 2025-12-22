package com.golubtsov.olx.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    // ---------- basic self / null / type checks ----------

    // Checks that user is equal to itself
    @Test
    void userIsEqualToItself() {
        User u = new User(1L, "Alice", "alice@example.com", "111", "hash");
        assertEquals(u, u);
    }

    // Checks that user is not equal to null
    @Test
    void userIsNotEqualToNull() {
        User u = new User(1L, "Alice", "alice@example.com", "111", "hash");
        assertNotEquals(u, null);
    }

    // Checks that user is not equal to an object of different type
    @Test
    void userIsNotEqualToDifferentType() {
        User u = new User(1L, "Alice", "alice@example.com", "111", "hash");
        assertNotEquals(u, "some string");
    }

    // ---------- equals with id ----------

    // Users with the same id should be equal even if other fields differ
    @Test
    void usersWithSameIdAreEqual_evenIfOtherFieldsDifferent() {
        User u1 = new User(1L, "Alice", "a1@example.com", "111", "hash1");
        User u2 = new User(1L, "Bob",   "a2@example.com", "222", "hash2");

        assertEquals(u1, u2);
        assertEquals(u1.hashCode(), u2.hashCode());
    }

    // Users with different ids should not be equal even if email is the same
    @Test
    void usersWithDifferentIdAreNotEqual_evenIfEmailSame() {
        User u1 = new User(1L, "Alice", "same@example.com", "111", "hash1");
        User u2 = new User(2L, "Bob",   "same@example.com", "222", "hash2");

        assertNotEquals(u1, u2);
    }

    // Parameterized check: different ids -> not equal
    @ParameterizedTest
    @CsvSource({
            "1, 2",
            "2, 3",
            "10, 20"
    })
    void usersWithDifferentIdsAreNotEqual_param(long id1, long id2) {
        User u1 = new User(id1, "A", "x@example.com", "111", "h1");
        User u2 = new User(id2, "B", "x@example.com", "222", "h2");

        assertNotEquals(u1, u2);
    }

    // Parameterized check: same id -> equal and same hashCode
    @ParameterizedTest
    @ValueSource(longs = {5L, 7L, 100L})
    void usersWithSameIdAreEqual_param(long id) {
        User u1 = new User(id, "A", "one@example.com", "111", "h1");
        User u2 = new User(id, "B", "two@example.com", "222", "h2");

        assertEquals(u1, u2);
        assertEquals(u1.hashCode(), u2.hashCode());
    }

    // ---------- equals without id (id == null) ----------

    // If id is null, users with the same email are equal
    @Test
    void usersWithNullIdAndSameEmailAreEqual() {
        User u1 = new User(null, "Alice", "same@example.com", "111", "hash1");
        User u2 = new User(null, "Bob",   "same@example.com", "222", "hash2");

        assertEquals(u1, u2);
        assertEquals(u1.hashCode(), u2.hashCode());
    }

    // If id is null and emails differ, users are not equal
    @Test
    void usersWithNullIdAndDifferentEmailAreNotEqual() {
        User u1 = new User(null, "Alice", "one@example.com", "111", "hash1");
        User u2 = new User(null, "Bob",   "two@example.com", "222", "hash2");

        assertNotEquals(u1, u2);
    }

    // If id is null and both emails are null, users are equal
    @Test
    void usersWithNullIdAndBothEmailsNullAreEqual() {
        User u1 = new User(null, "Alice", null, "111", "hash1");
        User u2 = new User(null, "Bob",   null, "222", "hash2");

        assertEquals(u1, u2);
        assertEquals(u1.hashCode(), u2.hashCode());
    }

    // Parameterized check for equals() when id is null and email is used
    @ParameterizedTest
    @CsvSource({
            // email1,              email2,               expectedEqual
            "user@example.com,     user@example.com,     true",
            "user@example.com,     other@example.com,    false",
            "USER@example.com,     user@example.com,     false",
            "a@b.c,                a@b.c,                true"
    })
    void usersWithNullIdComparedByEmail_param(String email1,
                                              String email2,
                                              boolean expectedEqual) {
        User u1 = new User(null, "A", email1, "111", "h1");
        User u2 = new User(null, "B", email2, "222", "h2");

        if (expectedEqual) {
            assertEquals(u1, u2);
        } else {
            assertNotEquals(u1, u2);
        }
    }

    // Checks that email comparison is case sensitive when id is null
    @Test
    void emailComparisonIsCaseSensitiveWhenIdNull() {
        User lower = new User(null, "A", "user@example.com", "111", "h1");
        User upper = new User(null, "A", "USER@example.com", "111", "h1");

        assertNotEquals(lower, upper);
    }

    // ---------- hashCode extra checks ----------

    // hashCode should use id when it is present
    @Test
    void hashCodeUsesIdWhenPresent() {
        User u1 = new User(10L, "A", "a@example.com", "111", "h1");
        User u2 = new User(10L, "B", "b@example.com", "222", "h2");

        assertEquals(u1.hashCode(), u2.hashCode());
    }

    // hashCode should use email when id is null
    @Test
    void hashCodeUsesEmailWhenIdNull() {
        User u1 = new User(null, "A", "mail@example.com", "111", "h1");
        User u2 = new User(null, "B", "mail@example.com", "222", "h2");
        User u3 = new User(null, "C", "other@example.com", "333", "h3");

        assertEquals(u1.hashCode(), u2.hashCode());
        assertNotEquals(u1.hashCode(), u3.hashCode());
    }

    // ---------- constructors ----------

    // Legacy constructor without passwordHash should set passwordHash to null
    @Test
    void constructorWithoutPasswordHash_setsPasswordHashNull() {
        User u = new User("Name", "x@example.com", "111");
        assertNull(u.passwordHash());
        assertNull(u.id());
        assertEquals("Name", u.name());
    }

    // Full constructor should assign all fields correctly
    @Test
    void fullConstructorAssignsAllFields() {
        User u = new User(5L, "Name", "x@example.com", "111", "hash123");

        assertEquals(5L, u.id());
        assertEquals("Name", u.name());
        assertEquals("x@example.com", u.email());
        assertEquals("111", u.phone());
        assertEquals("hash123", u.passwordHash());
    }

    // Parameterized check for simple constructor without id
    @ParameterizedTest
    @CsvSource({
            "Alice, alice@example.com, 123",
            "Bob,   bob@example.com,   555-777",
            "John,  john@doe.com,      000"
    })
    void constructorWithoutId_setsIdNullAndKeepsOtherFields(String name,
                                                            String email,
                                                            String phone) {
        User u = new User(name, email, phone);

        assertNull(u.id());
        assertEquals(name, u.name());
        assertEquals(email, u.email());
        assertEquals(phone, u.phone());
    }

    // ---------- toString ----------

    // toString should contain id, name, email and phone
    @Test
    void toStringContainsIdNameEmailPhone() {
        User u = new User(7L, "Alice", "alice@example.com", "123", "hash");
        String txt = u.toString();

        assertTrue(txt.contains("id=7"));
        assertTrue(txt.contains("Alice"));
        assertTrue(txt.contains("alice@example.com"));
        assertTrue(txt.contains("123"));
    }

    // toString must not include the password hash
    @Test
    void toStringDoesNotContainPasswordHash() {
        String hash = "SUPER_SECRET_HASH";
        User u = new User(1L, "Alice", "alice@example.com", "111", hash);
        String txt = u.toString();

        assertFalse(txt.contains(hash));
    }

    // Parameterized check: toString should contain user name
    @ParameterizedTest
    @CsvSource({
            "1, Alice",
            "2, Bob",
            "3, Charlie"
    })
    void toStringContainsName_param(long id, String name) {
        User u = new User(id, name, name.toLowerCase() + "@example.com", "111", "hash");
        String txt = u.toString();

        assertTrue(txt.contains(name));
    }

    // Parameterized check: toString should contain user email
    @ParameterizedTest
    @ValueSource(strings = {
            "alice@example.com",
            "bob@example.com",
            "test@domain.org"
    })
    void toStringContainsEmail_param(String email) {
        User u = new User(1L, "X", email, "111", "hash");
        String txt = u.toString();

        assertTrue(txt.contains(email));
    }
}
