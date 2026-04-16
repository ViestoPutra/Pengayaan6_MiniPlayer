package com.viesto.miniplayer

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.viesto.miniplayer.databinding.FragmentRecorderBinding
import java.io.File

class RecorderFragment : Fragment() {
    private var _binding: FragmentRecorderBinding? = null
    private val binding get() = _binding!!

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var outputFile: String = ""
    private var isRecording = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecorderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        outputFile = "${requireContext().externalCacheDir?.absolutePath}/rekaman_memo.mp4"

        binding.btnRecord.setOnClickListener {
            if (checkPermission()) {
                if (!isRecording) mulaiRekam() else hentiRekam()
            } else {
                requestPermission()
            }
        }

        binding.btnStopRecord.setOnClickListener {
            hentiRekam()
        }

        binding.btnPlayRecord.setOnClickListener {
            if (File(outputFile).exists()) {
                putarHasil()
            } else {
                Toast.makeText(context, "Belum ada rekaman", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun mulaiRekam() {
        try {
            recorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setOutputFile(outputFile)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                prepare()
                start()
            }
            isRecording = true
            binding.tvStatus.text = "Status: Sedang merekam..."
            binding.btnRecord.text = "Stop Rekam"
            binding.btnStopRecord.isEnabled = true
            binding.btnPlayRecord.isEnabled = false
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Gagal merekam: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun hentiRekam() {
        try {
            recorder?.apply {
                stop()
                release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        recorder = null
        isRecording = false
        binding.tvStatus.text = "Status: Rekaman selesai"
        binding.btnRecord.text = "Mulai Rekam"
        binding.btnStopRecord.isEnabled = false
        binding.btnPlayRecord.isEnabled = true
    }

    private fun putarHasil() {
        player?.release()
        player = MediaPlayer().apply {
            try {
                setDataSource(outputFile)
                prepare()
                start()
                setOnCompletionListener { release() }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun checkPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermission() {
        ActivityCompat.requestPermissions(
            requireActivity(),
            arrayOf(Manifest.permission.RECORD_AUDIO),
            101
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        recorder?.release()
        player?.release()
        _binding = null
    }
}
