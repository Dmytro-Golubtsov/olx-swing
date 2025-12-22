package com.golubtsov.olx.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AdTest {

    // Helper method for creating a sample owner
    private User owner() {
        return new User(1L, "Owner", "owner@example.com", "111", "hash");
    }

    // Helper method for creating a sample ad with given id
    private Ad createAd(Long id) {
        return new Ad(
                id,
                "Phone",
                "Nice phone",
                new BigDecimal("100.00"),
                Category.ELECTRONICS,
                AdStatus.ACTIVE,
                owner(),
                LocalDateTime.of(2024, 1, 1, 12, 0)
        );
    }

    // ---------- basic self / null / type checks ----------

    // Checks that ad is equal to itself
    @Test
    void adIsEqualToItself() {
        Ad ad = createAd(1L);
        assertEquals(ad, ad);
    }

    // Checks that ad is not equal to null
    @Test
    void adIsNotEqualToNull() {
        Ad ad = createAd(1L);
        assertNotEquals(ad, null);
    }

    // Checks that ad is not equal to object of different type
    @Test
    void adIsNotEqualToOtherType() {
        Ad ad = createAd(1L);
        assertNotEquals(ad, "string");
    }

    // ---------- equals / hashCode with id ----------

    // Ads with the same id should be equal even if other fields differ
    @Test
    void adsWithSameIdAreEqual_evenIfOtherFieldsDifferent() {
        User o = owner();

        Ad ad1 = new Ad(
                5L,
                "Title1",
                "Desc1",
                new BigDecimal("10.00"),
                Category.HOME,
                AdStatus.ACTIVE,
                o,
                LocalDateTime.now()
        );

        Ad ad2 = new Ad(
                5L,
                "Title2",
                "Desc2",
                new BigDecimal("999.99"),
                Category.SERVICES,
                AdStatus.DELETED,
                o,
                LocalDateTime.now()
        );

        assertEquals(ad1, ad2);
        assertEquals(ad1.hashCode(), ad2.hashCode());
    }

    // Ads with different ids should not be equal
    @Test
    void adsWithDifferentIdsAreNotEqual() {
        Ad ad1 = createAd(1L);
        Ad ad2 = createAd(2L);

        assertNotEquals(ad1, ad2);
    }

    // Parameterized check: different ids -> not equal
    @ParameterizedTest
    @CsvSource({
            "1, 2",
            "2, 3",
            "10, 11"
    })
    void adsWithDifferentIdsAreNotEqual_param(long id1, long id2) {
        Ad ad1 = createAd(id1);
        Ad ad2 = createAd(id2);

        assertNotEquals(ad1, ad2);
    }

    // Parameterized check: same id -> equal and same hashCode
    @ParameterizedTest
    @ValueSource(longs = {3L, 4L, 100L})
    void adsWithSameIdAreEqual_param(long id) {
        Ad ad1 = createAd(id);
        Ad ad2 = createAd(id);

        assertEquals(ad1, ad2);
        assertEquals(ad1.hashCode(), ad2.hashCode());
    }

    // ---------- equals / hashCode when id is null ----------

    // Two different ad instances with null id should not be equal
    @Test
    void adsWithNullIdAreNeverEqual() {
        Ad ad1 = createAd(null);
        Ad ad2 = createAd(null);

        assertNotEquals(ad1, ad2);
    }

    // hashCode should be zero when id is null (as implemented in model)
    @Test
    void hashCodeIsZeroWhenIdNull() {
        Ad ad = createAd(null);
        assertEquals(0, ad.hashCode());
    }

    // ---------- convenience constructor ----------

    // Convenience constructor should set defaults correctly
    @Test
    void convenienceConstructor_setsDefaults() {
        User o = owner();
        Ad ad = new Ad("Phone", "Nice", new BigDecimal("50.00"), Category.ELECTRONICS, o);

        assertNull(ad.id());
        assertEquals("Phone", ad.title());
        assertEquals("Nice", ad.description());
        assertEquals(new BigDecimal("50.00"), ad.price());
        assertEquals(Category.ELECTRONICS, ad.category());
        assertEquals(AdStatus.ACTIVE, ad.status());
        assertEquals(o, ad.owner());
        assertNull(ad.createdAt());
    }

    // Parameterized check for convenience constructor (title and price)
    @ParameterizedTest
    @CsvSource({
            "Phone,  100.00",
            "Car,    5500.99",
            "Table,  123.45"
    })
    void convenienceConstructor_setsTitleAndPrice_param(String title, String priceStr) {
        BigDecimal price = new BigDecimal(priceStr);
        User o = owner();

        Ad ad = new Ad(title, "desc", price, Category.OTHER, o);

        assertEquals(title, ad.title());
        assertEquals(price, ad.price());
        assertEquals(AdStatus.ACTIVE, ad.status());
    }

    // ---------- field access ----------

    // Checks that createdAt is stored and returned correctly
    @Test
    void createdAtIsStoredCorrectly() {
        LocalDateTime time = LocalDateTime.of(2024, 2, 3, 10, 15);
        Ad ad = new Ad(
                1L,
                "Phone",
                "Nice",
                new BigDecimal("100.00"),
                Category.ELECTRONICS,
                AdStatus.ACTIVE,
                owner(),
                time
        );

        assertEquals(time, ad.createdAt());
    }

    // Checks that owner can be null
    @Test
    void ownerCanBeNull() {
        Ad ad = new Ad(
                1L,
                "Phone",
                "Nice phone",
                new BigDecimal("100.00"),
                Category.ELECTRONICS,
                AdStatus.ACTIVE,
                null,
                LocalDateTime.of(2024, 1, 1, 12, 0)
        );

        assertNull(ad.owner());
    }

    // ---------- toString ----------

    // toString should contain id, title and price
    @Test
    void toStringContainsIdTitlePrice() {
        Ad ad = createAd(7L);
        String txt = ad.toString();

        assertTrue(txt.contains("id=7"));
        assertTrue(txt.contains("title='Phone'"));
        assertTrue(txt.contains("price=100.00"));
    }

    // toString should contain category and status
    @Test
    void toStringContainsCategoryStatus() {
        Ad ad = createAd(1L);
        String txt = ad.toString();

        assertTrue(txt.contains("category=ELECTRONICS"));
        assertTrue(txt.contains("status=ACTIVE"));
    }

    // toString should contain owner email when owner is not null
    @Test
    void toStringContainsOwnerEmailWhenOwnerNotNull() {
        Ad ad = createAd(1L);
        String txt = ad.toString();

        assertTrue(txt.contains("owner=owner@example.com"));
    }

    // toString should show "owner=null" when owner is null
    @Test
    void toStringShowsNullOwnerWhenOwnerIsNull() {
        Ad ad = new Ad(
                1L,
                "Phone",
                "Nice phone",
                new BigDecimal("100.00"),
                Category.ELECTRONICS,
                AdStatus.ACTIVE,
                null,
                LocalDateTime.of(2024, 1, 1, 12, 0)
        );
        String txt = ad.toString();

        assertTrue(txt.contains("owner=null"));
    }

    // Parameterized check: toString should contain title
    @ParameterizedTest
    @CsvSource({
            "1, Phone",
            "2, Car",
            "3, Table"
    })
    void toStringContainsTitle_param(long id, String title) {
        Ad ad = new Ad(
                id,
                title,
                "desc",
                new BigDecimal("10.00"),
                Category.OTHER,
                AdStatus.ACTIVE,
                owner(),
                LocalDateTime.now()
        );

        String txt = ad.toString();
        assertTrue(txt.contains(title));
    }

    // Parameterized check: toString should contain price value
    @ParameterizedTest
    @ValueSource(strings = {"10.00", "99.99", "1234.56"})
    void toStringContainsPrice_param(String priceStr) {
        BigDecimal price = new BigDecimal(priceStr);
        Ad ad = new Ad(
                1L,
                "Item",
                "desc",
                price,
                Category.OTHER,
                AdStatus.ACTIVE,
                owner(),
                LocalDateTime.now()
        );

        String txt = ad.toString();
        assertTrue(txt.contains("price=" + priceStr));
    }

    // ---------- more small tests ----------

    // Same id and null owner on both ads should still result in equals() == true
    @Test
    void equalsWithSameIdAndNullOwnerStillEqual() {
        Ad ad1 = new Ad(
                3L,
                "Phone",
                "D1",
                new BigDecimal("1.00"),
                Category.ELECTRONICS,
                AdStatus.ACTIVE,
                null,
                LocalDateTime.now()
        );

        Ad ad2 = new Ad(
                3L,
                "Other",
                "D2",
                new BigDecimal("2.00"),
                Category.HOME,
                AdStatus.DELETED,
                null,
                LocalDateTime.now()
        );

        assertEquals(ad1, ad2);
    }

    // Two different objects with null id should not be equal
    @Test
    void equalsWithNullIdAndDifferentObjectsIsFalse() {
        Ad ad1 = createAd(null);
        Ad ad2 = createAd(null);

        assertFalse(ad1.equals(ad2));
    }

    // Single object with null id must still be equal to itself
    @Test
    void equalsWithNullIdAndSameReferenceIsTrue() {
        Ad ad = createAd(null);
        assertTrue(ad.equals(ad));
    }
}
