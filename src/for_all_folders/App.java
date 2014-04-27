package for_all_folders;

import gnu.getopt.Getopt;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.io.InputStreamReader;

import org.apache.log4j.Logger;

/**
 * @author mark
 * 
 */
public class App
{
	/**
	 * Class logger
	 */
	private static Logger	log	= Logger.getLogger(App.class);

	/**
	 * Execute a command in the provided folder, printing the results to the log
	 * 
	 * @param p_Command
	 *            the commnand to execute
	 * @param p_Folder
	 *            the folder to execute in
	 * @throws IOException
	 * @since Apr 27, 2014
	 */
	private static void execInFolder(final String p_Command, final File p_Folder)
			throws IOException
	{
		final Process process = Runtime.getRuntime().exec(p_Command, null,
				p_Folder);
		final BufferedReader input = new BufferedReader(new InputStreamReader(
				process.getInputStream()));
		String line;
		while ((line = input.readLine()) != null)
		{
			log.info(line);
		}
		input.close();
	}

	/**
	 * @param args
	 * @throws Exception
	 */
	public static void main(final String[] args) throws Exception
	{
		final Getopt g = new Getopt("for_all_folders", args, "bc:r?");
		int c;

		String argCommand = "";
		boolean argExecBase = false;
		boolean argRecursive = false;

		while ((c = g.getopt()) != -1)
		{
			switch (c)
			{
				case 'b':
					argExecBase = true;
					break;
				case 'c':
					argCommand = g.getOptarg();
					break;
				case 'r':
					argRecursive = true;
					break;
				case '?':
					App.printUsage();
					System.exit(0);
					break;
				default:
					App.printUsage();
					System.exit(0);
					break;
			}
		}

		if (argCommand.isEmpty())
		{
			log.error("Command required.");
			App.printUsage();
			System.exit(1);
		}
		final File root = new File(".");
		if (argExecBase)
		{
			execInFolder(argCommand, root);
		}
		processFolders(argCommand, root, argRecursive);
	}

	/**
	 * Print out the option and description to the log info stream.
	 * 
	 * @param p_Opt
	 *            The option (e.g. -h)
	 * @param p_OptDescription
	 *            The option description
	 */
	private static void printOpt(final String p_Opt,
			final String p_OptDescription)
	{
		log.info(String.format("\t%s%n\t\t%s%n", p_Opt, p_OptDescription));
	}

	/**
	 * Print the usage for the commandline options
	 */
	public static void printUsage()
	{
		log.info("Will execute provided command for each of the folders in the specified path.");
		log.info("Usage: ");
		printOpt("-b", "Exec in base folder too.");
		printOpt("-c str", "Command to execute (quoted string)");
		printOpt("-r", "Process subfolders");
	}

	/**
	 * Process the child folders of the provided root by executing the provided
	 * command
	 * 
	 * @param p_Command
	 *            the command to execute
	 * @param p_Root
	 *            the root folder to execute from
	 * @param p_IsRecursive
	 *            execute recursively
	 * @throws IOException
	 * @since Apr 27, 2014
	 */
	private static void processFolders(final String p_Command,
			final File p_Root, final boolean p_IsRecursive) throws IOException
	{
		final File folders[] = p_Root.listFiles(new FileFilter()
		{
			@Override
			public boolean accept(final File p_File)
			{
				return p_File.isDirectory();
			}
		});

		for (final File folder : folders)
		{
			execInFolder(p_Command, folder);
			if (p_IsRecursive)
			{
				processFolders(p_Command, folder, p_IsRecursive);
			}
		}
	}
}
