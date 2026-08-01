package com.johnny.localcaption.asr

import com.johnny.localcaption.audio.AudioChunk

class VadWrapper {
    fun allow(chunk: AudioChunk): Boolean {
        // VAD stays disabled so endpoint behavior comes from the streaming recognizer.
        return chunk.samples.isNotEmpty()
    }
}
