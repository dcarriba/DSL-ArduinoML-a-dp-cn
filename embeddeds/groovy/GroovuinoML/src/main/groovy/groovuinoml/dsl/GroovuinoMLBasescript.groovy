package main.groovy.groovuinoml.dsl

import io.github.mosser.arduinoml.kernel.behavioral.TimeUnit
import io.github.mosser.arduinoml.kernel.behavioral.Action
import io.github.mosser.arduinoml.kernel.behavioral.AnalogAction
import io.github.mosser.arduinoml.kernel.behavioral.BrickValuePart
import io.github.mosser.arduinoml.kernel.behavioral.ConstantValue
import io.github.mosser.arduinoml.kernel.behavioral.DisplayAction
import io.github.mosser.arduinoml.kernel.behavioral.DigitalAction
import io.github.mosser.arduinoml.kernel.behavioral.SensorValue
import io.github.mosser.arduinoml.kernel.behavioral.State
import io.github.mosser.arduinoml.kernel.behavioral.TextPart
import io.github.mosser.arduinoml.kernel.behavioral.BinaryCondition
import io.github.mosser.arduinoml.kernel.behavioral.Comparator
import io.github.mosser.arduinoml.kernel.behavioral.Condition
import io.github.mosser.arduinoml.kernel.behavioral.LogicalOperator
import io.github.mosser.arduinoml.kernel.behavioral.NotCondition
import io.github.mosser.arduinoml.kernel.behavioral.SensorCondition
import io.github.mosser.arduinoml.kernel.behavioral.SignalTransition
import io.github.mosser.arduinoml.kernel.behavioral.ThresholdCondition
import io.github.mosser.arduinoml.kernel.structural.Actuator
import io.github.mosser.arduinoml.kernel.structural.AnalogSensor
import io.github.mosser.arduinoml.kernel.structural.Bus
import io.github.mosser.arduinoml.kernel.structural.DigitalSensor
import io.github.mosser.arduinoml.kernel.structural.LCD
import io.github.mosser.arduinoml.kernel.structural.SinglePinBrick
import io.github.mosser.arduinoml.kernel.structural.SIGNAL

abstract class GroovuinoMLBasescript extends Script {
//	public static Number getDuration(Number number, TimeUnit unit) throws IOException {
//		return number * unit.inMillis;
//	}

	// sensor "name" pin n
	def sensor(String name) {
		[pin: { n -> ((GroovuinoMLBinding)this.getBinding()).getGroovuinoMLModel().createSensor(name, n) },
		onPin: { n -> ((GroovuinoMLBinding)this.getBinding()).getGroovuinoMLModel().createSensor(name, n)}]
	}

	def analogSensor(String name) {
		def bindPin = { n ->
			AnalogSensor sensor = ((GroovuinoMLBinding)this.getBinding()).getGroovuinoMLModel()
				.createAnalogSensor(name, n)
			[
				scale: { Number scale ->
					sensor.setScale(scale.doubleValue())
					[offset: { Number offset ->
						sensor.setOffset(offset.doubleValue())
					}]
				},
				offset: { Number offset -> sensor.setOffset(offset.doubleValue()) }
			]
		}
		[pin: bindPin, onPin: bindPin]
	}

	def lcd(String name) {
		[bus: { bus ->
			((GroovuinoMLBinding)this.getBinding()).getGroovuinoMLModel()
				.createLcd(name, bus instanceof String ?
					(Bus)((GroovuinoMLBinding)this.getBinding()).getVariable(bus) : (Bus)bus)
		}]
	}
	
	// actuator "name" pin n
	def actuator(String name) {
		[pin: { n -> ((GroovuinoMLBinding)this.getBinding()).getGroovuinoMLModel().createActuator(name, n) }]
	}
	
	// state "name" means actuator action [and actuator action]*n
	def state(String name) {
		List<Action> actions = new ArrayList<Action>()
		((GroovuinoMLBinding) this.getBinding()).getGroovuinoMLModel().createState(name, actions)
		def displayAction = { lcd, int line, Object... parts ->
			DisplayAction action = new DisplayAction()
			action.setLcd(lcd instanceof String ?
				(LCD)((GroovuinoMLBinding)this.getBinding()).getVariable(lcd) : (LCD)lcd)
			action.setLine(line)
			parts.each { part ->
				if (part instanceof String) {
					action.getParts().add(new TextPart(part))
				} else {
					action.getParts().add(new BrickValuePart((SinglePinBrick)part))
				}
			}
			actions.add(action)
		}
		def closure
		closure = { actuator ->
			def addDisplay = { int line, Object... parts ->
				displayAction(actuator, line, parts)
				[and: closure]
			}
			[
				becomes: { value ->
					def resolvedValue = value instanceof String ?
						((GroovuinoMLBinding)this.getBinding()).getVariable(value) : value
					Actuator resolvedActuator = actuator instanceof String ?
						(Actuator)((GroovuinoMLBinding)this.getBinding()).getVariable(actuator) :
						(Actuator)actuator
					if (resolvedValue instanceof SIGNAL) {
						DigitalAction action = new DigitalAction()
						action.setActuator(resolvedActuator)
						action.setValue((SIGNAL)resolvedValue)
						actions.add(action)
					} else {
						AnalogAction action = new AnalogAction()
						action.setActuator(resolvedActuator)
						if (resolvedValue instanceof Number) {
							action.setValue(new ConstantValue(((Number)resolvedValue).intValue()))
						} else {
							action.setValue(new SensorValue((AnalogSensor)resolvedValue))
						}
						actions.add(action)
					}
					[and: closure]
				},
				displays: { Object... parts -> addDisplay(0, parts) },
				line: { int line -> [displays: { Object... parts -> addDisplay(line, parts) }] }
			]
		}
		[means: closure]
	}
	
