package com.daniel_lang.beans;

import com.daniel_lang.model.Country;
import com.daniel_lang.model.Emission;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class EditorBean implements Serializable {

    @Inject
    private EmissionService emissionService;

    @Inject
    private LoginBean loginBean;

    private String countryCode;
    private Integer year;
    private Double co2Amount;

    private Long editId;
    private String editCountryCode;
    private Integer editYear;
    private Double editCo2Amount;

    public String addEmission() {
        if (!loginBean.isLoggedIn())
            return "/login?faces-redirect=true";

        Country country = emissionService.findCountryByCode(countryCode);
        if (country != null) {
            emissionService.save(new Emission(year, co2Amount, country, loginBean.getCurrentUser()));
            return "/secured/add_data?faces-redirect=true";
        }
        return null;
    }

    /**
     * Load emission for editing (called on edit page via preRenderView).
     */
    public void loadEmission() {
        if (editId == null || !loginBean.isLoggedIn())
            return;
        Emission e = emissionService.findById(editId);
        if (e != null) {
            editCountryCode = e.getCountry().getCode();
            editYear = e.getYear();
            editCo2Amount = e.getCo2Amount();
        }
    }

    /**
     * Check if the current user owns the emission being edited.
     */
    public boolean isEditingOwnData() {
        if (editId == null || !loginBean.isLoggedIn())
            return false;
        Emission e = emissionService.findById(editId);
        return e != null && isOwner(e);
    }

    public String submitEdit() {
        if (!loginBean.isLoggedIn())
            return "/login?faces-redirect=true";

        Country country = emissionService.findCountryByCode(editCountryCode);
        if (country == null || editId == null)
            return null;

        Emission original = emissionService.findById(editId);
        if (original == null)
            return null;

        if (isOwner(original)) {
            emissionService.directEdit(editId, editYear, editCo2Amount, country);
        } else {
            emissionService.submitEditRequest(original, loginBean.getCurrentUser(), editYear, editCo2Amount, country);
        }
        return "/secured/add_data?faces-redirect=true";
    }

    public String requestDelete(Long id) {
        if (!loginBean.isLoggedIn())
            return "/login?faces-redirect=true";

        Emission e = emissionService.findById(id);
        if (e == null)
            return null;

        if (isOwner(e)) {
            emissionService.directDelete(id);
        } else {
            emissionService.submitDeleteRequest(e, loginBean.getCurrentUser());
        }
        return "/secured/add_data?faces-redirect=true";
    }

    public List<Emission> getApprovedEmissions() {
        return emissionService.findAll();
    }

    public List<Country> getAvailableCountries() {
        return emissionService.findAllCountries();
    }

    private boolean isOwner(Emission e) {
        return e.getSubmittedBy() != null
                && e.getSubmittedBy().getId().equals(loginBean.getCurrentUser().getId());
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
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

    public Long getEditId() {
        return editId;
    }

    public void setEditId(Long editId) {
        this.editId = editId;
    }

    public String getEditCountryCode() {
        return editCountryCode;
    }

    public void setEditCountryCode(String editCountryCode) {
        this.editCountryCode = editCountryCode;
    }

    public Integer getEditYear() {
        return editYear;
    }

    public void setEditYear(Integer editYear) {
        this.editYear = editYear;
    }

    public Double getEditCo2Amount() {
        return editCo2Amount;
    }

    public void setEditCo2Amount(Double editCo2Amount) {
        this.editCo2Amount = editCo2Amount;
    }
}
