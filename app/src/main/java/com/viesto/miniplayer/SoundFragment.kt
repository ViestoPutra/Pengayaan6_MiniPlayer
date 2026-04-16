package com.viesto.miniplayer

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.fragment.app.Fragment
import com.viesto.miniplayer.databinding.FragmentSoundBinding

class SoundFragment : Fragment() {
    private var _binding: FragmentSoundBinding? = null
    private val binding get() = _binding!!

    private var soundPool: SoundPool? = null
    private var soundId1 = 0
    private var soundId2 = 0
    private var soundId3 = 0
    private var isLoaded = false
    private lateinit var audioManager: AudioManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSoundBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        audioManager = requireContext().getSystemService(Context.AUDIO_SERVICE) as AudioManager

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(audioAttributes)
            .build()

        // Load sound effects (Pastikan ada file shoot.mp3, boom.mp3, coin.mp3 di res/raw)
        soundId1 = soundPool?.load(requireContext(), R.raw.shoot, 1) ?: 0
        soundId2 = soundPool?.load(requireContext(), R.raw.boom, 1) ?: 0
        soundId3 = soundPool?.load(requireContext(), R.raw.coin, 1) ?: 0

        soundPool?.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) isLoaded = true
        }

        binding.btnEffect1.setOnClickListener {
            if (isLoaded) soundPool?.play(soundId1, 1f, 1f, 0, 0, 1f)
        }

        binding.btnEffect2.setOnClickListener {
            if (isLoaded) soundPool?.play(soundId2, 1f, 1f, 0, 0, 1f)
        }

        binding.btnEffect3.setOnClickListener {
            if (isLoaded) soundPool?.play(soundId3, 1f, 1f, 0, 0, 1f)
        }

        // Volume control
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        binding.volumeBar.max = maxVol
        binding.volumeBar.progress = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        binding.volumeBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        soundPool?.release()
        soundPool = null
        _binding = null
    }
}
