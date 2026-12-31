# For All Folders

## About

Java command-line tool that runs a command in each subfolder of the current folder, and optionally in all lower subfolders.

## Context

The tool is one Java class, `src/for_all_folders/App.java`. It uses GNU getopt to read the options and log4j to write the output. The project is an Eclipse plug-in project, but you do not need Eclipse to compile or run the tool.

## Options

| Option | Function |
|---|---|
| `-c "command"` | The command to run. This option is necessary. |
| `-b` | Also run the command in the current folder. |
| `-r` | Also run the command in all lower subfolders. |
| `-?` | Show the usage. |

The tool runs the command in each subfolder of the current folder. It writes each line of the command output to the console. It also writes the lines to the log file `~/for_all_folders.log`.

## Compile and run

You must have a Java Development Kit (JDK), version 7 or later. These steps were tested on macOS 26.7 with OpenJDK 17.0.6, reload4j 1.2.27 and java-getopt 1.0.13.

1. Clone the repository:

   ```
   git clone https://github.com/mckelvym/for-all-folders.git
   cd for-all-folders
   ```

2. Download the latest releases of reload4j and java-getopt from Maven Central. reload4j is a drop-in replacement for log4j 1.2.17 that has security fixes. The original project used log4j 1.2.17 and gnu.getopt 1.0.14.

   ```
   mkdir -p lib
   M=https://repo1.maven.org/maven2
   R=$(curl -s $M/ch/qos/reload4j/reload4j/maven-metadata.xml | sed -n 's:.*<release>\(.*\)</release>.*:\1:p')
   G=$(curl -s $M/gnu/getopt/java-getopt/maven-metadata.xml | sed -n 's:.*<release>\(.*\)</release>.*:\1:p')
   curl -o lib/reload4j.jar $M/ch/qos/reload4j/reload4j/$R/reload4j-$R.jar
   curl -o lib/java-getopt.jar $M/gnu/getopt/java-getopt/$G/java-getopt-$G.jar
   ```

3. Compile the tool, and copy the log settings next to the classes:

   ```
   javac -d bin -cp "lib/*" src/for_all_folders/App.java
   cp src/log4j.properties bin/
   ```

4. Make a test folder with subfolders:

   ```
   APP=$PWD
   mkdir -p /tmp/for-all-folders-test/a/a1 /tmp/for-all-folders-test/b
   cd /tmp/for-all-folders-test
   ```

5. Run `pwd` in each subfolder:

   ```
   java -cp "$APP/bin:$APP/lib/*" for_all_folders.App -c pwd
   ```

   The output shows the paths of `a` and `b`.

6. Run `pwd` in the current folder and in all lower subfolders:

   ```
   java -cp "$APP/bin:$APP/lib/*" for_all_folders.App -b -r -c pwd
   ```

   The output shows the paths of the test folder, `a`, `a/a1` and `b`.

## Known limitations

- The tool divides the command at each space. Quotes in the command do not keep words together. For example, `-c "sh -c 'echo hi'"` shows no output.
- The tool does not show the error output of the command. For example, `-c "ls nosuch"` shows no output, and the exit status is 0.
- The tool also runs the command in hidden folders, for example `.git`.
- The sequence of the folders is not fixed.
- If the command does not exist, the tool stops with a Java stack trace.
- `plugin.xml` refers to the class `for_all_folders.Application`, which does not exist. `META-INF/MANIFEST.MF` requires Guava, but the code does not use it. These files are from the Eclipse plug-in project template. The steps above do not use them.
