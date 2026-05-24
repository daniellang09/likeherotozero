package com.daniel_lang.beans;

import com.daniel_lang.model.Country;
import com.daniel_lang.model.Emission;
import com.daniel_lang.model.User;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Singleton
@Startup
public class StartupBean {

    @Inject
    private EmissionService emissionService;

    @Inject
    private UserService userService;

    private static final Logger LOGGER = Logger.getLogger(StartupBean.class.getName());

    @PostConstruct
    public void init() {
        LOGGER.info(">>> StartupBean INIT called <<<");

        // Create test users if they don't exist
        if (userService.findByUsername("scientist1") == null) {
            userService.create(new User("scientist1", "test"));
        }
        if (userService.findByUsername("scientist2") == null) {
            userService.create(new User("scientist2", "test"));
        }
        if (userService.findByUsername("scientist3") == null) {
            userService.create(new User("scientist3", "test"));
        }

        if (emissionService.findLatestApprovedPerCountry().isEmpty()) {
            LOGGER.info(">>> Seeding emission data from CSV <<<");

            User s1 = userService.findByUsername("scientist1");
            User s2 = userService.findByUsername("scientist2");
            User s3 = userService.findByUsername("scientist3");

            java.util.List<User> scientists = new java.util.ArrayList<>();
            scientists.add(s1);
            scientists.add(s2);
            scientists.add(s3);

            java.util.Random random = new java.util.Random();

            try (InputStream is = getClass().getClassLoader().getResourceAsStream("initial_data.csv")) {
                if (is == null) {
                    LOGGER.severe("initial_data.csv not found in classpath!");
                    return;
                }
                BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                String line = reader.readLine(); // skip header

                java.util.Map<String, Country> countryMap = new java.util.HashMap<>();

                while ((line = reader.readLine()) != null) {
                    List<String> columns = parseCsvLine(line);
                    if (columns.size() < 4) {
                        continue;
                    }

                    String entityName = columns.get(0).trim();
                    String countryCode = columns.get(1).trim();

                    if (entityName.isEmpty()) {
                        continue;
                    }

                    // Skip regions that do not have an ISO code, except we keep "World"
                    if (countryCode.isEmpty() && !entityName.equalsIgnoreCase("World")) {
                        continue;
                    }
                    if (entityName.equalsIgnoreCase("World")) {
                        countryCode = "WLD";
                    }

                    String countryName = entityName;

                    Country country = countryMap.get(countryCode);
                    if (country == null) {
                        country = new Country(countryCode, countryName);
                        emissionService.saveCountry(country);
                        countryMap.put(countryCode, country);
                    }

                    try {
                        int year = Integer.parseInt(columns.get(2).trim());
                        double co2Amount = Double.parseDouble(columns.get(3).trim()) / 1000000.0;

                        // Treat the CSV data in tonnes as Mt (Megatonnes) for more tangible numbers
                        User randomScientist = scientists.get(random.nextInt(scientists.size()));
                        emissionService.save(new Emission(year, co2Amount, country, randomScientist));
                    } catch (NumberFormatException e) {
                        LOGGER.log(Level.WARNING, "Ignored invalid row where co2 is unparseable for country: {0}",
                                countryCode);
                    }
                }
                LOGGER.info(">>> Seeding completed successfully. <<<");
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Failed to seed database from CSV", e);
            }
        }
    }

    private List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder curVal = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    inQuotes = false;
                } else {
                    curVal.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    result.add(curVal.toString());
                    curVal.setLength(0);
                } else {
                    curVal.append(c);
                }
            }
        }
        result.add(curVal.toString());
        return result;
    }

}
