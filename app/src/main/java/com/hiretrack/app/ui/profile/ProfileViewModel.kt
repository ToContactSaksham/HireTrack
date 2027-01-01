package com.hiretrack.app.ui.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiretrack.app.R
import com.hiretrack.app.data.auth.AuthRepository
import com.hiretrack.app.data.profile.MediaImporter
import com.hiretrack.app.data.profile.ProfileRepository
import com.hiretrack.app.data.profile.TooLargeException
import com.hiretrack.app.domain.Attachment
import com.hiretrack.app.domain.Entry
import com.hiretrack.app.domain.isAllowedVideoLength
import com.hiretrack.app.domain.parseSkills
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

enum class Section { EXPERIENCE, EDUCATION }

class ProfileViewModel(
    private val auth: AuthRepository,
    private val profiles: ProfileRepository,
    private val media: MediaImporter
) : ViewModel() {
    val user = auth.session.value
    private val userId = user?.id ?: "signed-out"

    val profile = profiles.observe(userId)

    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()

    private val _messages = Channel<Int>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    fun fileFor(attachment: Attachment): File = profiles.file(userId, attachment.fileName)

    /** Where the camera app writes; fixed so it is still known if this process is restarted. */
    fun cameraFile(): File = profiles.file(userId, "camera.mp4")

    fun saveAbout(headline: String, about: String) {
        profiles.update(userId) { it.copy(headline = headline.trim(), about = about.trim()) }
        notify(R.string.saved)
    }

    fun addSkills(text: String) {
        profiles.update(userId) { it.copy(skills = parseSkills((it.skills + text).joinToString(","))) }
    }

    fun removeSkill(skill: String) {
        profiles.update(userId) { it.copy(skills = it.skills - skill) }
    }

    fun entry(section: Section, index: Int): Entry? = entries(section).getOrNull(index)

    /** An index outside the list adds a new entry. */
    fun saveEntry(section: Section, index: Int, entry: Entry) {
        val list = entries(section).toMutableList()
        if (index in list.indices) list[index] = entry else list.add(entry)
        replace(section, list)
    }

    fun deleteEntry(section: Section, index: Int) {
        replace(section, entries(section).filterIndexed { i, _ -> i != index })
    }

    private fun entries(section: Section) = when (section) {
        Section.EXPERIENCE -> profile.value.experience
        Section.EDUCATION -> profile.value.education
    }

    private fun replace(section: Section, list: List<Entry>) {
        profiles.update(userId) {
            when (section) {
                Section.EXPERIENCE -> it.copy(experience = list)
                Section.EDUCATION -> it.copy(education = list)
            }
        }
    }

    fun importResume(uri: Uri) = work {
        val name = media.displayName(uri) ?: "resume.pdf"
        val extension = name.substringAfterLast('.', "pdf").lowercase()
        val target = profiles.file(userId, "resume-${UUID.randomUUID()}.$extension")
        media.copy(uri, target, MAX_RESUME_BYTES)
        val old = profile.value.resume
        profiles.update(userId) { it.copy(resume = Attachment(target.name, name)) }
        old?.let { fileFor(it).delete() }
        R.string.resume_added
    }

    fun importVideo(uri: Uri) = work {
        val temp = profiles.file(userId, "import.tmp")
        media.copy(uri, temp, MAX_VIDEO_BYTES)
        keepVideo(temp)
    }

    fun onVideoRecorded() = work { keepVideo(cameraFile()) }

    private fun keepVideo(source: File): Int {
        if (!isAllowedVideoLength(media.durationMs(source))) {
            source.delete()
            return R.string.video_too_long
        }
        val target = profiles.file(userId, "intro-${UUID.randomUUID()}.mp4")
        check(source.renameTo(target)) { "Could not keep video" }
        val old = profile.value.video
        profiles.update(userId) { it.copy(video = Attachment(target.name, "introduction.mp4")) }
        old?.let { fileFor(it).delete() }
        return R.string.video_added
    }

    fun removeResume() {
        val old = profile.value.resume ?: return
        profiles.update(userId) { it.copy(resume = null) }
        fileFor(old).delete()
    }

    fun removeVideo() {
        val old = profile.value.video ?: return
        profiles.update(userId) { it.copy(video = null) }
        fileFor(old).delete()
    }

    fun logout() = auth.logout()

    private fun notify(message: Int) {
        _messages.trySend(message)
    }

    /** Runs file work off the main thread and reports the outcome. */
    private fun work(block: () -> Int) {
        if (_busy.value) return
        _busy.value = true
        viewModelScope.launch {
            val message = try {
                withContext(Dispatchers.IO) { block() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: TooLargeException) {
                R.string.file_too_large
            } catch (e: Exception) {
                R.string.something_wrong
            }
            _busy.value = false
            notify(message)
        }
    }

    private companion object {
        const val MAX_RESUME_BYTES = 5L * 1024 * 1024
        const val MAX_VIDEO_BYTES = 300L * 1024 * 1024
    }
}
