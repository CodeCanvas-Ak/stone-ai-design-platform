import { ref, onUnmounted } from 'vue'

export function useSpeech() {
  const isListening = ref(false)
  const isSpeaking = ref(false)
  const transcript = ref('')
  const interimTranscript = ref('')
  const error = ref<string | null>(null)
  
  // Speech Recognition (STT)
  let recognition: any = null
  
  if (typeof window !== 'undefined') {
    const SpeechRecognition = (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition
    if (SpeechRecognition) {
      recognition = new SpeechRecognition()
      recognition.continuous = false
      recognition.interimResults = true
      recognition.lang = 'zh-CN' // Default to Chinese
      
      recognition.onstart = () => {
        isListening.value = true
        error.value = null
        interimTranscript.value = ''
      }
      
      recognition.onend = () => {
        isListening.value = false
        interimTranscript.value = ''
      }
      
      recognition.onerror = (event: any) => {
        console.error('Speech recognition error', event.error)
        // ignore no-speech error which happens often in silence
        if (event.error !== 'no-speech') {
             error.value = '语音识别出错: ' + event.error
        }
        isListening.value = false
      }
      
      recognition.onresult = (event: any) => {
        let finalTranscript = ''
        let interim = ''
        
        for (let i = event.resultIndex; i < event.results.length; ++i) {
          if (event.results[i].isFinal) {
            finalTranscript += event.results[i][0].transcript
          } else {
            interim += event.results[i][0].transcript
          }
        }
        
        if (finalTranscript) {
          transcript.value = finalTranscript
        }
        interimTranscript.value = interim
      }
    }
  }

  const startListening = () => {
    if (!recognition) {
      error.value = '您的浏览器不支持语音识别'
      return
    }

    // 检查是否为 HTTPS 环境 (localhost 除外)
    if (window.location.protocol !== 'https:' && window.location.hostname !== 'localhost' && window.location.hostname !== '127.0.0.1') {
      error.value = '语音识别需要 HTTPS 安全连接，请使用 https:// 访问'
      return
    }

    // Don't clear transcript here immediately if we want to append? 
    // For command mode, clearing is better.
    transcript.value = '' 
    interimTranscript.value = ''
    try {
      recognition.start()
    } catch (e) {
      // Ignore if already started
    }
  }

  const stopListening = () => {
    if (recognition) {
      recognition.stop()
    }
  }

  // Text to Speech (TTS)
  const synth = typeof window !== 'undefined' ? window.speechSynthesis : null
  
  const speak = (text: string) => {
    if (!synth) return
    
    // Cancel any current speaking
    synth.cancel()
    
    const utterance = new SpeechSynthesisUtterance(text)
    utterance.lang = 'zh-CN'
    utterance.rate = 1.0
    utterance.pitch = 1.0
    
    utterance.onstart = () => {
      isSpeaking.value = true
    }
    
    utterance.onend = () => {
      isSpeaking.value = false
    }
    
    utterance.onerror = () => {
      isSpeaking.value = false
    }
    
    synth.speak(utterance)
  }
  
  const stopSpeaking = () => {
    if (synth) {
      synth.cancel()
      isSpeaking.value = false
    }
  }

  onUnmounted(() => {
    stopListening()
    stopSpeaking()
  })

  return {
    isListening,
    isSpeaking,
    transcript,
    error,
    startListening,
    stopListening,
    speak,
    stopSpeaking,
    interimTranscript
  }
}
