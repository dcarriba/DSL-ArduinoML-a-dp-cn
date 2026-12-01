grammar Arduinoml;


/******************
 ** Parser rules **
 ******************/

root            :   declaration bricks states EOF;

declaration     :   'application' name=IDENTIFIER;

bricks          :   (sensor|analogSensor|actuator|lcd)+;
    sensor      :   'sensor'   location ;
    actuator    :   'actuator' location ;
    location    :   id=IDENTIFIER ':' port=INTEGER;
    analogSensor:   'analog' 'sensor' id=IDENTIFIER ':' pin=ANALOG_PIN
                    ('scale' scale=numericValue 'offset' offset=numericValue)?;
    lcd         :   'lcd' id=IDENTIFIER ':' bus=BUS;
    numericValue:   INTEGER | DECIMAL;

states          :   state+;
    state       :   initial? name=stateName '{'  action+ transition+ '}';
    stateName   :   IDENTIFIER | 'on';
    action      :   receiver=IDENTIFIER '<=' value=SIGNAL                # digitalWrite
                |   receiver=IDENTIFIER '<=' value=INTEGER               # analogConstantWrite
                |   receiver=IDENTIFIER '<=' sensorName=IDENTIFIER       # analogSensorWrite
                |   lcdName=IDENTIFIER 'displays' lineBefore=displayLine?
                    content=message lineAfter=displayLine?                # lcdDisplay
                ;
    displayLine :   'on' 'line' line=INTEGER;
    message     :   messagePart ('+' messagePart)*;
    messagePart :   STRING | IDENTIFIER;
    transition  :   condition '=>' next=stateName ;
    initial     :   '->';

condition       :   '(' condition ')'                       # parenCondition
                |   'not' condition                         # notCondition
                |   left=condition 'and' right=condition    # andCondition
                |   left=condition 'or'  right=condition    # orCondition
                |   trigger=IDENTIFIER 'is' value=SIGNAL    # sensorCondition
                |   sensorName=IDENTIFIER operator=comparisonOperator threshold=numericValue
                                                            # thresholdCondition
                ;
    comparisonOperator
                :   '<' | '<=' | '>' | '>=' | '==' | '!=';

/*****************
 ** Lexer rules **
 *****************/

DECIMAL         :   [0-9]+ '.' [0-9]+;
INTEGER         :   [0-9]+;
ANALOG_PIN      :   'A' [0-5];
BUS             :   'BUS' [1-3];
STRING          :   '"' ~["\r\n]* '"';
IDENTIFIER      :   LOWERCASE (LOWERCASE|UPPERCASE)+;
SIGNAL          :   'HIGH' | 'LOW';

/*************
 ** Helpers **
 *************/

fragment LOWERCASE  : [a-z];                                 // abstract rule, does not really exists
fragment UPPERCASE  : [A-Z];
NEWLINE             : ('\r'? '\n' | '\r')+      -> skip;
WS                  : ((' ' | '\t')+)           -> skip;     // who cares about whitespaces?
COMMENT             : '#' ~( '\r' | '\n' )*     -> skip;     // Single line comments, starting with a #
