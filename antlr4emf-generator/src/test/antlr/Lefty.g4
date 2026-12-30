// From testing/example-left-recursion-2: a left-recursive list.
grammar Lefty;

start: lefty EOF;

lefty
    : something
    | lefty something
    ;

something: Identifier;

Identifier: [A-Z]+;
Whitespace: [ \t\r\n]+ -> skip;
