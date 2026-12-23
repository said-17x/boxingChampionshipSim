# boxingChampionshipSim

A client and server for managing boxing championships, in Java Swing and sockets. The interface is in Portuguese.

- Register fighters, clubs, championships and referees from the client
- The server saves them to text files and lists them
- Live chat between every open client and the server

## Run

You need a Java JDK, version 17 or newer. There is nothing else to install.

```
javac -encoding UTF-8 -d bin src/*.java test/*.java
```

Start the server and click **Iniciar Servidor**:

```
java -cp bin ServidorGUI
```

Then open one or more clients in other terminals:

```
java -cp bin GestaoBoxeSwing
```

They connect to port 1234 on the same computer. To use another computer, change `SERVIDOR` in `src/Protocolo.java`.

In Eclipse: File > Import > Existing Projects into Workspace, then run `ServidorGUI` and `GestaoBoxeSwing`.

## Tests

```
java -cp bin ServidorTest
```

## Code

| File | What it does |
| --- | --- |
| `Servidor` | Receives and saves records, passes chat messages on |
| `Cliente` | Sends records and holds the chat connection |
| `Protocolo` | The address, the port and which classes may be received |
| `Jogador`, `Clube`, `Campeonato`, `Arbitro` | The data |
| `ServidorGUI`, `GestaoBoxeSwing` | The windows |

This is a student project. There is no login and nothing is encrypted, so keep it on a network you trust.
