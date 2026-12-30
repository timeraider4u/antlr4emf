// A repeated group with two alternatives that start alike.
grammar Groups;

unit: ((b c) | (b d))+ EOF;

b: 'b';
c: 'c';
d: 'd';

Whitespace: [ \t\r\n]+ -> skip;
