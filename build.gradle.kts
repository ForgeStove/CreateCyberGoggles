plugins {
	idea
	id("net.neoforged.moddev.legacyforge") version "2.0.148"
	id("me.modmuss50.mod-publish-plugin") version "2.2.1" // https://plugins.gradle.org/m2/me/modmuss50/mod-publish-plugin/me.modmuss50.mod-publish-plugin.gradle.plugin/maven-metadata.xml
}
idea.module.excludeDirs.addAll(files("run", ".idea"))
base.archivesName.set(p("modId"))
group = p("modGroupId")
version = "${p("loader")}-${p("mcVersion")}-${p("modVersion")}"
java.toolchain.languageVersion.set(JavaLanguageVersion.of(p("javaVersion")))
java.withSourcesJar()
tasks.jar {
	from("LICENSE")
	manifest.attributes("MixinConfigs" to "${p("modId")}.mixins.json")
}
val generateMetadata = tasks.register<ProcessResources>("generateMetadata") {
	description = "Generate this project metadata from templates."
	val values = project.extra.properties.mapValues { it.value.toString() }
	inputs.properties(values)
	expand(values)
	from(layout.projectDirectory.dir("src/main/templates"))
	into(layout.buildDirectory.dir("generated/sources/modMetadata"))
}
sourceSets.main.get().resources.srcDir(generateMetadata)
mixin {
	add(sourceSets.main.get(), "${p("modId")}.refmap.json")
	config("${p("modId")}.mixins.json")
}
val mixinAgentNotation = "dev.vfyjxf:mixin-hotswap-agent:${p("mixinAgentVersion")}"
val mixinAgent = configurations.create("mixinAgent").defaultDependencies { add(dependencyFactory.create(mixinAgentNotation)) }
legacyForge {
	version = "${p("mcVersion")}-${p("loaderVersion")}"
	parchment {
		mappingsVersion.set(p("parchmentVersion"))
		minecraftVersion.set(p("mcVersion"))
	}
	runs {
		create("client").client()
		create("server") {
			server()
			gameDirectory.set(file("run/server"))
			programArgument("--nogui")
		}
		configureEach {
			logLevel.set(org.slf4j.event.Level.DEBUG)
			systemProperty("terminal.jline", "true")
			jvmArgument("-XX:+IgnoreUnrecognizedVMOptions")
			jvmArgument("-XX:+AllowEnhancedClassRedefinition")
			jvmArgument("-javaagent:${mixinAgent.files.first().toPath()}")
			// jvmArgument("-XX:-OmitStackTraceInFastThrow") // uncomment when you get exceptions with null messages etc
			// jvmArgument("-XX:+UnlockCommercialFeatures") // uncomment for profiling
		}
	}
	mods.create(p("modId")).sourceSet(sourceSets.main.get())
}
repositories {
	ivy {
		url = uri("https://github.com/ForgeStove/FlexConfig/releases/download")
		patternLayout { artifact("[revision]/[artifact]-[revision](-[classifier]).jar") }
		metadataSources { artifact() }
	}
	maven("https://maven.createmod.net") // Create, Ponder, Flywheel
	maven("https://maven.tterrag.com") // Registrate
	maven("https://maven.blamejared.com") // JEI
	maven("https://dl.zznty.ru/maven") // Create Factory Abstractions
	maven("https://repo.sleeping.town") // EMI
	maven("https://api.modrinth.com/maven") { content { includeGroup("maven.modrinth") } } // Modrinth
}
dependencies {
	modImplementation("io.github.forgestove:flexconfig:${p("loader")}-${p("mcVersion")}-${p("flexConfigVersion")}")?.let { jarJar(it) }
	modImplementation("com.simibubi.create:create-${p("mcVersion")}:${p("createVersion")}:slim") { isTransitive = false }
	modImplementation("net.createmod.ponder:Ponder-${p("loaderCap")}-${p("mcVersion")}:${p("ponderVersion")}")
	modImplementation("dev.engine-room.flywheel:flywheel-${p("loader")}-${p("mcVersion")}:${p("flywheelVersion")}")
	modImplementation("com.tterrag.registrate:Registrate:${p("registrateVersion")}")
	modImplementation("mezz.jei:jei-${p("mcVersion")}-${p("loader")}:${p("jeiVersion")}")
	modRuntimeOnly("net.mezzdev.config:mezz_config-${p("mcVersion")}-${p("loader")}:${p("mezzConfigVersion")}")
	modCompileOnly("dev.emi:emi-${p("loader")}:${p("emiVersion")}+${p("mcVersion")}")
	modRuntimeOnly("maven.modrinth:jade:${p("jadeVersion")}+${p("loader")}")
	modCompileOnly("maven.modrinth:create-enchantment-industry:${p("ceiVersion")}-${p("loader")},${p("mcVersion")}")
	modCompileOnly("maven.modrinth:create-dragons-plus:${p("dragonPlusVersion")}-${p("loader")},${p("mcVersion")}")
	modCompileOnly("maven.modrinth:createfluidlogistic:${p("fluidlogisticVersion")}-mc${p("mcVersion")}")
	modCompileOnly("maven.modrinth:create-mobile-packages:${p("mcVersion")}-${p("mobilePackagesVersion")}")
	modCompileOnly("ru.zznty:create_factory_abstractions-${p("mcVersion")}:${p("factoryAbstractionsVersion")}") { isTransitive = false }
	modCompileOnly("maven.modrinth:sophisticated-core:${p("mcVersion")}-${p("sophisticatedCoreVersion")}")
	modCompileOnly("maven.modrinth:ae2:${p("appliedenergisticsVersion")}")
	modCompileOnly("com.hollingsworth.ars_nouveau:ars_nouveau-${p("mcVersion")}:${p("arsNouveauVersion")}") { isTransitive = false }
	modCompileOnly("maven.modrinth:thirst-was-reclaimed:${p("mcVersion")}-${p("thirstVersion")}")
	annotationProcessor("org.spongepowered:mixin:${p("mixinVersion")}:processor")
	annotationProcessor("io.github.llamalad7:mixinextras-common:${p("mixinExtrasVersion")}")
	compileOnly("io.github.llamalad7:mixinextras-common:${p("mixinExtrasVersion")}")
	compileOnly("com.demonwav.mcdev:annotations:2.1.0")
	runtimeOnly("io.github.llamalad7:mixinextras-${p("loader")}:${p("mixinExtrasVersion")}")
	add("additionalRuntimeClasspath", mixinAgentNotation)
}
publishMods {
	file.set(tasks.named<Jar>("reobfJar").get().archiveFile)
	changelog.set(file("CHANGELOG.md").readText())
	type.set(BETA)
	version.set(project.version.toString())
	displayName.set(version.get() + " for create ${p("createMinVersion")}")
	modLoaders.addAll(p("loader"))
	modrinth {
		additionalFile(tasks.named<Jar>("sourcesJar")) { type.set(SOURCES_JAR) }
		accessToken.set(providers.environmentVariable("MODRINTH_TOKEN"))
		projectId.set("TlQAWQCY")
		minecraftVersions.add(p("mcVersion"))
		environment.set(CLIENT_ONLY_SERVER_OPTIONAL)
		requires("create")
	}
	curseforge {
		additionalFiles.from(tasks.named<Jar>("sourcesJar"))
		accessToken.set(providers.environmentVariable("CURSEFORGE_TOKEN"))
		projectId.set("1233804")
		minecraftVersions.add(p("mcVersion"))
		client.set(true)
		requires("create")
	}
}
fun p(key: String) = extra[key].toString()
println("Java: ${System.getProperty("java.version")}, JVM: ${System.getProperty("java.vm.version")} (${System.getProperty("java.vendor")}), Arch: ${System.getProperty("os.arch")}")
