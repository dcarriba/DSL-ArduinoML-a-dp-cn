analogSensor "light" onPin A1
sensor "button" onPin 8
actuator "led" pin 9

state "off" means led becomes low
state "dim" means led becomes 128
state "follow" means led becomes light

initial off

from off to dim when button becomes high
from dim to follow when button becomes high
from follow to off when button becomes high

export "Dimmer"
