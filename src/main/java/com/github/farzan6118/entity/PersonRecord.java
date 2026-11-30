package com.github.farzan6118.entity;

import com.github.farzan6118.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Entity
@Table(name = "person_record")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class PersonRecord extends BaseEntity<Long> {

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String gender;

    @Column(nullable = false)
    private String country;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, unique = true)
    private String sourceId;

    @Column(nullable = false)
    private LocalDate checkOne;

    @Column(nullable = false)
    private LocalDate checkTwo;
}
