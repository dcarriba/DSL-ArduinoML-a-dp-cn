package io.github.mosser.arduinoml.externals.antlr;

import io.github.mosser.arduinoml.externals.antlr.grammar.*;


import io.github.mosser.arduinoml.kernel.App;
import io.github.mosser.arduinoml.kernel.behavioral.Action;
import io.github.mosser.arduinoml.kernel.behavioral.BinaryCondition;
import io.github.mosser.arduinoml.kernel.behavioral.Condition;
import io.github.mosser.arduinoml.kernel.behavioral.LogicalOperator;
import io.github.mosser.arduinoml.kernel.behavioral.NotCondition;
import io.github.mosser.arduinoml.kernel.behavioral.SensorCondition;
import io.github.mosser.arduinoml.kernel.behavioral.SignalTransition;
import io.github.mosser.arduinoml.kernel.behavioral.State;
import io.github.mosser.arduinoml.kernel.behavioral.Transition;
import io.github.mosser.arduinoml.kernel.structural.Actuator;
import io.github.mosser.arduinoml.kernel.structural.SIGNAL;
import io.github.mosser.arduinoml.kernel.structural.Sensor;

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

    private Map<String, Sensor>   sensors   = new HashMap<>();
    private Map<String, Actuator> actuators = new HashMap<>();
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
        Sensor sensor = new Sensor();
        sensor.setName(ctx.location().id.getText());
        sensor.setPin(Integer.parseInt(ctx.location().port.getText()));
        this.theApp.getBricks().add(sensor);
        sensors.put(sensor.getName(), sensor);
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
    public void enterAction(ArduinomlParser.ActionContext ctx) {
        Action action = new Action();
        action.setActuator(actuators.get(ctx.receiver.getText()));
        action.setValue(SIGNAL.valueOf(ctx.value.getText()));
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
        ArduinomlParser.SensorConditionContext leaf = (ArduinomlParser.SensorConditionContext) ctx;
        return new SensorCondition(sensors.get(leaf.trigger.getText()), SIGNAL.valueOf(leaf.value.getText()));
    }

    @Override
    public void enterInitial(ArduinomlParser.InitialContext ctx) {
        this.theApp.setInitial(this.currentState);
    }

}

