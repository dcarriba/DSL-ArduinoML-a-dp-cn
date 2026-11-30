package io.github.mosser.arduinoml.kernel.generator;

import io.github.mosser.arduinoml.kernel.behavioral.*;
import io.github.mosser.arduinoml.kernel.structural.*;
import io.github.mosser.arduinoml.kernel.App;

import java.util.HashMap;
import java.util.Map;

public abstract class Visitor<T> {

	public abstract void visit(App app);

	public abstract void visit(State state);
	public abstract void visit(TimeTransition transition);
    public abstract void visit(SignalTransition transition);

    public abstract void visit(SensorCondition condition);
    public abstract void visit(BinaryCondition condition);
    public abstract void visit(NotCondition condition);
    public abstract void visit(ThresholdCondition condition);

	public abstract void visit(DigitalAction action);
	public abstract void visit(AnalogAction action);

	public abstract void visit(ConstantValue value);
	public abstract void visit(SensorValue value);

	public abstract void visit(DisplayAction action);
	public abstract void visit(TextPart part);
	public abstract void visit(BrickValuePart part);
	public abstract void visit(LCD lcd);

	public abstract void visit(Actuator actuator);
	public abstract void visit(DigitalSensor sensor);
	public abstract void visit(AnalogSensor sensor);


	/***********************
	 ** Helper mechanisms **
	 ***********************/

	protected Map<String,Object> context = new HashMap<>();

	protected T result;

	public T getResult() {
		return result;
	}

}

