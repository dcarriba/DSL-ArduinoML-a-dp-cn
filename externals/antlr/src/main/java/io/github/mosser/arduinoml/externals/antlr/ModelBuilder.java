package io.github.mosser.arduinoml.externals.antlr;

import io.github.mosser.arduinoml.externals.antlr.grammar.*;


import io.github.mosser.arduinoml.kernel.App;
import io.github.mosser.arduinoml.kernel.behavioral.DigitalAction;
import io.github.mosser.arduinoml.kernel.behavioral.BinaryCondition;
import io.github.mosser.arduinoml.kernel.behavioral.AnalogAction;
import io.github.mosser.arduinoml.kernel.behavioral.BrickValuePart;
import io.github.mosser.arduinoml.kernel.behavioral.Condition;
import io.github.mosser.arduinoml.kernel.behavioral.Comparator;
import io.github.mosser.arduinoml.kernel.behavioral.ConstantValue;
import io.github.mosser.arduinoml.kernel.behavioral.DisplayAction;
import io.github.mosser.arduinoml.kernel.behavioral.MessagePart;
import io.github.mosser.arduinoml.kernel.behavioral.LogicalOperator;
import io.github.mosser.arduinoml.kernel.behavioral.NotCondition;
import io.github.mosser.arduinoml.kernel.behavioral.SensorValue;
import io.github.mosser.arduinoml.kernel.behavioral.SensorCondition;
import io.github.mosser.arduinoml.kernel.behavioral.SignalTransition;
import io.github.mosser.arduinoml.kernel.behavioral.State;
import io.github.mosser.arduinoml.kernel.behavioral.TextPart;
import io.github.mosser.arduinoml.kernel.behavioral.ThresholdCondition;
import io.github.mosser.arduinoml.kernel.behavioral.Transition;
import io.github.mosser.arduinoml.kernel.structural.Actuator;
import io.github.mosser.arduinoml.kernel.structural.AnalogSensor;
import io.github.mosser.arduinoml.kernel.structural.Bus;
import io.github.mosser.arduinoml.kernel.structural.SIGNAL;
import io.github.mosser.arduinoml.kernel.structural.DigitalSensor;
import io.github.mosser.arduinoml.kernel.structural.LCD;
import io.github.mosser.arduinoml.kernel.structural.SinglePinBrick;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModelBuilder extends ArduinomlBaseListener {

    /********************
     ** Business Logic **
     ********************/

    private App theApp = null;
    private boolean built = false;

    public App retrieve() {
        if (built) { return theApp; }
        throw new RuntimeException("Cannot retrieve a model that was not created!");
    }

    /*******************
     ** Symbol tables **
     *******************/

    private Map<String, DigitalSensor> digitalSensors = new HashMap<>();
    private Map<String, AnalogSensor> analogSensors = new HashMap<>();
    private Map<String, Actuator> actuators = new HashMap<>();
    private Map<String, LCD> lcds = new HashMap<>();
    private Map<String, State>    states  = new HashMap<>();
    private List<Binding>         bindings  = new ArrayList<>(); // in declaration order (= priority)

    private class Binding { // used to support state resolution for transitions
        State from; // a state can now have several transitions
        String to; // name of the next state, as its instance might not have been compiled yet
        Condition condition;
    }

    private State currentState = null;

    /**************************
     ** Listening mechanisms **
     **************************/

    @Override
    public void enterRoot(ArduinomlParser.RootContext ctx) {
        built = false;
        theApp = new App();
    }

    @Override public void exitRoot(ArduinomlParser.RootContext ctx) {
        // Resolving states in transitions
        bindings.forEach(binding ->  {
            SignalTransition t = new SignalTransition();
            t.setCondition(binding.condition);
            t.setNext(states.get(binding.to));
            binding.from.getTransitions().add(t);
        });
        this.built = true;
    }

    @Override
    public void enterDeclaration(ArduinomlParser.DeclarationContext ctx) {
        theApp.setName(ctx.name.getText());
    }

    @Override
    public void enterSensor(ArduinomlParser.SensorContext ctx) {
        DigitalSensor sensor = new DigitalSensor();
        sensor.setName(ctx.location().id.getText());
        sensor.setPin(Integer.parseInt(ctx.location().port.getText()));
        this.theApp.getBricks().add(sensor);
        digitalSensors.put(sensor.getName(), sensor);
    }

    @Override
    public void enterActuator(ArduinomlParser.ActuatorContext ctx) {
        Actuator actuator = new Actuator();
        actuator.setName(ctx.location().id.getText());
        actuator.setPin(Integer.parseInt(ctx.location().port.getText()));
        this.theApp.getBricks().add(actuator);
        actuators.put(actuator.getName(), actuator);
    }

    @Override
    public void enterAnalogSensor(ArduinomlParser.AnalogSensorContext ctx) {
        AnalogSensor sensor = new AnalogSensor();
        sensor.setName(ctx.id.getText());
        sensor.setPin(14 + Integer.parseInt(ctx.pin.getText().substring(1)));
        if (ctx.scale != null) {
            sensor.setScale(Double.parseDouble(ctx.scale.getText()));
            sensor.setOffset(Double.parseDouble(ctx.offset.getText()));
        }
        this.theApp.getBricks().add(sensor);
        analogSensors.put(sensor.getName(), sensor);
    }

    @Override
    public void enterLcd(ArduinomlParser.LcdContext ctx) {
        LCD lcd = new LCD();
        lcd.setName(ctx.id.getText());
        lcd.setBus(Bus.valueOf(ctx.bus.getText()));
        this.theApp.getBricks().add(lcd);
        lcds.put(lcd.getName(), lcd);
    }

    @Override
    public void enterState(ArduinomlParser.StateContext ctx) {
        State local = new State();
        local.setName(ctx.name.getText());
        this.currentState = local;
        this.states.put(local.getName(), local);
    }

    @Override
    public void exitState(ArduinomlParser.StateContext ctx) {
        this.theApp.getStates().add(this.currentState);
        this.currentState = null;
    }

    @Override
    public void enterDigitalWrite(ArduinomlParser.DigitalWriteContext ctx) {
        DigitalAction action = new DigitalAction();
        action.setActuator(actuators.get(ctx.receiver.getText()));
        action.setValue(SIGNAL.valueOf(ctx.value.getText()));
        currentState.getActions().add(action);
    }

    @Override
    public void enterAnalogConstantWrite(ArduinomlParser.AnalogConstantWriteContext ctx) {
        AnalogAction action = new AnalogAction();
        action.setActuator(actuators.get(ctx.receiver.getText()));
        action.setValue(new ConstantValue(Integer.parseInt(ctx.value.getText())));
        currentState.getActions().add(action);
    }

    @Override
    public void enterAnalogSensorWrite(ArduinomlParser.AnalogSensorWriteContext ctx) {
        AnalogAction action = new AnalogAction();
        action.setActuator(actuators.get(ctx.receiver.getText()));
        action.setValue(new SensorValue(analogSensors.get(ctx.sensorName.getText())));
        currentState.getActions().add(action);
    }

    @Override
    public void enterLcdDisplay(ArduinomlParser.LcdDisplayContext ctx) {
        DisplayAction action = new DisplayAction();
        action.setLcd(lcds.get(ctx.lcdName.getText()));
        if (ctx.lineBefore != null) {
            action.setLine(Integer.parseInt(ctx.lineBefore.line.getText()));
        } else if (ctx.lineAfter != null) {
            action.setLine(Integer.parseInt(ctx.lineAfter.line.getText()));
        }
        for (ArduinomlParser.MessagePartContext part : ctx.content.messagePart()) {
            if (part.STRING() != null) {
                String text = part.STRING().getText();
                action.getParts().add(new TextPart(text.substring(1, text.length() - 1)));
            } else {
                String name = part.IDENTIFIER().getText();
                SinglePinBrick brick = digitalSensors.get(name);
                if (brick == null) {
                    brick = analogSensors.get(name);
                }
                if (brick == null) {
                    brick = actuators.get(name);
                }
                MessagePart valuePart = new BrickValuePart(brick);
                action.getParts().add(valuePart);
            }
        }
        currentState.getActions().add(action);
    }

    @Override
    public void enterTransition(ArduinomlParser.TransitionContext ctx) {
        // Creating a placeholder as the next state might not have been compiled yet.
        Binding toBeResolvedLater = new Binding();
        toBeResolvedLater.from    = currentState;
        toBeResolvedLater.to      = ctx.next.getText();
        toBeResolvedLater.condition = toCondition(ctx.condition());
        bindings.add(toBeResolvedLater);
    }

    // Mirrors the parse tree (which already encodes precedence and parentheses) as a kernel condition tree.
    // Sensors are declared before states, so they can be resolved right away.
    private Condition toCondition(ArduinomlParser.ConditionContext ctx) {
        if (ctx instanceof ArduinomlParser.ParenConditionContext) {
            return toCondition(((ArduinomlParser.ParenConditionContext) ctx).condition());
        }
        if (ctx instanceof ArduinomlParser.NotConditionContext) {
            return new NotCondition(toCondition(((ArduinomlParser.NotConditionContext) ctx).condition()));
        }
        if (ctx instanceof ArduinomlParser.AndConditionContext) {
            ArduinomlParser.AndConditionContext and = (ArduinomlParser.AndConditionContext) ctx;
            return new BinaryCondition(toCondition(and.left), LogicalOperator.AND, toCondition(and.right));
        }
        if (ctx instanceof ArduinomlParser.OrConditionContext) {
            ArduinomlParser.OrConditionContext or = (ArduinomlParser.OrConditionContext) ctx;
            return new BinaryCondition(toCondition(or.left), LogicalOperator.OR, toCondition(or.right));
        }
        if (ctx instanceof ArduinomlParser.ThresholdConditionContext) {
            ArduinomlParser.ThresholdConditionContext threshold =
                    (ArduinomlParser.ThresholdConditionContext) ctx;
            return new ThresholdCondition(
                    analogSensors.get(threshold.sensorName.getText()),
                    toComparator(threshold.operator.getText()),
                    Double.parseDouble(threshold.threshold.getText()));
        }
        ArduinomlParser.SensorConditionContext leaf = (ArduinomlParser.SensorConditionContext) ctx;
        return new SensorCondition(digitalSensors.get(leaf.trigger.getText()), SIGNAL.valueOf(leaf.value.getText()));
    }

    private Comparator toComparator(String operator) {
        switch (operator) {
            case "<":
                return Comparator.LT;
            case "<=":
                return Comparator.LE;
            case ">":
                return Comparator.GT;
            case ">=":
                return Comparator.GE;
            case "==":
                return Comparator.EQ;
            case "!=":
                return Comparator.NE;
            default:
                throw new IllegalArgumentException("Unsupported comparator: " + operator);
        }
    }

    @Override
    public void enterInitial(ArduinomlParser.InitialContext ctx) {
        this.theApp.setInitial(this.currentState);
    }

}

