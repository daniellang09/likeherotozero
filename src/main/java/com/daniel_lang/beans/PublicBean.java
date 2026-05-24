package com.daniel_lang.beans;

import com.daniel_lang.model.Country;
import com.daniel_lang.model.Emission;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named
@RequestScoped
public class PublicBean implements Serializable {

    @Inject
    private EmissionService emissionService;

    private String selectedCountryCode;

    public List<Emission> getEmissions() {
        if (selectedCountryCode != null && !selectedCountryCode.isEmpty()) {
            return emissionService.findLatestApprovedByCountryCode(selectedCountryCode);
        }
        return emissionService.findLatestApprovedPerCountry();
    }

    public List<Country> getAvailableCountries() {
        return emissionService.findAllCountries();
    }

    public String getSelectedCountryCode() {
        return selectedCountryCode;
    }

    public void setSelectedCountryCode(String selectedCountryCode) {
        this.selectedCountryCode = selectedCountryCode;
    }

    public String getChartLabelsJson() {
        List<String> labels = new ArrayList<>();
        for (int y = 1990; y <= 2024; y++) {
            labels.add(String.valueOf(y));
        }
        try (Jsonb jsonb = JsonbBuilder.create()) {
            return jsonb.toJson(labels);
        } catch (Exception e) {
            return "[]";
        }
    }

    public String getChartDatasetsJson() {
        List<Emission> data;
        boolean global = false;
        if (selectedCountryCode != null && !selectedCountryCode.isEmpty()) {
            data = emissionService.findAllApprovedByCountryCode(selectedCountryCode);
        } else {
            data = emissionService.findAllApprovedByCountryCode("WLD");
            global = true;
        }

        ChartDataset dataset = new ChartDataset();

        if (global) {
            dataset.setLabel("Globale CO2-Emissionen");
            dataset.setBackgroundColor("rgba(16, 185, 129, 0.6)");
            dataset.setBorderColor("#10b981");
        } else {
            String countryName = data.isEmpty() ? selectedCountryCode : data.get(0).getCountry().getName();
            dataset.setLabel("Emissionen  " + countryName);
            dataset.setBackgroundColor("rgba(59, 130, 246, 0.6)");
            dataset.setBorderColor("#3b82f6");
        }

        dataset.setBorderWidth(1);
        List<Double> dataPoints = new ArrayList<>();

        for (int currentYear = 1990; currentYear <= 2024; currentYear++) {
            double sum = 0.0;
            boolean hasData = false;

            for (Emission e : data) {
                if (e.getYear() == currentYear && e.getCo2Amount() != null) {
                    sum += e.getCo2Amount();
                    hasData = true;
                }
            }

            if (hasData) {
                double rounded = Math.round(sum * 100.0) / 100.0;
                dataPoints.add(rounded);
            } else {
                dataPoints.add(null);
            }
        }

        dataset.setData(dataPoints);

        try (Jsonb jsonb = JsonbBuilder.create()) {
            return jsonb.toJson(List.of(dataset));
        } catch (Exception e) {
            return "[]";
        }
    }

    public static class ChartDataset {
        private String label;
        private String backgroundColor;
        private String borderColor;
        private int borderWidth;
        private List<Double> data;

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public String getBackgroundColor() {
            return backgroundColor;
        }

        public void setBackgroundColor(String backgroundColor) {
            this.backgroundColor = backgroundColor;
        }

        public String getBorderColor() {
            return borderColor;
        }

        public void setBorderColor(String borderColor) {
            this.borderColor = borderColor;
        }

        public int getBorderWidth() {
            return borderWidth;
        }

        public void setBorderWidth(int borderWidth) {
            this.borderWidth = borderWidth;
        }

        public List<Double> getData() {
            return data;
        }

        public void setData(List<Double> data) {
            this.data = data;
        }
    }
}
