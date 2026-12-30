// From testing/pitfall-1: two alternatives with the same tokens in another order.
grammar Modifiers;

unit: line+ EOF;

line: a Identifier Semi;

a
    : Kw_public Kw_static
    | Kw_static Kw_public
    ;

Semi: ';';
Kw_public: 'public';
Kw_static: 'static';
Identifier: [A-Za-z]+;
Whitespace: [ \t\r\n]+ -> skip;
