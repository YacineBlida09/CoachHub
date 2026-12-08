package dz.appdist.coachhub.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

import dz.appdist.coachhub.dao.MealEntryDAO;
import dz.appdist.coachhub.model.MealEntry;

public class MealEntryService {
    private static final DateTimeFormatter DATABASE_DATE_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String[] MEAL_TYPES = {"BREAKFAST", "LUNCH", "DINNER", "SNACK"};

    private final MealEntryDAO mealEntryDAO;

    public MealEntryService(MealEntryDAO mealEntryDAO) {
        this.mealEntryDAO = mealEntryDAO;
    }

    public List<MealEntry> findByTraineeId(int traineeId) {
        return mealEntryDAO.findByTraineeId(traineeId);
    }

    public MealEntry findForTrainee(int id, int traineeId) {
        MealEntry entry = mealEntryDAO.findById(id);
        return entry != null && entry.getTraineeId() == traineeId ? entry : null;
    }

    public ServiceResult<MealEntry> create(int traineeId, Map<String, String> params) {
        ServiceResult<MealEntry> result = parse(params);
        if (!result.isSuccess()) {
            return result;
        }

        MealEntry entry = result.getValue();
        entry.setTraineeId(traineeId);
        mealEntryDAO.save(entry);
        return ServiceResult.success(entry);
    }

    public ServiceResult<MealEntry> update(int id, int traineeId, Map<String, String> params) {
        if (id <= 0) {
            return ServiceResult.failure("record", "Enregistrement invalide.");
        }

        ServiceResult<MealEntry> result = parse(params);
        if (!result.isSuccess()) {
            return result;
        }

        MealEntry entry = result.getValue();
        entry.setId(id);
        entry.setTraineeId(traineeId);
        if (!mealEntryDAO.updateForTrainee(entry, traineeId)) {
            return ServiceResult.failure("record", "Ce repas est introuvable.");
        }
        return ServiceResult.success(entry);
    }

    public boolean deleteForTrainee(int id, int traineeId) {
        return id > 0 && mealEntryDAO.deleteForTrainee(id, traineeId);
    }

    private ServiceResult<MealEntry> parse(Map<String, String> params) {
        ServiceResult<MealEntry> result = new ServiceResult<>();
        String eatenAt = value(params, "eatenAt").trim();
        String mealType = value(params, "mealType").trim();
        String description = value(params, "description").trim();
        String caloriesText = value(params, "calories").trim();
        String proteinText = value(params, "proteinG").trim();
        String carbsText = value(params, "carbsG").trim();
        String fatText = value(params, "fatG").trim();
        String notes = value(params, "notes").trim();

        String databaseDateTime = null;
        if (eatenAt.isEmpty()) {
            result.getErrors().put("eatenAt", "La date et l'heure sont requises.");
        } else {
            try {
                LocalDateTime parsed = LocalDateTime.parse(eatenAt, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                if (parsed.isAfter(LocalDateTime.now())) {
                    result.getErrors().put("eatenAt", "La date ne peut pas etre future.");
                } else {
                    databaseDateTime = DATABASE_DATE_TIME.format(parsed);
                }
            } catch (DateTimeParseException exception) {
                result.getErrors().put("eatenAt", "Date ou heure invalide.");
            }
        }
        if (!isMealType(mealType)) {
            result.getErrors().put("mealType", "Selectionnez un type de repas.");
        }
        if (description.isEmpty() || description.length() > 255) {
            result.getErrors().put("description", "La description est requise (255 caracteres maximum).");
        }

        Integer calories = parseInteger(caloriesText);
        if (calories == null || calories < 0) {
            result.getErrors().put("calories", "Les calories doivent etre un nombre positif ou nul.");
        }
        Double protein = parseMacro(proteinText);
        if (protein == null) {
            result.getErrors().put("proteinG", "Les proteines doivent etre comprises entre 0 et 999,99 g.");
        }
        Double carbs = parseMacro(carbsText);
        if (carbs == null) {
            result.getErrors().put("carbsG", "Les glucides doivent etre compris entre 0 et 999,99 g.");
        }
        Double fat = parseMacro(fatText);
        if (fat == null) {
            result.getErrors().put("fatG", "Les lipides doivent etre compris entre 0 et 999,99 g.");
        }
        if (notes.length() > 5000) {
            result.getErrors().put("notes", "Les notes ne peuvent pas depasser 5000 caracteres.");
        }

        if (result.isSuccess()) {
            MealEntry entry = new MealEntry();
            entry.setEatenAt(databaseDateTime);
            entry.setMealType(mealType);
            entry.setDescription(description);
            entry.setCalories(calories);
            entry.setProteinG(protein);
            entry.setCarbsG(carbs);
            entry.setFatG(fat);
            entry.setNotes(notes);
            return ServiceResult.success(entry);
        }
        return result;
    }

    private boolean isMealType(String mealType) {
        for (String validType : MEAL_TYPES) {
            if (validType.equals(mealType)) {
                return true;
            }
        }
        return false;
    }

    private Double parseMacro(String value) {
        try {
            BigDecimal decimal = new BigDecimal(value.isEmpty() ? "0" : value);
            if (decimal.stripTrailingZeros().scale() > 2) {
                return null;
            }
            double parsed = decimal.doubleValue();
            return Double.isFinite(parsed) && parsed >= 0 && parsed <= 999.99 ? parsed : null;
        } catch (NumberFormatException | NullPointerException exception) {
            return null;
        }
    }

    private Integer parseInteger(String value) {
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private String value(Map<String, String> params, String name) {
        String value = params.get(name);
        return value == null ? "" : value;
    }
}
