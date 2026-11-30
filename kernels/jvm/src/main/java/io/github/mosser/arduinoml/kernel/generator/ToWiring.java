package io.github.mosser.arduinoml.kernel.generator;

import io.github.mosser.arduinoml.kernel.App;
import io.github.mosser.arduinoml.kernel.behavioral.*;
import io.github.mosser.arduinoml.kernel.structural.*;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Quick and dirty visitor to support the generation of Wiring code
 */
public class ToWiring extends Visitor<StringBuffer> {
	enum PASS {ONE, TWO}


	// Actuators shown on an LCD: their last written value is remembered in a variable <name>Value,
	// because a PWM value cannot be read back from the pin.
	private final Set<Actuator> displayedActuators = new LinkedHashSet<>();
	// Actuators driven with analogWrite somewhere: displayed as a number instead of ON / OFF.
	private final Set<Actuator> analogActuators = new LinkedHashSet<>();

	public ToWiring() {
		this.result = new StringBuffer();
	}

	private void w(String s) {
		result.append(String.format("%s",s));
	}

	private void collectActuatorUsages(App app) {
		for (State state : app.getStates()) {
			for (Action action : state.getActions()) {
				if (action instanceof AnalogAction) {
					analogActuators.add(((AnalogAction) action).getActuator());
				} else if (action instanceof DisplayAction) {
					for (MessagePart part : ((DisplayAction) action).getParts()) {
						if (part instanceof BrickValuePart && ((BrickValuePart) part).getBrick() instanceof Actuator) {
							displayedActuators.add((Actuator) ((BrickValuePart) part).getBrick());
						}
					}
				}
			}
		}
	}

	@Override
	public void visit(App app) {
		collectActuatorUsages(app);

		//first pass, create global vars
		context.put("pass", PASS.ONE);
		w("// Wiring code generated from an ArduinoML model\n");
		w(String.format("// Application name: %s\n", app.getName())+"\n");

		w("long debounce = 200;\n");
		w("\nenum STATE {");
		String sep ="";
		for(State state: app.getStates()){
			w(sep);
			state.accept(this);
			sep=", ";
		}
		w("};\n");
		if (app.getInitial() != null) {
			w("STATE currentState = " + app.getInitial().getName()+";\n");
		}

		for(Brick brick: app.getBricks()){
			brick.accept(this);
		}

		//second pass, setup and loop
		context.put("pass",PASS.TWO);
		w("\nvoid setup(){\n");
		for(Brick brick: app.getBricks()){
			brick.accept(this);
		}
		w("}\n");

		w("\nvoid loop() {\n" +
			"\tswitch(currentState){\n");
		for(State state: app.getStates()){
			state.accept(this);
		}
		w("\t}\n" +
			"}");
	}

	@Override
	public void visit(Actuator actuator) {
		if(context.get("pass") == PASS.ONE) {
			if (displayedActuators.contains(actuator)) {
				w(String.format("\nint %sValue = LOW; // last value written, shown on the LCD\n", actuator.getName()));
			}
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			w(String.format("  pinMode(%d, OUTPUT); // %s [Actuator]\n", actuator.getPin(), actuator.getName()));
			return;
		}
	}


	@Override
	public void visit(DigitalSensor sensor) {
		if(context.get("pass") == PASS.ONE) {
			w(String.format("\nboolean %sBounceGuard = false;\n", sensor.getName()));
			w(String.format("long %sLastDebounceTime = 0;\n", sensor.getName()));
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			w(String.format("  pinMode(%d, INPUT);  // %s [Sensor]\n", sensor.getPin(), sensor.getName()));
			return;
		}
	}

	@Override
	public void visit(AnalogSensor sensor) {
		// analog inputs (A0-A5) need neither pinMode nor debouncing: nothing to generate here
	}

	@Override
	public void visit(State state) {
		if(context.get("pass") == PASS.ONE){
			w(state.getName());
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			w("\t\tcase " + state.getName() + ":\n");
			for (Action action : state.getActions()) {
				action.accept(this);
			}

			// each transition leaves the switch when it fires: the first true one (declaration order) wins
			for (Transition transition : state.getTransitions()) {
				transition.accept(this);
			}
			w("\t\tbreak;\n");
			return;
		}

	}

