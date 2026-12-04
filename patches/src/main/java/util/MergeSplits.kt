package util

import app.morphe.patcher.apk.ApkMerger
import java.io.File

// Merges a split-APK bundle (directory or .apks zip holding base.apk + split_config.*.apk,
// e.g. pulled from a device install) into ONE standalone, installable APK via the Morphe
// patcher's ApkMerger (arsclib-based resource-table merge). This is the legitimate use of
// ApkMerger — merging APK *bundles*; never call it on a standalone APK or after applyTo()
// (AGENTS.md gotcha #2).
//
// Usage: tools\gradle.bat :patches:mergeSplits -PmergeIn=<bundle.apks|dir> -PmergeOut=<out.apk>
fun main(args: Array<String>) {
    require(args.size >= 2) { "usage: MergeSplits <input-bundle> <output-apk>" }
    val input = File(args[0])
    val output = File(args[1])
    require(input.exists()) { "input not found: $input" }

    println("Merging split bundle: $input -> $output")
    // validateModules = true: refuse modules from another app/version.
    // resDirName null / validateResDir true: keep resource paths, validate against type names.
    // extractNativeLibs null: keep what the base manifest declares.
    ApkMerger().merge(input, output, validateModules = true, resDirName = null, validateResDir = true)
    println("Merged APK: ${output.absolutePath} (${output.length()} bytes)")
}
