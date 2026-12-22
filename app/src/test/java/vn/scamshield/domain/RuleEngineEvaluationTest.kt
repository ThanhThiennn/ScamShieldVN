package vn.scamshield.domain

import java.util.Locale
import org.junit.Assert.*
import org.junit.Test

class RuleEngineEvaluationTest {
    private enum class Label { BENIGN, SCAM }

    @Test fun evaluateLabeledCorpus() {
        val engine = RuleEngine()
        val lines = checkNotNull(javaClass.getResourceAsStream("/evaluation/rule-engine-v1.tsv"))
            .bufferedReader(Charsets.UTF_8).use { it.readLines() }
        assertEquals("id\ttype\tlabel\tscenario\tinput", lines.first())
        val observed = lines.drop(1).map { line ->
            val (id, typeName, labelName, scenario, input) = line.split('\t', limit = 5)
            check(scenario.isNotBlank())
            val type = ScanType.valueOf(typeName)
            val label = Label.valueOf(labelName)
            val result = when (type) {
                ScanType.MESSAGE -> engine.analyzeText(input)
                ScanType.URL -> engine.analyzeUrl(input)
                ScanType.BILL -> error("Unexpected Bill fixture")
            }.getOrElse { throw AssertionError("Fixture $id rejected", it) }
            val score = checkNotNull(result.score)
            assertTrue("$id score $score", score in 0..100)
            assertEquals(engine.level(score), result.level)
            Observation(id, type, label, score)
        }
        assertEquals(48, observed.size)
        assertEquals(observed.size, observed.map { it.id }.toSet().size)
        for (type in listOf(ScanType.MESSAGE, ScanType.URL)) {
            assertEquals(12, observed.count { it.type == type && it.label == Label.SCAM })
            assertEquals(12, observed.count { it.type == type && it.label == Label.BENIGN })
            printMetrics(type.name, observed.filter { it.type == type })
        }
        printMetrics("ALL", observed)
        observed.filter { it.expectedScam != it.flagged }.forEach {
            println("${it.id} ${it.label} score=${it.score}")
        }
    }

    private fun printMetrics(name: String, cases: List<Observation>) {
        val tp = cases.count { it.expectedScam && it.flagged }
        val fp = cases.count { !it.expectedScam && it.flagged }
        val tn = cases.count { !it.expectedScam && !it.flagged }
        val fn = cases.count { it.expectedScam && !it.flagged }
        fun ratio(a: Int, b: Int) =
            if (b == 0) "NA" else String.format(Locale.ROOT, "%.3f", a.toDouble() / b)
        println("$name TP=$tp FP=$fp TN=$tn FN=$fn " +
            "accuracy=${ratio(tp + tn, cases.size)} precision=${ratio(tp, tp + fp)} " +
            "recall=${ratio(tp, tp + fn)} f1=${ratio(2 * tp, 2 * tp + fp + fn)}")
    }

    private data class Observation(val id: String, val type: ScanType, val label: Label, val score: Int) {
        val expectedScam get() = label == Label.SCAM
        val flagged get() = score >= 35
    }
}
