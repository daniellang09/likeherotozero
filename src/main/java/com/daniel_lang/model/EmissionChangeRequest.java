package com.daniel_lang.model;

import jakarta.persistence.*;

@Entity
@Table(name = "emissions_change_requests")
@NamedQueries({
        @NamedQuery(name = "EmissionChangeRequest.findRequestsForOwner", query = "SELECT r FROM EmissionChangeRequest r JOIN r.emission e JOIN FETCH r.emission JOIN FETCH r.requestedBy LEFT JOIN FETCH r.newCountry WHERE e.submittedBy = :owner ORDER BY r.id DESC"),
        @NamedQuery(name = "EmissionChangeRequest.countRequestsForOwner", query = "SELECT COUNT(r) FROM EmissionChangeRequest r WHERE r.emission.submittedBy = :owner"),
        @NamedQuery(name = "EmissionChangeRequest.deleteByEmission", query = "DELETE FROM EmissionChangeRequest r WHERE r.emission = :e")
})
public class EmissionChangeRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @jakarta.validation.constraints.NotNull(message = "Request type is required")
    private ChangeRequestType type;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "emission_id", nullable = false)
    @jakarta.validation.constraints.NotNull(message = "Target emission is required")
    private Emission emission;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "requested_by", nullable = false)
    @jakarta.validation.constraints.NotNull(message = "Requestor is required")
    private User requestedBy;

    private Integer newYear;
    private Double newCo2Amount;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "new_country_code")
    private Country newCountry;

    public EmissionChangeRequest() {
    }

    public static EmissionChangeRequest deleteRequest(Emission emission, User requestedBy) {
        EmissionChangeRequest r = new EmissionChangeRequest();
        r.type = ChangeRequestType.DELETE;
        r.emission = emission;
        r.requestedBy = requestedBy;
        return r;
    }

    public static EmissionChangeRequest editRequest(Emission emission, User requestedBy,
            Integer newYear, Double newCo2Amount, Country newCountry) {
        EmissionChangeRequest r = new EmissionChangeRequest();
        r.type = ChangeRequestType.EDIT;
        r.emission = emission;
        r.requestedBy = requestedBy;
        r.newYear = newYear;
        r.newCo2Amount = newCo2Amount;
        r.newCountry = newCountry;
        return r;
    }

    /** Helper for JSF EL comparison */
    public boolean isEdit() {
        return type == ChangeRequestType.EDIT;
    }

    /** Helper for JSF EL comparison */
    public boolean isDelete() {
        return type == ChangeRequestType.DELETE;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ChangeRequestType getType() {
        return type;
    }

    public void setType(ChangeRequestType type) {
        this.type = type;
    }

    public Emission getEmission() {
        return emission;
    }

    public void setEmission(Emission emission) {
        this.emission = emission;
    }

    public User getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(User requestedBy) {
        this.requestedBy = requestedBy;
    }

    public Integer getNewYear() {
        return newYear;
    }

    public void setNewYear(Integer newYear) {
        this.newYear = newYear;
    }

    public Double getNewCo2Amount() {
        return newCo2Amount;
    }

    public void setNewCo2Amount(Double newCo2Amount) {
        this.newCo2Amount = newCo2Amount;
    }

    public Country getNewCountry() {
        return newCountry;
    }

    public void setNewCountry(Country newCountry) {
        this.newCountry = newCountry;
    }
}
