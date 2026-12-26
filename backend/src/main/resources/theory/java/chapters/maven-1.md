[Interview questions](README.md)

# Maven (part 1)

+ [What are project build and build automation?](#what-are-project-build-and-build-automation)
+ [What is Maven? How does it work?](#what-is-maven-how-does-it-work)
+ [What are the advantages of Maven?](#what-are-the-advantages-of-maven)
+ [What are the disadvantages of Maven?](#what-are-the-disadvantages-of-maven)
+ [What aspects does Maven manage?](#what-aspects-does-maven-manage)
+ [How do you find out which version of Maven you are using?](#how-do-you-find-out-which-version-of-maven-you-are-using)
+ [Why was Maven created?](#why-was-maven-created)
+ [What is the directory structure in Maven?](#what-is-the-directory-structure-in-maven)
+ [Where are the class files stored when a Maven project is compiled?](#where-are-the-class-files-stored-when-a-maven-project-is-compiled)
+ [What is pom.xml?](#what-is-pomxml)
+ [What information does pom.xml contain?](#what-information-does-pomxml-contain)
+ [What is the Super POM?](#what-is-the-super-pom)
+ [What elements are required for a minimal POM?](#what-elements-are-required-for-a-minimal-pom)
+ [What are dependencies in Maven?](#what-are-dependencies-in-maven)
+ [What is an artifact in Maven?](#what-is-an-artifact-in-maven)
+ [What is a plugin in Maven?](#what-is-a-plugin-in-maven)
+ [What is a goal in Maven?](#what-is-a-goal-in-maven)
+ [What is an archetype in Maven?](#what-is-an-archetype-in-maven)
+ [What is a repository in Maven?](#what-is-a-repository-in-maven)
+ [What types of repositories exist in Maven?](#what-types-of-repositories-exist-in-maven)
+ [Which command installs a JAR file into the local repository?](#which-command-installs-a-jar-file-into-the-local-repository)
+ [What is the search order for Maven dependencies?](#what-is-the-search-order-for-maven-dependencies)
+ [What are the two configuration files in Maven, what are they called, and where are they located?](#what-are-the-two-configuration-files-in-maven-what-are-they-called-and-where-are-they-located)
+ [What is the build lifecycle in Maven?](#what-is-the-build-lifecycle-in-maven)
+ [Name the main phases of the Maven build lifecycle.](#name-the-main-phases-of-the-maven-build-lifecycle)
+ [What does the mvn site command do?](#what-does-the-mvn-site-command-do)
+ [What does the mvn clean command do?](#what-does-the-mvn-clean-command-do)

## What are project build and build automation?

A build (assembly) is a binary file containing the executable code of a program or another information product prepared for use.

Build automation is the stage of writing scripts or automating a wide range of tasks related to software used by developers in their everyday work, including actions such as:

Compiling source code into binary code

Assembling binary code

Running tests

Deploying the program to a production platform

Writing accompanying documentation or describing the changes of a new version

[Back to contents](#maven-part-1)

## What is Maven? How does it work?

Apache Maven is a framework for automating project builds: compiling, creating a jar, creating a program distribution, generating documentation. If large projects are built from the command line, the build command is very long, so it is sometimes written into a bat/sh script. But such scripts depend on the platform. To get rid of this dependency and simplify writing the script, build tools are used.

Maven provides a declarative, not imperative, build of the project. That is, the project file pom.xml contains its declarative description, not individual commands. All tasks of processing files in Maven are performed through plugins.

[Back to contents](#maven-part-1)

## What are the advantages of Maven?

The main advantages of Maven:

Independence from the OS. The project is built on any operating system. The project file is the same.

Dependency management. Few projects are written without using third-party libraries (dependencies). These third-party libraries, in turn, often use libraries of different versions. Maven allows managing such complex dependencies, which makes it possible to resolve version conflicts and, if necessary, easily switch to new versions of libraries.

It is possible to build from the command line. This is often necessary for automatic building of a project on a server (Continuous Integration).

Good integration with development environments. The main Java development environments easily open projects that are built with Maven. Often the project does not need to be configured at all - it is immediately ready for further development.

As a consequence, if the project is worked on in different development environments, Maven is a convenient way to store settings. The configuration file of the development environment and the one for the build are the same - less duplication of data and, accordingly, fewer errors.

Declarative description of the project.

[Back to contents](#maven-part-1)

## What are the disadvantages of Maven?

Disadvantages of Maven:

Lack of obviousness. If in Ant a delete command is specified and a file is deleted, then in the case of Maven you have to trust the plugin and its documentation wholeheartedly.

With such a volume of required knowledge, there is not much documentation, especially on some special points. And you have to read a lot. The entry threshold, if you need to build even a not very complex application, is much higher than for Ant.

If you need to find some special plugin, it is not easy, since there are many plugins. And it is not certain that the plugin found will fit 100% and will work without errors.

Internet access is needed (or one has to deploy one's own repository, which is laborious).

Great difficulties if the project is not typical.

[Back to contents](#maven-part-1)

## What aspects does Maven manage?

These are the main aspects that Maven allows managing:

Build

Documentation

Reporting

Dependencies

Releases

SCM

Mailing list

Distribution

[Back to contents](#maven-part-1)

## How do you find out which version of Maven you are using?

With the following command:

mvn --version

[Back to contents](#maven-part-1)

## Why was Maven created?

The main goal of Maven is to provide the developer with:

A clear model for projects that can be reused and that is easy to maintain.

Plugins that can interact with this model.

The structure and content of a Maven project are specified in a special XML file called the Project Object Model (POM), which is the basic module of the whole system.

[Back to contents](#maven-part-1)

## What is the directory structure in Maven?

Maven has a standard directory structure, thanks to which there is no need to specify paths to the project files. The root directory of the project contains pom.xml and several text files. All the rest is neatly arranged in subdirectories. The main ones are src and target. However, the order is maintained further down as well:

[Back to contents](#maven-part-1)

## Where are the class files stored when a Maven project is compiled?

Class files are stored in: ${basedir}/target/classes/.

[Back to contents](#maven-part-1)

## What is pom.xml?

pom.xml is an XML file that contains information about the details of the project and the configuration used to build the project with Maven. It is always located in the base directory of the project. This file also contains goals and plugins. When goals are executed, Maven looks for the pom.xml file in the base directory of the project. It reads it, obtains the necessary information, and then executes the goals.

The root element `<project>`, the schema that makes editing and validation easier, and the version of pom.xml. Inside the project tag is the main and required information about the project.

[Back to contents](#maven-part-1)

## What information does pom.xml contain?

Among the information that pom.xml contains we can single out the following:

Project dependencies

Plugins

Goals

Build profiles

Project version

Developers

Mailing list

[Back to contents](#maven-part-1)

## What is the Super POM?

All POM files inherit from a parent pom.xml. This POM file is called the Super POM and contains the values inherited by default.

[Back to contents](#maven-part-1)

## What elements are required for a minimal POM?

The required elements for a minimal POM are the root element, modelVersion, groupId, artifactId and version. A minimal POM file:

[Back to contents](#maven-part-1)

## What are dependencies in Maven?

A dependency is a library that is directly used in your project for compiling the code or testing it.

[Back to contents](#maven-part-1)

## What is an artifact in Maven?

An artifact is, in essence, any library stored in a repository (a storage place). It can be a dependency or a plugin. Usually an artifact is a JAR file stored in a Maven repository. Each artifact contains a groupId, an artifactId and a version.

[Back to contents](#maven-part-1)

## What is a plugin in Maven?

A plugin is a Maven dependency that extends its functionality.

[Back to contents](#maven-part-1)

## What is a goal in Maven?

A goal is a specific task related to building the project and managing it. It may be bound to several phases, or to none. A goal that is not bound to any phase can be run outside the build phases by calling it directly.

[Back to contents](#maven-part-1)

## What is an archetype in Maven?

An archetype is a standard layout of files and directories in projects of various kinds (web, swing projects and others). In other words, Maven knows how projects are usually built and, according to the archetype, creates the directory structure.

[Back to contents](#maven-part-1)

## What is a repository in Maven?

A repository is a global storage of all the libraries available to Maven; this is the place where artifacts are stored: jar files, pom files, javadoc, sources, plugins.

[Back to contents](#maven-part-1)

## What types of repositories exist in Maven?

There are three types of repositories in Maven:

The local repository is a directory stored on our computer. It is created the moment any Maven command is first executed. By default it is located in `<home directory>`/.m2/repository - personal for each user.

The central repository is a repository maintained by the Maven community. It contains a huge number of commonly used libraries. It is located at http://repo1.maven.org/maven2/ and is readable by all users on the internet. If Maven cannot find dependencies in the local repository, the search for the necessary files in the central repository starts automatically.

Remote repositories - sometimes Maven cannot find the necessary dependencies in the central repository. In this case the build process is interrupted and an error message is printed to the console. To prevent such a situation, Maven provides the mechanism of a remote repository, which is a repository defined by the developer himself. The necessary dependencies can be stored there.

[Back to contents](#maven-part-1)

## Which command installs a JAR file into the local repository?

mvn install

[Back to contents](#maven-part-1)

## What is the search order for Maven dependencies?

When we run a project build in Maven, the search for the necessary dependencies automatically starts in the following order:

Search for dependencies in the local repository. If the dependencies are not found, go to step 2.

Search for dependencies in the central repository. If they are not found and a remote repository is defined, go to step 4.

If a remote repository is not defined, the build process stops and an error message is displayed.

Search for dependencies in the remote repository; if they are found, they are downloaded into the local repository; if not, an error message is displayed.

[Back to contents](#maven-part-1)

## What are the two configuration files in Maven, what are they called, and where are they located?

In Maven, the configuration files are called settings.xml, and they are located in two places:

The directory where Maven is installed: $M2_HOME/conf/settings.xml

The user's home directory: ${user.home}/.m2/settings.xml

[Back to contents](#maven-part-1)

## What is the build lifecycle in Maven?

The build lifecycle is a clearly defined sequence of phases during which certain goals must be achieved. Here a phase is a stage of the lifecycle.

[Back to contents](#maven-part-1)

## Name the main phases of the Maven build lifecycle.

When Maven starts building a project, it goes through a certain sequence of build phases and performs certain tasks specified in each of the phases.

Maven has the following 3 standard lifecycles:

Clean - cleans the artifacts created before the build.

Default (or build) - used to create the application.

Site - generates the documentation of the project site.

[Back to contents](#maven-part-1)

## What does the mvn site command do?

mvn site - creates the project's website.

[Back to contents](#maven-part-1)

## What does the mvn clean command do?

mvn clean - this command cleans the target directory of the files created during the build.

[Back to contents](#maven-part-1)


[Interview questions](README.md)
