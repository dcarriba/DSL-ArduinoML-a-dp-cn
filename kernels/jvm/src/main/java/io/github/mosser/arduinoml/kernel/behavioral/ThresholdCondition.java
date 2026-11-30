package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitor;
import io.github.mosser.arduinoml.kernel.structural.AnalogSensor;

/**
 * Compares the (converted) value of an analog sensor with a threshold, e.g. temperature > 57.
 */
public class ThresholdCondition extends Condition {

    private AnalogSensor sensor;
    private Comparator comparator;
    private double threshold;

    public ThresholdCondition() { }

    public ThresholdCondition(AnalogSensor sensor, Comparator comparator, double threshold) {
        this.sensor = sensor;
        this.comparator = comparator;
        this.threshold = threshold;
    }

    public AnalogSensor getSensor() {
        return sensor;
    }

    public void setSensor(AnalogSensor sensor) {
        this.sensor = sensor;
    }

    public Comparator getComparator() {
        return comparator;
    }

    public void setComparator(Comparator comparator) {
        this.comparator = comparator;
    }

    public double getThreshold() {
        return threshold;
    }

    public void setThreshold(double threshold) {
        this.threshold = threshold;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