	// initial state
	def initial(state) {
		((GroovuinoMLBinding) this.getBinding()).getGroovuinoMLModel().setInitialState(state instanceof String ? (State)((GroovuinoMLBinding)this.getBinding()).getVariable(state) : (State)state)
	}

	def not(sensor) {
		[negatedSensor: sensor]
	}

	private DigitalSensor resolveSensor(sensor) {
		sensor instanceof String ?
			(DigitalSensor)((GroovuinoMLBinding)this.getBinding()).getVariable(sensor) :
			(DigitalSensor)sensor
	}

	private SIGNAL resolveSignal(signal) {
		signal instanceof String ? (SIGNAL)((GroovuinoMLBinding)this.getBinding()).getVariable(signal) : (SIGNAL)signal
	}

	Condition sensorCondition(sensorExpression, signal) {
		boolean negated = sensorExpression instanceof Map && sensorExpression.containsKey("negatedSensor")
		def sensor = negated ? sensorExpression.negatedSensor : sensorExpression
		Condition condition = new SensorCondition(resolveSensor(sensor), resolveSignal(signal))
		negated ? new NotCondition(condition) : condition
	}

	Condition thresholdCondition(sensor, Comparator comparator, Number threshold) {
		AnalogSensor analogSensor = sensor instanceof String ?
			(AnalogSensor)((GroovuinoMLBinding)this.getBinding()).getVariable(sensor) :
			(AnalogSensor)sensor
		new ThresholdCondition(analogSensor, comparator, threshold.doubleValue())
	}
	
	// from state1 to state2 when sensor condition [and/or sensor condition]*
	def from(state1) {
		[to: { state2 -> 
			State fromState = state1 instanceof String ?
				(State)((GroovuinoMLBinding)this.getBinding()).getVariable(state1) : (State)state1
			State toState = state2 instanceof String ?
				(State)((GroovuinoMLBinding)this.getBinding()).getVariable(state2) : (State)state2
			// one "from ... to ..." statement = one transition: created on the first "when",
			// then each chained "and"/"or" only replaces its condition (a state may have several transitions)
			SignalTransition transition = null
			def conditions
			def operators
			conditions = { List<List<Condition>> groups ->
				Condition condition
				groups.each { group ->
					Condition conjunction = group[0]
					group.drop(1).each { next ->
						conjunction = new BinaryCondition(conjunction, LogicalOperator.AND, next)
					}
					condition = condition == null ? conjunction :
						new BinaryCondition(condition, LogicalOperator.OR, conjunction)
				}
				if (transition == null) {
					transition = ((GroovuinoMLBinding)this.getBinding()).getGroovuinoMLModel().createTransition(
						fromState, toState, condition)
				} else {
					transition.setCondition(condition)
				}
				return [
					and: { sensor -> operators(sensor, groups, false) },
					or: { sensor -> operators(sensor, groups, true) }
				]
			}
			operators = { sensor, List<List<Condition>> groups, boolean alternative ->
				def appendCondition = { Condition condition ->
					if (alternative) {
						groups.add([condition])
					} else {
						groups[groups.size() - 1].add(condition)
					}
					conditions(groups)
				}
				[
					becomes: { signal -> appendCondition(sensorCondition(sensor, signal)) },
					isAbove: { threshold -> appendCondition(thresholdCondition(sensor, Comparator.GT, threshold)) },
					isAtLeast: { threshold -> appendCondition(thresholdCondition(sensor, Comparator.GE, threshold)) },
					isBelow: { threshold -> appendCondition(thresholdCondition(sensor, Comparator.LT, threshold)) },
					isAtMost: { threshold -> appendCondition(thresholdCondition(sensor, Comparator.LE, threshold)) },
					isEqualTo: { threshold -> appendCondition(thresholdCondition(sensor, Comparator.EQ, threshold)) },
					isNot: { threshold -> appendCondition(thresholdCondition(sensor, Comparator.NE, threshold)) },
					and: { nextSensor -> operators(nextSensor, groups, false) },
					or: { nextSensor -> operators(nextSensor, groups, true) }
				]
			}
			[when: { sensor ->
				operators(sensor, [[]], false)
			},
			after: { delay ->
				((GroovuinoMLBinding) this.getBinding()).getGroovuinoMLModel().createTransition(
						fromState,
						toState,
						delay)
			}]
		}]
	}
	
	// export name
	def export(String name) {
		println(((GroovuinoMLBinding) this.getBinding()).getGroovuinoMLModel().generateCode(name).toString())
	}
	
	// disable run method while running
	int count = 0
	abstract void scriptBody()
	def run() {
		if(count == 0) {
			count++
			scriptBody()
		} else {
			println "Run method is disabled"
		}
	}
}
