package com.johnny.localcaption.asr

class EndpointController {
    fun shouldPersist(update: RecognitionUpdate): Boolean {
        return update.endpointReached && !update.finalText.isNullOrBlank()
    }
}
