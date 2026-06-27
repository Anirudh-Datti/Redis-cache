# Java Redis Server

A small Redis-like server written in Java. It accepts TCP connections, parses a subset of RESP, dispatches commands through a registry, and stores data in memory.

## Current Features

- TCP server listening on port `6379`
- Fixed-size thread pool for handling multiple clients
- Finite state machine (FSM) parser for RESP arrays and bulk strings
- Basic command registry and command handler interface
- In-memory key-value storage
- Key expiry using `SET key value PX milliseconds`
- Basic transaction flow with `MULTI` and `EXEC`
- Manual test client for sending Redis-style commands

Supported commands include:

```text
PING
ECHO
SET
GET
INCR
MULTI
EXEC
```

## Project Structure

```text
src/main/java/
  Main.java                  Server entry point
  ClientHandler.java         Handles one connected client
  CommandHandler.java        Command handler interface
  CommandRegistry.java       Maps command names to handlers
  RedisCommands.java         Redis command implementations
  CacheManager.java          Shared in-memory cache state
  TestClient.java            Manual client for local testing

  parser/
    ConnectionHandler.java   Keeps parser state for one connection
    RespParser.java          Parses RESP bytes
    ParserContext.java       Parser state holder
```

## How To Run

Compile:

```sh
javac -d out src/main/java/*.java src/main/java/parser/*.java
```

Start the server:

```sh
java -cp out Main
```

Run the manual test client from another terminal:

```sh
java -cp out TestClient
```

## Example Commands

```text
PING
```

Returns:

```text
+PONG
```

```text
SET name Anirudh
GET name
```

Returns the stored value as a RESP bulk string.

```text
SET count 1
INCR count
```

Returns:

```text
:2
```

## Important Notes

This is a partial Redis implementation. Current limitations:

- No persistence to disk
- RESP parser supports only the parts needed by current commands
- `INCR` is not fully atomic under heavy concurrency yet
- Transaction isolation is basic
- Error handling and command validation are still minimal
