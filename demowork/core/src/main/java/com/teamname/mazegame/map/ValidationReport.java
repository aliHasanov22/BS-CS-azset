package com.teamname.mazegame.map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Report containing validation errors, warnings, and path solvability outcome.
 */
public class ValidationReport {
    private final List<String> errors = new ArrayList<>();
    private final List<String> warnings = new ArrayList<>();
    private boolean pathSolvable;

    public void addError(String error) {
        errors.add(error);
    }

    public void addWarning(String warning) {
        warnings.add(warning);
    }

    public void setPathSolvable(boolean solvable) {
        this.pathSolvable = solvable;
    }

    public boolean isValid() {
        return errors.isEmpty() && pathSolvable;
    }

    public boolean isPathSolvable() {
        return pathSolvable;
    }

    public List<String> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    public List<String> getWarnings() {
        return Collections.unmodifiableList(warnings);
    }

    public String getFormattedSummary() {
        StringBuilder sb = new StringBuilder();
        if (isValid()) {
            sb.append("VALIDATION STATUS: [VALID - MAP SOLVABLE]\n");
        } else {
            sb.append("VALIDATION STATUS: [INVALID - LEVEL CANNOT BE PLAYED]\n");
            for (String err : errors) {
                sb.append("  * ERROR: ").append(err).append("\n");
            }
        }
        for (String warn : warnings) {
            sb.append("  * WARNING: ").append(warn).append("\n");
        }
        return sb.toString();
    }
}
