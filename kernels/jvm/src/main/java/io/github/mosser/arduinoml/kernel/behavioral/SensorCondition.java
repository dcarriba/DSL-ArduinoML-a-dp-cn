package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitor;
import io.github.mosser.arduinoml.kernel.structural.SIGNAL;
import io.github.mosser.arduinoml.kernel.structural.DigitalSensor;

public class SensorCondition extends Condition {
    private DigitalSensor sensor;
    private SIGNAL value;

    public SensorCondition() { }

    public SensorCondition(DigitalSensor sensor, SIGNAL value) {
        this.sensor = sensor;
        this.value = value;
    }

    public DigitalSensor getSensor() {
        return sensor;
    }

    public void setSensor(DigitalSensor sensor) {
        this.sensor = sensor;
    }

    public SIGNAL getValue() {
        return value;
    }

    public void setValue(SIGNAL value) {
        this.value = value;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }
}