	@Override
	public void visit(SignalTransition transition) {
		if(context.get("pass") == PASS.ONE) {
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			// every digital sensor read by the condition tree is debounced
			Set<DigitalSensor> sensors = new LinkedHashSet<>();
			collectSensors(transition.getCondition(), sensors);

			for (DigitalSensor sensor : sensors) {
				w(String.format("\t\t\t%sBounceGuard = millis() - %sLastDebounceTime > debounce;\n",
						sensor.getName(), sensor.getName()));
			}
			w("\t\t\tif( ");
			transition.getCondition().accept(this);
			for (DigitalSensor sensor : sensors) {
				w(String.format(" && %sBounceGuard", sensor.getName()));
			}
			w(") {\n");
			for (DigitalSensor sensor : sensors) {
				w(String.format("\t\t\t\t%sLastDebounceTime = millis();\n", sensor.getName()));
			}
			w("\t\t\t\tcurrentState = " + transition.getNext().getName() + ";\n");
			w("\t\t\t\tbreak;\n");
			w("\t\t\t}\n");
			return;
		}
	}

	private static void collectSensors(Condition condition, Set<DigitalSensor> sensors) {
		if (condition instanceof SensorCondition) {
			sensors.add(((SensorCondition) condition).getSensor());
		} else if (condition instanceof BinaryCondition) {
			collectSensors(((BinaryCondition) condition).getLeft(), sensors);
			collectSensors(((BinaryCondition) condition).getRight(), sensors);
		} else if (condition instanceof NotCondition) {
			collectSensors(((NotCondition) condition).getCondition(), sensors);
		}
		// ThresholdCondition: analog sensors are not debounced
	}

	@Override
	public void visit(SensorCondition condition) {
		w(String.format("(digitalRead(%d) == %s)",
				condition.getSensor().getPin(), condition.getValue()));
	}

	@Override
	public void visit(BinaryCondition condition) {
		w("(");
		condition.getLeft().accept(this);
		w(" " + condition.getOperator().symbol + " ");
		condition.getRight().accept(this);
		w(")");
	}

	@Override
	public void visit(NotCondition condition) {
		w("!");
		condition.getCondition().accept(this);
	}

	@Override
	public void visit(ThresholdCondition condition) {
		// compares the converted value (raw * scale + offset) so the threshold is in physical units (e.g. °C)
		w(String.format("(%s %s %s)",
				analogValue(condition.getSensor()),
				condition.getComparator().symbol,
				String.valueOf(condition.getThreshold())));
	}

	// C expression of an analog sensor's converted value; String.valueOf keeps a '.' whatever the locale
	private static String analogValue(AnalogSensor sensor) {
		String raw = "analogRead(" + sensor.getPin() + ")";
		if (sensor.getScale() == 1.0 && sensor.getOffset() == 0.0) {
			return raw;
		}
		return "(" + raw + " * " + String.valueOf(sensor.getScale())
				+ " + " + String.valueOf(sensor.getOffset()) + ")";
	}

	@Override
	public void visit(TimeTransition transition) {
		if(context.get("pass") == PASS.ONE) {
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			int delayInMS = transition.getDelay();
			w(String.format("\t\t\tdelay(%d);\n", delayInMS));
			w("\t\t\t\tcurrentState = " + transition.getNext().getName() + ";\n");
			w("\t\t\t}\n");
			return;
		}
	}

	@Override
	public void visit(DigitalAction action) {
		if(context.get("pass") == PASS.ONE) {
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			w(String.format("\t\t\tdigitalWrite(%d,%s);\n",action.getActuator().getPin(),action.getValue()));
			if (displayedActuators.contains(action.getActuator())) {
				w(String.format("\t\t\t%sValue = %s;\n", action.getActuator().getName(), action.getValue()));
			}
			return;
		}
	}

