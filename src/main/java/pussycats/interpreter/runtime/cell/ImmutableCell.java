package pussycats.interpreter.runtime.cell;

import pussycats.interpreter.SourceLocation;

public record ImmutableCell(Object value) implements Cell {
    @Override
    public Object get() {
        return value;
    }

    @Override
    public void set(Object value) {
        throw new UnsupportedOperationException("ImmutableCell cannot be modified");
    }

    @Override
    public boolean isMutable() {
        return false;
    }
}
