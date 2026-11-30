package io.github.mosser.arduinoml.kernel.behavioral;

/**
 * Comparison between an analog value and a threshold (holds its C symbol, like LogicalOperator).
 */
public enum Comparator {
    LT("<"),
    LE("<="),
    GT(">"),
    GE(">="),
    EQ("=="),
    NE("!=");

    Comparator(String symbol) {
        this.symbol = symbol;
    }

    public final String symbol;
}
