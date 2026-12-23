package ru.jobplatform.ui;

/** A Russian display label backed by a stable database value. */
public final class UiChoice {
    private final String value;
    private final String label;

    public UiChoice(String value, String label) {
        this.value = value;
        this.label = label;
    }

    public String getValue() { return value; }
    @Override public String toString() { return label; }

    public static int indexOf(javax.swing.JComboBox<UiChoice> combo, String value) {
        for (int index = 0; index < combo.getItemCount(); index++) {
            if (combo.getItemAt(index).getValue().equals(value)) return index;
        }
        return -1;
    }
}
