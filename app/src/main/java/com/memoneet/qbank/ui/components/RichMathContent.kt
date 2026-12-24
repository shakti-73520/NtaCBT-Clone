package com.memoneet.qbank.ui.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Smart offline content renderer for NEET questions, options, and solutions.
 * - Uses blazing-fast native Compose Text when content is plain text.
 * - Uses an offline HTML/CSS math & chemistry engine inside a sandboxed WebView
 *   for LaTeX/MathJax ($...$, $$...$$, \(...\), \[...\]), \frac, \sqrt, \ce{...},
 *   HTML tags (<sup>, <sub>, <table>, <b>, <img>), chemical equations, and Greek symbols.
 * - Never makes external network requests.
 */
object RichMathEngine {

    private val richPattern = Regex(
        """(\$\$|\\\[|\\\(|\\[a-zA-Z]{2,}|<[^>]+>|\$[^$]+\$|\^\{|\}_|_\{|\^[0-9a-zA-Z+-]|&[a-zA-Z#0-9]+;)"""
    )

    fun needsRichRendering(text: String): Boolean {
        if (text.isBlank()) return false
        return richPattern.containsMatchIn(text)
    }

    private val greekAndSymbols = listOf(
        "\\alpha" to "α", "\\beta" to "β", "\\gamma" to "γ", "\\delta" to "δ",
        "\\epsilon" to "ε", "\\varepsilon" to "ε", "\\zeta" to "ζ", "\\eta" to "η",
        "\\theta" to "θ", "\\vartheta" to "ϑ", "\\iota" to "ι", "\\kappa" to "κ",
        "\\lambda" to "λ", "\\mu" to "μ", "\\nu" to "ν", "\\xi" to "ξ",
        "\\pi" to "π", "\\rho" to "ρ", "\\sigma" to "σ", "\\tau" to "τ",
        "\\upsilon" to "υ", "\\phi" to "φ", "\\varphi" to "ϕ", "\\chi" to "χ",
        "\\psi" to "ψ", "\\omega" to "ω",
        "\\Gamma" to "Γ", "\\Delta" to "Δ", "\\Theta" to "Θ", "\\Lambda" to "Λ",
        "\\Xi" to "Ξ", "\\Pi" to "Π", "\\Sigma" to "Σ", "\\Upsilon" to "Υ",
        "\\Phi" to "Φ", "\\Psi" to "Ψ", "\\Omega" to "Ω",
        "\\infty" to "∞", "\\partial" to "∂", "\\nabla" to "∇", "\\hbar" to "ℏ",
        "\\pm" to "±", "\\mp" to "∓", "\\times" to "×", "\\div" to "÷",
        "\\cdot" to "·", "\\bullet" to "•", "\\star" to "⋆", "\\circ" to "∘",
        "\\degree" to "°", "\\deg" to "°", "\\angle" to "∠", "\\perp" to "⊥",
        "\\parallel" to "∥", "\\triangle" to "△", "\\propto" to "∝",
        "\\approx" to "≈", "\\equiv" to "≡", "\\neq" to "≠", "\\ne" to "≠",
        "\\leq" to "≤", "\\le" to "≤", "\\geq" to "≥", "\\ge" to "≥",
        "\\ll" to "≪", "\\gg" to "≫", "\\sim" to "∼", "\\simeq" to "≃",
        "\\cong" to "≅", "\\rightarrow" to "→", "\\to" to "→", "\\leftarrow" to "←",
        "\\leftrightarrow" to "↔", "\\Rightarrow" to "⇒", "\\Leftarrow" to "⇐",
        "\\Leftrightarrow" to "⇔", "\\rightleftharpoons" to "⇌", "\\uparrow" to "↑",
        "\\downarrow" to "↓", "\\xrightarrow" to "→",
        "\\int" to "∫", "\\iint" to "∬", "\\oint" to "∮", "\\sum" to "∑",
        "\\prod" to "∏", "\\in" to "∈", "\\notin" to "∉", "\\subset" to "⊂",
        "\\subseteq" to "⊆", "\\cup" to "∪", "\\cap" to "∩", "\\emptyset" to "∅",
        "\\forall" to "∀", "\\exists" to "∃", "\\therefore" to "∴", "\\because" to "∵",
        "\\dots" to "…", "\\ldots" to "…", "\\cdots" to "⋯",
        "\\quad" to "&emsp;", "\\qquad" to "&emsp;&emsp;", "\\," to "&thinsp;",
        "\\;" to "&ensp;", "\\:" to "&ensp;", "\\!" to "",
        "\\left" to "", "\\right" to "", "\\big" to "", "\\Big" to "",
        "\\sin" to "<span class='fn'>sin</span>",
        "\\cos" to "<span class='fn'>cos</span>",
        "\\tan" to "<span class='fn'>tan</span>",
        "\\cot" to "<span class='fn'>cot</span>",
        "\\sec" to "<span class='fn'>sec</span>",
        "\\csc" to "<span class='fn'>csc</span>",
        "\\log" to "<span class='fn'>log</span>",
        "\\ln" to "<span class='fn'>ln</span>",
        "\\lim" to "<span class='fn'>lim</span>",
        "\\exp" to "<span class='fn'>exp</span>",
        "\\max" to "<span class='fn'>max</span>",
        "\\min" to "<span class='fn'>min</span>"
    )

