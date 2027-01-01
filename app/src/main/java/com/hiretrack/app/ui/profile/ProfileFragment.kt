package com.hiretrack.app.ui.profile

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.LinearLayout
import android.widget.MediaController
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.hiretrack.app.R
import com.hiretrack.app.databinding.FragmentProfileBinding
import com.hiretrack.app.databinding.ItemEntryBinding
import com.hiretrack.app.domain.Attachment
import com.hiretrack.app.domain.Entry
import com.hiretrack.app.domain.MAX_VIDEO_MS
import com.hiretrack.app.domain.Profile
import com.hiretrack.app.domain.asText
import com.hiretrack.app.ui.AppViewModelFactory
import com.hiretrack.app.ui.auth.AuthActivity
import com.hiretrack.app.ui.collectWhenStarted
import com.hiretrack.app.ui.launchSafely
import java.io.File

class ProfileFragment : Fragment(R.layout.fragment_profile) {
    private val viewModel: ProfileViewModel by viewModels { AppViewModelFactory }

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = checkNotNull(_binding)
    private var shownVideo: String? = null

    // The system pickers grant access to just the chosen file: no storage permission needed.
    private val pickResume =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let(viewModel::importResume)
        }
    private val pickVideo =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let(viewModel::importVideo)
        }
    private val recordVideo =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK) viewModel.onVideoRecorded()
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FragmentProfileBinding.bind(view)
        shownVideo = null
        val user = viewModel.user
        binding.name.text = user?.name.orEmpty()
        binding.email.text = user?.email.orEmpty()
        binding.avatar.text = user?.name.orEmpty().take(1).uppercase()

        // Fill once; after rotation the views restore what was being typed.
        if (savedInstanceState == null) {
            binding.headline.setText(viewModel.profile.value.headline)
            binding.about.setText(viewModel.profile.value.about)
        }
        binding.saveAboutButton.setOnClickListener {
            viewModel.saveAbout(binding.headline.text.toString(), binding.about.text.toString())
        }
        binding.addSkillButton.setOnClickListener {
            viewModel.addSkills(binding.skill.text.toString())
            binding.skill.setText("")
        }
        binding.addExperienceButton.setOnClickListener { editEntry(Section.EXPERIENCE, -1) }
        binding.addEducationButton.setOnClickListener { editEntry(Section.EDUCATION, -1) }

        binding.uploadResumeButton.setOnClickListener {
            pickResume.launch(
                arrayOf(
                    "application/pdf",
                    "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                )
            )
        }
        binding.removeResumeButton.setOnClickListener { viewModel.removeResume() }
        binding.recordButton.setOnClickListener { record() }
        binding.chooseVideoButton.setOnClickListener {
            pickVideo.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
        }
        binding.removeVideoButton.setOnClickListener { viewModel.removeVideo() }

        binding.shareProfileButton.setOnClickListener {
            val text = viewModel.profile.value.asText(user?.name.orEmpty(), user?.email.orEmpty())
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
            startActivity(Intent.createChooser(send, getString(R.string.share_profile)))
        }
        binding.settingsButton.setOnClickListener {
            findNavController().navigate(R.id.action_profile_to_settings)
        }
        binding.logoutButton.setOnClickListener {
            viewModel.logout()
            startActivity(
                Intent(requireContext(), AuthActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
        }

        collectWhenStarted(viewModel.profile) { render(it) }
        collectWhenStarted(viewModel.busy) { busy ->
            binding.progress.isVisible = busy
            binding.uploadResumeButton.isEnabled = !busy
            binding.recordButton.isEnabled = !busy
            binding.chooseVideoButton.isEnabled = !busy
        }
        collectWhenStarted(viewModel.messages) {
            Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
        }
    }

    override fun onStop() {
        _binding?.video?.pause()
        super.onStop()
    }

    override fun onDestroyView() {
        binding.video.stopPlayback()
        _binding = null
        super.onDestroyView()
    }

    private fun render(profile: Profile) {
        binding.completeText.text = getString(R.string.profile_complete, profile.completeness)
        binding.completeBar.setProgressCompat(profile.completeness, true)

        binding.skillChips.removeAllViews()
        profile.skills.forEach { skill ->
            binding.skillChips.addView(Chip(requireContext()).apply {
                text = skill
                isCloseIconVisible = true
                setOnCloseIconClickListener { viewModel.removeSkill(skill) }
            })
        }
        renderEntries(binding.experienceList, Section.EXPERIENCE, profile.experience)
        renderEntries(binding.educationList, Section.EDUCATION, profile.education)
        renderResume(profile.resume)
        renderVideo(profile.video)
    }

    private fun renderEntries(container: LinearLayout, section: Section, entries: List<Entry>) {
        container.removeAllViews()
        entries.forEachIndexed { index, entry ->
            val row = ItemEntryBinding.inflate(layoutInflater, container, true)
            row.entryTitle.text = entry.title
            row.entrySubtitle.text =
                listOf(entry.organization, entry.period).filter { it.isNotBlank() }.joinToString(" · ")
            row.entryDescription.text = entry.description
            row.entryDescription.isVisible = entry.description.isNotBlank()
            row.root.setOnClickListener { editEntry(section, index) }
            row.deleteEntryButton.setOnClickListener { viewModel.deleteEntry(section, index) }
        }
    }

    private fun editEntry(section: Section, index: Int) {
        EntryDialog.create(section, index).show(childFragmentManager, "entry")
    }

    private fun renderResume(resume: Attachment?) {
        binding.resumeName.text = resume?.displayName ?: getString(R.string.no_resume)
        binding.openResumeButton.isVisible = resume != null
        binding.shareResumeButton.isVisible = resume != null
        binding.removeResumeButton.isVisible = resume != null
        if (resume == null) return
        val file = viewModel.fileFor(resume)
        binding.openResumeButton.setOnClickListener {
            val uri = shareableUri(file)
            val view = Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, requireContext().contentResolver.getType(uri))
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            requireContext().launchSafely(view)
        }
        binding.shareResumeButton.setOnClickListener { shareFile(file) }
    }

    private fun renderVideo(video: Attachment?) {
        binding.video.isVisible = video != null
        binding.shareVideoButton.isVisible = video != null
        binding.removeVideoButton.isVisible = video != null
        if (video == null) {
            binding.video.stopPlayback()
            shownVideo = null
            return
        }
        val file = viewModel.fileFor(video)
        binding.shareVideoButton.setOnClickListener { shareFile(file) }
        if (shownVideo == video.fileName) return
        shownVideo = video.fileName
        binding.video.setVideoURI(Uri.fromFile(file))
        binding.video.setMediaController(
            MediaController(requireContext()).apply { setAnchorView(binding.video) }
        )
        // Show the first frame instead of a black box.
        binding.video.setOnPreparedListener { binding.video.seekTo(1) }
    }

    private fun record() {
        val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE)
            .putExtra(MediaStore.EXTRA_DURATION_LIMIT, (MAX_VIDEO_MS / 1000).toInt())
            .putExtra(MediaStore.EXTRA_OUTPUT, shareableUri(viewModel.cameraFile()))
            .addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        try {
            recordVideo.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), R.string.no_app_found, Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareableUri(file: File): Uri =
        FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.files", file)

    private fun shareFile(file: File) {
        val uri = shareableUri(file)
        val send = Intent(Intent.ACTION_SEND)
            .setType(requireContext().contentResolver.getType(uri) ?: "*/*")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        send.clipData = ClipData.newRawUri("", uri)
        startActivity(Intent.createChooser(send, getString(R.string.share)))
    }
}
