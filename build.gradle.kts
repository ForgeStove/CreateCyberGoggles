plugins {
	id("net.fabricmc.fabric-loom") version "1.19.7" // https://maven.fabricmc.net/net/fabricmc/fabric-loom/net.fabricmc.fabric-loom.gradle.plugin/maven-metadata.xml
	id("me.modmuss50.mod-publish-plugin") version "2.2.1"
}
base.archivesName.set(p("modId"))
group = p("modGroupId")
version = "${p("loader")}-${p("mcVersion")}-${p("modVersion")}"
java.toolchain.languageVersion.set(JavaLanguageVersion.of(p("javaVersion")))
java.withSourcesJar()
tasks.jar { from("LICENSE") }
val generateMetadata = tasks.register<ProcessResources>("generateMetadata") {
	description = "Generate this project metadata from templates."
	val values = project.extra.properties.mapValues { it.value.toString() }
	inputs.properties(values)
	expand(values)
	from(layout.projectDirectory.dir("src/main/templates"))
	into(layout.buildDirectory.dir("generated/sources/modMetadata"))
}
sourceSets.main.get().resources.srcDir(generateMetadata)
loom {
	enableTransitiveAccessWideners.set(true)
	runs.configureEach {
		jvmArguments.add("-XX:+IgnoreUnrecognizedVMOptions")
		jvmArguments.add("-XX:+AllowEnhancedClassRedefinition")
	}
}
repositories {
	maven("https://maven.parchmentmc.org") // Parchment mappings
	maven("https://maven.terraformersmc.com/releases") // Mod Menu
	exclusiveContent { forRepository { maven("https://api.modrinth.com/maven") }.filter { includeGroup("maven.modrinth") } } // Modrinth
}
dependencies {
	minecraft("com.mojang:minecraft:${p("mcVersion")}")
	implementation("net.fabricmc:fabric-loader:${p("fabricLoaderVersion")}")
	implementation("net.fabricmc.fabric-api:fabric-api:${p("fabricApiVersion")}+${p("mcVersion")}")
	implementation("maven.modrinth:create-fly:${p("mcVersion")}-${p("createVersion")}")
	implementation("com.terraformersmc:modmenu:${p("modmenuVersion")}")
	implementation("com.electronwill.night-config:core:${p("nightConfigVersion")}")
	implementation("com.electronwill.night-config:toml:${p("nightConfigVersion")}")
	include("com.electronwill.night-config:core:${p("nightConfigVersion")}")
	include("com.electronwill.night-config:toml:${p("nightConfigVersion")}")
}
publishMods {
	file.set(tasks.jar.get().archiveFile)
	changelog.set(file("CHANGELOG.md").readText())
	type.set(STABLE)
	version.set(project.version.toString())
	displayName.set(version.get() + " for create ${p("createMinVersion")}")
	modLoaders.addAll(p("loader"), p("loaderOther"))
	modrinth {
		additionalFile(tasks.named<Jar>("sourcesJar")) { type.set(SOURCES_JAR) }
		accessToken.set(providers.environmentVariable("MODRINTH_TOKEN"))
		projectId.set("TlQAWQCY")
		minecraftVersions.add(p("mcVersion"))
		environment.set(CLIENT_ONLY_SERVER_OPTIONAL)
		requires("create-fly")
		optional("modmenu")
	}
	curseforge {
		additionalFiles.from(tasks.named<Jar>("sourcesJar"))
		accessToken.set(providers.environmentVariable("CURSEFORGE_TOKEN"))
		projectId.set("1233804")
		minecraftVersions.add(p("mcVersion"))
		client.set(true)
		requires("create-fly")
		optional("modmenu")
	}
}
fun p(key: String) = extra[key].toString()
println(buildString {
	append("Java: ")
	append(System.getProperty("java.version"))
	append(", JVM: ")
	append(System.getProperty("java.vm.version"))
	append(" (")
	append(System.getProperty("java.vendor"))
	append("), Arch: ")
	append(System.getProperty("os.arch"))
})
