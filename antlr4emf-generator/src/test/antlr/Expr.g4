// Left recursion with operators: ANTLR rewrites the rule into a loop over precedence levels.
grammar Expr;

start: e EOF;

e
    : e '*' e
    | e '+' e
    | '-' e
    | INT
    ;

INT: [0-9]+;
Whitespace: [ \t\r\n]+ -> skip;
