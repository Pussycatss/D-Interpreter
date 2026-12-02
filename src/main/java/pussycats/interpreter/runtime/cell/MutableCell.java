package pussycats.interpreter.runtime.cell;

public final class MutableCell implements Cell {
    private Object value;

    public MutableCell(Object value) {
        this.value = value;
    }

    @Override
    public Object get() {
        return value;
    }

    @Override
    public void set(Object value) {
        this.value = value;
    }

    @Override
    public boolean isMutable() {
        return true;
    }

    public Object value() {
        return value;
    }
}