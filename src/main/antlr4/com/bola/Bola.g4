grammar Bola;

// Gramática del lenguaje BOLA para diseño de niveles de videojuegos

// --- Reglas sintácticas ---

programa
    : nivel+ EOF
    ;

nivel
    : NIVEL CADENA_LIT bloque
    ;

bloque
    : ABRE_BLOQUE sentencia* CIERRA_BLOQUE
    ;

sentencia
    : declaracion
    | asignacion
    | salida
    | decision
    | repeticion
    | repeticionPosterior
    | escenario
    | obstaculo
    | recompensa
    | evento
    ;

// Declaración y tipos
declaracion
    : tipo ID (ASIGN expresion)? FIN
    ;

tipo
    : ENT
    | DEC
    | CAD
    ;

// Asignación y salida
asignacion
    : ID ASIGN expresion FIN
    ;

salida
    : SALIDA expresion (COMA expresion)* FIN
    ;

// Elementos de videojuego
escenario
    : ESCENARIO CADENA_LIT FIN
    ;

obstaculo
    : OBSTACULO CADENA_LIT EN coordenada FIN
    ;

recompensa
    : RECOMPENSA CADENA_LIT EN coordenada FIN
    ;

coordenada
    : ABRE_LISTA expresion COMA expresion CIERRA_LISTA
    ;

evento
    : EVENTO CADENA_LIT CUANDO expresion bloque
    ;

// Estructuras de control
decision
    : expresion SI bloque (expresion SINO_SI bloque)+ SINO bloque
    ;

repeticion
    : expresion REPITE bloque
    ;

repeticionPosterior
    : REPITE_POST bloque expresion REPITE FIN
    ;

// Expresiones con precedencia
expresion
    : ABRE_PAREN expresion CIERRA_PAREN                                    # ExprAgrupacion
    | <assoc=right> expresion POTENCIA expresion                           # ExprPotencia
    | op=(MENOS | NO) expresion                                            # ExprUnaria
    | expresion op=(POR | ENTRE) expresion                                 # ExprMulDiv
    | expresion op=(MAS | MENOS) expresion                                 # ExprSumaResta
    | expresion op=(MENOR_IGUAL | MAYOR_IGUAL | MENOR | MAYOR) expresion  # ExprComparacion
    | expresion op=(IGUAL | DIFERENTE) expresion                           # ExprIgualdad
    | expresion Y expresion                                                # ExprConjuncion
    | expresion O expresion                                                # ExprDisyuncion
    | literal                                                              # ExprLiteral
    | ID                                                                   # ExprIdentificador
    ;

literal
    : DECIMAL_LIT
    | ENTERO_LIT
    | CADENA_LIT
    ;

// --- Reglas léxicas ---

// Palabras reservadas
NIVEL       : 'nivel' ;
ESCENARIO   : 'escenario' ;
OBSTACULO   : 'obstaculo' ;
RECOMPENSA  : 'recompensa' ;
EVENTO      : 'evento' ;
CUANDO      : 'cuando' ;
EN          : 'en' ;

ENT         : 'ent' ;
DEC         : 'dec' ;
CAD         : 'cad' ;

// Delimitadores propios
ABRE_PAREN    : 'Xx' ;
CIERRA_PAREN  : 'xX' ;
ABRE_BLOQUE   : '_|' ;
CIERRA_BLOQUE : '|_' ;
ABRE_LISTA    : '-|' ;
CIERRA_LISTA  : '|-' ;
FIN           : ':D' | ';D' ;

// Operadores de control y flujo
ASIGN       : '->' | '=' ;
SALIDA      : '<<' ;
SINO_SI     : '??' ;
SINO        : '?!' ;
SI          : '?' ;
REPITE_POST : '!~' ;
REPITE      : '~' ;

// Operadores lógicos y relacionales
Y           : '&&' ;
O           : '||' ;
NO          : '!' ;
MENOR_IGUAL : '<=' ;
MAYOR_IGUAL : '>=' ;
IGUAL       : '==' ;
DIFERENTE   : '!=' ;
MENOR       : '<' ;
MAYOR       : '>' ;

// Operadores aritméticos
POTENCIA    : '^' ;
POR         : '*' ;
ENTRE       : '/' ;
MAS         : '+' ;
MENOS       : '-' ;
COMA        : ',' ;

// Literales e identificadores
DECIMAL_LIT    : DIGITO+ '.' DIGITO+ ;
ENTERO_LIT     : DIGITO+ ;
CADENA_LIT     : '"' ( '\\' [nrt"\\] | ~["\\\r\n] )* '"' ;
ID             : LETRA (LETRA | DIGITO)* ;

fragment LETRA : [a-zA-Z] ;
fragment DIGITO: [0-9] ;

// Espacios y comentarios
COMENTARIO_LINEA  : '//' ~[\r\n]* -> skip ;
COMENTARIO_BLOQUE : '/*' .*? '*/' -> skip ;
ESPACIOS          : [ \t\r\n]+ -> skip ;
