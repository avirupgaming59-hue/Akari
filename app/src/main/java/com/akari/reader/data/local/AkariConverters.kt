package com.akari.reader.data.local

import androidx.room.TypeConverter
import com.akari.reader.data.model.ContentFormat
import com.akari.reader.data.model.DownloadStatus
import com.akari.reader.data.model.MangaStatus
import com.akari.reader.data.model.ReadingMode
import com.akari.reader.data.model.TrackReadingStatus
import com.akari.reader.data.model.TrackerService

class AkariConverters {
    @TypeConverter fun fromMangaStatus(v: MangaStatus): String = v.name
    @TypeConverter fun toMangaStatus(v: String): MangaStatus = runCatching { MangaStatus.valueOf(v) }.getOrDefault(MangaStatus.UNKNOWN)

    @TypeConverter fun fromContentFormat(v: ContentFormat): String = v.name
    @TypeConverter fun toContentFormat(v: String): ContentFormat = runCatching { ContentFormat.valueOf(v) }.getOrDefault(ContentFormat.MANGA)

    @TypeConverter fun fromReadingMode(v: ReadingMode): String = v.name
    @TypeConverter fun toReadingMode(v: String): ReadingMode = runCatching { ReadingMode.valueOf(v) }.getOrDefault(ReadingMode.DEFAULT)

    @TypeConverter fun fromTrackerService(v: TrackerService): String = v.name
    @TypeConverter fun toTrackerService(v: String): TrackerService = runCatching { TrackerService.valueOf(v) }.getOrDefault(TrackerService.ANILIST)

    @TypeConverter fun fromTrackStatus(v: TrackReadingStatus): String = v.name
    @TypeConverter fun toTrackStatus(v: String): TrackReadingStatus = runCatching { TrackReadingStatus.valueOf(v) }.getOrDefault(TrackReadingStatus.READING)

    @TypeConverter fun fromDownloadStatus(v: DownloadStatus): String = v.name
    @TypeConverter fun toDownloadStatus(v: String): DownloadStatus = runCatching { DownloadStatus.valueOf(v) }.getOrDefault(DownloadStatus.QUEUED)
}
