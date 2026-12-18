package dz.appdist.coachhub.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

import dz.appdist.coachhub.dao.WorkoutSetDAO;
import dz.appdist.coachhub.model.WorkoutSet;

public class WorkoutSetService {
    private final WorkoutSetDAO workoutSetDAO;

    public WorkoutSetService(WorkoutSetDAO workoutSetDAO) {
        this.workoutSetDAO = workoutSetDAO;
    }

    public List<WorkoutSet> findByTraineeId(int traineeId) {
        return workoutSetDAO.findByTraineeId(traineeId);
    }

    public List<WorkoutSet> findByTraineeIdFiltered(int traineeId, String q, String from, String to) {
        List<WorkoutSet> sets = workoutSetDAO.findByTraineeId(traineeId);
        List<WorkoutSet> filtered = new ArrayList<>();
        String query = q == null ? "" : q.trim().toLowerCase();
        LocalDate fromDate = parseFilterDate(from);
        LocalDate toDate = parseFilterDate(to);

        for (WorkoutSet set : sets) {
            if (!query.isEmpty()
                    && (set.getExerciseName() == null
                    || !set.getExerciseName().toLowerCase().contains(query))) {
                continue;
            }
            try {
                LocalDate performedOn = LocalDate.parse(set.getPerformedOn());
                if (fromDate != null && performedOn.isBefore(fromDate)) {
                    continue;
                }
                if (toDate != null && performedOn.isAfter(toDate)) {
                    continue;
                }
            } catch (DateTimeParseException exception) {
                continue;
            }
            filtered.add(set);
        }
        return filtered;
    }

    public WorkoutSet findForTrainee(int id, int traineeId) {
        WorkoutSet set = workoutSetDAO.findById(id);
        return set != null && set.getTraineeId() == traineeId ? set : null;
    }

    public ServiceResult<WorkoutSet> create(int traineeId, Map<String, String> params) {
        ServiceResult<WorkoutSet> result = parse(params);
        if (!result.isSuccess()) {
            return result;
        }

        WorkoutSet set = result.getValue();
        set.setTraineeId(traineeId);
        workoutSetDAO.save(set);
        return ServiceResult.success(set);
    }

    public ServiceResult<WorkoutSet> update(int id, int traineeId, Map<String, String> params) {
        if (id <= 0) {
            return ServiceResult.failure("record", "Enregistrement invalide.");
        }

        ServiceResult<WorkoutSet> result = parse(params);
        if (!result.isSuccess()) {
            return result;
        }

        WorkoutSet set = result.getValue();
        set.setId(id);
        set.setTraineeId(traineeId);
        if (!workoutSetDAO.updateForTrainee(set, traineeId)) {
            return ServiceResult.failure("record", "Cette seance est introuvable.");
        }
        return ServiceResult.success(set);
    }

    public boolean deleteForTrainee(int id, int traineeId) {
        return id > 0 && workoutSetDAO.deleteForTrainee(id, traineeId);
    }

    private ServiceResult<WorkoutSet> parse(Map<String, String> params) {
        ServiceResult<WorkoutSet> result = new ServiceResult<>();
        String performedOn = value(params, "performedOn").trim();
        String exerciseName = value(params, "exerciseName").trim();
        String weightText = value(params, "weightKg").trim();
        String repsText = value(params, "reps").trim();
        String rirText = value(params, "rir").trim();
        String notes = value(params, "notes").trim();

        if (performedOn.isEmpty()) {
            result.getErrors().put("performedOn", "La date est requise.");
        } else {
            try {
                if (LocalDate.parse(performedOn).isAfter(LocalDate.now())) {
                    result.getErrors().put("performedOn", "La date ne peut pas etre future.");
                }
            } catch (DateTimeParseException exception) {
                result.getErrors().put("performedOn", "Date invalide.");
            }
        }
        if (exerciseName.isEmpty() || exerciseName.length() > 100) {
            result.getErrors().put("exerciseName", "L'exercice est requis (100 caracteres maximum).");
        }

        Double weightKg = parseDecimal(weightText);
        if (weightKg == null || weightKg < 0 || weightKg > 999.99) {
            result.getErrors().put("weightKg", "Le poids doit etre compris entre 0 et 999,99 kg.");
        }
        Integer reps = parseInteger(repsText);
        if (reps == null || reps < 1 || reps > 999) {
            result.getErrors().put("reps", "Le nombre de repetitions doit etre entre 1 et 999.");
        }
        Integer rir = rirText.isEmpty() ? null : parseInteger(rirText);
        if (!rirText.isEmpty() && (rir == null || rir < 0 || rir > 5)) {
            result.getErrors().put("rir", "Le RIR doit etre compris entre 0 et 5.");
        }
        if (notes.length() > 5000) {
            result.getErrors().put("notes", "Les notes ne peuvent pas depasser 5000 caracteres.");
        }

        if (result.isSuccess()) {
            WorkoutSet set = new WorkoutSet();
            set.setPerformedOn(performedOn);
            set.setExerciseName(exerciseName);
            set.setWeightKg(weightKg);
            set.setReps(reps);
            set.setRir(rir);
            set.setUnilateral("true".equals(params.get("unilateral")));
            set.setNotes(notes);
            return ServiceResult.success(set);
        }
        return result;
    }

    private Double parseDecimal(String value) {
        try {
            BigDecimal decimal = new BigDecimal(value);
            if (decimal.stripTrailingZeros().scale() > 2) {
                return null;
            }
            double parsed = decimal.doubleValue();
            return Double.isFinite(parsed) ? parsed : null;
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

    private LocalDate parseFilterDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException exception) {
            return null;
        }
    }
}
