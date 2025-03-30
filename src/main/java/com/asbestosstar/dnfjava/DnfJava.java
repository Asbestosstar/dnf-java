package com.asbestosstar.dnfjava;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Map;

import com.asbestosstar.dnfjava.dnf.DnfCommandParser;
import com.asbestosstar.dnfjava.packages.InstalledPackageNamesParser;
import com.asbestosstar.dnfjava.yum.YumRepo;


/**
 * Main class for DNF (Dandified Yum) operations in Java.
 * Manages package information, repository configuration, and macro handling
 * similar to RPM-based Linux distributions.
 */
public class DnfJava {

    /**
     * List of installed packages parsed from the system
     */
	public ArrayList<com.asbestosstar.dnfjava.packages.Package> installed_packages = new ArrayList<com.asbestosstar.dnfjava.packages.Package>();
	  /**
     * Macro definitions for path substitutions (e.g., %{_base} is /usr)
     */
	public Map<String, String> macros = new java.util.HashMap<String, String>();
	  /**
     * Base directory for DNF operations (usually resolved from macros)
     */
	public String base_location = macros.get("%{_base}");
	
    /**
     * Path to the DNF package database directory
     */
	public Path package_database = new File(base_location + "/var/lib/dnf/").toPath();
	    /**
     * Directory containing XML specification files for packages
     */
	public Path xmlSpecLocation = new File(base_location + "/var/lib/dnf/specs/").toPath();
	    /**
     * Directory containing Yum repository configuration files
     */
	public Path repos_dir = new File(macros.get("%{_sysconfdir}") + "/etc/yum.repos.d/").toPath();
	    /**
     * List of parsed Yum repository configurations
     */
	public ArrayList<YumRepo> repos = new ArrayList<YumRepo>();

    /**
     * Initializes DNF environment with default macros and repository configurations.
     * Loads installed package list and parses all .repo files in repos_dir.
     */
	public DnfJava() {
		DNFMacros.setDefaultMacros(this);
		InstalledPackageNamesParser.getPackageNames(this);

		// Get all the Files in repos_dir
		if (repos_dir.toFile().listFiles() != null) {
			for (File repo : repos_dir.toFile().listFiles()) {
				repos.add(YumRepo.fromFile(repo));
			}
		}

	}

    /**
     * Parses command line arguments and executes DNF commands
     * 
     * @param args Command line arguments (first argument should be "dnf")
     */
	public void parseArgs(String[] args) {
		if (args[0].equals("dnf")) {
			new DnfCommandParser(args, this);
		}

	}
    /**
     * Sets the path to the DNF package database directory
     * 
     * @param path Absolute path to the package database directory
     */
	public void setDBPath(String path) {
		package_database = new File(path).toPath();
	}

    /**
     * Recursively replaces all macros in the input string with their values.
     * Handles nested macros by performing multiple passes until no macros remain.
     * 
     * @param original String containing macro references (e.g., "%{_base}/bin")
     * @return String with all macros resolved
     */
	public String replaceMacrosInString(String original) {
//print every entry in macros
		String ret = original;
		for (Map.Entry<String, String> entry : macros.entrySet()) {
			ret = original.replace(entry.getKey(), entry.getValue());
		}
		if (ret.contains("%{")) {
			ret = replaceMacrosInString(ret);
		}

		return ret;
	}

    /**
     * Sets the base location for DNF operations with optional macro expansion
     * 
     * @param location Base path (may contain macros)
     * @param parse_macro Whether to expand macros in the path
     */
	public void setBaseLocation(String location, boolean parse_macro) {
		base_location = location;
		if (parse_macro) {
			for (Map.Entry<String, String> entry : macros.entrySet()) {
				base_location = base_location.replace(entry.getKey(), entry.getValue());
			}
		}
	}

   /**
     * Adds a new macro definition to the macro map
     * 
     * @param key Macro name (e.g., "%{_my_macro}")
     * @param value Replacement value
     */
	public void addMacro(String key, String value) {
		// String lleva = replaceMacrosInString(key);
		// String solucion = replaceMacrosInString(value);

		macros.put(key, value);

	}

    /**
     * Replaces an existing macro definition
     * 
     * @param key Existing macro name
     * @param value New replacement value
     * @throws NullPointerException if the macro doesn't exist
     */
	public void replaceMacro(String key, String value) {
		macros.replace(key, value);
	}

}
