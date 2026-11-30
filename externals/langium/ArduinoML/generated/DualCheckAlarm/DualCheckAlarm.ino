// Wiring code generated from an ArduinoML model
// Application name: dualCheckAlarm

long debounce = 200;

enum STATE {off, on};
STATE currentState = off;

boolean buttonOneBounceGuard = false;
long buttonOneLastDebounceTime = 0;

boolean buttonTwoBounceGuard = false;
long buttonTwoLastDebounceTime = 0;

void setup(){
  pinMode(9, INPUT);  // buttonOne [Sensor]
  pinMode(8, INPUT);  // buttonTwo [Sensor]
  pinMode(11, OUTPUT); // buzzer [Actuator]
}

void loop() {
	switch(currentState){
		case off:
			digitalWrite(11,LOW);
			buttonOneBounceGuard = millis() - buttonOneLastDebounceTime > debounce;
			buttonTwoBounceGuard = millis() - buttonTwoLastDebounceTime > debounce;
			if( ((digitalRead(9) == HIGH) && (digitalRead(8) == HIGH)) && buttonOneBounceGuard && buttonTwoBounceGuard) {
				buttonOneLastDebounceTime = millis();
				buttonTwoLastDebounceTime = millis();
				currentState = on;
			}
		break;
		case on:
			digitalWrite(11,HIGH);
			buttonOneBounceGuard = millis() - buttonOneLastDebounceTime > debounce;
			buttonTwoBounceGuard = millis() - buttonTwoLastDebounceTime > debounce;
			if( ((digitalRead(9) == LOW) || (digitalRead(8) == LOW)) && buttonOneBounceGuard && buttonTwoBounceGuard) {
				buttonOneLastDebounceTime = millis();
				buttonTwoLastDebounceTime = millis();
				currentState = off;
			}
		break;
	}
}