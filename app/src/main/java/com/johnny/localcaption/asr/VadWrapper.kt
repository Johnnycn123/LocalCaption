package com.johnny.localcaption.asr

import com.johnny.localcaption.audio.AudioChunk

class VadWrapper {
    fun allow(chunk: AudioChunk): Boolean {
        // Phase 1 keeps VAD disabled so real-time behavior comes from the streaming CTC model.
        return chunk.samples.isNotEmpty()
    }
}
