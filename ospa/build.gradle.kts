import com.github.jk1.license.filter.DependencyFilter
import com.github.jk1.license.filter.LicenseBundleNormalizer
import com.github.jk1.license.render.InventoryHtmlReportRenderer
import com.github.jk1.license.render.ReportRenderer

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.license.report)
}

// Open-source dependency license report. Run `./gradlew :ospa:generateLicenseReport` to
// (re)generate the report; only open-source-licenses.html is synced into the app's assets
// folder. The plugin also extracts each jar's own license and NOTICE files into the report
// folder; the sync embeds their text into the page, so the APK carries no separate copies.
// Preferences > Open-source licenses renders the asset.
licenseReport {
    outputDir = layout.buildDirectory.dir("reports/dependency-licenses").get().asFile.absolutePath
    renderers = arrayOf<ReportRenderer>(
        InventoryHtmlReportRenderer(
            "open-source-licenses.html", "Defendroid by Pikcn — Open Source Licenses")
    )
    filters = arrayOf<DependencyFilter>(LicenseBundleNormalizer())
    configurations = arrayOf("releaseRuntimeClasspath")
}

val syncOpenSourceLicensesAsset = tasks.register<Copy>("syncOpenSourceLicensesAsset") {
    description = "Open Source Licenses"
    dependsOn("generateLicenseReport")
    val reportDir = layout.buildDirectory.dir("reports/dependency-licenses")
    val asset = layout.projectDirectory.file("src/main/assets/open-source-licenses.html")
    from(layout.buildDirectory.file("reports/dependency-licenses/open-source-licenses.html"))
    into(layout.projectDirectory.dir("src/main/assets"))
    // Some POMs still give http:// pages; these hosts serve the same pages over https.
    val httpsHosts = Regex(
        """http://((?:www\.)?(?:apache\.org|opensource\.org|gnu\.org|eclipse\.org|""" +
            """mozilla\.org|slf4j\.org|github\.com|developer\.android\.com))(?![\w.-])""")
    // *.github.com no longer resolves; GitHub moved those project pages to *.github.io.
    val githubPages = Regex("""http://(?!www\.)([\w-]+)\.github\.com(?![\w.-])""")
    // The generation time would make every regeneration a diff.
    val timestamp = Regex("""<h2 class=['"]timestamp['"]><em>[^<]*</em>\.</h2>""")
    filteringCharset = "UTF-8"
    filter { line: String ->
        val httpsLine = httpsHosts.replace(line) { "https://${it.groupValues[1]}" }
        githubPages.replace(httpsLine) { "https://${it.groupValues[1]}.github.io" }
            .replace(timestamp, "")
    }
    // The renderer links each jar's own license and NOTICE files by their path in the report
    // folder, which is not packaged. Embed the texts so the page is self-contained.
    val embeddedLicenseLink =
        Regex("""<a href=['"]([^'"]+\.(?:jar|zip)/[^'"]+)['"]>([^<]+)</a>""")
    val localLink = Regex("""href=['"](?!https?:|#)""")
    val mobileCss = layout.projectDirectory.file("licenses-mobile.css")
    inputs.file(mobileCss)
    doLast {
        fun escapeHtml(value: String) = buildString(value.length) {
            value.forEach { character ->
                when (character) {
                    '&' -> append("&amp;")
                    '<' -> append("&lt;")
                    '>' -> append("&gt;")
                    '"' -> append("&quot;")
                    '\'' -> append("&#39;")
                    else -> append(character)
                }
            }
        }

        val page = asset.asFile
        val reportRoot = reportDir.get().asFile.canonicalFile
        var html = page.readText(Charsets.UTF_8)
        val textIds = linkedMapOf<String, String>()
        val licenseTexts = linkedMapOf<String, String>()
        val licenseLabels = linkedMapOf<String, MutableList<String>>()
        val licenseIds = linkedMapOf<String, String>()
        embeddedLicenseLink.findAll(html).map { it.groupValues[1] }.distinct().forEach { path ->
            val licenseFile = reportRoot.resolve(path).canonicalFile
            require(licenseFile.toPath().startsWith(reportRoot.toPath()) && licenseFile.isFile) {
                "Missing or invalid bundled license: $path"
            }
            // Some jars ship CRLF texts; the page keeps one line ending.
            val text = licenseFile.readText(Charsets.UTF_8).replace("\r\n", "\n")
            val id = textIds.getOrPut(text) { "embedded-license-${textIds.size + 1}" }
            licenseTexts.putIfAbsent(id, text)
            licenseLabels.getOrPut(id) { mutableListOf() }.add(path)
            licenseIds[path] = id
        }
        html = embeddedLicenseLink.replace(html) { match ->
            val id = licenseIds.getValue(match.groupValues[1])
            "<a href='#$id'><code>${escapeHtml(match.groupValues[2])}</code></a>"
        }
        if (licenseTexts.isNotEmpty()) {
            require(html.contains("</body>")) { "Generated license report has no body element" }
            val section = buildString {
                appendLine("<section id='bundled-license-files' class='content embedded-licenses'>")
                appendLine("<h2>Bundled license files</h2>")
                licenseTexts.forEach { (id, text) ->
                    val labels = licenseLabels.getValue(id).joinToString(", ") { escapeHtml(it) }
                    appendLine("<details id='$id'>")
                    appendLine("<summary><code>$labels</code></summary>")
                    appendLine("<pre>${escapeHtml(text)}</pre>")
                    appendLine("</details>")
                }
                appendLine("</section>")
            }
            html = html.replaceFirst("</body>", "$section</body>")
        }
        require(!localLink.containsMatchIn(html)) { "License report still links a local file" }
        require(!html.contains("<h2>Unknown</h2>")) { "A dependency declares no license" }
        // The renderer titles the page with the Gradle module's name; readers know the app's.
        html = html.replaceFirst("<h1>ospa </h1>", "<h1>Defendroid by Pikcn</h1>")
        // The renderer lays the page out for a desktop browser; fit it to the phone's screen.
        require(html.contains("</head>")) { "Generated license report has no head element" }
        html = html.replaceFirst(
            "</head>",
            "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n" +
                "<style>\n${mobileCss.asFile.readText(Charsets.UTF_8).trim()}\n</style>\n</head>")
        page.writeText(html, Charsets.UTF_8)
    }
}

// Not wired into preBuild: lint also reads src/main/assets, and ReportTask breaks config caching.
tasks.matching { it.name == "generateLicenseReport" }.configureEach {
    finalizedBy(syncOpenSourceLicensesAsset)
}

android {
    namespace = "com.pikcn.defendroid"
    enableKotlin = false
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "com.pikcn.defendroid"
        minSdk = 30
        targetSdk = 37
        versionCode = 7
        versionName = "1.6"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // Java 21, not 25: javac 25 warns on the dangling doc comment that opens AGP's generated
    // BuildConfig.java, and -Werror fails the build on it.
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
    lint {
        checkAllWarnings = true
        checkTestSources = true
        warningsAsErrors = true
        warning += "WrongThreadInterprocedural"
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
}

dependencies {
    implementation(libs.androidx.activity)
    implementation(libs.androidx.annotation)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.coordinatorlayout)
    implementation(libs.androidx.core)
    implementation(libs.androidx.drawerlayout)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.lifecycle.livedata)
    implementation(libs.androidx.lifecycle.runtime)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.ui)
    implementation(libs.androidx.preference)
    implementation(libs.androidx.recyclerview)
    implementation(libs.material)
    androidTestImplementation(libs.androidx.test.espresso.core)
}
