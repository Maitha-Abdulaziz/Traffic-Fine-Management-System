# Traffic-Fine-Management-System

Java console client and multithreaded server with an embedded H2 database.

Use JDK 21. Download [H2 2.3.232](https://repo.maven.apache.org/maven2/com/h2database/h2/2.3.232/h2-2.3.232.jar) and save it as `h2.jar` beside setup.sql. Run these commands in the project folder.

| Operation | Windows PowerShell | macOS or Linux |
|---|---|---|
| Compile | .\run.bat build | sh run.sh build |
| Create and seed once | .\run.bat Database | sh run.sh Database |
| Start server and leave running | .\run.bat Server | sh run.sh Server |
| Second terminal in same folder | .\run.bat Client | sh run.sh Client |
| Run tests with server active | .\run.bat Checks | sh run.sh Checks |
| Standalone collection menu | .\run.bat Menu | sh run.sh Menu |

Enter L104 and then V03. Expect 6 points, High Risk and OMR 30.000.
Each Client invocation handles one accepted pair. Stop Server with Ctrl+C.
The server listens only on loopback port 5050. Start a single server.
The menu stores temporary pairs such as L101 V02 and checks syntax only.
All records and fines are fictional coursework examples. Assessments leave the stored violation count unchanged.
