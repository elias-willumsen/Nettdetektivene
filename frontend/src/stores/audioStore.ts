import { defineStore } from 'pinia'
import { ref, watch } from 'vue'

const VOLUME_KEY = 'nettdetektivene_music_volume'
const MUTED_KEY  = 'nettdetektivene_music_muted'
const TTS_KEY    = 'nettdetektivene_tts_enabled'

export const useAudioStore = defineStore('audio', () => {

  // ── Persisted preferences ──────────────────────────────────────────────────
  const savedVolume = parseFloat(localStorage.getItem(VOLUME_KEY) ?? '0.3')
  const savedMuted  = localStorage.getItem(MUTED_KEY) === 'true'
  const savedTts    = localStorage.getItem(TTS_KEY) !== 'false' // default ON

  const volume       = ref<number>(isNaN(savedVolume) ? 0.3 : savedVolume)
  const isMuted      = ref<boolean>(savedMuted)
  const isTtsEnabled = ref<boolean>(savedTts)
  const isReady      = ref<boolean>(false)

  let audio: HTMLAudioElement | null = null
  let preferredVoice: SpeechSynthesisVoice | null = null

  // ── Background music ───────────────────────────────────────────────────────

  function init(src: string) {
    if (audio) return
    audio = new Audio(src)
    audio.loop   = true
    audio.volume = isMuted.value ? 0 : volume.value
    isReady.value = true
  }

  function play() {
    audio?.play().catch(() => { /* autoplay blocked until user interaction */ })
  }

  function toggleMute() {
    isMuted.value = !isMuted.value
    if (audio) audio.volume = isMuted.value ? 0 : volume.value
    localStorage.setItem(MUTED_KEY, String(isMuted.value))
  }

  function setVolume(v: number) {
    volume.value = Math.max(0, Math.min(1, v))
    if (audio && !isMuted.value) audio.volume = volume.value
    localStorage.setItem(VOLUME_KEY, String(volume.value))
    // Auto-unmute when user drags the slider above 0
    if (volume.value > 0 && isMuted.value) {
      isMuted.value = false
      localStorage.setItem(MUTED_KEY, 'false')
    }
  }

  watch(volume, (v) => { if (audio && !isMuted.value) audio.volume = v })

  // ── Text-to-speech ─────────────────────────────────────────────────────────

  /**
   * Try to find the best Norwegian voice available on this device.
   * Chrome populates voices asynchronously, so we listen for voiceschanged.
   */
  function loadVoice() {
    if (!window.speechSynthesis) return
    const pick = () => {
      const voices = window.speechSynthesis.getVoices()
      // Prefer a local (offline) Norwegian voice, then any Norwegian voice
      preferredVoice =
        voices.find(v => (v.lang === 'nb-NO' || v.lang === 'no-NO') && v.localService) ??
        voices.find(v =>  v.lang === 'nb-NO' || v.lang === 'no-NO') ??
        null
    }
    pick()
    window.speechSynthesis.addEventListener('voiceschanged', pick, { once: true })
  }

  loadVoice()

  function toggleTts() {
    isTtsEnabled.value = !isTtsEnabled.value
    localStorage.setItem(TTS_KEY, String(isTtsEnabled.value))
    if (!isTtsEnabled.value) cancelSpeak()
  }

  let ttsTimeout: ReturnType<typeof setTimeout> | null = null

  /**
   * Read text aloud after a short delay.
   * The delay prevents accidental triggers when quickly moving the mouse.
   *
   * @param text  Norwegian label to read aloud
   * @param delay Milliseconds to wait before speaking (default 500 ms)
   */
  function speak(text: string, delay = 500) {
    if (!isTtsEnabled.value || !window.speechSynthesis) return
    cancelSpeak()
    ttsTimeout = setTimeout(() => {
      window.speechSynthesis.cancel()
      const utt    = new SpeechSynthesisUtterance(text)
      utt.lang     = 'nb-NO'
      utt.rate     = 0.92
      utt.pitch    = 1.05
      utt.volume   = 1
      if (preferredVoice) utt.voice = preferredVoice
      window.speechSynthesis.speak(utt)
    }, delay)
  }

  function cancelSpeak() {
    if (ttsTimeout !== null) { clearTimeout(ttsTimeout); ttsTimeout = null }
    window.speechSynthesis?.cancel()
  }

  return {
    volume, isMuted, isTtsEnabled, isReady,
    init, play, toggleMute, setVolume,
    speak, cancelSpeak, toggleTts,
  }
})