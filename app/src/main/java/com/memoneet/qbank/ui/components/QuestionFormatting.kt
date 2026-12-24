package com.memoneet.qbank.ui.components

/**
 * Lightweight parsers for MemoNeet question/explanation text so UI cards can display
 * sleek floating pills (NEET year, NCERT reference) and structured Assertion/Reason
 * or Statement I / II callout boxes without mutating the underlying database content.
 */
data class StructuredCallout(
    val label: String,
    val body: String,
    val isSecondary: Boolean = false
)

data class ParsedQuestionContent(
    val yearTag: String?,
    val leadIn: String,
    val callouts: List<StructuredCallout>,
    val trailingText: String
)

data class ParsedExplanationContent(
    val body: String,
    val referenceTag: String?
)

object QuestionContentParser {

    // Matches (NEET 2017), [NEET-UG 2022], (AIPMT 2014), (NEET Phase-II 2016), etc.
    private val yearTagRegex = Regex(
        """\s*[\(\[]\s*((?:NEET|AIPMT|AIIMS|JIPMER|CBSE)[^)\]\n]{0,20}?(?:19|20)\d{2}[^)\]\n]{0,8})\s*[\)\]]\s*""",
        RegexOption.IGNORE_CASE
    )

    // Matches Assertion/Reason pairs:
    //   "Assertion (A): ... Reason (R): ..."
    //   "Assertion: ... Reason: ..."
    //   "\nA: ... \nR: ..."
    private val assertionReasonRegex = Regex(
        """([\s\S]*?)(?:^|\n)\s*(Assertion\s*(?:\(\s*A\s*\))?|A)\s*[:\-]\s*([\s\S]+?)\n+\s*(Reason\s*(?:\(\s*R\s*\))?|R)\s*[:\-]\s*([\s\S]+)""",
        RegexOption.IGNORE_CASE
    )

    // Matches Statement I / Statement II (or 1 / 2) pairs:
    private val statementPairRegex = Regex(
        """([\s\S]*?)(?:^|\n)\s*(Statement[\s\-]*(?:I|1))\s*[:\-]\s*([\s\S]+?)\n+\s*(Statement[\s\-]*(?:II|2))\s*[:\-]\s*([\s\S]+)""",
        RegexOption.IGNORE_CASE
    )

    // Matches trailing NCERT/Lecture reference markers in MemoNeet explanations:
    //   "Reference: (NCERT Class-11 Page- 2 Paragraph-2)"
    //   "(Reference : NCERT Biology Class 11; Page 4-5)"
    //   "Reference: NCERT class 11, Pg no : 5"
    //   "(Lecture 1; 00:48)"
    private val referenceRegex = Regex(
        """(?:\(\s*Reference\s*[:\-]\s*([^)]+)\)\s*$)|(?:Reference\s*[:\-]\s*\(([^)]+)\)\s*$)|(?:Reference\s*[:\-]\s*([^\n]+)$)|(?:\(\s*(Lecture\s+\d+[^)]*)\)\s*$)""",
        RegexOption.IGNORE_CASE
    )

    private val trailingPromptSplitRegex = Regex(
        """([\s\S]+?)\n+\s*((?:In the light of|Choose the (?:correct|most appropriate)|Which of the following|Select the correct|Mark the correct|Codes?\s*:)[\s\S]*)""",
        RegexOption.IGNORE_CASE
    )

    fun parseQuestion(raw: String): ParsedQuestionContent {
        var text = raw.replace("\r\n", "\n").trim()

        // Extract first exam year tag (e.g., NEET 2017)
        val yearMatch = yearTagRegex.find(text)
        val yearTag = yearMatch?.groupValues?.get(1)?.replace(Regex("""\s+"""), " ")?.trim()
        if (yearMatch != null) {
            text = text.removeRange(yearMatch.range).replace(Regex("""\n{3,}"""), "\n\n").trim()
        }

        // Try Assertion & Reason split
        val arMatch = assertionReasonRegex.find(text)
        if (arMatch != null) {
            val lead = arMatch.groupValues[1].trim()
            val bodyA = arMatch.groupValues[3].trim()
            val restAfterR = arMatch.groupValues[5].trim()
            val (bodyR, trailing) = splitTrailingPrompt(restAfterR)
            if (bodyA.isNotBlank() && bodyR.isNotBlank()) {
                return ParsedQuestionContent(
                    yearTag = yearTag,
                    leadIn = lead,
                    callouts = listOf(
                        StructuredCallout(label = "Assertion (A)", body = bodyA, isSecondary = false),
                        StructuredCallout(label = "Reason (R)", body = bodyR, isSecondary = true)
                    ),
                    trailingText = trailing
                )
            }
        }

        // Try Statement I & II split
        val stMatch = statementPairRegex.find(text)
        if (stMatch != null) {
            val lead = stMatch.groupValues[1].trim()
            val label1 = stMatch.groupValues[2].trim().replace(Regex("""[\s\-]+"""), " ")
            val body1 = stMatch.groupValues[3].trim()
            val label2 = stMatch.groupValues[4].trim().replace(Regex("""[\s\-]+"""), " ")
            val restAfter2 = stMatch.groupValues[5].trim()
            val (body2, trailing) = splitTrailingPrompt(restAfter2)
            if (body1.isNotBlank() && body2.isNotBlank()) {
                return ParsedQuestionContent(
                    yearTag = yearTag,
                    leadIn = lead,
                    callouts = listOf(
                        StructuredCallout(label = label1, body = body1, isSecondary = false),
                        StructuredCallout(label = label2, body = body2, isSecondary = true)
                    ),
                    trailingText = trailing
                )
            }
        }

        return ParsedQuestionContent(
            yearTag = yearTag,
            leadIn = text,
            callouts = emptyList(),
            trailingText = ""
        )
    }

    private fun splitTrailingPrompt(block: String): Pair<String, String> {
        val m = trailingPromptSplitRegex.find(block) ?: return block to ""
        val first = m.groupValues[1].trim()
        val second = m.groupValues[2].trim()
        return if (first.isNotBlank() && second.isNotBlank()) first to second else block to ""
    }

    fun parseExplanation(raw: String): ParsedExplanationContent {
        val text = raw.replace("\r\n", "\n").trim()
        if (text.isBlank()) return ParsedExplanationContent(body = "", referenceTag = null)

        val match = referenceRegex.find(text)
        if (match != null) {
            val ref = listOf(
                match.groupValues.getOrNull(1),
                match.groupValues.getOrNull(2),
                match.groupValues.getOrNull(3),
                match.groupValues.getOrNull(4)
            ).firstOrNull { !it.isNullOrBlank() }
                ?.replace(Regex("""\s+"""), " ")
                ?.trim()
            val cleanedBody = text.removeRange(match.range).trim().trimEnd(',', ';', '.')
            return ParsedExplanationContent(
                body = cleanedBody.ifBlank { text },
                referenceTag = ref?.takeIf { it.length in 3..90 }
            )
        }
        return ParsedExplanationContent(body = text, referenceTag = null)
    }
}
