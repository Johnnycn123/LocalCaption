package com.johnny.localcaption.asr

class SecondPassCorrector(
    private val phraseMap: Map<String, String> = DEFAULT_PHRASES,
) {
    fun correct(text: String): String {
        var result = normalizeSpaces(text)
        phraseMap.forEach { (source, target) ->
            result = result.replace(source, target)
        }
        return normalizeChinesePunctuation(result).trim()
    }

    private fun normalizeSpaces(text: String): String {
        return text.replace(Regex("\\s+"), " ").trim()
    }

    private fun normalizeChinesePunctuation(text: String): String {
        return text
            .replace(" ,", "，")
            .replace(",", "，")
            .replace(" .", "。")
            .replace(".", "。")
            .replace(" ?", "？")
            .replace("?", "？")
            .replace(" !", "！")
            .replace("!", "！")
    }

    companion object {
        private val DEFAULT_PHRASES = mapOf(
            "sherpa onnx" to "sherpa-onnx",
            "zip former" to "Zipformer",
            "talk back" to "TalkBack",
        )
    }
}
