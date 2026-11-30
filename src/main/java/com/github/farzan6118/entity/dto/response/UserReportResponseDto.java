package com.github.farzan6118.entity.dto.response;

import java.time.LocalDate;
import java.util.UUID;

public class UserReportResponseDto {
    private String firstName;
    private String lastName;
    private String gender;
    private String country;
    private Integer age;
    private LocalDate date;
    private String id;
    private UUID uuid;
    private LocalDate checkOne;
    private LocalDate checkTwo;

    public UserReportResponseDto(String firstName, String lastName, String gender, String country,
                                 Integer age, LocalDate date, String id, UUID uuid,
                                 LocalDate checkOne, LocalDate checkTwo) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.gender = gender;
        this.country = country;
        this.age = age;
        this.date = date;
        this.id = id;
        this.uuid = uuid;
        this.checkOne = checkOne;
        this.checkTwo = checkTwo;
    }

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getGender() { return gender; }
    public String getCountry() { return country; }
    public Integer getAge() { return age; }
    public LocalDate getDate() { return date; }
    public String getId() { return id; }
    public UUID getUuid() { return uuid; }
    public LocalDate getCheckOne() { return checkOne; }
    public LocalDate getCheckTwo() { return checkTwo; }
}
