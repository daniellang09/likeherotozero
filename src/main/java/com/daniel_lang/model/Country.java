package com.daniel_lang.model;

import jakarta.persistence.*;

@Entity
@Table(name = "countries")
@NamedQueries({
        @NamedQuery(name = "Country.findAll", query = "SELECT c FROM Country c ORDER BY c.name ASC")
})
public class Country {
    @Id
    @Column(length = 20)
    @jakarta.validation.constraints.NotNull(message = "Country code is required")
    private String code;

    @Column(nullable = false)
    @jakarta.validation.constraints.NotNull(message = "Country name is required")
    private String name;

    public Country() {
    }

    public Country(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
