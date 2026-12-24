# Doroi

A small programming language with Python-style syntax, written in Kotlin. Its goal is to make coding easier and to build apps.

## Example (`hello.drx`)

```
name = "Darshan"
say "Hello " + name

age = 10
say age + 5
```

## What works now

- Variables
- `say` to print
- `+` to add numbers or join text
- `#` comments
- Error messages with line numbers

## Run it

```
kotlinc Doroi.kt -include-runtime -d doroi.jar
java -jar doroi.jar hello.drx
```