    fun toStyledHtml(
        raw: String,
        fontSizeSp: Float = 14.5f,
        textColorHex: String = "#1E293B",
        boldText: Boolean = false
    ): String {
        var processed = raw.replace("\r\n", "\n")

        // Convert display math blocks $$...$$ and \[...\]
        processed = Regex("""\$\$([\s\S]*?)\$\$""").replace(processed) { m ->
            "<div class='math-block'>${convertLatexSegment(m.groupValues[1])}</div>"
        }
        processed = Regex("""\\\[([\s\S]*?)\\\]""").replace(processed) { m ->
            "<div class='math-block'>${convertLatexSegment(m.groupValues[1])}</div>"
        }

        // Convert inline math $...$ and \(...\)
        processed = Regex("""\\\(([\s\S]*?)\\\)""").replace(processed) { m ->
            "<span class='math-inline'>${convertLatexSegment(m.groupValues[1])}</span>"
        }
        processed = Regex("""\$([^$\n]+?)\$""").replace(processed) { m ->
            "<span class='math-inline'>${convertLatexSegment(m.groupValues[1])}</span>"
        }

        // Also convert any standalone LaTeX commands outside delimiters
        if (processed.contains("\\frac") || processed.contains("\\sqrt") || processed.contains("\\ce{") ||
            processed.contains("\\vec") || processed.contains("\\alpha") || processed.contains("\\beta") ||
            processed.contains("\\Delta") || processed.contains("\\theta") || processed.contains("\\pi")
        ) {
            processed = convertLatexSegment(processed)
        }

        // Preserve newlines when content has no block HTML tags
        if (!Regex("""<(p|div|table|ul|ol|li|br)\b""", RegexOption.IGNORE_CASE).containsMatchIn(processed)) {
            processed = processed.replace("\n", "<br/>")
        }

        val weight = if (boldText) "600" else "400"
        return """
            <!doctype html>
            <html>
            <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
            <style>
              * { box-sizing: border-box; }
              html, body {
                margin: 0; padding: 0;
                background: transparent;
                color: $textColorHex;
                font-family: -apple-system, Roboto, Helvetica, Arial, sans-serif;
                font-size: ${fontSizeSp}px;
                font-weight: $weight;
                line-height: 1.52;
                word-wrap: break-word;
                overflow-wrap: break-word;
              }
              p { margin: 0 0 6px 0; }
              p:last-child { margin-bottom: 0; }
              img { max-width: 100%; height: auto; border-radius: 6px; margin: 6px 0; display: block; }
              table { width: 100%; border-collapse: collapse; margin: 8px 0; font-size: 0.94em; }
              th, td { border: 1px solid #CBD5E1; padding: 6px 8px; text-align: left; vertical-align: top; }
              th { background: #F1F5F9; font-weight: 700; color: #0F172A; }
              ul, ol { margin: 4px 0 6px 0; padding-left: 20px; }
              .math-inline {
                font-family: 'Times New Roman', Georgia, serif;
                font-size: 1.04em;
                padding: 0 1px;
              }
              .math-block {
                font-family: 'Times New Roman', Georgia, serif;
                font-size: 1.08em;
                text-align: center;
                padding: 8px 10px;
                margin: 6px 0;
                background: #F8FAFC;
                border: 1px solid #E2E8F0;
                border-radius: 8px;
                overflow-x: auto;
              }
              .frac {
                display: inline-flex;
                flex-direction: column;
                vertical-align: middle;
                text-align: center;
                margin: 0 2px;
                font-size: 0.92em;
                line-height: 1.15;
              }
              .frac .num {
                border-bottom: 1.2px solid currentColor;
                padding: 0 3px 1px 3px;
              }
              .frac .den {
                padding: 1px 3px 0 3px;
              }
              .sqrt {
                display: inline-flex;
                align-items: stretch;
                vertical-align: middle;
                margin: 0 1px;
              }
              .sqrt .rad {
                font-size: 1.1em;
                line-height: 1;
                padding-right: 1px;
              }
              .sqrt .radicand {
                border-top: 1.2px solid currentColor;
                padding: 0 3px;
                line-height: 1.2;
              }
              .vec { display: inline-block; position: relative; padding-top: 4px; }
              .vec::before {
                content: '→';
                position: absolute;
                top: -7px; left: 50%;
                transform: translateX(-50%);
                font-size: 0.65em;
              }
              .bar { text-decoration: overline; }
              .fn { font-style: normal; font-family: Roboto, Arial, sans-serif; font-size: 0.95em; }
              sup, sub { font-size: 0.74em; line-height: 0; position: relative; vertical-align: baseline; }
              sup { top: -0.45em; }
              sub { bottom: -0.22em; }
            </style>
            </head>
            <body>$processed</body>
            </html>
        """.trimIndent()
    }

