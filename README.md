# WoWTranslator

Una pequeña herramienta de consola en Java para "hablar" con la facción
contraria en World of Warcraft.

En WoW, cuando un jugador de la Horda escribe en el chat, los jugadores de la
Alianza no ven el texto real: cada palabra se sustituye por una palabra en
orco (y al revés, la Horda ve los mensajes de la Alianza en lengua común). La
sustitución es determinista, así que la misma palabra escrita siempre produce
la misma palabra "traducida".

WoWTranslator responde a la pregunta: **"¿qué tengo que escribir para que la
otra facción lea _esto_?"** Le das una frase en español y te dice qué escribir
para que alguien de la facción contraria la lea más o menos bien, juntando las
palabras en orco (o en lengua común) que más se parecen. Por ejemplo, si juegas
con la Horda y escribes `ab c d f`, un jugador de la Alianza lee `ha o l a`.

## Cómo funciona

Los diccionarios (`res/HtoA.db` y `res/AtoH.db`) se generaron a partir de
logs del chat (`res/*.txt`): un personaje escribió una larga lista de cadenas
generadas (`a`, `b`, ..., `aa`, `ab`, ...) y un personaje de la otra facción
registró lo que leía. Cada par *(palabra leída, palabra escrita)* se guarda en
un `HashMap<String, String>` serializado.

Para traducir una palabra, el programa:

1. Busca la palabra exacta en el diccionario.
2. Si no la encuentra, prueba todas las formas de dividirla en trozos que
   estén todos en el diccionario (p. ej. `zugkaz` → `zug kaz`).
3. Si tampoco funciona, prueba palabras "parecidas" (con una letra de menos o
   de más, o cambiando `c`↔`k` y `b`↔`v`) y muestra esos resultados marcados
   con `[-]`.

Cada frase se traduce en los dos sentidos:

- **Horde to alliance**: lo que tiene que escribir un jugador de la Horda para
  que uno de la Alianza lea el texto introducido.
- **Alliance to Horde**: lo que tiene que escribir un jugador de la Alianza
  para que uno de la Horda lea el texto introducido.

## Compilar y ejecutar

Hace falta un JDK (cualquier versión desde Java 5).

```sh
mkdir -p bin
javac -d bin src/*.java
cp res/*.db bin/        # los .db tienen que estar junto a los .class
java -cp bin Main
```

Escribe una frase y pulsa Intro. Escribe `exit` para salir.

## Ejemplo

```
Loading dictionaries...
Done! 

Sentence to translate (or exit):  hola

Horde to alliance translation: 
	[-] hola: c d f  --> o l a 
	[-] hola: ab c d f  --> ha o l a 
	[-] hola: c d f  --> o l a 
	[-] hola: ab c d f  --> ha o l a 
Alliance to Horde translation: 
	No translation founded for hola :(
Sentence to translate (or exit):  vete a la lucha

Horde to alliance translation: 
	No translation founded for vete :(
	a: f  --> a 
	la: d f  --> l a 
	[-] lucha: d abw ab  --> l nuk ha 
	[-] lucha: d aam ab  --> l ruk ha 
Alliance to Horde translation: 
	[-] vete: am b  --> ve e 
	[-] vete: am ba b  --> ve ti e 
	[-] vete: am b  --> ve e 
	[-] vete: am ba b  --> ve ti e 
	[-] a: ca  --> va 
	[-] a: ca  --> va 
	No translation founded for la :(
	No translation founded for lucha :(
Sentence to translate (or exit):  exit
```

Cada línea se lee como `palabra: lo que hay que escribir --> lo que leerá la
otra facción`. Así:

- Si juegas con la Horda y escribes `ab c d f`, los jugadores de la Alianza
  leen `ha o l a`, que suena casi como "hola".
- Si juegas con la Horda y escribes `f d f d abw ab`, la Alianza lee
  `a l a l nuk ha`, que se parece a "a la lucha".
- Si juegas con la Alianza y escribes `am ba b`, la Horda lee `ve ti e`, que
  se parece a "vete".

Las líneas marcadas con `[-]` son aproximaciones: la palabra exacta no se
puede formar, así que se sugiere la combinación más parecida que sí existe.

## Regenerar los diccionarios

`Main.createDictionaries(...)` (ahora mismo sin usar) vuelve a generar los
ficheros `.db` a partir de cuatro logs del chat: lo que escribió el personaje
de la Horda, lo que leyó el de la Alianza, y lo mismo en el sentido contrario.
Los logs usados para los diccionarios incluidos están en `res/`. Proceden de
un cliente en español, por eso aparecen entradas como `Ausente` o `Cancelar.`
en los diccionarios.
