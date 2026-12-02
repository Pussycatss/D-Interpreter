package pussycats.interpreter.runtime.cell;

import java.util.IdentityHashMap;
import java.util.StringJoiner;

public final class CellFormatter {

    private CellFormatter() {}

    public static String format(Object cell) {
        return format(cell, new IdentityHashMap<>());
    }

    private static String format(Object cell, IdentityHashMap<Object, Boolean> active) {
        return switch (cell) {
            case null -> "none";
            case FunctionCell _ -> "<function>";
            case ArrayCell arr -> {
                if (active.containsKey(arr)) {
                    yield "<cycle>";
                }
                active.put(arr, Boolean.TRUE);
                try {
                    StringJoiner sj = new StringJoiner(", ", "[", "]");
                    for (Cell c : arr.elements()) {
                        sj.add(format(c.get(), active));
                    }
                    yield sj.toString();
                } finally {
                    active.remove(arr);
                }
            }
            case TupleCell tuple -> {
                if (active.containsKey(tuple)) {
                    yield "<cycle>";
                }
                active.put(tuple, Boolean.TRUE);
                try {
                    StringJoiner sj = new StringJoiner(", ", "{", "}");
                    for (TupleCell.Entry entry : tuple.entries()) {
                        String v = format(entry.cell().get(), active);
                        sj.add(entry.name() == null
                                ? v
                                : entry.name() + " := " + v);
                    }
                    yield sj.toString();
                } finally {
                    active.remove(tuple);
                }
            }
            case String s -> s;
            default -> String.valueOf(cell);
        };
    }
}