    private fun convertLatexSegment(input: String): String {
        var s = input

        // Chemistry \ce{...}
        s = replaceCommandWithOneArg(s, "\\ce") { chem ->
            convertChemFormula(chem)
        }
        // \text{...}, \mathrm{...}, \mathbf{...}, \mathit{...}
        s = replaceCommandWithOneArg(s, "\\text") { "<span class='fn'>$it</span>" }
        s = replaceCommandWithOneArg(s, "\\mathrm") { "<span class='fn'>$it</span>" }
        s = replaceCommandWithOneArg(s, "\\textbf") { "<b>$it</b>" }
        s = replaceCommandWithOneArg(s, "\\mathbf") { "<b>$it</b>" }
        s = replaceCommandWithOneArg(s, "\\mathit") { "<i>$it</i>" }
        s = replaceCommandWithOneArg(s, "\\overline") { "<span class='bar'>$it</span>" }
        s = replaceCommandWithOneArg(s, "\\bar") { "<span class='bar'>$it</span>" }
        s = replaceCommandWithOneArg(s, "\\vec") { "<span class='vec'>$it</span>" }
        s = replaceCommandWithOneArg(s, "\\hat") { "$it&#770;" }
        s = replaceCommandWithOneArg(s, "\\dot") { "$it&#775;" }
        s = replaceCommandWithOneArg(s, "\\ddot") { "$it&#776;" }

        // Handle \sqrt[n]{x} and \sqrt{x}
        s = Regex("""\\sqrt\[([^\]]+)\]\{([^{}]+)\}""").replace(s) { m ->
            "<sup>${m.groupValues[1]}</sup><span class='sqrt'><span class='rad'>√</span><span class='radicand'>${m.groupValues[2]}</span></span>"
        }
        repeat(3) {
            s = replaceCommandWithOneArg(s, "\\sqrt") { inner ->
                "<span class='sqrt'><span class='rad'>√</span><span class='radicand'>$inner</span></span>"
            }
        }

        // Handle nested \frac{a}{b} (up to 3 levels deep)
        repeat(3) {
            s = replaceCommandWithTwoArgs(s, "\\frac") { num, den ->
                "<span class='frac'><span class='num'>$num</span><span class='den'>$den</span></span>"
            }
            s = replaceCommandWithTwoArgs(s, "\\dfrac") { num, den ->
                "<span class='frac'><span class='num'>$num</span><span class='den'>$den</span></span>"
            }
            s = replaceCommandWithTwoArgs(s, "\\binom") { n, k ->
                "(<span class='frac'><span class='num' style='border:none'>$n</span><span class='den'>$k</span></span>)"
            }
        }

        // Superscripts & subscripts
        s = Regex("""\^\{([^{}]+)\}""").replace(s) { "<sup>${it.groupValues[1]}</sup>" }
        s = Regex("""_\{([^{}]+)\}""").replace(s) { "<sub>${it.groupValues[1]}</sub>" }
        s = Regex("""\^([0-9a-zA-Z+\-])""").replace(s) { "<sup>${it.groupValues[1]}</sup>" }
        s = Regex("""_([0-9a-zA-Z+\-])""").replace(s) { "<sub>${it.groupValues[1]}</sub>" }

        // Symbols & Greek letters
        s = s.replace("\\%", "%").replace("\\{", "{").replace("\\}", "}")
        for ((cmd, sym) in greekAndSymbols) {
            s = s.replace(cmd, sym)
        }
        // Clean stray spaces around HTML entities
        s = s.replace("$$", "").replace("\\(", "").replace("\\)", "")
        return s
    }