	@Override
	public void visit(AnalogAction action) {
		if(context.get("pass") == PASS.ONE) {
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			// PWM: only pins 3, 5, 6, 9, 10, 11 of the Uno (not validated yet)
			Actuator actuator = action.getActuator();
			if (displayedActuators.contains(actuator)) {
				// remember the value first, so the LCD shows exactly what was written
				w(String.format("\t\t\t%sValue = ", actuator.getName()));
				action.getValue().accept(this);
				w(";\n");
				w(String.format("\t\t\tanalogWrite(%d,%sValue);\n", actuator.getPin(), actuator.getName()));
			} else {
				w(String.format("\t\t\tanalogWrite(%d,", actuator.getPin()));
				action.getValue().accept(this);
				w(");\n");
			}
			return;
		}
	}

	// Analog values are only visited from inside an AnalogAction: each one writes a C expression (0-255)

	@Override
	public void visit(ConstantValue value) {
		w(String.valueOf(value.getValue()));
	}

	@Override
	public void visit(SensorValue value) {
		// raw reading 0-1023 mapped to the PWM range 0-255 (scale / offset are not used here)
		w(String.format("analogRead(%d) / 4", value.getSensor().getPin()));
	}

	/*********
	 ** LCD **
	 *********/

	@Override
	public void visit(LCD lcd) {
		if(context.get("pass") == PASS.ONE) {
			StringBuilder pins = new StringBuilder();
			for (Integer pin : lcd.getBus().getLcdPins()) {
				pins.append(pins.length() == 0 ? "" : ", ").append(pin);
			}
			w("\n#include <LiquidCrystal.h>\n");
			w(String.format("LiquidCrystal %s(%s); // %s on %s\n", lcd.getName(), pins, lcd.getName(), lcd.getBus()));
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			w(String.format("  %s.begin(%d, %d); // %s [LCD]\n", lcd.getName(), lcd.getColumns(), lcd.getRows(), lcd.getName()));
			return;
		}
	}

	@Override
	public void visit(DisplayAction action) {
		if(context.get("pass") == PASS.ONE) {
			return;
		}
		if(context.get("pass") == PASS.TWO) {
			// no lcd.clear() (it flickers when repeated on every loop): the line is padded with spaces instead
			LCD lcd = action.getLcd();
			context.put("lcd", lcd.getName());
			w(String.format("\t\t\t%s.setCursor(0, %d);\n", lcd.getName(), action.getLine()));
			w("\t\t\t{\n");
			w("\t\t\t\tint printed = 0;\n");
			for (MessagePart part : action.getParts()) {
				part.accept(this);
			}
			w(String.format("\t\t\t\twhile (printed < %d) printed += %s.print(' ');\n", lcd.getColumns(), lcd.getName()));
			w("\t\t\t}\n");
			return;
		}
	}

	// Message parts are only visited from inside a DisplayAction: each one prints itself and counts its characters

	@Override
	public void visit(TextPart part) {
		String text = part.getText().replace("\\", "\\\\").replace("\"", "\\\"");
		w(String.format("\t\t\t\tprinted += %s.print(\"%s\");\n", context.get("lcd"), text));
	}

	@Override
	public void visit(BrickValuePart part) {
		w(String.format("\t\t\t\tprinted += %s.print(%s);\n", context.get("lcd"), displayedValue(part.getBrick())));
	}

	// C expression printed for a brick: ON / OFF for digital values, a whole number for analog ones
	private String displayedValue(SinglePinBrick brick) {
		if (brick instanceof DigitalSensor) {
			return String.format("digitalRead(%d) == HIGH ? \"ON\" : \"OFF\"", brick.getPin());
		}
		if (brick instanceof AnalogSensor) {
			return "(int) " + analogValue((AnalogSensor) brick);
		}
		Actuator actuator = (Actuator) brick;
		if (analogActuators.contains(actuator)) {
			return actuator.getName() + "Value";
		}
		return actuator.getName() + "Value == HIGH ? \"ON\" : \"OFF\"";
	}

}
