package org.example.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.apache.commons.validator.routines.InetAddressValidator;

public class Server {
    private static final InetAddressValidator validator = InetAddressValidator.getInstance();
    public enum ServerStatus {
        ONLINE, OFFLINE, UNKNOWN;
    }
    private final UUID id;
    private final Instant createdAt;
    private String ipv4Address;
    private String ipv6Address;
    private String name;
    private String description;
    private String country;
    private String provider;
    private int cpuCores;
    private int ramMb;
    private int diskGb;
    private BigDecimal monthlyCost;
    private ServerStatus status;
    private Instant updatedAt;

    public Server (UUID id, Instant createdAt, String ipv4Address, String ipv6Address, String name, String description,
                   String country, String provider, int cpuCores, int ramMb, int diskGb,
                   BigDecimal monthlyCost, ServerStatus status, Instant updatedAt) {
        //Валидация
        validateName(name);
        validateDescription(description);
        validateCpuCores(cpuCores);
        validateRamMb(ramMb);
        validateDiskGb(diskGb);
        validateMonthlyCost(monthlyCost);
        validateStatus(status);
        validateId(id);
        validateIpv4Address(ipv4Address);
        validateIpv6Address(ipv6Address);
        validateProvider(provider);
        validateCountry(country);
        validateCreatedAt(createdAt);
        validateUpdatedAt(updatedAt, createdAt);

        //Инициализация
        this.id = id;
        this.createdAt = createdAt;

        //Др.присваивания
        this.ipv4Address = ipv4Address;
        this.ipv6Address = ipv6Address;
        this.name = name;
        this.description = description;
        this.country = country;
        this.provider = provider;
        this.cpuCores = cpuCores;
        this.ramMb = ramMb;
        this.diskGb = diskGb;
        this.monthlyCost = monthlyCost;
        this.status = status;
        this.updatedAt = updatedAt;
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    public Server (String ipv4Address, String ipv6Address, String name, String description,
                   String country, String provider, int cpuCores, int ramMb, int diskGb,
                   BigDecimal monthlyCost, ServerStatus status) {
        this(ipv4Address, ipv6Address, name, description,
                country, provider, cpuCores, ramMb, diskGb,
                monthlyCost, status, Instant.now());
    }

    private Server (String ipv4Address, String ipv6Address, String name, String description,
                    String country, String provider, int cpuCores, int ramMb, int diskGb,
                    BigDecimal monthlyCost, ServerStatus status, Instant now) {
        this(UUID.randomUUID(), now, ipv4Address, ipv6Address, name, description,
                country, provider, cpuCores, ramMb, diskGb,
                monthlyCost, status, now);
    }

    /*#######################
          Блоки Валидации
      #######################*/

    private static void validateCpuCores(int cpuCores) {
        if (cpuCores <= 0) {
            throw new IllegalArgumentException("Некорректное значение ядер");
        }
    }
    private static void validateName(String name) {
        if (name == null || name.length() < 3 || name.length() > 50 || name.isBlank()) {
            throw new IllegalArgumentException("Некорректное название");
        }
    }

    private static void validateDescription(String description) {
        if (description == null || description.length() > 255 || description.isBlank()) {
            throw new IllegalArgumentException("Некорректное описание");
        }
    }

    private static void validateRamMb(int ramMb) {
        if (ramMb <= 0) {
            throw new IllegalArgumentException("Некорректный обьем озу");
        }
    }

    private static void validateDiskGb(int diskGb) {
        if (diskGb <= 0) {
            throw new IllegalArgumentException("Некорректный обьем диска");
        }
    }

    private static void validateMonthlyCost(BigDecimal monthlyCost) {
        if (monthlyCost == null || monthlyCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Некорректная стоимость");
        }
    }

    private static void validateStatus(ServerStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Некорректный статус");
        }
    }



    private static void validateIpv4Address(String ipv4Address) {
        if (!validator.isValidInet4Address(ipv4Address)) {
            throw new IllegalArgumentException("Некорректный IPv4-адрес: " + ipv4Address);
        }
    }

    private static void validateIpv6Address(String ipv6Address) {
        if (ipv6Address != null && !validator.isValidInet6Address(ipv6Address)) {
            throw new IllegalArgumentException("Некорректный IPv6-адрес: " + ipv6Address);
        }
    }


    private static void validateCountry(String country) {
        if (country == null || country.isBlank()) {
            throw new IllegalArgumentException("Некорректный ввод страны");
        }
    }

    private static void validateProvider(String provider) {
        if (provider == null || provider.isBlank()) {
            throw new IllegalArgumentException("Некорректный ввод оператора");
        }
    }

    private static void validateId(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Некорректный id");
        }
    }

    private static void validateCreatedAt(Instant createdAt) {
        if (createdAt == null) {
            throw new IllegalArgumentException("Некорректная дата создания");
        }
    }
    private static void validateUpdatedAt(Instant updatedAt, Instant createdAt) {
        if (updatedAt == null || updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Некорректная дата обновления");
        }
    }



    /*#######################
            Сеттеры
      #######################*/

    public void setCpuCores(int cpuCores) {
        validateCpuCores(cpuCores);
        this.cpuCores = cpuCores;
        touch();
    }

    public void setIpv4Address(String ipv4Address) {
        validateIpv4Address(ipv4Address);
        this.ipv4Address = ipv4Address;
        touch();
    }

    public void setIpv6Address(String ipv6Address) {
        validateIpv6Address(ipv6Address);
        this.ipv6Address = ipv6Address;
        touch();
    }

    public void setName(String name) {
        validateName(name);
        this.name = name;
        touch();
    }

    public void setDescription(String description) {
        validateDescription(description);
        this.description = description;
        touch();
    }

    public void setCountry(String country) {
        validateCountry(country);
        this.country = country;
        touch();
    }

    public void setProvider(String provider) {
        validateProvider(provider);
        this.provider = provider;
        touch();
    }

    public void setRamMb(int ramMb) {
        validateRamMb(ramMb);
        this.ramMb = ramMb;
        touch();
    }

    public void setDiskGb(int diskGb) {
        validateDiskGb(diskGb);
        this.diskGb = diskGb;
        touch();
    }

    public void setMonthlyCost(BigDecimal monthlyCost) {
        validateMonthlyCost(monthlyCost);
        this.monthlyCost = monthlyCost;
        touch();
    }

    public void setStatus(ServerStatus status) {
        validateStatus(status);
        this.status = status;
        touch();
    }


    /*#######################
            Геттеры
      #######################*/

    public UUID getId() {
        return id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getIpv4Address() {
        return ipv4Address;
    }

    public String getIpv6Address() {
        return ipv6Address;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getCountry() {
        return country;
    }

    public String getProvider() {
        return provider;
    }

    public int getCpuCores() {
        return cpuCores;
    }

    public int getRamMb() {
        return ramMb;
    }

    public int getDiskGb() {
        return diskGb;
    }

    public BigDecimal getMonthlyCost() {
        return monthlyCost;
    }

    public ServerStatus getStatus() {
        return status;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    /*#######################
            Фильтры
      #######################*/

    public boolean hasIpv6() {
        return ipv6Address != null;
    }

}