    private fun convertChemFormula(chem: String): String {
        var c = chem
        c = c.replace("<->", "⇌").replace("<=>", "⇌").replace("->", "→").replace("<-", "←")
        c = Regex("""([A-Za-z)\]])(\d+)""").replace(c) { "${it.groupValues[1]}<sub>${it.groupValues[2]}</sub>" }
        c = Regex("""\^([0-9]*[+\-])""").replace(c) { "<sup>${it.groupValues[1]}</sup>" }
        return "<span class='fn'>$c</span>"
    }

    private fun replaceCommandWithOneArg(
        input: String,
        cmd: String,
        transform: (String) -> String
    ): String {
        val sb = StringBuilder()
        var i = 0
        while (i < input.length) {
            if (input.startsWith("$cmd{", i)) {
                val contentStart = i + cmd.length + 1
                val end = findMatchingBrace(input, contentStart - 1)
                if (end != -1) {
                    val inner = input.substring(contentStart, end)
                    sb.append(transform(inner))
                    i = end + 1
                    continue
                }
            }
            sb.append(input[i])
            i++
        }
        return sb.toString()
    }

    private fun replaceCommandWithTwoArgs(
        input: String,
        cmd: String,
        transform: (String, String) -> String
    ): String {
        val sb = StringBuilder()
        var i = 0
        while (i < input.length) {
            if (input.startsWith("$cmd{", i)) {
                val firstStart = i + cmd.length
                val firstEnd = findMatchingBrace(input, firstStart)
                if (firstEnd != -1) {
                    var secondStart = firstEnd + 1
                    while (secondStart < input.length && input[secondStart].isWhitespace()) secondStart++
                    if (secondStart < input.length && input[secondStart] == '{') {
                        val secondEnd = findMatchingBrace(input, secondStart)
                        if (secondEnd != -1) {
                            val num = input.substring(firstStart + 1, firstEnd)
                            val den = input.substring(secondStart + 1, secondEnd)
                            sb.append(transform(num, den))
                            i = secondEnd + 1
                            continue
                        }
                    }
                }
            }
            sb.append(input[i])
            i++
        }
        return sb.toString()
    }

    private fun findMatchingBrace(s: String, openIdx: Int): Int {
        var depth = 0
        for (j in openIdx until s.length) {
            when (s[j]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return j
                }
            }
        }
        return -1
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RichMathText(
    content: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 14.5.sp,
    color: Color = Color(0xFF1E293B),
    fontWeight: FontWeight = FontWeight.Normal,
    lineHeight: TextUnit = 21.sp
) {
    val needsWeb = remember(content) { RichMathEngine.needsRichRendering(content) }
    if (!needsWeb) {
        Text(
            text = content,
            modifier = modifier,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            lineHeight = lineHeight
        )
        return
    }

    val colorHex = remember(color) {
        String.format("#%06X", 0xFFFFFF and color.toArgb())
    }
    val html = remember(content, fontSize, colorHex, fontWeight) {
        RichMathEngine.toStyledHtml(
            raw = content,
            fontSizeSp = fontSize.value,
            textColorHex = colorHex,
            boldText = fontWeight.weight >= FontWeight.SemiBold.weight
        )
    }

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(AndroidColor.TRANSPARENT)
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                isFocusable = false
                isFocusableInTouchMode = false
                settings.apply {
                    javaScriptEnabled = false
                    allowFileAccess = true
                    allowContentAccess = false
                    loadsImagesAutomatically = true
                    blockNetworkLoads = true
                    useWideViewPort = false
                    loadWithOverviewMode = false
                    defaultTextEncodingName = "utf-8"
                }
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean = true
                }
            }
        },
        update = { wv ->
            if (wv.tag != html) {
                wv.tag = html
                wv.loadDataWithBaseURL(
                    "file:///android_asset/",
                    html,
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        }
    )
}
