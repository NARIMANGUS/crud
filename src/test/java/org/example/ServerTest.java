package org.example;

import org.example.model.Server;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ServerTest {

    private Server server;

    @BeforeEach
    void setUp() {
        server = new Server(
                "127.0.0.1",
                "2001:db8::1",
                "Local",
                "-",
                "LV",
                "Anton Levin",
                4,
                2048,
                15,
                new BigDecimal("4.99"),
                Server.ServerStatus.ONLINE
        );
    }

    // ==================== CPU ====================

    @Test
    void shouldCreateServerWithCorrectCpuCores() {
        assertEquals(4, server.getCpuCores());
    }

    @Test
    void shouldUpdateCpuCores() {
        server.setCpuCores(8);
        assertEquals(8, server.getCpuCores());
    }

    @ParameterizedTest
    @ValueSource(ints = {-100, -8, -1, 0})
    void shouldRejectInvalidCpuCores(int cpuCores) {
        assertThrows(IllegalArgumentException.class,
                () -> server.setCpuCores(cpuCores));

        assertEquals(4, server.getCpuCores());
    }

    @Test
    void shouldRejectServerWithNegativeCpuCores() {
        assertThrows(IllegalArgumentException.class,
                () -> new Server(
                        "127.0.0.1", null,
                        "Local", "-", "LV", "Anton Levin",
                        -8, 2048, 15,
                        new BigDecimal("4.99"),
                        Server.ServerStatus.ONLINE
                ));
    }

    // ==================== RAM ====================

    @Test
    void shouldCreateServerWithCorrectRamMb() {
        assertEquals(2048, server.getRamMb());
    }

    @Test
    void shouldUpdateRamMb() {
        server.setRamMb(4096);
        assertEquals(4096, server.getRamMb());
    }

    @ParameterizedTest
    @ValueSource(ints = {-4096, -1, 0})
    void shouldRejectInvalidRamMb(int ramMb) {
        assertThrows(IllegalArgumentException.class,
                () -> server.setRamMb(ramMb));

        assertEquals(2048, server.getRamMb());
    }

    // ==================== DISK ====================

    @Test
    void shouldCreateServerWithCorrectDiskGb() {
        assertEquals(15, server.getDiskGb());
    }

    @Test
    void shouldUpdateDiskGb() {
        server.setDiskGb(30);
        assertEquals(30, server.getDiskGb());
    }

    @ParameterizedTest
    @ValueSource(ints = {-100, -1, 0})
    void shouldRejectInvalidDiskGb(int diskGb) {
        assertThrows(IllegalArgumentException.class,
                () -> server.setDiskGb(diskGb));

        assertEquals(15, server.getDiskGb());
    }

    // ==================== NAME ====================

    @ParameterizedTest
    @ValueSource(ints = {3, 50})
    void shouldAcceptValidNameLength(int length) {
        String name = "A".repeat(length);

        server.setName(name);

        assertEquals(name, server.getName());
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 51})
    void shouldRejectInvalidNameLength(int length) {
        String name = "A".repeat(length);

        assertThrows(IllegalArgumentException.class,
                () -> server.setName(name));

        assertEquals("Local", server.getName());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void shouldRejectBlankName(String name) {
        assertThrows(IllegalArgumentException.class,
                () -> server.setName(name));

        assertEquals("Local", server.getName());
    }

    // ==================== DESCRIPTION ====================

    @ParameterizedTest
    @ValueSource(ints = {1, 255})
    void shouldAcceptValidDescription(int length) {
        String description = "A".repeat(length);

        server.setDescription(description);

        assertEquals(description, server.getDescription());
    }

    @Test
    void shouldRejectLongDescription() {
        String description = "A".repeat(256);

        assertThrows(IllegalArgumentException.class,
                () -> server.setDescription(description));

        assertEquals("-", server.getDescription());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void shouldRejectBlankDescription(String description) {
        assertThrows(IllegalArgumentException.class,
                () -> server.setDescription(description));

        assertEquals("-", server.getDescription());
    }

    // ==================== MONTHLY COST ====================

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.01", "10.99", "1000"})
    void shouldAcceptValidMonthlyCost(String value) {
        BigDecimal cost = new BigDecimal(value);

        server.setMonthlyCost(cost);

        assertEquals(cost, server.getMonthlyCost());
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "-10", "-100"})
    void shouldRejectNegativeMonthlyCost(String value) {
        BigDecimal cost = new BigDecimal(value);

        assertThrows(IllegalArgumentException.class,
                () -> server.setMonthlyCost(cost));

        assertEquals(new BigDecimal("4.99"),
                server.getMonthlyCost());
    }

    @Test
    void shouldRejectNullMonthlyCost() {
        assertThrows(IllegalArgumentException.class,
                () -> server.setMonthlyCost(null));

        assertEquals(new BigDecimal("4.99"),
                server.getMonthlyCost());
    }

    // ==================== IPv4 ====================

    @ParameterizedTest
    @ValueSource(strings = {
            "192.168.1.1",
            "10.0.0.1",
            "8.8.8.8"
    })
    void shouldAcceptValidIpv4(String address) {
        server.setIpv4Address(address);

        assertEquals(address, server.getIpv4Address());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "256.0.0.1",
            "192.168.1",
            "invalid",
            "2001:db8::1"
    })
    void shouldRejectInvalidIpv4(String address) {
        assertThrows(IllegalArgumentException.class,
                () -> server.setIpv4Address(address));

        assertEquals("127.0.0.1", server.getIpv4Address());
    }

    // ==================== IPv6 ====================

    @ParameterizedTest
    @ValueSource(strings = {
            "::1",
            "2001:db8::2",
            "2001:db8:0:0:0:0:0:1"
    })
    void shouldAcceptValidIpv6(String address) {
        server.setIpv6Address(address);

        assertEquals(address, server.getIpv6Address());
        assertTrue(server.hasIpv6());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "invalid",
            "192.168.1.1",
            "2001:::1"
    })
    void shouldRejectInvalidIpv6(String address) {
        assertThrows(IllegalArgumentException.class,
                () -> server.setIpv6Address(address));

        assertEquals("2001:db8::1",
                server.getIpv6Address());
    }

    @Test
    void shouldAllowMissingIpv6() {
        server.setIpv6Address(null);

        assertNull(server.getIpv6Address());
        assertFalse(server.hasIpv6());
    }

    // ==================== COUNTRY ====================

    @Test
    void shouldUpdateCountry() {
        server.setCountry("FI");

        assertEquals("FI", server.getCountry());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void shouldRejectInvalidCountry(String country) {
        assertThrows(IllegalArgumentException.class,
                () -> server.setCountry(country));

        assertEquals("LV", server.getCountry());
    }

    // ==================== PROVIDER ====================

    @Test
    void shouldUpdateProvider() {
        server.setProvider("Hetzner");

        assertEquals("Hetzner", server.getProvider());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void shouldRejectInvalidProvider(String provider) {
        assertThrows(IllegalArgumentException.class,
                () -> server.setProvider(provider));

        assertEquals("Anton Levin", server.getProvider());
    }

    // ==================== STATUS ====================

    @ParameterizedTest
    @EnumSource(Server.ServerStatus.class)
    void shouldAcceptValidStatus(Server.ServerStatus status) {
        server.setStatus(status);

        assertEquals(status, server.getStatus());
    }

    @Test
    void shouldRejectNullStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> server.setStatus(null));

        assertEquals(Server.ServerStatus.ONLINE,
                server.getStatus());
    }

    // ==================== UUID ====================

    @Test
    void shouldGenerateId() {
        assertNotNull(server.getId());
    }

    @Test
    void shouldRejectNullId() {
        Instant now = Instant.now();

        assertThrows(IllegalArgumentException.class,
                () -> restoreServer(null, now, now));
    }

    // ==================== TIMESTAMPS ====================

    @Test
    void shouldHaveEqualTimestampsOnCreation() {
        assertNotNull(server.getCreatedAt());

        assertEquals(server.getCreatedAt(),
                server.getUpdatedAt());
    }

    @Test
    void shouldUpdateTimestampAfterModification() {
        Instant oldTime = Instant.parse(
                "2025-01-01T00:00:00Z");

        Server restored = restoreServer(
                UUID.randomUUID(), oldTime, oldTime);

        restored.setCpuCores(8);

        assertTrue(restored.getUpdatedAt().isAfter(oldTime));
        assertEquals(oldTime, restored.getCreatedAt());
    }

    @Test
    void shouldNotUpdateTimestampAfterFailedValidation() {
        Instant before = server.getUpdatedAt();

        assertThrows(IllegalArgumentException.class,
                () -> server.setCpuCores(-1));

        assertEquals(before, server.getUpdatedAt());
    }

    @Test
    void shouldRejectNullCreatedAt() {
        assertThrows(IllegalArgumentException.class,
                () -> restoreServer(
                        UUID.randomUUID(), null, Instant.now()));
    }

    @Test
    void shouldRejectNullUpdatedAt() {
        assertThrows(IllegalArgumentException.class,
                () -> restoreServer(
                        UUID.randomUUID(), Instant.now(), null));
    }

    @Test
    void shouldRejectUpdatedAtBeforeCreatedAt() {
        Instant createdAt = Instant.now();
        Instant updatedAt = createdAt.minusSeconds(60);

        assertThrows(IllegalArgumentException.class,
                () -> restoreServer(
                        UUID.randomUUID(), createdAt, updatedAt));
    }

    // ==================== RESTORATION ====================

    @Test
    void shouldRestoreExistingServer() {
        UUID id = UUID.randomUUID();

        Instant createdAt = Instant.parse(
                "2025-01-01T00:00:00Z");

        Instant updatedAt = createdAt.plusSeconds(3600);

        Server restored = restoreServer(
                id, createdAt, updatedAt);

        assertEquals(id, restored.getId());
        assertEquals(createdAt, restored.getCreatedAt());
        assertEquals(updatedAt, restored.getUpdatedAt());
    }

    // Вспомогательный метод для тестирования конструктора

    private Server restoreServer(
            UUID id, Instant createdAt, Instant updatedAt) {

        return new Server(
                id,
                createdAt,
                "127.0.0.1",
                null,
                "Local",
                "-",
                "LV",
                "Anton Levin",
                4,
                2048,
                15,
                new BigDecimal("4.99"),
                Server.ServerStatus.ONLINE,
                updatedAt
        );
    }
}