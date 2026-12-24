package vn.scamshield

import org.junit.Test
import vn.scamshield.domain.*
import java.io.File

class BenchmarkTest {
    @Test fun development() = measure(false)
    @Test fun paired() = measure(true)

    private fun measure(all: Boolean) {
        val output = File("build/bench").apply { mkdirs() }
        val dataset = File("../benchmark/cases.tsv").readLines().drop(1)
            .map { it.split('\t') }.filter { all || it[10] == "development" }
            .map { listOf(it[0], it[2], it[3]) } +
            File("src/test/resources/evaluation/rule-engine-v1.tsv").readLines().drop(1)
                .map { it.split('\t') }.map { listOf(it[0], it[1], it[4]) }
        val engines = mapOf("old" to vn.scamshield.baseline.RuleEngine(), "new" to RuleEngine())
        File(output, if (all) "paired.csv" else "development.csv").printWriter().use { out ->
            out.println("engine,id,score,signals,ns")
            for ((version, engine) in engines) {
                fun analyze(row: List<String>) = if (row[1] == "URL") engine.analyzeUrl(row[2]).getOrThrow()
                    else engine.analyzeText(row[2]).getOrThrow()
                repeat(2) { dataset.forEach { analyze(it) } }
                for (row in dataset) {
                    val durations = LongArray(7) {
                        val start = System.nanoTime()
                        analyze(row)
                        System.nanoTime() - start
                    }
                    val result = analyze(row)
                    check(result.score in 0..100)
                    out.println(listOf(version, row.first(), result.score,
                        result.signals.joinToString("|") { it.id }, durations.sorted()[3]).joinToString(","))
                }
            }
        }
    }
}
