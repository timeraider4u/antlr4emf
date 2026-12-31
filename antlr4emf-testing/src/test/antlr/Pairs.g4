// A tiny language for the tests of antlr4emf-testing: "a = 1, b = 2".
grammar Pairs;

list  : pair (',' pair)* EOF ;
pair  : KEY '=' VALUE ;

KEY   : [a-z]+ ;
VALUE : [0-9]+ ;
WS    : [ \t\r\n]+ -> channel(HIDDEN) ;
