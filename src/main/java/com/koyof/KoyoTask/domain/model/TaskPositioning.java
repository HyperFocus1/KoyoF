package com.koyof.KoyoTask.domain.model;
import com.koyof.KoyoTask.domain.exception.DomainException;
import com.koyof.KoyoTask.domain.exception.DomainConflictException;
import java.util.List;

public final class TaskPositioning {
    private static final double GAP = 100.0;
    private TaskPositioning() {}

    public static double positionAt(List<Double> sortedPositions, int target) {
        if (target < 0 || target > sortedPositions.size()) throw new DomainException("La posición está fuera del tablero");
        if (sortedPositions.isEmpty()) return Task.DEFAULT_POSITION;
        double position;
        if (target == 0) position = sortedPositions.getFirst() / 2;
        else if (target == sortedPositions.size()) position = sortedPositions.getLast() + GAP;
        else position = sortedPositions.get(target - 1) + (sortedPositions.get(target) - sortedPositions.get(target - 1)) / 2;
        if (!Double.isFinite(position) || position <= 0
                || (target > 0 && position <= sortedPositions.get(target - 1))
                || (target < sortedPositions.size() && position >= sortedPositions.get(target))) {
            throw new DomainConflictException("Es necesario reorganizar las posiciones de esta columna");
        }
        return position;
    }
}
