package io.github.mosser.arduinoml.kernel.behavioral;

import io.github.mosser.arduinoml.kernel.generator.Visitable;
import io.github.mosser.arduinoml.kernel.generator.Visitor;

/**
 * A piece of an LCD message: constant text or a brick's current value.
 */
public abstract class MessagePart implements Visitable {

	@Override
	public abstract void accept(Visitor visitor);
}
