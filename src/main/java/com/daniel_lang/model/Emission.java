package com.daniel_lang.model;

import jakarta.persistence.*;

@Entity
@Table(name = "emissions")
@NamedQueries({
        @NamedQuery(name = "Emission.findLatestApprovedPerCountry", query = "SELECT e FROM Emission e JOIN FETCH e.country WHERE e.year = (SELECT MAX(e2.year) FROM Emission e2 WHERE e2.country = e.country) ORDER BY e.country.name ASC"),
        @NamedQuery(name = "Emission.findLatestApprovedByCountryCode", query = "SELECT e FROM Emission e JOIN FETCH e.country WHERE e.country.code = :code ORDER BY e.year DESC"),
        @NamedQuery(name = "Emission.findAllApprovedByCountryCode", query = "SELECT e FROM Emission e JOIN FETCH e.country WHERE e.country.code = :code ORDER BY e.year ASC"),
        @NamedQuery(name = "Emission.findAll", query = "SELECT e FROM Emission e JOIN FETCH e.country LEFT JOIN FETCH e.submittedBy ORDER BY e.country.name ASC, e.year DESC"),
        @NamedQuery(name = "Emission.findByIdWithRelations", query = "SELECT e FROM Emission e JOIN FETCH e.country LEFT JOIN FETCH e.submittedBy WHERE e.id = :id")
})
public class Emission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @jakarta.validation.constraints.NotNull(message = "Year is required")
    @jakarta.validation.constraints.Min(value = 1800, message = "Year must be valid")
    private Integer year;

    @Column(nullable = false)
    @jakarta.validation.constraints.NotNull(message = "CO2 amount is required")
    @jakarta.validation.constraints.Min(value = 0, message = "CO2 amount cannot be negative")
    private Double co2Amount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "country_code", nullable = false)
    @jakarta.validation.constraints.NotNull(message = "Country is required")
    private Country country;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitted_by")
    private User submittedBy;

    public Emission() {
    }

    public Emission(Integer year, Double co2Amount, Country country, User submittedBy) {
        this.year = year;
        this.co2Amount = co2Amount;
        this.country = country;
        this.submittedBy = submittedBy;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Double getCo2Amount() {
        return co2Amount;
    }

    public void setCo2Amount(Double co2Amount) {
        this.co2Amount = co2Amount;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public User getSubmittedBy() {
        return submittedBy;
    }

    public void setSubmittedBy(User submittedBy) {
        this.submittedBy = submittedBy;
    }
}
