import org.gradle.api.publish.maven.MavenPublication
import org.w3c.dom.Element

plugins {
    `java-library`
    alias(libs.plugins.kotlin.jvm)
    `maven-publish`
}

group = "com.commit451"
version = "1.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    api(libs.okhttp)

    testImplementation(libs.junit)
    testImplementation(libs.mockwebserver)
}

publishing {
    publications {
        create<MavenPublication>("release") {
            from(components["java"])

            // Maven cannot select OkHttp 5 variants; leave Gradle metadata platform-neutral.
            val okhttpModule = libs.okhttp.get().module
            pom.withXml {
                val dependencies = asElement().getElementsByTagName("dependency")
                for (index in 0 until dependencies.length) {
                    val dependency = dependencies.item(index) as Element
                    val groupId = dependency.getElementsByTagName("groupId").item(0)
                    val artifactId = dependency.getElementsByTagName("artifactId").item(0)
                    if (groupId.textContent == okhttpModule.group && artifactId.textContent == okhttpModule.name) {
                        artifactId.textContent = "${okhttpModule.name}-jvm"
                    }
                }
            }
        }
    }
}
