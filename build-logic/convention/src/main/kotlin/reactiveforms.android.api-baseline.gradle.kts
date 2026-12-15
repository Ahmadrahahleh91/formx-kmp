import io.github.ahmadrahahleh91.formx.buildlogic.AndroidApiCheckTask
import io.github.ahmadrahahleh91.formx.buildlogic.AndroidApiDumpTask
import java.io.File

val androidApiProjects = listOf(":formx-compose", ":formx-compose-testing", ":formx-material3")
val androidApiDumpTasks = mutableListOf<String>()
val androidApiCheckTasks = mutableListOf<String>()

androidApiProjects.forEach { projectPath ->
    val androidProject = project(projectPath)
    val artifact =
        androidProject.layout.buildDirectory.file("outputs/aar/${androidProject.name}-release.aar")
    val apiBaseline = androidProject.layout.projectDirectory.file("api/${androidProject.name}.api")
    val dumpTask =
        androidProject.tasks.register<AndroidApiDumpTask>("androidApiDump") {
            group = "verification"
            description = "Writes the public/protected JVM signature baseline for the release AAR."
            dependsOn("bundleReleaseAar")
            aar.set(artifact)
            baseline.set(apiBaseline)
            javapExecutable.set(File(System.getProperty("java.home"), "bin/javap").absolutePath)
        }
    val checkTask =
        androidProject.tasks.register<AndroidApiCheckTask>("androidApiCheck") {
            group = "verification"
            description = "Checks the public/protected JVM signature of the release AAR."
            dependsOn("bundleReleaseAar")
            aar.set(artifact)
            baseline.set(apiBaseline)
            javapExecutable.set(File(System.getProperty("java.home"), "bin/javap").absolutePath)
        }
    checkTask.configure { mustRunAfter(dumpTask) }
    androidApiDumpTasks += ":${androidProject.name}:androidApiDump"
    androidApiCheckTasks += ":${androidProject.name}:androidApiCheck"
}

tasks.register("apiDump") {
    group = "verification"
    description = "Updates API baselines for every published artifact."
    dependsOn(":formx-core:apiDump", ":formx-testing:apiDump", androidApiDumpTasks)
}

tasks.register("apiCheck") {
    group = "verification"
    description = "Checks API baselines for every published artifact."
    dependsOn(":formx-core:apiCheck", ":formx-testing:apiCheck", androidApiCheckTasks)
}
